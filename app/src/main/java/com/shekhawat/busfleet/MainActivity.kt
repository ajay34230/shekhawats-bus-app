package com.shekhawat.busfleet

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.shekhawat.busfleet.data.BusFleetRepository
import com.shekhawat.busfleet.ui.BusFleetApp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val repository = BusFleetRepository(applicationContext)
        setContent { BusFleetApp(repository) }
    }
}
