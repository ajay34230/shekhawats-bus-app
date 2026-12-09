package com.shekhawat.busfleet.domain

/** Shared guards for archive/restore entry points so list screens cannot bypass master-data rules. */
fun archiveRestoreBlockReason(entry: LocalEntry, entries: List<LocalEntry>): String? {
    val name = when (entry.moduleKey) {
        FeatureModule.FLEET.key -> entry.fields["registration"].orEmpty().trim()
        FeatureModule.STOPS.key, FeatureModule.ROUTES.key -> entry.fields["name"].orEmpty().trim()
        else -> ""
    }
    val peers = entries.filter { it.id != entry.id && it.moduleKey == entry.moduleKey && !it.isArchived() }
    if (entry.isArchived()) {
        when (entry.moduleKey) {
            FeatureModule.FLEET.key -> if (name.isNotBlank() && peers.any {
                    it.fields["registration"].orEmpty().trim().equals(name, ignoreCase = true)
                }) return "An active bus already uses this registration."
            FeatureModule.STOPS.key -> if (name.isNotBlank() && peers.any {
                    it.fields["name"].orEmpty().trim().equals(name, ignoreCase = true)
                }) return "An active stop already uses this name."
            FeatureModule.ROUTES.key -> if (name.isNotBlank() && peers.any {
                    it.fields["name"].orEmpty().trim().equals(name, ignoreCase = true)
                }) return "An active route already uses this name."
            FeatureModule.FARES.key -> if (peers.any { active ->
                    listOf("route", "origin", "destination", "category", "effectiveDate").all { key ->
                        active.fields[key].orEmpty().trim().equals(entry.fields[key].orEmpty().trim(), ignoreCase = true)
                    }
                }) return "An active fare already exists for this route and journey."
        }
        return null
    }

    return when (entry.moduleKey) {
        FeatureModule.STOPS.key -> {
            val stopName = entry.fields["name"].orEmpty().trim()
            val usedByRoute = entries.any { route ->
                route.moduleKey == FeatureModule.ROUTES.key && !route.isArchived() && stopName.isNotBlank() &&
                    (RouteStopOrder.parse(route.fields["stops"].orEmpty()).any { it.equals(stopName, ignoreCase = true) } ||
                        route.fields["origin"].orEmpty().trim().equals(stopName, ignoreCase = true) ||
                        route.fields["destination"].orEmpty().trim().equals(stopName, ignoreCase = true))
            }
            if (usedByRoute) "Cannot archive this stop while an active route uses it." else null
        }
        FeatureModule.ROUTES.key -> {
            val routeName = entry.fields["name"].orEmpty().trim()
            val hasActiveFare = entries.any { fare ->
                fare.moduleKey == FeatureModule.FARES.key && !fare.isArchived() &&
                    fare.fields["route"].orEmpty().trim().equals(routeName, ignoreCase = true)
            }
            if (hasActiveFare) "Archive this route's active fares before archiving the route." else null
        }
        else -> null
    }
}

private const val ARCHIVED_FIELD = "archived"

fun LocalEntry.isArchived(): Boolean = fields[ARCHIVED_FIELD] == "true"

/** Archives a master record without removing any identifying fields or linked history. */
fun LocalEntry.withArchived(archived: Boolean): LocalEntry =
    copy(fields = fields + (ARCHIVED_FIELD to archived.toString()))
