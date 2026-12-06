# Requirements source

Binding specification: **`BusFleet_Pro_Freebuff_Complete_Master.txt`** (343,423 bytes, 133 blocks).

It is a container of the original phase pack, not a prompt. It is read in bounded slices using its
own block index (B00 = lines 743–750, each card 7 body lines, stride 11; D00 = 1238–1245).

## Upload state — action needed

The master TXT was supplied to the assistant as extracted chat text, not as a file on disk. Copying
~343 KB through the chat context twice (in and out) would consume the budget the phases need, so the
file is **not committed here yet**.

To place it in this repository, pick either:

1. **Fastest** — GitHub → this repo → *Add file* → *Upload files* → drop
   `BusFleet_Pro_Freebuff_Complete_Master.txt` at `requirements/`, commit. Done in under a minute.
2. Ask the assistant to stream it in bounded chunks across several turns (~20 KB per turn) and commit
   each chunk until the file is complete.

Until it lands, this folder carries the derived, clause-level artefacts:
`REQUIREMENTS.tsv`, `ROLE_MATRIX.md`, `OPEN_QUESTIONS.md`, `PHASE_MAP.tsv`.
