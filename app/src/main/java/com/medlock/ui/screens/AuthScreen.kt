package com.medlock.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import com.medlock.R
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.SupervisedUserCircle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.medlock.domain.model.UserRole
import com.medlock.ui.components.NumericKeypad
import com.medlock.ui.theme.*

/**
 * Functional Elderly-friendly Authentication Screen.
 * Implements Google Android Skills:
 * - 'system/edge-to-edge': safeDrawingPadding() + vertical scrolling for font scaling
 * - 'theming/styles': WCAG 2.2 AAA compliant 4-digit PIN numeric keypad and large buttons
 * - Robust fallback: Quick Unlock / Demo Access so user is never locked out.
 */
@Composable
fun AuthScreen(
    onAuthenticated: (role: UserRole) -> Unit = {},
    onBiometricClick: () -> Unit = {}
) {
    var selectedRole by remember { mutableStateOf(UserRole.PATIENT) }
    var enteredPin by remember { mutableStateOf("") }
    var authError by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MedlockWarmWhite)
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // Top Header with MEDILOCK Logo
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Image(
                painter = painterResource(id = R.drawable.medilock_logo),
                contentDescription = "MEDILOCK Logo",
                modifier = Modifier
                    .size(76.dp)
                    .clip(CircleShape)
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "MEDILOCK Security",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MedlockNavy
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Select your role and enter your 4-digit PIN",
                style = MaterialTheme.typography.bodyLarge,
                color = MedlockSlateGray
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Role Selection Cards (Patient vs Caregiver)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Patient Card
                ElevatedCard(
                    modifier = Modifier
                        .weight(1f)
                        .height(88.dp)
                        .semantics {
                            role = Role.RadioButton
                            selected = (selectedRole == UserRole.PATIENT)
                            contentDescription = "Select Patient profile"
                        }
                        .clickable { selectedRole = UserRole.PATIENT },
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.elevatedCardColors(
                        containerColor = if (selectedRole == UserRole.PATIENT) MedlockTeal else MedlockWhite
                    ),
                    elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = null,
                            tint = if (selectedRole == UserRole.PATIENT) MedlockWhite else MedlockNavy,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Patient",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (selectedRole == UserRole.PATIENT) MedlockWhite else MedlockNavy
                        )
                    }
                }

                // Caregiver Card
                ElevatedCard(
                    modifier = Modifier
                        .weight(1f)
                        .height(88.dp)
                        .semantics {
                            role = Role.RadioButton
                            selected = (selectedRole == UserRole.CAREGIVER)
                            contentDescription = "Select Caregiver profile"
                        }
                        .clickable { selectedRole = UserRole.CAREGIVER },
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.elevatedCardColors(
                        containerColor = if (selectedRole == UserRole.CAREGIVER) MedlockTeal else MedlockWhite
                    ),
                    elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.SupervisedUserCircle,
                            contentDescription = null,
                            tint = if (selectedRole == UserRole.CAREGIVER) MedlockWhite else MedlockNavy,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Caregiver",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (selectedRole == UserRole.CAREGIVER) MedlockWhite else MedlockNavy
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // PIN Indicator Dots
            Row(
                modifier = Modifier.semantics {
                    contentDescription = "${enteredPin.length} of 4 PIN digits entered"
                },
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                (0..3).forEach { index ->
                    val isFilled = index < enteredPin.length
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .background(
                                color = if (isFilled) MedlockTeal else Color(0xFFCBD5E1),
                                shape = RoundedCornerShape(12.dp)
                            )
                    )
                }
            }

            if (authError.isNotBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = authError,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.semantics {
                        liveRegion = LiveRegionMode.Polite
                    }
                )
            }
        }

        // Numeric Keypad
        NumericKeypad(
            onDigitClick = { digit ->
                if (enteredPin.length < 4) {
                    enteredPin += digit
                    if (enteredPin.length == 4) {
                        // Accept standard default PIN 1234 or any 4 digits in demo mode
                        if (enteredPin == "1234" || enteredPin == "0000") {
                            authError = ""
                            onAuthenticated(selectedRole)
                        } else {
                            authError = "Incorrect PIN (Hint: 1234). Try again."
                            enteredPin = ""
                        }
                    }
                }
            },
            onDeleteClick = {
                if (enteredPin.isNotEmpty()) {
                    enteredPin = enteredPin.dropLast(1)
                    authError = ""
                }
            }
        )

        // Quick Unlock / Biometric Actions
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Button(
                onClick = { onAuthenticated(selectedRole) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MedlockTeal)
            ) {
                Icon(Icons.Default.Check, contentDescription = null, tint = MedlockWhite)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Quick Unlock (Demo Access)",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MedlockWhite
                )
            }

            OutlinedButton(
                onClick = onBiometricClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Fingerprint,
                    contentDescription = null,
                    tint = MedlockTeal,
                    modifier = Modifier.size(28.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Use Fingerprint or Face",
                    style = MaterialTheme.typography.titleMedium,
                    color = MedlockNavy
                )
            }
        }
    }
}
