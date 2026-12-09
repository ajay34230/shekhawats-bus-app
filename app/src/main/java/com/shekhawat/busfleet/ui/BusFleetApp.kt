package com.shekhawat.busfleet.ui

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.Canvas as ComposeCanvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.clickable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.Image
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.material3.Shapes
import androidx.compose.material3.Surface
import androidx.compose.material3.Text as MaterialText
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.shekhawat.busfleet.R
import com.shekhawat.busfleet.data.AppSettings
import com.shekhawat.busfleet.data.BusFleetRepository
import com.shekhawat.busfleet.domain.FeatureModule
import com.shekhawat.busfleet.domain.archiveRestoreBlockReason
import com.shekhawat.busfleet.domain.currentBusinessDate
import com.shekhawat.busfleet.domain.LedgerPeriod
import com.shekhawat.busfleet.domain.LocalEntry
import com.shekhawat.busfleet.domain.Money
import com.shekhawat.busfleet.domain.ReminderTime
import com.shekhawat.busfleet.domain.RouteStopOrder
import com.shekhawat.busfleet.domain.expectedCashOnHandPaise
import com.shekhawat.busfleet.domain.isCashMovementAfterCheckpoint
import com.shekhawat.busfleet.domain.filterFinancialEntries
import com.shekhawat.busfleet.domain.financialPeriodRange
import com.shekhawat.busfleet.domain.financialEntriesCsv
import com.shekhawat.busfleet.domain.isArchived
import com.shekhawat.busfleet.domain.ledgerTotals
import com.shekhawat.busfleet.domain.withArchived
import java.time.LocalDate
import java.time.MonthDay
import java.time.format.DateTimeParseException
import java.util.UUID
import java.io.ByteArrayOutputStream
import java.nio.charset.StandardCharsets
import kotlinx.coroutines.launch
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.flow.collect
import androidx.core.content.ContextCompat
import com.shekhawat.busfleet.notifications.ReminderScheduler

private val Navy = Color(0xFF173451)
private val Teal = Color(0xFF087E72)
private val Canvas = Color(0xFFF2F5FA)
private val Ink = Color(0xFF17283B)
private val Muted = Color(0xFF53677E)
private val DarkSurface = Color(0xFF101923)
private val DarkCard = Color(0xFF182738)
private const val CASH_SETTLEMENT_KEY = "cash_settlement"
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
        "Business setup" to "कारोबार की सेटिंग",
        "Set the language and date rules for your accounts." to "भाषा और हिसाब की तारीख तय करें।",
        "Set starting cash to help compare expected and counted amounts." to "अनुमानित और गिने नकद का मिलान करने के लिए शुरुआती रकम लिखें।",
        "Backup and alerts" to "बैकअप और अलर्ट",
        "Save a copy of records and choose reminder notifications." to "हिसाब की कॉपी रखें और रिमाइंडर अलर्ट चुनें।",
        "Income and expenses" to "कमाई और खर्च",
        "Money tools" to "पैसों का काम",
        "More tools will be available here later." to "बाकी काम के टूल बाद में यहाँ मिलेंगे।",
        "More tools" to "और काम के टूल",
        "Edit information" to "जानकारी बदलें",
        "Open a section to manage your bus business." to "बस के काम का हिसाब रखने के लिए कोई हिस्सा खोलें।",
        "Manage your routes and stops" to "अपने रूट और स्टॉप सँभालें",
        "Add information" to "जानकारी जोड़ें",
        "Fill in the details below, then save." to "नीचे जानकारी भरें और सेव करें।",
        "Fleet" to "बसें",
        "Records" to "रिकॉर्ड",
        "All financial entries" to "पैसों की सभी एंट्री",
        "Correct or reverse a record to preserve its history." to "पुराना हिसाब रखने के लिए एंट्री सुधारें या उलटी एंट्री जोड़ें।",
        "Keep important dates close" to "जरूरी तारीखें याद रखें",
        "Make FleetBus yours" to "FleetBus को अपने हिसाब से रखें",
        "Your records stay on this device." to "आपका हिसाब इसी फोन में रहता है।",
        "Money received" to "मिली हुई रकम",
        "Money spent" to "खर्च हुई रकम",
        "Review money in, money out and cash on hand." to "आवक, खर्च और हाथ के नकद का हिसाब देखें।",
        "Your buses at a glance" to "आपकी बसों का हाल",
        "Search buses" to "बस खोजें",
        "All" to "सभी",
        "Add bus" to "बस जोड़ें",
        "No buses yet" to "अभी कोई बस नहीं",
        "No matching buses" to "कोई मिलती बस नहीं",
        "Add your first bus to start keeping fleet details." to "बसों का हिसाब रखने के लिए पहली बस जोड़ें।",
        "Try another search or status filter." to "दूसरा नाम या स्थिति चुनकर देखें।",
        "Clear filters" to "खोज हटाएँ",
        "Routes" to "रूट",
        "Routes and stops" to "रूट और स्टॉप",
        "Money" to "पैसों का हिसाब",
        "More" to "और",
        "Cashbook" to "पैसों का हिसाब",
        "Financial records" to "पैसों का रिकॉर्ड",
        "Settings" to "सेटिंग",
        "Stops" to "स्टॉप",
        "Your stops" to "आपके स्टॉप",
        "Your routes" to "आपके रूट",
        "Add each stop in travel order." to "बस जिस क्रम में जाती है, उसी क्रम में हर स्टॉप जोड़ें।",
        "Add each stop once, then reuse it while building routes." to "हर स्टॉप एक बार जोड़ें, फिर रूट बनाते समय उसे चुनें।",
        "Fare rows stay unpriced until you enter the amount. No tax or child-fare rule is assumed." to "जब तक आप रकम नहीं भरेंगे, किराया खाली रहेगा। टैक्स या बच्चों का किराया अपने आप नहीं जोड़ा जाएगा।",
        "Keep stops in the order the bus travels." to "स्टॉप बस के चलने वाले क्रम में रखें।",
        "Language / भाषा" to "भाषा / Language",
        "Net recorded today" to "आज का दर्ज हिसाब",
        "No open reminders due in the next 7 days." to "अगले 7 दिनों में कोई बाकी रिमाइंडर नहीं है।",
        "Opening balance date" to "शुरुआती रकम की तारीख",
        "See all reminders" to "सभी रिमाइंडर देखें",
        "Stops in order" to "स्टॉप का क्रम",
        "Try again" to "फिर कोशिश करें",
        "Search routes" to "रूट खोजें",
        "No routes yet" to "अभी कोई रूट नहीं",
        "No matching routes" to "कोई मिलता रूट नहीं",
        "Add your first route and put its stops in travel order." to "पहला रूट जोड़ें और स्टॉप सफर के क्रम में रखें।",
        "Try another route name." to "दूसरा रूट नाम खोजें।",
        "This bus number is already saved." to "इस नंबर की बस पहले से सेव है।",
        "This stop name is already saved." to "इस नाम का स्टॉप पहले से सेव है।",
        "Stop names cannot include commas." to "स्टॉप के नाम में कॉमा नहीं लगा सकते।",
        "This route name is already saved." to "इस नाम का रूट पहले से सेव है।",
        "This route name is used by saved fares. Keep it unchanged." to "इस रूट का नाम सेव किरायों में है। इसे न बदलें।",
        "Saved fares use stops outside this route. Update those fares before changing its stops." to "सेव किरायों में इस रूट से बाहर के स्टॉप हैं। रूट बदलने से पहले किराये ठीक करें।",
        "This route name is used by saved fares or route income. Keep it unchanged." to "यह रूट नाम सेव किराये या रूट की कमाई में है। इसे न बदलें।",
        "Saved fares or route income use stops outside this route. Update those records before changing its stops." to "सेव किराये या रूट की कमाई में इस रूट से बाहर के स्टॉप हैं। स्टॉप बदलने से पहले वह हिसाब ठीक करें।",
        "Archive fares for this route before archiving the route." to "रूट को पुराना रखने से पहले उसके किराये पुराने करें।",
        "stops" to "स्टॉप",
        "Search stops" to "स्टॉप खोजें",
        "No stops yet" to "अभी कोई स्टॉप नहीं",
        "No matching stops" to "कोई मिलता स्टॉप नहीं",
        "Add your first stop to use it in routes." to "रूट में इस्तेमाल करने के लिए पहला स्टॉप जोड़ें।",
        "Try another search." to "दूसरा नाम खोजकर देखें।",
        "Used by" to "इन रूट में",
        "route(s)" to "रूट",
        "Edit stops" to "स्टॉप बदलें",
        "Income in this period" to "इस समय की कमाई",
        "Expenses in this period" to "इस समय का खर्च",
        "Income records" to "कमाई का हिसाब",
        "Expense records" to "खर्च का हिसाब",
        "Net by payment method" to "तरीके के हिसाब से बाकी रकम",
        "Payment totals show movement only; no opening drawer balance is included." to "भुगतान के तरीके का यह केवल आवक-जावक है; शुरुआती नकद शामिल नहीं है।",
        "Estimated cash on hand" to "हाथ में अंदाज़े का नकद",
        "Balance starts" to "शुरुआत की तारीख",
        "unknown date" to "तारीख नहीं दी",
        "opening" to "शुरुआती",
        "cash entries through" to "तक के नकद हिसाब",
        "Cashbook opening balance" to "कैशबुक की शुरुआती रकम",
        "Enter cash on hand at the start of a business date. BusFleet adds recorded cash movements until the first count; each closeout then becomes the next checkpoint." to "कारोबारी दिन की शुरुआत का नकद लिखें। पहली गिनती तक दर्ज नकद आवक-जावक जुड़ती है; फिर हर बंद हिसाब अगली शुरुआत बनता है।",
        "Opening cash (₹)" to "शुरुआती नकद (₹)",
        "Leave blank if you do not know the starting amount." to "शुरुआती रकम मालूम न हो तो खाली छोड़ें।",
        "Opening balance date (YYYY-MM-DD)" to "शुरुआती रकम की तारीख (YYYY-MM-DD)",
        "Cash entries from this date onward are included." to "इस तारीख से आगे के नकद हिसाब जोड़े जाएँगे।",
        "Enter the opening cash amount using up to two decimal places." to "शुरुआती नकद की रकम दो दशमलव तक लिखें।",
        "Enter the opening balance date as YYYY-MM-DD." to "शुरुआती रकम की तारीख YYYY-MM-DD में लिखें।",
        "Record actual cash count" to "असली नकद गिनती लिखें",
        "Close cash for this business day" to "आज के कारोबारी दिन का नकद बंद करें",
        "Close cash again" to "नकद फिर से बंद करें",
        "Calculated from the opening balance or latest cash count." to "शुरुआती रकम या पिछली नकद गिनती से हिसाब किया गया है।",
        "Cash entries through" to "इस तारीख तक के नकद हिसाब",
        "Cash entries were added after the last close. Close again to reconcile the latest amount." to "पिछली बार बंद करने के बाद नकद हिसाब जुड़ा है। नए कुल का मिलान करने के लिए फिर बंद करें।",
        "This business day is closed. You can close again after adding more cash entries." to "आज का कारोबारी दिन बंद है। आगे नकद हिसाब जुड़ने पर फिर से बंद कर सकते हैं।",
        "Expected cash today" to "आज का अनुमानित नकद",
        "Expected cash" to "अनुमानित नकद",
        "Cash counted" to "गिना हुआ नकद",
        "Shift closed" to "शिफ्ट बंद हुई",
        "Shift close history" to "शिफ्ट बंद करने का हिसाब",
        "No cash counts saved yet." to "अभी नकद गिनती सेव नहीं हुई।",
        "Difference from expected" to "अनुमान से अंतर",
        "No expected balance is available. This count will be saved without a variance." to "अनुमानित रकम नहीं मिली। गिनती बिना अंतर के सेव होगी।",
        "Cash counted (₹) *" to "गिना हुआ नकद (₹) *",
        "Note (optional)" to "नोट (जरूरी नहीं)",
        "This records a count only. It does not change income or expenses." to "यह केवल नकद गिनती लिखता है। कमाई या खर्च नहीं बदलता।",
        "This saves the expected amount, actual count and difference. It does not change income or expenses; the saved count becomes the next cash checkpoint." to "इसमें अनुमानित रकम, गिना हुआ नकद और अंतर सेव होगा। कमाई-खर्च नहीं बदलेंगे; यह गिनती अगली नकद शुरुआत बनेगी।",
        "Set an opening cash balance and date in Settings to compare the count with expected cash." to "गिनती की तुलना करने के लिए सेटिंग में शुरुआती नकद और तारीख भरें।",
        "Enter a valid cash amount with up to two decimal places." to "नकद रकम दो दशमलव तक सही लिखें।",
        "Save cash count" to "नकद गिनती सेव करें",
        "Save closeout" to "दिन का हिसाब बंद करें",
        "Boarding stop" to "चढ़ने का स्टॉप",
        "Drop stop" to "उतरने का स्टॉप",
        "Passengers" to "यात्री",
        "Enter a passenger count greater than zero." to "यात्रियों की संख्या शून्य से ज़्यादा लिखें।",
        "Adult fare estimate" to "बड़ों के किराये का हिसाब",
        "Use fare total" to "किराये की रकम भरें",
        "No active adult fare matches this route and stop pair on the selected date. Add a fare or enter the amount manually." to "इस रूट और स्टॉप के लिए चुनी तारीख का बड़ों का किराया नहीं मिला। किराया जोड़ें या रकम खुद लिखें।",
        "Cash" to "नकद",
        "Bank" to "बैंक",
        "Other" to "अन्य",
        "net movement" to "आवक-जावक",
        "By category" to "काम के हिसाब से",
        "Tap a category to filter the records." to "उस काम के रिकॉर्ड देखने के लिए श्रेणी चुनें।",
        "A similar record already exists. Check its date and amount before saving this one." to "ऐसा मिलता-जुलता हिसाब पहले से है। सेव करने से पहले तारीख और रकम जाँचें।",
        "Save anyway" to "फिर भी सेव करें",
        "Record money received from routes and other work." to "रूट और दूसरे काम से मिली रकम लिखें।",
        "Record fuel, repairs, and everyday running costs." to "डीज़ल, मरम्मत और रोज़ के खर्च लिखें।",
        "No records in this period yet." to "इस समय का कोई हिसाब नहीं है।",
        "Choose date" to "तारीख चुनें",
        "Clear date" to "तारीख हटाएँ",
        "Choose a date or leave it blank." to "तारीख चुनें या खाली छोड़ें।",
        "Enter the cut-off as HH:MM, or leave it blank." to "दिन बंद करने का समय HH:MM में लिखें, या खाली छोड़ें।",
        "Enter the year start as MM-DD, or leave it blank." to "साल शुरू होने की तारीख MM-DD में लिखें, या खाली छोड़ें।",
        "Reversed" to "पलटा गया",
        "Income total" to "कुल कमाई",
        "Expense total" to "कुल खर्च",
        "Net total" to "कुल बचत / घाटा",
        "This quarter" to "इस तिमाही",
        "This half-year" to "इस छमाही",
        "This year" to "इस साल",
        "Custom dates" to "अपनी तारीखें",
        "End date must be the same as or after the start date." to "आखिरी तारीख, पहली तारीख के बराबर या उसके बाद होनी चाहिए।",
        "Your day at a glance" to "आज का पूरा हाल",
        "BusFleet Pro logo" to "BusFleet Pro का चिह्न",
        "Export filtered CSV" to "फिल्टर किया हिसाब CSV में सेव करें",
        "Report range" to "रिपोर्ट की तारीखें",
        "Tap a total to see today's records." to "आज का हिसाब देखने के लिए रकम पर टैप करें।",
        "Today's income records" to "आज की कमाई का हिसाब",
        "Today's expense records" to "आज के खर्च का हिसाब",
        "Saving…" to "सेव हो रहा है…",
        "Cash closeout saved" to "दिन का नकद हिसाब सेव हो गया",
        "Could not save cash closeout. Please try again." to "नकद हिसाब सेव नहीं हुआ। कृपया फिर कोशिश करें।",
        "Export cancelled" to "CSV सेव करना रद्द हुआ",
        "Financial CSV saved" to "हिसाब की CSV सेव हो गई",
        "Could not save the CSV file" to "CSV फाइल सेव नहीं हो पाई",
        "Data backup" to "डेटा बैकअप",
        "Restore from backup" to "बैकअप से डेटा जोड़ें",
        "Save data backup" to "डेटा बैकअप सेव करें",
        "Restore only adds records not already on this phone." to "बैकअप से केवल नए रिकॉर्ड जुड़ेंगे; फोन के पुराने रिकॉर्ड नहीं बदलेंगे।",
        "Backup contains records only. Settings on this phone stay unchanged." to "बैकअप में रिकॉर्ड शामिल हैं। इस फोन की सेटिंग नहीं बदलेंगी।",
        "Before this time, new financial records use the previous business date. Blank uses the calendar date." to "इस समय से पहले जोड़े गए कमाई-खर्च पिछले कारोबारी दिन में जुड़ेंगे। खाली छोड़ें तो फोन की तारीख लगेगी।",
        "Year, quarter and half-year reports follow this start date. Blank uses January to December." to "साल, तिमाही और छमाही की रिपोर्ट इसी तारीख से शुरू होगी। खाली छोड़ें तो जनवरी से दिसंबर का साल रहेगा।",
        "Backup cancelled" to "बैकअप रद्द हुआ",
        "Backup saved" to "बैकअप सेव हो गया",
        "Backup restored: " to "बैकअप से नए रिकॉर्ड जुड़े: ",
        " new records; existing records were kept." to " नए रिकॉर्ड; फोन के पुराने रिकॉर्ड सुरक्षित रहे।",
        "Could not save the backup file" to "बैकअप फाइल सेव नहीं हो पाई",
        "Could not read this backup file" to "यह बैकअप फाइल पढ़ी नहीं जा सकी",
        "Choose a backup file" to "बैकअप फाइल चुनें",
        "All reminders" to "सभी याद दिलाने वाली बातें",
        "Due" to "बाकी",
        "Upcoming" to "आने वाले",
        "In-app only" to "ऐप में ही",
        "No reminders yet" to "अभी कोई याद दिलाने वाली बात नहीं",
        "No reminders in this view." to "इस सूची में कोई याद दिलाने वाली बात नहीं।",
        "Reminders stay in the app. Phone alerts are optional." to "रिमाइंडर ऐप में रहेंगे। फोन का अलर्ट लेना जरूरी नहीं।",
        "Add a due date to keep follow-ups in one place." to "फॉलो-अप एक जगह रखने के लिए तारीख जोड़ें।",
        "Show all reminders" to "सभी रिमाइंडर दिखाएँ",
        "Fare matrix" to "किराया सूची",
        "Check a fare" to "किराया देखें",
        "Saved fare" to "सेव किया किराया",
        "Saved fares" to "सेव किराये",
        "Add fare" to "किराया जोड़ें",
        "From" to "कहाँ से",
        "To" to "कहाँ तक",
        "Fare type" to "किराये का प्रकार",
        "Choose a route and two stops to check the saved fare." to "रूट और दो स्टॉप चुनकर सेव किया किराया देखें।",
        "Set up your route first" to "पहले रूट तैयार करें",
        "Set up routes and stops" to "रूट और स्टॉप तैयार करें",
        "Add a route and at least two stops before checking a fare." to "किराया देखने से पहले रूट और कम से कम दो स्टॉप जोड़ें।",
        "Choose two different stops." to "दो अलग-अलग स्टॉप चुनें।",
        "Origin and destination must be different stops." to "शुरुआत और मंज़िल अलग-अलग स्टॉप होने चाहिए।",
        "Choose both stops from this route." to "दोनों स्टॉप इसी रूट से चुनें।",
        "Choose a route with at least two stops first." to "पहले ऐसा रूट चुनें जिसमें कम से कम दो स्टॉप हों।",
        "Remove this stop from its routes before archiving it." to "इसे रखने से पहले जुड़े रूटों से हटाएँ।",
        "The first and last route stops must match the origin and destination." to "रूट का पहला और आखिरी स्टॉप शुरुआत और मंज़िल से मेल खाना चाहिए।",
        "No saved fare for this journey yet." to "इस सफर का किराया अभी सेव नहीं है।",
        "Amounts and start dates are the ones you entered. Older fare records stay saved." to "रकम और लागू तारीख वही हैं जो आपने भरी हैं। पुराना किराया भी सेव रहता है।",
        "Add a fare for an origin and destination." to "कहाँ से कहाँ तक का किराया जोड़ें।",
        "No start date set" to "लागू तारीख नहीं दी",
        "A fare for this route, journey, category, and start date already exists. Edit that record or choose a different start date." to "इस रूट, सफर, किराया प्रकार और तारीख का किराया पहले से है। उसी को बदलें या दूसरी तारीख चुनें।",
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
        "Your operations" to "आपका बस काम",
        "What do you want to do?" to "अब क्या करना है?",
        "Tap an amount to open today's records" to "आज का हिसाब देखने के लिए रकम दबाएँ",
        "INCOME" to "कमाई",
        "EXPENSE" to "खर्च",
        "MONEY DESK" to "पैसों का हिसाब",
        "Net balance" to "कुल बाकी",
        "Overview" to "आज का हाल",
        "Cut-off" to "हिसाब बंद करने का समय",
        "Cut-off not set" to "हिसाब बंद करने का समय तय नहीं",
        "Year starts" to "साल शुरू",
        "Year start not set" to "साल शुरू होने की तारीख तय नहीं",
        "Repeated stops are allowed for loop routes." to "चक्कर वाले रूट में एक स्टॉप दोबारा जोड़ सकते हैं।",
        "Capacity must be at least 1." to "सीटों की संख्या कम से कम 1 रखें।",
        "Odometer cannot be negative." to "मीटर की रीडिंग शून्य से कम नहीं हो सकती।",
        "An active bus already uses this registration." to "इस गाड़ी नंबर की बस पहले से चालू है।",
        "An active stop already uses this name." to "इस नाम का स्टॉप पहले से चालू है।",
        "An active route already uses this name." to "इस नाम का रूट पहले से चालू है।",
        "An active fare already exists for this route and journey." to "इस रूट और सफर का किराया पहले से चालू है।",
        "Cannot archive this stop while an active route uses it." to "जब तक चालू रूट में यह स्टॉप है, इसे पुराना नहीं कर सकते।",
        "Archive this route's active fares before archiving the route." to "रूट को पुराना करने से पहले उसके चालू किराये पुराने करें।",
        "Reminder" to "याद दिलाएँ",
        "Buses" to "बसें",
        "Due reminders" to "बाकी याद दिलाना",
        "Income recorded" to "आज की कमाई",
        "Expense recorded" to "आज का खर्च",
        "Add income" to "कमाई जोड़ें",
        "Add expense" to "खर्च जोड़ें",
        "Add a bus" to "बस जोड़ें",
        "Add reminder" to "याद दिलाना जोड़ें",
        "Add fleet" to "बस जोड़ें",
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
    if (text.startsWith("Effective from ")) return "लागू होने की तारीख: " + text.removePrefix("Effective from ")
    if (text.startsWith("Fares · ")) return "किराये · " + text.removePrefix("Fares · ")
    if (text.startsWith("Backup restored: ")) return "बैकअप से नए रिकॉर्ड जुड़े: " + text.removePrefix("Backup restored: ").removeSuffix(" new records; existing records were kept.") + " नए रिकॉर्ड; फोन के पुराने रिकॉर्ड सुरक्षित रहे।"
    if (text.startsWith("Business day · cut-off ")) return "कारोबारी दिन · समय सीमा " + text.removePrefix("Business day · cut-off ")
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

