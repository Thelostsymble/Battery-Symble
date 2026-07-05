package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.BatteryInfo
import com.example.ui.theme.*

@Composable
fun OptimizationScreen(
    batteryInfo: BatteryInfo,
    lowPowerScheduleEnabled: Boolean,
    lowPowerThreshold: Int,
    onUpdateScheduler: (Boolean, Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()

    var scheduleEnabled by remember(lowPowerScheduleEnabled) { mutableStateOf(lowPowerScheduleEnabled) }
    var sliderValue by remember(lowPowerThreshold) { mutableFloatStateOf(lowPowerThreshold.toFloat()) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(OledBlack)
            .verticalScroll(scrollState)
            .padding(16.dp)
    ) {
        Column {
            Text(
                text = "Longevity Scheduling",
                color = Color.White,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Custom triggers and proactive battery optimization",
                color = SoftGreyText,
                fontSize = 12.sp
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Custom Scheduler Card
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
                            imageVector = Icons.Default.Schedule,
                            contentDescription = "Power schedule icon",
                            tint = CyberCyan,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Low Power Scheduler",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                    }

                    Switch(
                        checked = scheduleEnabled,
                        onCheckedChange = {
                            scheduleEnabled = it
                            onUpdateScheduler(it, sliderValue.toInt())
                        },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = CyberCyan,
                            checkedTrackColor = CyberCyan.copy(alpha = 0.5f)
                        ),
                        modifier = Modifier.testTag("scheduler_switch")
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "Automatically adjust settings, dim display, and restrict non-essential background tasks when the battery percentage drops to your specified threshold.",
                    color = SoftGreyText,
                    fontSize = 12.sp,
                    lineHeight = 16.sp
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Threshold Slider
                Text(
                    text = "Activate Low Power Mode at: ${sliderValue.toInt()}%",
                    color = if (scheduleEnabled) CyberCyan else SoftGreyText,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )

                Slider(
                    value = sliderValue,
                    onValueChange = {
                        sliderValue = it
                        if (scheduleEnabled) {
                            onUpdateScheduler(true, it.toInt())
                        }
                    },
                    valueRange = 10f..50f,
                    steps = 7, // allows increments of 5% (10, 15, 20, 25, 30, 35, 40, 45, 50)
                    enabled = scheduleEnabled,
                    colors = SliderDefaults.colors(
                        thumbColor = CyberCyan,
                        activeTrackColor = CyberCyan,
                        inactiveTrackColor = BorderGray
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("scheduler_slider")
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Actionable Tips Section
        Text(
            text = "Active Optimization Tips",
            color = NeonGreen,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 12.dp)
        )

        // Generate dynamic tips based on status
        val tips = mutableListOf<Triple<String, String, ImageVector>>()
        
        tips.add(
            Triple(
                "Enable AMOLED True Dark Mode",
                "Your display pixels are turned off completely on dark screens, extending battery runtime by up to 21%.",
                Icons.Default.DarkMode
            )
        )

        if (batteryInfo.temperature >= 35f) {
            tips.add(
                Triple(
                    "High Thermal State Detected",
                    "Close resource-heavy camera, navigation, or gaming apps to allow passive cooling of the battery.",
                    Icons.Default.Thermostat
                )
            )
        } else {
            tips.add(
                Triple(
                    "Thermal Profile: Normal",
                    "No heat degradation risks detected. Slow charging is recommended overnight to safeguard chemical durability.",
                    Icons.Default.CheckCircle
                )
            )
        }

        if (batteryInfo.percentage <= 30) {
            tips.add(
                Triple(
                    "Reduce Screen Refresh Rate",
                    "Lower display refreshing limit from 120Hz to 60Hz. This reduces standard graphical discharge demands.",
                    Icons.Default.Speed
                )
            )
        }

        tips.add(
            Triple(
                "Audit High Background Sinks",
                "Check the App Consumption audit logs to suspend rogue background software draining mAh.",
                Icons.Default.Rule
            )
        )

        Column(
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            tips.forEach { (title, desc, icon) ->
                TipRowItem(title, desc, icon)
            }
        }
    }
}

@Composable
fun TipRowItem(
    title: String,
    desc: String,
    icon: ImageVector
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = CardGray),
        border = BorderStroke(1.dp, BorderGray)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.Top
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(CyberCyan.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = CyberCyan,
                    modifier = Modifier.size(18.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column {
                Text(
                    text = title,
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = desc,
                    color = SoftGreyText,
                    fontSize = 12.sp,
                    lineHeight = 16.sp
                )
            }
        }
    }
}
