"""Fail-closed Genesis production packaging. Never reads signing passwords/keys."""
import argparse
import hashlib
import json
import os
import re
import shutil
import subprocess
import zipfile
from pathlib import Path
import xml.etree.ElementTree as ET

import check_release_integrity as gate

ROOT = Path(__file__).resolve().parents[1]
REPO = 'ShamelesAbyss/DroidCortex'
TAG = 'v1.0.0'

def require(condition, message):
    if not condition:
        raise ValueError(message)

def sha(path):
    with path.open('rb') as stream:
        return hashlib.file_digest(stream, 'sha256').hexdigest()

def load(path):
    return json.loads(path.read_text())

def write(path, data):
    path.write_text(json.dumps(data, indent=2) + '\n')

def source_sha():
    value = os.environ.get('CORTEX_SOURCE_SHA', os.environ.get('GITHUB_SHA', ''))
    require(re.fullmatch('[0-9a-f]{40}', value), 'An exact source SHA is required')
    require(value == subprocess.check_output(['git', 'rev-parse', 'HEAD'], cwd=ROOT, text=True).strip(),
            'Source SHA differs from checked-out source')
    return value

def check_run(data, jobs, source, run_id):
    require(data.get('id') == int(run_id), 'Qualification run ID mismatch')
    require(data.get('repository', {}).get('full_name') == REPO, 'Wrong qualification repository')
    require(data.get('path') == '.github/workflows/genesis.yml', 'Wrong qualification workflow')
    require(data.get('event') == 'push' and data.get('head_branch') == 'main', 'Qualification must be a main push')
    require(data.get('head_sha') == source, 'Qualification does not cover this exact source')
    require(data.get('status') == 'completed' and data.get('conclusion') == 'success', 'Qualification is not successful')
    states = {job['name']: job.get('conclusion') for job in jobs['jobs']}
    require(states == {'native': 'success', 'emulator': 'success', 'production-gates': 'success'},
            'Native, Android and production-packaging qualification jobs must pass')

def preflight(run_id, out):
    require(re.fullmatch('[1-9][0-9]*', run_id), 'Invalid qualification run ID')
    source = source_sha()
    require(os.environ.get('GITHUB_REF') == 'refs/heads/main', 'Production runs only from main')
    require(os.environ.get('GITHUB_REPOSITORY') == REPO, 'Wrong production repository')
    gate.production_signer(ROOT)  # The owner-supplied public pin is mandatory.
    data = json.loads(subprocess.check_output(['gh','api',f'repos/{REPO}/actions/runs/{run_id}'], text=True))
    jobs = json.loads(subprocess.check_output(['gh','api',f'repos/{REPO}/actions/runs/{run_id}/jobs'], text=True))
    check_run(data, jobs, source, run_id)
    write(out, {'sourceSha':source, 'qualificationRun':int(run_id), 'qualificationUrl':data['html_url']})

def stage(out):
    source = source_sha()
    out.mkdir(parents=True, exist_ok=False)
    directory = ROOT/'app/build/outputs/apk/release'
    elements = load(directory/'output-metadata.json')['elements']
    require(len(elements) == 1, 'Expected exactly one unsigned release APK')
    name = elements[0]['outputFile']
    require(Path(name).name == name and name.endswith('-unsigned.apk'), 'Unsafe or signed Gradle output')
    apk = directory/name
    require(apk.is_file() and not apk.is_symlink(), 'Missing unsigned release APK')
    checks = load(ROOT/'verification-output/ci/artifact-checks/artifact-verification.json')
    shutil.copyfile(apk, out/'unsigned.apk')
    gate.make_source(ROOT, out/'source.zip')
    write(out/'candidate.json', {'schema':1, 'sourceSha':source,
          'qualificationRun':int(os.environ['GITHUB_RUN_ID']), 'unsignedSha256':sha(out/'unsigned.apk'),
          'fixtureCertificateSha256':checks['signerSha256'], 'package':'com.droidcortex.ai',
          'versionName':'1.0.0', 'versionCode':1})

