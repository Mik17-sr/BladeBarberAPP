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
internal fun BarberShopView() {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        ScreenHeading(stringResource(R.string.barber_shop_status), stringResource(R.string.shop_status_subtitle))
        BarberCard {
            Text(stringResource(R.string.current_status_upper), color = BladeTextSecondary, fontSize = 11.sp)
            Spacer(Modifier.height(12.dp))
            Surface(color = BladeSuccess.copy(alpha = 0.12f), shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(14.dp)) {
                    Text(stringResource(R.string.barbershop_open_status), color = BladeSuccess, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Text(stringResource(R.string.shop_hours_short), color = BladeTextSecondary, fontSize = 11.sp)
                }
            }
            listOf(
                Triple(stringResource(R.string.weekday_hours), "08:00 AM – 08:00 PM", false),
                Triple(stringResource(R.string.day_saturday), "09:00 AM – 06:00 PM", false),
                Triple(stringResource(R.string.day_sunday), stringResource(R.string.closed), true)
            ).forEach { (day, hours, isClosed) ->
                Row(Modifier.fillMaxWidth().padding(top = 14.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column {
                        Text(day, color = BladeTextPrimary, fontSize = 12.sp)
                        Text(hours, color = BladeTextSecondary, fontSize = 10.sp)
                    }
                    Text(
                        if (isClosed) stringResource(R.string.closed) else stringResource(R.string.open),
                        color = if (isClosed) BladeError else BladeSuccess,
                        fontSize = 10.sp
                    )
                }
            }
        }
        InfoNotice(stringResource(R.string.admin_only_shop_change))
    }
}