@Composable
private fun TabGlyph(tab: MainTab, tint: Color) {
    if (tab == MainTab.MONEY) {
        Text("₹", modifier = Modifier.size(24.dp), color = tint, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        return
    }
    ComposeCanvas(Modifier.size(24.dp)) {
        val scale = size.width / 24f
        val sw = 2f * scale
        fun line(x1: Float, y1: Float, x2: Float, y2: Float) = drawLine(
            color = tint,
            start = Offset(x1 * scale, y1 * scale),
            end = Offset(x2 * scale, y2 * scale),
            strokeWidth = sw,
            cap = StrokeCap.Round,
        )
        when (tab) {
            MainTab.OVERVIEW -> {
                line(3f, 11f, 12f, 4f); line(12f, 4f, 21f, 11f)
                line(5.5f, 9.5f, 5.5f, 20f); line(18.5f, 9.5f, 18.5f, 20f); line(5.5f, 20f, 18.5f, 20f)
                line(10f, 20f, 10f, 14f); line(10f, 14f, 14f, 14f); line(14f, 14f, 14f, 20f)
            }
            MainTab.FLEET -> {
                line(5f, 5f, 19f, 5f); line(5f, 5f, 5f, 19f); line(19f, 5f, 19f, 19f); line(5f, 19f, 19f, 19f)
                line(7.5f, 8f, 11f, 8f); line(13f, 8f, 16.5f, 8f); line(12f, 8f, 12f, 16.5f)
            }
            MainTab.ROUTES -> {
                line(4f, 7f, 18f, 7f); line(15f, 4f, 18f, 7f); line(15f, 10f, 18f, 7f)
                line(20f, 17f, 6f, 17f); line(9f, 14f, 6f, 17f); line(9f, 20f, 6f, 17f)
                drawCircle(tint, 2.4f * scale, Offset(4f * scale, 7f * scale))
                drawCircle(tint, 2.4f * scale, Offset(20f * scale, 17f * scale))
            }
            MainTab.MORE -> {
                drawCircle(tint, 1.6f * scale, Offset(5f * scale, 12f * scale))
                drawCircle(tint, 1.6f * scale, Offset(12f * scale, 12f * scale))
                drawCircle(tint, 1.6f * scale, Offset(19f * scale, 12f * scale))
            }
            MainTab.MONEY -> Unit
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BusFleetApp(repository: BusFleetRepository, requestedScreen: String = "overview", navigationSignal: Int = 0) {
    val dark = androidx.compose.foundation.isSystemInDarkTheme()
    val scheme = if (dark) {
        darkColorScheme(
            primary = Color(0xFFE8EDF4), onPrimary = Navy,
            secondary = Color(0xFF64D4C5), onSecondary = DarkSurface,
            background = DarkSurface, surface = DarkSurface,
            surfaceVariant = DarkCard, onSurface = Color(0xFFE8EDF4),
            onSurfaceVariant = Color(0xFFD4DFEC), error = Color(0xFFFF7A70),
            primaryContainer = Color(0xFF29445E), onPrimaryContainer = Color(0xFFDCEBFA),
            secondaryContainer = Color(0xFF174C43), onSecondaryContainer = Color(0xFFCFF7EE),
            tertiaryContainer = Color(0xFF5A471A), onTertiaryContainer = Color(0xFFFFE7A0),
            errorContainer = Color(0xFF5C2521), onErrorContainer = Color(0xFFFFDAD6),
        )
    } else {
        lightColorScheme(
            primary = Navy, onPrimary = Color.White,
            secondary = Teal, onSecondary = Color.White,
            background = Canvas, surface = Color.White,
            surfaceVariant = Canvas, onSurface = Ink,
            onSurfaceVariant = Muted, error = Color(0xFFC0332B),
            primaryContainer = Color(0xFFDCEBFA), onPrimaryContainer = Navy,
            secondaryContainer = Color(0xFFD7F1EA), onSecondaryContainer = Color(0xFF103B34),
            tertiaryContainer = Color(0xFFFFF1C7), onTertiaryContainer = Color(0xFF493800),
            errorContainer = Color(0xFFFCE8E6), onErrorContainer = Color(0xFF541A14),
        )
    }

    MaterialTheme(
        colorScheme = scheme,
        shapes = Shapes(
            small = RoundedCornerShape(14.dp),
            medium = RoundedCornerShape(18.dp),
            large = RoundedCornerShape(20.dp),
        ),
    ) {
        Box(Modifier.fillMaxSize().drawBehind {
            drawRect(brush = Brush.verticalGradient(if (dark) {
                listOf(Color(0xFF111C28), Color(0xFF172536), Color(0xFF10212D))
            } else {
                listOf(Color(0xFFF7F9FC), Color(0xFFEFF4F8), Color(0xFFF5F3EE))
            }))
            drawCircle(
                color = if (dark) Color(0xFF1D7770).copy(alpha = 0.10f) else Color(0xFF58B9A7).copy(alpha = 0.10f),
                radius = size.minDimension * 0.48f,
                center = Offset(size.width * 1.06f, size.height * 0.12f),
            )
            drawCircle(
                color = if (dark) Color(0xFFB97935).copy(alpha = 0.08f) else Color(0xFFF1B76A).copy(alpha = 0.12f),
                radius = size.minDimension * 0.38f,
                center = Offset(size.width * -0.12f, size.height * 0.88f),
            )
        }) {
            BusFleetHome(repository, requestedScreen, navigationSignal)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BusFleetHome(repository: BusFleetRepository, requestedScreen: String, navigationSignal: Int) {
    var entries by remember { mutableStateOf(emptyList<LocalEntry>()) }
    var entriesReady by remember { mutableStateOf(false) }
    var settings by remember { mutableStateOf(repository.settings()) }
    var screen by rememberSaveable { mutableStateOf("overview") }
    LaunchedEffect(requestedScreen, navigationSignal) {
        if (navigationSignal > 0 || requestedScreen != "overview") screen = requestedScreen
    }
    var editing by remember { mutableStateOf<LocalEntry?>(null) }
    var editorModule by remember { mutableStateOf<FeatureModule?>(null) }
    var reverseTarget by remember { mutableStateOf<LocalEntry?>(null) }
    var feedback by remember { mutableStateOf<String?>(null) }
    var pendingFinancialCsv by remember { mutableStateOf("") }
    var pendingBackupJson by remember { mutableStateOf("") }
    var storageError by remember { mutableStateOf<String?>(null) }
    var retryStorageOpen by remember { mutableStateOf(0) }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val financialCsvLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/csv")) { uri ->
        if (uri == null) {
            feedback = "Export cancelled"
        } else {
            val csvContent = pendingFinancialCsv
            scope.launch {
                val result = withContext(Dispatchers.IO) {
                    runCatching {
                        requireNotNull(context.contentResolver.openOutputStream(uri)).bufferedWriter(Charsets.UTF_8).use { writer ->
                            writer.write("\uFEFF")
                            writer.write(csvContent)
                        }
                    }
                }
                result.onSuccess { feedback = "Financial CSV saved" }
                    .onFailure { feedback = it.message ?: "Could not save the CSV file" }
            }
        }
    }
    val backupSaveLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        if (uri == null) feedback = "Backup cancelled" else {
            val backupContent = pendingBackupJson
            scope.launch {
                val result = withContext(Dispatchers.IO) {
                    runCatching {
                        requireNotNull(context.contentResolver.openOutputStream(uri)).bufferedWriter(StandardCharsets.UTF_8).use { it.write(backupContent) }
                    }
                }
                result.onSuccess { feedback = "Backup saved" }.onFailure { feedback = it.message ?: "Could not save the backup file" }
            }
        }
    }
    val backupRestoreLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri == null) feedback = "Backup cancelled" else {
            scope.launch {
                val result = withContext(Dispatchers.IO) {
                    runCatching {
                        val raw = context.contentResolver.openInputStream(uri)?.use { input ->
                            ByteArrayOutputStream().use { output ->
                                val buffer = ByteArray(8 * 1024)
                                var total = 0
                                while (true) {
                                    val count = input.read(buffer)
                                    if (count < 0) break
                                    total += count
                                    require(total <= 25 * 1024 * 1024) { "The backup file is larger than 25 MB." }
                                    output.write(buffer, 0, count)
                                }
                                String(output.toByteArray(), StandardCharsets.UTF_8)
                            }
                        } ?: error("Could not read this backup file")
                        repository.restoreBackupJson(raw)
                    }
                }
                result.onSuccess { count -> feedback = "Backup restored: $count new records; existing records were kept." }
                    .onFailure { feedback = it.message ?: "Could not read this backup file" }
            }
        }
    }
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
        archiveRestoreBlockReason(entry, entries)?.let { reason ->
            feedback = reason
            return
        }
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
    fun exportFinancialRows(rows: List<LocalEntry>) {
        val reportDate = currentBusinessDate(settings.businessDayCutoff)
        scope.launch {
            pendingFinancialCsv = withContext(Dispatchers.IO) { financialEntriesCsv(rows) }
            financialCsvLauncher.launch("BusFleet-financial-records-$reportDate.csv")
        }
    }
    fun createLocalBackup() {
        val currentEntries = entries
        scope.launch {
            pendingBackupJson = withContext(Dispatchers.IO) { repository.createBackupJson(currentEntries) }
            backupSaveLauncher.launch("BusFleet-Backup-${LocalDate.now()}.json")
        }
    }

    val selectedTab = when (screen) {
        "fleet" -> MainTab.FLEET
        "routes", "route-list", FeatureModule.STOPS.key, FeatureModule.ROUTES.key, FeatureModule.FARES.key -> MainTab.ROUTES
        "money", FeatureModule.INCOME.key, FeatureModule.EXPENSE.key,
        "cashbook", "records", "income-today", "expense-today" -> MainTab.MONEY
        "more", FeatureModule.REMINDERS.key, "settings" -> MainTab.MORE
        else -> MainTab.OVERVIEW
    }
    val backTarget = when (screen) {
        "overview" -> null
        "fleet", "routes", "money", "more" -> "overview"
        "route-list", FeatureModule.STOPS.key, FeatureModule.ROUTES.key, FeatureModule.FARES.key -> "routes"
        "cashbook", "records", "income-today", "expense-today", FeatureModule.INCOME.key, FeatureModule.EXPENSE.key -> "money"
        FeatureModule.REMINDERS.key, "settings" -> "more"
        else -> "overview"
    }
    BackHandler(enabled = backTarget != null) { screen = backTarget ?: "overview" }
    val title = when (screen) {
        "overview" -> "Overview"
        "fleet" -> "Fleet"
        "routes" -> "Routes and stops"
        "route-list" -> "Routes"
        "money" -> "Money"
        "more" -> "More"
        "cashbook" -> "Cashbook"
        "records" -> "Financial records"
        "income-today" -> "Today's income records"
        "expense-today" -> "Today's expense records"
        "settings" -> "Settings"
        else -> FeatureModule.fromKey(screen)?.title ?: "BusFleet Pro"
    }
    val addModule = when (screen) {
        "fleet" -> FeatureModule.FLEET
        FeatureModule.STOPS.key -> FeatureModule.STOPS
        "route-list" -> FeatureModule.ROUTES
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
                navigationIcon = {
                    Image(
                        painter = painterResource(id = R.drawable.ic_launcher_foreground),
                        contentDescription = "BusFleet Pro logo",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.padding(start = 8.dp).size(42.dp).clip(RoundedCornerShape(14.dp)),
                    )
                },
                title = {
                    Column(Modifier.animateContentSize(), verticalArrangement = Arrangement.spacedBy(1.dp)) {
                        Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, maxLines = 1)
                        Text(settings.businessName.ifBlank { "BusFleet Pro" }, style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.76f), maxLines = 1)
                    }
                },
                actions = {
                    if (addModule != null && addModule != FeatureModule.FARES) {
                        Button(
                            onClick = { openEditor(addModule) },
                            modifier = Modifier.heightIn(min = 42.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Teal, contentColor = Color.White),
                        ) { Text("＋ Add", fontWeight = FontWeight.Bold) }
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
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Navy,
                    titleContentColor = Color.White,
                    actionIconContentColor = Color.White,
                ),
            )
        },
        bottomBar = {
            NavigationBar(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f)) {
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
                        icon = { TabGlyph(tab, if (selectedTab == tab) Teal else MaterialTheme.colorScheme.onSurfaceVariant) },
                        label = { Text(tab.label, maxLines = 1) },
                    )
                }
            }
        },
        containerColor = Color.Transparent,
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
        } else AnimatedContent(
            targetState = screen,
            transitionSpec = {
                (fadeIn(animationSpec = tween(220)) + slideInHorizontally(animationSpec = tween(220)) { it / 18 }) togetherWith
                    (fadeOut(animationSpec = tween(140)) + slideOutHorizontally(animationSpec = tween(140)) { -it / 24 })
            },
            label = "screen",
        ) { activeScreen ->
        when (activeScreen) {
            "overview" -> OverviewScreen(
                modifier = bodyModifier,
                entries = entries,
                settings = settings,
                onAction = { target -> screen = target },
                onAdd = ::openEditor,
            )
            "fleet" -> FleetScreen(entries, bodyModifier, onAdd = { openEditor(FeatureModule.FLEET) }, onEdit = { openEditor(FeatureModule.FLEET, it) }, onArchive = ::archiveOrRestore)
            FeatureModule.STOPS.key -> StopsScreen(entries, bodyModifier, onAdd = { openEditor(FeatureModule.STOPS) }, onEdit = { openEditor(FeatureModule.STOPS, it) }, onArchive = ::archiveOrRestore)
            "route-list" -> RoutesScreen(entries, bodyModifier, onAdd = { openEditor(FeatureModule.ROUTES) }, onEdit = { openEditor(FeatureModule.ROUTES, it) }, onArchive = ::archiveOrRestore)
            "routes" -> RoutesHub(entries, bodyModifier, onOpen = { screen = if (it == FeatureModule.ROUTES.key) "route-list" else it }, onAddRoute = { openEditor(FeatureModule.ROUTES) })
            "money" -> MoneyHub(bodyModifier, entries, onOpen = { screen = it }, onAdd = ::openEditor)
            "more" -> MoreHub(bodyModifier, onOpen = { screen = it }, settings = settings)
            "cashbook" -> CashbookScreen(entries, bodyModifier, today = currentBusinessDate(settings.businessDayCutoff), financialYearStart = settings.financialYearStart, openingCashBalancePaise = settings.openingCashBalancePaise, openingCashDate = settings.openingCashDate, onAdd = ::openEditor, onReverse = { reverseTarget = it }, onExport = ::exportFinancialRows, onSaveCashCount = { count ->
                repository.add(count)
                feedback = "Cash closeout saved"
            })
            "records" -> FinancialRecordsScreen(entries, bodyModifier, today = currentBusinessDate(settings.businessDayCutoff), financialYearStart = settings.financialYearStart, onCorrect = { openEditor(FeatureModule.fromKey(it.moduleKey) ?: FeatureModule.INCOME, it) }, onReverse = { reverseTarget = it }, onExport = ::exportFinancialRows)
            "income-today", "expense-today" -> FinancialRecordsScreen(entries, bodyModifier, today = currentBusinessDate(settings.businessDayCutoff), financialYearStart = settings.financialYearStart, initialPeriod = LedgerPeriod.TODAY, moduleFilter = if (activeScreen == "income-today") FeatureModule.INCOME else FeatureModule.EXPENSE, onCorrect = { openEditor(FeatureModule.fromKey(it.moduleKey) ?: FeatureModule.INCOME, it) }, onReverse = { reverseTarget = it }, onExport = ::exportFinancialRows)
            "settings" -> SettingsScreen(settings, bodyModifier, onSave = { updated ->
                scope.launch {
                    runCatching { repository.saveSettings(updated) }
                        .onSuccess { refresh(); feedback = "Settings saved on this device" }
                        .onFailure { feedback = it.message ?: "Could not save settings" }
                }
            }, onRequestNotifications = ::requestNotifications, onBackup = ::createLocalBackup, onRestore = { backupRestoreLauncher.launch(arrayOf("application/json")) })
            else -> FeatureModule.fromKey(activeScreen)?.let { module ->
                if (module == FeatureModule.FARES) {
                    FareMatrixScreen(
                        entries = entries,
                        modifier = bodyModifier,
                        onAdd = { openEditor(FeatureModule.FARES, null) },
                        onOpenRoutes = { screen = "routes" },
                        onEdit = { entry -> openEditor(FeatureModule.FARES, entry) },
                        onArchiveOrRestore = ::archiveOrRestore,
                    )
                } else if (module == FeatureModule.INCOME || module == FeatureModule.EXPENSE) {
                    FinancialModuleScreen(module, entries, bodyModifier, today = currentBusinessDate(settings.businessDayCutoff), financialYearStart = settings.financialYearStart, onAdd = { openEditor(module) }, onCorrect = { openEditor(module, it) }, onReverse = { reverseTarget = it }, onExport = ::exportFinancialRows)
                } else if (module == FeatureModule.REMINDERS) {
                    RemindersScreen(
                        entries = entries,
                        modifier = bodyModifier,
                        onAdd = { openEditor(module) },
                        onEdit = { openEditor(module, it) },
                        onDelete = { entry ->
                            scope.launch {
                                runCatching { repository.removeMaster(entry.id) }
                                    .onSuccess { ReminderScheduler.cancel(context, entry.id); feedback = "Record removed" }
                                    .onFailure { feedback = it.message }
                            }
                        },
                        onComplete = { entry, complete ->
                            val updated = entry.copy(fields = entry.fields + ("status" to if (complete) "Done" else "Pending"))
                            scope.launch {
                                runCatching { repository.upsert(updated) }
                                    .onSuccess { if (complete) ReminderScheduler.cancel(context, entry.id) else ReminderScheduler.schedule(context, updated) }
                                    .onFailure { feedback = it.message }
                            }
                        },
                    )
                } else FeatureListScreen(module, entries, bodyModifier, ::openEditor, onDelete = { entry ->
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
            businessDayCutoff = settings.businessDayCutoff,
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
                        if (current != null && module == FeatureModule.STOPS && current.fields["name"].orEmpty().trim() != entry.fields["name"].orEmpty().trim()) {
                            repository.renameStop(current, entry)
                        } else if (current != null && module.financial) {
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
                    runCatching { repository.reverseFinancial(target, reason, currentBusinessDate(settings.businessDayCutoff).toString()) }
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
    val businessToday = currentBusinessDate(settings.businessDayCutoff)
    val nextWeek = LocalDate.now().plusDays(7).toString()
    val totals = ledgerTotals(entries, businessToday.toString())
    val openReminders = entries.filter { reminder ->
        reminder.moduleKey == FeatureModule.REMINDERS.key && !reminder.isArchived() &&
            reminder.fields["status"] != "Done" && reminder.fields["date"].orEmpty().let { isIsoDate(it) && it <= nextWeek }
    }.sortedBy { it.fields["date"].orEmpty() }
    val dueCount = openReminders.count { it.fields["date"].orEmpty() <= today }
    val activeBuses = entries.count { it.moduleKey == FeatureModule.FLEET.key && !it.isArchived() && it.fields["status"].orEmpty().ifBlank { "Active" } == "Active" }
    val activeRoutes = entries.count { it.moduleKey == FeatureModule.ROUTES.key && !it.isArchived() && it.fields["status"] == "Active" }
    Column(modifier.verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 12.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Card(modifier = Modifier.fillMaxWidth().animateContentSize(), shape = RoundedCornerShape(26.dp), colors = CardDefaults.cardColors(containerColor = Navy)) {
            Box {
                ComposeCanvas(Modifier.matchParentSize()) {
                    val w = size.width; val h = size.height
                    drawCircle(Color.White.copy(alpha = .055f), radius = h * .72f, center = Offset(w * .98f, h * .02f))
                    drawCircle(Color(0xFF61D8C2).copy(alpha = .12f), radius = h * .42f, center = Offset(w * .92f, h * .82f))
                }
                Column(Modifier.fillMaxWidth().padding(22.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Overview", style = MaterialTheme.typography.labelMedium, color = Color(0xFF8FE7D5), fontWeight = FontWeight.Bold)
                        Image(painter = painterResource(id = R.drawable.ic_launcher_foreground), contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.size(48.dp).clip(CircleShape))
                    }
                    Text("Your day at a glance", style = MaterialTheme.typography.headlineSmall, color = Color.White, fontWeight = FontWeight.Bold)
                    Text(if (settings.businessDayCutoff.isBlank()) "Today · device calendar" else "Business day · cut-off ${settings.businessDayCutoff}", style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = .78f))
                    Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(formatRupeesSigned(totals.netPaise), style = MaterialTheme.typography.headlineMedium, color = Color.White, fontWeight = FontWeight.Bold)
                        Text("Net recorded", modifier = Modifier.padding(bottom = 5.dp), style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = .72f))
                    }
                }
            }
        }
        Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), elevation = CardDefaults.elevatedCardElevation(1.dp)) {
            Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column(Modifier.weight(1f).clickable(role = Role.Button) { onAction("income-today") }) {
                        Text("INCOME", style = MaterialTheme.typography.labelSmall, color = Muted, fontWeight = FontWeight.Bold)
                        Text(formatRupees(totals.incomePaise), style = MaterialTheme.typography.titleLarge, color = Teal, fontWeight = FontWeight.Bold)
                    }
                    Column(Modifier.weight(1f).clickable(role = Role.Button) { onAction("expense-today") }) {
                        Text("EXPENSE", style = MaterialTheme.typography.labelSmall, color = Muted, fontWeight = FontWeight.Bold)
                        Text(formatRupees(totals.expensePaise), style = MaterialTheme.typography.titleLarge, color = Color(0xFFB6403A), fontWeight = FontWeight.Bold)
                    }
                }
                val maxDaily = maxOf(totals.incomePaise.coerceAtLeast(0), totals.expensePaise.coerceAtLeast(0))
                val incomeShare = if (maxDaily == 0L) 0f else (totals.incomePaise.toDouble() / maxDaily).toFloat().coerceIn(0f, 1f)
                val expenseShare = if (maxDaily == 0L) 0f else (totals.expensePaise.toDouble() / maxDaily).toFloat().coerceIn(0f, 1f)
                val incomeBar by animateFloatAsState(incomeShare, tween(550), label = "income bar")
                val expenseBar by animateFloatAsState(expenseShare, tween(550), label = "expense bar")
                Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                    FinanceBar("Income", incomeBar, Teal)
                    FinanceBar("Expense", expenseBar, Color(0xFFE07768))
                }
                Text("Tap an amount to open today's records", style = MaterialTheme.typography.bodySmall, color = Muted)
            }
        }
        Text("What do you want to do?", style = MaterialTheme.typography.titleMedium, color = Ink, fontWeight = FontWeight.Bold)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Button(onClick = { onAdd(FeatureModule.INCOME, null) }, modifier = Modifier.weight(1f).heightIn(min = 56.dp), shape = RoundedCornerShape(16.dp), colors = ButtonDefaults.buttonColors(containerColor = Teal)) { Text("＋  Add income", fontWeight = FontWeight.Bold) }
            Button(onClick = { onAdd(FeatureModule.EXPENSE, null) }, modifier = Modifier.weight(1f).heightIn(min = 56.dp), shape = RoundedCornerShape(16.dp), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFB6403A))) { Text("−  Add expense", fontWeight = FontWeight.Bold) }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedButton(onClick = { onAdd(FeatureModule.FLEET, null) }, modifier = Modifier.weight(1f).heightIn(min = 50.dp), shape = RoundedCornerShape(14.dp)) { Text("＋  Add a bus") }
            OutlinedButton(onClick = { onAdd(FeatureModule.REMINDERS, null) }, modifier = Modifier.weight(1f).heightIn(min = 50.dp), shape = RoundedCornerShape(14.dp)) { Text("＋  Reminder") }
        }
        Text("Your operations", style = MaterialTheme.typography.titleMedium, color = Ink, fontWeight = FontWeight.Bold)
        Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
            Row(Modifier.fillMaxWidth().padding(vertical = 16.dp, horizontal = 10.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
                CountMetric("Active buses", activeBuses.toString())
                CountMetric("Active routes", activeRoutes.toString())
                CountMetric("Due reminders", dueCount.toString())
            }
        }
        SectionTitle("Due soon")
        if (openReminders.isEmpty()) {
            Text("No open reminders due in the next 7 days.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        } else {
            openReminders.take(3).forEach { reminder ->
                ActionRow(reminder.fields["title"].orEmpty(), "${reminder.fields["date"].orEmpty()} · ${reminder.fields["category"].orEmpty()}", onClick = { onAction(FeatureModule.REMINDERS.key) })
            }
            TextButton(onClick = { onAction(FeatureModule.REMINDERS.key) }) { Text("See all reminders") }
        }
        Text("${settings.businessName} · data saved locally", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(if (settings.businessDayCutoff.isBlank()) "Today's totals follow the device calendar. Reporting cut-off is not configured." else "Income and expense totals follow your configured business-day cut-off.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        OutlinedButton(onClick = { onAction("cashbook") }, modifier = Modifier.fillMaxWidth()) { Text("Open cashbook") }
    }
}

@Composable
private fun FinanceBar(label: String, fraction: Float, color: Color) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(label, modifier = Modifier.size(width = 54.dp, height = 18.dp), style = MaterialTheme.typography.labelSmall, color = Muted)
        Box(Modifier.weight(1f).height(8.dp).clip(CircleShape).background(Color(0xFFE8EDF2))) {
            Box(Modifier.fillMaxWidth(fraction).height(8.dp).clip(CircleShape).background(color))
        }
    }
}

