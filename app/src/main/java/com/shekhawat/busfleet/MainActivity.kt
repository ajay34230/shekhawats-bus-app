@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.shekhawat.busfleet

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.shekhawat.busfleet.data.BusFleetRepository
import com.shekhawat.busfleet.data.DashboardTotals
import com.shekhawat.busfleet.data.CashbookTotals
import com.shekhawat.busfleet.data.FinancialRecord
import com.shekhawat.busfleet.data.FareRow
import com.shekhawat.busfleet.data.FleetBus
import com.shekhawat.busfleet.data.Reminder
import com.shekhawat.busfleet.data.RouteSummary
import com.shekhawat.busfleet.data.StopOption
import com.shekhawat.busfleet.data.TicketReceipt
import com.shekhawat.busfleet.data.Money
import com.shekhawat.busfleet.data.DateTimes
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors
import java.util.UUID

private val Navy = Color(0xFF102A43)
private val Teal = Color(0xFF087E78)
private val Canvas = Color(0xFFF4F7F8)
private val Ink = Color(0xFF172B3A)

class MainActivity : ComponentActivity() {
    private lateinit var io: ExecutorService
    private lateinit var repository: BusFleetRepository
    private val notificationPermission = registerForActivityResult(ActivityResultContracts.RequestPermission()) { }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        io = Executors.newSingleThreadExecutor()
        repository = BusFleetRepository(applicationContext)
        setContent { MaterialTheme(colorScheme = lightColorScheme(primary = Teal, secondary = Navy, background = Canvas, surface = Color.White)) {
            BusFleetApp(repository, io, onRequestNotifications = {
                if (android.os.Build.VERSION.SDK_INT >= 33 && checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) != android.content.pm.PackageManager.PERMISSION_GRANTED) {
                    notificationPermission.launch(android.Manifest.permission.POST_NOTIFICATIONS)
                }
            })
        } }
    }
    override fun onDestroy() {
        if (::io.isInitialized && ::repository.isInitialized) {
            io.execute { repository.close() }
            io.shutdown()
        }
        super.onDestroy()
    }
}

private enum class Destination(val label: String) { HOME("Home"), FLEET("Fleet"), ROUTES("Routes"), MONEY("Money"), MORE("More") }
private data class AppSnapshot(
    val routes: List<RouteSummary>, val buses: List<FleetBus>, val totals: DashboardTotals,
    val stops: List<StopOption>, val fares: List<FareRow>, val businessDayCutoff: String?,
    val tickets: List<TicketReceipt>, val pendingTickets: List<TicketReceipt>, val cashbook: CashbookTotals,
    val ledger: List<FinancialRecord>, val reminders: List<Reminder>
)

