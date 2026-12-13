"""DroidCortex identity/heritage gates; no secrets or signing operations."""
from pathlib import Path
import hashlib,json,re
root=Path(__file__).resolve().parents[1]
for name,expected in json.loads((root/'docs/legacy/heritage-sha256.json').read_text()).items():
    assert hashlib.sha256((root/name).read_bytes()).hexdigest()==expected,name
readme=(root/'README.md').read_text()
memorial="""### In Loving Memory of Ashlan Haley Rapponotti

*June 21, 2003 – November 13, 2026*

For the beautiful woman who listened to my passions, believed in me, and made my world a happier place simply by being part of it.

Every creation, every discovery, and every milestone reached carries a piece of my heart dedicated to you.

**Forever loved. Forever missed. Forever remembered.** 💜
"""
assert readme.endswith(memorial),'Exact memorial must be final README section'
gradle=(root/'app/build.gradle.kts').read_text()
assert 'applicationId = "com.droidcortex.ai"' in gradle
assert 'versionName = "1.0.0"' in gradle
manifest=(root/'app/src/main/AndroidManifest.xml').read_text()
assert 'android:allowBackup="false"' in manifest
assert 'android:label="DroidCortex AI"' in manifest
assert '${applicationId}.workbench.artifacts' in manifest
print('GENESIS_PASS identity, heritage, exact memorial, private storage and provider authority')
