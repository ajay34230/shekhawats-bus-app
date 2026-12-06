# Master spec extraction — status

Source: `BusFleet_Pro_Freebuff_Complete_Master.txt` (342,237 chars / 343,423 bytes), which is a
container of **133 embedded original files** with a `NEW BLOCK INDEX` giving each file's original byte
size and SHA-256.

This folder holds those blocks extracted verbatim, so the repo owns the specification instead of
depending on a chat attachment.

## Method (verified, not assumed)

1. Read the master in bounded windows (16,000 chars) — never the whole file at once.
2. Extract each block between its `===== BEGIN FILE: x =====` / `===== END FILE: x =====` markers.
3. Check the extracted bytes against the index hash:
   `scripts/verify-spec-block.sh requirements/spec/blocks/<path> <sha256_from_index>`
4. Commit only blocks whose hash matches.

**Proof it works:** `START_HERE.txt` (1537 B, `0c74a67f…`) and `QUICK_RULES.txt` (1642 B, `d458042b…`)
both match the index exactly, so extraction is byte-exact and the index is a reliable oracle.

## Progress

| Blocks extracted | 2 of 133 |
|---|---|
| Verified by hash | 2 |
| Remaining | 131 |

Extracted: `START_HERE.txt`, `QUICK_RULES.txt`.

Remaining, in this order (normative first, reference prompts last):
`CONTROLLER.txt` (13,820 B) · `SMALL_PROMPT.txt` · `INDEX.tsv` · `rules/*` (23 blocks, ~59 KB) ·
`state_templates/*` (4) · `phases/B/B00–B44` (45) · `phases/D/D00–D52` (53) ·
`original_reference_only/*` (2, ~121 KB).

## Honest cost note

The attachment is only reachable through the model's context, so every block is paid for twice
(once to read it, once to write it). Realistic throughput is roughly 60–100 KB of source per turn; the
full 343 KB therefore needs about four more passes. The fastest alternative remains uploading the TXT
directly to `requirements/` via the GitHub web UI, which costs zero context.