@Composable
private fun BusFleetApp(repo: BusFleetRepository, io: ExecutorService, onRequestNotifications: () -> Unit) {
    val appContext = androidx.compose.ui.platform.LocalContext.current.applicationContext
    var selected by remember { mutableStateOf(Destination.HOME) }
    var routes by remember { mutableStateOf(emptyList<RouteSummary>()) }
    var buses by remember { mutableStateOf(emptyList<FleetBus>()) }
    var stops by remember { mutableStateOf(emptyList<StopOption>()) }
    var fares by remember { mutableStateOf(emptyList<FareRow>()) }
    var businessDayCutoff by remember { mutableStateOf<String?>(null) }
    var totals by remember { mutableStateOf(DashboardTotals(0, 0, 0, 0)) }
    var cashbook by remember { mutableStateOf(CashbookTotals(0, 0, 0)) }
    var ledger by remember { mutableStateOf(emptyList<FinancialRecord>()) }
    var reminders by remember { mutableStateOf(emptyList<Reminder>()) }
    var tickets by remember { mutableStateOf(emptyList<TicketReceipt>()) }
    var pendingTickets by remember { mutableStateOf(emptyList<TicketReceipt>()) }
    var collectingTicket by remember { mutableStateOf<TicketReceipt?>(null) }
    var notice by remember { mutableStateOf<String?>(null) }
    var busy by remember { mutableStateOf(false) }
    var createRoute by remember { mutableStateOf(false) }
    var setFare by remember { mutableStateOf<RouteSummary?>(null) }
    var issueTicket by remember { mutableStateOf(false) }
    var addExpense by remember { mutableStateOf(false) }
    var addIncome by remember { mutableStateOf(false) }
    var addBus by remember { mutableStateOf(false) }
    var editingBus by remember { mutableStateOf<FleetBus?>(null) }
    var archivingBus by remember { mutableStateOf<FleetBus?>(null) }
    var addReminder by remember { mutableStateOf(false) }
    var editingReminder by remember { mutableStateOf<Reminder?>(null) }
    var deletingReminder by remember { mutableStateOf<Reminder?>(null) }
    var addStop by remember { mutableStateOf(false) }
    var editingStop by remember { mutableStateOf<StopOption?>(null) }
    var archivingStop by remember { mutableStateOf<StopOption?>(null) }
    var archivingRoute by remember { mutableStateOf<RouteSummary?>(null) }
    var settings by remember { mutableStateOf(false) }
    var recordToReverse by remember { mutableStateOf<FinancialRecord?>(null) }
    val snackbarHostState = remember { SnackbarHostState() }

    fun reload() {
        busy = true
        io.execute {
            val r = runCatching {
                AppSnapshot(repo.routes(), repo.buses(), repo.todayTotals(), repo.stops(), repo.activeFares(), repo.setting("business_day_cutoff"), repo.recentTickets(), repo.pendingTickets(), repo.cashbookTotals(0L, Long.MAX_VALUE), repo.financialRecords(), repo.reminders())
            }
            // Compose state is updated on the main executor supplied by Activity below.
            MainThread.post {
                r.onSuccess {
                    routes = it.routes; buses = it.buses; totals = it.totals; stops = it.stops; fares = it.fares; businessDayCutoff = it.businessDayCutoff; tickets = it.tickets
                    pendingTickets = it.pendingTickets; cashbook = it.cashbook; ledger = it.ledger; reminders = it.reminders
                }
                    .onFailure { notice = it.message ?: "Could not load saved data." }
                busy = false
            }
        }
    }
    LaunchedEffect(Unit) { reload() }
    LaunchedEffect(notice) {
        notice?.let { snackbarHostState.showSnackbar(it, withDismissAction = true) }
        notice = null
    }

    Scaffold(containerColor = Canvas, snackbarHost = { SnackbarHost(snackbarHostState) }, topBar = {
            TopAppBar(title = { Column {
            Text("BUSFLEET PRO", style = MaterialTheme.typography.labelMedium, color = Color(0xFFB7D8D4), fontWeight = FontWeight.Bold)
            Text("${selected.label}", style = MaterialTheme.typography.titleLarge, color = Color.White, fontWeight = FontWeight.SemiBold)
        } }, colors = TopAppBarDefaults.topAppBarColors(containerColor = Navy))
    }, bottomBar = {
        NavigationBar(containerColor = Color.White) {
                Destination.entries.forEach { destination ->
                NavigationBarItem(selected = selected == destination, onClick = { selected = destination },
                    icon = { Text(destination.label.take(1), fontWeight = FontWeight.Bold) }, label = { Text(destination.label) })
            }
        }
    }) { padding ->
        Box(Modifier.fillMaxSize().padding(padding)) {
            when (selected) {
                Destination.HOME -> DashboardScreen(totals, routes.size, tickets, businessDayCutoff, busy,
                    onNewTicket = { issueTicket = true }, onAddRoute = { createRoute = true }, onAddExpense = { addExpense = true })
                Destination.FLEET -> FleetScreen(buses, busy, { addBus = true }, { editingBus = it }, { archivingBus = it })
                Destination.ROUTES -> RoutesScreen(routes, stops, fares, busy, { createRoute = true }, { setFare = it }, { addStop = true }, { editingStop = it }, { archivingStop = it }, { archivingRoute = it })
                Destination.MONEY -> MoneyScreen(totals, cashbook, ledger, tickets, pendingTickets, routes, { addIncome = true }, { addExpense = true }, { issueTicket = true }, { recordToReverse = it }, { collectingTicket = it }, repo, io, ::reload) { notice = it }
                Destination.MORE -> MoreScreen(reminders, { addReminder = true }, { settings = true }, { editingReminder = it }, { deletingReminder = it }, { id ->
                    io.execute { val result = runCatching { repo.completeReminder(id) }; MainThread.post {
                        result.onSuccess { ReminderScheduler.cancel(appContext, id) }.onFailure { notice = it.message ?: "Reminder could not be updated." }
                        reload()
                    } }
                })
            }
        }
    }

    if (createRoute) RouteDialog(onDismiss = { createRoute = false }, onSave = { name, code, stops ->
        createRoute = false; busy = true
        io.execute { val result = runCatching { repo.createRoute(name, code, stops) }; MainThread.post { busy = false; notice = result.fold({ "Route saved. Add station-pair fares before issuing tickets." }, { it.message ?: "Route could not be saved." }); reload() } }
    })
    setFare?.let { route -> FareDialog(route, fares.filter { it.routeId == route.id }, onDismiss = { setFare = null }, onSave = { fromIndex, toIndex, fare ->
        setFare = null; busy = true
        val origin = route.stops.getOrNull(fromIndex).orEmpty(); val destination = route.stops.getOrNull(toIndex).orEmpty()
        io.execute { val result = runCatching { repo.setFare(route.id, fromIndex, toIndex, fare) }; MainThread.post { busy = false; notice = result.fold({ "Fare saved for $origin to $destination." }, { it.message ?: "Fare could not be saved." }); reload() } }
    }) }
    if (issueTicket) TicketDialog(routes, repo, io, onDismiss = { issueTicket = false }, onIssued = { message -> issueTicket = false; notice = message; reload() })
    collectingTicket?.let { ticket -> CollectTicketDialog(ticket, onDismiss = { collectingTicket = null }, onCollect = { method ->
        collectingTicket = null
        busy = true
        io.execute { val result = runCatching { repo.collectTicketPayment(ticket.id, method) }; MainThread.post {
            busy = false
            notice = result.fold({ "${money(ticket.totalPaise)} collected for ${ticket.serial}." }, { it.message ?: "Ticket payment could not be recorded." })
            reload()
        } }
    }) }
    if (addExpense) ExpenseDialog(onDismiss = { addExpense = false }, onSave = { category, note, amount ->
        addExpense = false; busy = true
        io.execute { val result = runCatching { repo.recordExpense(category, note, amount) }; MainThread.post { busy = false; notice = result.fold({ "Expense recorded." }, { it.message ?: "Expense could not be saved." }); reload() } }
    })
    if (addIncome) IncomeDialog(onDismiss = { addIncome = false }, onSave = { category, note, amount ->
        addIncome = false; busy = true
        io.execute { val result = runCatching { repo.recordIncome(category, note, amount) }; MainThread.post { busy = false; notice = result.fold({ "Income recorded." }, { it.message ?: "Income could not be saved." }); reload() } }
    })
    if (addBus) BusDialog(onDismiss = { addBus = false }, onSave = { number, registration, model ->
        addBus = false; busy = true
        io.execute { val result = runCatching { repo.addBus(number, registration, model) }; MainThread.post { busy = false; notice = result.fold({ "Bus added to fleet." }, { it.message ?: "Bus could not be saved." }); reload() } }
    })
    editingBus?.let { bus -> BusDialog(bus, onDismiss = { editingBus = null }, onSave = { number, registration, model ->
        editingBus = null; busy = true
        io.execute { val result = runCatching { repo.updateBus(bus.id, number, registration, model) }; MainThread.post { busy = false; notice = result.fold({ "Bus record updated." }, { it.message ?: "Bus could not be updated." }); reload() } }
    }) }
    archivingBus?.let { bus -> ConfirmDialog("Archive ${bus.fleetNumber}?", "The bus record will remain in the local history.", onDismiss = { archivingBus = null }, onConfirm = {
        archivingBus = null
        io.execute { val result = runCatching { repo.archiveBus(bus.id) }; MainThread.post { result.onSuccess { notice = "Bus archived." }.onFailure { notice = it.message ?: "Bus could not be archived." }; reload() } }
    }) }
    if (addStop) StopDialog(null, onDismiss = { addStop = false }, onSave = { name ->
        addStop = false
        io.execute { val result = runCatching { repo.createStop(name) }; MainThread.post { result.onSuccess { notice = "Stop added." }.onFailure { notice = it.message ?: "Stop could not be saved." }; reload() } }
    })
    editingStop?.let { stop -> StopDialog(stop, onDismiss = { editingStop = null }, onSave = { name ->
        editingStop = null
        io.execute { val result = runCatching { repo.renameStop(stop.id, name) }; MainThread.post { result.onSuccess { notice = "Stop name updated. Existing ticket snapshots remain unchanged." }.onFailure { notice = it.message ?: "Stop could not be updated." }; reload() } }
    }) }
    archivingStop?.let { stop -> ConfirmDialog("Archive ${stop.name}?", "Stops used by a route are protected from archiving.", onDismiss = { archivingStop = null }, onConfirm = {
        archivingStop = null
        io.execute { val result = runCatching { repo.archiveStop(stop.id) }; MainThread.post { result.onSuccess { notice = "Stop archived." }.onFailure { notice = it.message ?: "Stop could not be archived." }; reload() } }
    }) }
    archivingRoute?.let { route -> ConfirmDialog("Archive ${route.code}?", "Routes with ticket history cannot be archived.", onDismiss = { archivingRoute = null }, onConfirm = {
        archivingRoute = null
        io.execute { val result = runCatching { repo.archiveRoute(route.id) }; MainThread.post { result.onSuccess { notice = "Route archived." }.onFailure { notice = it.message ?: "Route could not be archived." }; reload() } }
    }) }
    if (addReminder) ReminderDialog(onDismiss = { addReminder = false }, onSave = { title, due, note ->
        addReminder = false; busy = true
        io.execute { val result = runCatching { repo.createReminder(title, due, note) }; MainThread.post {
            busy = false
            result.onSuccess { id -> ReminderScheduler.schedule(appContext, id, title, due); onRequestNotifications(); notice = "Reminder saved and scheduled. Allow notifications so it can alert you." }
                .onFailure { notice = it.message ?: "Reminder could not be saved." }
            reload()
        } }
    })
    editingReminder?.let { reminder -> ReminderDialog(reminder, onDismiss = { editingReminder = null }, onSave = { title, due, note ->
        editingReminder = null; busy = true
        io.execute { val result = runCatching { repo.updateReminder(reminder.id, title, due, note) }; MainThread.post {
            busy = false
            result.onSuccess { ReminderScheduler.schedule(appContext, reminder.id, title, due); notice = "Reminder updated and rescheduled." }
                .onFailure { notice = it.message ?: "Reminder could not be updated." }
            reload()
        } }
    }) }
    deletingReminder?.let { reminder -> ConfirmDialog("Remove ${reminder.title}?", "This reminder will be removed from the open list.", onDismiss = { deletingReminder = null }, onConfirm = {
        deletingReminder = null
        io.execute { val result = runCatching { repo.deleteReminder(reminder.id) }; MainThread.post {
            result.onSuccess { ReminderScheduler.cancel(appContext, reminder.id); notice = "Reminder removed." }
                .onFailure { notice = it.message ?: "Reminder could not be removed." }
            reload()
        } }
    }) }
    if (settings) SettingsDialog(repo, io, onDismiss = { settings = false }, onSaved = { notice = it; reload() })
    recordToReverse?.let { record -> CorrectionDialog(record, onDismiss = { recordToReverse = null }, onConfirm = { reason ->
        recordToReverse = null
        io.execute { val result = runCatching { repo.reverseFinancialRecord(record.id, reason) }; MainThread.post { result.onSuccess { notice = "Correction posted. Original financial history remains in the ledger." }.onFailure { notice = it.message ?: "Correction could not be saved." }; reload() } }
    }) }
}

