package com.shekhawat.busfleet.ui

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text as MaterialText
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.shekhawat.busfleet.data.AppSettings
import com.shekhawat.busfleet.data.BusFleetRepository
import com.shekhawat.busfleet.domain.FeatureModule
import com.shekhawat.busfleet.domain.LedgerPeriod
import com.shekhawat.busfleet.domain.LocalEntry
import com.shekhawat.busfleet.domain.Money
import com.shekhawat.busfleet.domain.ReminderTime
import com.shekhawat.busfleet.domain.RouteStopOrder
import com.shekhawat.busfleet.domain.filterFinancialEntries
import com.shekhawat.busfleet.domain.isArchived
import com.shekhawat.busfleet.domain.ledgerTotals
import com.shekhawat.busfleet.domain.withArchived
import java.time.LocalDate
import java.time.format.DateTimeParseException
import java.util.UUID
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.collect
import androidx.core.content.ContextCompat
import com.shekhawat.busfleet.notifications.ReminderScheduler

private val Navy = Color(0xFF132C46)
private val Teal = Color(0xFF087E72)
private val Canvas = Color(0xFFF6F8FB)
private val Ink = Color(0xFF18283B)
private val Muted = Color(0xFF52667D)
private val DarkSurface = Color(0xFF101923)
private val DarkCard = Color(0xFF182738)
private enum class UiLanguage(val key: String) { ENGLISH("en"), HINDI("hi") }
private val LocalUiLanguage = staticCompositionLocalOf { UiLanguage.ENGLISH }

@Composable
private fun Text(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = Color.Unspecified,
    style: TextStyle = MaterialTheme.typography.bodyMedium,
    fontWeight: FontWeight? = null,
    maxLines: Int = Int.MAX_VALUE,
) {
    MaterialText(
        text = localize(text, LocalUiLanguage.current), modifier = modifier, color = color,
        style = style, fontWeight = fontWeight, maxLines = maxLines,
    )
}

