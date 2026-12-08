#!/usr/bin/env python3
"""Exercise the shipped SQLite DDL and core history-preservation constraints."""
from pathlib import Path
import re
import sqlite3


source = Path(__file__).resolve().parents[1] / "app/src/main/java/com/shekhawat/busfleet/data/BusFleetDatabase.kt"
text = source.read_text(encoding="utf-8")
statements = re.findall(r'db\.execSQL\("""(.*?)"""\)', text, re.S)
statements += re.findall(r'db\.execSQL\("((?:[^"\\]|\\.)*)"\)', text)
db = sqlite3.connect(":memory:")
db.execute("PRAGMA foreign_keys=ON")
for statement in statements:
    db.execute(statement)

tables = [row[0] for row in db.execute(
    "SELECT name FROM sqlite_master WHERE type='table' AND name NOT LIKE 'sqlite_%'"
)]
assert len(tables) == 11, tables

db.execute("INSERT INTO routes(name,code,created_at) VALUES('Loop','L',1)")
route_id = db.execute("SELECT id FROM routes").fetchone()[0]
for name in ("Main", "Mid"):
    db.execute("INSERT INTO stops(name) VALUES(?)", (name,))
main_id, mid_id = [row[0] for row in db.execute("SELECT id FROM stops ORDER BY id")]
for position, stop_id in enumerate((main_id, mid_id, main_id)):
    db.execute("INSERT INTO route_stops(route_id,stop_id,position) VALUES(?,?,?)", (route_id, stop_id, position))

fare_columns = "route_id,from_stop_id,to_stop_id,from_position,to_position,amount_paise,active,effective_at,created_at"
fare = (route_id, main_id, mid_id, 0, 1, 100, 1, 1, 1)
db.execute(f"INSERT INTO fares({fare_columns}) VALUES(?,?,?,?,?,?,?,?,?)", fare)
db.execute("UPDATE fares SET active=0 WHERE route_id=? AND from_position=0 AND to_position=1 AND active=1", (route_id,))
db.execute(f"INSERT INTO fares({fare_columns}) VALUES(?,?,?,?,?,?,?,?,?)", (*fare[:5], 120, 1, 2, 2))
assert db.execute("SELECT amount_paise,active FROM fares ORDER BY id").fetchall() == [(100, 0), (120, 1)]

ticket_columns = (
    "serial,idempotency_key,route_id,from_stop_id,to_stop_id,from_position,to_position,"
    "route_name_snapshot,from_name_snapshot,to_name_snapshot,passenger_count,unit_fare_paise,"
    "total_paise,payment_method,payment_status,created_at"
)
ticket = ("T-1", "once", route_id, main_id, mid_id, 0, 1, "Loop", "Main", "Mid", 1, 120, 120, "CASH", "PAID", 3)
db.execute(f"INSERT INTO tickets({ticket_columns}) VALUES({','.join('?' for _ in ticket)})", ticket)
db.execute("UPDATE stops SET name='Renamed' WHERE id=?", (main_id,))
assert db.execute("SELECT from_name_snapshot FROM tickets WHERE serial='T-1'").fetchone()[0] == "Main"
assert db.execute("SELECT COUNT(*) FROM route_stops WHERE route_id=? AND stop_id=?", (route_id, main_id)).fetchone()[0] == 2

record_id = db.execute(
    "INSERT INTO financial_records(record_type,source_type,source_id,amount_paise,status,occurred_at,created_at,note) "
    "VALUES('INCOME','MANUAL_INCOME',99,500,'POSTED',4,4,'test')"
).lastrowid
db.execute("UPDATE financial_records SET status='REVERSED' WHERE id=?", (record_id,))
db.execute(
    "INSERT INTO financial_records(record_type,source_type,source_id,amount_paise,status,occurred_at,created_at,reverses_id,note) "
    "VALUES('EXPENSE','REVERSAL',?,500,'POSTED',5,5,?,'correction')", (record_id, record_id)
)
assert db.execute("SELECT status FROM financial_records WHERE id=?", (record_id,)).fetchone()[0] == "REVERSED"
assert db.execute("SELECT COUNT(*) FROM financial_records WHERE reverses_id=?", (record_id,)).fetchone()[0] == 1
try:
    db.execute(
        "INSERT INTO financial_records(record_type,source_type,source_id,amount_paise,status,occurred_at,created_at,reverses_id) "
        "VALUES('EXPENSE','REVERSAL',?,500,'POSTED',6,6,?)", (record_id, record_id)
    )
except sqlite3.IntegrityError:
    pass
else:
    raise AssertionError("A financial record accepted a second correction")

ticket_id = db.execute(
    f"INSERT INTO tickets({ticket_columns}) VALUES({','.join('?' for _ in ticket)})",
    ("T-2", "once-2", route_id, main_id, mid_id, 0, 1, "Loop", "Main", "Mid", 1, 120, 120, "CASH", "PAID", 7),
).lastrowid
root_record = db.execute(
    "INSERT INTO financial_records(record_type,source_type,source_id,amount_paise,status,occurred_at,created_at) "
    "VALUES('INCOME','TICKET',?,120,'POSTED',7,7)", (ticket_id,)
).lastrowid
db.execute("UPDATE financial_records SET status='REVERSED' WHERE id=?", (root_record,))
first_reversal = db.execute(
    "INSERT INTO financial_records(record_type,source_type,source_id,amount_paise,status,occurred_at,created_at,reverses_id) "
    "VALUES('EXPENSE','REVERSAL',?,120,'POSTED',8,8,?)", (root_record, root_record)
).lastrowid
db.execute("UPDATE tickets SET payment_status='VOIDED' WHERE id=?", (ticket_id,))
db.execute("UPDATE financial_records SET status='REVERSED' WHERE id=?", (first_reversal,))
db.execute(
    "INSERT INTO financial_records(record_type,source_type,source_id,amount_paise,status,occurred_at,created_at,reverses_id) "
    "VALUES('INCOME','REVERSAL',?,120,'POSTED',9,9,?)", (first_reversal, first_reversal)
)
db.execute("UPDATE tickets SET payment_status='PAID' WHERE id=?", (ticket_id,))
assert db.execute("SELECT payment_status FROM tickets WHERE id=?", (ticket_id,)).fetchone()[0] == "PAID"
print("PASS: SQLite schema, loop stops, fare revisions, ticket snapshots and reversal chain constraints")