@Composable
private fun DashboardScreen(totals: DashboardTotals, routeCount: Int, recent: List<TicketReceipt>, cutoff: String?, busy: Boolean,
                            onNewTicket: () -> Unit, onAddRoute: () -> Unit, onAddExpense: () -> Unit) {
    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item { Column { Text("Today at a glance", style = MaterialTheme.typography.headlineSmall, color = Ink, fontWeight = FontWeight.Bold); Text(if (cutoff.isNullOrBlank()) "Business day starts at midnight until configured" else "Business day cutoff · $cutoff", color = Color.Gray, style = MaterialTheme.typography.bodySmall) } }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MetricCard("Ticket sales", money(totals.incomePaise), Modifier.weight(1f))
                MetricCard("Expenses", money(totals.expensePaise), Modifier.weight(1f))
            }
        }
        item { MetricCard("Operating result · today", money(totals.incomePaise - totals.expensePaise), Modifier.fillMaxWidth()) }
        item { MetricCard("Tickets issued today", totals.ticketCount.toString(), Modifier.fillMaxWidth()) }
        item { MetricCard("Pending ticket collection", money(totals.pendingPaise), Modifier.fillMaxWidth()) }
        item { SectionTitle("Quick actions") }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                ActionButton("Issue ticket", "Record an origin-to-destination sale", onNewTicket)
                ActionButton("Add expense", "Fuel, repair, staff or other expense", onAddExpense)
                ActionButton("Set up route", "$routeCount active routes · add stops and fares", onAddRoute)
            }
        }
        item { SectionTitle("Recent tickets") }
        if (busy) item { LinearProgressIndicator(Modifier.fillMaxWidth()) }
        if (recent.isEmpty()) item { EmptyCard("No ticket sales recorded yet", "Set up a route and its fares to begin issuing tickets.") }
        items(recent.take(5), key = { it.serial }) { TicketRow(it) }
    }
}

@Composable
private fun RoutesScreen(routes: List<RouteSummary>, stops: List<StopOption>, fares: List<FareRow>, busy: Boolean, onAdd: () -> Unit, onSetFare: (RouteSummary) -> Unit,
                         onAddStop: () -> Unit, onEditStop: (StopOption) -> Unit, onArchiveStop: (StopOption) -> Unit,
                         onArchiveRoute: (RouteSummary) -> Unit) {
    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { Row(verticalAlignment = Alignment.CenterVertically) { Column(Modifier.weight(1f)) { Text("Routes & stations", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = Ink); Text("Define each route in travel order.", color = Color.Gray) }; Column { Button(onClick = onAdd) { Text("Add route") }; TextButton(onClick = onAddStop) { Text("Add stop") } } } }
        if (busy) item { LinearProgressIndicator(Modifier.fillMaxWidth()) }
        item { SectionTitle("Active routes") }
        if (routes.isEmpty()) item { EmptyCard("No routes configured", "Add a route with its main and intermediate stations.") }
        items(routes, key = { it.id }) { route ->
            Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(18.dp)) {
                Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("${route.code} · ${route.name}", fontWeight = FontWeight.Bold, color = Ink, style = MaterialTheme.typography.titleMedium)
                    Text(if (route.stops.isEmpty()) "Stops not configured" else route.stops.mapIndexed { index, stop -> "${index + 1}. $stop" }.joinToString("  ›  "), color = Color.DarkGray)
                    val routeFares = fares.filter { it.routeId == route.id }
                    if (routeFares.isEmpty()) Text("No station fares configured", color = Color.Gray, style = MaterialTheme.typography.bodySmall)
                    else Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        routeFares.forEach { fare -> Text("${fare.fromPosition + 1}. ${fare.origin} → ${fare.toPosition + 1}. ${fare.destination} · ${money(fare.amountPaise)}", color = Color.DarkGray, style = MaterialTheme.typography.bodySmall) }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) { OutlinedButton(onClick = { onSetFare(route) }) { Text("Configure station fares") }; TextButton(onClick = { onArchiveRoute(route) }) { Text("Archive") } }
                }
            }
        }
        item { SectionTitle("Reusable stops") }
        if (stops.isEmpty()) item { EmptyCard("No stops saved", "Add a stop here or enter stop names while creating a route.") }
        items(stops, key = { "stop-${it.id}" }) { stop -> Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(14.dp)) {
            Row(Modifier.fillMaxWidth().padding(start = 14.dp, top = 8.dp, bottom = 8.dp, end = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(stop.name, Modifier.weight(1f), color = Ink, fontWeight = FontWeight.SemiBold)
                TextButton(onClick = { onEditStop(stop) }) { Text("Rename") }
                TextButton(onClick = { onArchiveStop(stop) }) { Text("Archive") }
            }
        } }
    }
}

