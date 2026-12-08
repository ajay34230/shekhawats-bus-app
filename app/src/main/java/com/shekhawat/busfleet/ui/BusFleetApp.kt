package com.shekhawat.busfleet.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.shekhawat.busfleet.data.AppSettings
import com.shekhawat.busfleet.data.BusFleetRepository
import com.shekhawat.busfleet.domain.FeatureModule
import com.shekhawat.busfleet.domain.LocalEntry
import com.shekhawat.busfleet.domain.Money
import com.shekhawat.busfleet.domain.ledgerTotals
import java.time.LocalDate
import java.time.format.DateTimeParseException
import java.util.UUID

private val Navy = Color(0xFF132C46)
private val Teal = Color(0xFF087E72)
private val Canvas = Color(0xFFF6F8FB)
private val Ink = Color(0xFF18283B)
private val Muted = Color(0xFF52667D)
private val DarkSurface = Color(0xFF101923)
private val DarkCard = Color(0xFF182738)

private enum class MainTab(val label: String) {
    OVERVIEW("Overview"), FLEET("Fleet"), ROUTES("Routes"), MONEY("Money"), MORE("More")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BusFleetApp(repository: BusFleetRepository) {
    val dark = androidx.compose.foundation.isSystemInDarkTheme()
    val scheme = if (dark) {
        darkColorScheme(
            primary = Color(0xFFE8EDF4), onPrimary = Navy,
            secondary = Color(0xFF64D4C5), onSecondary = DarkSurface,
            background = DarkSurface, surface = DarkSurface,
            surfaceVariant = DarkCard, onSurface = Color(0xFFE8EDF4),
            onSurfaceVariant = Color(0xFFD4DFEC), error = Color(0xFFFF7A70),
        )
    } else {
        lightColorScheme(
            primary = Navy, onPrimary = Color.White,
            secondary = Teal, onSecondary = Color.White,
            background = Canvas, surface = Color.White,
            surfaceVariant = Canvas, onSurface = Ink,
            onSurfaceVariant = Muted, error = Color(0xFFC0332B),
        )
    }

    MaterialTheme(colorScheme = scheme) {
        Surface(modifier = Modifier.fillMaxSize(), color = scheme.background) {
            BusFleetHome(repository)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BusFleetHome(repository: BusFleetRepository) {
    var entries by remember { mutableStateOf(repository.entries()) }
    var settings by remember { mutableStateOf(repository.settings()) }
    var screen by rememberSaveable { mutableStateOf("overview") }
    var editing by remember { mutableStateOf<LocalEntry?>(null) }
    var editorModule by remember { mutableStateOf<FeatureModule?>(null) }
    var reverseTarget by remember { mutableStateOf<LocalEntry?>(null) }
    var feedback by remember { mutableStateOf<String?>(null) }

    fun refresh() {
        entries = repository.entries()
        settings = repository.settings()
    }
    fun openEditor(module: FeatureModule, entry: LocalEntry? = null) {
        editorModule = module
        editing = entry
    }

    val selectedTab = when (screen) {
        "fleet" -> MainTab.FLEET
        "routes", FeatureModule.STOPS.key, FeatureModule.ROUTES.key -> MainTab.ROUTES
        "money", FeatureModule.INCOME.key, FeatureModule.EXPENSE.key,
        FeatureModule.FARES.key, "cashbook", "records" -> MainTab.MONEY
        "more", FeatureModule.REMINDERS.key, "settings" -> MainTab.MORE
        else -> MainTab.OVERVIEW
    }
    val title = when (screen) {
        "overview" -> "Overview"
        "fleet" -> "Fleet"
        "routes" -> "Routes and stops"
        "money" -> "Money"
        "more" -> "More"
        "cashbook" -> "Cashbook"
        "records" -> "Financial records"
        "settings" -> "Settings"
        else -> FeatureModule.fromKey(screen)?.title ?: "BusFleet Pro"
    }
    val addModule = when (screen) {
        "fleet" -> FeatureModule.FLEET
        FeatureModule.STOPS.key -> FeatureModule.STOPS
        FeatureModule.ROUTES.key -> FeatureModule.ROUTES
        FeatureModule.FARES.key -> FeatureModule.FARES
        FeatureModule.INCOME.key -> FeatureModule.INCOME
        FeatureModule.EXPENSE.key -> FeatureModule.EXPENSE
        FeatureModule.REMINDERS.key -> FeatureModule.REMINDERS
        else -> null
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(settings.businessName.ifBlank { "BusFleet Pro" }, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        if (screen != "overview") Text(title, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                },
                actions = {
                    if (addModule != null) {
                        TextButton(onClick = { openEditor(addModule) }) { Text("Add") }
                    } else if (screen == "overview") {
                        TextButton(onClick = { screen = "more" }) { Text("Settings") }
                    }
                },
            )
        },
        bottomBar = {
            NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                MainTab.entries.forEach { tab ->
                    NavigationBarItem(
                        selected = selectedTab == tab,
                        onClick = {
                            screen = when (tab) {
                                MainTab.OVERVIEW -> "overview"
                                MainTab.FLEET -> "fleet"
                                MainTab.ROUTES -> "routes"
                                MainTab.MONEY -> "money"
                                MainTab.MORE -> "more"
                            }
                        },
                        icon = {},
                        label = { Text(tab.label, maxLines = 1) },
                    )
                }
            }
        },
    ) { padding ->
        val bodyModifier = Modifier.fillMaxSize().padding(padding)
        when (screen) {
            "overview" -> OverviewScreen(
                modifier = bodyModifier,
                entries = entries,
                settings = settings,
                onAction = { target -> screen = target },
                onAdd = ::openEditor,
            )
            "fleet" -> FeatureListScreen(FeatureModule.FLEET, entries, bodyModifier, ::openEditor, onDelete = { entry ->
                repository.removeMaster(entry.id); refresh(); feedback = "${FeatureModule.FLEET.title} record removed"
            }, onReverse = { })
            "routes" -> RoutesHub(entries, bodyModifier, onOpen = { screen = it }, onAddRoute = { openEditor(FeatureModule.ROUTES) })
            "money" -> MoneyHub(bodyModifier, entries, onOpen = { screen = it }, onAdd = ::openEditor)
            "more" -> MoreHub(bodyModifier, onOpen = { screen = it }, settings = settings)
            "cashbook" -> CashbookScreen(entries, bodyModifier, onAdd = ::openEditor, onReverse = { reverseTarget = it })
            "records" -> FinancialRecordsScreen(entries, bodyModifier, onCorrect = { openEditor(FeatureModule.fromKey(it.moduleKey) ?: FeatureModule.INCOME, it) }, onReverse = { reverseTarget = it })
            "settings" -> SettingsScreen(settings, bodyModifier, onSave = { updated ->
                runCatching { repository.saveSettings(updated); refresh(); feedback = "Settings saved on this device" }
                    .onFailure { feedback = it.message ?: "Could not save settings" }
            })
            else -> FeatureModule.fromKey(screen)?.let { module ->
                FeatureListScreen(module, entries, bodyModifier, ::openEditor, onDelete = { entry ->
                    if (module.financial) reverseTarget = entry else {
                        repository.removeMaster(entry.id); refresh(); feedback = "Record removed"
                    }
                }, onReverse = { reverseTarget = it }, onCompleteReminder = { entry, complete ->
                    repository.upsert(entry.copy(fields = entry.fields + ("status" to if (complete) "Done" else "Pending")))
                    refresh()
                })
            } ?: PlaceholderScreen(title, bodyModifier)
        }
    }

    editorModule?.let { module ->
        EntryEditorDialog(
            module = module,
            original = editing,
            onDismiss = { editorModule = null; editing = null },
            onSave = { fields, amountPaise ->
                val current = editing
                val entry = LocalEntry(
                    id = current?.id ?: UUID.randomUUID().toString(),
                    moduleKey = module.key,
                    fields = fields,
                    createdAtMillis = current?.createdAtMillis ?: System.currentTimeMillis(),
                    amountPaise = amountPaise?.let { if (module.key == FeatureModule.EXPENSE.key) -it else it },
                    reversalOf = current?.reversalOf,
                )
                runCatching {
                    if (current != null && module.financial) {
                        repository.correctFinancial(current, entry.copy(id = UUID.randomUUID().toString(), createdAtMillis = System.currentTimeMillis()), fields["correctionReason"].orEmpty())
                    } else repository.upsert(entry)
                    refresh()
                    feedback = if (current != null && module.financial) "Correction saved; original record retained" else "${module.title.removeSuffix("s")} saved"
                    editorModule = null
                    editing = null
                }.onFailure { feedback = it.message ?: "Could not save record" }
            },
            onDelete = if (editing != null && !module.financial) ({
                repository.removeMaster(editing!!.id); refresh(); editorModule = null; editing = null; feedback = "Record removed"
            }) else null,
        )
    }

    reverseTarget?.let { target ->
        ReverseDialog(
            entry = target,
            onDismiss = { reverseTarget = null },
            onConfirm = { reason ->
                runCatching {
                    repository.reverseFinancial(target, reason, LocalDate.now().toString())
                    refresh(); feedback = "Reversal recorded; original entry retained"
                    reverseTarget = null
                }.onFailure { feedback = it.message ?: "Could not reverse entry" }
            },
        )
    }

    feedback?.let { message ->
        AlertDialog(
            onDismissRequest = { feedback = null },
            title = { Text("BusFleet Pro") },
            text = { Text(message) },
            confirmButton = { TextButton(onClick = { feedback = null }) { Text("OK") } },
        )
    }
}

@Composable
private fun OverviewScreen(
    modifier: Modifier,
    entries: List<LocalEntry>,
    settings: AppSettings,
    onAction: (String) -> Unit,
    onAdd: (FeatureModule, LocalEntry?) -> Unit,
) {
    val today = LocalDate.now().toString()
    val totals = ledgerTotals(entries, today)
    val dueCount = entries.count { it.moduleKey == FeatureModule.REMINDERS.key && it.fields["status"] != "Done" && (it.fields["date"].orEmpty() <= today) }
    Column(modifier.verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 12.dp)) {
        Text("Your bus operations, recorded on this device.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(22.dp))
        Text("Today · device calendar", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            MetricCard("Income recorded", formatRupees(totals.incomePaise), Modifier.weight(1f))
            MetricCard("Expense recorded", formatRupees(totals.expensePaise), Modifier.weight(1f))
        }
        Spacer(Modifier.height(24.dp))
        SectionTitle("Quick actions")
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            QuickAction("Add income", "Route earnings", Modifier.weight(1f)) { onAdd(FeatureModule.INCOME, null) }
            QuickAction("Add expense", "Fuel, repair, and more", Modifier.weight(1f)) { onAdd(FeatureModule.EXPENSE, null) }
        }
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            QuickAction("Add a bus", "Update your fleet", Modifier.weight(1f)) { onAdd(FeatureModule.FLEET, null) }
            QuickAction("Add reminder", "Keep due dates handy", Modifier.weight(1f)) { onAdd(FeatureModule.REMINDERS, null) }
        }
        Spacer(Modifier.height(24.dp))
        SectionTitle("Fleet at a glance")
        Spacer(Modifier.height(10.dp))
        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
            Row(Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                CountMetric("Buses", entries.count { it.moduleKey == FeatureModule.FLEET.key }.toString())
                CountMetric("Routes", entries.count { it.moduleKey == FeatureModule.ROUTES.key }.toString())
                CountMetric("Due reminders", dueCount.toString())
            }
        }
        Spacer(Modifier.height(16.dp))
        Text("${settings.businessName} · data saved locally", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text("Today's totals follow the device calendar. Reporting cut-off is not configured.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(12.dp))
        OutlinedButton(onClick = { onAction("cashbook") }, modifier = Modifier.fillMaxWidth()) { Text("Open cashbook") }
    }
}

@Composable
private fun MetricCard(label: String, amount: String, modifier: Modifier = Modifier) {
    Card(modifier = modifier.heightIn(min = 94.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(label.uppercase(), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(amount, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
        }
    }
}

@Composable
private fun QuickAction(title: String, description: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Card(modifier = modifier.clickable(onClick = onClick), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text(title, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.primary)
            Text(description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun CountMetric(label: String, value: String) {
    Column {
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
    }
}

@Composable
private fun RoutesHub(entries: List<LocalEntry>, modifier: Modifier, onOpen: (String) -> Unit, onAddRoute: () -> Unit) {
    Column(modifier.verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Manage routes, their stops, and route-wise fares.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        ActionRow("Routes", "${entries.count { it.moduleKey == FeatureModule.ROUTES.key }} saved", onClick = { onOpen(FeatureModule.ROUTES.key) })
        ActionRow("Stops", "${entries.count { it.moduleKey == FeatureModule.STOPS.key }} saved", onClick = { onOpen(FeatureModule.STOPS.key) })
        ActionRow("Fare matrix", "Origin and destination fares", onClick = { onOpen(FeatureModule.FARES.key) })
        Button(onClick = onAddRoute, modifier = Modifier.fillMaxWidth()) { Text("Add route") }
        Text("Fare rows stay unpriced until you enter the amount. No tax or child-fare rule is assumed.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun MoneyHub(modifier: Modifier, entries: List<LocalEntry>, onOpen: (String) -> Unit, onAdd: (FeatureModule, LocalEntry?) -> Unit) {
    val totals = ledgerTotals(entries)
    Column(modifier.verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Money is shown from records saved on this device. UPI entries are not provider-verified.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            MetricCard("Income recorded", formatRupees(totals.incomePaise), Modifier.weight(1f))
            MetricCard("Expense recorded", formatRupees(totals.expensePaise), Modifier.weight(1f))
        }
        ActionRow("Income", "Add or review income", onClick = { onOpen(FeatureModule.INCOME.key) })
        ActionRow("Expenses", "Add fuel, repair, and other costs", onClick = { onOpen(FeatureModule.EXPENSE.key) })
        ActionRow("Cashbook", "View recorded money in and out", onClick = { onOpen("cashbook") })
        ActionRow("Financial records", "See originals and corrections", onClick = { onOpen("records") })
        ActionRow("Fare matrix", "Set route and stop fares", onClick = { onOpen(FeatureModule.FARES.key) })
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            OutlinedButton(onClick = { onAdd(FeatureModule.INCOME, null) }, modifier = Modifier.weight(1f)) { Text("Add income") }
            OutlinedButton(onClick = { onAdd(FeatureModule.EXPENSE, null) }, modifier = Modifier.weight(1f)) { Text("Add expense") }
        }
    }
}

@Composable
private fun MoreHub(modifier: Modifier, onOpen: (String) -> Unit, settings: AppSettings) {
    Column(modifier.verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Core tools", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        ActionRow("Stops", "Create and maintain stops", onClick = { onOpen(FeatureModule.STOPS.key) })
        ActionRow("Fare matrix", "Enter origin–destination fare rows", onClick = { onOpen(FeatureModule.FARES.key) })
        ActionRow("Reminders", "Due dates and follow-up notes", onClick = { onOpen(FeatureModule.REMINDERS.key) })
        ActionRow("Settings", "${settings.businessName} · cutoff and year unset", onClick = { onOpen("settings") })
        Spacer(Modifier.height(4.dp))
        Text("Other sections", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        listOf("Ticketing and printing", "Payroll", "Loans and EMI", "Advanced reports", "Online sync").forEach { item ->
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                Column(Modifier.padding(14.dp)) {
                    Text(item, fontWeight = FontWeight.SemiBold)
                    Text("Placeholder · not active in this build", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

@Composable
private fun FeatureListScreen(
    module: FeatureModule,
    entries: List<LocalEntry>,
    modifier: Modifier,
    onEdit: (FeatureModule, LocalEntry?) -> Unit,
    onDelete: (LocalEntry) -> Unit,
    onReverse: (LocalEntry) -> Unit,
    onCompleteReminder: (LocalEntry, Boolean) -> Unit = { _, _ -> },
) {
    val moduleEntries = entries.filter { it.moduleKey == module.key }
    LazyColumn(modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            Column(Modifier.padding(top = 12.dp, bottom = 4.dp)) {
                Text(module.description, color = MaterialTheme.colorScheme.onSurfaceVariant)
                if (module == FeatureModule.FARES) {
                    Text("Amounts are entered by you; no fare is prefilled.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.secondary)
                }
            }
        }
        if (moduleEntries.isEmpty()) {
            item {
                EmptyState(module.title, module.description) { onEdit(module, null) }
            }
        } else {
            items(moduleEntries, key = LocalEntry::id) { entry ->
                FeatureEntryCard(
                    module = module,
                    entry = entry,
                    onEdit = { onEdit(module, entry) },
                    onDelete = { onDelete(entry) },
                    onReverse = { onReverse(entry) },
                    onComplete = { done -> onCompleteReminder(entry, done) },
                )
            }
        }
        item { Spacer(Modifier.height(18.dp)) }
    }
}

@Composable
private fun FeatureEntryCard(
    module: FeatureModule,
    entry: LocalEntry,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onReverse: () -> Unit,
    onComplete: (Boolean) -> Unit,
) {
    val title = entryTitle(entry)
    val subtitle = entry.fields.entries.filter { (key, value) -> value.isNotBlank() && key !in setOf("name", "registration", "category", "title") }
        .take(3).joinToString(" · ") { it.value }
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                entry.amountPaise?.takeIf { module.financial || entry.moduleKey == "adjustment" || module == FeatureModule.FARES }?.let { amount ->
                    Text(formatRupeesSigned(amount), color = if (amount < 0) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                }
            }
            if (subtitle.isNotBlank()) Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            if (entry.reversalOf != null || entry.fields["correctsEntry"] != null) {
                Text("Correction linked to an earlier record", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                when {
                    entry.moduleKey in setOf("income", "expense", "adjustment") -> {
                        if (entry.moduleKey != "adjustment") TextButton(onClick = onEdit) { Text("Correct") }
                        TextButton(onClick = onReverse, enabled = entry.moduleKey != "adjustment" && entry.reversalOf == null) { Text("Reverse") }
                    }
                    module == FeatureModule.REMINDERS -> {
                        TextButton(onClick = { onComplete(entry.fields["status"] != "Done") }) { Text(if (entry.fields["status"] == "Done") "Reopen" else "Mark done") }
                        TextButton(onClick = onEdit) { Text("Edit") }
                    }
                    else -> {
                        TextButton(onClick = onEdit) { Text("Edit") }
                        TextButton(onClick = onDelete) { Text("Remove") }
                    }
                }
            }
        }
    }
}

@Composable
private fun CashbookScreen(entries: List<LocalEntry>, modifier: Modifier, onAdd: (FeatureModule, LocalEntry?) -> Unit, onReverse: (LocalEntry) -> Unit) {
    val financial = entries.filter { it.moduleKey in setOf("income", "expense", "adjustment") }
    val totals = ledgerTotals(financial)
    LazyColumn(modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Recorded transactions · all time", color = MaterialTheme.colorScheme.onSurfaceVariant)
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    MetricCard("Money in", formatRupees(totals.incomePaise), Modifier.weight(1f))
                    MetricCard("Money out", formatRupees(totals.expensePaise), Modifier.weight(1f))
                }
                Text("Net recorded: ${formatRupeesSigned(totals.netPaise)}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Text("UPI and other entries reflect what was recorded; they are not independently verified.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(onClick = { onAdd(FeatureModule.INCOME, null) }, modifier = Modifier.weight(1f)) { Text("Add income") }
                    OutlinedButton(onClick = { onAdd(FeatureModule.EXPENSE, null) }, modifier = Modifier.weight(1f)) { Text("Add expense") }
                }
                SectionTitle("Transactions")
            }
        }
        if (financial.isEmpty()) item { EmptyState("Cashbook", "Income and expenses you add will appear here.") { onAdd(FeatureModule.INCOME, null) } }
        items(financial, key = LocalEntry::id) { entry ->
            FeatureEntryCard(
                module = FeatureModule.fromKey(entry.moduleKey) ?: FeatureModule.INCOME,
                entry = entry,
                onEdit = { onAdd(FeatureModule.fromKey(entry.moduleKey) ?: FeatureModule.INCOME, entry) },
                onDelete = {}, onReverse = { onReverse(entry) }, onComplete = {},
            )
        }
    }
}

@Composable
private fun FinancialRecordsScreen(entries: List<LocalEntry>, modifier: Modifier, onCorrect: (LocalEntry) -> Unit, onReverse: (LocalEntry) -> Unit) {
    val financial = entries.filter { it.moduleKey in setOf("income", "expense", "adjustment") }
    LazyColumn(modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            Text("Financial entries are retained. Correct or reverse a record to preserve its history.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        if (financial.isEmpty()) item { EmptyState("Financial records", "No income or expense records have been added.") {} }
        items(financial, key = LocalEntry::id) { entry ->
            FeatureEntryCard(
                module = FeatureModule.fromKey(entry.moduleKey) ?: FeatureModule.INCOME,
                entry = entry,
                onEdit = { if (entry.moduleKey != "adjustment") onCorrect(entry) },
                onDelete = {}, onReverse = { onReverse(entry) }, onComplete = {},
            )
        }
    }
}

@Composable
private fun SettingsScreen(settings: AppSettings, modifier: Modifier, onSave: (AppSettings) -> Unit) {
    var business by remember(settings) { mutableStateOf(settings.businessName) }
    var cutoff by remember(settings) { mutableStateOf(settings.businessDayCutoff) }
    var yearStart by remember(settings) { mutableStateOf(settings.financialYearStart) }
    Column(modifier.verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text("Local settings", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        OutlinedTextField(business, { business = it }, label = { Text("Business name") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
        OutlinedTextField(cutoff, { cutoff = it }, label = { Text("Business-day cut-off (HH:MM)") }, supportingText = { Text("Leave blank until you choose a cut-off. Reports use the device calendar for now.") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
        OutlinedTextField(yearStart, { yearStart = it }, label = { Text("Financial-year start (MM-DD)") }, supportingText = { Text("Leave blank until configured; no financial-year report boundary is assumed.") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
        Text("All entries stay on this device. Online sync is not active in this build.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        Button(onClick = { onSave(AppSettings(business.trim().ifBlank { "BusFleet Pro" }, cutoff.trim(), yearStart.trim())) }, modifier = Modifier.fillMaxWidth()) { Text("Save settings") }
    }
}

@Composable
private fun EntryEditorDialog(
    module: FeatureModule,
    original: LocalEntry?,
    onDismiss: () -> Unit,
    onSave: (Map<String, String>, Long?) -> Unit,
    onDelete: (() -> Unit)?,
) {
    val initial = remember(module, original?.id) {
        module.fields.associate { spec ->
            val value = original?.fields?.get(spec.key)
                ?: if (spec.key == "date") LocalDate.now().toString()
                else if (original == null) spec.defaultValue else ""
            spec.key to value
        }
    }
    var values by remember(module, original?.id) { mutableStateOf(initial) }
    var amount by remember(module, original?.id) {
        val existingAmount = original?.amountPaise?.let { if (module.key == FeatureModule.EXPENSE.key && it < 0) -it else it }
        mutableStateOf(existingAmount?.let(Money::formatPaise).orEmpty())
    }
    var correctionReason by remember(module, original?.id) { mutableStateOf("") }
    var error by remember(module, original?.id) { mutableStateOf<String?>(null) }
    val hasAmount = module.financial || module == FeatureModule.FARES

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (original == null) "Add ${module.title.removeSuffix("s").lowercase()}" else if (module.financial) "Correct financial record" else "Edit ${module.title.removeSuffix("s").lowercase()}") },
        text = {
            Column(Modifier.heightIn(max = 520.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                module.fields.forEach { spec ->
                    OutlinedTextField(
                        value = values[spec.key].orEmpty(),
                        onValueChange = { value -> values = values + (spec.key to value) },
                        label = { Text(spec.label + if (spec.required) " *" else "") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = if (spec.multiline) 2 else 1,
                        maxLines = if (spec.multiline) 4 else 1,
                        keyboardOptions = KeyboardOptions(keyboardType = when (spec.key) {
                            "capacity", "odometer" -> KeyboardType.Number
                            "date", "effectiveDate" -> KeyboardType.Text
                            else -> KeyboardType.Text
                        }),
                    )
                }
                if (hasAmount) {
                    OutlinedTextField(
                        value = amount,
                        onValueChange = { amount = it },
                        label = { Text(if (module == FeatureModule.FARES) "Fare amount (₹) *" else "Amount (₹) *") },
                        supportingText = { Text("Use up to two decimal places. Example: 125.50") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    )
                }
                if (original != null && module.financial) {
                    OutlinedTextField(
                        value = correctionReason,
                        onValueChange = { correctionReason = it },
                        label = { Text("Correction reason *") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 2,
                    )
                    Text("The original entry will remain; a reversal and corrected entry will be added.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                error?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
                if (module == FeatureModule.REMINDERS) Text("This build stores due dates locally; scheduled notifications are not enabled yet.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val missing = module.fields.firstOrNull { it.required && values[it.key].orEmpty().isBlank() }
                val parsedAmount = if (hasAmount) Money.parseRupeesToPaise(amount) else null
                val invalidDate = module.fields.any { it.key in setOf("date", "effectiveDate") && values[it.key].orEmpty().isNotBlank() && !isIsoDate(values[it.key].orEmpty()) }
                val badInteger = module.fields.firstOrNull { it.key in setOf("capacity", "odometer") && values[it.key].orEmpty().isNotBlank() && values[it.key].orEmpty().toLongOrNull() == null }
                error = when {
                    missing != null -> "${missing.label} is required."
                    hasAmount && parsedAmount == null -> "Enter a valid amount in rupees with no more than two decimals."
                    hasAmount && parsedAmount == 0L -> "Amount must be greater than zero."
                    invalidDate -> "Enter dates as YYYY-MM-DD."
                    badInteger != null -> "${badInteger.label} must be a whole number."
                    original != null && module.financial && correctionReason.isBlank() -> "Enter a reason for this correction."
                    else -> null
                }
                if (error == null) onSave(
                    if (original != null && module.financial) values + ("correctionReason" to correctionReason.trim()) else values,
                    parsedAmount,
                )
            }) { Text(if (original == null) "Save" else if (module.financial) "Save correction" else "Save changes") }
        },
        dismissButton = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                onDelete?.let { TextButton(onClick = it) { Text("Remove") } }
                TextButton(onClick = onDismiss) { Text("Cancel") }
            }
        },
    )
}

@Composable
private fun ReverseDialog(entry: LocalEntry, onDismiss: () -> Unit, onConfirm: (String) -> Unit) {
    var reason by remember(entry.id) { mutableStateOf("") }
    var error by remember(entry.id) { mutableStateOf<String?>(null) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Reverse financial record?") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("${entryTitle(entry)} · ${formatRupeesSigned(entry.amountPaise ?: 0L)}. The original will be kept and an opposite entry added.")
                OutlinedTextField(reason, { reason = it }, label = { Text("Reason *") }, modifier = Modifier.fillMaxWidth(), minLines = 2)
                error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            }
        },
        confirmButton = { TextButton(onClick = { if (reason.isBlank()) error = "Enter a reason." else onConfirm(reason.trim()) }) { Text("Add reversal") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )
}

@Composable
private fun EmptyState(title: String, description: String, onAdd: () -> Unit) {
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp), horizontalAlignment = Alignment.Start) {
            Text("No $title records yet", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Text(description, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Button(onClick = onAdd) { Text("Add first record") }
        }
    }
}

@Composable
private fun ActionRow(title: String, detail: String, onClick: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth().clickable(onClick = onClick), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Row(Modifier.padding(horizontal = 16.dp, vertical = 15.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(title, fontWeight = FontWeight.SemiBold)
                Text(detail, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Text("Open", color = MaterialTheme.colorScheme.secondary, style = MaterialTheme.typography.labelLarge)
        }
    }
}

@Composable
private fun SectionTitle(title: String) {
    Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
}

@Composable
private fun PlaceholderScreen(title: String, modifier: Modifier) {
    Column(modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text("This section is a placeholder in the current core build.", color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

private fun entryTitle(entry: LocalEntry): String = when (entry.moduleKey) {
    "fleet" -> entry.fields["registration"].orEmpty().ifBlank { "Bus" }
    "stops" -> entry.fields["name"].orEmpty().ifBlank { "Stop" }
    "routes" -> entry.fields["name"].orEmpty().ifBlank { "Route" }
    "fares" -> "${entry.fields["origin"].orEmpty()} → ${entry.fields["destination"].orEmpty()}"
    "income" -> entry.fields["category"].orEmpty().ifBlank { "Income" }
    "expense" -> entry.fields["category"].orEmpty().ifBlank { "Expense" }
    "adjustment" -> entry.fields["category"].orEmpty().ifBlank { "Financial adjustment" }
    "reminders" -> entry.fields["title"].orEmpty().ifBlank { "Reminder" }
    else -> "Record"
}

private fun formatRupees(paise: Long): String = "₹${Money.formatPaise(paise)}"
private fun formatRupeesSigned(paise: Long): String = if (paise < 0) "−₹${Money.formatPaise(if (paise == Long.MIN_VALUE) Long.MAX_VALUE else -paise)}" else formatRupees(paise)
private fun isIsoDate(value: String): Boolean = try {
    LocalDate.parse(value)
    true
} catch (_: DateTimeParseException) {
    false
}
