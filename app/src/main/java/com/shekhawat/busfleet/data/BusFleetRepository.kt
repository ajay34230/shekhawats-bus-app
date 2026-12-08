package com.shekhawat.busfleet.data

import android.content.Context
import androidx.room.withTransaction
import com.shekhawat.busfleet.domain.LocalEntry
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
            entriesDao.upsertAll(legacyEntries.map(LocalEntryEntity::from))
        }
        check(prefs.edit().putBoolean(KEY_MIGRATED, true).commit()) {
            "Saved information was copied, but setup could not finish. Please reopen the app."
        }
    }

    suspend fun upsert(entry: LocalEntry) = entriesDao.upsert(LocalEntryEntity.from(entry))

    suspend fun add(entry: LocalEntry) = entriesDao.insert(LocalEntryEntity.from(entry))

    suspend fun removeMaster(id: String) = entriesDao.deleteById(id)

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
    )

    fun saveSettings(settings: AppSettings) {
        check(prefs.edit()
            .putString(KEY_BUSINESS_NAME, settings.businessName)
            .putString(KEY_DAY_CUTOFF, settings.businessDayCutoff)
            .putString(KEY_YEAR_START, settings.financialYearStart)
            .putString(KEY_LANGUAGE, settings.languageKey)
            .commit()) { "Could not save settings on this device." }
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
        const val KEY_ENTRIES = "entries_v1"
        const val KEY_BUSINESS_NAME = "business_name"
        const val KEY_DAY_CUTOFF = "business_day_cutoff"
        const val KEY_YEAR_START = "financial_year_start"
        const val KEY_LANGUAGE = "ui_language"
        const val KEY_MIGRATED = "room_entries_migrated_v1"
    }
}