@Composable
private fun TicketsScreen(tickets: List<TicketReceipt>, routes: List<RouteSummary>, onIssue: () -> Unit) {
    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { Row(verticalAlignment = Alignment.CenterVertically) { Text("Ticket register", Modifier.weight(1f), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = Ink); Button(onClick = onIssue, enabled = routes.isNotEmpty()) { Text("Issue") } } }
        if (routes.isEmpty()) item { EmptyCard("Ticketing needs a route", "Add a route, then configure fares between its stations.") }
        if (tickets.isEmpty()) item { EmptyCard("No tickets yet", "Saved tickets will appear here after a sale.") }
        items(tickets, key = { it.serial }) { TicketRow(it) }
    }
}

@Composable
private fun ExpensesScreen(total: Long, onAdd: () -> Unit) {
    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text("Expenses", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = Ink)
        MetricCard("Today's recorded expenses", money(total), Modifier.fillMaxWidth())
        Text("Entries are retained in the local ledger. Corrections and category reports are planned in the next finance implementation slice.", color = Color.DarkGray)
        Button(onClick = onAdd) { Text("Record expense") }
    }
}

@Composable
private fun ReportsScreen(totals: DashboardTotals, recentCount: Int) {
    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Daily summary", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = Ink)
        MetricCard("Paid ticket income · today", money(totals.incomePaise), Modifier.fillMaxWidth())
        MetricCard("Expenses · today", money(totals.expensePaise), Modifier.fillMaxWidth())
        MetricCard("Paid tickets in recent list", recentCount.toString(), Modifier.fillMaxWidth())
        Text("Daily totals use the phone's local calendar day. Business-day cutoff and financial-year start remain unconfigured.", color = Color.DarkGray)
    }
}

@Composable
private fun RouteDialog(onDismiss: () -> Unit, onSave: (String, String, List<String>) -> Unit) {
    var name by remember { mutableStateOf("") }; var code by remember { mutableStateOf("") }; var stops by remember { mutableStateOf("") }
    AlertDialog(onDismissRequest = onDismiss, title = { Text("Add route") }, text = { Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(name, { name = it }, label = { Text("Route name") }, singleLine = true)
        OutlinedTextField(code, { code = it }, label = { Text("Route code") }, singleLine = true)
        OutlinedTextField(stops, { stops = it }, label = { Text("Stations in order") }, supportingText = { Text("Separate names with commas; include intermediate stations.") }, minLines = 2)
    } }, confirmButton = { Button(onClick = { onSave(name, code, stops.split(',')) }) { Text("Save route") } }, dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } })
}

@Composable
private fun FareDialog(route: RouteSummary, currentFares: List<FareRow>, onDismiss: () -> Unit, onSave: (Int, Int, Long) -> Unit) {
    var originIndex by remember { mutableIntStateOf(0) }
    var destinationIndex by remember { mutableIntStateOf(1) }
    var fare by remember(route.id, currentFares) { mutableStateOf(currentFares.firstOrNull { it.fromPosition == 0 && it.toPosition == 1 }?.let { paiseInput(it.amountPaise) }.orEmpty()) }
    var error by remember { mutableStateOf<String?>(null) }
    var originExpanded by remember { mutableStateOf(false) }; var destinationExpanded by remember { mutableStateOf(false) }
    LaunchedEffect(originIndex, destinationIndex, currentFares) {
        fare = currentFares.firstOrNull { it.fromPosition == originIndex && it.toPosition == destinationIndex }
            ?.let { paiseInput(it.amountPaise) }.orEmpty()
    }
    AlertDialog(onDismissRequest = onDismiss, title = { Text("Station-pair fare · ${route.code}") }, text = { Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (route.stops.size < 2) Text("This route needs at least two stops.") else {
            ExposedDropdownMenuBox(originExpanded, { originExpanded = it }) {
                OutlinedTextField("${originIndex + 1}. ${route.stops.getOrNull(originIndex).orEmpty()}", {}, readOnly = true, label = { Text("From") }, modifier = Modifier.menuAnchor().fillMaxWidth())
                ExposedDropdownMenu(originExpanded, { originExpanded = false }) { route.stops.dropLast(1).forEachIndexed { index, name -> DropdownMenuItem(text = { Text("${index + 1}. $name") }, onClick = { originIndex = index; if (destinationIndex <= index) destinationIndex = index + 1; originExpanded = false }) } }
            }
            ExposedDropdownMenuBox(destinationExpanded, { destinationExpanded = it }) {
                OutlinedTextField("${destinationIndex + 1}. ${route.stops.getOrNull(destinationIndex).orEmpty()}", {}, readOnly = true, label = { Text("To") }, modifier = Modifier.menuAnchor().fillMaxWidth())
                ExposedDropdownMenu(destinationExpanded, { destinationExpanded = false }) { route.stops.drop(originIndex + 1).forEachIndexed { offset, name -> val index = originIndex + 1 + offset; DropdownMenuItem(text = { Text("${index + 1}. $name") }, onClick = { destinationIndex = index; destinationExpanded = false }) } }
            }
            OutlinedTextField(fare, { fare = it }, label = { Text("Fare in rupees") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true)
            Text("Set a separate fare for each origin and destination pair. Saving a changed fare retains the previous amount in history.", style = MaterialTheme.typography.bodySmall)
            error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        }
    } }, confirmButton = { Button(enabled = route.stops.size >= 2, onClick = { runCatching { rupeesToPaise(fare) }.onSuccess { onSave(originIndex, destinationIndex, it) }.onFailure { error = "Enter a valid fare with up to two decimal places." } }) { Text("Save fare") } }, dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } })
}

