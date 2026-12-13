# Owner-controlled production identity

No production key or certificate pin has been provisioned. Only the owner may generate
and retain that key and its encrypted offline backups. Follow docs/OWNER_SIGNING.txt.
After owner verification, commit only production-certificate.sha256 (64 lowercase
hex digits from public DER certificate). Missing/invalid pins fail production checks.
The legacy NYX certificate is not the DroidCortex production identity.

Production release workflows must use a protected release environment with the
owner as reviewer and administrator bypass disabled. Ordinary qualification has
contents:read and no production secrets. CI test keys are disposable and temporary.
Do not run inherited NYX protected-signing/release scripts for this successor.
Publication is not authorized. Source and test artifacts are development evidence.
