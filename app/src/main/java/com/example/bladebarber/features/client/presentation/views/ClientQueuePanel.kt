package com.example.bladebarber.features.client.presentation.views

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material.icons.filled.GroupAdd
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.bladebarber.R
import com.example.bladebarber.core.theme.BladeBorder
import com.example.bladebarber.core.theme.BladeCardBg
import com.example.bladebarber.core.theme.BladeError
import com.example.bladebarber.core.theme.BladeGold
import com.example.bladebarber.core.theme.BladeGoldVariant
import com.example.bladebarber.core.theme.BladeSurfaceHigh
import com.example.bladebarber.core.theme.BladeTextPrimary
import com.example.bladebarber.core.theme.BladeTextSecondary
import com.example.bladebarber.features.client.data.models.ServiceDto
import com.example.bladebarber.features.client.presentation.viewmodels.ClientWorkflowViewModel
import com.example.bladebarber.features.shared.presentation.views.BladeHeroHeader
import com.example.bladebarber.features.shared.presentation.views.BladeInnerShape
import com.example.bladebarber.features.shared.presentation.views.BladeInsetRow
import com.example.bladebarber.features.shared.presentation.views.BladeLoadingBar
import com.example.bladebarber.features.shared.presentation.views.BladeNoticeBanner
import com.example.bladebarber.features.shared.presentation.views.BladePrimaryButton
import com.example.bladebarber.features.shared.presentation.views.BladeSecondaryButton
import com.example.bladebarber.features.shared.presentation.views.BladeSectionCard
import com.example.bladebarber.features.shared.presentation.views.BladeStatusPill
import com.example.bladebarber.features.shared.presentation.views.BladeTone
import kotlinx.coroutines.delay
import java.text.NumberFormat
import java.util.Locale

