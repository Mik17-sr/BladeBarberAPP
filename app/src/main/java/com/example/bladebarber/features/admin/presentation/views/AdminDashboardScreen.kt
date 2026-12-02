package com.example.bladebarber.features.admin.presentation.views

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.bladebarber.features.admin.presentation.views.panels.*
import com.example.bladebarber.features.auth.presentation.views.BladeLogo
import com.example.bladebarber.R
import com.example.bladebarber.core.theme.*
import com.example.bladebarber.main.LanguageSelector
import com.example.bladebarber.features.admin.presentation.viewmodels.AdminWorkflowViewModel
import com.example.bladebarber.features.shared.presentation.views.localizedWorkflowMessage
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminDashboardScreen(
    onLogout: () -> Unit,
    viewModel: AdminWorkflowViewModel? = null
) {
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    var currentSection by remember { mutableStateOf<AdminSection>(AdminSection.Welcome) }
    val adminState = if (viewModel == null) null else {
        viewModel.state.collectAsStateWithLifecycle().value
    }

    val sections = listOf(
        AdminSection.Welcome,
        AdminSection.ProfileView,
        AdminSection.ProfileEdit,
        AdminSection.ChangePass,
        AdminSection.PostsWall,
        AdminSection.PostCreate,
        AdminSection.BarbersList,
        AdminSection.NovedadesAdmin,
        AdminSection.BarberRegister,
        AdminSection.Agenda,
        AdminSection.Schedule,
        AdminSection.Barberia,
        AdminSection.ServiceRegister,
        AdminSection.ServicesList,
        AdminSection.FilaConfig,
        AdminSection.Promociones,
        AdminSection.HistorialBarberos,
        AdminSection.FidelidadConfig,
        AdminSection.Notificaciones,
        AdminSection.Comisiones,
        AdminSection.Reportes,
        AdminSection.Ingresos,
        AdminSection.InventarioEgresos
    )

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(
                drawerState = drawerState,
                drawerContainerColor = BladeCardBg,
                modifier = Modifier.width(300.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp)
                ) {
                    // Sidebar Header
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 20.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        BladeLogo(size = 40)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(stringResource(R.string.app_name), color = BladeTextPrimary, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            Text(stringResource(R.string.administrator), color = BladeGold, fontSize = 12.sp)
                        }
                    }

                    HorizontalDivider(color = BladeBorder, modifier = Modifier.padding(bottom = 12.dp))

                    var lastCategoryResId: Int? = null
                    sections.forEach { section ->
                        if (section.categoryResId != lastCategoryResId) {
                            lastCategoryResId = section.categoryResId
                            Text(
                                text = stringResource(section.categoryResId).uppercase(),
                                color = BladeTextSecondary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(vertical = 8.dp, horizontal = 12.dp)
                            )
                        }

                        NavigationDrawerItem(
                            icon = { Icon(section.icon, contentDescription = null) },
                            label = { Text(stringResource(section.titleResId), fontSize = 13.sp) },
                            selected = currentSection == section,
                            onClick = {
                                currentSection = section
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

                    Spacer(modifier = Modifier.height(24.dp))
                    HorizontalDivider(color = BladeBorder)
                    Spacer(modifier = Modifier.height(16.dp))

                    // Footer User & Logout
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        val user = adminState?.profile?.get("user") as? Map<*, *>
                        val adminName = user?.get("name")?.toString()
                            ?: stringResource(R.string.administrator)
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .background(BladeGold, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(adminName.firstOrNull()?.uppercase() ?: "A", color = Color.Black, fontWeight = FontWeight.Bold)
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(adminName, color = BladeTextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                val email = user?.get("email")?.toString()
                                val profileError = adminState?.profileError
                                Text(
                                    email ?: if (profileError != null) localizedWorkflowMessage(profileError) else "—",
                                    color = BladeTextSecondary,
                                    fontSize = 11.sp
                                )
                            }
                        }
                        IconButton(onClick = onLogout) {
                            Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = stringResource(R.string.logout), tint = BladeError)
                        }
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
                        Text(
                            text = stringResource(currentSection.titleResId),
                            color = BladeTextPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp
                        )
                    },
                    navigationIcon = {
                        IconButton(onClick = { scope.launch { drawerState.open() } }) {
                            Icon(Icons.Default.Menu, contentDescription = stringResource(R.string.open_menu), tint = BladeGold)
                        }
                    },
                    actions = {
                        LanguageSelector()
                        IconButton(onClick = { currentSection = AdminSection.Notificaciones }) {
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
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                AdminWorkflowPanel(
                    section = adminSectionKey(currentSection),
                    viewModel = viewModel,
                    onNavigate = { currentSection = it },
                    onPasswordChanged = onLogout
                )
            }
        }
    }
}

private fun adminSectionKey(section: AdminSection): String = when (section) {
    AdminSection.Welcome -> "Welcome"
    AdminSection.ProfileView -> "ProfileView"
    AdminSection.ProfileEdit -> "ProfileEdit"
    AdminSection.ChangePass -> "ChangePass"
    AdminSection.PostsWall -> "PostsWall"
    AdminSection.PostCreate -> "PostCreate"
    AdminSection.BarbersList -> "BarbersList"
    AdminSection.NovedadesAdmin -> "NovedadesAdmin"
    AdminSection.BarberRegister -> "BarberRegister"
    AdminSection.Agenda -> "Agenda"
    AdminSection.Schedule -> "Schedule"
    AdminSection.Barberia -> "Barberia"
    AdminSection.ServiceRegister -> "ServiceRegister"
    AdminSection.ServicesList -> "ServicesList"
    AdminSection.FilaConfig -> "FilaConfig"
    AdminSection.Promociones -> "Promociones"
    AdminSection.HistorialBarberos -> "HistorialBarberos"
    AdminSection.FidelidadConfig -> "FidelidadConfig"
    AdminSection.Notificaciones -> "Notificaciones"
    AdminSection.Comisiones -> "Comisiones"
    AdminSection.Reportes -> "Reportes"
    AdminSection.Ingresos -> "Ingresos"
    AdminSection.InventarioEgresos -> "InventarioEgresos"
}

@Preview(name = "Admin Dashboard Refactored Preview", showBackground = true, backgroundColor = 0xFF0E0E0E)
@Composable
fun AdminDashboardPreview() {
    BladeBarberTheme {
        AdminDashboardScreen(onLogout = {})
    }
}
