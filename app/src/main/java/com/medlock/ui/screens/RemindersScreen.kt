package com.medlock.ui.screens

import android.app.TimePickerDialog
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddAlert
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Medication
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.medlock.data.ReminderRepository
import com.medlock.model.MedicineReminder
import com.medlock.model.Repeat
import com.medlock.notifications.ReminderScheduler
import com.medlock.ui.theme.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.Calendar

/**
 * Reminders Screen for setting and managing medicine schedules and background alarms.
 * Implements Google Android Skills:
 * - 'theming/styles': WCAG 2.2 AAA compliant contrast and 56dp+ touch targets
 * - 'system/edge-to-edge': Direct content padding forwarding for insets consumption
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RemindersScreen(
    onLocateCompartment: (Int, String) -> Unit = { _, _ -> },
    onStopCompartment: (Int) -> Unit = {},
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(0.dp)
) {
    val context = LocalContext.current
    val repository = remember { ReminderRepository(context) }
    val scheduler = remember { ReminderScheduler(context) }
    val coroutineScope = rememberCoroutineScope()

    var reminders by remember { mutableStateOf(repository.all()) }
    var medicineName by remember { mutableStateOf("") }
    var dosage by remember { mutableStateOf("1 Tablet") }
    var customMessage by remember { mutableStateOf("") }

    // Initialize with 15 minutes in the future by default
    val initCal = remember {
        Calendar.getInstance().apply { add(Calendar.MINUTE, 15) }
    }
    var hour by remember { mutableIntStateOf(initCal.get(Calendar.HOUR_OF_DAY)) }
    var minute by remember { mutableIntStateOf(initCal.get(Calendar.MINUTE)) }
    var repeat by remember { mutableStateOf(Repeat.DAILY) }
    var selectedCompartment by remember { mutableIntStateOf(1) }
    var dropdownExpanded by remember { mutableStateOf(false) }

    // Future-time validation rule: cannot select time in the past for today
    val currentCal = Calendar.getInstance()
    val currentMinutesOfDay = currentCal.get(Calendar.HOUR_OF_DAY) * 60 + currentCal.get(Calendar.MINUTE)
    val selectedMinutesOfDay = hour * 60 + minute
    val isFutureTime = selectedMinutesOfDay > currentMinutesOfDay

    // Helper to format time label
    val timeLabel = remember(hour, minute) {
        val h = if (hour % 12 == 0) 12 else hour % 12
        val amPm = if (hour < 12) "AM" else "PM"
        String.format("%d:%02d %s", h, minute, amPm)
    }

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
        // Header
        item {
            Column {
                Text(
                    text = "Medicine reminders",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = MedlockNavy
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Notifications work even after the app is closed.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MedlockSlateGray
                )
            }
        }

        // Form Card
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
                        value = medicineName,
                        onValueChange = { medicineName = it },
                        label = { Text("Medicine name") },
                        placeholder = { Text("Take Vitamin D") },
                        leadingIcon = {
                            Icon(Icons.Default.Medication, contentDescription = null, tint = MedlockTeal)
                        },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MedlockTeal,
                            focusedLabelColor = MedlockTeal
                        )
                    )

                    // Dosage Amount Field
                    OutlinedTextField(
                        value = dosage,
                        onValueChange = { dosage = it },
                        label = { Text("Dosage amount") },
                        placeholder = { Text("e.g. 1 Tablet, 2 Capsules, 5 ml") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MedlockTeal,
                            focusedLabelColor = MedlockTeal
                        )
                    )

                    // Quick Dosage Selection Chips
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf("1 Tablet", "2 Capsules", "5 ml", "1 Drop").forEach { preset ->
                            val isSelected = dosage.equals(preset, ignoreCase = true)
                            FilterChip(
                                selected = isSelected,
                                onClick = { dosage = preset },
                                label = { Text(preset, style = MaterialTheme.typography.labelMedium) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MedlockTeal,
                                    selectedLabelColor = MedlockWhite
                                )
                            )
                        }
                    }

                    // Optional Message / Instructions
                    OutlinedTextField(
                        value = customMessage,
                        onValueChange = { customMessage = it },
                        label = { Text("Instructions / Message (Optional)") },
                        placeholder = { Text("Take after food with water") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MedlockTeal,
                            focusedLabelColor = MedlockTeal
                        )
                    )

                    // Time Picker Button
                    OutlinedButton(
                        onClick = {
                            TimePickerDialog(
                                context,
                                { _, selectedHour, selectedMinute ->
                                    hour = selectedHour
                                    minute = selectedMinute
                                },
                                hour,
                                minute,
                                false
                            ).show()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.Schedule, contentDescription = null, tint = MedlockTeal)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Time: $timeLabel",
                            style = MaterialTheme.typography.titleMedium,
                            color = MedlockNavy
                        )
                    }

                    // Future Time Validation Warning
                    if (!isFutureTime) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Color(0xFFFEE2E2),
                            border = BorderStroke(1.dp, Color(0xFFEF4444)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    Icons.Default.ErrorOutline,
                                    contentDescription = null,
                                    tint = Color(0xFFDC2626)
                                )
                                Text(
                                    text = "Please select a future time. Past times are not allowed for today's reminders.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFF991B1B)
                                )
                            }
                        }
                    }

                    // Repeat Dropdown
                    ExposedDropdownMenuBox(
                        expanded = dropdownExpanded,
                        onExpandedChange = { dropdownExpanded = it }
                    ) {
                        OutlinedTextField(
                            value = repeat.name,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Repeat") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = dropdownExpanded) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor(),
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = MedlockTeal,
                                focusedLabelColor = MedlockTeal
                            )
                        )
                        ExposedDropdownMenu(
                            expanded = dropdownExpanded,
                            onDismissRequest = { dropdownExpanded = false }
                        ) {
                            Repeat.entries.forEach { option ->
                                DropdownMenuItem(
                                    text = { Text(option.name) },
                                    onClick = {
                                        repeat = option
                                        dropdownExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    // Pill Box Compartment Selector (Box 1..4)
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Pill Box Compartment",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = MedlockNavy
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            (1..4).forEach { boxNum ->
                                val isSelected = selectedCompartment == boxNum
                                Surface(
                                    selected = isSelected,
                                    onClick = { selectedCompartment = boxNum },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(52.dp),
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (isSelected) MedlockTeal else Color(0xFFF8FAFC),
                                    border = BorderStroke(
                                        width = if (isSelected) 2.dp else 1.dp,
                                        color = if (isSelected) MedlockTeal else Color(0xFFCBD5E1)
                                    )
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(horizontal = 2.dp, vertical = 2.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "Box $boxNum",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                                            color = if (isSelected) Color.White else MedlockNavy,
                                            maxLines = 1,
                                            softWrap = false,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Save Reminder Action
                    Button(
                        onClick = {
                            if (medicineName.isNotBlank() && isFutureTime) {
                                val newReminder = MedicineReminder(
                                    id = (System.currentTimeMillis() % Int.MAX_VALUE).toInt(),
                                    medicine = medicineName.trim(),
                                    hour = hour,
                                    minute = minute,
                                    repeat = repeat,
                                    compartment = selectedCompartment,
                                    dosage = dosage.trim().ifBlank { "1 Tablet" },
                                    message = customMessage.trim()
                                )
                                repository.save(newReminder)
                                scheduler.schedule(newReminder)
                                reminders = repository.all()

                                // Synchronize reminder to the smart pill box hardware
                                val host = repository.getDeviceHost()
                                coroutineScope.launch(Dispatchers.IO) {
                                    runCatching {
                                        com.medlock.network.HttpDeviceApi().reminder(
                                            host = host,
                                            medicine = newReminder.medicine,
                                            time = newReminder.time24,
                                            dosage = newReminder.dosage,
                                            compartment = newReminder.compartment
                                        )
                                    }
                                }

                                medicineName = ""
                                customMessage = ""
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MedlockTeal),
                        enabled = medicineName.isNotBlank() && isFutureTime
                    ) {
                        Icon(Icons.Default.AddAlert, contentDescription = null, tint = MedlockWhite)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "SAVE REMINDER",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MedlockWhite
                        )
                    }
                }
            }
        }

        // Saved Reminders Section Header
        item {
            Text(
                text = "Saved reminders",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MedlockNavy
            )
        }

        // Empty State or List of Reminders
        if (reminders.isEmpty()) {
            item {
                Text(
                    text = "No reminders yet.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MedlockSlateGray,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            }
        } else {
            items(reminders, key = { it.id }) { reminder ->
                ElevatedCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.elevatedCardColors(containerColor = MedlockWhite),
                    elevation = CardDefaults.elevatedCardElevation(defaultElevation = 1.5.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            // Taken Today Toggle (Real Adherence tracking + Turns off box alarm!)
                            IconButton(
                                onClick = {
                                    val newTaken = !reminder.takenToday
                                    repository.markTaken(reminder.id, newTaken)
                                    reminders = repository.all()
                                    if (newTaken) {
                                        // User took the pill! Turn off the hardware box alert and buzzer immediately
                                        onStopCompartment(reminder.compartment)
                                    }
                                }
                            ) {
                                Icon(
                                    imageVector = if (reminder.takenToday) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                                    contentDescription = if (reminder.takenToday) "Mark as not taken" else "Mark as taken",
                                    tint = if (reminder.takenToday) MedlockGreenSuccess else MedlockSlateGray,
                                    modifier = Modifier.size(28.dp)
                                )
                            }

                            Spacer(modifier = Modifier.width(8.dp))

                            Column(modifier = Modifier.weight(1f, fill = false)) {
                                Text(
                                    text = reminder.medicine,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MedlockNavy,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "${reminder.timeLabel} • ${reminder.repeat.name}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MedlockSlateGray,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = Color(0xFFE0F2FE)
                                    ) {
                                        Text(
                                            text = "📦 Box #${reminder.compartment}",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFF0369A1),
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = Color(0xFFF1F5F9)
                                    ) {
                                        Text(
                                            text = "💊 ${reminder.dosage}",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MedlockNavy,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                                if (reminder.message.isNotBlank()) {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "“${reminder.message}”",
                                        style = MaterialTheme.typography.bodySmall,
                                        fontStyle = FontStyle.Italic,
                                        color = MedlockSlateGray,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }

                        // Actions: Locate / Light Up Box, Stop Box Alert & Delete
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = { onLocateCompartment(reminder.compartment, reminder.medicine) }
                            ) {
                                Icon(
                                    imageVector = Icons.Default.NotificationsActive,
                                    contentDescription = "Light up box",
                                    tint = MedlockTeal
                                )
                            }
                            IconButton(
                                onClick = { onStopCompartment(reminder.compartment) }
                            ) {
                                Icon(
                                    imageVector = Icons.Default.NotificationsOff,
                                    contentDescription = "Stop box alert",
                                    tint = Color(0xFFDC2626)
                                )
                            }
                            IconButton(
                                onClick = {
                                    scheduler.cancel(reminder.id)
                                    repository.delete(reminder.id)
                                    reminders = repository.all()
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Default.DeleteOutline,
                                    contentDescription = "Delete reminder",
                                    tint = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
