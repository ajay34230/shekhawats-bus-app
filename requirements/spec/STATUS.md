# Master specification extraction

All 133 original blocks from `BusFleet_Pro_Freebuff_Complete_Master.txt` are present under `blocks/`. Their SHA-256 hashes were checked against the source document’s NEW BLOCK INDEX. The source file is 343,546 bytes, SHA-256 `d1e54c10219d4dcedb8b775c46097779df421fb629b599bb20d7c3e5f7de835c`.

Run `cd requirements/spec/blocks && sha256sum -c ../MANIFEST.sha256` to verify the extracted files. This verifies extraction integrity, not the correctness of the specification or the app. Read relevant blocks as needed; the original blueprint and development gates still apply.
