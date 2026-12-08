package com.shekhawat.busfleet.data

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.shekhawat.busfleet.domain.LocalEntry
import org.json.JSONObject

@Entity(
    tableName = "entries",
    indices = [Index(value = ["moduleKey"]), Index(value = ["createdAtMillis"]), Index(value = ["reversalOf"])],
)
data class LocalEntryEntity(
    @PrimaryKey val id: String,
    val moduleKey: String,
    val fieldsJson: String,
    val createdAtMillis: Long,
    val amountPaise: Long?,
    val reversalOf: String?,
) {
    fun toDomain(): LocalEntry {
        val fieldsJsonObject = runCatching { JSONObject(fieldsJson) }.getOrElse { JSONObject() }
        val fields = buildMap {
            val keys = fieldsJsonObject.keys()
            while (keys.hasNext()) {
                val key = keys.next()
                put(key, fieldsJsonObject.optString(key))
            }
        }
        return LocalEntry(id, moduleKey, fields, createdAtMillis, amountPaise, reversalOf)
    }

    companion object {
        fun from(entry: LocalEntry): LocalEntryEntity {
            val fields = JSONObject()
            entry.fields.forEach { (key, value) -> fields.put(key, value) }
            return LocalEntryEntity(
                id = entry.id,
                moduleKey = entry.moduleKey,
                fieldsJson = fields.toString(),
                createdAtMillis = entry.createdAtMillis,
                amountPaise = entry.amountPaise,
                reversalOf = entry.reversalOf,
            )
        }
    }
}
