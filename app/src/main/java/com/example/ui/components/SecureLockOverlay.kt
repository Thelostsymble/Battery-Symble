package com.example.ui.components

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Backspace
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*

@Composable
fun SecureLockOverlay(
    isLocked: Boolean,
    isSetupRequired: Boolean,
    currentSavedCode: String?,
    onUnlockSuccess: () -> Unit,
    onSaveNewCode: (String) -> Unit
) {
    if (!isLocked && !isSetupRequired) return

    var pinText by remember { mutableStateOf("") }
    var errorText by remember { mutableStateOf("") }
    var isBiometricVerifying by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(OledBlack)
            .padding(24.dp)
            .testTag("secure_lock_overlay"),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(
                imageVector = Icons.Default.Lock,
                contentDescription = "Lock Secure",
                tint = NeonGreen,
                modifier = Modifier
                    .size(64.dp)
                    .padding(bottom = 16.dp)
            )

            Text(
                text = if (isSetupRequired) "Configure Access Code" else "Secure Lock Active",
                color = Color.White,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )

            Text(
                text = if (isSetupRequired) {
                    "Set a 4-digit PIN to secure your diagnostic metrics & health data."
                } else {
                    "Enter your 4-digit PIN or verify biometrics to unlock diagnostics."
                },
                color = Color.LightGray,
                fontSize = 14.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )

            // Pin indicators
            Row(
                modifier = Modifier.padding(vertical = 24.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                for (i in 0..3) {
                    val isActive = i < pinText.length
                    Box(
                        modifier = Modifier
                            .size(16.dp)
                            .clip(CircleShape)
                            .background(if (isActive) NeonGreen else CardGray)
                    )
                }
            }

            if (errorText.isNotEmpty()) {
                Text(
                    text = errorText,
                    color = MaterialTheme.colorScheme.error,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.padding(bottom = 16.dp)
                )
            }

            // Keypad Grid
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                val keys = listOf(
                    listOf("1", "2", "3"),
                    listOf("4", "5", "6"),
                    listOf("7", "8", "9"),
                    listOf("Bio", "0", "Del")
                )

                for (row in keys) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        for (key in row) {
                            if (key == "Bio" && isSetupRequired) {
                                // Empty space on setup screen
                                Box(modifier = Modifier.size(64.dp))
                                continue
                            }

                            Box(
                                modifier = Modifier
                                    .size(64.dp)
                                    .clip(CircleShape)
                                    .background(CardGray)
                                    .clickable {
                                        errorText = ""
                                        when (key) {
                                            "Del" -> {
                                                if (pinText.isNotEmpty()) {
                                                    pinText = pinText.dropLast(1)
                                                }
                                            }
                                            "Bio" -> {
                                                // Trigger simulated biometric scan
                                                isBiometricVerifying = true
                                            }
                                            else -> {
                                                if (pinText.length < 4) {
                                                    pinText += key
                                                    if (pinText.length == 4) {
                                                        if (isSetupRequired) {
                                                            onSaveNewCode(pinText)
                                                            pinText = ""
                                                        } else {
                                                            if (pinText == currentSavedCode) {
                                                                onUnlockSuccess()
                                                            } else {
                                                                errorText = "Invalid PIN code. Try again."
                                                                pinText = ""
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                    .testTag("keypad_$key"),
                                contentAlignment = Alignment.Center
                            ) {
                                when (key) {
                                    "Del" -> Icon(Icons.Default.Backspace, "Delete", tint = Color.White)
                                    "Bio" -> Icon(Icons.Default.Fingerprint, "Biometric", tint = CyberCyan, modifier = Modifier.size(32.dp))
                                    else -> Text(key, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Biometric scanner sheet simulation
    if (isBiometricVerifying) {
        AlertDialog(
            onDismissRequest = { isBiometricVerifying = false },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { isBiometricVerifying = false }) {
                    Text("Cancel", color = DangerRed)
                }
            },
            title = {
                Text(
                    "Simulating Biometric Verification",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
            },
            text = {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Fingerprint,
                        contentDescription = "Scan Fingerprint",
                        tint = CyberCyan,
                        modifier = Modifier.size(72.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        "Touch the fingerprint sensor to verify biometric security profile.",
                        color = Color.LightGray,
                        fontSize = 14.sp,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(24.dp))
                    Button(
                        onClick = {
                            isBiometricVerifying = false
                            onUnlockSuccess()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = NeonGreen),
                        shape = RoundedCornerShape(24.dp)
                    ) {
                        Text("Simulate Successful Scan", color = OledBlack, fontWeight = FontWeight.Bold)
                    }
                }
            },
            containerColor = CardGray,
            shape = RoundedCornerShape(28.dp)
        )
    }
}
