#!/usr/bin/env bash
# Verify one extracted spec block against the SHA-256 published in the master TXT's NEW BLOCK INDEX.
# The index covers ORIGINAL bytes (UTF-8, LF). Extraction from the merged TXT reproduces them exactly.
# Usage: scripts/verify-spec-block.sh path/to/block <expected_sha256>
set -u
f="${1:?usage: verify-spec-block.sh <file> <expected_sha256>}"
want="${2:?usage: verify-spec-block.sh <file> <expected_sha256>}"
got=$(sha256sum "$f" | cut -d' ' -f1)
bytes=$(wc -c < "$f" | tr -d ' ')
if [ "$got" = "$want" ]; then
  echo "OK   $f  bytes=$bytes  sha256=$got"
  exit 0
fi
echo "FAIL $f  bytes=$bytes"
echo "     got      $got"
echo "     expected $want"
# CRLF variants do not match the index; a mismatch means the block was mis-transcribed.
exit 1
