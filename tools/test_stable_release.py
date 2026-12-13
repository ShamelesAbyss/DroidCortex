"""Policy regressions plus real APK gates using disposable synthetic signing only."""
import copy
import hashlib
import os
from pathlib import Path
import subprocess
import tempfile
import unittest

import stable_release as release

class QualificationPolicyTests(unittest.TestCase):
    def test_only_exact_successful_main_qualification_is_accepted(self):
        source = 'a'*40
        data = {'id':123,'repository':{'full_name':release.REPO},'path':'.github/workflows/genesis.yml',
                'event':'push','head_branch':'main','head_sha':source,'status':'completed','conclusion':'success'}
        jobs = {'jobs':[{'name':name,'conclusion':'success'} for name in ['native','emulator','production-gates']]}
        release.check_run(data,jobs,source,'123')
        for key, value in [('event','pull_request'),('head_branch','genesis/cortex-engine'),
                           ('head_sha','b'*40),('conclusion','failure'),('path','.github/workflows/other.yml')]:
            bad = copy.deepcopy(data); bad[key] = value
            with self.subTest(key=key), self.assertRaises(ValueError): release.check_run(bad,jobs,source,'123')
        bad_jobs = copy.deepcopy(jobs); bad_jobs['jobs'][1]['conclusion'] = 'cancelled'
        with self.assertRaises(ValueError): release.check_run(data,bad_jobs,source,'123')

@unittest.skipUnless(os.environ.get('ANDROID_HOME'), 'Real APK gates require pinned Android SDK/build outputs')
class RealProductionApkGateTests(unittest.TestCase):
    def test_real_signed_release_accepts_correct_identity_and_rejects_fixture_wrong_pin_debug_and_changed_payload(self):
        sdk = Path(os.environ['ANDROID_HOME']); bt = sdk/'build-tools/36.0.0'
        root = release.ROOT
        unsigned = root/'app/build/outputs/apk/release/app-release-unsigned.apk'
        fixture = release.load(root/'verification-output/ci/artifact-checks/artifact-verification.json')['signerSha256']
        with tempfile.TemporaryDirectory(prefix='cortex-synthetic-production-',dir=os.environ.get('RUNNER_TEMP')) as tmp:
            out = Path(tmp); store = out/'synthetic.p12'; cert = out/'synthetic.der'
            def run(args): subprocess.run(args,check=True,stdout=subprocess.DEVNULL,stderr=subprocess.PIPE)
            run(['keytool','-genkeypair','-storetype','PKCS12','-keystore',str(store),'-alias','droidcortex-release',
                 '-keyalg','RSA','-keysize','2048','-validity','2','-dname','CN=DISPOSABLE production gate test',
                 '-storepass','synthetic-test-only','-keypass','synthetic-test-only'])
            run(['keytool','-exportcert','-storetype','PKCS12','-keystore',str(store),'-alias','droidcortex-release',
                 '-storepass','synthetic-test-only','-file',str(cert)])
            expected = hashlib.sha256(cert.read_bytes()).hexdigest()
            signed = out/'synthetic-release.apk'
            run([str(bt/'apksigner'),'sign','--alignment-preserved','true','--ks',str(store),
                 '--ks-key-alias','droidcortex-release','--ks-pass','pass:synthetic-test-only',
                 '--key-pass','pass:synthetic-test-only','--out',str(signed),str(unsigned)])
            result = release.verify_apk(signed,expected,fixture,sdk,out/'positive',unsigned)
            self.assertFalse(result['debuggable']); self.assertTrue(result['payloadMatchesQualifiedUnsigned'])
            for name, apk, pin, forbidden, original in [
                ('wrong-pin',signed,'0'*64,fixture,unsigned),
                ('fixture-key',root/'app/build/outputs/apk/release/cortex-test-release.apk',fixture,fixture,unsigned),
                ('debug-apk',root/'app/build/outputs/apk/debug/app-debug.apk',expected,fixture,unsigned),
                ('wrong-payload',signed,expected,fixture,root/'app/build/outputs/apk/debug/app-debug.apk')]:
                with self.subTest(name=name), self.assertRaises((ValueError,release.gate.CheckError)):
                    release.verify_apk(apk,pin,forbidden,sdk,out/name,original)

if __name__ == '__main__': unittest.main()
