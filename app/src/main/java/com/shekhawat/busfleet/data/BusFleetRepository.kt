package com.shekhawat.busfleet.data

import android.content.Context
import androidx.room.withTransaction
import com.shekhawat.busfleet.domain.LocalEntry
import com.shekhawat.busfleet.domain.FeatureModule
import com.shekhawat.busfleet.domain.RouteStopOrder
import com.shekhawat.busfleet.domain.isArchived
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

data class AppSettings(
    val businessName: String = "BusFleet Pro",
    val businessDayCutoff: String = "",
    val financialYearStart: String = "",
    val languageKey: String = "en",
    val openingCashBalancePaise: Long? = null,
    val openingCashDate: String = "",
)

class BusFleetRepository(context: Context) {
    private val appContext = context.applicationContext
    private val prefs = appContext.getSharedPreferences("busfleet_local_v1", Context.MODE_PRIVATE)
    private val database = BusFleetDatabase.get(appContext)
    private val entriesDao = database.entryDao()

    fun observeEntries(): Flow<List<LocalEntry>> = entriesDao.observeAll().map { rows -> rows.map(LocalEntryEntity::toDomain) }

    /** Imports old JSON records once. Repeating after a crash is safe because IDs are stable. */
    suspend fun migrateLegacyEntriesIfNeeded() = withContext(Dispatchers.IO) {
        if (prefs.getBoolean(KEY_MIGRATED, false)) return@withContext
        val legacyEntries = readLegacyEntries()
        database.withTransaction {
            val existingIds = entriesDao.getAllOnce().mapTo(HashSet(), LocalEntryEntity::id)
            val notYetMigrated = legacyEntries.filter { existingIds.add(it.id) }
            entriesDao.upsertAll(notYetMigrated.map(LocalEntryEntity::from))
        }
        check(prefs.edit().putBoolean(KEY_MIGRATED, true).commit()) {
            "Saved information was copied, but setup could not finish. Please reopen the app."
        }
    }

    suspend fun upsert(entry: LocalEntry) = entriesDao.upsert(LocalEntryEntity.from(entry))

    /** Renames a stop and updates all name-based route/fare/income references atomically. */
    suspend fun renameStop(original: LocalEntry, updated: LocalEntry) {
        require(original.moduleKey == FeatureModule.STOPS.key && updated.moduleKey == FeatureModule.STOPS.key && original.id == updated.id) {
            "Only an existing stop can be renamed."
        }
        val oldName = original.fields["name"].orEmpty().trim()
        val newName = updated.fields["name"].orEmpty().trim()
        require(oldName.isNotBlank() && newName.isNotBlank()) { "Enter a stop name." }
        database.withTransaction {
            val savedStop = entriesDao.findById(original.id)?.toDomain()
                ?: error("This stop is no longer available.")
            require(savedStop.moduleKey == FeatureModule.STOPS.key) { "This record is not a stop." }
            require(savedStop.fields["name"].orEmpty().trim().equals(oldName, ignoreCase = true)) {
                "This stop changed while it was open. Close it and reopen the latest record."
            }
            val savedName = savedStop.fields["name"].orEmpty().trim()
            val allEntries = entriesDao.getAllOnce().map(LocalEntryEntity::toDomain)
            require(allEntries.none { entry ->
                entry.moduleKey == FeatureModule.STOPS.key && entry.id != original.id && !entry.isArchived() &&
                    entry.fields["name"].orEmpty().trim().equals(newName, ignoreCase = true)
            }) { "A stop with this name is already saved." }
            if (savedName == newName) {
                entriesDao.upsert(LocalEntryEntity.from(updated.copy(fields = updated.fields + ("name" to newName))))
                return@withTransaction
            }
            val renamedRows = allEntries.mapNotNull { entry ->
                if (entry.id == original.id) return@mapNotNull updated.copy(fields = updated.fields + ("name" to newName))
                val mutableFields = entry.fields.toMutableMap()
                var changed = false
                fun replaceField(key: String) {
                    val value = mutableFields[key] ?: return
                    val replacement = value.replaceStopName(savedName, newName)
                    if (replacement != value) {
                        mutableFields[key] = replacement
                        changed = true
                    }
                }
                when (entry.moduleKey) {
                    FeatureModule.ROUTES.key -> {
                        replaceField("origin")
                        replaceField("destination")
                        val stopsKey = "stops"
                        val routeStops = RouteStopOrder.parse(mutableFields[stopsKey].orEmpty())
                        val renamedStops = RouteStopOrder.encode(routeStops.map { it.replaceStopName(savedName, newName) })
                        if (routeStops.any { it.equals(savedName, ignoreCase = true) }) {
                            mutableFields[stopsKey] = renamedStops
                            changed = true
                        }
                    }
                    FeatureModule.FARES.key, FeatureModule.INCOME.key -> {
                        replaceField("origin")
                        replaceField("destination")
                    }
                    "adjustment" -> if (entry.fields["adjustmentType"] == FeatureModule.INCOME.key) {
                        replaceField("origin")
                        replaceField("destination")
                    }
                    else -> Unit
                }
                if (!changed) null else entry.copy(fields = mutableFields)
            }
            entriesDao.upsertAll(renamedRows.map(LocalEntryEntity::from))
        }
    }

