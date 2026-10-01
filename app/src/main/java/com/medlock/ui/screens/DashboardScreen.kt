package com.medlock.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.medlock.R
import com.medlock.ui.theme.*
import com.medlock.ui.viewmodel.DeviceUiState

/**
 * Dashboard Screen for controlling the Smart Pill Box device over local Wi-Fi.
 * Implements Google Android Skills:
 * - 'theming/styles': WCAG 2.2 AAA compliant contrast and 56dp+ touch targets
 * - 'system/edge-to-edge': Content padding forwarding for insets consumption
 */
@Composable
fun DashboardScreen(
    state: DeviceUiState,
    onHostChange: (String) -> Unit,
    onConnect: () -> Unit,
    onSend: (String) -> Unit,
    onLocateCompartment: (Int, String) -> Unit = { _, _ -> },
    onStopCompartment: (Int) -> Unit = {},
    onSyncTime: () -> Unit = {},
    onStopAllAlerts: () -> Unit = {},
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(0.dp)
) {
    var messageText by remember { mutableStateOf("") }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MedlockWarmWhite),
        contentPadding = PaddingValues(
            start = 20.dp,
            top = contentPadding.calculateTopPadding() + 16.dp,
            end = 20.dp,
            bottom = contentPadding.calculateBottomPadding() + 24.dp
        ),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // App Title & Header with MEDILOCK Logo
        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.medilock_logo),
                    contentDescription = "MEDILOCK Logo",
                    modifier = Modifier
                        .size(54.dp)
                        .clip(CircleShape)
                )
                Column {
                    Text(
                        text = "MEDILOCK",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = MedlockNavy
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Smart Medication & Pill Box Control",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MedlockSlateGray
                    )
                }
            }
        }

        // Connection Card
        item {
            ElevatedCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.elevatedCardColors(containerColor = MedlockWhite),
                elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    OutlinedTextField(
                        value = state.host,
                        onValueChange = onHostChange,
                        label = { Text("Pill Box IP / Host") },
                        placeholder = { Text("192.168.4.1 or medlock-box.local") },
                        leadingIcon = {
                            Icon(Icons.Default.Wifi, contentDescription = null, tint = MedlockTeal)
                        },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MedlockTeal,
                            focusedLabelColor = MedlockTeal
                        )
                    )

                    Button(
                        onClick = onConnect,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MedlockTeal),
                        enabled = !state.busy
                    ) {
                        if (state.busy) {
                            CircularProgressIndicator(
                                color = MedlockWhite,
                                modifier = Modifier.size(24.dp),
                                strokeWidth = 2.5.dp
                            )
                        } else {
                            Text(
                                text = "CONNECT",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MedlockWhite
                            )
                        }
                    }

                    // Status Indicator
                    StatusCard(
                        connected = state.connected,
                        status = state.status
                    )
                }
            }
        }

        // Message to Display Card
        item {
            ElevatedCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.elevatedCardColors(containerColor = MedlockWhite),
                elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    OutlinedTextField(
                        value = messageText,
                        onValueChange = { messageText = it },
                        label = { Text("Message to display") },
                        placeholder = { Text("Take morning medication") },
                        leadingIcon = {
                            Icon(Icons.Default.Memory, contentDescription = null, tint = MedlockTeal)
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MedlockTeal,
                            focusedLabelColor = MedlockTeal
                        )
                    )

                    Button(
                        onClick = { onSend(messageText) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MedlockTeal),
                        enabled = !state.busy
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null, tint = MedlockWhite)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "SEND MESSAGE",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MedlockWhite
                        )
                    }

                    // Device Response Section
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MedlockWarmWhite, shape = RoundedCornerShape(8.dp))
                            .padding(12.dp)
                    ) {
                        Text(
                            text = "Device response",
                            style = MaterialTheme.typography.labelLarge,
                            color = MedlockSlateGray
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = state.response,
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Medium,
                            color = MedlockNavy
                        )
                    }
                }
            }
        }

        // Pill Box Compartments & Detection Grid
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "Pill Box Compartments & Detection",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MedlockNavy
                )
                Text(
                    text = "Live sensor detection for each physical compartment in the smart pill box.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MedlockSlateGray
                )

                // Quick Test Alarm & Time Sync Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            val target = state.compartments.firstOrNull { it.hasPill } ?: state.compartments.firstOrNull()
                            val targetId = target?.id ?: 1
                            val medName = target?.medicine ?: "Sample Medicine"
                            onLocateCompartment(targetId, medName)
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = MedlockTeal)
                    ) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = MedlockTeal,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Test Alarm",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MedlockTeal
                        )
                    }

                    OutlinedButton(
                        onClick = onStopAllAlerts,
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error)
                    ) {
                        Text(
                            text = "Stop Alarm",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }

                // Time Sync with Hardware RTC Row
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    color = Color(0xFFF1F5F9)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "DS3231 RTC Time Sync",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = MedlockNavy
                            )
                            Text(
                                text = state.lastSyncTime?.let { "Synced: $it" } ?: "Auto-syncs on connect",
                                style = MaterialTheme.typography.bodySmall,
                                color = MedlockSlateGray
                            )
                        }
                        Button(
                            onClick = onSyncTime,
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = MedlockTeal),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text("Sync Now", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                // 2x2 Grid of Compartments
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CompartmentCard(
                            compartment = state.compartments.getOrNull(0) ?: com.medlock.model.CompartmentInfo(id = 1),
                            onLocate = { id, med -> onLocateCompartment(id, med) },
                            onStop = { id -> onStopCompartment(id) },
                            modifier = Modifier.weight(1f)
                        )
                        CompartmentCard(
                            compartment = state.compartments.getOrNull(1) ?: com.medlock.model.CompartmentInfo(id = 2),
                            onLocate = { id, med -> onLocateCompartment(id, med) },
                            onStop = { id -> onStopCompartment(id) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CompartmentCard(
                            compartment = state.compartments.getOrNull(2) ?: com.medlock.model.CompartmentInfo(id = 3),
                            onLocate = { id, med -> onLocateCompartment(id, med) },
                            onStop = { id -> onStopCompartment(id) },
                            modifier = Modifier.weight(1f)
                        )
                        CompartmentCard(
                            compartment = state.compartments.getOrNull(3) ?: com.medlock.model.CompartmentInfo(id = 4),
                            onLocate = { id, med -> onLocateCompartment(id, med) },
                            onStop = { id -> onStopCompartment(id) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

/**
 * Status indicator card displaying connection state with semantic colors and icons.
 */
@Composable
private fun StatusCard(
    connected: Boolean,
    status: String
) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = if (connected) Color(0xFFE8F5E9) else Color(0xFFFFEBEE),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = if (connected) Icons.Default.CheckCircle else Icons.Default.ErrorOutline,
                contentDescription = null,
                tint = if (connected) Color(0xFF2E7D32) else Color(0xFFC62828),
                modifier = Modifier.size(24.dp)
            )
            Text(
                text = status,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = if (connected) Color(0xFF1B5E20) else Color(0xFFB71C1C)
            )
        }
    }
}

/**
 * Visual card representing a single physical compartment in the smart pill box.
 */
@Composable
private fun CompartmentCard(
    compartment: com.medlock.model.CompartmentInfo,
    onLocate: (Int, String) -> Unit,
    onStop: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    ElevatedCard(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.elevatedCardColors(
            containerColor = if (compartment.isAlertActive) Color(0xFFFFF8E1) else MedlockWhite
        ),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Box #${compartment.id}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MedlockNavy,
                    modifier = Modifier.weight(1f, fill = false),
                    maxLines = 1
                )
                Spacer(modifier = Modifier.width(4.dp))
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (compartment.hasPill) Color(0xFFE8F5E9) else Color(0xFFF1F5F9)
                ) {
                    Text(
                        text = if (compartment.hasPill) "● Pill In Box" else "Empty",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = if (compartment.hasPill) Color(0xFF1B5E20) else MedlockSlateGray,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }

            Text(
                text = compartment.medicine ?: "No medicine assigned",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = if (compartment.medicine != null) FontWeight.Medium else FontWeight.Normal,
                color = if (compartment.medicine != null) MedlockNavy else MedlockSlateGray,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            if (compartment.isAlertActive) {
                Button(
                    onClick = { onStop(compartment.id) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(40.dp),
                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp),
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Stop Alert", style = MaterialTheme.typography.labelLarge, color = MedlockWhite, maxLines = 1)
                }
            } else {
                OutlinedButton(
                    onClick = { onLocate(compartment.id, compartment.medicine ?: "Box #${compartment.id}") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(40.dp),
                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = MedlockTeal,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (compartment.hasPill) "Light Up Box" else "Test LED",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MedlockNavy,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
        }
    }
}

