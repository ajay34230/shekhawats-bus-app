package com.shekhawat.busfleet.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID
import com.shekhawat.busfleet.domain.LocalEntry

data class AppSettings(
    val businessName: String = "BusFleet Pro",
    val businessDayCutoff: String = "",
    val financialYearStart: String = "",
    val languageKey: String = "en",
)

class BusFleetRepository(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences("busfleet_local_v1", Context.MODE_PRIVATE)

    @Synchronized
    fun entries(): List<LocalEntry> {
        val array = runCatching { JSONArray(prefs.getString(KEY_ENTRIES, "[]").orEmpty()) }.getOrElse { JSONArray() }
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
                add(
                    LocalEntry(
                        id = item.optString("id"),
                        moduleKey = item.optString("moduleKey"),
                        fields = fields,
                        createdAtMillis = item.optLong("createdAtMillis"),
                        amountPaise = if (item.isNull("amountPaise")) null else item.optLong("amountPaise"),
                        reversalOf = item.optString("reversalOf").takeIf { it.isNotBlank() },
                    ),
                )
            }
        }.sortedByDescending(LocalEntry::createdAtMillis)
    }

    @Synchronized
    fun upsert(entry: LocalEntry) {
        val current = entries().filterNot { it.id == entry.id }
        persist(current + entry)
    }

    @Synchronized
    fun add(entry: LocalEntry) {
        persist(entries() + entry)
    }

    @Synchronized
    fun removeMaster(id: String) {
        persist(entries().filterNot { it.id == id })
    }

    /** Appends a balancing correction and leaves the original financial event intact. */
    @Synchronized
    fun correctFinancial(original: LocalEntry, corrected: LocalEntry, reason: String) {
        require(original.amountPaise != null && corrected.amountPaise != null)
        require(original.amountPaise != Long.MIN_VALUE) { "This amount cannot be reversed safely." }
        val current = entries()
        require(current.none { it.reversalOf == original.id }) { "This record has already been reversed." }
        val reversal = original.copy(
            id = UUID.randomUUID().toString(),
            moduleKey = "adjustment",
            fields = original.fields + mapOf(
                "category" to "Correction reversal",
                "date" to corrected.fields["date"].orEmpty(),
                "note" to reason,
                "adjustmentType" to original.moduleKey,
            ),
            createdAtMillis = System.currentTimeMillis(),
            amountPaise = -original.amountPaise,
            reversalOf = original.id,
        )
        val replacement = corrected.copy(
            fields = corrected.fields + ("correctsEntry" to original.id),
            reversalOf = null,
        )
        persist(current + reversal + replacement)
    }

    @Synchronized
    fun reverseFinancial(original: LocalEntry, reason: String, date: String) {
        require(original.amountPaise != null && original.amountPaise != Long.MIN_VALUE)
        val current = entries()
        require(current.none { it.reversalOf == original.id }) { "This record has already been reversed." }
        val reversal = original.copy(
            id = UUID.randomUUID().toString(),
            moduleKey = "adjustment",
            fields = original.fields + mapOf(
                "category" to "Reversal of ${original.fields["category"].orEmpty()}",
                "date" to date,
                "note" to reason,
                "adjustmentType" to original.moduleKey,
            ),
            createdAtMillis = System.currentTimeMillis(),
            amountPaise = -original.amountPaise,
            reversalOf = original.id,
        )
        persist(current + reversal)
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

    private fun persist(entries: List<LocalEntry>) {
        val array = JSONArray()
        entries.forEach { entry ->
            val fields = JSONObject()
            entry.fields.forEach { (key, value) -> fields.put(key, value) }
            array.put(
                JSONObject()
                    .put("id", entry.id)
                    .put("moduleKey", entry.moduleKey)
                    .put("fields", fields)
                    .put("createdAtMillis", entry.createdAtMillis)
                    .put("amountPaise", entry.amountPaise ?: JSONObject.NULL)
                    .put("reversalOf", entry.reversalOf ?: JSONObject.NULL),
            )
        }
        check(prefs.edit().putString(KEY_ENTRIES, array.toString()).commit()) {
            "Could not save this record on the device."
        }
    }

    private companion object {
        const val KEY_ENTRIES = "entries_v1"
        const val KEY_BUSINESS_NAME = "business_name"
        const val KEY_DAY_CUTOFF = "business_day_cutoff"
        const val KEY_YEAR_START = "financial_year_start"
        const val KEY_LANGUAGE = "ui_language"
    }
}