    suspend fun add(entry: LocalEntry) = entriesDao.insert(LocalEntryEntity.from(entry))

    suspend fun removeMaster(id: String) = entriesDao.deleteById(id)

    fun createBackupJson(entries: List<LocalEntry>): String {
        val records = JSONArray()
        entries.forEach { entry ->
            val fields = JSONObject()
            entry.fields.forEach { (key, value) -> fields.put(key, value) }
            records.put(JSONObject()
                .put("id", entry.id)
                .put("moduleKey", entry.moduleKey)
                .put("fields", fields)
                .put("createdAtMillis", entry.createdAtMillis)
                .put("amountPaise", entry.amountPaise ?: JSONObject.NULL)
                .put("reversalOf", entry.reversalOf ?: JSONObject.NULL))
        }
        return JSONObject()
            .put("format", BACKUP_FORMAT)
            .put("version", BACKUP_VERSION)
            .put("createdAtMillis", System.currentTimeMillis())
            .put("entries", records)
            .toString()
    }

    /** Imports only records with IDs not already present; existing local rows are never overwritten. */
    suspend fun restoreBackupJson(raw: String): Int {
        require(raw.toByteArray(Charsets.UTF_8).size <= MAX_BACKUP_BYTES) { "The backup file is larger than 25 MB." }
        val imported = parseBackupEntries(raw)
        return database.withTransaction {
            var added = 0
            imported.forEach { entry ->
                if (entriesDao.findById(entry.id) == null) {
                    entriesDao.insert(LocalEntryEntity.from(entry))
                    added += 1
                }
            }
            added
        }
    }

    private fun parseBackupEntries(raw: String): List<LocalEntry> {
        val root = runCatching { JSONObject(raw) }.getOrElse { error("This is not a valid BusFleet backup file.") }
        require(root.optString("format") == BACKUP_FORMAT && root.optInt("version", -1) == BACKUP_VERSION) {
            "This backup file is not supported by this version of BusFleet."
        }
        val records = root.optJSONArray("entries") ?: error("The backup file has no records list.")
        require(records.length() <= MAX_BACKUP_ENTRIES) { "The backup contains too many records to restore at once." }
        val ids = HashSet<String>(records.length())
        return buildList {
            for (index in 0 until records.length()) {
                val item = records.optJSONObject(index) ?: error("A record in the backup is not valid.")
                val id = item.optString("id").trim()
                val moduleKey = item.optString("moduleKey").trim()
                require(id.isNotBlank() && id.length <= MAX_ID_LENGTH && moduleKey in VALID_MODULE_KEYS && ids.add(id)) {
                    "The backup contains a missing, repeated or unsupported record ID/type."
                }
                val fieldsJson = item.optJSONObject("fields") ?: error("A record in the backup has invalid fields.")
                require(fieldsJson.length() <= MAX_FIELDS_PER_ENTRY) { "A record in the backup has too many fields." }
                val fields = buildMap {
                    val keys = fieldsJson.keys()
                    while (keys.hasNext()) {
                        val key = keys.next()
                        val value = fieldsJson.opt(key)
                        require(key.isNotBlank() && key.length <= MAX_FIELD_KEY_LENGTH && value is String && value.length <= MAX_FIELD_VALUE_LENGTH) {
                            "A record in the backup has an invalid field."
                        }
                        put(key, value)
                    }
                }
                val createdAt = runCatching { item.getLong("createdAtMillis") }.getOrElse { error("A record in the backup has an invalid timestamp.") }
                require(createdAt >= 0L) { "A record in the backup has an invalid timestamp." }
                val amount = if (!item.has("amountPaise") || item.isNull("amountPaise")) null else
                    runCatching { item.getLong("amountPaise") }.getOrElse { error("A record in the backup has an invalid amount.") }
                val reversalOf = item.optString("reversalOf").takeIf { it.isNotBlank() && it != "null" }
                add(LocalEntry(id, moduleKey, fields, createdAt, amount, reversalOf))
            }
        }
    }

