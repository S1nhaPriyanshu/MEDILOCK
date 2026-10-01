package com.medlock.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.*
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.medlock.ui.components.LargeButton
import com.medlock.ui.theme.*

/**
 * 2-Step Medication Setup Screen designed for elderly users and caregivers.
 * Implements Google Android Skills:
 * - 'system/edge-to-edge': imePadding() and consumeWindowInsets() to prevent soft keyboard overlap
 * - 'theming/styles': WCAG 2.2 AAA compliant buttons and high contrast form fields
 */
@Composable
fun MedicineSetupScreen(
    onSaveMedicine: (name: String, dosage: String, compartment: Int, time: String) -> Unit = { _, _, _, _ -> },
    onCancel: () -> Unit = {},
    contentPadding: PaddingValues = PaddingValues(0.dp)
) {
    var name by remember { mutableStateOf("") }
    var dosage by remember { mutableStateOf("") }
    var selectedCompartment by remember { mutableIntStateOf(1) }
    var selectedTime by remember { mutableStateOf("08:00") }
    var errorMsg by remember { mutableStateOf("") }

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
            text = "Add New Medication",
            style = MaterialTheme.typography.headlineMedium,
            color = MedlockNavy
        )

        Text(
            text = "Enter the medicine details and assign it to a pill box compartment.",
            style = MaterialTheme.typography.bodyLarge,
            color = MedlockSlateGray
        )

        // Step 1: Medicine Name
        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Medicine Name (e.g. Metformin)", style = MaterialTheme.typography.bodyLarge) },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            textStyle = MaterialTheme.typography.headlineSmall,
            shape = ComponentStyles.indicatorPillShape
        )

        // Step 2: Dosage
        OutlinedTextField(
            value = dosage,
            onValueChange = { dosage = it },
            label = { Text("Dosage (e.g. 500mg, 1 tablet)", style = MaterialTheme.typography.bodyLarge) },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            textStyle = MaterialTheme.typography.headlineSmall,
            shape = ComponentStyles.indicatorPillShape
        )

        // Step 3: Select Box Compartment (1 to 4)
        Text(
            text = "Select Pill Box Compartment:",
            style = MaterialTheme.typography.titleLarge,
            color = MedlockNavy
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            (1..4).forEach { comp ->
                val isSelected = selectedCompartment == comp
                Button(
                    onClick = { selectedCompartment = comp },
                    modifier = Modifier
                        .weight(1f)
                        .height(ComponentStyles.secondaryButtonHeight)
                        .semantics {
                            role = Role.RadioButton
                            selected = isSelected
                            contentDescription = "Assign to Pill Box Compartment $comp"
                        },
                    shape = ComponentStyles.buttonShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isSelected) MedlockTeal else MedlockWhite,
                        contentColor = if (isSelected) MedlockWhite else MedlockNavy
                    ),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp)
                ) {
                    Text(
                        text = "Box $comp",
                        style = MaterialTheme.typography.titleLarge
                    )
                }
            }
        }

        // Step 4: Dose Time
        Text(
            text = "Reminder Time of Day:",
            style = MaterialTheme.typography.titleLarge,
            color = MedlockNavy
        )

        val presetTimes = listOf(
            "Morning (8 AM)" to "08:00",
            "Noon (1 PM)" to "13:00",
            "Evening (6 PM)" to "18:00",
            "Night (9 PM)" to "21:00"
        )
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            presetTimes.chunked(2).forEach { rowSlots ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    rowSlots.forEach { (label, value) ->
                        val isSelected = selectedTime == value
                        Button(
                            onClick = { selectedTime = value },
                            modifier = Modifier
                                .weight(1f)
                                .height(ComponentStyles.secondaryButtonHeight)
                                .semantics {
                                    role = Role.RadioButton
                                    selected = isSelected
                                    contentDescription = "Schedule reminder for $label"
                                },
                            shape = ComponentStyles.buttonShape,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isSelected) MedlockTeal else MedlockWhite,
                                contentColor = if (isSelected) MedlockWhite else MedlockNavy
                            ),
                            elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp)
                        ) {
                            Text(text = label, style = MaterialTheme.typography.titleLarge)
                        }
                    }
                }
            }
        }

        if (errorMsg.isNotBlank()) {
            Text(
                text = errorMsg,
                style = MaterialTheme.typography.bodyLarge,
                color = Color.Red,
                modifier = Modifier.semantics {
                    liveRegion = LiveRegionMode.Polite
                }
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Save Button (72dp height)
        LargeButton(
            text = "SAVE MEDICATION",
            onClick = {
                if (name.isBlank() || dosage.isBlank()) {
                    errorMsg = "Please enter both medicine name and dosage."
                } else {
                    errorMsg = ""
                    onSaveMedicine(name.trim(), dosage.trim(), selectedCompartment, selectedTime)
                }
            },
            containerColor = MedlockTeal
        )
    }
}

@Preview(name = "Medicine Setup - Phone", showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun MedicineSetupScreenPreview() {
    MedlockTheme {
        MedicineSetupScreen()
    }
}

