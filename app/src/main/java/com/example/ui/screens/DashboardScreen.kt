package com.example.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.BatteryInfo
import com.example.ui.theme.*

@Composable
fun DashboardScreen(
    batteryInfo: BatteryInfo,
    isCoolingActive: Boolean,
    coolingProgress: Float,
    onSimulateCooling: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()

    // Breathing pulse animation for charging state
    val infiniteTransition = rememberInfiniteTransition(label = "breathing")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 0.95f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(OledBlack)
            .verticalScroll(scrollState)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Battery Symbol",
                    color = Color.White,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Real-time battery parameters & health metrics",
                    color = SoftGreyText,
                    fontSize = 12.sp
                )
            }
            com.example.ui.components.CyrongBatteryLogo(
                modifier = Modifier
                    .size(48.dp)
                    .padding(start = 8.dp)
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Ring indicator and level layout
        val indicatorColor = when {
            batteryInfo.percentage >= 50 -> NeonGreen
            batteryInfo.percentage >= 20 -> CyberCyan
            else -> DangerRed
        }

        Box(
            modifier = Modifier
                .size(200.dp)
                .border(
                    width = 4.dp,
                    brush = Brush.radialGradient(
                        colors = listOf(indicatorColor, Color.Transparent)
                    ),
                    shape = CircleShape
                )
                .padding(12.dp),
            contentAlignment = Alignment.Center
        ) {
            // Live circular background ring
            CircularProgressIndicator(
                progress = { batteryInfo.percentage / 100f },
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("battery_circular_ring"),
                color = indicatorColor,
                strokeWidth = 10.dp,
                trackColor = CardGray
            )

            // Percentage reading inside
            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${batteryInfo.percentage}",
                        color = Color.White,
                        fontSize = 54.sp,
                        fontWeight = FontWeight.Black,
                        modifier = Modifier.testTag("battery_percentage_text")
                    )
                    Text(
                        text = "%",
                        color = indicatorColor,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier.padding(top = 4.dp)
                ) {
                    Icon(
                        imageVector = if (batteryInfo.isCharging) Icons.Default.Bolt else Icons.Default.Power,
                        contentDescription = "Status Icon",
                        tint = indicatorColor,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = batteryInfo.status,
                        color = SoftGreyText,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Detailed live wattage rating card
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = CardGray),
            border = BorderStroke(1.dp, BorderGray)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = if (batteryInfo.isCharging) "Power Intake Rate" else "Active Energy Drain",
                        color = SoftGreyText,
                        fontSize = 12.sp
                    )
                    Text(
                        text = "${String.format("%.2f", batteryInfo.wattRate)} W",
                        color = if (batteryInfo.isCharging) NeonGreen else CyberCyan,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "Current Amperage",
                        color = SoftGreyText,
                        fontSize = 12.sp
                    )
                    Text(
                        text = "${batteryInfo.currentNowmA} mA",
                        color = if (batteryInfo.currentNowmA < 0) AlertOrange else NeonGreen,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Grid parameters: Temperature, Voltage, Plug, Health
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            DashboardMetricCard(
                title = "Temperature",
                value = "${String.format("%.1f", batteryInfo.temperature)} °C",
                icon = Icons.Default.Thermostat,
                tint = when {
                    batteryInfo.temperature >= 38f -> DangerRed
                    batteryInfo.temperature >= 32f -> AlertOrange
                    else -> NeonGreen
                },
                modifier = Modifier.weight(1f)
            )

            DashboardMetricCard(
                title = "Voltage",
                value = "${String.format("%.2f", batteryInfo.voltageVolts)} V",
                icon = Icons.Default.ElectricBolt,
                tint = CyberCyan,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            DashboardMetricCard(
                title = "Health Rating",
                value = batteryInfo.health,
                icon = Icons.Default.Favorite,
                tint = if (batteryInfo.health == "Good") NeonGreen else DangerRed,
                modifier = Modifier.weight(1f)
            )

            DashboardMetricCard(
                title = "Charger Plug",
                value = batteryInfo.plugged,
                icon = Icons.Default.Cable,
                tint = if (batteryInfo.isCharging) NeonGreen else SoftGreyText,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Cool Down Controller (Thermoregulation feature)
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = CardGray),
            border = BorderStroke(1.dp, BorderGray)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.AcUnit,
                        contentDescription = "Cooler Icon",
                        tint = CyberCyan,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Thermal Anomaly Controller",
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "If device is running warm, execute Emergency Thermal Cool-Down. This terminates background loops, restricts active CPU multipliers, and rapidly regulates battery temperature.",
                    color = SoftGreyText,
                    fontSize = 12.sp,
                    lineHeight = 16.sp,
                    modifier = Modifier.padding(bottom = 16.dp)
                )

                if (isCoolingActive) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        LinearProgressIndicator(
                            progress = { coolingProgress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp)),
                            color = CyberCyan,
                            trackColor = BorderGray
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Actively cooling device temperature... ${(coolingProgress * 100).toInt()}%",
                            color = CyberCyan,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                } else {
                    Button(
                        onClick = onSimulateCooling,
                        colors = ButtonDefaults.buttonColors(containerColor = CyberCyan),
                        shape = RoundedCornerShape(24.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("cooling_simulation_button")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(Icons.Default.FlashOn, "Trigger cooling", tint = OledBlack)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                "Run Thermal Cool-Down",
                                color = OledBlack,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DashboardMetricCard(
    title: String,
    value: String,
    icon: ImageVector,
    tint: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = CardGray),
        border = BorderStroke(1.dp, BorderGray)
    ) {
        Column(
            modifier = Modifier.padding(14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(tint.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = tint,
                        modifier = Modifier.size(16.dp)
                    )
                }
                Text(
                    text = title,
                    color = SoftGreyText,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = value,
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
