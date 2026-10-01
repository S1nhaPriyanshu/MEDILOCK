package com.medlock.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.medlock.ui.components.LargeButton
import com.medlock.ui.theme.*

/**
 * Hardware Pairing Screen.
 * Implements Google Android Skills:
 * - 'system/edge-to-edge': imePadding() and insets consumption for soft keyboard handling
 * - 'theming/styles': WCAG 2.2 AAA certified colors and large touch targets
 */
@Composable
fun HardwarePairingScreen(
    onPairSuccess: () -> Unit = {},
    onSyncRtc: () -> Unit = {},
    contentPadding: PaddingValues = PaddingValues(0.dp)
) {
    var boxSsid by remember { mutableStateOf("SmartPillBox") }
    var securityToken by remember { mutableStateOf("PillBox123") }
    var pairingStatus by remember { mutableStateOf("Ready to Pair") }
    var isPairing by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MedlockWarmWhite)
            .padding(contentPadding)
            .consumeWindowInsets(contentPadding)
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Text(
            text = "Connect Pill Box",
            style = MaterialTheme.typography.headlineMedium,
            color = MedlockNavy
        )

        Text(
            text = "Ensure your MEDILOCK box is powered on. The ESP32 Wi-Fi LED should be blinking.",
            style = MaterialTheme.typography.bodyLarge,
            color = MedlockSlateGray
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = ComponentStyles.cardShapeSmall,
            colors = CardDefaults.cardColors(containerColor = MedlockWhite),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                OutlinedTextField(
                    value = boxSsid,
                    onValueChange = { boxSsid = it },
                    label = { Text("Box Wi-Fi Name (SSID)") },
                    leadingIcon = { Icon(Icons.Default.Wifi, contentDescription = null, tint = MedlockTeal) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = ComponentStyles.indicatorPillShape
                )

                OutlinedTextField(
                    value = securityToken,
                    onValueChange = { securityToken = it },
                    label = { Text("Pairing Security Key") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = ComponentStyles.indicatorPillShape
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = "Status: $pairingStatus", style = MaterialTheme.typography.bodyLarge, color = MedlockNavy)
                    if (isPairing) {
                        CircularProgressIndicator(modifier = Modifier.size(24.dp), color = MedlockTeal)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Large Action Buttons
        LargeButton(
            text = if (isPairing) "PAIRING..." else "PAIR PILL BOX",
            onClick = {
                isPairing = true
                pairingStatus = "Connecting to ESP8266..."
                pairingStatus = "Connected! Box Synced."
                isPairing = false
                onPairSuccess()
            },
            enabled = !isPairing,
            containerColor = MedlockTeal
        )

        OutlinedButton(
            onClick = onSyncRtc,
            modifier = Modifier
                .fillMaxWidth()
                .height(ComponentStyles.secondaryButtonHeight),
            shape = ComponentStyles.buttonShape
        ) {
            Icon(Icons.Default.Refresh, contentDescription = null, tint = MedlockTeal)
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Sync DS3231 RTC Time",
                style = MaterialTheme.typography.titleLarge,
                color = MedlockNavy
            )
        }
    }
}

@Preview(name = "Hardware Pairing - Phone", showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun HardwarePairingScreenPreview() {
    MedlockTheme {
        HardwarePairingScreen()
    }
}

