#!/usr/bin/env python3
"""Structural audit of the partial blueprint QA matrix; not an Android test."""

import csv
from pathlib import Path
import re
import sys

ROOT = Path(__file__).resolve().parents[1]
MATRIX = ROOT / "docs/blueprint/16_QA_MATRIX.csv"
SCOPED_SOURCES = {
    "POS": "docs/blueprint/screens/S-C-02.md",
    "SET": "docs/blueprint/screens/S-FIN-05.md",
    "PQ": "docs/blueprint/screens/S-PRINT-01.md",
    "REP": "docs/blueprint/11_REPORTS_AND_ACCOUNTING_UX.md",
    "TKT": "docs/blueprint/12_TICKETING_PRINTING_UX.md",
}
REQUIRED = {
    "test_id", "requirement_id", "action_id", "state_id", "role",
    "prerequisites", "steps", "expected_ui", "expected_data", "negative_tests",
    "offline", "accessibility", "device", "evidence", "result", "source_spec",
}


def main() -> int:
    errors = []
    with MATRIX.open(newline="", encoding="utf-8") as stream:
        reader = csv.DictReader(stream)
        if reader.fieldnames is None or not REQUIRED.issubset(reader.fieldnames):
            print("QA matrix has missing required columns")
            return 1
        rows = list(reader)

    candidate_ids = set()
    for path in (ROOT / "requirements/trace_review").glob("*.tsv"):
        with path.open(encoding="utf-8") as stream:
            candidate_ids.update(row[0] for row in csv.reader(stream, delimiter="\t") if row)
    with (ROOT / "docs/blueprint/06_ACTION_REGISTRY.csv").open(newline="", encoding="utf-8") as stream:
        action_ids = {row["action_id"] for row in csv.DictReader(stream)}
    with (ROOT / "requirements/trace_links.tsv").open(newline="", encoding="utf-8") as stream:
        exact_links = {
            (row["requirement_id"], row["action_id"], row["state_id"], row["acceptance_test_id"])
            for row in csv.DictReader(stream, delimiter="\t")
        }

    seen = set()
    for line, row in enumerate(rows, start=2):
        tid = row["test_id"]
        if not tid or tid in seen:
            errors.append(f"line {line}: empty/duplicate test ID {tid!r}")
        seen.add(tid)
        missing = [key for key in REQUIRED if not row.get(key)]
        if missing:
            errors.append(f"line {line}: blank cells {sorted(missing)}")
        if row["requirement_id"] not in candidate_ids:
            errors.append(f"line {line}: missing candidate {row['requirement_id']}")
        if row["action_id"] != "UNREGISTERED" and row["action_id"] not in action_ids:
            errors.append(f"line {line}: missing action {row['action_id']}")
        if row["action_id"] == "UNREGISTERED" and row["result"] != "DRAFT_UNLINKED":
            errors.append(f"line {line}: unregistered action must remain DRAFT_UNLINKED")
        if row["result"] == "PLANNED" and (
            row["requirement_id"], row["action_id"], row["state_id"], tid
        ) not in exact_links:
            errors.append(f"line {line}: PLANNED row has no matching draft trace link")
        if row["result"] not in {"PLANNED", "DRAFT_UNLINKED", "BLOCKED", "PASS", "FAIL"}:
            errors.append(f"line {line}: unknown result {row['result']}")
        if row["result"] in {"PASS", "FAIL"} and row["evidence"] == "NOT_RUN":
            errors.append(f"line {line}: claimed result lacks execution evidence")
        source = ROOT / row["source_spec"]
        if not source.is_file():
            errors.append(f"line {line}: source spec missing {row['source_spec']}")
        elif not re.search(r"^\|\s*" + re.escape(tid) + r"\s*\|", source.read_text(encoding="utf-8"), re.M):
            errors.append(f"line {line}: source spec has no {tid} table row")

    scoped_ids = set()
    for prefix, path in SCOPED_SOURCES.items():
        source = (ROOT / path).read_text(encoding="utf-8")
        scoped_ids.update(re.findall(r"^\|\s*(" + prefix + r"-\d+)\s*\|", source, re.M))
    missing = scoped_ids - seen
    if missing:
        errors.append(f"missing scenario IDs from five scoped drafts: {sorted(missing)}")

    for error in errors:
        print(error)
    linked = sum(row["result"] == "PLANNED" for row in rows)
    print(f"{len(rows)}/{len(scoped_ids)} scoped QA scenarios indexed; {linked} draft trace-linked; {len(errors)} structural errors; no runtime test implied")
    return int(bool(errors))


if __name__ == "__main__":
    sys.exit(main())