def validate_input(directory, run_id, sdk):
    candidate = load(directory/'candidate.json')
    require(candidate.get('schema') == 1 and candidate.get('sourceSha') == source_sha(), 'Candidate source mismatch')
    require(candidate.get('qualificationRun') == int(run_id), 'Candidate run mismatch')
    require(candidate.get('package') == 'com.droidcortex.ai' and candidate.get('versionName') == '1.0.0'
            and candidate.get('versionCode') == 1, 'Candidate identity/version mismatch')
    require(sha(directory/'unsigned.apk') == candidate['unsignedSha256'], 'Unsigned artifact hash mismatch')
    fixture = candidate.get('fixtureCertificateSha256', '')
    require(re.fullmatch('[0-9a-f]{64}', fixture), 'Missing fixture certificate identity')
    require(gate.production_signer(ROOT) != fixture, 'Disposable runtime certificate cannot become production')
    gate.verify_source(ROOT, directory/'source.zip')
    bt = sdk/'build-tools/36.0.0'
    version = gate.read_gradle_version(ROOT/'app/build.gradle.kts')
    gate.parse_badging(gate.tool([str(bt/'aapt2'),'dump','badging',str(directory/'unsigned.apk')]),
                       version.version_name, version.version_code)
    with zipfile.ZipFile(directory/'unsigned.apk') as archive:
        require(archive.testzip() is None, 'Corrupt unsigned APK')
        gate.check_apk_entries(archive, ROOT)
        require(not any(re.fullmatch(r'META-INF/[^/]+\.(RSA|DSA|EC|SF)', n, re.I)
                        for n in archive.namelist()), 'Unsigned input includes JAR signature material')
    result = subprocess.run([str(bt/'apksigner'),'verify',str(directory/'unsigned.apk')], capture_output=True)
    require(result.returncode != 0, 'Qualification input is already signed')
    print('UNSIGNED_INPUT_PASS exact source/run/hash, identity, notices and ARM64 alignment')

def verify_apk(apk, expected, fixture, sdk, report, unsigned):
    require(expected != fixture, 'Disposable runtime certificate cannot become production')
    require(re.fullmatch('[0-9a-f]{64}', expected), 'Invalid production certificate pin')
    report.mkdir(parents=True, exist_ok=False)
    bt = sdk/'build-tools/36.0.0'
    version = gate.read_gradle_version(ROOT/'app/build.gradle.kts')
    gate.parse_badging(gate.tool([str(bt/'aapt2'),'dump','badging',str(apk)], report/'badging.txt'),
                       version.version_name, version.version_code)
    gate.parse_signer(gate.tool([str(bt/'apksigner'),'verify','--verbose','--print-certs',str(apk)],
                               report/'signature.txt'), expected)
    gate.tool([str(bt/'zipalign'),'-v','-c','-P','16','4',str(apk)], report/'zipalign.txt')
    with zipfile.ZipFile(apk) as archive:
        require(archive.testzip() is None, 'Corrupt production APK')
        libraries = gate.check_apk_entries(archive, ROOT)
        def payload(z):
            return {n for n in z.namelist() if not re.fullmatch(
                r'META-INF/(MANIFEST\.MF|[^/]+\.(RSA|DSA|EC|SF))', n, re.I)}
        with zipfile.ZipFile(unsigned) as original:
            require(payload(archive) == payload(original), 'Signed APK payload inventory changed')
            for name in payload(original):
                require(archive.read(name) == original.read(name), f'Signed APK payload changed: {name}')
    result = {'sourceSha':source_sha(), 'package':'com.droidcortex.ai', 'versionName':'1.0.0',
              'versionCode':1, 'debuggable':False, 'certificateSha256':expected,
              'apkSha256':sha(apk), 'nativeLibraries':libraries, 'payloadMatchesQualifiedUnsigned':True,
              'runtimeScope':'Same qualified unsigned release payload, newly owner-signed; no physical-device claim'}
    write(report/'production-verification.json', result)
    return result