@Composable
private fun TicketDialog(routes: List<RouteSummary>, repo: BusFleetRepository, io: ExecutorService, onDismiss: () -> Unit, onIssued: (String) -> Unit) {
    var routeId by remember { mutableLongStateOf(routes.firstOrNull()?.id ?: 0L) }
    val route = routes.firstOrNull { it.id == routeId }
    var originIndex by remember { mutableIntStateOf(0) }
    var destinationIndex by remember { mutableIntStateOf(1) }
    var count by remember { mutableStateOf("1") }; var payment by remember { mutableStateOf("CASH") }; var saving by remember { mutableStateOf(false) }; var error by remember { mutableStateOf<String?>(null) }
    var farePaise by remember { mutableStateOf<Long?>(null) }
    var fareLoading by remember { mutableStateOf(false) }
    val idempotencyKey = remember { UUID.randomUUID().toString() }
    var routeExpanded by remember { mutableStateOf(false) }; var originExpanded by remember { mutableStateOf(false) }; var destinationExpanded by remember { mutableStateOf(false) }
    LaunchedEffect(routeId, originIndex, destinationIndex) {
        farePaise = null
        if (route != null && originIndex in route.stops.indices && destinationIndex in route.stops.indices) {
            fareLoading = true
            io.execute { val value = runCatching { repo.farePaise(routeId, originIndex, destinationIndex) }.getOrNull(); MainThread.post { farePaise = value; fareLoading = false } }
        }
    }
    AlertDialog(onDismissRequest = onDismiss, title = { Text("Issue ticket") }, text = { Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (routes.isEmpty() || route == null) Text("Set up a route and fares before ticketing.") else {
            ExposedDropdownMenuBox(routeExpanded, { routeExpanded = it }) {
                OutlinedTextField("${route.code} · ${route.name}", {}, readOnly = true, enabled = !saving, label = { Text("Route") }, modifier = Modifier.menuAnchor().fillMaxWidth())
                ExposedDropdownMenu(routeExpanded, { routeExpanded = false }) { routes.forEach { item -> DropdownMenuItem(text = { Text("${item.code} · ${item.name}") }, onClick = { routeId = item.id; originIndex = 0; destinationIndex = 1; routeExpanded = false }) } }
            }
            if (route.stops.size >= 2) {
                ExposedDropdownMenuBox(originExpanded, { originExpanded = it }) {
                    OutlinedTextField("${originIndex + 1}. ${route.stops.getOrNull(originIndex).orEmpty()}", {}, readOnly = true, enabled = !saving, label = { Text("From") }, modifier = Modifier.menuAnchor().fillMaxWidth())
                    ExposedDropdownMenu(originExpanded, { originExpanded = false }) { route.stops.dropLast(1).forEachIndexed { index, name -> DropdownMenuItem(text = { Text("${index + 1}. $name") }, onClick = { originIndex = index; if (destinationIndex <= index) destinationIndex = index + 1; originExpanded = false }) } }
                }
                ExposedDropdownMenuBox(destinationExpanded, { destinationExpanded = it }) {
                    OutlinedTextField("${destinationIndex + 1}. ${route.stops.getOrNull(destinationIndex).orEmpty()}", {}, readOnly = true, enabled = !saving, label = { Text("To") }, modifier = Modifier.menuAnchor().fillMaxWidth())
                    ExposedDropdownMenu(destinationExpanded, { destinationExpanded = false }) { route.stops.drop(originIndex + 1).forEachIndexed { offset, name -> val index = originIndex + 1 + offset; DropdownMenuItem(text = { Text("${index + 1}. $name") }, onClick = { destinationIndex = index; destinationExpanded = false }) } }
                }
            } else Text("Add at least two stops to this route.")
            OutlinedTextField(count, { count = it.filter(Char::isDigit).take(2) }, enabled = !saving, label = { Text("Passengers") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true)
            Text(if (fareLoading) "Checking configured fare…" else if (farePaise == null) "No fare configured for this station pair." else {
                val passengerCount = count.toIntOrNull()?.toLong() ?: 0L
                val total = farePaise?.let { runCatching { Math.multiplyExact(it, passengerCount) }.getOrNull() }
                if (total == null) "Invalid passenger count." else "Total: ${money(total)}"
            }, color = if (farePaise == null && !fareLoading) MaterialTheme.colorScheme.error else Teal, fontWeight = FontWeight.SemiBold)
            Text("Payment", fontWeight = FontWeight.SemiBold)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) { listOf("CASH", "UPI_PENDING", "CREDIT").forEach { value -> FilterChip(selected = payment == value, enabled = !saving, onClick = { payment = value }, label = { Text(value.replace('_', ' ')) }) } }
            error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        }
    } }, confirmButton = { Button(enabled = route != null && farePaise != null && count.toIntOrNull()?.let { it in 1..99 } == true && !saving, onClick = {
        val passengerCount = count.toIntOrNull()
        if (route == null || passengerCount == null || originIndex !in route.stops.indices || destinationIndex !in route.stops.indices || originIndex >= destinationIndex) { error = "Choose a valid route, destination and passenger count."; return@Button }
        val selectedRouteId = route.id
        val selectedOriginIndex = originIndex
        val selectedDestinationIndex = destinationIndex
        val selectedPayment = payment
        saving = true
        io.execute {
            val result = runCatching { repo.issueTicket(selectedRouteId, selectedOriginIndex, selectedDestinationIndex, passengerCount, selectedPayment, idempotencyKey) }
            MainThread.post { saving = false; result.fold({ onIssued("Ticket ${it.serial} saved · ${money(it.totalPaise)} · ${it.paymentStatus.lowercase()}.") }, { error = it.message ?: "Ticket could not be saved." }) }
        }
    }) { Text(if (saving) "Saving…" else "Issue ticket") } }, dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } })
}

@Composable
private fun ExpenseDialog(onDismiss: () -> Unit, onSave: (String, String, Long) -> Unit) {
    var category by remember { mutableStateOf("Fuel") }; var description by remember { mutableStateOf("") }; var amount by remember { mutableStateOf("") }; var expanded by remember { mutableStateOf(false) }; var error by remember { mutableStateOf<String?>(null) }
    val categories = listOf("Fuel", "Maintenance", "Staff", "Toll", "Other")
    AlertDialog(onDismissRequest = onDismiss, title = { Text("Record expense") }, text = { Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        ExposedDropdownMenuBox(expanded, { expanded = it }) { OutlinedTextField(category, {}, readOnly = true, label = { Text("Category") }, modifier = Modifier.menuAnchor().fillMaxWidth()); ExposedDropdownMenu(expanded, { expanded = false }) { categories.forEach { DropdownMenuItem(text = { Text(it) }, onClick = { category = it; expanded = false }) } } }
        OutlinedTextField(description, { description = it }, label = { Text("Description") }, singleLine = true)
        OutlinedTextField(amount, { amount = it }, label = { Text("Amount in rupees") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true)
        error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
    } }, confirmButton = { Button(onClick = { runCatching { rupeesToPaise(amount) }.onSuccess { if (it > 0) onSave(category, description, it) else error = "Amount must be greater than zero." }.onFailure { error = "Enter a valid amount with up to two decimal places." } }) { Text("Save expense") } }, dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } })
}

