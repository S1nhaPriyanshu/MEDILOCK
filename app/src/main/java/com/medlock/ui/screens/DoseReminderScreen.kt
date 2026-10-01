package com.medlock.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Medication
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.medlock.ui.components.LargeButton
import com.medlock.ui.theme.*

/**
 * High-priority Dose Reminder Screen.
 * Implements Google Android Skills:
 * - 'system/edge-to-edge': Insets consumption + vertical scroll for compact phones & font scaling
 * - 'theming/styles': WCAG 2.2 AAA certified 72dp acknowledgment button and clear pill cues
 */
@Composable
fun DoseReminderScreen(
    medicineName: String = "Lisinopril",
    dosage: String = "10mg (1 Tablet)",
    compartmentNumber: Int = 2,
    instructions: String = "Take with a full glass of water",
    onAcknowledgeDose: () -> Unit = {},
    onRemindLater: () -> Unit = {},
    contentPadding: PaddingValues = PaddingValues(0.dp)
) {
    var isAcknowledged by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MedlockWarmWhite)
            .padding(contentPadding)
            .consumeWindowInsets(contentPadding)
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        // Top Header
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(top = 16.dp)
        ) {
            Text(
                text = if (isAcknowledged) "DOSE RECORDED" else "TIME FOR MEDICATION",
                style = MaterialTheme.typography.titleLarge,
                color = if (isAcknowledged) MedlockGreenSuccess else MedlockTeal
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = if (isAcknowledged) "Great job taking your medicine!" else "Please take your prescribed dose now",
                style = MaterialTheme.typography.bodyLarge,
                color = MedlockSlateGray
            )
        }

        // Center Medicine Callout Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = ComponentStyles.cardShapeLarge,
            colors = CardDefaults.cardColors(containerColor = MedlockWhite),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Large Pill Icon or Green Success Check
                Box(
                    modifier = Modifier
                        .size(96.dp)
                        .clip(CircleShape)
                        .background(if (isAcknowledged) MedlockGreenSuccess else MedlockTeal),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isAcknowledged) Icons.Default.CheckCircle else Icons.Default.Medication,
                        contentDescription = null,
                        tint = MedlockWhite,
                        modifier = Modifier.size(56.dp)
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                Text(
                    text = medicineName,
                    style = MaterialTheme.typography.headlineMedium,
                    color = MedlockNavy
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = dosage,
                    style = MaterialTheme.typography.headlineSmall,
                    color = MedlockTeal
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Physical Compartment Indicator
                Surface(
                    shape = ComponentStyles.indicatorPillShape,
                    color = if (isAcknowledged) Color(0xFFDCFCE7) else Color(0xFFFEF3C7),
                    modifier = Modifier.semantics {
                        contentDescription = if (isAcknowledged) {
                            "Compartment $compartmentNumber verified"
                        } else {
                            "Attention: Compartment number $compartmentNumber is glowing on pill box"
                        }
                    }
                ) {
                    Text(
                        text = if (isAcknowledged) {
                            "Compartment $compartmentNumber Verified"
                        } else {
                            "★ Compartment #$compartmentNumber is Glowing ★"
                        },
                        style = MaterialTheme.typography.titleLarge,
                        color = if (isAcknowledged) MedlockGreenSuccess else Color(0xFFB45309),
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp)
                    )
                }

                if (instructions.isNotBlank()) {
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = instructions,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MedlockSlateGray
                    )
                }
            }
        }

        // Action Buttons at Bottom
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (!isAcknowledged) {
                LargeButton(
                    text = "I TOOK MY MEDICINE",
                    onClick = {
                        isAcknowledged = true
                        onAcknowledgeDose()
                    },
                    containerColor = MedlockTeal,
                    accessibilityLabel = "Confirm I took my medicine from compartment $compartmentNumber"
                )

                OutlinedButton(
                    onClick = onRemindLater,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(ComponentStyles.secondaryButtonHeight),
                    shape = ComponentStyles.buttonShape
                ) {
                    Text(
                        text = "Remind Me in 10 Minutes",
                        style = MaterialTheme.typography.titleLarge,
                        color = MedlockSlateGray
                    )
                }
            } else {
                LargeButton(
                    text = "DONE",
                    onClick = onAcknowledgeDose,
                    containerColor = MedlockGreenSuccess,
                    accessibilityLabel = "Done and close reminder"
                )
            }
        }
    }
}

@Preview(name = "Phone - Pending Dose Reminder", showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun DoseReminderScreenPendingPreview() {
    MedlockTheme {
        DoseReminderScreen(
            medicineName = "Lisinopril",
            dosage = "10mg (1 Tablet)",
            compartmentNumber = 2,
            instructions = "Take with a full glass of water"
        )
    }
}

@Preview(name = "Phone - Elderly Font Zoom 1.3x", showBackground = true, widthDp = 390, heightDp = 844, fontScale = 1.3f)
@Composable
private fun DoseReminderScreenZoomPreview() {
    MedlockTheme {
        DoseReminderScreen(
            medicineName = "Metformin",
            dosage = "500mg (2 Tablets)",
            compartmentNumber = 1
        )
    }
}

@Preview(name = "Tablet - Multi-pane Canvas", showBackground = true, widthDp = 800, heightDp = 600)
@Composable
private fun DoseReminderScreenTabletPreview() {
    MedlockTheme {
        DoseReminderScreen()
    }
}

