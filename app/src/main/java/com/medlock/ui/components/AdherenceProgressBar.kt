package com.medlock.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.medlock.ui.theme.MedlockAmberWarning
import com.medlock.ui.theme.MedlockGreenSuccess
import com.medlock.ui.theme.MedlockNavy
import com.medlock.ui.theme.MedlockTheme

/**
 * Visual progress bar showing adherence ratio with high-contrast colors and large fonts.
 */
@Composable
fun AdherenceProgressBar(
    takenCount: Int,
    totalScheduled: Int,
    modifier: Modifier = Modifier
) {
    val percentage = if (totalScheduled == 0) 100 else ((takenCount.toDouble() / totalScheduled) * 100).toInt()
    val progressFraction = if (totalScheduled == 0) 1f else (takenCount.toFloat() / totalScheduled).coerceIn(0f, 1f)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .semantics(mergeDescendants = true) {
                contentDescription = "Overall weekly adherence: $percentage percent. $takenCount out of $totalScheduled doses taken."
            }
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            Text(
                text = "$percentage%",
                style = MaterialTheme.typography.displayLarge,
                color = if (percentage >= 80) MedlockGreenSuccess else MedlockAmberWarning
            )
            Text(
                text = "$takenCount of $totalScheduled doses",
                style = MaterialTheme.typography.headlineSmall,
                color = MedlockNavy
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Dual progress bar track
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(20.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(Color(0xFFE2E8F0))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(fraction = progressFraction)
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (percentage >= 80) MedlockGreenSuccess else MedlockAmberWarning)
            )
        }
    }
}

@Preview(name = "Adherence Progress Bar Preview", showBackground = true)
@Composable
private fun AdherenceProgressBarPreview() {
    MedlockTheme {
        AdherenceProgressBar(
            takenCount = 13,
            totalScheduled = 14
        )
    }
}