@Composable private fun MetricCard(label: String, value: String, modifier: Modifier = Modifier) {
    Card(modifier, colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(18.dp)) { Column(Modifier.padding(16.dp)) { Text(label, color = Color.Gray, style = MaterialTheme.typography.bodyMedium); Spacer(Modifier.height(6.dp)); Text(value, color = Ink, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold) } }
}
@Composable private fun ActionButton(title: String, subtitle: String, onClick: () -> Unit) {
    Card(Modifier.fillMaxWidth().clickable(onClick = onClick), colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(16.dp)) { Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) { Column(Modifier.weight(1f)) { Text(title, fontWeight = FontWeight.SemiBold, color = Ink); Text(subtitle, color = Color.Gray, style = MaterialTheme.typography.bodySmall) }; Text("›", color = Teal, style = MaterialTheme.typography.headlineSmall) } }
}
@Composable private fun SectionTitle(text: String) { Text(text, style = MaterialTheme.typography.titleMedium, color = Ink, fontWeight = FontWeight.Bold) }
@Composable private fun EmptyCard(title: String, message: String) { Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(16.dp)) { Column(Modifier.fillMaxWidth().padding(18.dp)) { Text(title, fontWeight = FontWeight.SemiBold, color = Ink); Spacer(Modifier.height(4.dp)); Text(message, color = Color.Gray) } } }
@Composable private fun TicketRow(ticket: TicketReceipt) {
    Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(14.dp)) { Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row { Text(ticket.serial, Modifier.weight(1f), color = Ink, fontWeight = FontWeight.Bold); Text(money(ticket.totalPaise), color = Teal, fontWeight = FontWeight.Bold) }
        Text("${ticket.origin} → ${ticket.destination} · ${ticket.passengers} passenger${if (ticket.passengers == 1) "" else "s"}", color = Color.DarkGray)
        Text("${ticket.route} · ${ticket.paymentStatus}", color = Color.Gray, style = MaterialTheme.typography.bodySmall)
    } }
}

private fun rupeesToPaise(value: String): Long {
    return Money.rupeesToPaise(value)
}
private fun money(paise: Long): String = Money.formatPaise(paise)
private fun paiseInput(paise: Long): String = "${paise / 100}.${(paise % 100).toString().padStart(2, '0')}"

/** Posts repository completions to Android's main looper without adding another framework. */
private object MainThread {
    private val handler by lazy { android.os.Handler(android.os.Looper.getMainLooper()) }
    fun post(block: () -> Unit) = handler.post(block)
}

@Composable
private fun FleetScreen(buses: List<FleetBus>, busy: Boolean, onAdd: () -> Unit, onEdit: (FleetBus) -> Unit, onArchive: (FleetBus) -> Unit) {
    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { Row(verticalAlignment = Alignment.CenterVertically) { Column(Modifier.weight(1f)) { Text("Fleet", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = Ink); Text("Local bus register", color = Color.Gray) }; Button(onClick = onAdd) { Text("Add bus") } } }
        if (busy) item { LinearProgressIndicator(Modifier.fillMaxWidth()) }
        if (buses.isEmpty()) item { EmptyCard("No buses registered", "Add a fleet number and vehicle registration to start your fleet register.") }
        items(buses, key = { it.id }) { bus -> Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(16.dp)) {
            Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(bus.fleetNumber, color = Ink, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                Text(bus.registration, color = Teal, fontWeight = FontWeight.SemiBold)
                Text(bus.model.ifBlank { "Model not recorded" }, color = Color.Gray)
                Row(verticalAlignment = Alignment.CenterVertically) { Text(bus.status, Modifier.weight(1f), color = Color.Gray, style = MaterialTheme.typography.labelSmall); if (bus.status != "ARCHIVED") { TextButton(onClick = { onEdit(bus) }) { Text("Edit") }; TextButton(onClick = { onArchive(bus) }) { Text("Archive") } } }
            }
        } }
    }
}

@Composable
private fun MoneyScreen(totals: DashboardTotals, cashbook: CashbookTotals, ledger: List<FinancialRecord>, tickets: List<TicketReceipt>, pendingTickets: List<TicketReceipt>, routes: List<RouteSummary>,
                       onIncome: () -> Unit, onExpense: () -> Unit, onTicket: () -> Unit, onCorrect: (FinancialRecord) -> Unit,
                       onCollect: (TicketReceipt) -> Unit,
                       repo: BusFleetRepository, io: ExecutorService, refresh: () -> Unit, onNotice: (String) -> Unit) {
    var settlement by remember { mutableStateOf(false) }
    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { Text("Money & records", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = Ink) }
        item { Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) { MetricCard("Today's income", money(totals.incomePaise), Modifier.weight(1f)); MetricCard("Today's expenses", money(totals.expensePaise), Modifier.weight(1f)) } }
        item { MetricCard("Net recorded result today", money(totals.incomePaise - totals.expensePaise), Modifier.fillMaxWidth()) }
        item { MetricCard("Uncollected ticket amounts · today", money(totals.pendingPaise), Modifier.fillMaxWidth()) }
        item { Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(16.dp)) { Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text("Cashbook to date", fontWeight = FontWeight.Bold, color = Ink)
            Text("Received ${money(cashbook.receivedPaise)}  ·  Paid ${money(cashbook.paidPaise)}  ·  Settled ${money(cashbook.settlementsPaise)}")
            Text("Balance ${money(cashbook.balancePaise)}", fontWeight = FontWeight.SemiBold)
            OutlinedButton(onClick = { settlement = true }) { Text("Record cash settlement") }
        } } }
        item { Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = onIncome, modifier = Modifier.weight(1f)) { Text("Other income") }
            Button(onClick = onExpense, modifier = Modifier.weight(1f)) { Text("Expense") }
        } }
        item { OutlinedButton(onClick = onTicket, enabled = routes.isNotEmpty(), modifier = Modifier.fillMaxWidth()) { Text("Issue passenger ticket") } }
        item { SectionTitle("Pending ticket collections") }
        if (pendingTickets.isEmpty()) item { EmptyCard("No pending ticket payments", "Credit and pending UPI tickets appear here until marked collected.") }
        items(pendingTickets, key = { "pending-${it.serial}" }) { ticket ->
            Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(14.dp)) {
                Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(ticket.serial, color = Ink, fontWeight = FontWeight.Bold)
                        Text("${ticket.origin} → ${ticket.destination} · ${ticket.paymentStatus}", color = Color.Gray, style = MaterialTheme.typography.bodySmall)
                        Text(money(ticket.totalPaise), color = Teal, fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(onClick = { onCollect(ticket) }) { Text("Collect") }
                }
            }
        }
        item { SectionTitle("Financial record history") }
        if (ledger.isEmpty()) item { EmptyCard("No financial records", "Recorded ticket sales, other income and expenses will be listed here.") }
        items(ledger, key = { "${it.type}-${it.occurredAt}-${it.note}" }) { record ->
            Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(14.dp)) {
                Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) { Text(record.type, fontWeight = FontWeight.Bold, color = Ink); Text(record.note.ifBlank { "—" }, color = Color.Gray); Text("${record.status} · ${DateTimes.formatDate(record.occurredAt)}", color = Color.Gray, style = MaterialTheme.typography.labelSmall) }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(money(record.amountPaise), color = if (record.type == "INCOME") Teal else Ink, fontWeight = FontWeight.Bold)
                        if (record.status != "REVERSED") TextButton(onClick = { onCorrect(record) }) { Text("Correct") }
                    }
                }
            }
        }
        item { SectionTitle("Recent passenger tickets") }
        items(tickets.take(5), key = { "money-${it.serial}" }) { TicketRow(it) }
    }
    if (settlement) SettlementDialog(cashbook, onDismiss = { settlement = false }, onSave = { amount, note ->
        settlement = false
        io.execute { val result = runCatching { repo.settleCashbook(amount, note) }; MainThread.post {
            result.onSuccess { onNotice("Settlement recorded in the cashbook.") }.onFailure { onNotice(it.message ?: "Settlement could not be saved.") }
            refresh()
        } }
    })
}

