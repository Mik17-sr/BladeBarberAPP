package com.example.bladebarber.features.barber.presentation.views

import androidx.compose.ui.res.stringResource
import com.example.bladebarber.R
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.bladebarber.core.theme.*
import kotlinx.coroutines.launch

@Composable
internal fun BarberNotificationsView() {
    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        ScreenHeading(stringResource(R.string.notifications), stringResource(R.string.notification_alerts_subtitle))
        BarberCard {
            Icon(Icons.Default.NotificationsNone, contentDescription = null, tint = BladeTextSecondary, modifier = Modifier.size(28.dp).align(Alignment.CenterHorizontally))
            Text(stringResource(R.string.no_notifications), color = BladeTextSecondary, fontSize = 12.sp, modifier = Modifier.align(Alignment.CenterHorizontally).padding(top = 10.dp, bottom = 12.dp))
        }
    }
}