@Composable
fun ClientQueuePanel(viewModel: ClientWorkflowViewModel, onNavigate: (String) -> Unit) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val loadErrorMessage = stringResource(R.string.queue_panel_load_error)
    val joinErrorMessage = stringResource(R.string.queue_panel_join_error)
    val leaveErrorMessage = stringResource(R.string.queue_panel_leave_error)
    val currency = remember {
        NumberFormat.getCurrencyInstance(Locale.forLanguageTag("es-CO")).apply {
            maximumFractionDigits = 0
        }
    }
    var selectedServices by remember { mutableStateOf<Set<Int>>(emptySet()) }
    var showLeaveConfirmation by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.loadQueue(loadErrorMessage).join()
        while (true) {
            delay(30_000)
            viewModel.loadQueue(loadErrorMessage, showProgress = false, clearError = false).join()
        }
    }

    val dashboard = state.queueDashboard
    val queueStatus = state.queueStatus
    val loading = state.isQueueLoading
    val busy = state.isQueueBusy
    val error = state.queueError
    val activeEntry = queueStatus?.get("entry") as? Map<*, *>
    val hasActiveEntry = queueStatus?.get("active") == true && activeEntry != null
    val queueIsOpen = queueStatus?.get("queue_active") == true
    val canLeave = activeEntry?.get("status")?.toString() in setOf("waiting", "assigned")
    val services = dashboard?.services.orEmpty()
    val selectedServiceRows = services.filter { it.id in selectedServices }

    if (showLeaveConfirmation) {
        AlertDialog(
            onDismissRequest = { showLeaveConfirmation = false },
            containerColor = BladeCardBg,
            titleContentColor = BladeTextPrimary,
            textContentColor = BladeTextSecondary,
            icon = { Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = null, tint = BladeError) },
            title = { Text(stringResource(R.string.queue_panel_confirm_leave), fontWeight = FontWeight.Bold) },
            text = { Text(stringResource(R.string.queue_panel_leave_confirm)) },
            confirmButton = {
                TextButton(
                    enabled = !busy,
                    onClick = {
                        showLeaveConfirmation = false
                        viewModel.leaveQueue(leaveErrorMessage) {
                            selectedServices = emptySet()
                        }
                    }
                ) { Text(stringResource(R.string.queue_panel_leave), color = BladeError, fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { showLeaveConfirmation = false }) {
                    Text(stringResource(R.string.queue_panel_keep_place), color = BladeGold)
                }
            }
        )
    }

    Column(
        Modifier.fillMaxWidth().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        BladeHeroHeader(
            title = stringResource(R.string.queue_panel_title),
            subtitle = stringResource(R.string.queue_panel_explainer),
            icon = Icons.Default.Groups,
            footer = if (queueStatus != null) {
                {
                    BladeStatusPill(
                        text = stringResource(R.string.nav_queue) + " · " +
                            stringResource(if (queueIsOpen) R.string.queue_active else R.string.queue_inactive),
                        tone = if (queueIsOpen) BladeTone.Success else BladeTone.Neutral
                    )
                }
            } else null
        )
        if (loading) BladeLoadingBar()
        error?.let { BladeNoticeBanner(text = it, tone = BladeTone.Danger) }

        BladeSectionCard(
            title = stringResource(R.string.queue_panel_status_title),
            icon = Icons.Default.ConfirmationNumber,
            highlighted = hasActiveEntry
        ) {
            when {
                loading && queueStatus == null ->
                    Text(stringResource(R.string.queue_panel_loading), color = BladeTextSecondary, fontSize = 13.sp)
                hasActiveEntry -> {
                    val position = (activeEntry?.get("position") as? Number)?.toInt() ?: 0
                    val waitingCount = (queueStatus?.get("waiting_count") as? Number)?.toInt() ?: 0
                    val waitMinutes = (queueStatus?.get("estimated_wait_minutes") as? Number)?.toInt() ?: 0
                    val status = activeEntry?.get("status")?.toString()
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(
                                Brush.verticalGradient(
                                    listOf(BladeGold.copy(alpha = 0.16f), BladeSurfaceHigh.copy(alpha = 0.4f))
                                )
                            )
                            .border(1.dp, BladeGold.copy(alpha = 0.4f), RoundedCornerShape(18.dp))
                            .padding(vertical = 20.dp, horizontal = 16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            if (status == "in_service") {
                                stringResource(R.string.queue_panel_in_service)
                            } else {
                                stringResource(R.string.queue_panel_position, position)
                            },
                            color = BladeGoldVariant,
                            fontSize = 28.sp,
                            lineHeight = 34.sp,
                            fontWeight = FontWeight.ExtraBold,
                            textAlign = TextAlign.Center
                        )
                    }
                    BladeInsetRow {
                        Icon(Icons.Default.People, contentDescription = null, tint = BladeGold, modifier = Modifier.size(18.dp))
                        Text(
                            stringResource(R.string.queue_panel_waiting_count, waitingCount),
                            color = BladeTextPrimary,
                            fontSize = 13.sp,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (status != "in_service") {
                        BladeInsetRow {
                            Icon(Icons.Default.Timer, contentDescription = null, tint = BladeGold, modifier = Modifier.size(18.dp))
                            Text(
                                stringResource(R.string.queue_panel_estimated_wait, waitMinutes),
                                color = BladeTextPrimary,
                                fontSize = 13.sp,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                    val entryServices = (activeEntry?.get("services") as? List<*>)
                        ?.mapNotNull { (it as? Map<*, *>)?.get("name")?.toString() }
                        .orEmpty()
                    if (entryServices.isNotEmpty()) {
                        BladeInsetRow {
                            Icon(Icons.Default.ContentCut, contentDescription = null, tint = BladeGold, modifier = Modifier.size(18.dp))
                            Text(
                                entryServices.joinToString(),
                                color = BladeTextSecondary,
                                fontSize = 13.sp,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                    if (status != "in_service") {
                        BladeStatusPill(
                            text = if (status == "assigned") {
                                stringResource(R.string.queue_panel_assigned)
                            } else {
                                stringResource(R.string.queue_panel_waiting)
                            },
                            tone = if (status == "assigned") BladeTone.Info else BladeTone.Warning,
                            icon = Icons.Default.HourglassTop
                        )
                    }
                    if (canLeave) {
                        BladeSecondaryButton(
                            text = stringResource(R.string.queue_panel_leave),
                            enabled = !busy,
                            onClick = { showLeaveConfirmation = true },
                            icon = Icons.AutoMirrored.Filled.ExitToApp,
                            tone = BladeTone.Danger,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
                queueIsOpen ->
                    BladeNoticeBanner(text = stringResource(R.string.queue_panel_open), tone = BladeTone.Success)
                else -> {
                    BladeNoticeBanner(text = stringResource(R.string.queue_panel_not_open), tone = BladeTone.Info)
                    BladePrimaryButton(
                        text = stringResource(R.string.queue_panel_book_appointment),
                        onClick = { onNavigate("agenda") },
                        icon = Icons.Default.CalendarMonth,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        if (!hasActiveEntry && queueIsOpen) {
            BladeSectionCard(
                title = stringResource(R.string.queue_panel_services),
                icon = Icons.Default.ContentCut
            ) {
                if (services.isEmpty()) {
                    Text(stringResource(R.string.queue_panel_no_services), color = BladeTextSecondary, fontSize = 13.sp)
                } else {
                    services.forEach { service ->
                        QueueServiceChoice(
                            service = service,
                            selected = service.id in selectedServices,
                            priceLabel = "${currency.format(service.price)} · ${service.durationMinutes} min",
                            onSelected = { selected ->
                                selectedServices = if (selected) {
                                    selectedServices + service.id
                                } else {
                                    selectedServices - service.id
                                }
                            }
                        )
                    }
                    if (selectedServiceRows.isNotEmpty()) {
                        BladeStatusPill(
                            text = stringResource(
                                R.string.queue_panel_selection_summary,
                                selectedServiceRows.sumOf { it.durationMinutes },
                                currency.format(selectedServiceRows.sumOf { it.price })
                            ),
                            tone = BladeTone.Gold,
                            icon = Icons.Default.Timer
                        )
                    }
                }
                BladePrimaryButton(
                    text = stringResource(R.string.queue_panel_join),
                    enabled = !busy && !loading && selectedServices.isNotEmpty(),
                    onClick = {
                        viewModel.joinQueue(selectedServices.toList(), joinErrorMessage)
                    },
                    icon = Icons.Default.GroupAdd,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        BladeSecondaryButton(
            text = stringResource(R.string.queue_panel_refresh),
            enabled = !busy,
            onClick = { viewModel.loadQueue(loadErrorMessage) },
            icon = Icons.Default.Refresh,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun QueueServiceChoice(
    service: ServiceDto,
    selected: Boolean,
    priceLabel: String,
    onSelected: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(BladeInnerShape)
            .background(if (selected) BladeGold.copy(alpha = 0.10f) else BladeSurfaceHigh.copy(alpha = 0.45f))
            .border(1.dp, if (selected) BladeGold.copy(alpha = 0.7f) else BladeBorder, BladeInnerShape)
            .clickable { onSelected(!selected) }
            .padding(vertical = 6.dp, horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Checkbox(
            checked = selected,
            onCheckedChange = onSelected,
            colors = CheckboxDefaults.colors(
                checkedColor = BladeGold,
                uncheckedColor = BladeTextSecondary,
                checkmarkColor = Color.Black
            )
        )
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(service.name, color = BladeTextPrimary, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
            Text(priceLabel, color = if (selected) BladeGoldVariant else BladeTextSecondary, fontSize = 12.sp)
        }
        if (selected) {
            Icon(
                Icons.Default.ContentCut,
                contentDescription = null,
                tint = BladeGold,
                modifier = Modifier.padding(end = 10.dp).size(16.dp)
            )
        }
    }
}