@Composable
private fun CollectTicketDialog(ticket: TicketReceipt, onDismiss: () -> Unit, onCollect: (String) -> Unit) {
    var method by remember(ticket.id) { mutableStateOf("CASH") }
    AlertDialog(onDismissRequest = onDismiss, title = { Text("Record ticket collection") },
        text = { Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("${ticket.serial} · ${money(ticket.totalPaise)}")
            Text("Choose how the payment was received. The ticket, financial record and cashbook will update together.", color = Color.Gray)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("CASH", "UPI").forEach { value ->
                    FilterChip(selected = method == value, onClick = { method = value }, label = { Text(value) })
                }
            }
        } },
        confirmButton = { Button(onClick = { onCollect(method) }) { Text("Confirm collection") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } })
}

@Composable
private fun MoreScreen(reminders: List<Reminder>, onAddReminder: () -> Unit, onSettings: () -> Unit,
                       onEditReminder: (Reminder) -> Unit, onDeleteReminder: (Reminder) -> Unit,
                       onCompleteReminder: (Long) -> Unit) {
    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { Text("Reminders & settings", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = Ink) }
        item { ActionButton("Business settings", "Configure day cutoff, financial year and ticket print preference", onSettings) }
        item { ActionButton("Add reminder", "Create a due-date reminder", onAddReminder) }
        item { SectionTitle("Open reminders") }
        if (reminders.isEmpty()) item { EmptyCard("No open reminders", "Add a due date for documents, service or other follow-up.") }
        items(reminders, key = { it.id }) { reminder ->
            Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(14.dp)) {
                Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) { Text(reminder.title, fontWeight = FontWeight.Bold, color = Ink); Text(DateTimes.formatDate(reminder.dueAt), color = Teal); if (reminder.notes.isNotBlank()) Text(reminder.notes, color = Color.Gray) }
                    Column { TextButton(onClick = { onEditReminder(reminder) }) { Text("Edit") }; TextButton(onClick = { onCompleteReminder(reminder.id) }) { Text("Done") }; TextButton(onClick = { onDeleteReminder(reminder) }) { Text("Remove") } }
                }
            }
        }
        item { Text("Other modules are intentionally not implemented in this first functional pass.", color = Color.Gray, style = MaterialTheme.typography.bodySmall) }
    }
}

@Composable
private fun BusDialog(bus: FleetBus? = null, onDismiss: () -> Unit, onSave: (String, String, String) -> Unit) {
    var number by remember(bus) { mutableStateOf(bus?.fleetNumber.orEmpty()) }; var registration by remember(bus) { mutableStateOf(bus?.registration.orEmpty()) }; var model by remember(bus) { mutableStateOf(bus?.model.orEmpty()) }
    AlertDialog(onDismissRequest = onDismiss, title = { Text(if (bus == null) "Add bus" else "Edit bus") }, text = { Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(number, { number = it }, label = { Text("Fleet number") }, singleLine = true)
        OutlinedTextField(registration, { registration = it }, label = { Text("Vehicle registration") }, singleLine = true)
        OutlinedTextField(model, { model = it }, label = { Text("Make / model (optional)") }, singleLine = true)
    } }, confirmButton = { Button(onClick = { onSave(number, registration, model) }) { Text(if (bus == null) "Save bus" else "Save changes") } }, dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } })
}

@Composable
private fun StopDialog(stop: StopOption?, onDismiss: () -> Unit, onSave: (String) -> Unit) {
    var name by remember(stop) { mutableStateOf(stop?.name.orEmpty()) }
    AlertDialog(onDismissRequest = onDismiss, title = { Text(if (stop == null) "Add stop" else "Rename stop") },
        text = { OutlinedTextField(name, { name = it }, label = { Text("Stop name") }, singleLine = true) },
        confirmButton = { Button(onClick = { onSave(name) }) { Text("Save") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } })
}

@Composable
private fun ConfirmDialog(title: String, message: String, onDismiss: () -> Unit, onConfirm: () -> Unit) {
    AlertDialog(onDismissRequest = onDismiss, title = { Text(title) }, text = { Text(message) },
        confirmButton = { Button(onClick = onConfirm) { Text("Confirm") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } })
}

@Composable
private fun CorrectionDialog(record: FinancialRecord, onDismiss: () -> Unit, onConfirm: (String) -> Unit) {
    var reason by remember { mutableStateOf("") }
    AlertDialog(onDismissRequest = onDismiss, title = { Text("Correct financial record?") },
        text = { Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("${record.type} · ${money(record.amountPaise)}\n${record.note}")
            Text("The original stays in history. A reversal entry will be posted now; enter the reason.", color = Color.Gray)
            OutlinedTextField(reason, { reason = it }, label = { Text("Correction reason") }, minLines = 2)
        } },
        confirmButton = { Button(enabled = reason.isNotBlank(), onClick = { onConfirm(reason.trim()) }) { Text("Post reversal") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } })
}

