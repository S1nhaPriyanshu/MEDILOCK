package com.medlock

import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.medlock.domain.model.UserRole
import com.medlock.ui.screens.*
import com.medlock.ui.theme.*
import com.medlock.ui.viewmodel.DeviceViewModel

/**
 * Main Android Activity for MEDLOCK.
 * Implements Google Android Skills:
 * - 'system/edge-to-edge': enableEdgeToEdge(), window.isNavigationBarContrastEnforced = false, insets consumption
 * - 'jetpack-compose/adaptive': Responsive NavigationBar (compact phone) and NavigationRail (tablet / foldable)
 * - 'theming/styles': WCAG 2.2 AAA compliant 56dp+ touch targets and semantic colors
 * - 'architecture': Two-tab core workflow (Dashboard & Reminders) matching reference app with live hardware control
 */
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // 1. Official Google Edge-to-Edge setup
        enableEdgeToEdge()

        // 2. Remove navigation bar contrast scrim on Android 10+ (API 29+)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            window.isNavigationBarContrastEnforced = false
        }

        setContent {
            MedlockTheme {
                val deviceViewModel: DeviceViewModel = viewModel()
                val deviceState by deviceViewModel.state.collectAsState()
                val coroutineScope = rememberCoroutineScope()

                var currentTab by remember { mutableIntStateOf(0) } // 0 = Dashboard, 1 = Reminders, 2 = Analytics
                var isSecurityLocked by remember { mutableStateOf(false) }

                val context = androidx.compose.ui.platform.LocalContext.current
                val reminderRepo = remember { com.medlock.data.ReminderRepository(context) }
                val notificationHelper = remember { com.medlock.service.NotificationHelper(context) }

                LaunchedEffect(Unit) {
                    deviceViewModel.setReminderRepo(reminderRepo)
                    deviceViewModel.onConnectionStateChanged = { connected, deviceName ->
                        if (connected) {
                            notificationHelper.showDeviceConnectedNotification(
                                deviceName = deviceName ?: "Smart Pill Box",
                                host = reminderRepo.getDeviceHost()
                            )
                        } else {
                            notificationHelper.showDeviceDisconnectedNotification()
                        }
                    }
                }

                LaunchedEffect(currentTab) {
                    deviceViewModel.syncCompartmentsWithReminders(reminderRepo.all())
                }

                if (isSecurityLocked) {
                    AuthScreen(
                        onAuthenticated = { _ ->
                            isSecurityLocked = false
                        },
                        onBiometricClick = {
                            isSecurityLocked = false
                        }
                    )
                } else {
                    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                        val isExpandedScreen = maxWidth >= 600.dp

                        if (isExpandedScreen) {
                            // Adaptive Tablet / Foldable Layout with Navigation Rail
                            Row(modifier = Modifier.fillMaxSize().background(MedlockWarmWhite)) {
                                NavigationRail(
                                    containerColor = MedlockWhite,
                                    modifier = Modifier.fillMaxHeight(),
                                    header = {
                                        Spacer(modifier = Modifier.height(20.dp))
                                        Image(
                                            painter = painterResource(id = R.drawable.medilock_logo),
                                            contentDescription = "MEDILOCK Logo",
                                            modifier = Modifier
                                                .size(44.dp)
                                                .clip(CircleShape)
                                        )
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(
                                            text = "MEDILOCK",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MedlockTeal
                                        )
                                        Spacer(modifier = Modifier.height(16.dp))
                                    }
                                ) {
                                    NavigationRailItem(
                                        selected = currentTab == 0,
                                        onClick = { currentTab = 0 },
                                        icon = { Icon(Icons.Default.Home, contentDescription = "Dashboard", modifier = Modifier.size(28.dp)) },
                                        label = { Text("Dashboard") }
                                    )
                                    NavigationRailItem(
                                        selected = currentTab == 1,
                                        onClick = { currentTab = 1 },
                                        icon = { Icon(Icons.Default.Notifications, contentDescription = "Reminders", modifier = Modifier.size(28.dp)) },
                                        label = { Text("Reminders") }
                                    )
                                    NavigationRailItem(
                                        selected = currentTab == 2,
                                        onClick = { currentTab = 2 },
                                        icon = { Icon(Icons.Default.Assessment, contentDescription = "Analytics", modifier = Modifier.size(28.dp)) },
                                        label = { Text("Analytics") }
                                    )
                                    Spacer(modifier = Modifier.weight(1f))
                                    NavigationRailItem(
                                        selected = false,
                                        onClick = { isSecurityLocked = true },
                                        icon = { Icon(Icons.Default.Security, contentDescription = "Lock App", modifier = Modifier.size(24.dp)) },
                                        label = { Text("Lock") }
                                    )
                                }

                                Box(modifier = Modifier.fillMaxSize().weight(1f)) {
                                    when (currentTab) {
                                        0 -> DashboardScreen(
                                            state = deviceState,
                                            onHostChange = { deviceViewModel.host(it) },
                                            onConnect = { deviceViewModel.connect(coroutineScope) },
                                            onSend = { deviceViewModel.send(coroutineScope, it) },
                                            onLocateCompartment = { id, med -> deviceViewModel.locateCompartment(coroutineScope, id, med) },
                                            onStopCompartment = { id -> deviceViewModel.stopCompartment(coroutineScope, id) },
                                            onSyncTime = { deviceViewModel.syncTimeToDevice(coroutineScope) },
                                            onStopAllAlerts = { deviceViewModel.stopAllAlerts(coroutineScope) }
                                        )
                                        1 -> RemindersScreen(
                                            onLocateCompartment = { id, med -> deviceViewModel.locateCompartment(coroutineScope, id, med) },
                                            onStopCompartment = { id -> deviceViewModel.stopCompartment(coroutineScope, id) }
                                        )
                                        2 -> WeeklyReportScreen()
                                    }
                                }
                            }
                        } else {
                            // Compact Phone Layout with Edge-to-Edge Bottom NavigationBar
                            Scaffold(
                                bottomBar = {
                                    NavigationBar(
                                        containerColor = MedlockWhite,
                                        tonalElevation = 4.dp
                                    ) {
                                        NavigationBarItem(
                                            selected = currentTab == 0,
                                            onClick = { currentTab = 0 },
                                            icon = { Icon(Icons.Default.Home, contentDescription = "Dashboard", modifier = Modifier.size(24.dp)) },
                                            label = {
                                                Text(
                                                    text = "Dashboard",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    fontWeight = if (currentTab == 0) FontWeight.Bold else FontWeight.Medium
                                                )
                                            },
                                            colors = NavigationBarItemDefaults.colors(
                                                selectedIconColor = MedlockTeal,
                                                selectedTextColor = MedlockTeal,
                                                unselectedIconColor = MedlockSlateGray,
                                                unselectedTextColor = MedlockSlateGray,
                                                indicatorColor = Color(0xFFCCFBF1)
                                            )
                                        )
                                        NavigationBarItem(
                                            selected = currentTab == 1,
                                            onClick = { currentTab = 1 },
                                            icon = { Icon(Icons.Default.Notifications, contentDescription = "Reminders", modifier = Modifier.size(24.dp)) },
                                            label = {
                                                Text(
                                                    text = "Reminders",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    fontWeight = if (currentTab == 1) FontWeight.Bold else FontWeight.Medium
                                                )
                                            },
                                            colors = NavigationBarItemDefaults.colors(
                                                selectedIconColor = MedlockTeal,
                                                selectedTextColor = MedlockTeal,
                                                unselectedIconColor = MedlockSlateGray,
                                                unselectedTextColor = MedlockSlateGray,
                                                indicatorColor = Color(0xFFCCFBF1)
                                            )
                                        )
                                        NavigationBarItem(
                                            selected = currentTab == 2,
                                            onClick = { currentTab = 2 },
                                            icon = { Icon(Icons.Default.Assessment, contentDescription = "Analytics", modifier = Modifier.size(24.dp)) },
                                            label = {
                                                Text(
                                                    text = "Analytics",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    fontWeight = if (currentTab == 2) FontWeight.Bold else FontWeight.Medium
                                                )
                                            },
                                            colors = NavigationBarItemDefaults.colors(
                                                selectedIconColor = MedlockTeal,
                                                selectedTextColor = MedlockTeal,
                                                unselectedIconColor = MedlockSlateGray,
                                                unselectedTextColor = MedlockSlateGray,
                                                indicatorColor = Color(0xFFCCFBF1)
                                            )
                                        )
                                    }
                                }
                            ) { innerPadding ->
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(bottom = innerPadding.calculateBottomPadding())
                                ) {
                                    val screenPadding = PaddingValues(
                                        top = innerPadding.calculateTopPadding(),
                                        bottom = 32.dp
                                    )
                                    when (currentTab) {
                                        0 -> DashboardScreen(
                                            state = deviceState,
                                            onHostChange = { deviceViewModel.host(it) },
                                            onConnect = { deviceViewModel.connect(coroutineScope) },
                                            onSend = { deviceViewModel.send(coroutineScope, it) },
                                            onLocateCompartment = { id, med -> deviceViewModel.locateCompartment(coroutineScope, id, med) },
                                            onStopCompartment = { id -> deviceViewModel.stopCompartment(coroutineScope, id) },
                                            onSyncTime = { deviceViewModel.syncTimeToDevice(coroutineScope) },
                                            onStopAllAlerts = { deviceViewModel.stopAllAlerts(coroutineScope) },
                                            contentPadding = screenPadding
                                        )
                                        1 -> RemindersScreen(
                                            onLocateCompartment = { id, med -> deviceViewModel.locateCompartment(coroutineScope, id, med) },
                                            onStopCompartment = { id -> deviceViewModel.stopCompartment(coroutineScope, id) },
                                            contentPadding = screenPadding
                                        )
                                        2 -> WeeklyReportScreen(contentPadding = screenPadding)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