private val HindiWords = mapOf(
        "Overview" to "आज का हाल",
        "Fleet" to "बसें",
        "Routes" to "रूट",
        "Routes and stops" to "रूट और स्टॉप",
        "Money" to "पैसों का हिसाब",
        "More" to "और",
        "Cashbook" to "पैसों का हिसाब",
        "Financial records" to "पैसों का रिकॉर्ड",
        "Settings" to "सेटिंग",
        "Stops" to "स्टॉप",
        "Fare matrix" to "किराया सूची",
        "Income" to "कमाई",
        "Expense" to "खर्च",
        "Expenses" to "खर्चे",
        "Reminders" to "याद दिलाएँ",
        "Add" to "जोड़ें",
        "Edit" to "बदलें",
        "Remove" to "हटाएँ",
        "Cancel" to "रहने दें",
        "Save" to "सेव करें",
        "Save settings" to "सेटिंग सेव करें",
        "Save changes" to "बदलाव सेव करें",
        "Save correction" to "सुधार सेव करें",
        "Correct" to "सुधारें",
        "Reverse" to "वापस दर्ज करें",
        "Reopen" to "फिर खोलें",
        "Mark done" to "पूरा हुआ",
        "Open" to "खोलें",
        "OK" to "ठीक है",
        "Route" to "रूट",
        "Origin" to "कहाँ से",
        "Destination" to "कहाँ तक",
        "Origin stop" to "कहाँ से",
        "Destination stop" to "कहाँ तक",
        "Route / source" to "रूट / कहाँ से",
        "Registration number" to "गाड़ी नंबर",
        "Bus name" to "बस का नाम",
        "Passenger capacity" to "कितनी सीटें",
        "Odometer reading" to "मीटर की रीडिंग",
        "Notes" to "लिखने की बात",
        "Stop name" to "स्टॉप का नाम",
        "Area / town" to "इलाका / शहर",
        "Short code" to "छोटा कोड",
        "Route name" to "रूट का नाम",
        "Stops in order (comma separated)" to "स्टॉप इसी क्रम में (कॉमा लगाकर)",
        "Status" to "हाल",
        "Active" to "चालू",
        "Draft" to "तैयार हो रहा है",
        "Paused" to "रुका हुआ",
        "Fare category" to "किराये का प्रकार",
        "Adult" to "बड़ा",
        "Child" to "बच्चा",
        "Luggage" to "सामान",
        "Cash" to "कैश",
        "Bank" to "बैंक",
        "Route collection" to "रूट की कमाई",
        "Parcel" to "पार्सल",
        "Hire" to "गाड़ी का किराया",
        "Fuel" to "डीज़ल",
        "Maintenance" to "मरम्मत",
        "Toll" to "टोल",
        "Permit" to "परमिट",
        "Staff" to "स्टाफ",
        "Internal fleet code" to "बस का अपना कोड",
        "Model" to "मॉडल",
        "Vehicle type" to "बस का प्रकार",
        "Ordinary" to "साधारण",
        "AC" to "एसी",
        "Sleeper" to "स्लीपर",
        "AC Sleeper" to "एसी स्लीपर",
        "Mini bus" to "छोटी बस",
        "Fuel type" to "ईंधन",
        "Diesel" to "डीज़ल",
        "CNG" to "सीएनजी",
        "Petrol" to "पेट्रोल",
        "Electric" to "बिजली",
        "Depot" to "डिपो",
        "Retired" to "बंद",
        "Archive" to "पुरानी में रखें",
        "Archived" to "पुरानी जानकारी",
        "Restore" to "वापस चालू करें",
        "Record archived" to "जानकारी पुरानी में रखी",
        "Record restored" to "जानकारी फिर चालू की",
        "Done" to "हो गया",
        "Choose" to "चुनें",
        "Today" to "आज",
        "This month" to "इस महीने",
        "All time" to "अब तक",
        "Search by category, bus or note" to "खर्च, बस या लिखी बात खोजें",
        "No records match this search." to "इस खोज में कोई जानकारी नहीं मिली।",
        "No transactions in this period." to "इस समय में कोई लेन-देन नहीं है।",
        "Show all time" to "अब तक का पूरा हिसाब",
        "No records" to "जानकारी नहीं मिली",
        "Recorded transactions" to "लेन-देन",
        "Clear search" to "खोज हटाएँ",
        "Add stop" to "स्टॉप जोड़ें",
        "Move up" to "ऊपर करें",
        "Move down" to "नीचे करें",
        "Remove stop" to "स्टॉप हटाएँ",
        "Create stops first, or type the stop names separated by commas." to "पहले स्टॉप जोड़ें, या नाम कॉमा लगाकर लिखें।",
        "Effective from (YYYY-MM-DD)" to "कब से लागू (साल-महीना-दिन)",
        "Income category" to "कमाई किस बात की",
        "Expense category" to "खर्च किस बात का",
        "Date (YYYY-MM-DD)" to "तारीख (साल-महीना-दिन)",
        "Due date (YYYY-MM-DD)" to "किस तारीख तक",
        "Bus / vehicle" to "बस / गाड़ी",
        "Vendor" to "दुकान / देने वाला",
        "Method (Cash / UPI / Other)" to "कैसे दिया (कैश / UPI / और)",
        "Note" to "लिखें",
        "Category" to "किस बात का",
        "Reminder" to "याद दिलाना",
        "Pending" to "बाकी है",
        "Business name" to "दुकान / कंपनी का नाम",
        "Business-day cut-off (HH:MM)" to "दिन का हिसाब कब बंद करें (HH:MM)",
        "Financial-year start (MM-DD)" to "साल का हिसाब कब शुरू हो (MM-DD)",
        "Amount (₹) *" to "रकम (₹) *",
        "Fare amount (₹) *" to "किराया (₹) *",
        "Reason *" to "कारण *",
        "Correction reason *" to "सुधार का कारण *",
        "Today · device calendar" to "आज · फोन की तारीख",
        "Quick actions" to "जल्दी करें",
        "Fleet at a glance" to "बसों की जानकारी",
        "Buses" to "बसें",
        "Due reminders" to "बाकी याद दिलाना",
        "Income recorded" to "आज की कमाई",
        "Expense recorded" to "आज का खर्च",
        "Add income" to "कमाई जोड़ें",
        "Add expense" to "खर्च जोड़ें",
        "Add a bus" to "बस जोड़ें",
        "Add reminder" to "याद दिलाना जोड़ें",
        "Add fleet" to "बस जोड़ें",
        "Add stop" to "स्टॉप जोड़ें",
        "Add route" to "रूट जोड़ें",
        "Route earnings" to "रूट से कमाई",
        "Fuel, repair, and more" to "डीज़ल, मरम्मत और खर्च",
        "Update your fleet" to "बसों की जानकारी रखें",
        "Keep due dates handy" to "जरूरी तारीख याद रखें",
        "Open cashbook" to "पैसों का हिसाब खोलें",
        "Add first record" to "पहली जानकारी जोड़ें",
        "Core tools" to "जरूरी काम",
        "Other sections" to "बाकी काम",
        "Local settings" to "फोन की सेटिंग",
        "Transactions" to "लेन-देन",
        "Money in" to "आए पैसे",
        "Money out" to "गए पैसे",
        "Leave blank until you choose a cut-off. Reports use the device calendar for now." to "अभी खाली छोड़ें। रिपोर्ट फोन की तारीख से बनेगी।",
        "Leave blank until configured; no financial-year report boundary is assumed." to "जब तक तय न हो, खाली छोड़ें। साल का हिसाब अभी तय नहीं है।",
        "Income and expenses you add will appear here." to "आपकी जोड़ी कमाई और खर्च यहाँ दिखेंगे।",
        "Recorded transactions · all time" to "अब तक का लेन-देन",
        "UPI and other entries reflect what was recorded; they are not independently verified." to "UPI और बाकी रकम वही है जो आपने लिखी है। फोन से जाँच नहीं हुई है।",
        "Money is shown from records saved on this device. UPI entries are not provider-verified." to "पैसों का हिसाब इसी फोन में सेव जानकारी से है। UPI की जाँच नहीं हुई है।",
        "Financial entries are retained. Correct or reverse a record to preserve its history." to "पुरानी एंट्री मिटती नहीं है। हिसाब ठीक करने के लिए सुधार या उलटी एंट्री जोड़ें।",
        "Correction linked to an earlier record" to "पहले वाले हिसाब से जुड़ा सुधार",
        "Reverse financial record?" to "इस हिसाब की उलटी एंट्री जोड़ें?",
        "Add reversal" to "उलटी एंट्री जोड़ें",
        "Enter a reason." to "कारण लिखें।",
        "Enter a reason for this correction." to "सुधार का कारण लिखें।",
        "Correction saved; original record retained" to "सुधार सेव हुआ। पुराना हिसाब भी रखा है।",
        "Reversal recorded; original entry retained" to "उलटी एंट्री सेव हुई। पुरानी एंट्री भी रखी है।",
        "Settings saved on this device" to "सेटिंग इसी फोन में सेव हुई",
        "Record removed" to "जानकारी हटा दी",
        "record removed" to "जानकारी हटा दी",
        "This section is a placeholder in the current core build." to "यह हिस्सा अभी तैयार नहीं है।",
        "Placeholder · not active in this build" to "अभी चालू नहीं है",
        "Enter the amount you collected or paid." to "जितने पैसे मिले या दिए, उतने लिखें।",
        "Enter the route or source." to "रूट या कहाँ से आया, लिखें।",
        "No financial records have been added." to "अभी पैसों का रिकॉर्ड नहीं जोड़ा है।",
        "Net recorded: " to "बची रकम: ",
        "The original entry will remain; a reversal and corrected entry will be added." to "पुराना हिसाब रहेगा। नया सुधार अलग से जुड़ेगा।",
        "Name" to "नाम",
        "Payment method" to "पैसे कैसे मिले / दिए",
        "Financial year" to "साल का हिसाब",
        "Business day" to "दिन का हिसाब",
        "Reminder saved" to "याद दिलाना सेव हुआ",
        "Date" to "तारीख",
        "Due date" to "किस तारीख तक",
        "Ticketing and printing" to "टिकट और प्रिंट",
        "Payroll" to "तनख्वाह",
        "Loans and EMI" to "कर्ज़ और किस्त",
        "Advanced reports" to "और रिपोर्ट",
        "Online sync" to "ऑनलाइन जोड़",
        "Create and maintain stops" to "स्टॉप जोड़ें और बदलें",
        "Enter origin–destination fare rows" to "कहाँ से कहाँ तक का किराया लिखें",
        "Set route and stop fares" to "रूट और स्टॉप का किराया तय करें",
        "Due dates and follow-up notes" to "जरूरी तारीख और याद रखने की बात",
        "Phone alert time (HH:MM, optional)" to "फोन पर कब याद दिलाएँ (HH:MM, खाली छोड़ सकते हैं)",
        "Phone alert time is optional. Without it, the reminder only shows in the app." to "फोन अलर्ट का समय देना जरूरी नहीं। समय खाली हो तो रिमाइंडर सिर्फ ऐप में दिखेगा।",
        "Enter phone alert time as HH:MM, from 00:00 to 23:59." to "फोन अलर्ट का समय HH:MM में लिखें, जैसे 09:30।",
        "Phone alerts are optional. Reminders still show in the app if alerts are off." to "फोन का अलर्ट लेना जरूरी नहीं। बंद हो तो भी रिमाइंडर ऐप में दिखेगा।",
        "Turn on phone alerts" to "फोन पर अलर्ट चालू करें", "Phone alerts are on." to "फोन के अलर्ट चालू हैं।",
        "Reminder saved. Phone alerts are off, but it will show in the app." to "रिमाइंडर सेव हुआ। फोन अलर्ट बंद हैं, पर ऐप में दिखेगा।",
        "Opening saved records…" to "सेव की हुई जानकारी खोल रहे हैं…", "Try again" to "फिर कोशिश करें",
        "Could not read the previous saved records. The original data was kept." to "पहले की सेव जानकारी नहीं खुली। पुराना डेटा सुरक्षित रखा है।",
        "Saved information was copied, but setup could not finish. Please reopen the app." to "जानकारी कॉपी हो गई, पर सेटअप पूरा नहीं हुआ। ऐप फिर खोलें।",
        "Saved records could not be opened." to "सेव की हुई जानकारी नहीं खुली।",
        "Buses and vehicle details" to "बस और गाड़ी की जानकारी",
        "Stops and station names" to "स्टॉप और स्टेशन के नाम",
        "Routes and their stop sequence" to "रूट और उसके स्टॉप का क्रम",
        "Origin–destination fare rows" to "कहाँ से कहाँ तक का किराया",
        "Record route or other income" to "रूट या दूसरी कमाई लिखें",
        "Record fuel and other expenses" to "डीज़ल और बाकी खर्च लिखें",
        "Amounts are entered by you; no fare is prefilled." to "किराया आप खुद भरें। कोई रकम पहले से नहीं डाली है।",
        "Manage routes, their stops, and route-wise fares." to "रूट, स्टॉप और हर रूट का किराया यहाँ रखें।",
        "Manage route, stop, and fare details." to "रूट, स्टॉप और किराये की जानकारी यहाँ रखें।",
        "Your bus operations, recorded on this device." to "बस का रोज़ का काम यहाँ लिखें। जानकारी इसी फोन में रहेगी।",
        "Today's totals follow the device calendar. Reporting cut-off is not configured." to "आज का हिसाब फोन की तारीख से है। दिन बंद करने का समय अभी तय नहीं है।",
        "All entries stay on this device. Online sync is not active in this build." to "सारी जानकारी इसी फोन में रहेगी। ऑनलाइन जोड़ अभी चालू नहीं है।",
        "Use up to two decimal places. Example: 125.50" to "रकम दो दशमलव तक लिखें। जैसे: 125.50",
        "Enter dates as YYYY-MM-DD." to "तारीख साल-महीना-दिन में लिखें।",
        "Enter a valid amount in rupees with no more than two decimals." to "रुपयों में सही रकम लिखें। दशमलव के बाद दो अंक तक।",
        "Amount must be greater than zero." to "रकम शून्य से ज़्यादा होनी चाहिए।",
        "This build stores due dates locally; scheduled notifications are not enabled yet." to "तारीख फोन में सेव होगी। अभी फोन पर अलार्म नहीं बजेगा।",
        "The original will be kept and an opposite entry added." to "पुराना हिसाब रहेगा और उलटी रकम की नई एंट्री जुड़ेगी।",
        "No income or expense records have been added." to "अभी कमाई या खर्च नहीं जोड़ा है।",
        "No Fleet records yet" to "अभी कोई बस नहीं जोड़ी",
        "No Stops records yet" to "अभी कोई स्टॉप नहीं जोड़ा",
        "No Routes records yet" to "अभी कोई रूट नहीं जोड़ा",
        "No Income records yet" to "अभी कमाई नहीं जोड़ी",
        "No Expense records yet" to "अभी खर्च नहीं जोड़ा",
        "No Reminders records yet" to "अभी कोई याद दिलाना नहीं जोड़ा",
        "No Financial records records yet" to "अभी पैसों का रिकॉर्ड नहीं है",
        "No Cashbook records yet" to "अभी हिसाब में कुछ नहीं है",
        "Hindi" to "हिंदी",
        "English" to "English",
)