@Composable
private fun MetricCard(label: String, amount: String, modifier: Modifier = Modifier, containerColor: Color = MaterialTheme.colorScheme.surface, amountColor: Color = MaterialTheme.colorScheme.primary) {
    Card(modifier = modifier.heightIn(min = 94.dp).animateContentSize(), shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = containerColor), elevation = CardDefaults.elevatedCardElevation(defaultElevation = 1.dp)) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(if (LocalUiLanguage.current == UiLanguage.ENGLISH) label.uppercase() else label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(amount, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = amountColor)
        }
    }
}

@Composable
private fun QuickAction(title: String, description: String, symbol: String, tint: Color, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        modifier = modifier.heightIn(min = 104.dp).animateContentSize(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp),
    ) {
        Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Surface(shape = RoundedCornerShape(13.dp), color = tint) {
                Box(Modifier.size(42.dp), contentAlignment = Alignment.Center) {
                    Text(symbol, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                }
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp), horizontalAlignment = Alignment.Start) {
                Text(title, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                Text(description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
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
        ScreenIntro("Routes", "Manage your routes and stops", "Manage routes, their stops, and route-wise fares.", MaterialTheme.colorScheme.tertiaryContainer)
        ActionRow("Routes", "${entries.count { it.moduleKey == FeatureModule.ROUTES.key }} saved", onClick = { onOpen(FeatureModule.ROUTES.key) })
        ActionRow("Stops", "${entries.count { it.moduleKey == FeatureModule.STOPS.key }} saved", onClick = { onOpen(FeatureModule.STOPS.key) })
        ActionRow("Fare matrix", "Origin and destination fares", onClick = { onOpen(FeatureModule.FARES.key) })
        Button(onClick = onAddRoute, modifier = Modifier.fillMaxWidth()) { Text("Add route") }
        Text("Fare rows stay unpriced until you enter the amount. No tax or child-fare rule is assumed.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun FareMatrixScreen(
    entries: List<LocalEntry>,
    modifier: Modifier,
    onAdd: () -> Unit,
    onOpenRoutes: () -> Unit,
    onEdit: (LocalEntry) -> Unit,
    onArchiveOrRestore: (LocalEntry) -> Unit,
) {
    val routeNames = remember(entries) {
        entries.filter { it.moduleKey == FeatureModule.ROUTES.key && !it.isArchived() }
            .mapNotNull { it.fields["name"]?.trim()?.takeIf(String::isNotEmpty) }.distinct().sorted()
    }
    val allStopNames = remember(entries) {
        entries.filter { it.moduleKey == FeatureModule.STOPS.key && !it.isArchived() }
            .mapNotNull { it.fields["name"]?.trim()?.takeIf(String::isNotEmpty) }.distinct().sorted()
    }
    var selectedRoute by rememberSaveable { mutableStateOf("") }
    var origin by rememberSaveable { mutableStateOf("") }
    var destination by rememberSaveable { mutableStateOf("") }
    var category by rememberSaveable { mutableStateOf("Adult") }
    val routeStops = remember(entries, selectedRoute, allStopNames) {
        val route = entries.firstOrNull {
            it.moduleKey == FeatureModule.ROUTES.key && !it.isArchived() && it.fields["name"] == selectedRoute
        }
        val ordered = RouteStopOrder.parse(route?.fields?.get("stops").orEmpty()).distinct()
        when {
            ordered.isNotEmpty() -> ordered
            route != null -> listOf(route.fields["origin"].orEmpty(), route.fields["destination"].orEmpty())
                .map(String::trim).filter(String::isNotEmpty).distinct().ifEmpty { allStopNames }
            else -> allStopNames
        }
    }
    LaunchedEffect(routeNames) {
        if (selectedRoute !in routeNames) selectedRoute = routeNames.firstOrNull().orEmpty()
    }
    LaunchedEffect(routeStops) {
        if (origin !in routeStops) origin = routeStops.firstOrNull().orEmpty()
        if (destination !in routeStops || destination == origin) destination = routeStops.getOrNull(1).orEmpty()
    }

    val today = LocalDate.now().toString()
    val fare = remember(entries, selectedRoute, origin, destination, category, today) {
        entries.asSequence()
            .filter { entry ->
                entry.moduleKey == FeatureModule.FARES.key && !entry.isArchived() &&
                    entry.fields["route"] == selectedRoute &&
                    entry.fields["origin"] == origin &&
                    entry.fields["destination"] == destination &&
                    entry.fields["category"] == category &&
                    entry.fields["effectiveDate"].orEmpty().let { it.isBlank() || (isIsoDate(it) && it <= today) }
            }
            .maxWithOrNull(
                compareBy<LocalEntry> { it.fields["effectiveDate"].orEmpty().ifBlank { "0000-00-00" } }
                    .thenBy { it.createdAtMillis },
            )
    }
    val fareRows = remember(entries, selectedRoute) {
        entries.filter { it.moduleKey == FeatureModule.FARES.key && it.fields["route"] == selectedRoute }
            .sortedWith(compareBy<LocalEntry> { it.fields["origin"].orEmpty() }
                .thenBy { it.fields["destination"].orEmpty() }
                .thenByDescending { it.fields["effectiveDate"].orEmpty() })
    }

    LazyColumn(modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Column(Modifier.padding(top = 12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Choose a route and two stops to check the saved fare.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                if (routeNames.isEmpty() || routeStops.size < 2) {
                    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer)) {
                        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Set up your route first", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                            Text("Add a route and at least two stops before checking a fare.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                            OutlinedButton(onClick = onOpenRoutes, modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp)) { Text("Set up routes and stops") }
                        }
                    }
                } else {
                    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
                        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("Check a fare", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                            ChoiceField("Route", selectedRoute, routeNames) { selectedRoute = it }
                            ChoiceField("From", origin, routeStops) { origin = it }
                            ChoiceField("To", destination, routeStops.filterNot { it == origin }) { destination = it }
                            ChoiceField("Fare type", category, listOf("Adult", "Child", "Luggage", "Other")) { category = it }
                            when {
                                origin == destination -> Text("Choose two different stops.", color = MaterialTheme.colorScheme.error)
                                fare != null -> Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Column {
                                        Text("Saved fare", style = MaterialTheme.typography.labelLarge)
                                        Text("${fare.fields["origin"]} → ${fare.fields["destination"]}", style = MaterialTheme.typography.bodyMedium)
                                        fare.fields["effectiveDate"].orEmpty().takeIf(String::isNotBlank)?.let { Text("Effective from $it", style = MaterialTheme.typography.bodySmall) }
                                    }
                                    Text(formatRupees(fare.amountPaise ?: 0L), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                }
                                else -> Text("No saved fare for this journey yet.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
                Button(onClick = onAdd, enabled = routeNames.isNotEmpty() && routeStops.size >= 2, modifier = Modifier.fillMaxWidth().heightIn(min = 54.dp)) { Text("Add fare") }
                SectionTitle(if (selectedRoute.isBlank()) "Saved fares" else "Fares · $selectedRoute")
                Text("Amounts and start dates are the ones you entered. Older fare records stay saved.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        if (fareRows.isEmpty()) {
            item {
                EmptyState(
                    "Fare matrix",
                    "Add a fare for an origin and destination.",
                    actionLabel = "Add fare",
                    showAction = routeNames.isNotEmpty() && routeStops.size >= 2,
                    onAdd = onAdd,
                )
            }
        } else {
            items(fareRows, key = LocalEntry::id) { entry ->
                Card(colors = CardDefaults.cardColors(containerColor = if (entry.isArchived()) MaterialTheme.colorScheme.surfaceVariant else MaterialTheme.colorScheme.surface)) {
                    Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("${entry.fields["origin"].orEmpty()} → ${entry.fields["destination"].orEmpty()}", modifier = Modifier.weight(1f), fontWeight = FontWeight.SemiBold)
                            Text(formatRupees(entry.amountPaise ?: 0L), color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                        }
                        Text("${entry.fields["category"].orEmpty()} · ${entry.fields["effectiveDate"].orEmpty().ifBlank { "No start date set" }}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        if (entry.isArchived()) Text("Archived", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.labelSmall)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            TextButton(onClick = { onEdit(entry) }) { Text("Edit") }
                            TextButton(onClick = { onArchiveOrRestore(entry) }) { Text(if (entry.isArchived()) "Restore" else "Archive") }
                        }
                    }
                }
            }
        }
        item { Spacer(Modifier.height(18.dp)) }
    }
}

@Composable
private fun MoneyHub(modifier: Modifier, entries: List<LocalEntry>, onOpen: (String) -> Unit, onAdd: (FeatureModule, LocalEntry?) -> Unit) {
    val totals = ledgerTotals(entries)
    Column(modifier.verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(containerColor = Navy)) {
            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text("MONEY DESK", style = MaterialTheme.typography.labelMedium, color = Color(0xFF8FE7D5), fontWeight = FontWeight.Bold)
                Text("Income and expenses", style = MaterialTheme.typography.headlineSmall, color = Color.White, fontWeight = FontWeight.Bold)
                Text("All saved records", style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = .72f))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    FinanceTotal("Income", formatRupees(totals.incomePaise), Teal, Modifier.weight(1f))
                    FinanceTotal("Expense", formatRupees(totals.expensePaise), Color(0xFFE07768), Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("Net balance", style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = .72f))
                    Text(formatRupeesSigned(totals.netPaise), style = MaterialTheme.typography.titleMedium, color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }
        Text("Money is shown from records saved on this device. UPI entries are not provider-verified.", style = MaterialTheme.typography.bodySmall, color = Muted)
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            Button(onClick = { onAdd(FeatureModule.INCOME, null) }, modifier = Modifier.weight(1f).heightIn(min = 54.dp), shape = RoundedCornerShape(15.dp), colors = ButtonDefaults.buttonColors(containerColor = Teal)) { Text("＋  Add income", fontWeight = FontWeight.Bold) }
            Button(onClick = { onAdd(FeatureModule.EXPENSE, null) }, modifier = Modifier.weight(1f).heightIn(min = 54.dp), shape = RoundedCornerShape(15.dp), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFB6403A))) { Text("−  Add expense", fontWeight = FontWeight.Bold) }
        }
        SectionTitle("Money tools")
        ActionRow("Income", "Add or review income", onClick = { onOpen(FeatureModule.INCOME.key) })
        ActionRow("Expenses", "Add fuel, repair, and other costs", onClick = { onOpen(FeatureModule.EXPENSE.key) })
        ActionRow("Cashbook", "View recorded money in and out", onClick = { onOpen("cashbook") })
        ActionRow("Financial records", "See originals and corrections", onClick = { onOpen("records") })
        ActionRow("Fare matrix", "Set route and stop fares", onClick = { onOpen(FeatureModule.FARES.key) })
    }
}

@Composable
private fun FinanceTotal(label: String, amount: String, tint: Color, modifier: Modifier = Modifier) {
    Surface(modifier, shape = RoundedCornerShape(16.dp), color = Color.White.copy(alpha = .10f)) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = .72f))
            Text(amount, style = MaterialTheme.typography.titleMedium, color = tint, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun MoreHub(modifier: Modifier, onOpen: (String) -> Unit, settings: AppSettings) {
    Column(modifier.verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        ScreenIntro("More", "More tools", "Open a section to manage your bus business.", MaterialTheme.colorScheme.primaryContainer)
        SectionTitle("Core tools")
        ActionRow("Stops", "Create and maintain stops", onClick = { onOpen(FeatureModule.STOPS.key) })
        ActionRow("Fare matrix", "Enter origin–destination fare rows", onClick = { onOpen(FeatureModule.FARES.key) })
        ActionRow("Reminders", "Due dates and follow-up notes", onClick = { onOpen(FeatureModule.REMINDERS.key) })
        val language = LocalUiLanguage.current
        val cutoff = settings.businessDayCutoff.takeIf(String::isNotBlank)?.let { "${localize("Cut-off", language)} $it" }
            ?: localize("Cut-off not set", language)
        val yearStart = settings.financialYearStart.takeIf(String::isNotBlank)?.let { "${localize("Year starts", language)} $it" }
            ?: localize("Year start not set", language)
        ActionRow("Settings", "${settings.businessName} · $cutoff · $yearStart", onClick = { onOpen("settings") })
        Spacer(Modifier.height(4.dp))
        SectionTitle("Other sections")
        listOf("Ticketing and printing", "Payroll", "Loans and EMI", "Advanced reports", "Online sync").forEach { item ->
            Card(
                modifier = Modifier.fillMaxWidth().animateContentSize(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            ) {
                Row(Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Surface(shape = CircleShape, color = MaterialTheme.colorScheme.surface) {
                        Box(Modifier.size(38.dp), contentAlignment = Alignment.Center) {
                            Text("•", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(item, fontWeight = FontWeight.SemiBold)
                        Text("Placeholder · not active in this build", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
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
            Column(Modifier.padding(top = 12.dp, bottom = 4.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                ScreenIntro(
                    eyebrow = "FleetBus Pro",
                    title = module.title,
                    subtitle = module.description,
                    color = when (module) {
                        FeatureModule.INCOME -> MaterialTheme.colorScheme.secondaryContainer
                        FeatureModule.EXPENSE -> MaterialTheme.colorScheme.errorContainer
                        FeatureModule.FARES -> MaterialTheme.colorScheme.tertiaryContainer
                        else -> MaterialTheme.colorScheme.primaryContainer
                    },
                )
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
                    hasReversal = entries.any { it.reversalOf == entry.id },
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
private fun FleetScreen(
    entries: List<LocalEntry>,
    modifier: Modifier,
    onAdd: () -> Unit,
    onEdit: (LocalEntry) -> Unit,
    onArchive: (LocalEntry) -> Unit,
) {
    var search by rememberSaveable { mutableStateOf("") }
    var selectedStatus by rememberSaveable { mutableStateOf("All") }
    val allBuses = entries.filter { it.moduleKey == FeatureModule.FLEET.key }
    val activeCount = allBuses.count { !it.isArchived() && it.fields["status"] == "Active" }
    val shownBuses = allBuses.filter { bus ->
        val archived = bus.isArchived()
        val status = bus.fields["status"].orEmpty().ifBlank { "Active" }
        val statusMatch = when (selectedStatus) {
            "All" -> true
            "Archived" -> archived
            else -> !archived && status.equals(selectedStatus, ignoreCase = true)
        }
        val searchable = listOf("registration", "internalCode", "name", "model", "type", "depot", "status")
            .joinToString(" ") { bus.fields[it].orEmpty() }
        statusMatch && searchable.contains(search.trim(), ignoreCase = true)
    }.sortedWith(compareBy<LocalEntry> { it.isArchived() }.thenBy { it.fields["registration"].orEmpty() })

    LazyColumn(modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            Column(Modifier.padding(top = 12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                ScreenIntro("Fleet", "Your buses at a glance", "$activeCount active · ${allBuses.size} total", MaterialTheme.colorScheme.primaryContainer)
                Button(onClick = onAdd, modifier = Modifier.fillMaxWidth().heightIn(min = 54.dp)) { Text("Add bus") }
                OutlinedTextField(
                    value = search,
                    onValueChange = { search = it },
                    label = { Text("Search buses") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("All", "Active", "Maintenance", "Retired", "Archived").forEach { status ->
                        FilterChip(selected = selectedStatus == status, onClick = { selectedStatus = status }, label = { Text(status) })
                    }
                }
            }
        }
        if (shownBuses.isEmpty()) {
            item {
                EmptyState(
                    title = if (search.isBlank() && allBuses.isEmpty()) "No buses yet" else "No matching buses",
                    description = if (search.isBlank() && allBuses.isEmpty()) "Add your first bus to start keeping fleet details." else "Try another search or status filter.",
                    actionLabel = if (search.isBlank() && allBuses.isEmpty()) "Add bus" else "Clear filters",
                    onAdd = { if (search.isBlank() && allBuses.isEmpty()) onAdd() else { search = ""; selectedStatus = "All" } },
                )
            }
        }
        items(shownBuses, key = LocalEntry::id) { bus ->
            val status = bus.fields["status"].orEmpty().ifBlank { "Active" }
            Card(Modifier.animateContentSize(), shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = if (bus.isArchived()) MaterialTheme.colorScheme.surfaceVariant else MaterialTheme.colorScheme.surface), elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp)) {
                Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text(bus.fields["registration"].orEmpty(), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                        Text(if (bus.isArchived()) "Archived" else status, color = if (status == "Maintenance") MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelLarge)
                    }
                    Text(listOf(bus.fields["name"], bus.fields["model"], bus.fields["type"]).filterNot { it.isNullOrBlank() }.joinToString(" · ").ifBlank { "Bus details" }, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        bus.fields["capacity"].orEmpty().takeIf(String::isNotBlank)?.let { Text("$it seats") }
                        bus.fields["depot"].orEmpty().takeIf(String::isNotBlank)?.let { Text(it, color = MaterialTheme.colorScheme.onSurfaceVariant) }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TextButton(onClick = { onEdit(bus) }) { Text("Edit") }
                        TextButton(onClick = { onArchive(bus) }) { Text(if (bus.isArchived()) "Restore" else "Archive") }
                    }
                }
            }
        }
        item { Spacer(Modifier.height(18.dp)) }
    }
}

@Composable
private fun StopsScreen(
    entries: List<LocalEntry>,
    modifier: Modifier,
    onAdd: () -> Unit,
    onEdit: (LocalEntry) -> Unit,
    onArchive: (LocalEntry) -> Unit,
) {
    var search by rememberSaveable { mutableStateOf("") }
    val stops = entries.filter { it.moduleKey == FeatureModule.STOPS.key }
    val routes = entries.filter { it.moduleKey == FeatureModule.ROUTES.key && !it.isArchived() }
    val shown = stops.filter { stop ->
        listOf("name", "area", "code").any { stop.fields[it].orEmpty().contains(search.trim(), ignoreCase = true) }
    }.sortedWith(compareBy<LocalEntry> { it.isArchived() }.thenBy { it.fields["name"].orEmpty() })
    LazyColumn(modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            Column(Modifier.padding(top = 12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                ScreenIntro("Stops", "Your stops", "Add each stop once, then reuse it while building routes.", MaterialTheme.colorScheme.secondaryContainer)
                Button(onClick = onAdd, modifier = Modifier.fillMaxWidth().heightIn(min = 54.dp)) { Text("Add stop") }
                OutlinedTextField(search, { search = it }, label = { Text("Search stops") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            }
        }
        if (shown.isEmpty()) item {
            EmptyState(
                title = if (stops.isEmpty()) "No stops yet" else "No matching stops",
                description = if (stops.isEmpty()) "Add your first stop to use it in routes." else "Try another search.",
                actionLabel = if (stops.isEmpty()) "Add stop" else "Clear search",
                onAdd = { if (stops.isEmpty()) onAdd() else search = "" },
            )
        }
        items(shown, key = LocalEntry::id) { stop ->
            val name = stop.fields["name"].orEmpty()
            val routeCount = routes.count { route ->
                name in RouteStopOrder.parse(route.fields["stops"].orEmpty()) ||
                    name == route.fields["origin"] || name == route.fields["destination"]
            }
            Card(Modifier.animateContentSize(), shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = if (stop.isArchived()) MaterialTheme.colorScheme.surfaceVariant else MaterialTheme.colorScheme.surface), elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp)) {
                Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text(name, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                        if (stop.isArchived()) Text("Archived", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.labelSmall)
                    }
                    listOf(stop.fields["area"], stop.fields["code"]).filterNot { it.isNullOrBlank() }.takeIf { it.isNotEmpty() }?.let {
                        Text(it.joinToString(" · "), color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Text("${localize("Used by", LocalUiLanguage.current)} $routeCount ${localize("route(s)", LocalUiLanguage.current)}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.secondary)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TextButton(onClick = { onEdit(stop) }) { Text("Edit") }
                        TextButton(onClick = { onArchive(stop) }, enabled = stop.isArchived() || routeCount == 0) { Text(if (stop.isArchived()) "Restore" else "Archive") }
                    }
                    if (!stop.isArchived() && routeCount > 0) Text("Remove this stop from its routes before archiving it.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
        item { Spacer(Modifier.height(18.dp)) }
    }
}

@Composable
private fun RoutesScreen(
    entries: List<LocalEntry>,
    modifier: Modifier,
    onAdd: () -> Unit,
    onEdit: (LocalEntry) -> Unit,
    onArchive: (LocalEntry) -> Unit,
) {
    var search by rememberSaveable { mutableStateOf("") }
    val routes = entries.filter { it.moduleKey == FeatureModule.ROUTES.key }
    val shown = routes.filter { route ->
        listOf("name", "origin", "destination", "status").any { route.fields[it].orEmpty().contains(search.trim(), ignoreCase = true) }
    }.sortedWith(compareBy<LocalEntry> { it.isArchived() }.thenBy { it.fields["name"].orEmpty() })
    LazyColumn(modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            Column(Modifier.padding(top = 12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                ScreenIntro("Routes", "Your routes", "Keep stops in the order the bus travels.", MaterialTheme.colorScheme.tertiaryContainer)
                Button(onClick = onAdd, modifier = Modifier.fillMaxWidth().heightIn(min = 54.dp)) { Text("Add route") }
                OutlinedTextField(search, { search = it }, label = { Text("Search routes") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            }
        }
        if (shown.isEmpty()) item {
            EmptyState(
                title = if (routes.isEmpty()) "No routes yet" else "No matching routes",
                description = if (routes.isEmpty()) "Add your first route and put its stops in travel order." else "Try another route name.",
                actionLabel = if (routes.isEmpty()) "Add route" else "Clear search",
                onAdd = { if (routes.isEmpty()) onAdd() else search = "" },
            )
        }
        items(shown, key = LocalEntry::id) { route ->
            val orderedStops = RouteStopOrder.parse(route.fields["stops"].orEmpty()).ifEmpty {
                listOf(route.fields["origin"].orEmpty(), route.fields["destination"].orEmpty()).filter(String::isNotBlank)
            }
            val status = route.fields["status"].orEmpty().ifBlank { "Draft" }
            val routeName = route.fields["name"].orEmpty().trim()
            val activeFareCount = entries.count {
                it.moduleKey == FeatureModule.FARES.key && !it.isArchived() &&
                    it.fields["route"].orEmpty().trim().equals(routeName, ignoreCase = true)
            }
            Card(Modifier.animateContentSize(), shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = if (route.isArchived()) MaterialTheme.colorScheme.surfaceVariant else MaterialTheme.colorScheme.surface), elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp)) {
                Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text(route.fields["name"].orEmpty(), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                        Text(if (route.isArchived()) "Archived" else status, color = if (status == "Paused") MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelLarge)
                    }
                    Text("${route.fields["origin"].orEmpty()} → ${route.fields["destination"].orEmpty()}", fontWeight = FontWeight.Medium)
                    if (orderedStops.isNotEmpty()) Text(orderedStops.joinToString("  →  "), color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("${orderedStops.size} stops", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.secondary)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TextButton(onClick = { onEdit(route) }) { Text("Edit stops") }
                        TextButton(onClick = { onArchive(route) }, enabled = route.isArchived() || activeFareCount == 0) { Text(if (route.isArchived()) "Restore" else "Archive") }
                    }
                    if (!route.isArchived() && activeFareCount > 0) Text("Archive fares for this route before archiving the route.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
        item { Spacer(Modifier.height(18.dp)) }
    }
}

@Composable
private fun FeatureEntryCard(
    module: FeatureModule,
    entry: LocalEntry,
    hasReversal: Boolean = false,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onReverse: () -> Unit,
    onComplete: (Boolean) -> Unit,
) {
    val title = entryTitle(entry)
    val subtitle = entry.fields.entries.filter { (key, value) -> value.isNotBlank() && key !in setOf("name", "registration", "category", "title", "archived") }
        .take(3).joinToString(" · ") { it.value }
    val (symbol, badgeColor) = when (entry.moduleKey) {
        FeatureModule.FLEET.key -> "B" to MaterialTheme.colorScheme.primaryContainer
        FeatureModule.STOPS.key -> "•" to MaterialTheme.colorScheme.secondaryContainer
        FeatureModule.ROUTES.key -> "↔" to MaterialTheme.colorScheme.secondaryContainer
        FeatureModule.FARES.key -> "₹" to MaterialTheme.colorScheme.tertiaryContainer
        FeatureModule.INCOME.key -> "+" to MaterialTheme.colorScheme.secondaryContainer
        FeatureModule.EXPENSE.key -> "−" to MaterialTheme.colorScheme.errorContainer
        "adjustment" -> "↻" to MaterialTheme.colorScheme.tertiaryContainer
        else -> "!" to MaterialTheme.colorScheme.primaryContainer
    }
    Card(modifier = Modifier.animateContentSize(), shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp)) {
        Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(11.dp), modifier = Modifier.fillMaxWidth()) {
                Surface(shape = RoundedCornerShape(15.dp), color = badgeColor) {
                    Box(Modifier.size(44.dp), contentAlignment = Alignment.Center) {
                        Text(symbol, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                    }
                }
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, maxLines = 1)
                    if (subtitle.isNotBlank()) Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2)
                    if (entry.isArchived()) Text("Archived", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.error)
                }
                entry.amountPaise?.takeIf { module.financial || entry.moduleKey == "adjustment" || module == FeatureModule.FARES }?.let { amount ->
                    Text(formatRupeesSigned(amount), style = MaterialTheme.typography.titleSmall, color = if (amount < 0) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                }
            }
            if (entry.reversalOf != null || entry.fields["correctsEntry"] != null) {
                Text("Correction linked to an earlier record", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                when {
                    entry.moduleKey in setOf("income", "expense", "adjustment") -> {
                        if (entry.moduleKey != "adjustment" && !hasReversal) TextButton(onClick = onEdit) { Text("Correct") }
                        if (hasReversal) Text("Reversed", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.error)
                        if (entry.moduleKey != "adjustment") TextButton(onClick = onReverse, enabled = !hasReversal && entry.reversalOf == null) { Text("Reverse") }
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
private fun CashbookScreen(entries: List<LocalEntry>, modifier: Modifier, today: LocalDate, financialYearStart: String, openingCashBalancePaise: Long?, openingCashDate: String, onAdd: (FeatureModule, LocalEntry?) -> Unit, onReverse: (LocalEntry) -> Unit, onExport: (List<LocalEntry>) -> Unit, onSaveCashCount: suspend (LocalEntry) -> Unit) {
    val financial = entries.filter { it.moduleKey in setOf("income", "expense", "adjustment") }
    var selectedPeriodKey by rememberSaveable { mutableStateOf(LedgerPeriod.ALL_TIME.key) }
    var search by rememberSaveable { mutableStateOf("") }
    var customStart by rememberSaveable { mutableStateOf(today.toString()) }
    var customEnd by rememberSaveable { mutableStateOf(today.toString()) }
    val selectedPeriod = LedgerPeriod.fromKey(selectedPeriodKey)
    val visibleEntries = filterFinancialEntries(financial, selectedPeriod, search, today, financialYearStart, customStart, customEnd)
    val totals = ledgerTotals(visibleEntries)
    var showCashCountDialog by rememberSaveable { mutableStateOf(false) }
    var countedCash by rememberSaveable { mutableStateOf("") }
    var cashCountNote by rememberSaveable { mutableStateOf("") }
    var cashCountError by rememberSaveable { mutableStateOf<String?>(null) }
    var savingCashCount by remember { mutableStateOf(false) }
    val cashbookScope = rememberCoroutineScope()
    val cashCounts = entries.filter { it.moduleKey == CASH_SETTLEMENT_KEY }.sortedByDescending(LocalEntry::createdAtMillis)
    val expectedCashPaise = expectedCashOnHandPaise(entries, openingCashBalancePaise, openingCashDate, today)
    val latestCloseToday = cashCounts.firstOrNull { it.fields["date"] == today.toString() && it.fields["settlementStatus"] == "CLOSED" }
    val movementsAfterClose = latestCloseToday?.let { close ->
        entries.filter { entry ->
            isCashMovementAfterCheckpoint(entry, today, close.createdAtMillis, today)
        }
    }.orEmpty()
    LazyColumn(modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                ScreenIntro("Cashbook", "Recorded transactions", "Review money in, money out and cash on hand.", MaterialTheme.colorScheme.secondaryContainer)
                LedgerFilterControls(selectedPeriod, { selectedPeriodKey = it.key }, search, { search = it }, today, financialYearStart, customStart, { customStart = it }, customEnd, { customEnd = it })
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    MetricCard("Money in", formatRupees(totals.incomePaise), Modifier.weight(1f))
                    MetricCard("Money out", formatRupees(totals.expensePaise), Modifier.weight(1f))
                }
                Text("Net recorded: ${formatRupeesSigned(totals.netPaise)}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                SectionTitle("Net by payment method")
                listOf(listOf("Cash", "UPI"), listOf("Bank", "Other")).forEach { methodRow ->
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        methodRow.forEach { method ->
                            val methodLedger = ledgerTotals(visibleEntries.filter { it.fields["paymentMethod"] == method })
                            val label = if (LocalUiLanguage.current == UiLanguage.HINDI) "${localize(method, UiLanguage.HINDI)} ${localize("net movement", UiLanguage.HINDI)}" else "$method net movement"
                            MetricCard(label, formatRupeesSigned(methodLedger.netPaise), Modifier.weight(1f))
                        }
                    }
                }
                Text("Payment totals show movement only; no opening drawer balance is included.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                expectedCashPaise?.let { currentCash ->
                    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer), modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("Estimated cash on hand", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                            Text(formatRupeesSigned(currentCash), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                            Text("Calculated from the opening balance or latest cash count.", style = MaterialTheme.typography.bodySmall)
                            Text("${localize("Cash entries through", LocalUiLanguage.current)} $today", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
                Button(onClick = { cashCountError = null; showCashCountDialog = true }, modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)) {
                    Text(if (latestCloseToday == null) "Close cash for this business day" else "Close cash again")
                }
                if (movementsAfterClose.isNotEmpty()) {
                    Text("Cash entries were added after the last close. Close again to reconcile the latest amount.", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                } else if (latestCloseToday != null) {
                    Text("This business day is closed. You can close again after adding more cash entries.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                SectionTitle("Shift close history")
                if (cashCounts.isEmpty()) Text("No cash counts saved yet.", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
                OutlinedButton(onClick = { onExport(visibleEntries) }, enabled = visibleEntries.isNotEmpty(), modifier = Modifier.fillMaxWidth()) { Text("Export filtered CSV") }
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
        items(cashCounts, key = LocalEntry::id) { cashCount ->
            val variance = cashCount.fields["variancePaise"]?.toLongOrNull()
            val expected = cashCount.fields["expectedCashPaise"]?.toLongOrNull()
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant), modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    val isClose = cashCount.fields["settlementStatus"] == "CLOSED"
                    Text("${localize(if (isClose) "Shift closed" else "Cash counted", LocalUiLanguage.current)} · ${cashCount.fields["date"].orEmpty()}", fontWeight = FontWeight.SemiBold)
                    if (expected != null) Text("${localize("Expected cash", LocalUiLanguage.current)}: ${formatRupeesSigned(expected)}")
                    Text(formatRupees(cashCount.amountPaise ?: 0L))
                    if (variance != null) Text("${localize("Difference from expected", LocalUiLanguage.current)}: ${formatRupeesSigned(variance)}")
                    cashCount.fields["note"].orEmpty().takeIf(String::isNotBlank)?.let { Text(it, style = MaterialTheme.typography.bodySmall) }
                }
            }
        }
        items(visibleEntries, key = LocalEntry::id) { entry ->
            FeatureEntryCard(
                module = FeatureModule.fromKey(entry.moduleKey) ?: FeatureModule.INCOME,
                entry = entry,
                hasReversal = entries.any { it.reversalOf == entry.id },
                onEdit = { onAdd(FeatureModule.fromKey(entry.moduleKey) ?: FeatureModule.INCOME, entry) },
                onDelete = {}, onReverse = { onReverse(entry) }, onComplete = {},
            )
        }
    }
    if (showCashCountDialog) {
        AlertDialog(
            onDismissRequest = { showCashCountDialog = false },
            title = { Text("Close cash for this business day") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    expectedCashPaise?.let {
                        Text("Expected cash today", fontWeight = FontWeight.SemiBold)
                        Text(formatRupeesSigned(it))
                    }
                        ?: Text("No expected balance is available. This count will be saved without a variance.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    OutlinedTextField(
                        value = countedCash,
                        onValueChange = { countedCash = it; cashCountError = null },
                        label = { Text("Cash counted (₹) *") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    OutlinedTextField(
                        value = cashCountNote,
                        onValueChange = { cashCountNote = it.take(1000) },
                        label = { Text("Note (optional)") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 2,
                    )
                    cashCountError?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
                    Text("This saves the expected amount, actual count and difference. It does not change income or expenses; the saved count becomes the next cash checkpoint.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            },
            confirmButton = {
                TextButton(enabled = !savingCashCount, onClick = {
                    val countedPaise = Money.parseRupeesToPaise(countedCash)
                    if (countedPaise == null) {
                        cashCountError = "Enter a valid cash amount with up to two decimal places."
                    } else {
                        val now = System.currentTimeMillis()
                        val variance = expectedCashPaise?.let { safeSubtractPaise(countedPaise, it) }
                        val closeout = LocalEntry(
                            id = UUID.randomUUID().toString(),
                            moduleKey = CASH_SETTLEMENT_KEY,
                            fields = mapOf(
                                "date" to today.toString(),
                                "expectedCashPaise" to expectedCashPaise?.toString().orEmpty(),
                                "variancePaise" to variance?.toString().orEmpty(),
                                "settlementType" to "BUSINESS_DAY_CLOSE",
                                "settlementStatus" to "CLOSED",
                                "closedAtMillis" to now.toString(),
                                "note" to cashCountNote.trim(),
                            ),
                            createdAtMillis = now,
                            amountPaise = countedPaise,
                        )
                        savingCashCount = true
                        cashbookScope.launch {
                            runCatching { onSaveCashCount(closeout) }
                                .onSuccess {
                                    countedCash = ""
                                    cashCountNote = ""
                                    cashCountError = null
                                    showCashCountDialog = false
                                }
                                .onFailure { cashCountError = it.message ?: "Could not save cash closeout. Please try again." }
                            savingCashCount = false
                        }
                    }
                }) { Text(if (savingCashCount) "Saving…" else "Save closeout") }
            },
            dismissButton = { TextButton(onClick = { showCashCountDialog = false }) { Text("Cancel") } },
        )
    }
}

@Composable
private fun FinancialRecordsScreen(entries: List<LocalEntry>, modifier: Modifier, today: LocalDate, financialYearStart: String, initialPeriod: LedgerPeriod = LedgerPeriod.ALL_TIME, moduleFilter: FeatureModule? = null, onCorrect: (LocalEntry) -> Unit, onReverse: (LocalEntry) -> Unit, onExport: (List<LocalEntry>) -> Unit) {
    val financial = entries.filter { entry ->
        when {
            moduleFilter == null -> entry.moduleKey in setOf("income", "expense", "adjustment")
            entry.moduleKey == moduleFilter.key -> true
            entry.moduleKey == "adjustment" -> entry.fields["adjustmentType"] == moduleFilter.key
            else -> false
        }
    }
    var selectedPeriodKey by rememberSaveable(initialPeriod.key) { mutableStateOf(initialPeriod.key) }
    var search by rememberSaveable { mutableStateOf("") }
    var customStart by rememberSaveable { mutableStateOf(today.toString()) }
    var customEnd by rememberSaveable { mutableStateOf(today.toString()) }
    val selectedPeriod = LedgerPeriod.fromKey(selectedPeriodKey)
    val visibleEntries = filterFinancialEntries(financial, selectedPeriod, search, today, financialYearStart, customStart, customEnd)
    val totals = ledgerTotals(visibleEntries)
    LazyColumn(modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                ScreenIntro("Records", "All financial entries", "Correct or reverse a record to preserve its history.", MaterialTheme.colorScheme.primaryContainer)
                LedgerFilterControls(selectedPeriod, { selectedPeriodKey = it.key }, search, { search = it }, today, financialYearStart, customStart, { customStart = it }, customEnd, { customEnd = it })
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    MetricCard("Income total", formatRupees(totals.incomePaise), Modifier.weight(1f))
                    MetricCard("Expense total", formatRupees(totals.expensePaise), Modifier.weight(1f))
                }
                Text("Net total: ${formatRupeesSigned(totals.netPaise)}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                OutlinedButton(onClick = { onExport(visibleEntries) }, enabled = visibleEntries.isNotEmpty(), modifier = Modifier.fillMaxWidth()) { Text("Export filtered CSV") }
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
                hasReversal = entries.any { it.reversalOf == entry.id },
                onEdit = { if (entry.moduleKey != "adjustment") onCorrect(entry) },
                onDelete = {}, onReverse = { onReverse(entry) }, onComplete = {},
            )
        }
    }
}

@Composable
private fun FinancialModuleScreen(
    module: FeatureModule,
    entries: List<LocalEntry>,
    modifier: Modifier,
    today: LocalDate,
    financialYearStart: String,
    onAdd: () -> Unit,
    onCorrect: (LocalEntry) -> Unit,
    onReverse: (LocalEntry) -> Unit,
    onExport: (List<LocalEntry>) -> Unit,
) {
    var selectedPeriodKey by rememberSaveable(module.key) { mutableStateOf(LedgerPeriod.ALL_TIME.key) }
    var search by rememberSaveable(module.key) { mutableStateOf("") }
    var customStart by rememberSaveable(module.key) { mutableStateOf(today.toString()) }
    var customEnd by rememberSaveable(module.key) { mutableStateOf(today.toString()) }
    val selectedPeriod = LedgerPeriod.fromKey(selectedPeriodKey)
    val moduleEntries = entries.filter {
        it.moduleKey == module.key ||
            (it.moduleKey == "adjustment" && it.fields["adjustmentType"] == module.key)
    }
    val visible = filterFinancialEntries(moduleEntries, selectedPeriod, search, today, financialYearStart, customStart, customEnd)
    val totals = ledgerTotals(visible)
    val amountPaise = if (module == FeatureModule.INCOME) totals.incomePaise else totals.expensePaise
    fun categoryFor(entry: LocalEntry): String = if (entry.moduleKey == "adjustment") {
        entries.firstOrNull { it.id == entry.reversalOf }?.fields?.get("category").orEmpty()
    } else entry.fields["category"].orEmpty()
    val categoryTotals = visible.map(::categoryFor).filter(String::isNotBlank).distinct().map { category ->
        val rows = visible.filter { categoryFor(it) == category }
        val categoryLedger = ledgerTotals(rows)
        category to if (module == FeatureModule.INCOME) categoryLedger.incomePaise else categoryLedger.expensePaise
    }.sortedByDescending { it.second }
    LazyColumn(modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                ScreenIntro(if (module == FeatureModule.INCOME) "Income" else "Expenses", if (module == FeatureModule.INCOME) "Money received" else "Money spent", if (module == FeatureModule.INCOME) "Record money received from routes and other work." else "Record fuel, repairs, and everyday running costs.", if (module == FeatureModule.INCOME) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.errorContainer)
                MetricCard(if (module == FeatureModule.INCOME) "Income in this period" else "Expenses in this period", formatRupees(amountPaise), Modifier.fillMaxWidth())
                LedgerFilterControls(selectedPeriod, { selectedPeriodKey = it.key }, search, { search = it }, today, financialYearStart, customStart, { customStart = it }, customEnd, { customEnd = it })
                if (categoryTotals.isNotEmpty()) {
                    SectionTitle("By category")
                    Text("Tap a category to filter the records.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    categoryTotals.take(8).forEach { (category, categoryAmount) ->
                        ActionRow(category, formatRupees(categoryAmount), onClick = { search = category })
                    }
                }
                Button(onClick = onAdd, modifier = Modifier.fillMaxWidth().heightIn(min = 54.dp)) { Text(if (module == FeatureModule.INCOME) "Add income" else "Add expense") }
                OutlinedButton(onClick = { onExport(visible) }, enabled = visible.isNotEmpty(), modifier = Modifier.fillMaxWidth()) { Text("Export filtered CSV") }
                SectionTitle(if (module == FeatureModule.INCOME) "Income records" else "Expense records")
            }
        }
        if (visible.isEmpty()) item {
            EmptyState(
                title = if (search.isBlank() && moduleEntries.isEmpty()) module.title else "No records",
                description = if (search.isNotBlank()) "No records match this search." else "No records in this period yet.",
                actionLabel = if (search.isNotBlank()) "Clear search" else "Show all time",
                onAdd = { if (search.isNotBlank()) search = "" else selectedPeriodKey = LedgerPeriod.ALL_TIME.key },
            )
        }
        items(visible, key = LocalEntry::id) { entry ->
            FeatureEntryCard(
                module = module,
                entry = entry,
                hasReversal = entries.any { it.reversalOf == entry.id },
                onEdit = { onCorrect(entry) },
                onDelete = {},
                onReverse = { onReverse(entry) },
                onComplete = {},
            )
        }
        item { Spacer(Modifier.height(18.dp)) }
    }
}

@Composable
private fun RemindersScreen(
    entries: List<LocalEntry>,
    modifier: Modifier,
    onAdd: () -> Unit,
    onEdit: (LocalEntry) -> Unit,
    onDelete: (LocalEntry) -> Unit,
    onComplete: (LocalEntry, Boolean) -> Unit,
) {
    var selected by rememberSaveable { mutableStateOf("All reminders") }
    val today = LocalDate.now().toString()
    val reminders = entries.filter { it.moduleKey == FeatureModule.REMINDERS.key }
    val visible = reminders.filter { reminder ->
        val date = reminder.fields["date"].orEmpty()
        val done = reminder.fields["status"] == "Done"
        when (selected) {
            "Due" -> !done && isIsoDate(date) && date <= today
            "Upcoming" -> !done && isIsoDate(date) && date > today
            "Done" -> done
            else -> true
        }
    }.sortedWith(compareBy<LocalEntry> { it.fields["status"] == "Done" }.thenBy { it.fields["date"].orEmpty() })

    LazyColumn(modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            Column(Modifier.padding(top = 12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                ScreenIntro("Reminders", "Keep important dates close", "Reminders stay in the app. Phone alerts are optional.", MaterialTheme.colorScheme.tertiaryContainer)
                Button(onClick = onAdd, modifier = Modifier.fillMaxWidth().heightIn(min = 54.dp)) { Text("Add reminder") }
                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("All reminders", "Due", "Upcoming", "Done").forEach { filter ->
                        FilterChip(selected = selected == filter, onClick = { selected = filter }, label = { Text(filter) })
                    }
                }
                SectionTitle(selected)
            }
        }
        if (visible.isEmpty()) item {
            EmptyState(
                title = if (reminders.isEmpty()) "No reminders yet" else "No records",
                description = if (reminders.isEmpty()) "Add a due date to keep follow-ups in one place." else "No reminders in this view.",
                actionLabel = if (reminders.isEmpty()) "Add reminder" else "Show all reminders",
                onAdd = { if (reminders.isEmpty()) onAdd() else selected = "All reminders" },
            )
        }
        items(visible, key = LocalEntry::id) { reminder ->
            val done = reminder.fields["status"] == "Done"
            Card(Modifier.animateContentSize(), shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = if (done) MaterialTheme.colorScheme.surfaceVariant else MaterialTheme.colorScheme.surface), elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp)) {
                Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text(reminder.fields["title"].orEmpty(), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                        if (done) Text("Done", color = MaterialTheme.colorScheme.secondary, style = MaterialTheme.typography.labelLarge)
                    }
                    Text("${reminder.fields["date"].orEmpty()} · ${reminder.fields["category"].orEmpty()}", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(reminder.fields["notifyTime"].orEmpty().ifBlank { "In-app only" }, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.secondary)
                    reminder.fields["notes"].orEmpty().takeIf(String::isNotBlank)?.let { Text(it, style = MaterialTheme.typography.bodySmall) }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        TextButton(onClick = { onComplete(reminder, !done) }) { Text(if (done) "Reopen" else "Mark done") }
                        TextButton(onClick = { onEdit(reminder) }) { Text("Edit") }
                        TextButton(onClick = { onDelete(reminder) }) { Text("Remove") }
                    }
                }
            }
        }
        item { Spacer(Modifier.height(18.dp)) }
    }
}

@Composable
@OptIn(ExperimentalMaterial3Api::class)
private fun LedgerFilterControls(
    period: LedgerPeriod,
    onPeriodChange: (LedgerPeriod) -> Unit,
    search: String,
    onSearchChange: (String) -> Unit,
    today: LocalDate,
    financialYearStart: String,
    customStart: String,
    onCustomStartChange: (String) -> Unit,
    customEnd: String,
    onCustomEndChange: (String) -> Unit,
) {
    Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        LedgerPeriod.entries.forEach { option ->
            FilterChip(selected = period == option, onClick = { onPeriodChange(option) }, label = { Text(option.label) })
        }
    }
    if (period == LedgerPeriod.CUSTOM_RANGE) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            DateRangeButton("From", customStart, onCustomStartChange, Modifier.weight(1f))
            DateRangeButton("To", customEnd, onCustomEndChange, Modifier.weight(1f))
        }
        val invalidOrder = runCatching { LocalDate.parse(customEnd).isBefore(LocalDate.parse(customStart)) }.getOrDefault(true)
        if (invalidOrder) Text("End date must be the same as or after the start date.", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
    }
    financialPeriodRange(period, today, financialYearStart, customStart, customEnd)?.let { range ->
        Text("${localize("Report range", LocalUiLanguage.current)}: ${range.first} – ${range.second}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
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
private fun DateRangeButton(label: String, value: String, onDateChange: (String) -> Unit, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    OutlinedButton(
        onClick = {
            val initial = runCatching { LocalDate.parse(value) }.getOrElse { LocalDate.now() }
            android.app.DatePickerDialog(
                context,
                { _, year, month, day -> onDateChange(LocalDate.of(year, month + 1, day).toString()) },
                initial.year,
                initial.monthValue - 1,
                initial.dayOfMonth,
            ).show()
        },
        modifier = modifier.heightIn(min = 48.dp),
    ) { Text("${localize(label, LocalUiLanguage.current)} · $value", maxLines = 1) }
}

@Composable
private fun SettingsScreen(
    settings: AppSettings,
    modifier: Modifier,
    onSave: (AppSettings) -> Unit,
    onRequestNotifications: () -> Unit,
    onBackup: () -> Unit,
    onRestore: () -> Unit,
) {
    val context = LocalContext.current
    var business by remember(settings) { mutableStateOf(settings.businessName) }
    var cutoff by remember(settings) { mutableStateOf(settings.businessDayCutoff) }
    var yearStart by remember(settings) { mutableStateOf(settings.financialYearStart) }
    var languageKey by remember(settings) { mutableStateOf(settings.languageKey) }
    var openingCash by remember(settings) { mutableStateOf(settings.openingCashBalancePaise?.let(Money::formatPaise).orEmpty()) }
    var openingCashDate by remember(settings) { mutableStateOf(settings.openingCashDate) }
    var validationError by remember(settings) { mutableStateOf<String?>(null) }
    Column(modifier.verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        ScreenIntro("Settings", "Make FleetBus yours", "Your records stay on this device.", MaterialTheme.colorScheme.primaryContainer)
        SettingsPanel("Business setup", "Set the language and date rules for your accounts.") {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Language / भाषा", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    if (languageKey == "en") Button(onClick = { languageKey = "en" }, modifier = Modifier.weight(1f)) { Text("English") }
                    else OutlinedButton(onClick = { languageKey = "en" }, modifier = Modifier.weight(1f)) { Text("English") }
                    if (languageKey == "hi") Button(onClick = { languageKey = "hi" }, modifier = Modifier.weight(1f)) { Text("हिंदी") }
                    else OutlinedButton(onClick = { languageKey = "hi" }, modifier = Modifier.weight(1f)) { Text("हिंदी") }
                }
                OutlinedTextField(business, { business = it }, label = { Text("Business name") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                OutlinedTextField(cutoff, { cutoff = it; validationError = null }, label = { Text("Business-day cut-off (HH:MM)") }, supportingText = { Text("Before this time, new financial records use the previous business date. Blank uses the calendar date.") }, modifier = Modifier.fillMaxWidth(), singleLine = true, isError = validationError == "Enter the cut-off as HH:MM, or leave it blank.")
                OutlinedTextField(yearStart, { yearStart = it; validationError = null }, label = { Text("Financial-year start (MM-DD)") }, supportingText = { Text("Year, quarter and half-year reports follow this start date. Blank uses January to December.") }, modifier = Modifier.fillMaxWidth(), singleLine = true, isError = validationError == "Enter the year start as MM-DD, or leave it blank.")
            }
        }
        SettingsPanel("Cashbook opening balance", "Set starting cash to help compare expected and counted amounts.") {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Enter cash on hand at the start of a business date. BusFleet adds recorded cash movements until the first count; each closeout then becomes the next checkpoint.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                OutlinedTextField(openingCash, { openingCash = it; validationError = null }, label = { Text("Opening cash (₹)") }, supportingText = { Text("Leave blank if you do not know the starting amount.") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                if (openingCash.isNotBlank()) {
                    OutlinedTextField(
                        value = openingCashDate,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Opening balance date") },
                        supportingText = { Text("Cash entries from this date onward are included.") },
                        trailingIcon = {
                            TextButton(onClick = {
                                val initial = runCatching { LocalDate.parse(openingCashDate) }.getOrNull() ?: currentBusinessDate(settings.businessDayCutoff)
                                android.app.DatePickerDialog(
                                    context,
                                    { _, year, month, day -> openingCashDate = LocalDate.of(year, month + 1, day).toString(); validationError = null },
                                    initial.year,
                                    initial.monthValue - 1,
                                    initial.dayOfMonth,
                                ).show()
                            }) { Text("Choose date") }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        isError = validationError == "Enter the opening balance date as YYYY-MM-DD.",
                    )
                }
                validationError?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
                Text("All entries stay on this device. Online sync is not active in this build.", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        SettingsPanel("Backup and alerts", "Save a copy of records and choose reminder notifications.") {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Restore only adds records not already on this phone.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                Button(onClick = onBackup, modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)) { Text("Save data backup") }
                OutlinedButton(onClick = onRestore, modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)) { Text("Restore from backup") }
                Text("Phone alerts are optional. Reminders still show in the app if alerts are off.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                OutlinedButton(onClick = onRequestNotifications, modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)) { Text("Turn on phone alerts") }
            }
        }
        Button(onClick = {
            validationError = when {
                cutoff.isNotBlank() && !isValidNotifyTime(cutoff.trim()) -> "Enter the cut-off as HH:MM, or leave it blank."
                yearStart.isNotBlank() && !isValidMonthDay(yearStart.trim()) -> "Enter the year start as MM-DD, or leave it blank."
                openingCash.isNotBlank() && Money.parseRupeesToPaise(openingCash) == null -> "Enter the opening cash amount using up to two decimal places."
                openingCash.isNotBlank() && (runCatching { LocalDate.parse(openingCashDate.trim()) }.getOrNull() == null) -> "Enter the opening balance date as YYYY-MM-DD."
                else -> null
            }
            if (validationError == null) onSave(AppSettings(
                businessName = business.trim().ifBlank { "BusFleet Pro" },
                businessDayCutoff = cutoff.trim(),
                financialYearStart = yearStart.trim(),
                languageKey = languageKey,
                openingCashBalancePaise = openingCash.takeIf(String::isNotBlank)?.let(Money::parseRupeesToPaise),
                openingCashDate = openingCashDate.trim().takeIf { openingCash.isNotBlank() }.orEmpty(),
            ))
        }, modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)) { Text("Save settings") }
    }
}

@Composable
private fun SettingsPanel(title: String, description: String, content: @Composable () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().animateContentSize(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp),
    ) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
            Text(description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            content()
        }
    }
}

@Composable
private fun EntryEditorDialog(
    module: FeatureModule,
    original: LocalEntry?,
    entries: List<LocalEntry>,
    businessDayCutoff: String,
    onDismiss: () -> Unit,
    onSave: (Map<String, String>, Long?) -> Unit,
    onDelete: (() -> Unit)?,
) {
    val initial = remember(module, original?.id) {
        module.fields.associate { spec ->
            val value = original?.fields?.get(spec.key)
                ?: if (spec.key == "date") currentBusinessDate(businessDayCutoff).toString()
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
    val context = LocalContext.current
    val hasAmount = module.financial || module == FeatureModule.FARES
    val possibleDuplicateFinancial = if (original == null && module in setOf(FeatureModule.INCOME, FeatureModule.EXPENSE)) {
        val parsed = Money.parseRupeesToPaise(amount)
        val signedAmount = parsed?.let { if (module == FeatureModule.EXPENSE) -it else it }
        val comparisonKeys = if (module == FeatureModule.INCOME) listOf("category", "date", "route", "origin", "destination", "passengerCount", "paymentMethod") else listOf("category", "date", "bus", "vendor", "paymentMethod")
        signedAmount != null && entries.any { saved ->
            saved.moduleKey == module.key && saved.amountPaise == signedAmount &&
                comparisonKeys.all { key -> saved.fields[key].orEmpty().trim().equals(values[key].orEmpty().trim(), ignoreCase = true) }
        }
    } else false
    val savedStops = entries.filter { it.moduleKey == FeatureModule.STOPS.key && !it.isArchived() }
        .mapNotNull { it.fields["name"]?.trim()?.takeIf(String::isNotEmpty) }.distinct()
    val savedRoutes = entries.filter { it.moduleKey == FeatureModule.ROUTES.key && !it.isArchived() }
        .mapNotNull { it.fields["name"]?.trim()?.takeIf(String::isNotEmpty) }.distinct()
    val activeRouteNames = entries.filter { it.moduleKey == FeatureModule.ROUTES.key && !it.isArchived() && it.fields["status"].orEmpty().ifBlank { "Active" } == "Active" }
        .mapNotNull { it.fields["name"]?.trim()?.takeIf(String::isNotEmpty) }.distinct()
    val savedBuses = entries.filter { it.moduleKey == FeatureModule.FLEET.key && !it.isArchived() }
        .mapNotNull { it.fields["registration"]?.trim()?.takeIf(String::isNotEmpty) }.distinct()
    val selectedFareRoute = entries.firstOrNull {
        module == FeatureModule.FARES && it.moduleKey == FeatureModule.ROUTES.key &&
            !it.isArchived() && it.fields["name"] == values["route"]
    }
    val fareRouteStops = selectedFareRoute?.let { route ->
        RouteStopOrder.parse(route.fields["stops"].orEmpty()).distinct().ifEmpty {
            listOf(route.fields["origin"].orEmpty(), route.fields["destination"].orEmpty())
                .map(String::trim).filter(String::isNotEmpty).distinct()
        }
    }.orEmpty()
    val fareStopChoices = fareRouteStops.ifEmpty { savedStops }
    val selectedIncomeRoute = entries.firstOrNull {
        module == FeatureModule.INCOME && values["category"] == "Route collection" &&
            it.moduleKey == FeatureModule.ROUTES.key && !it.isArchived() &&
            it.fields["name"] == values["route"] && it.fields["status"].orEmpty().ifBlank { "Active" } == "Active"
    }
    val incomeRouteStops = selectedIncomeRoute?.let { route ->
        RouteStopOrder.parse(route.fields["stops"].orEmpty()).distinct().ifEmpty {
            listOf(route.fields["origin"].orEmpty(), route.fields["destination"].orEmpty())
                .map(String::trim).filter(String::isNotEmpty).distinct()
        }
    }.orEmpty()
    val incomeFareDate = runCatching { LocalDate.parse(values["date"].orEmpty()) }.getOrNull()
    val applicableIncomeFare = if (module == FeatureModule.INCOME && values["category"] == "Route collection" && incomeFareDate != null) {
        entries.asSequence().filter { fare ->
            fare.moduleKey == FeatureModule.FARES.key && !fare.isArchived() && fare.amountPaise != null && fare.amountPaise > 0 &&
                fare.fields["route"] == values["route"] && fare.fields["origin"] == values["origin"] &&
                values["origin"].orEmpty() != values["destination"].orEmpty() &&
                fare.fields["destination"] == values["destination"] && fare.fields["category"].orEmpty().ifBlank { "Adult" } == "Adult"
        }.mapNotNull { fare ->
            val effective = fare.fields["effectiveDate"].orEmpty().let { raw ->
                if (raw.isBlank()) LocalDate.MIN else runCatching { LocalDate.parse(raw) }.getOrNull()
            } ?: return@mapNotNull null
            if (effective.isAfter(incomeFareDate)) null else effective to fare
        }.maxByOrNull { it.first }?.second
    } else null
    val estimatedIncomePaise = runCatching {
        val count = values["passengerCount"].orEmpty().toLongOrNull() ?: return@runCatching null
        if (count <= 0L) return@runCatching null
        Math.multiplyExact(requireNotNull(applicableIncomeFare?.amountPaise), count)
    }.getOrNull()

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(28.dp),
        title = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                ScreenIntro(
                    eyebrow = if (original == null) "Add information" else "Edit information",
                    title = if (original == null) "Add ${module.title.removeSuffix("s").lowercase()}" else if (module.financial) "Correct financial record" else "Edit ${module.title.removeSuffix("s").lowercase()}",
                    subtitle = "Fill in the details below, then save.",
                    color = when (module) {
                        FeatureModule.INCOME -> MaterialTheme.colorScheme.secondaryContainer
                        FeatureModule.EXPENSE -> MaterialTheme.colorScheme.errorContainer
                        FeatureModule.FARES -> MaterialTheme.colorScheme.tertiaryContainer
                        else -> MaterialTheme.colorScheme.primaryContainer
                    },
                )
            }
        },
        text = {
            Column(Modifier.heightIn(max = 520.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                module.fields.forEach { spec ->
                    val isRouteIncome = module == FeatureModule.INCOME && values["category"] == "Route collection"
                    if (module == FeatureModule.INCOME && spec.key in setOf("origin", "destination", "passengerCount") && !isRouteIncome) return@forEach
                    val linkedChoices = when {
                        module == FeatureModule.ROUTES && spec.key in setOf("origin", "destination") -> savedStops
                        module == FeatureModule.FARES && spec.key in setOf("origin", "destination") -> fareStopChoices
                        module == FeatureModule.FARES && spec.key == "route" -> savedRoutes
                        module == FeatureModule.INCOME && spec.key == "route" && values["category"] == "Route collection" -> activeRouteNames
                        module == FeatureModule.INCOME && spec.key in setOf("origin", "destination") && isRouteIncome -> incomeRouteStops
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
                            onSelect = { value ->
                                values = when {
                                    module == FeatureModule.FARES && spec.key == "route" -> values + mapOf("route" to value, "origin" to "", "destination" to "")
                                    module == FeatureModule.INCOME && spec.key == "route" -> values + mapOf("route" to value, "origin" to "", "destination" to "")
                                    else -> values + (spec.key to value)
                                }
                            },
                        )
                    } else if (spec.choices.isNotEmpty()) {
                        ChoiceField(
                            label = spec.label + if (spec.required) " *" else "",
                            selected = values[spec.key].orEmpty(),
                            choices = (spec.choices + values[spec.key].orEmpty()).filter(String::isNotBlank).distinct(),
                            onSelect = { value ->
                                values = if (module == FeatureModule.INCOME && spec.key == "category") {
                                    values + mapOf("category" to value, "route" to "", "origin" to "", "destination" to "", "passengerCount" to "1")
                                } else values + (spec.key to value)
                            },
                        )
                    } else if (spec.key in setOf("date", "effectiveDate")) {
                        val savedDate = values[spec.key].orEmpty()
                        OutlinedTextField(
                            value = savedDate,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text(spec.label + if (spec.required) " *" else "") },
                            supportingText = if (spec.key == "effectiveDate") ({ Text("Choose a date or leave it blank.") }) else null,
                            trailingIcon = {
                                TextButton(onClick = {
                                    val initialDate = runCatching { LocalDate.parse(savedDate) }.getOrNull() ?: currentBusinessDate(businessDayCutoff)
                                    android.app.DatePickerDialog(
                                        context,
                                        { _, year, month, day ->
                                            values = values + (spec.key to LocalDate.of(year, month + 1, day).toString())
                                        },
                                        initialDate.year,
                                        initialDate.monthValue - 1,
                                        initialDate.dayOfMonth,
                                    ).show()
                                }) { Text("Choose date") }
                            },
                            modifier = Modifier.fillMaxWidth(),
                        )
                        if (spec.key == "effectiveDate" && savedDate.isNotBlank()) {
                            TextButton(onClick = { values = values + (spec.key to "") }) { Text("Clear date") }
                        }
                    } else {
                        OutlinedTextField(
                            value = values[spec.key].orEmpty(),
                            onValueChange = { value -> values = values + (spec.key to value) },
                            label = { Text(spec.label + if (spec.required) " *" else "") },
                            modifier = Modifier.fillMaxWidth(),
                            minLines = if (spec.multiline) 2 else 1,
                            maxLines = if (spec.multiline) 4 else 1,
                            keyboardOptions = KeyboardOptions(keyboardType = when (spec.key) {
                                "capacity", "odometer", "passengerCount" -> KeyboardType.Number
                                "date", "effectiveDate" -> KeyboardType.Text
                                else -> KeyboardType.Text
                            }),
                        )
                    }
                }
                if (module == FeatureModule.INCOME && values["category"] == "Route collection") {
                    when {
                        estimatedIncomePaise != null -> Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer)) {
                            Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text("Adult fare estimate", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                                Text(formatRupees(estimatedIncomePaise), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                                TextButton(onClick = { amount = Money.formatPaise(estimatedIncomePaise) }) { Text("Use fare total") }
                            }
                        }
                        values["route"].orEmpty().isNotBlank() && values["origin"].orEmpty().isNotBlank() && values["destination"].orEmpty().isNotBlank() ->
                            Text("No active adult fare matches this route and stop pair on the selected date. Add a fare or enter the amount manually.", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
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
                if (possibleDuplicateFinancial) {
                    Text("A similar record already exists. Check its date and amount before saving this one.", color = MaterialTheme.colorScheme.tertiary, style = MaterialTheme.typography.bodySmall)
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
            Button(onClick = {
                val missing = module.fields.firstOrNull { it.required && values[it.key].orEmpty().isBlank() }
                val parsedAmount = if (hasAmount) Money.parseRupeesToPaise(amount) else null
                val invalidDate = module.fields.any { it.key in setOf("date", "effectiveDate") && values[it.key].orEmpty().isNotBlank() && !isIsoDate(values[it.key].orEmpty()) }
                val reminderTime = values["notifyTime"].orEmpty()
                val invalidReminderTime = module == FeatureModule.REMINDERS && reminderTime.isNotBlank() && !isValidNotifyTime(reminderTime)
                val badInteger = module.fields.firstOrNull { it.key in setOf("capacity", "odometer") && values[it.key].orEmpty().isNotBlank() && values[it.key].orEmpty().toLongOrNull() == null }
                val invalidPassengerCount = module == FeatureModule.INCOME && values["category"] == "Route collection" &&
                    values["passengerCount"].orEmpty().isNotBlank() && (values["passengerCount"].orEmpty().toLongOrNull()?.let { it > 0L } != true)
                val invalidCapacity = module == FeatureModule.FLEET && values["capacity"].orEmpty().toLongOrNull()?.let { it < 1L } == true
                val negativeOdometer = module == FeatureModule.FLEET && values["odometer"].orEmpty().toLongOrNull()?.let { it < 0L } == true
                val duplicateFare = module == FeatureModule.FARES && entries.any { saved ->
                    saved.moduleKey == FeatureModule.FARES.key && !saved.isArchived() && saved.id != original?.id &&
                        listOf("route", "origin", "destination", "category", "effectiveDate").all { key ->
                            saved.fields[key].orEmpty().trim() == values[key].orEmpty().trim()
                        }
                }
                val sameFareStop = module == FeatureModule.FARES && values["origin"].orEmpty().isNotBlank() &&
                    values["origin"].orEmpty().trim() == values["destination"].orEmpty().trim()
                val fareStopsOutsideRoute = module == FeatureModule.FARES && fareRouteStops.isNotEmpty() &&
                    (values["origin"].orEmpty() !in fareRouteStops || values["destination"].orEmpty() !in fareRouteStops)
                val fareRouteUnavailable = module == FeatureModule.FARES &&
                    (selectedFareRoute == null || fareRouteStops.size < 2)
                val routeStopsInOrder = if (module == FeatureModule.ROUTES) RouteStopOrder.parse(values["stops"].orEmpty()) else emptyList()
                val routeEndsMismatch = module == FeatureModule.ROUTES && routeStopsInOrder.isNotEmpty() &&
                    (routeStopsInOrder.firstOrNull() != values["origin"].orEmpty().trim() ||
                        routeStopsInOrder.lastOrNull() != values["destination"].orEmpty().trim())
                val duplicateBus = module == FeatureModule.FLEET && entries.any { saved ->
                    saved.moduleKey == FeatureModule.FLEET.key && !saved.isArchived() && saved.id != original?.id &&
                        saved.fields["registration"].orEmpty().trim().equals(values["registration"].orEmpty().trim(), ignoreCase = true)
                }
                val duplicateStop = module == FeatureModule.STOPS && entries.any { saved ->
                    saved.moduleKey == FeatureModule.STOPS.key && !saved.isArchived() && saved.id != original?.id &&
                        saved.fields["name"].orEmpty().trim().equals(values["name"].orEmpty().trim(), ignoreCase = true)
                }
                val invalidStopName = module == FeatureModule.STOPS && values["name"].orEmpty().contains(',')
                val duplicateRoute = module == FeatureModule.ROUTES && entries.any { saved ->
                    saved.moduleKey == FeatureModule.ROUTES.key && !saved.isArchived() && saved.id != original?.id &&
                        saved.fields["name"].orEmpty().trim().equals(values["name"].orEmpty().trim(), ignoreCase = true)
                }
                val originalRouteName = original?.takeIf { module == FeatureModule.ROUTES }?.fields?.get("name").orEmpty()
                val routeHasSavedHistory = module == FeatureModule.ROUTES && originalRouteName.isNotBlank() && entries.any { saved ->
                    (saved.moduleKey == FeatureModule.FARES.key || (saved.moduleKey == FeatureModule.INCOME.key && saved.fields["category"] == "Route collection")) &&
                        saved.fields["route"] == originalRouteName
                }
                val routeRenameBreaksHistory = routeHasSavedHistory &&
                    originalRouteName != values["name"].orEmpty().trim()
                val updatedRouteStops = routeStopsInOrder.ifEmpty {
                    listOf(values["origin"].orEmpty().trim(), values["destination"].orEmpty().trim()).filter(String::isNotBlank).distinct()
                }
                val routeStopChangeBreaksFares = module == FeatureModule.ROUTES && entries.any { fareRow ->
                    val referencesRoute = fareRow.fields["route"] == originalRouteName &&
                        (fareRow.moduleKey == FeatureModule.FARES.key || (fareRow.moduleKey == FeatureModule.INCOME.key && fareRow.fields["category"] == "Route collection"))
                    referencesRoute && !fareRow.isArchived() &&
                        (fareRow.fields["origin"].orEmpty() !in updatedRouteStops || fareRow.fields["destination"].orEmpty() !in updatedRouteStops)
                }
                error = when {
                    missing != null -> "${missing.label} is required."
                    hasAmount && parsedAmount == null -> "Enter a valid amount in rupees with no more than two decimals."
                    hasAmount && parsedAmount == 0L -> "Amount must be greater than zero."
                    invalidDate -> "Enter dates as YYYY-MM-DD."
                    invalidPassengerCount -> "Enter a passenger count greater than zero."
                    invalidCapacity -> "Capacity must be at least 1."
                    negativeOdometer -> "Odometer cannot be negative."
                    invalidReminderTime -> "Enter phone alert time as HH:MM, from 00:00 to 23:59."
                    duplicateFare -> "A fare for this route, journey, category, and start date already exists. Edit that record or choose a different start date."
                    sameFareStop -> "Origin and destination must be different stops."
                    fareRouteUnavailable -> "Choose a route with at least two stops first."
                    fareStopsOutsideRoute -> "Choose both stops from this route."
                    routeEndsMismatch -> "The first and last route stops must match the origin and destination."
                    duplicateBus -> "This bus number is already saved."
                    duplicateStop -> "This stop name is already saved."
                    invalidStopName -> "Stop names cannot include commas."
                    duplicateRoute -> "This route name is already saved."
                    routeRenameBreaksHistory -> "This route name is used by saved fares or route income. Keep it unchanged."
                    routeStopChangeBreaksFares -> "Saved fares or route income use stops outside this route. Update those records before changing its stops."
                    badInteger != null -> "${badInteger.label} must be a whole number."
                    original != null && module.financial && correctionReason.isBlank() -> "Enter a reason for this correction."
                    else -> null
                }
                if (error == null) onSave(
                    if (original != null && module.financial) values + ("correctionReason" to correctionReason.trim()) else values,
                    parsedAmount,
                )
            }, modifier = Modifier.heightIn(min = 52.dp)) { Text(if (possibleDuplicateFinancial) "Save anyway" else if (original == null) "Save" else if (module.financial) "Save correction" else "Save changes") }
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
        Text("Repeated stops are allowed for loop routes.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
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
        shape = RoundedCornerShape(28.dp),
        title = { Text("Reverse financial record?") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("${entryTitle(entry)} · ${formatRupeesSigned(entry.amountPaise ?: 0L)}. The original will be kept and an opposite entry added.")
                OutlinedTextField(reason, { reason = it }, label = { Text("Reason *") }, modifier = Modifier.fillMaxWidth(), minLines = 2)
                error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            }
        },
        confirmButton = { Button(onClick = { if (reason.isBlank()) error = "Enter a reason." else onConfirm(reason.trim()) }, modifier = Modifier.heightIn(min = 52.dp)) { Text("Add reversal") } },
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
    Card(
        modifier = Modifier.fillMaxWidth().animateContentSize(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 1.dp),
    ) {
        Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp), horizontalAlignment = Alignment.Start) {
            val heading = when {
                title.startsWith("No ") || title in setOf("Cashbook", "Financial records") -> title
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
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().heightIn(min = 74.dp).animateContentSize(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 1.dp),
    ) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 13.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(title, fontWeight = FontWeight.SemiBold)
                Text(detail, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Surface(shape = CircleShape, color = MaterialTheme.colorScheme.secondaryContainer) {
                Box(Modifier.size(34.dp), contentAlignment = Alignment.Center) {
                    Text("›", color = Teal, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun ScreenIntro(eyebrow: String, title: String, subtitle: String, color: Color) {
    Card(
        modifier = Modifier.fillMaxWidth().animateContentSize(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp),
    ) {
        val glyphTab = when (eyebrow) {
            "Fleet" -> MainTab.FLEET
            "Routes", "Stops" -> MainTab.ROUTES
            "Money", "Cashbook", "Income", "Expenses", "Records" -> MainTab.MONEY
            "Settings", "Reminders" -> MainTab.MORE
            else -> MainTab.OVERVIEW
        }
        Row(
            Modifier.fillMaxWidth()
                .background(
                    Brush.horizontalGradient(listOf(color, color.copy(alpha = 0.94f))),
                    RoundedCornerShape(20.dp),
                )
                .padding(horizontal = 18.dp, vertical = 17.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(eyebrow, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                Text(title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Surface(shape = CircleShape, color = MaterialTheme.colorScheme.surface.copy(alpha = 0.76f)) {
                Box(Modifier.size(48.dp), contentAlignment = Alignment.Center) {
                    TabGlyph(glyphTab, Teal)
                }
            }
        }
    }
}

@Composable
private fun SectionTitle(title: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(9.dp)) {
        Surface(shape = RoundedCornerShape(2.dp), color = Teal) { Box(Modifier.size(width = 16.dp, height = 3.dp)) }
        Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun PlaceholderScreen(title: String, modifier: Modifier) {
    Column(modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        ScreenIntro("FleetBus Pro", title, "This section is a placeholder in the current core build.", MaterialTheme.colorScheme.primaryContainer)
        Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
            Text("More tools will be available here later.", Modifier.fillMaxWidth().padding(18.dp), color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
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
private fun safeSubtractPaise(left: Long, right: Long): Long = try {
    Math.subtractExact(left, right)
} catch (_: ArithmeticException) {
    if (left >= 0 && right < 0) Long.MAX_VALUE else Long.MIN_VALUE
}
private fun isIsoDate(value: String): Boolean = try {
    LocalDate.parse(value)
    true
} catch (_: DateTimeParseException) {
    false
}

private fun isValidNotifyTime(value: String): Boolean = ReminderTime.isValidTime(value)

private fun isValidMonthDay(value: String): Boolean = runCatching { MonthDay.parse("--$value") }.isSuccess
