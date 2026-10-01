package com.medlock.ui.components

import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.medlock.ui.theme.MedlockNavy
import com.medlock.ui.theme.MedlockTheme
import com.medlock.ui.theme.MedlockWhite

/**
 * Large numeric keypad for elderly PIN entry.
 * Eliminates fiddly virtual keyboards; provides 64dp high tactile touch buttons.
 */
@Composable
fun NumericKeypad(
    onDigitClick: (String) -> Unit,
    onDeleteClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val digits = listOf(
        listOf("1", "2", "3"),
        listOf("4", "5", "6"),
        listOf("7", "8", "9"),
        listOf("", "0", "DEL")
    )

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        digits.forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                row.forEach { label ->
                    if (label.isEmpty()) {
                        Spacer(modifier = Modifier.weight(1f))
                    } else {
                        Button(
                            onClick = {
                                if (label == "DEL") onDeleteClick() else onDigitClick(label)
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(64.dp)
                                .semantics {
                                    contentDescription = if (label == "DEL") "Delete last digit" else "Digit $label"
                                },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (label == "DEL") Color(0xFFE2E8F0) else MedlockWhite,
                                contentColor = MedlockNavy
                            ),
                            elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp)
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.headlineMedium
                            )
                        }
                    }
                }
            }
        }
    }
}

@Preview(name = "Numeric Keypad Preview", showBackground = true)
@Composable
private fun NumericKeypadPreview() {
    MedlockTheme {
        NumericKeypad(
            onDigitClick = {},
            onDeleteClick = {}
        )
    }
}