private fun localize(text: String, language: UiLanguage): String {
    if (language == UiLanguage.ENGLISH) return text
    HindiWords[text]?.let { return it }
    if (text.endsWith(" *")) return localize(text.removeSuffix(" *"), language) + " *"
    if (text.startsWith("Net recorded: ")) return "बची रकम: " + text.removePrefix("Net recorded: ")
    if (text.startsWith("No ") && text.endsWith(" records yet")) return "अभी जानकारी नहीं जोड़ी"
    if (text.endsWith(" is required.")) return "यह जानकारी भरें।"
    if (text.endsWith(" must be a whole number.")) return "पूरी संख्या लिखें।"
    if (text.startsWith("Add ")) return "जोड़ें: " + localize(text.removePrefix("Add "), language)
    if (text.startsWith("Edit ")) return "बदलें: " + localize(text.removePrefix("Edit "), language)
    return text
}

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
    var entries by remember { mutableStateOf(emptyList<LocalEntry>()) }
    var entriesReady by remember { mutableStateOf(false) }
    var settings by remember { mutableStateOf(repository.settings()) }
    var screen by rememberSaveable { mutableStateOf("overview") }
    var editing by remember { mutableStateOf<LocalEntry?>(null) }
    var editorModule by remember { mutableStateOf<FeatureModule?>(null) }
    var reverseTarget by remember { mutableStateOf<LocalEntry?>(null) }
    var feedback by remember { mutableStateOf<String?>(null) }
    var storageError by remember { mutableStateOf<String?>(null) }
    var retryStorageOpen by remember { mutableStateOf(0) }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val notificationPermissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) {
            entries.filter { it.moduleKey == FeatureModule.REMINDERS.key && it.fields["status"] != "Done" && it.fields["notifyTime"].orEmpty().isNotBlank() }
                .forEach { ReminderScheduler.schedule(context, it) }
            feedback = "Phone alerts are on."
        } else {
            feedback = "Reminder saved. Phone alerts are off, but it will show in the app."
        }
    }

    fun requestNotifications() {
        if (Build.VERSION.SDK_INT >= 33 && ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            feedback = "Phone alerts are on."
        }
    }

    LaunchedEffect(repository, retryStorageOpen) {
        runCatching { repository.migrateLegacyEntriesIfNeeded() }
            .onSuccess {
                storageError = null
                repository.observeEntries().collect { savedEntries ->
                    entries = savedEntries
                    entriesReady = true
                }
            }
            .onFailure { storageError = it.message ?: "Saved records could not be opened." }
    }

    fun refresh() {
        settings = repository.settings()
    }
    fun archiveOrRestore(entry: LocalEntry) {
        val updated = entry.withArchived(!entry.isArchived())
        scope.launch {
            runCatching { repository.upsert(updated) }
                .onSuccess { feedback = if (updated.isArchived()) "Record archived" else "Record restored" }
                .onFailure { feedback = it.message ?: "Could not save record" }
        }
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

    CompositionLocalProvider(LocalUiLanguage provides if (settings.languageKey == "hi") UiLanguage.HINDI else UiLanguage.ENGLISH) {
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
                    TextButton(onClick = {
                        val next = settings.copy(languageKey = if (settings.languageKey == "hi") "en" else "hi")
                        scope.launch {
                            runCatching { repository.saveSettings(next) }
                                .onSuccess { refresh() }
                                .onFailure { feedback = it.message ?: "Could not save settings" }
                        }
                    }) { Text(if (settings.languageKey == "hi") "English" else "हिंदी") }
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
        if (!entriesReady) {
            Column(Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.spacedBy(14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Spacer(Modifier.height(40.dp))
                if (storageError == null) {
                    CircularProgressIndicator()
                    Text("Opening saved records…", color = MaterialTheme.colorScheme.onSurfaceVariant)
                } else {
                    Text(storageError.orEmpty(), color = MaterialTheme.colorScheme.error)
                    OutlinedButton(onClick = { storageError = null; retryStorageOpen += 1 }) { Text("Try again") }
                }
            }
        } else AnimatedContent(targetState = screen, transitionSpec = { fadeIn() togetherWith fadeOut() }, label = "screen") { activeScreen ->
        when (activeScreen) {
            "overview" -> OverviewScreen(
                modifier = bodyModifier,
                entries = entries,
                settings = settings,
                onAction = { target -> screen = target },
                onAdd = ::openEditor,
            )
            "fleet" -> FeatureListScreen(FeatureModule.FLEET, entries, bodyModifier, ::openEditor, onDelete = { entry ->
                archiveOrRestore(entry)
            }, onReverse = { })
            "routes" -> RoutesHub(entries, bodyModifier, onOpen = { screen = it }, onAddRoute = { openEditor(FeatureModule.ROUTES) })
            "money" -> MoneyHub(bodyModifier, entries, onOpen = { screen = it }, onAdd = ::openEditor)
            "more" -> MoreHub(bodyModifier, onOpen = { screen = it }, settings = settings)
            "cashbook" -> CashbookScreen(entries, bodyModifier, onAdd = ::openEditor, onReverse = { reverseTarget = it })
            "records" -> FinancialRecordsScreen(entries, bodyModifier, onCorrect = { openEditor(FeatureModule.fromKey(it.moduleKey) ?: FeatureModule.INCOME, it) }, onReverse = { reverseTarget = it })
            "settings" -> SettingsScreen(settings, bodyModifier, onSave = { updated ->
                scope.launch {
                    runCatching { repository.saveSettings(updated) }
                        .onSuccess { refresh(); feedback = "Settings saved on this device" }
                        .onFailure { feedback = it.message ?: "Could not save settings" }
                }
            }, onRequestNotifications = ::requestNotifications)
            else -> FeatureModule.fromKey(activeScreen)?.let { module ->
                FeatureListScreen(module, entries, bodyModifier, ::openEditor, onDelete = { entry ->
                    if (module.financial) reverseTarget = entry else {
                        if (module == FeatureModule.REMINDERS) {
                            scope.launch {
                                runCatching { repository.removeMaster(entry.id) }
                                    .onSuccess { ReminderScheduler.cancel(context, entry.id); feedback = "Record removed" }
                                    .onFailure { feedback = it.message }
                            }
                        } else {
                            archiveOrRestore(entry)
                        }
                    }
                }, onReverse = { reverseTarget = it }, onCompleteReminder = { entry, complete ->
                    val updated = entry.copy(fields = entry.fields + ("status" to if (complete) "Done" else "Pending"))
                    scope.launch {
                        runCatching { repository.upsert(updated) }
                            .onSuccess { if (complete) ReminderScheduler.cancel(context, entry.id) else ReminderScheduler.schedule(context, updated) }
                            .onFailure { feedback = it.message }
                    }
                })
            } ?: PlaceholderScreen(title, bodyModifier)
        }
        }
    }

    editorModule?.let { module ->
        EntryEditorDialog(
            module = module,
            original = editing,
            entries = entries,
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
                scope.launch {
                    runCatching {
                        if (current != null && module.financial) {
                            repository.correctFinancial(current, entry.copy(id = UUID.randomUUID().toString(), createdAtMillis = System.currentTimeMillis()), fields["correctionReason"].orEmpty())
                        } else repository.upsert(entry)
                    }.onSuccess {
                        refresh()
                        if (module == FeatureModule.REMINDERS) {
                            ReminderScheduler.schedule(context, entry)
                            if (entry.fields["notifyTime"].orEmpty().isNotBlank()) requestNotifications()
                        }
                        feedback = if (current != null && module.financial) "Correction saved; original record retained" else "${module.title.removeSuffix("s")} saved"
                        editorModule = null
                        editing = null
                    }.onFailure { feedback = it.message ?: "Could not save record" }
                }
            },
            onDelete = if (editing != null && module == FeatureModule.REMINDERS) ({
                val id = editing!!.id
                scope.launch {
                    runCatching { repository.removeMaster(id) }.onSuccess {
                        if (module == FeatureModule.REMINDERS) ReminderScheduler.cancel(context, id)
                        refresh(); editorModule = null; editing = null; feedback = "Record removed"
                    }.onFailure { feedback = it.message ?: "Could not remove record" }
                }
            }) else null,
        )
    }

    reverseTarget?.let { target ->
        ReverseDialog(
            entry = target,
            onDismiss = { reverseTarget = null },
            onConfirm = { reason ->
                scope.launch {
                    runCatching { repository.reverseFinancial(target, reason, LocalDate.now().toString()) }
                        .onSuccess { refresh(); feedback = "Reversal recorded; original entry retained"; reverseTarget = null }
                        .onFailure { feedback = it.message ?: "Could not reverse entry" }
                }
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
            Text(if (LocalUiLanguage.current == UiLanguage.ENGLISH) label.uppercase() else label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(amount, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
        }
    }
}

@Composable
private fun QuickAction(title: String, description: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    OutlinedButton(onClick = onClick, modifier = modifier.heightIn(min = 76.dp).animateContentSize()) {
        Column(Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalArrangement = Arrangement.spacedBy(5.dp), horizontalAlignment = Alignment.Start) {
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
    val subtitle = entry.fields.entries.filter { (key, value) -> value.isNotBlank() && key !in setOf("name", "registration", "category", "title", "archived") }
        .take(3).joinToString(" · ") { it.value }
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                if (entry.isArchived()) Text("Archived", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.error)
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
                    module in setOf(FeatureModule.FLEET, FeatureModule.STOPS, FeatureModule.ROUTES, FeatureModule.FARES) -> {
                        TextButton(onClick = onEdit) { Text("Edit") }
                        TextButton(onClick = onDelete) { Text(if (entry.isArchived()) "Restore" else "Archive") }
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
    var selectedPeriodKey by rememberSaveable { mutableStateOf(LedgerPeriod.ALL_TIME.key) }
    var search by rememberSaveable { mutableStateOf("") }
    val selectedPeriod = LedgerPeriod.fromKey(selectedPeriodKey)
    val visibleEntries = filterFinancialEntries(financial, selectedPeriod, search, LocalDate.now())
    val totals = ledgerTotals(visibleEntries)
    LazyColumn(modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Recorded transactions", color = MaterialTheme.colorScheme.onSurfaceVariant)
                LedgerFilterControls(selectedPeriod, { selectedPeriodKey = it.key }, search, { search = it })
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
        if (visibleEntries.isEmpty()) {
            item {
                if (financial.isEmpty()) EmptyState("Cashbook", "Income and expenses you add will appear here.") { onAdd(FeatureModule.INCOME, null) }
                else if (search.isNotBlank()) EmptyState("No records", "No records match this search.", onAdd = { search = "" }, actionLabel = "Clear search")
                else EmptyState("No records", "No transactions in this period.", onAdd = { selectedPeriodKey = LedgerPeriod.ALL_TIME.key }, actionLabel = "Show all time")
            }
        }
        items(visibleEntries, key = LocalEntry::id) { entry ->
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
    var selectedPeriodKey by rememberSaveable { mutableStateOf(LedgerPeriod.ALL_TIME.key) }
    var search by rememberSaveable { mutableStateOf("") }
    val selectedPeriod = LedgerPeriod.fromKey(selectedPeriodKey)
    val visibleEntries = filterFinancialEntries(financial, selectedPeriod, search, LocalDate.now())
    LazyColumn(modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Financial entries are retained. Correct or reverse a record to preserve its history.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                LedgerFilterControls(selectedPeriod, { selectedPeriodKey = it.key }, search, { search = it })
            }
        }
        if (visibleEntries.isEmpty()) {
            item {
                if (financial.isEmpty()) EmptyState("Financial records", "No income or expense records have been added.", onAdd = {}, showAction = false)
                else if (search.isNotBlank()) EmptyState("No records", "No records match this search.", onAdd = { search = "" }, actionLabel = "Clear search")
                else EmptyState("No records", "No transactions in this period.", onAdd = { selectedPeriodKey = LedgerPeriod.ALL_TIME.key }, actionLabel = "Show all time")
            }
        }
        items(visibleEntries, key = LocalEntry::id) { entry ->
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
@OptIn(ExperimentalMaterial3Api::class)
private fun LedgerFilterControls(
    period: LedgerPeriod,
    onPeriodChange: (LedgerPeriod) -> Unit,
    search: String,
    onSearchChange: (String) -> Unit,
) {
    Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        LedgerPeriod.entries.forEach { option ->
            FilterChip(selected = period == option, onClick = { onPeriodChange(option) }, label = { Text(option.label) })
        }
    }
    OutlinedTextField(
        value = search,
        onValueChange = onSearchChange,
        label = { Text("Search by category, bus or note") },
        modifier = Modifier.fillMaxWidth(),
        singleLine = true,
        trailingIcon = if (search.isNotBlank()) ({ TextButton(onClick = { onSearchChange("") }) { Text("Clear search") } }) else null,
    )
}

@Composable
private fun SettingsScreen(
    settings: AppSettings,
    modifier: Modifier,
    onSave: (AppSettings) -> Unit,
    onRequestNotifications: () -> Unit,
) {
    var business by remember(settings) { mutableStateOf(settings.businessName) }
    var cutoff by remember(settings) { mutableStateOf(settings.businessDayCutoff) }
    var yearStart by remember(settings) { mutableStateOf(settings.financialYearStart) }
    var languageKey by remember(settings) { mutableStateOf(settings.languageKey) }
    Column(modifier.verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text("Local settings", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        Text("Language / भाषा", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            if (languageKey == "en") Button(onClick = { languageKey = "en" }, modifier = Modifier.weight(1f)) { Text("English") }
            else OutlinedButton(onClick = { languageKey = "en" }, modifier = Modifier.weight(1f)) { Text("English") }
            if (languageKey == "hi") Button(onClick = { languageKey = "hi" }, modifier = Modifier.weight(1f)) { Text("हिंदी") }
            else OutlinedButton(onClick = { languageKey = "hi" }, modifier = Modifier.weight(1f)) { Text("हिंदी") }
        }
        OutlinedTextField(business, { business = it }, label = { Text("Business name") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
        OutlinedTextField(cutoff, { cutoff = it }, label = { Text("Business-day cut-off (HH:MM)") }, supportingText = { Text("Leave blank until you choose a cut-off. Reports use the device calendar for now.") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
        OutlinedTextField(yearStart, { yearStart = it }, label = { Text("Financial-year start (MM-DD)") }, supportingText = { Text("Leave blank until configured; no financial-year report boundary is assumed.") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
        Text("All entries stay on this device. Online sync is not active in this build.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text("Phone alerts are optional. Reminders still show in the app if alerts are off.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        OutlinedButton(onClick = onRequestNotifications, modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)) { Text("Turn on phone alerts") }
        Button(onClick = { onSave(AppSettings(business.trim().ifBlank { "BusFleet Pro" }, cutoff.trim(), yearStart.trim(), languageKey)) }, modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)) { Text("Save settings") }
    }
}

@Composable
private fun EntryEditorDialog(
    module: FeatureModule,
    original: LocalEntry?,
    entries: List<LocalEntry>,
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
    val savedStops = entries.filter { it.moduleKey == FeatureModule.STOPS.key && !it.isArchived() }
        .mapNotNull { it.fields["name"]?.trim()?.takeIf(String::isNotEmpty) }.distinct()
    val savedRoutes = entries.filter { it.moduleKey == FeatureModule.ROUTES.key && !it.isArchived() }
        .mapNotNull { it.fields["name"]?.trim()?.takeIf(String::isNotEmpty) }.distinct()
    val savedBuses = entries.filter { it.moduleKey == FeatureModule.FLEET.key && !it.isArchived() }
        .mapNotNull { it.fields["registration"]?.trim()?.takeIf(String::isNotEmpty) }.distinct()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (original == null) "Add ${module.title.removeSuffix("s").lowercase()}" else if (module.financial) "Correct financial record" else "Edit ${module.title.removeSuffix("s").lowercase()}") },
        text = {
            Column(Modifier.heightIn(max = 520.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                module.fields.forEach { spec ->
                    val linkedChoices = when {
                        module == FeatureModule.ROUTES && spec.key in setOf("origin", "destination") -> savedStops
                        module == FeatureModule.FARES && spec.key in setOf("origin", "destination") -> savedStops
                        module == FeatureModule.FARES && spec.key == "route" -> savedRoutes
                        module == FeatureModule.EXPENSE && spec.key == "bus" -> savedBuses
                        else -> emptyList()
                    }
                    if (module == FeatureModule.ROUTES && spec.key == "stops") {
                        RouteStopOrderField(
                            value = values[spec.key].orEmpty(),
                            availableStops = savedStops,
                            onValueChange = { value -> values = values + (spec.key to value) },
                        )
                    } else if (linkedChoices.isNotEmpty()) {
                        ChoiceField(
                            label = spec.label + if (spec.required) " *" else "",
                            selected = values[spec.key].orEmpty(),
                            choices = (linkedChoices + values[spec.key].orEmpty()).filter(String::isNotBlank).distinct(),
                            onSelect = { value -> values = values + (spec.key to value) },
                        )
                    } else if (spec.choices.isNotEmpty()) {
                        ChoiceField(
                            label = spec.label + if (spec.required) " *" else "",
                            selected = values[spec.key].orEmpty(),
                            choices = (spec.choices + values[spec.key].orEmpty()).filter(String::isNotBlank).distinct(),
                            onSelect = { value -> values = values + (spec.key to value) },
                        )
                    } else {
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
                if (module == FeatureModule.REMINDERS) Text("Phone alert time is optional. Without it, the reminder only shows in the app.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val missing = module.fields.firstOrNull { it.required && values[it.key].orEmpty().isBlank() }
                val parsedAmount = if (hasAmount) Money.parseRupeesToPaise(amount) else null
                val invalidDate = module.fields.any { it.key in setOf("date", "effectiveDate") && values[it.key].orEmpty().isNotBlank() && !isIsoDate(values[it.key].orEmpty()) }
                val reminderTime = values["notifyTime"].orEmpty()
                val invalidReminderTime = module == FeatureModule.REMINDERS && reminderTime.isNotBlank() && !isValidNotifyTime(reminderTime)
                val badInteger = module.fields.firstOrNull { it.key in setOf("capacity", "odometer") && values[it.key].orEmpty().isNotBlank() && values[it.key].orEmpty().toLongOrNull() == null }
                error = when {
                    missing != null -> "${missing.label} is required."
                    hasAmount && parsedAmount == null -> "Enter a valid amount in rupees with no more than two decimals."
                    hasAmount && parsedAmount == 0L -> "Amount must be greater than zero."
                    invalidDate -> "Enter dates as YYYY-MM-DD."
                    invalidReminderTime -> "Enter phone alert time as HH:MM, from 00:00 to 23:59."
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
private fun ChoiceField(label: String, selected: String, choices: List<String>, onSelect: (String) -> Unit) {
    var expanded by remember(label, selected) { mutableStateOf(false) }
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Box {
            OutlinedButton(
                onClick = { expanded = true },
                modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp),
            ) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(selected.ifBlank { "Choose" })
                    Text("⌄", color = MaterialTheme.colorScheme.primary)
                }
            }
            DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                choices.forEach { choice ->
                    DropdownMenuItem(
                        text = { Text(choice) },
                        onClick = { onSelect(choice); expanded = false },
                    )
                }
            }
        }
    }
}

@Composable
private fun RouteStopOrderField(value: String, availableStops: List<String>, onValueChange: (String) -> Unit) {
    val selectedStops = RouteStopOrder.parse(value)
    val language = LocalUiLanguage.current
    var addMenuOpen by remember { mutableStateOf(false) }
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text("Stops in order", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        if (availableStops.isEmpty()) {
            OutlinedTextField(
                value = value,
                onValueChange = onValueChange,
                label = { Text("Stops in order (comma separated)") },
                supportingText = { Text("Create stops first, or type the stop names separated by commas.") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 2,
                maxLines = 3,
            )
        } else {
            if (selectedStops.isEmpty()) {
                Text("Add each stop in travel order.", color = MaterialTheme.colorScheme.onSurfaceVariant)
            } else {
                selectedStops.forEachIndexed { index, stop ->
                    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Text("${index + 1}. $stop", modifier = Modifier.weight(1f), fontWeight = FontWeight.Medium)
                            TextButton(
                                onClick = { onValueChange(RouteStopOrder.encode(RouteStopOrder.move(selectedStops, index, index - 1))) },
                                enabled = index > 0,
                                modifier = Modifier.semantics { contentDescription = localize("Move up", language) },
                            ) { Text("↑") }
                            TextButton(
                                onClick = { onValueChange(RouteStopOrder.encode(RouteStopOrder.move(selectedStops, index, index + 1))) },
                                enabled = index < selectedStops.lastIndex,
                                modifier = Modifier.semantics { contentDescription = localize("Move down", language) },
                            ) { Text("↓") }
                            TextButton(
                                onClick = { onValueChange(RouteStopOrder.encode(selectedStops.toMutableList().also { it.removeAt(index) })) },
                                modifier = Modifier.semantics { contentDescription = localize("Remove stop", language) },
                            ) { Text("×") }
                        }
                    }
                }
            }
            Box {
                Button(onClick = { addMenuOpen = true }, modifier = Modifier.fillMaxWidth().heightIn(min = 54.dp)) { Text("Add stop") }
                DropdownMenu(expanded = addMenuOpen, onDismissRequest = { addMenuOpen = false }) {
                    availableStops.forEach { stop ->
                        DropdownMenuItem(
                            text = { Text(stop) },
                            onClick = { onValueChange(RouteStopOrder.encode(selectedStops + stop)); addMenuOpen = false },
                        )
                    }
                }
            }
        }
    }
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
private fun EmptyState(
    title: String,
    description: String,
    actionLabel: String = "Add first record",
    showAction: Boolean = true,
    onAdd: () -> Unit,
) {
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp), horizontalAlignment = Alignment.Start) {
            val heading = when (title) {
                "No records", "Cashbook", "Financial records" -> title
                else -> "No $title records yet"
            }
            Text(heading, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Text(description, color = MaterialTheme.colorScheme.onSurfaceVariant)
            if (showAction) Button(onClick = onAdd) { Text(actionLabel) }
        }
    }
}

@Composable
private fun ActionRow(title: String, detail: String, onClick: () -> Unit) {
    OutlinedButton(onClick = onClick, modifier = Modifier.fillMaxWidth().heightIn(min = 72.dp).animateContentSize()) {
        Row(Modifier.fillMaxWidth().padding(vertical = 5.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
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

private fun isValidNotifyTime(value: String): Boolean = ReminderTime.isValidTime(value)
