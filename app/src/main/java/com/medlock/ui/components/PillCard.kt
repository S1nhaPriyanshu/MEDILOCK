package com.medlock.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Medication
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.medlock.domain.model.Medicine
import com.medlock.ui.theme.MedlockNavy
import com.medlock.ui.theme.MedlockSlateGray
import com.medlock.ui.theme.MedlockTeal
import com.medlock.ui.theme.MedlockTheme
import com.medlock.ui.theme.MedlockWhite

/**
 * Accessible card presenting an assigned medication.
 * - Minimum 64dp touch target
 * - High visual distinction of physical compartment number
 * - High-contrast text and icons
 */
@Composable
fun PillCard(
    medicine: Medicine,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {}
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 84.dp)
            .clickable(onClick = onClick)
            .semantics {
                contentDescription = "Medicine ${medicine.medicineName}, dosage ${medicine.dosage}, located in box compartment ${medicine.compartmentNumber}"
            },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MedlockWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Pill / Medicine Icon in Teal Circle
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(MedlockTeal),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Medication,
                    contentDescription = null,
                    tint = MedlockWhite,
                    modifier = Modifier.size(32.dp)
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            // Medication details
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = medicine.medicineName,
                    style = MaterialTheme.typography.headlineSmall,
                    color = MedlockNavy
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Dose: ${medicine.dosage}",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MedlockSlateGray
                )
                if (medicine.instructions.isNotBlank()) {
                    Text(
                        text = medicine.instructions,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MedlockSlateGray
                    )
                }
            }

            // High-visibility compartment badge
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFFE0F2FE))
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Box #${medicine.compartmentNumber}",
                    style = MaterialTheme.typography.titleLarge,
                    color = Color(0xFF0369A1)
                )
            }
        }
    }
}

@Preview(name = "Pill Card Preview", showBackground = true)
@Composable
private fun PillCardPreview() {
    MedlockTheme {
        PillCard(
            medicine = Medicine(
                id = 1,
                medicineName = "Metformin",
                dosage = "500mg (1 Tablet)",
                compartmentNumber = 2,
                instructions = "Take after breakfast"
            )
        )
    }
}

