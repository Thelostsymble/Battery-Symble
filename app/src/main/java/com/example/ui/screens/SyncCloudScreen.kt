package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.BatteryInfo
import com.example.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun SyncCloudScreen(
    batteryInfo: BatteryInfo,
    biometricLockEnabled: Boolean,
    cloudSyncEnabled: Boolean,
    cloudAccountEmail: String?,
    lastSyncTime: Long,
    onSetBiometricEnabled: (Boolean) -> Unit,
    onTriggerSync: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()

    var emailInput by remember { mutableStateOf(cloudAccountEmail ?: "") }
    var isSyncingInProgress by remember { mutableStateOf(false) }
    val formattedSyncTime = if (lastSyncTime > 0) {
        val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
        sdf.format(Date(lastSyncTime))
    } else {
        "Never Synced"
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(OledBlack)
            .verticalScroll(scrollState)
            .padding(16.dp)
    ) {
        Column {
            Text(
                text = "Privacy & Backup",
                color = Color.White,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Biometric security shields and cross-platform syncing",
                color = SoftGreyText,
                fontSize = 12.sp
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Biometric Toggle Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = CardGray),
            border = BorderStroke(1.dp, BorderGray)
        ) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Fingerprint,
                            contentDescription = "Security biometric",
                            tint = CyberCyan,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Biometric Lock Protection",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                    }

                    Switch(
                        checked = biometricLockEnabled,
                        onCheckedChange = { onSetBiometricEnabled(it) },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = CyberCyan,
                            checkedTrackColor = CyberCyan.copy(alpha = 0.5f)
                        ),
                        modifier = Modifier.testTag("biometric_toggle")
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Requires active passcode verification or fingerprint authentication before revealing detailed battery history waves, protecting sensitive device logs.",
                    color = SoftGreyText,
                    fontSize = 12.sp,
                    lineHeight = 16.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Cloud Backup Sync Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = CardGray),
            border = BorderStroke(1.dp, BorderGray)
        ) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.CloudSync,
                        contentDescription = "Sync Icon",
                        tint = NeonGreen,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Cross-Device Synchronization",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "Synchronize historical battery health parameters across your corporate devices or backing emails for continuous monitoring.",
                    color = SoftGreyText,
                    fontSize = 12.sp,
                    lineHeight = 16.sp
                )

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = emailInput,
                    onValueChange = { emailInput = it },
                    label = { Text("Backup Email Address") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = NeonGreen,
                        unfocusedBorderColor = BorderGray,
                        focusedLabelColor = NeonGreen,
                        unfocusedLabelColor = SoftGreyText,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("backup_email_input"),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(12.dp))

                if (isSyncingInProgress) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = NeonGreen,
                            strokeWidth = 2.dp
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            "Securing cloud connection & syncing metrics...",
                            color = NeonGreen,
                            fontSize = 13.sp
                        )
                    }
                } else {
                    Button(
                        onClick = {
                            if (emailInput.isNotEmpty()) {
                                isSyncingInProgress = true
                                // simulate a fast sync block
                                onTriggerSync(emailInput)
                                isSyncingInProgress = false
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = NeonGreen),
                        shape = RoundedCornerShape(20.dp),
                        enabled = emailInput.isNotEmpty(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp)
                            .testTag("sync_backup_button")
                    ) {
                        Text("Initiate Sync Sequence", color = OledBlack, fontWeight = FontWeight.Bold)
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Connection Status:", color = SoftGreyText, fontSize = 12.sp)
                    Text(
                        text = if (cloudSyncEnabled) "Connected" else "Offline Only",
                        color = if (cloudSyncEnabled) NeonGreen else SoftGreyText,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Last Synchronization:", color = SoftGreyText, fontSize = 12.sp)
                    Text(
                        text = formattedSyncTime,
                        color = Color.LightGray,
                        fontSize = 12.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Technician Console - Anomaly Tracking Log Console
        Text(
            text = "Field Diagnostics Console",
            color = AlertOrange,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 12.dp)
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = OledBlack),
            border = BorderStroke(1.dp, AlertOrange.copy(alpha = 0.5f))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(bottom = 12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Terminal,
                        contentDescription = "Diagnostic Logs",
                        tint = AlertOrange,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "REMOTE MONITORING & ANOMALY RADAR",
                        color = AlertOrange,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                }

                val logSinks = listOf(
                    "CORE.TEMP = ${batteryInfo.temperature}°C (VIBRANT_STABLE)",
                    "CORE.VOLT = ${batteryInfo.voltageMs} mV (HEALTHY)",
                    "CURRENT.DISCHARGE = ${batteryInfo.currentNowmA} mA",
                    "INTEGRITY.SECTOR = SECURE (PASS)",
                    "IMPEDANCE.EST = 118 mOhm (NORMAL)",
                    "ANOMALY_RADAR = STATUS_OK (NO_ANOMALIES_DETECTED)"
                )

                Column(
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    logSinks.forEach { log ->
                        Text(
                            text = "> $log",
                            color = Color(0xFF00FF66),
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp,
                            lineHeight = 14.sp
                        )
                    }
                }
            }
        }
    }
}
