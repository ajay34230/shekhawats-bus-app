package com.shekhawat.busfleet.domain

private const val ARCHIVED_FIELD = "archived"

fun LocalEntry.isArchived(): Boolean = fields[ARCHIVED_FIELD] == "true"

/** Archives a master record without removing any identifying fields or linked history. */
fun LocalEntry.withArchived(archived: Boolean): LocalEntry =
    copy(fields = fields + (ARCHIVED_FIELD to archived.toString()))
