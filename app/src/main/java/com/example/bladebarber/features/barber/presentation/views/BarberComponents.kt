package com.example.bladebarber.features.barber.presentation.views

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
import com.example.bladebarber.features.shared.presentation.views.*

@Composable
internal fun ScreenHeading(title: String, subtitle: String) {
    BladeSectionTitle(title = title, subtitle = subtitle.takeIf { it.isNotBlank() })
}

@Composable
internal fun BarberCard(content: @Composable ColumnScope.() -> Unit) {
    BladeCard(content = content)
}

@Composable
internal fun BarberInput(value: String, onValueChange: (String) -> Unit, label: String, readOnly: Boolean = false, minLines: Int = 1, isPassword: Boolean = false) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label, fontSize = 12.sp) },
        modifier = Modifier.fillMaxWidth(),
        readOnly = readOnly,
        minLines = minLines,
        singleLine = minLines == 1 && !isPassword,
        visualTransformation = if (isPassword) androidx.compose.ui.text.input.PasswordVisualTransformation() else androidx.compose.ui.text.input.VisualTransformation.None,
        shape = RoundedCornerShape(14.dp),
        colors = bladeTextFieldColors()
    )
}

@Composable
internal fun GoldButton(text: String, enabled: Boolean = true, onClick: () -> Unit) {
    BladePrimaryButton(text = text, onClick = onClick, enabled = enabled, modifier = Modifier.fillMaxWidth())
}

@Composable
internal fun InfoNotice(text: String) {
    BladeNoticeBanner(text = text, tone = BladeTone.Info)
}

@Composable
internal fun Avatar(initial: String, size: Int = 42) {
    BladeAvatar(name = initial, size = size.dp)
}

@Composable
internal fun HistoryMetric(value: String, label: String, modifier: Modifier) {
    Column(modifier) {
        BladeCard(contentPadding = PaddingValues(14.dp), spacing = 4.dp) {
            Text(value, color = BladeGoldVariant, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
            Text(label, color = BladeTextSecondary, fontSize = 11.sp)
        }
    }
}
