package com.medlock.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.*
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.medlock.domain.model.AdherenceLog
import com.medlock.domain.model.DoseStatus
import com.medlock.ui.components.LargeButton
import com.medlock.ui.theme.*

/**
 * Caregiver Dashboard Screen.
 * Implements Google Android Skills:
 * - 'system/edge-to-edge': Passes insets directly into list contentPadding + consumeWindowInsets
 * - 'jetpack-compose/adaptive': Adapts to multi-pane grid layout on tablets/foldables (>= 600dp)
 * - 'theming/styles': WCAG 2.2 AAA certified high contrast colors & accessible touch targets
 */
@Composable
fun CaregiverDashboardScreen(
    patientName: String = "Grandpa John",
    recentLogs: List<AdherenceLog> = listOf(
        AdherenceLog(1, 1, "Lisinopril", "10mg", 1, System.currentTimeMillis() - 3600000, status = DoseStatus.TAKEN),
        AdherenceLog(2, 2, "Metformin", "500mg", 2, System.currentTimeMillis() - 7200000, status = DoseStatus.MISSED)
    ),
    onTriggerRemoteReminder: () -> Unit = {},
    onCallPatient: () -> Unit = {},
    contentPadding: PaddingValues = PaddingValues(0.dp)
) {
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(MedlockWarmWhite)
    ) {
        val isWideScreen = maxWidth >= 600.dp

        if (isWideScreen) {
            // Adaptive Grid for Tablets & Foldables
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 300.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .consumeWindowInsets(contentPadding),
                contentPadding = PaddingValues(
                    start = 24.dp,
                    top = contentPadding.calculateTopPadding() + 20.dp,
                    end = 24.dp,
                    bottom = contentPadding.calculateBottomPadding() + 24.dp
                ),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    CaregiverHeader(patientName)
                }

                item(span = { GridItemSpan(maxLineSpan) }) {
                    ConnectionStatusCard(patientName, onTriggerRemoteReminder, onCallPatient)
                }

                item(span = { GridItemSpan(maxLineSpan) }) {
                    Text(
                        text = "Live Adherence Feed",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MedlockNavy,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }

                items(recentLogs) { log ->
                    LogCard(log)
                }
            }
        } else {
            // Single-Column for Phones with edge-to-edge contentPadding
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .consumeWindowInsets(contentPadding),
                contentPadding = PaddingValues(
                    start = 20.dp,
                    top = contentPadding.calculateTopPadding() + 16.dp,
                    end = 20.dp,
                    bottom = contentPadding.calculateBottomPadding() + 20.dp
                ),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    CaregiverHeader(patientName)
                }

                item {
                    ConnectionStatusCard(patientName, onTriggerRemoteReminder, onCallPatient)
                }

                item {
                    Text(
                        text = "Live Adherence Feed",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MedlockNavy,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }

                items(recentLogs) { log ->
                    LogCard(log)
                }
            }
        }
    }
}

@Composable
private fun CaregiverHeader(patientName: String) {
    Column {
        Text(
            text = "Caregiver Monitoring Hub",
            style = MaterialTheme.typography.headlineMedium,
            color = MedlockNavy
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Monitoring patient: $patientName",
            style = MaterialTheme.typography.bodyLarge,
            color = MedlockSlateGray
        )
    }
}

@Composable
private fun ConnectionStatusCard(
    patientName: String,
    onTriggerRemoteReminder: () -> Unit,
    onCallPatient: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = ComponentStyles.cardShape,
        colors = CardDefaults.cardColors(containerColor = MedlockWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = ComponentStyles.cardElevation)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Box Connection",
                    style = MaterialTheme.typography.titleLarge,
                    color = MedlockNavy
                )
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFFDCFCE7),
                    modifier = Modifier.semantics {
                        contentDescription = "IoT Box Connection Status: Online via ESP8266 Wi-Fi"
                    }
                ) {
                    Text(
                        text = "● IoT Online (ESP8266)",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MedlockGreenSuccess,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            LargeButton(
                text = "TRIGGER BOX REMINDER NOW",
                onClick = onTriggerRemoteReminder,
                containerColor = MedlockTeal,
                accessibilityLabel = "Trigger box reminder alert on patient hardware box now"
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedButton(
                onClick = onCallPatient,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(ComponentStyles.secondaryButtonHeight),
                shape = ComponentStyles.buttonShape
            ) {
                Icon(Icons.Default.Phone, contentDescription = null, tint = MedlockTeal)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Call $patientName",
                    style = MaterialTheme.typography.titleLarge,
                    color = MedlockNavy
                )
            }
        }
    }
}

@Composable
private fun LogCard(log: AdherenceLog) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .semantics(mergeDescendants = true) {
                contentDescription = "${log.medicineName}, dosage ${log.dosage}, box compartment ${log.compartment}, status: ${log.statusLabel}"
            },
        shape = ComponentStyles.cardShapeSmall,
        colors = CardDefaults.cardColors(containerColor = MedlockWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = log.medicineName,
                    style = MaterialTheme.typography.titleLarge,
                    color = MedlockNavy
                )
                Text(
                    text = "${log.dosage} · Box Compartment ${log.compartment}",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MedlockSlateGray
                )
            }

            Surface(
                shape = RoundedCornerShape(10.dp),
                color = if (log.isTaken) Color(0xFFDCFCE7) else Color(0xFFFEF3C7)
            ) {
                Text(
                    text = log.statusLabel,
                    style = MaterialTheme.typography.titleLarge,
                    color = if (log.isTaken) MedlockGreenSuccess else MedlockAmberWarning,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
        }
    }
}

@Preview(name = "Caregiver Hub - Phone", showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun CaregiverDashboardScreenPhonePreview() {
    MedlockTheme {
        CaregiverDashboardScreen()
    }
}

@Preview(name = "Caregiver Hub - Tablet Grid", showBackground = true, widthDp = 840, heightDp = 700)
@Composable
private fun CaregiverDashboardScreenTabletPreview() {
    MedlockTheme {
        CaregiverDashboardScreen()
    }
}