    /** Appends a balancing correction and leaves the original financial event intact. */
    suspend fun correctFinancial(original: LocalEntry, corrected: LocalEntry, reason: String) {
        require(reason.isNotBlank()) { "Enter a reason for this correction." }
        database.withTransaction {
            val savedOriginal = entriesDao.findById(original.id)?.toDomain()
                ?: error("This financial record is no longer available.")
            require(savedOriginal.moduleKey in setOf("income", "expense")) { "Only an income or expense can be corrected." }
            require(corrected.moduleKey == savedOriginal.moduleKey) { "A correction must keep the original record type." }
            val originalAmount = requireNotNull(savedOriginal.amountPaise) { "This record has no saved amount." }
            require(originalAmount != Long.MIN_VALUE) { "This amount cannot be reversed safely." }
            require(!entriesDao.hasReversal(savedOriginal.id)) { "This record has already been reversed." }
            require(corrected.amountPaise != null) { "The corrected amount is missing." }
            val reversal = savedOriginal.copy(
                id = UUID.randomUUID().toString(),
                moduleKey = "adjustment",
                fields = savedOriginal.fields + mapOf(
                    "category" to "Correction reversal",
                    "date" to corrected.fields["date"].orEmpty(),
                    "note" to reason.trim(),
                    "adjustmentType" to savedOriginal.moduleKey,
                ),
                createdAtMillis = System.currentTimeMillis(),
                amountPaise = -originalAmount,
                reversalOf = savedOriginal.id,
            )
            val replacement = corrected.copy(
                fields = corrected.fields + ("correctsEntry" to savedOriginal.id),
                reversalOf = null,
            )
            entriesDao.upsertAll(listOf(LocalEntryEntity.from(reversal), LocalEntryEntity.from(replacement)))
        }
    }

    suspend fun reverseFinancial(original: LocalEntry, reason: String, date: String) {
        require(reason.isNotBlank()) { "Enter a reason." }
        database.withTransaction {
            val savedOriginal = entriesDao.findById(original.id)?.toDomain()
                ?: error("This financial record is no longer available.")
            require(savedOriginal.moduleKey in setOf("income", "expense")) { "Only an income or expense can be reversed." }
            val originalAmount = requireNotNull(savedOriginal.amountPaise) { "This record has no saved amount." }
            require(originalAmount != Long.MIN_VALUE) { "This amount cannot be reversed safely." }
            require(!entriesDao.hasReversal(savedOriginal.id)) { "This record has already been reversed." }
            val reversal = savedOriginal.copy(
                id = UUID.randomUUID().toString(),
                moduleKey = "adjustment",
                fields = savedOriginal.fields + mapOf(
                    "category" to "Reversal of ${savedOriginal.fields["category"].orEmpty()}",
                    "date" to date,
                    "note" to reason.trim(),
                    "adjustmentType" to savedOriginal.moduleKey,
                ),
                createdAtMillis = System.currentTimeMillis(),
                amountPaise = -originalAmount,
                reversalOf = savedOriginal.id,
            )
            entriesDao.insert(LocalEntryEntity.from(reversal))
        }
    }

