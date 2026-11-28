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
internal fun BarberHistoryView() {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        ScreenHeading(stringResource(R.string.my_service_history), stringResource(R.string.service_history_subtitle))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            HistoryMetric("0", stringResource(R.string.completed_appointments), Modifier.weight(1f))
            HistoryMetric("$0", stringResource(R.string.income_generated), Modifier.weight(1f))
        }
        HistoryMetric("0", stringResource(R.string.services_performed), Modifier.fillMaxWidth())
        BarberCard {
            Text(stringResource(R.string.service_details_upper), color = BladeTextSecondary, fontSize = 11.sp)
            Spacer(Modifier.height(20.dp))
            Text(stringResource(R.string.no_history_period), color = BladeTextSecondary, fontSize = 12.sp, modifier = Modifier.align(Alignment.CenterHorizontally).padding(vertical = 20.dp))
        }
    }
}
