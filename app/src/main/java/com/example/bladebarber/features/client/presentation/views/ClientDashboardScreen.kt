package com.example.bladebarber.features.client.presentation.views

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.bladebarber.core.theme.*
import com.example.bladebarber.features.client.presentation.state.ClientDashboardUiState
import com.example.bladebarber.features.client.presentation.viewmodels.ClientWorkflowViewModel
import com.example.bladebarber.R
import com.example.bladebarber.main.LanguageSelector
import com.example.bladebarber.features.shared.presentation.views.localizedWorkflowMessage
import kotlinx.coroutines.launch

data class NavItem(val id: String, val titleResId: Int, val icon: ImageVector, val badge: String? = null)
data class NavSection(val titleResId: Int, val items: List<NavItem>)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClientDashboardScreen(
    clientName: String,
    onLogout: () -> Unit,
    dashboardState: ClientDashboardUiState = ClientDashboardUiState(),
    workflowViewModel: ClientWorkflowViewModel
) {
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    var currentPanel by remember { mutableStateOf("welcome") }
    val workflowState by workflowViewModel.state.collectAsStateWithLifecycle()
    val queuePosition = workflowState.queuePosition
    val unreadNotifications = workflowState.unreadNotifications
    val badgeError = workflowState.badgeError
    var dismissedDashboardError by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(dashboardState.errorMessage) {
        dismissedDashboardError = null
    }

    val navSections = listOf(
        NavSection(R.string.nav_main, listOf(
            NavItem("welcome", R.string.nav_home, Icons.Default.Home)
        )),
        NavSection(R.string.nav_my_account, listOf(
            NavItem("profile-view", R.string.nav_my_profile, Icons.Default.Person),
            NavItem("profile-edit", R.string.nav_edit_profile, Icons.Default.Edit),
            NavItem("change-pass", R.string.nav_password, Icons.Default.Lock)
        )),
        NavSection(R.string.nav_barbershop, listOf(
            NavItem("agenda", R.string.nav_book_appointment, Icons.Default.DateRange),
            NavItem(
                "mis-citas",
                R.string.nav_my_appointments,
                Icons.AutoMirrored.Filled.List,
                badge = dashboardState.summary?.upcomingAppointments?.takeIf { it > 0 }?.toString()
            ),
            NavItem(
                "fila",
                R.string.nav_queue,
                Icons.Default.Person,
                badge = queuePosition?.takeIf { it > 0 }?.toString()
            ),
            NavItem("barberos", R.string.nav_our_barbers, Icons.Default.Face)
        )),
        NavSection(R.string.nav_community, listOf(
            NavItem("muro", R.string.nav_wall, Icons.Default.Email),
            NavItem("publicar", R.string.nav_publish, Icons.Default.Add)
        )),
        NavSection(R.string.nav_offers_benefits, listOf(
            NavItem("juegos", R.string.nav_games, Icons.Default.SportsEsports),
            NavItem("promociones", R.string.nav_promotions, Icons.Default.Star),
            NavItem("fidelidad", R.string.nav_my_loyalty_card, Icons.Default.ThumbUp),
            NavItem(
                "notificaciones",
                R.string.nav_notifications,
                Icons.Default.Notifications,
                badge = unreadNotifications?.takeIf { it > 0 }?.toString()
            )
        ))
    )

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(
                drawerContainerColor = BladeCardBg,
                modifier = Modifier.width(300.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp)
                ) {
                    // Header
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(bottom = 24.dp)) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(BladeGold),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(clientName.take(1).uppercase(), color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(clientName, color = BladeTextPrimary, fontWeight = FontWeight.Bold)
                            Text(stringResource(R.string.client), color = BladeTextSecondary, fontSize = 12.sp)
                        }
                    }

                    // Navigation Items
                    navSections.forEach { section ->
                        Text(
                            text = stringResource(section.titleResId).uppercase(),
                            color = BladeTextSecondary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(vertical = 8.dp)
                        )
                        section.items.forEach { item ->
                            NavigationDrawerItem(
                                label = {
                                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                                        Text(stringResource(item.titleResId), modifier = Modifier.weight(1f))
                                        if (item.badge != null) {
                                            Box(
                                                modifier = Modifier
                                                    .background(BladeGold, RoundedCornerShape(12.dp))
                                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                                            ) {
                                                Text(item.badge, color = Color.Black, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }
                                },
                                icon = { Icon(item.icon, contentDescription = null) },
                                selected = currentPanel == item.id,
                                onClick = {
                                    currentPanel = item.id
                                    scope.launch { drawerState.close() }
                                },
                                colors = NavigationDrawerItemDefaults.colors(
                                    selectedContainerColor = BladeGold.copy(alpha = 0.15f),
                                    unselectedContainerColor = Color.Transparent,
                                    selectedIconColor = BladeGold,
                                    unselectedIconColor = BladeTextSecondary,
                                    selectedTextColor = BladeGold,
                                    unselectedTextColor = BladeTextSecondary
                                ),
                                modifier = Modifier.padding(vertical = 2.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    OutlinedButton(
                        onClick = onLogout,
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = BladeTextPrimary)
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(stringResource(R.string.logout))
                    }
                }
            }
        }
    ) {
        Scaffold(
            containerColor = BladeDarkBg,
            topBar = {
                TopAppBar(
                    title = {
                        val currentTitleResId = navSections.flatMap { it.items }
                            .find { it.id == currentPanel }?.titleResId ?: R.string.app_name
                        val currentTitle = stringResource(currentTitleResId)
                        Text(currentTitle, color = BladeTextPrimary, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    },
                    navigationIcon = {
                        IconButton(onClick = { scope.launch { drawerState.open() } }) {
                            Icon(Icons.Default.Menu, contentDescription = stringResource(R.string.open_menu), tint = BladeTextPrimary)
                        }
                    },
                    actions = {
                        LanguageSelector()
                        IconButton(onClick = { currentPanel = "notificaciones" }) {
                            Icon(Icons.Default.Notifications, contentDescription = stringResource(R.string.notifications), tint = BladeTextSecondary)
                        }
                        IconButton(onClick = { currentPanel = "agenda" }) {
                            Icon(Icons.Default.DateRange, contentDescription = stringResource(R.string.nav_book_appointment), tint = BladeTextSecondary)
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = BladeCardBg,
                        titleContentColor = BladeTextPrimary,
                        navigationIconContentColor = BladeGold,
                        actionIconContentColor = BladeGold
                    )
                )
            }
        ) { padding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
            ) {
                if (dashboardState.isLoading) {
                    LinearProgressIndicator(Modifier.fillMaxWidth())
                }
                val visibleError = badgeError
                    ?: dashboardState.errorMessage?.takeIf { it != dismissedDashboardError }
                visibleError?.let { message ->
                    AlertDialog(
                        onDismissRequest = {
                            workflowViewModel.dismissBadgeError()
                            dismissedDashboardError = dashboardState.errorMessage
                        },
                        title = { Text(stringResource(R.string.workflow_load_error_title)) },
                        text = { Text(localizedWorkflowMessage(message)) },
                        confirmButton = {
                            TextButton(onClick = {
                                workflowViewModel.dismissBadgeError()
                                dismissedDashboardError = dashboardState.errorMessage
                            }) { Text(stringResource(R.string.workflow_acknowledge)) }
                        }
                    )
                }
                if (currentPanel == "welcome") {
                    dashboardState.summary?.let { summary ->
                        ClientDashboardSummaryCard(
                            appointments = summary.upcomingAppointments,
                            services = summary.availableServices,
                            queueActive = summary.queueActive,
                            serviceNames = summary.services,
                            barberNames = summary.barbers,
                            appointmentRows = summary.appointments
                        )
                    }
                }
                Box(Modifier.weight(1f)) {
                    ClientWorkflowPanel(
                        panel = currentPanel,
                        clientName = clientName,
                        viewModel = workflowViewModel,
                        onNavigate = { currentPanel = it },
                        onPasswordChanged = onLogout
                    )
                }
            }
        }
    }
}
