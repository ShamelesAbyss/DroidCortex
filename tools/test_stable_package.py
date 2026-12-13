"""Rehearse all stable assets with actual qualified inputs and a disposable key.

Never publishes, creates a tag, reads production secrets or persists fixture keys/APKs.
"""
import argparse
import hashlib
import os
from pathlib import Path
import subprocess
import tempfile
import zipfile

import stable_release as release

p = argparse.ArgumentParser(description=__doc__)
p.add_argument('inputs',type=Path)
a = p.parse_args()
os.umask(0o077)
inputs = a.inputs
source = release.source_sha()
release.gate.verify_source(release.ROOT,inputs/'unsigned/source.zip')
candidate = release.load(inputs/'unsigned/candidate.json')
release.require(candidate['sourceSha'] == source and candidate['qualificationRun'] == int(os.environ['GITHUB_RUN_ID']),
                'Rehearsal input source/run mismatch')
unsigned = inputs/'unsigned/unsigned.apk'
release.require(release.sha(unsigned) == candidate['unsignedSha256'], 'Rehearsal unsigned hash mismatch')
release.write(inputs/'qualification.json',{'sourceSha':source,'qualificationRun':int(os.environ['GITHUB_RUN_ID']),
              'scope':'Disposable packaging rehearsal within the still-running qualification; not production authorization'})
with tempfile.TemporaryDirectory(prefix='cortex-package-rehearsal-',dir=os.environ['RUNNER_TEMP']) as temp:
    directory = Path(temp)
    store = directory/'disposable.p12'; certificate = directory/'public.der'
    def run(argv): subprocess.run(argv,check=True,stdout=subprocess.DEVNULL,stderr=subprocess.PIPE)
    run(['keytool','-genkeypair','-storetype','PKCS12','-keystore',str(store),'-alias','droidcortex-release',
         '-keyalg','RSA','-keysize','2048','-validity','2','-dname','CN=DISPOSABLE packaging rehearsal',
         '-storepass','synthetic-test-only','-keypass','synthetic-test-only'])
    run(['keytool','-exportcert','-storetype','PKCS12','-keystore',str(store),'-alias','droidcortex-release',
         '-storepass','synthetic-test-only','-file',str(certificate)])
    expected = hashlib.sha256(certificate.read_bytes()).hexdigest()
    apk = directory/'synthetic.apk'; bt = Path(os.environ['ANDROID_HOME'])/'build-tools/36.0.0'
    run([str(bt/'apksigner'),'sign','--alignment-preserved','true','--ks',str(store),
         '--ks-key-alias','droidcortex-release','--ks-pass','pass:synthetic-test-only',
         '--key-pass','pass:synthetic-test-only','--out',str(apk),str(unsigned)])
    release.verify_apk(apk,expected,candidate['fixtureCertificateSha256'],Path(os.environ['ANDROID_HOME']),directory/'report',unsigned)
    release.package(inputs,apk,directory/'report',directory/'delivery')
    assets = {f.name for f in (directory/'delivery').iterdir()}
    release.require(assets == {f'DroidCortex-{release.TAG}.apk',f'DroidCortex-Source-{release.TAG}.zip',
        f'DroidCortex-{release.TAG}-PROVENANCE.json',f'DroidCortex-{release.TAG}-VERIFICATION.zip',
        f'DroidCortex-{release.TAG}-RELEASE_NOTES.md',f'DroidCortex-{release.TAG}-SHA256SUMS.txt'}, 'Unexpected release assets')
    for line in (directory/'delivery'/f'DroidCortex-{release.TAG}-SHA256SUMS.txt').read_text().splitlines():
        digest,name = line.split('  ',1)
        release.require(release.sha(directory/'delivery'/name) == digest, 'Delivery hash mismatch')
    with zipfile.ZipFile(directory/'delivery'/f'DroidCortex-{release.TAG}-VERIFICATION.zip') as archive:
        release.require(archive.testzip() is None and not any(n.endswith(('.apk','.p12','.keystore')) for n in archive.namelist()),
                        'Unsafe/corrupt verification archive')
print('STABLE_PACKAGING_REHEARSAL_PASS exact unsigned/source, real JVM/native/Android evidence, synthetic signature, six assets and all checksums; no publication')
