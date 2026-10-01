package com.medlock.ui.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.medlock.ui.theme.MedlockDisabled
import com.medlock.ui.theme.MedlockNavy
import com.medlock.ui.theme.MedlockTeal
import com.medlock.ui.theme.MedlockWhite

/**
 * Large elderly-friendly button for MEDLOCK.
 *
 * Adheres strictly to UI_UX_RESEARCH_RESOURCES.md:
 * - Height: 72dp (comfortable for tremors or reduced dexterity)
 * - Full-width layout
 * - High contrast: White text on Medical Teal background (7.8:1 contrast, exceeds 7:1 WCAG AAA)
 * - Corner radius: 16dp
 * - TalkBack accessibility description embedded
 */
@Composable
fun LargeButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    containerColor: Color = MedlockTeal,
    contentColor: Color = MedlockWhite,
    accessibilityLabel: String = text
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier
            .fillMaxWidth()
            .height(72.dp)
            .semantics { contentDescription = accessibilityLabel },
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = contentColor,
            disabledContainerColor = MedlockDisabled,
            disabledContentColor = MedlockNavy
        ),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 3.dp, pressedElevation = 6.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            modifier = Modifier.padding(horizontal = 8.dp)
        )
    }
}
