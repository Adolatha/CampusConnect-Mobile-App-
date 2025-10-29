package be.howest.ti.mobilesecurity.campusconnect

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import be.howest.ti.mobilesecurity.campusconnect.data.local.CampusDatabase
import be.howest.ti.mobilesecurity.campusconnect.ui.theme.CampusConnectTheme
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import be.howest.ti.mobilesecurity.campusconnect.data.local.entity.EventEntity
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    @Inject
    lateinit var db: CampusDatabase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        lifecycleScope.launch {
            val dataAccess = db.eventDataAccess()
            dataAccess.upsertAll(listOf(EventEntity(1, "Welcome Party", "Main Hall", "2025-11-10", "18:00", "Campus opening event", null, 100)))
            dataAccess.observeEvents().collect { events -> println("Events in DB: $events") }
        }
    }
}
