package com.shekhawat.busfleet

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.shekhawat.busfleet.data.BusFleetRepository
import com.shekhawat.busfleet.ui.BusFleetApp

class MainActivity : ComponentActivity() {
    private var requestedScreen by mutableStateOf("overview")
    private var navigationSignal by mutableIntStateOf(0)
    private lateinit var repository: BusFleetRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        repository = BusFleetRepository(applicationContext)
        requestedScreen = destinationFrom(intent)
        setContent { BusFleetApp(repository, requestedScreen, navigationSignal) }
    }

    override fun onNewIntent(intent: android.content.Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        requestedScreen = destinationFrom(intent)
        navigationSignal += 1
    }

    private fun destinationFrom(intent: android.content.Intent): String =
        if (intent.getStringExtra(EXTRA_OPEN_SCREEN) == SCREEN_REMINDERS) SCREEN_REMINDERS else "overview"

    companion object {
        const val EXTRA_OPEN_SCREEN = "com.shekhawat.busfleet.OPEN_SCREEN"
        const val SCREEN_REMINDERS = "reminders"
    }
}
