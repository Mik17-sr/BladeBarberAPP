package com.example.bladebarber.features.barber.presentation.views

import androidx.compose.foundation.background
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.EventNote
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.bladebarber.core.theme.*
import com.example.bladebarber.R
import com.example.bladebarber.main.LanguageSelector
import kotlinx.coroutines.launch
import com.example.bladebarber.features.barber.presentation.viewmodels.BarberWorkflowViewModel

private enum class BarberSection(val titleResId: Int, val icon: ImageVector) {
    Today(R.string.barber_nav_home, Icons.Default.Dashboard),
    Appointments(R.string.barber_nav_appointments, Icons.Default.CalendarMonth),
    Team(R.string.barber_nav_team, Icons.Default.Groups),
    Schedule(R.string.barber_nav_schedule, Icons.Default.Schedule),
    Shop(R.string.barber_nav_shop, Icons.Default.Store),
    Queue(R.string.barber_nav_queue, Icons.Default.Queue),
    ServiceNew(R.string.barber_nav_service_new, Icons.Default.Add),
    Services(R.string.barber_nav_services, Icons.Default.ContentCut),
    Lunch(R.string.barber_nav_lunch, Icons.Default.Restaurant),
    News(R.string.barber_nav_notices, Icons.AutoMirrored.Filled.EventNote),
    History(R.string.barber_nav_history, Icons.Default.History),
    Notifications(R.string.barber_nav_notifications, Icons.Default.Notifications),
    EditProfile(R.string.barber_nav_edit_profile, Icons.Default.Person),
    Password(R.string.barber_nav_change_password, Icons.Default.Lock)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BarberDashboardScreen(
    barberName: String? = null,
    viewModel: BarberWorkflowViewModel,
    onLogout: () -> Unit
) {
    val displayedBarberName = barberName ?: stringResource(R.string.barber)
    var section by remember { mutableStateOf(BarberSection.Today) }
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(
                drawerContainerColor = BladeCardBg,
                modifier = Modifier.width(300.dp)
            ) {
                Column(
                    Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(14.dp)
                ) {
                    Row(
                        Modifier.fillMaxWidth().padding(vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            Modifier.size(42.dp).background(BladeGold, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                displayedBarberName.firstOrNull()?.uppercase() ?: "B",
                                color = Color.Black,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(displayedBarberName, color = BladeTextPrimary, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                            Text(stringResource(R.string.barber_panel_title), color = BladeGold, fontSize = 12.sp)
                        }
                    }
                    HorizontalDivider(color = BladeBorder, modifier = Modifier.padding(bottom = 10.dp))
                    BarberSection.entries.forEach { item ->
                        NavigationDrawerItem(
                            icon = { Icon(item.icon, contentDescription = null) },
                            label = { Text(stringResource(item.titleResId), fontSize = 13.sp) },
                            selected = section == item,
                            onClick = {
                                section = item
                                scope.launch { drawerState.close() }
                            },
                            colors = NavigationDrawerItemDefaults.colors(
                                selectedContainerColor = BladeGold.copy(alpha = 0.15f),
                                unselectedContainerColor = Color.Transparent,
                                selectedTextColor = BladeGold,
                                unselectedTextColor = BladeTextPrimary,
                                selectedIconColor = BladeGold,
                                unselectedIconColor = BladeTextSecondary
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.padding(vertical = 2.dp)
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                    HorizontalDivider(color = BladeBorder)
                    NavigationDrawerItem(
                        icon = { Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null) },
                        label = { Text(stringResource(R.string.logout)) },
                        selected = false,
                        onClick = onLogout,
                        colors = NavigationDrawerItemDefaults.colors(
                            unselectedContainerColor = Color.Transparent,
                            unselectedTextColor = BladeError,
                            unselectedIconColor = BladeError
                        )
                    )
                }
            }
        }
    ) {
        Scaffold(
            containerColor = BladeDarkBg,
            topBar = {
                TopAppBar(
                    title = {
                        Text(
                            stringResource(section.titleResId).uppercase(),
                            color = BladeTextPrimary,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        )
                    },
                    navigationIcon = {
                        IconButton(onClick = { scope.launch { drawerState.open() } }) {
                            Icon(Icons.Default.Menu, contentDescription = stringResource(R.string.open_menu), tint = BladeTextPrimary)
                        }
                    },
                    actions = {
                        LanguageSelector()
                        IconButton(onClick = { section = BarberSection.Notifications }) {
                            Icon(Icons.Default.Notifications, contentDescription = stringResource(R.string.notifications), tint = BladeTextSecondary)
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
            Box(Modifier.fillMaxSize().padding(padding)) {
                when (section) {
                    BarberSection.Queue -> BarberQueueView(viewModel)
                    BarberSection.Today,
                    BarberSection.Appointments,
                    BarberSection.Team,
                    BarberSection.Schedule,
                    BarberSection.Shop,
                    BarberSection.ServiceNew,
                    BarberSection.Services,
                    BarberSection.Lunch,
                    BarberSection.News,
                    BarberSection.History,
                    BarberSection.Notifications,
                    BarberSection.EditProfile,
                    BarberSection.Password -> BarberWorkflowPanel(
                        section = section.name,
                        barberName = displayedBarberName,
                        viewModel = viewModel
                    )
                }
            }
        }
    }
}
