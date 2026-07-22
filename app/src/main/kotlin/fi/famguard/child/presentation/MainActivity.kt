package fi.famguard.child.presentation

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import fi.famguard.child.data.DeviceOwnerRepository
import fi.famguard.child.domain.DeviceOwnerStatus
import fi.famguard.child.presentation.theme.FamGuardChildTheme

class MainActivity : ComponentActivity() {

    private lateinit var deviceOwnerRepository: DeviceOwnerRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        deviceOwnerRepository = DeviceOwnerRepository(applicationContext)

        setContent {
            FamGuardChildTheme {
                var status by remember { mutableStateOf(deviceOwnerRepository.currentStatus()) }

                // Device Owner -provisiointi tapahtuu appin ulkopuolella (adb tai QR-koodi
                // asetusvelhon aikana), joten tila pitää lukea uudestaan aina kun näkymä
                // palautuu näkyviin — ilman koko Activityn recreate()-kutsua.
                val lifecycleOwner = LocalLifecycleOwner.current
                val latestRepository = rememberUpdatedState(deviceOwnerRepository)
                DisposableEffect(lifecycleOwner) {
                    val observer = LifecycleEventObserver { _, event ->
                        if (event == Lifecycle.Event.ON_RESUME) {
                            status = latestRepository.value.currentStatus()
                        }
                    }
                    lifecycleOwner.lifecycle.addObserver(observer)
                    onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
                }

                Scaffold { padding ->
                    DeviceOwnerScreen(
                        status = status,
                        adminComponentLabel = deviceOwnerRepository.adminComponentName().flattenToShortString(),
                        onRefresh = { status = deviceOwnerRepository.currentStatus() },
                        modifier = Modifier.padding(padding),
                    )
                }
            }
        }
    }
}

@Composable
private fun DeviceOwnerScreen(
    status: DeviceOwnerStatus,
    adminComponentLabel: String,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = "FamGuard Child",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
        )

        Spacer(modifier = Modifier.height(24.dp))

        StatusRow(label = "Device Admin", isActive = status.isAdminActive)
        StatusRow(label = "Device Owner", isActive = status.isDeviceOwner)

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = adminComponentLabel,
            style = MaterialTheme.typography.bodySmall,
            color = Color.Gray,
        )

        Spacer(modifier = Modifier.height(32.dp))

        Button(onClick = onRefresh) {
            Text("Päivitä tila")
        }
    }
}

@Composable
private fun StatusRow(label: String, isActive: Boolean) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(text = "$label: ", style = MaterialTheme.typography.bodyLarge)
        Text(
            text = if (isActive) "KYLLÄ" else "EI",
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Bold,
            color = if (isActive) Color(0xFF2E7D32) else Color(0xFFC62828),
        )
    }
}
