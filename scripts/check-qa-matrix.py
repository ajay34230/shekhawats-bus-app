#!/usr/bin/env python3
"""Structural audit of the partial blueprint QA matrix; not an Android test."""

import csv
from pathlib import Path
import re
import sys

ROOT = Path(__file__).resolve().parents[1]
MATRIX = ROOT / "docs/blueprint/16_QA_MATRIX.csv"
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
        if row["result"] not in {"PLANNED", "DRAFT_UNLINKED", "BLOCKED", "PASS", "FAIL"}:
            errors.append(f"line {line}: unknown result {row['result']}")
        if row["result"] in {"PASS", "FAIL"} and row["evidence"] == "NOT_RUN":
            errors.append(f"line {line}: claimed result lacks execution evidence")
        source = ROOT / row["source_spec"]
        if not source.is_file():
            errors.append(f"line {line}: source spec missing {row['source_spec']}")
        elif not re.search(r"^\|\s*" + re.escape(tid) + r"\s*\|", source.read_text(encoding="utf-8"), re.M):
            errors.append(f"line {line}: source spec has no {tid} table row")

    for error in errors:
        print(error)
    print(f"{len(rows)} QA scenarios indexed; {len(errors)} structural errors; no runtime test implied")
    return int(bool(errors))


if __name__ == "__main__":
    sys.exit(main())
