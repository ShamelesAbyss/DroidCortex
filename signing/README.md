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
The owner has authorized v1.0.0 Genesis publication only after permanent identity
verification. Until the public pin and protected secrets are provisioned and the
owner-approved stable workflow passes, no public release/tag may be created.
See docs/STABLE_RELEASE.md. Disposable identities remain test-only.
