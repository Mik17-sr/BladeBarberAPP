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
import com.example.bladebarber.features.shared.presentation.views.*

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
                drawerContainerColor = BladeSurfaceLow,
                modifier = Modifier.width(300.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp)
                ) {
                    BladeDrawerHeader(
                        name = stringResource(R.string.app_name),
                        roleLabel = stringResource(R.string.administrator),
                        modifier = Modifier.padding(top = 6.dp, bottom = 6.dp),
                        leading = { BladeLogo(size = 46) }
                    )

                    var lastCategoryResId: Int? = null
                    sections.forEach { section ->
                        if (section.categoryResId != lastCategoryResId) {
                            lastCategoryResId = section.categoryResId
                            BladeDrawerSectionLabel(stringResource(section.categoryResId))
                        }

                        NavigationDrawerItem(
                            icon = { Icon(section.icon, contentDescription = null) },
                            label = { Text(stringResource(section.titleResId), fontSize = 13.sp) },
                            selected = currentSection == section,
                            onClick = {
                                currentSection = section
                                scope.launch { drawerState.close() }
                            },
                            colors = bladeDrawerItemColors(),
                            shape = BladeDrawerItemShape,
                            modifier = Modifier.padding(vertical = 1.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    // Footer User & Logout
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(BladeSurfaceHigh, RoundedCornerShape(16.dp))
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        val user = adminState?.profile?.get("user") as? Map<*, *>
                        val adminName = user?.get("name")?.toString()
                            ?: stringResource(R.string.administrator)
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            BladeAvatar(name = adminName.ifBlank { "A" }, size = 38.dp, filled = true)
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(Modifier.weight(1f)) {
                                Text(adminName, color = BladeTextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                                val email = user?.get("email")?.toString()
                                val profileError = adminState?.profileError
                                Text(
                                    email ?: if (profileError != null) localizedWorkflowMessage(profileError) else "—",
                                    color = BladeTextSecondary,
                                    fontSize = 11.sp
                                )
                            }
                        }
                        BladeTopBarAction(
                            icon = Icons.AutoMirrored.Filled.Logout,
                            contentDescription = stringResource(R.string.logout),
                            onClick = onLogout,
                            tint = BladeError
                        )
                    }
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
                            title = stringResource(currentSection.titleResId),
                            eyebrow = stringResource(currentSection.categoryResId)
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
                            onClick = { currentSection = AdminSection.Notificaciones }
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
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(BladeBackgroundBrush)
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