def package(inputs, apk, report, out):
    result = load(report/'production-verification.json')
    require(result['apkSha256'] == sha(apk) and result['sourceSha'] == source_sha(), 'Production verification is stale')
    require(result['payloadMatchesQualifiedUnsigned'], 'Qualified payload comparison is missing')
    android = inputs/'android'
    emulator = android/'verification-output/emulator'
    for filename, count in [('instrumentation.txt',14),('real-model-instrumentation.txt',4)]:
        text = (emulator/filename).read_text()
        require(f'OK ({count} tests)' in text and not any(s in text for s in
                ['FAILURES!!!','INSTRUMENTATION_FAILED','INSTRUMENTATION_STATUS_CODE: -3']), 'Android acceptance failed/skipped')
    suites = list(android.rglob('TEST-*.xml'))
    totals = {key:sum(int(ET.parse(p).getroot().get(key,'0')) for p in suites)
              for key in ['tests','failures','errors','skipped']}
    require(totals['tests'] > 0 and all(totals[k] == 0 for k in ['failures','errors','skipped']), 'JVM acceptance failed/skipped')
    native = (inputs/'native/verification.txt').read_text()
    require('RESULT: PASS' in native and f'Source HEAD: {source_sha()}' in native, 'Native evidence source/result mismatch')
    out.mkdir(parents=True, exist_ok=False)
    shutil.copyfile(apk, out/f'DroidCortex-{TAG}.apk')
    shutil.copyfile(inputs/'unsigned/source.zip', out/f'DroidCortex-Source-{TAG}.zip')
    shutil.copyfile(ROOT/'RELEASE_NOTES_v1.0.0.md', out/f'DroidCortex-{TAG}-RELEASE_NOTES.md')
    provenance = dict(result, qualification=load(inputs/'qualification.json'), jvm=totals,
                      androidUiFoldMigrationTests=14, androidNativeRepositoryTests=4,
                      androidEnvironment='Android 11 x86_64 with ARM64 translation; offline GGUF inference',
                      physicalDeviceQualified=False, productionKeyBackupCustodian='Owner')
    write(out/f'DroidCortex-{TAG}-PROVENANCE.json', provenance)
    with zipfile.ZipFile(out/f'DroidCortex-{TAG}-VERIFICATION.zip','x',zipfile.ZIP_DEFLATED) as z:
        directories = [('android',android),('native',inputs/'native'),('production',report)]
        if (inputs/'rehearsal').is_dir(): directories.append(('packaging-rehearsal',inputs/'rehearsal'))
        for name, directory in directories:
            for file in sorted(directory.rglob('*')):
                require(not file.is_symlink(), 'Symlink in evidence')
                if file.is_file():
                    require(file.suffix.lower() not in ['.apk','.p12','.jks','.keystore','.pfx'], 'Forbidden evidence payload')
                    z.write(file, (Path(name)/file.relative_to(directory)).as_posix())
    files = sorted(out.iterdir())
    (out/f'DroidCortex-{TAG}-SHA256SUMS.txt').write_text(''.join(f'{sha(p)}  {p.name}\n' for p in files))
    print('STABLE_PACKAGE_PASS production APK, exact source, evidence, release notes, provenance and SHA-256 checksums')

def main():
    p = argparse.ArgumentParser(description=__doc__)
    p.add_argument('command', choices=['stage','preflight','validate-input','verify','package'])
    p.add_argument('--out',type=Path); p.add_argument('--inputs',type=Path)
    p.add_argument('--apk',type=Path); p.add_argument('--report',type=Path)
    p.add_argument('--run-id'); p.add_argument('--sdk',type=Path,default=os.environ.get('ANDROID_HOME'))
    a = p.parse_args()
    if a.command == 'stage': stage(a.out)
    elif a.command == 'preflight': preflight(a.run_id,a.out)
    elif a.command == 'validate-input': validate_input(a.inputs,a.run_id,a.sdk)
    elif a.command == 'verify':
        fixture = load(a.inputs/'candidate.json')['fixtureCertificateSha256']
        verify_apk(a.apk,gate.production_signer(ROOT),fixture,a.sdk,a.report,a.inputs/'unsigned.apk')
    elif a.command == 'package': package(a.inputs,a.apk,a.report,a.out)

if __name__ == '__main__': main()
