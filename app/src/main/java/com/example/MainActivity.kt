package com.example

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.ui.components.SecureLockOverlay
import com.example.ui.screens.*
import com.example.ui.theme.*
import com.example.ui.viewmodel.BatteryViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: BatteryViewModel by viewModels()

    private val requestNotificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        if (isGranted) {
            Toast.makeText(this, "Thermal alert notifications enabled", Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(this, "Enable notifications in settings to receive critical thermal alerts", Toast.LENGTH_LONG).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        
        // Request notifications permission if Android 13+
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                requestNotificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }

        setContent {
            MyApplicationTheme {
                val batteryInfo by viewModel.batteryInfo.collectAsState()
                val appStats by viewModel.appStats.collectAsState()
                val historicalRecords by viewModel.historicalRecords.collectAsState()
                
                // Active settings & states
                val lowPowerThreshold by viewModel.lowPowerThreshold.collectAsState()
                val lowPowerScheduleEnabled by viewModel.lowPowerScheduleEnabled.collectAsState()
                val biometricLockEnabled by viewModel.biometricLockEnabled.collectAsState()
                val securityPasscode by viewModel.securityPasscode.collectAsState()
                val cloudSyncEnabled by viewModel.cloudSyncEnabled.collectAsState()
                val cloudAccountEmail by viewModel.cloudAccountEmail.collectAsState()
                val lastSyncTime by viewModel.lastSyncTime.collectAsState()

                // Security overlay locks
                val isLocked by viewModel.isLocked.collectAsState()
                val isPasscodeSetupRequired by viewModel.isPasscodeSetupRequired.collectAsState()

                // Simulators
                val isCoolingActive by viewModel.isCoolingActive.collectAsState()
                val coolingProgress by viewModel.coolingTemperatureProgress.collectAsState()
                val isUsagePermissionGranted by viewModel.isUsagePermissionGranted.collectAsState()

                var currentTab by remember { mutableStateOf(0) }

                Scaffold(
                    modifier = Modifier.fillMaxSize().background(OledBlack),
                    bottomBar = {
                        if (!isLocked && !isPasscodeSetupRequired) {
                            NavigationBar(
                                containerColor = CardGray,
                                tonalElevation = 8.dp,
                                modifier = Modifier.testTag("bottom_nav_bar")
                            ) {
                                NavigationBarItem(
                                    selected = currentTab == 0,
                                    onClick = { currentTab = 0 },
                                    icon = { Icon(Icons.Default.BatteryChargingFull, contentDescription = "Dashboard") },
                                    label = { Text("Dashboard", fontSize = 11.sp) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = OledBlack,
                                        selectedTextColor = NeonGreen,
                                        indicatorColor = NeonGreen,
                                        unselectedIconColor = SoftGreyText,
                                        unselectedTextColor = SoftGreyText
                                    ),
                                    modifier = Modifier.testTag("nav_tab_dashboard")
                                )

                                NavigationBarItem(
                                    selected = currentTab == 1,
                                    onClick = { 
                                        viewModel.refreshAppStats()
                                        currentTab = 1 
                                    },
                                    icon = { Icon(Icons.Default.Apps, contentDescription = "App Auditing") },
                                    label = { Text("App Audit", fontSize = 11.sp) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = OledBlack,
                                        selectedTextColor = CyberCyan,
                                        indicatorColor = CyberCyan,
                                        unselectedIconColor = SoftGreyText,
                                        unselectedTextColor = SoftGreyText
                                    ),
                                    modifier = Modifier.testTag("nav_tab_apps")
                                )

                                NavigationBarItem(
                                    selected = currentTab == 2,
                                    onClick = { currentTab = 2 },
                                    icon = { Icon(Icons.Default.Analytics, contentDescription = "History Trends") },
                                    label = { Text("History", fontSize = 11.sp) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = OledBlack,
                                        selectedTextColor = NeonGreen,
                                        indicatorColor = NeonGreen,
                                        unselectedIconColor = SoftGreyText,
                                        unselectedTextColor = SoftGreyText
                                    ),
                                    modifier = Modifier.testTag("nav_tab_history")
                                )

                                NavigationBarItem(
                                    selected = currentTab == 3,
                                    onClick = { currentTab = 3 },
                                    icon = { Icon(Icons.Default.Schedule, contentDescription = "Scheduling & Tips") },
                                    label = { Text("Optimize", fontSize = 11.sp) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = OledBlack,
                                        selectedTextColor = CyberCyan,
                                        indicatorColor = CyberCyan,
                                        unselectedIconColor = SoftGreyText,
                                        unselectedTextColor = SoftGreyText
                                    ),
                                    modifier = Modifier.testTag("nav_tab_optimize")
                                )

                                NavigationBarItem(
                                    selected = currentTab == 4,
                                    onClick = { currentTab = 4 },
                                    icon = { Icon(Icons.Default.Fingerprint, contentDescription = "Privacy & Cloud") },
                                    label = { Text("Privacy", fontSize = 11.sp) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = OledBlack,
                                        selectedTextColor = NeonGreen,
                                        indicatorColor = NeonGreen,
                                        unselectedIconColor = SoftGreyText,
                                        unselectedTextColor = SoftGreyText
                                    ),
                                    modifier = Modifier.testTag("nav_tab_privacy")
                                )
                            }
                        }
                    }
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        // Secure biometric keypad block overlay
                        SecureLockOverlay(
                            isLocked = isLocked,
                            isSetupRequired = isPasscodeSetupRequired,
                            currentSavedCode = securityPasscode,
                            onUnlockSuccess = { viewModel.isLocked.value = false },
                            onSaveNewCode = { viewModel.setSecurityPasscode(it) }
                        )

                        // If unlocked, render the active tab content
                        if (!isLocked && !isPasscodeSetupRequired) {
                            when (currentTab) {
                                0 -> DashboardScreen(
                                    batteryInfo = batteryInfo,
                                    isCoolingActive = isCoolingActive,
                                    coolingProgress = coolingProgress,
                                    onSimulateCooling = { viewModel.simulateCooling() }
                                )
                                1 -> AppsConsumptionScreen(
                                    appStats = appStats,
                                    isPermissionGranted = isUsagePermissionGranted,
                                    onRefresh = { viewModel.refreshAppStats() }
                                )
                                2 -> HistoryScreen(
                                    records = historicalRecords,
                                    onExportCsv = { viewModel.exportHistoryToCSV() },
                                    onClearHistory = { viewModel.clearAllHistory() }
                                )
                                3 -> OptimizationScreen(
                                    batteryInfo = batteryInfo,
                                    lowPowerScheduleEnabled = lowPowerScheduleEnabled,
                                    lowPowerThreshold = lowPowerThreshold,
                                    onUpdateScheduler = { enabled, threshold ->
                                        viewModel.updateScheduler(enabled, threshold)
                                    }
                                )
                                4 -> SyncCloudScreen(
                                    batteryInfo = batteryInfo,
                                    biometricLockEnabled = biometricLockEnabled,
                                    cloudSyncEnabled = cloudSyncEnabled,
                                    cloudAccountEmail = cloudAccountEmail,
                                    lastSyncTime = lastSyncTime,
                                    onSetBiometricEnabled = { viewModel.setBiometricEnabled(it) },
                                    onTriggerSync = { viewModel.triggerCloudSync(it) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        // Ensure battery telemetry receiver resumes active monitoring
        viewModel.startBatteryMonitoring()
        viewModel.refreshAppStats()
    }

    override fun onPause() {
        super.onPause()
        // Safely detach telemetry receivers on pause to release system interrupts
        viewModel.stopBatteryMonitoring()
    }
}