    fun settings(): AppSettings = AppSettings(
        businessName = prefs.getString(KEY_BUSINESS_NAME, "BusFleet Pro").orEmpty(),
        businessDayCutoff = prefs.getString(KEY_DAY_CUTOFF, "").orEmpty(),
        financialYearStart = prefs.getString(KEY_YEAR_START, "").orEmpty(),
        languageKey = prefs.getString(KEY_LANGUAGE, "en").orEmpty(),
        openingCashBalancePaise = if (prefs.contains(KEY_OPENING_CASH_PAISE)) prefs.getLong(KEY_OPENING_CASH_PAISE, 0L) else null,
        openingCashDate = prefs.getString(KEY_OPENING_CASH_DATE, "").orEmpty(),
    )

    fun saveSettings(settings: AppSettings) {
        val editor = prefs.edit()
            .putString(KEY_BUSINESS_NAME, settings.businessName)
            .putString(KEY_DAY_CUTOFF, settings.businessDayCutoff)
            .putString(KEY_YEAR_START, settings.financialYearStart)
            .putString(KEY_LANGUAGE, settings.languageKey)
            .putString(KEY_OPENING_CASH_DATE, settings.openingCashDate)
        if (settings.openingCashBalancePaise == null) editor.remove(KEY_OPENING_CASH_PAISE)
        else editor.putLong(KEY_OPENING_CASH_PAISE, settings.openingCashBalancePaise)
        check(editor.commit()) { "Could not save settings on this device." }
    }

    private fun readLegacyEntries(): List<LocalEntry> {
        val raw = prefs.getString(KEY_ENTRIES, "[]").orEmpty()
        val array = runCatching { JSONArray(raw) }.getOrElse {
            error("Could not read the previous saved records. The original data was kept.")
        }
        return buildList {
            for (index in 0 until array.length()) {
                val item = array.optJSONObject(index) ?: continue
                val fieldsJson = item.optJSONObject("fields") ?: JSONObject()
                val fields = buildMap {
                    val keys = fieldsJson.keys()
                    while (keys.hasNext()) {
                        val key = keys.next()
                        put(key, fieldsJson.optString(key))
                    }
                }
                val id = item.optString("id")
                val moduleKey = item.optString("moduleKey")
                if (id.isBlank() || moduleKey.isBlank()) continue
                add(
                    LocalEntry(
                        id = id,
                        moduleKey = moduleKey,
                        fields = fields,
                        createdAtMillis = item.optLong("createdAtMillis"),
                        amountPaise = if (item.isNull("amountPaise")) null else item.optLong("amountPaise"),
                        reversalOf = item.optString("reversalOf").takeIf { value -> value.isNotBlank() && value != "null" },
                    ),
                )
            }
        }.distinctBy(LocalEntry::id)
    }

    private companion object {
        const val BACKUP_FORMAT = "busfleet-pro-backup"
        const val BACKUP_VERSION = 1
        const val MAX_BACKUP_BYTES = 25 * 1024 * 1024
        const val MAX_BACKUP_ENTRIES = 100_000
        const val MAX_ID_LENGTH = 128
        const val MAX_FIELDS_PER_ENTRY = 64
        const val MAX_FIELD_KEY_LENGTH = 128
        const val MAX_FIELD_VALUE_LENGTH = 16_384
        val VALID_MODULE_KEYS = FeatureModule.entries.mapTo(mutableSetOf()) { it.key } + setOf("adjustment", "cash_settlement")
        const val KEY_ENTRIES = "entries_v1"
        const val KEY_BUSINESS_NAME = "business_name"
        const val KEY_DAY_CUTOFF = "business_day_cutoff"
        const val KEY_YEAR_START = "financial_year_start"
        const val KEY_LANGUAGE = "ui_language"
        const val KEY_OPENING_CASH_PAISE = "opening_cash_balance_paise"
        const val KEY_OPENING_CASH_DATE = "opening_cash_date"
        const val KEY_MIGRATED = "room_entries_migrated_v1"
    }
}

private fun String.replaceStopName(oldName: String, newName: String): String =
    if (trim().equals(oldName, ignoreCase = true)) newName else this
