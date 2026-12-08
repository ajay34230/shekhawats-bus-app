package com.shekhawat.busfleet.data

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

/** Versioned, device-local store. It intentionally has no network or cloud dependency. */
internal class BusFleetDatabase(context: Context) : SQLiteOpenHelper(context, "busfleet.db", null, 1) {
    override fun onConfigure(db: SQLiteDatabase) {
        super.onConfigure(db)
        db.setForeignKeyConstraintsEnabled(true)
    }

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL("""CREATE TABLE routes (
            id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT NOT NULL, code TEXT NOT NULL UNIQUE,
            active INTEGER NOT NULL DEFAULT 1, created_at INTEGER NOT NULL)""")
        db.execSQL("""CREATE TABLE buses (
            id INTEGER PRIMARY KEY AUTOINCREMENT, fleet_number TEXT NOT NULL UNIQUE,
            registration TEXT NOT NULL UNIQUE, make_model TEXT NOT NULL DEFAULT '',
            status TEXT NOT NULL DEFAULT 'ACTIVE', notes TEXT NOT NULL DEFAULT '', created_at INTEGER NOT NULL)""")
        db.execSQL("""CREATE TABLE stops (
            id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT NOT NULL, alias TEXT NOT NULL DEFAULT '',
            archived INTEGER NOT NULL DEFAULT 0)""")
        db.execSQL("CREATE UNIQUE INDEX idx_active_stop_name ON stops(name COLLATE NOCASE) WHERE archived=0")
        db.execSQL("""CREATE TABLE route_stops (
            route_id INTEGER NOT NULL REFERENCES routes(id), stop_id INTEGER NOT NULL REFERENCES stops(id),
            position INTEGER NOT NULL, PRIMARY KEY(route_id, position))""")
        db.execSQL("""CREATE TABLE fares (
            id INTEGER PRIMARY KEY AUTOINCREMENT, route_id INTEGER NOT NULL REFERENCES routes(id),
            from_stop_id INTEGER NOT NULL REFERENCES stops(id), to_stop_id INTEGER NOT NULL REFERENCES stops(id),
            from_position INTEGER NOT NULL, to_position INTEGER NOT NULL,
            amount_paise INTEGER NOT NULL CHECK(amount_paise >= 0), active INTEGER NOT NULL DEFAULT 1,
            effective_at INTEGER NOT NULL, created_at INTEGER NOT NULL)""")
        db.execSQL("""CREATE TABLE tickets (
            id INTEGER PRIMARY KEY AUTOINCREMENT, serial TEXT NOT NULL UNIQUE, idempotency_key TEXT NOT NULL UNIQUE,
            route_id INTEGER NOT NULL REFERENCES routes(id), from_stop_id INTEGER NOT NULL REFERENCES stops(id),
            to_stop_id INTEGER NOT NULL REFERENCES stops(id), from_position INTEGER NOT NULL, to_position INTEGER NOT NULL,
            route_name_snapshot TEXT NOT NULL, from_name_snapshot TEXT NOT NULL, to_name_snapshot TEXT NOT NULL,
            passenger_count INTEGER NOT NULL CHECK(passenger_count > 0),
            unit_fare_paise INTEGER NOT NULL CHECK(unit_fare_paise >= 0), total_paise INTEGER NOT NULL CHECK(total_paise >= 0),
            payment_method TEXT NOT NULL, payment_status TEXT NOT NULL, created_at INTEGER NOT NULL)""")
        db.execSQL("""CREATE TABLE expenses (
            id INTEGER PRIMARY KEY AUTOINCREMENT, category TEXT NOT NULL, description TEXT NOT NULL,
            amount_paise INTEGER NOT NULL CHECK(amount_paise > 0), occurred_at INTEGER NOT NULL,
            created_at INTEGER NOT NULL, reversed_by INTEGER REFERENCES expenses(id))""")
        db.execSQL("""CREATE TABLE financial_records (
            id INTEGER PRIMARY KEY AUTOINCREMENT, record_type TEXT NOT NULL,
            source_type TEXT NOT NULL, source_id INTEGER NOT NULL, amount_paise INTEGER NOT NULL CHECK(amount_paise >= 0),
            status TEXT NOT NULL, occurred_at INTEGER NOT NULL, created_at INTEGER NOT NULL,
            reverses_id INTEGER REFERENCES financial_records(id), note TEXT NOT NULL DEFAULT '')""")
        db.execSQL("CREATE UNIQUE INDEX idx_financial_source ON financial_records(source_type,source_id,record_type)")
        db.execSQL("CREATE UNIQUE INDEX idx_financial_reversal ON financial_records(reverses_id) WHERE reverses_id IS NOT NULL")
        db.execSQL("""CREATE TABLE cashbook_entries (
            id INTEGER PRIMARY KEY AUTOINCREMENT, entry_type TEXT NOT NULL, source_type TEXT NOT NULL,
            source_id INTEGER NOT NULL, amount_paise INTEGER NOT NULL CHECK(amount_paise > 0), direction TEXT NOT NULL CHECK(direction IN ('IN','OUT')),
            occurred_at INTEGER NOT NULL, created_at INTEGER NOT NULL, note TEXT NOT NULL DEFAULT '')""")
        db.execSQL("""CREATE TABLE reminders (
            id INTEGER PRIMARY KEY AUTOINCREMENT, title TEXT NOT NULL, due_at INTEGER NOT NULL,
            notes TEXT NOT NULL DEFAULT '', completed_at INTEGER, deleted_at INTEGER, created_at INTEGER NOT NULL)""")
        db.execSQL("""CREATE TABLE settings (
            setting_key TEXT PRIMARY KEY, setting_value TEXT NOT NULL)""")
        db.execSQL("CREATE INDEX idx_tickets_created ON tickets(created_at)")
        db.execSQL("CREATE INDEX idx_expenses_occurred ON expenses(occurred_at)")
        db.execSQL("CREATE INDEX idx_fares_segment ON fares(route_id,from_position,to_position,active)")
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        // Future releases add explicit, data-preserving migrations here. Never drop accounting data.
        error("No migration path from database version $oldVersion to $newVersion")
    }
}
