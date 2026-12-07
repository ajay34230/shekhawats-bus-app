# Master specification extraction — status

The complete uploaded `BusFleet_Pro_Freebuff_Complete_Master.txt` is saved alongside this file.
Its NEW BLOCK INDEX records 133 embedded files, their original byte sizes and SHA-256 hashes.
The blocks are available under `blocks/` for bounded, phase-by-phase reading.

## Verification

`python3 scripts/verify-master-spec.py` compares every extracted file with the byte size and
SHA-256 in the master index and checks that all 133 indexed blocks exist. The two previously
committed blocks were checked against the upload before extraction; neither was overwritten
with different content. Extraction verifies source integrity, not requirement coverage or
the completion of any blueprint or development phase.

Runtime and device testing remain separate, pending checks.
