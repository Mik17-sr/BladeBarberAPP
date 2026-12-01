package com.example.bladebarber.features.client.presentation.views

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.bladebarber.R
import com.example.bladebarber.core.theme.BladeError
import com.example.bladebarber.core.theme.BladeGold
import com.example.bladebarber.core.theme.BladeSuccess
import com.example.bladebarber.core.theme.BladeTextPrimary
import com.example.bladebarber.core.theme.BladeTextSecondary
import com.example.bladebarber.features.client.data.datasources.remote.ClientApi
import com.example.bladebarber.features.client.data.models.ClientDashboardDto
import com.example.bladebarber.features.client.data.models.ServiceDto
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Locale

@Composable
fun ClientQueuePanel(api: ClientApi, onNavigate: (String) -> Unit) {
    val scope = rememberCoroutineScope()
    val loadErrorMessage = stringResource(R.string.queue_panel_load_error)
    val joinErrorMessage = stringResource(R.string.queue_panel_join_error)
    val leaveErrorMessage = stringResource(R.string.queue_panel_leave_error)
    val currency = remember {
        NumberFormat.getCurrencyInstance(Locale.forLanguageTag("es-CO")).apply {
            maximumFractionDigits = 0
        }
    }
    var dashboard by remember { mutableStateOf<ClientDashboardDto?>(null) }
    var queueStatus by remember { mutableStateOf<Map<String, Any?>?>(null) }
    var selectedServices by remember { mutableStateOf<Set<Int>>(emptySet()) }
    var loading by remember { mutableStateOf(true) }
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var showLeaveConfirmation by remember { mutableStateOf(false) }

    suspend fun refresh(showProgress: Boolean = true, clearError: Boolean = true) {
        if (showProgress) loading = true
        try {
            val freshDashboard = api.getDashboard()
            val freshQueueStatus = api.myQueueEntry()
            dashboard = freshDashboard
            queueStatus = freshQueueStatus
            if (clearError) error = null
        } catch (exception: CancellationException) {
            throw exception
        } catch (exception: Exception) {
            error = exception.message?.takeIf(String::isNotBlank) ?: loadErrorMessage
        } finally {
            loading = false
        }
    }

    LaunchedEffect(Unit) {
        refresh()
        while (true) {
            delay(30_000)
            refresh(showProgress = false)
        }
    }

    val activeEntry = queueStatus?.get("entry") as? Map<*, *>
    val hasActiveEntry = queueStatus?.get("active") == true && activeEntry != null
    val queueIsOpen = queueStatus?.get("queue_active") == true
    val canLeave = activeEntry?.get("status")?.toString() in setOf("waiting", "assigned")
    val services = dashboard?.services.orEmpty()
    val selectedServiceRows = services.filter { it.id in selectedServices }

    if (showLeaveConfirmation) {
        AlertDialog(
            onDismissRequest = { showLeaveConfirmation = false },
            title = { Text(stringResource(R.string.queue_panel_confirm_leave)) },
            text = { Text(stringResource(R.string.queue_panel_leave_confirm)) },
            confirmButton = {
                TextButton(
                    enabled = !busy,
                    onClick = {
                        showLeaveConfirmation = false
                        scope.launch {
                            busy = true
                            try {
                                api.leaveQueue()
                                selectedServices = emptySet()
                                refresh(showProgress = false, clearError = false)
                            } catch (exception: CancellationException) {
                                throw exception
                            } catch (exception: Exception) {
                                error = exception.message
                                    ?.takeIf(String::isNotBlank)
                                    ?: leaveErrorMessage
                            } finally {
                                busy = false
                            }
                        }
                    }
                ) { Text(stringResource(R.string.queue_panel_leave)) }
            },
            dismissButton = {
                TextButton(onClick = { showLeaveConfirmation = false }) {
                    Text(stringResource(R.string.queue_panel_keep_place))
                }
            }
        )
    }

    Column(
        Modifier.fillMaxWidth().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            stringResource(R.string.queue_panel_title),
            color = BladeTextPrimary,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold
        )
        Text(stringResource(R.string.queue_panel_explainer), color = BladeTextSecondary)
        if (loading) LinearProgressIndicator(Modifier.fillMaxWidth())
        error?.let { Text(it, color = BladeError, fontSize = 13.sp) }

        SectionCard(stringResource(R.string.queue_panel_status_title)) {
            when {
                loading && queueStatus == null ->
                    Text(stringResource(R.string.queue_panel_loading), color = BladeTextSecondary)
                hasActiveEntry -> {
                    val position = (activeEntry?.get("position") as? Number)?.toInt() ?: 0
                    val waitingCount = (queueStatus?.get("waiting_count") as? Number)?.toInt() ?: 0
                    val waitMinutes = (queueStatus?.get("estimated_wait_minutes") as? Number)?.toInt() ?: 0
                    val status = activeEntry?.get("status")?.toString()
                    Text(
                        if (status == "in_service") {
                            stringResource(R.string.queue_panel_in_service)
                        } else {
                            stringResource(R.string.queue_panel_position, position)
                        },
                        color = BladeGold,
                        fontSize = 30.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        stringResource(R.string.queue_panel_waiting_count, waitingCount),
                        color = BladeTextPrimary
                    )
                    if (status != "in_service") {
                        Text(
                            stringResource(R.string.queue_panel_estimated_wait, waitMinutes),
                            color = BladeTextSecondary
                        )
                    }
                    val entryServices = (activeEntry?.get("services") as? List<*>)
                        ?.mapNotNull { (it as? Map<*, *>)?.get("name")?.toString() }
                        .orEmpty()
                    if (entryServices.isNotEmpty()) {
                        Text(entryServices.joinToString(), color = BladeTextSecondary)
                    }
                    if (status != "in_service") {
                        Text(
                            if (status == "assigned") {
                                stringResource(R.string.queue_panel_assigned)
                            } else {
                                stringResource(R.string.queue_panel_waiting)
                            },
                            color = BladeTextSecondary
                        )
                    }
                    if (canLeave) {
                        OutlinedButton(
                            enabled = !busy,
                            onClick = { showLeaveConfirmation = true },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(stringResource(R.string.queue_panel_leave))
                        }
                    }
                }
                queueIsOpen ->
                    Text(stringResource(R.string.queue_panel_open), color = BladeSuccess)
                else -> {
                    Text(stringResource(R.string.queue_panel_not_open), color = BladeTextSecondary)
                    Button(
                        onClick = { onNavigate("agenda") },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(stringResource(R.string.queue_panel_book_appointment))
                    }
                }
            }
        }

        if (!hasActiveEntry && queueIsOpen) {
            SectionCard(stringResource(R.string.queue_panel_services)) {
                if (services.isEmpty()) {
                    Text(stringResource(R.string.queue_panel_no_services), color = BladeTextSecondary)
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
                        Text(
                            stringResource(
                                R.string.queue_panel_selection_summary,
                                selectedServiceRows.sumOf { it.durationMinutes },
                                currency.format(selectedServiceRows.sumOf { it.price })
                            ),
                            color = BladeTextSecondary
                        )
                    }
                }
                Button(
                    enabled = !busy && !loading && selectedServices.isNotEmpty(),
                    onClick = {
                        scope.launch {
                            busy = true
                            error = null
                            try {
                                api.joinQueue(mapOf("services" to selectedServices.toList()))
                                refresh(showProgress = false, clearError = false)
                            } catch (exception: CancellationException) {
                                throw exception
                            } catch (exception: Exception) {
                                error = exception.message
                                    ?.takeIf(String::isNotBlank)
                                    ?: joinErrorMessage
                            } finally {
                                busy = false
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(stringResource(R.string.queue_panel_join))
                }
            }
        }

        OutlinedButton(
            enabled = !busy,
            onClick = { scope.launch { refresh() } },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(stringResource(R.string.queue_panel_refresh))
        }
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
            .clickable { onSelected(!selected) }
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Checkbox(checked = selected, onCheckedChange = onSelected)
        Column(Modifier.weight(1f)) {
            Text(service.name, color = BladeTextPrimary, fontWeight = FontWeight.SemiBold)
            Text(priceLabel, color = BladeTextSecondary, fontSize = 13.sp)
        }
    }
}
