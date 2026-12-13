# History inspection before public visibility

At successor commit 37e5f50, all locally reachable history (64 commits, including
preserved heritage branches/tags) was checked before the owner's public-visibility
correction was applied. Gitleaks 8.30.1, checksum-verified official binary, scanned
111.40 MB with `--all --full-history -m` (63 commits with diff content). Eight
candidates were inspected: four deterministic JVM fixture tokens/references, an
upstream multimodal test input, a localhost documentation example, and two xxhash
vector-math expressions. No actual credential was identified.

A complementary pass inspected 5,364 distinct historical blobs, sensitive filenames,
JKS file headers and filenames in six ZIP containers. No signing stores or sensitive
file candidates were found. No history was rewritten and no secret was extracted.
The repository was then made public at the owner's explicit instruction. Original
NYX remains public at main 633ba94. This is scoped secret-detection evidence, not
a guarantee that any automated scanner can identify every conceivable secret.