@Composable
private fun IncomeDialog(onDismiss: () -> Unit, onSave: (String, String, Long) -> Unit) {
    var category by remember { mutableStateOf("") }; var description by remember { mutableStateOf("") }; var amount by remember { mutableStateOf("") }; var error by remember { mutableStateOf<String?>(null) }
    AlertDialog(onDismissRequest = onDismiss, title = { Text("Record other income") }, text = { Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(category, { category = it }, label = { Text("Income category") }, singleLine = true)
        OutlinedTextField(description, { description = it }, label = { Text("Description") }, singleLine = true)
        OutlinedTextField(amount, { amount = it }, label = { Text("Amount in rupees") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true)
        error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
    } }, confirmButton = { Button(onClick = { runCatching { rupeesToPaise(amount) }.onSuccess { if (it > 0 && category.isNotBlank()) onSave(category, description, it) else error = "Enter a category and an amount above zero." }.onFailure { error = "Enter a valid amount with up to two decimal places." } }) { Text("Save income") } }, dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } })
}

@Composable
private fun SettlementDialog(current: CashbookTotals, onDismiss: () -> Unit, onSave: (Long, String) -> Unit) {
    var amount by remember { mutableStateOf("") }; var note by remember { mutableStateOf("") }; var error by remember { mutableStateOf<String?>(null) }
    AlertDialog(onDismissRequest = onDismiss, title = { Text("Record settlement") }, text = { Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Cashbook balance to date: ${money(current.balancePaise)}")
        OutlinedTextField(amount, { amount = it }, label = { Text("Amount in rupees") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true)
        OutlinedTextField(note, { note = it }, label = { Text("Reference / note") }, singleLine = true)
        error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
    } }, confirmButton = { Button(onClick = { runCatching { rupeesToPaise(amount) }.onSuccess { if (it > 0) onSave(it, note) else error = "Amount must be above zero." }.onFailure { error = "Enter a valid amount with up to two decimal places." } }) { Text("Save settlement") } }, dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } })
}

@Composable
private fun ReminderDialog(reminder: Reminder? = null, onDismiss: () -> Unit, onSave: (String, Long, String) -> Unit) {
    var title by remember(reminder) { mutableStateOf(reminder?.title.orEmpty()) }; var date by remember(reminder) { mutableStateOf(reminder?.let { DateTimes.formatDate(it.dueAt) }.orEmpty()) }; var notes by remember(reminder) { mutableStateOf(reminder?.notes.orEmpty()) }; var error by remember(reminder) { mutableStateOf<String?>(null) }
    AlertDialog(onDismissRequest = onDismiss, title = { Text(if (reminder == null) "Add reminder" else "Edit reminder") }, text = { Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(title, { title = it }, label = { Text("What needs attention?") }, singleLine = true)
        OutlinedTextField(date, { date = it }, label = { Text("Due date · YYYY-MM-DD") }, singleLine = true)
        OutlinedTextField(notes, { notes = it }, label = { Text("Notes (optional)") }, singleLine = true)
        error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
    } }, confirmButton = { Button(onClick = { val parsed = runCatching { DateTimes.parseIsoDate(date) }; parsed.onSuccess { if (title.isNotBlank()) onSave(title, it, notes) else error = "Enter a reminder title." }.onFailure { error = "Use a real date in YYYY-MM-DD format." } }) { Text(if (reminder == null) "Save reminder" else "Save changes") } }, dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } })
}

@Composable
private fun SettingsDialog(repo: BusFleetRepository, io: ExecutorService, onDismiss: () -> Unit, onSaved: (String) -> Unit) {
    var cutoff by remember { mutableStateOf("") }; var yearStart by remember { mutableStateOf("") }; var printPreference by remember { mutableStateOf("") }; var loading by remember { mutableStateOf(true) }; var saving by remember { mutableStateOf(false) }; var error by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(Unit) { io.execute { val values = runCatching { listOf(repo.setting("business_day_cutoff").orEmpty(), repo.setting("financial_year_start").orEmpty(), repo.setting("default_printer_preference").orEmpty()) }; MainThread.post { values.onSuccess { cutoff = it[0]; yearStart = it[1]; printPreference = it[2] }.onFailure { error = it.message }; loading = false } } }
    AlertDialog(onDismissRequest = onDismiss, title = { Text("Business settings") }, text = { Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (loading) LinearProgressIndicator(Modifier.fillMaxWidth())
        OutlinedTextField(cutoff, { cutoff = it }, label = { Text("Business day cutoff · HH:mm") }, supportingText = { Text("Leave blank until decided.") }, singleLine = true)
        OutlinedTextField(yearStart, { yearStart = it }, label = { Text("Financial year start · MM-DD") }, supportingText = { Text("Leave blank until decided.") }, singleLine = true)
        Text("Ticket print preference", fontWeight = FontWeight.SemiBold)
        Row { listOf("issue_only", "issue_and_print").forEach { value -> FilterChip(selected = printPreference == value, onClick = { printPreference = value }, label = { Text(if (value == "issue_only") "Issue only" else "Issue + print") }); Spacer(Modifier.width(6.dp)) } }
        Text("Printer model and connection are not configured; print delivery is not implemented yet.", color = Color.Gray, style = MaterialTheme.typography.bodySmall)
        error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
    } }, confirmButton = { Button(enabled = !loading && !saving, onClick = {
        if (cutoff.isNotBlank() && !Regex("^(?:[01]\\d|2[0-3]):[0-5]\\d$").matches(cutoff)) { error = "Use HH:mm for the cutoff."; return@Button }
        val validYearStart = yearStart.isBlank() || DateTimes.isValidMonthDay(yearStart)
        if (!validYearStart) { error = "Use a valid MM-DD financial year start."; return@Button }
        val cutoffValue = cutoff
        val yearStartValue = yearStart
        val printValue = printPreference
        saving = true
        io.execute {
            val result = runCatching {
                repo.saveSetting("business_day_cutoff", cutoffValue)
                repo.saveSetting("financial_year_start", yearStartValue)
                if (printValue.isNotBlank()) repo.saveSetting("default_printer_preference", printValue)
            }
            MainThread.post {
                saving = false
                result.onSuccess { onSaved("Settings saved. Blank policies remain unconfigured."); onDismiss() }
                    .onFailure { error = it.message }
            }
        }
    }) { Text("Save settings") } }, dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } })
}
