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
import com.example.bladebarber.features.shared.presentation.views.*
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
                drawerContainerColor = BladeSurfaceLow,
                modifier = Modifier.width(300.dp)
            ) {
                Column(
                    Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(14.dp)
                ) {
                    BladeDrawerHeader(
                        name = displayedBarberName,
                        roleLabel = stringResource(R.string.barber_panel_title),
                        modifier = Modifier.padding(top = 6.dp, bottom = 10.dp)
                    )
                    BladeDrawerSectionLabel(stringResource(R.string.app_name))
                    BarberSection.entries.forEach { item ->
                        NavigationDrawerItem(
                            icon = { Icon(item.icon, contentDescription = null) },
                            label = { Text(stringResource(item.titleResId), fontSize = 13.sp) },
                            selected = section == item,
                            onClick = {
                                section = item
                                scope.launch { drawerState.close() }
                            },
                            colors = bladeDrawerItemColors(),
                            shape = BladeDrawerItemShape,
                            modifier = Modifier.padding(vertical = 1.dp)
                        )
                    }
                    Spacer(Modifier.height(16.dp))
                    BladeSecondaryButton(
                        text = stringResource(R.string.logout),
                        onClick = onLogout,
                        icon = Icons.AutoMirrored.Filled.Logout,
                        tone = BladeTone.Danger,
                        modifier = Modifier.fillMaxWidth()
                    )
                    BladeDrawerFooterSpacer()
                }
            }
        }
    ) {
        Scaffold(
            containerColor = BladeDarkBg,
            topBar = {
                TopAppBar(
                    modifier = Modifier.bladeBottomBorder(),
                    title = {
                        BladeTopBarTitle(
                            title = stringResource(section.titleResId),
                            eyebrow = stringResource(R.string.barber_panel_title)
                        )
                    },
                    navigationIcon = {
                        BladeTopBarAction(
                            icon = Icons.Default.Menu,
                            contentDescription = stringResource(R.string.open_menu),
                            onClick = { scope.launch { drawerState.open() } },
                            tint = BladeGold
                        )
                    },
                    actions = {
                        LanguageSelector()
                        BladeTopBarAction(
                            icon = Icons.Default.Notifications,
                            contentDescription = stringResource(R.string.notifications),
                            onClick = { section = BarberSection.Notifications }
                        )
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = BladeDarkBg,
                        titleContentColor = BladeTextPrimary,
                        navigationIconContentColor = BladeGold,
                        actionIconContentColor = BladeGold
                    )
                )
            }
        ) { padding ->
            Box(Modifier.fillMaxSize().background(BladeBackgroundBrush).padding(padding)) {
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
