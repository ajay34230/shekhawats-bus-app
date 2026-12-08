"""Catch trace IDs that have no documented state contract."""
import csv
import shutil
import subprocess
import sys
import tempfile
import unittest
from pathlib import Path


SOURCE = Path(__file__).resolve().parents[1]


class TraceStateTests(unittest.TestCase):
    def test_unknown_state_is_rejected_even_when_trace_columns_agree(self):
        with tempfile.TemporaryDirectory() as tmp:
            root = Path(tmp)
            for name in (
                'scripts/check-trace-links.py',
                'docs/blueprint/01_REQUIREMENTS_TRACE.csv',
                'docs/blueprint/05_SCREEN_CATALOG.csv',
                'docs/blueprint/06_ACTION_REGISTRY.csv',
                'docs/blueprint/08_STATE_MACHINES.md',
                'requirements/trace_links.tsv',
            ):
                dest = root / name
                dest.parent.mkdir(parents=True, exist_ok=True)
                shutil.copyfile(SOURCE / name, dest)
            shutil.copytree(SOURCE / 'docs/blueprint/screens', root / 'docs/blueprint/screens')

            link_path = root / 'requirements/trace_links.tsv'
            with link_path.open(newline='', encoding='utf-8') as stream:
                rows = list(csv.DictReader(stream, delimiter='\t'))
            rows[0]['state_id'] = 'NONEXISTENT_STATE'
            with link_path.open('w', newline='', encoding='utf-8') as stream:
                writer = csv.DictWriter(stream, fieldnames=rows[0], delimiter='\t')
                writer.writeheader()
                writer.writerows(rows)

            trace_path = root / 'docs/blueprint/01_REQUIREMENTS_TRACE.csv'
            with trace_path.open(newline='', encoding='utf-8') as stream:
                trace = list(csv.DictReader(stream))
            for row in trace:
                if row['requirement_id'] == rows[0]['requirement_id']:
                    row['state_id'] = 'NONEXISTENT_STATE'
            with trace_path.open('w', newline='', encoding='utf-8') as stream:
                writer = csv.DictWriter(stream, fieldnames=trace[0])
                writer.writeheader()
                writer.writerows(trace)

            result = subprocess.run([sys.executable, str(root / 'scripts/check-trace-links.py')],
                                    capture_output=True, text=True, check=False)
            self.assertNotEqual(result.returncode, 0, result.stdout)
            self.assertIn('NONEXISTENT_STATE', result.stderr)


if __name__ == '__main__':
    unittest.main()
