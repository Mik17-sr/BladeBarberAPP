package com.example.bladebarber.features.barber.presentation.views

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.bladebarber.R
import com.example.bladebarber.core.theme.BladeError
import com.example.bladebarber.core.theme.BladeGold
import com.example.bladebarber.core.theme.BladeTextPrimary
import com.example.bladebarber.core.theme.BladeTextSecondary
import com.example.bladebarber.features.barber.presentation.viewmodels.BarberQueueAction
import com.example.bladebarber.features.barber.presentation.viewmodels.BarberWorkflowViewModel
import kotlinx.coroutines.delay

@Composable
internal fun BarberQueueView(viewModel: BarberWorkflowViewModel) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val loadError = stringResource(R.string.barber_queue_load_error)
    val actionError = stringResource(R.string.barber_queue_action_error)

    LaunchedEffect(Unit) {
        viewModel.loadQueue(loadError).join()
        while (true) {
            delay(30_000)
            viewModel.loadQueue(loadError, showProgress = false, clearError = false).join()
        }
    }

    val rows = state.queueRows
    val busy = state.isQueueLoading || state.isQueueBusy
    val nextTurnId = rows
        .filter { it["status"]?.toString() in setOf("waiting", "assigned") }
        .minByOrNull { (it["position"] as? Number)?.toInt() ?: Int.MAX_VALUE }
        ?.get("queue_entry_id") as? Number
    val barberHasActiveService = rows.any {
        it["status"]?.toString() == "in_service" &&
            (it["barber_id"] as? Number)?.toInt() == state.barberId
    }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        ScreenHeading(
            stringResource(R.string.barber_nav_queue),
            stringResource(R.string.queue_management_subtitle)
        )
        if (busy) LinearProgressIndicator(Modifier.fillMaxWidth())
        state.queueError?.let { Text(it, color = BladeError) }
        if (rows.isEmpty() && !busy) {
            Text(stringResource(R.string.barber_queue_empty), color = BladeTextSecondary)
        }
        rows.forEach { row ->
            val id = (row["queue_entry_id"] as? Number)?.toInt() ?: return@forEach
            val status = row["status"]?.toString().orEmpty()
            val assignedBarberId = (row["barber_id"] as? Number)?.toInt()
            val statusLabel = when (status) {
                "waiting" -> stringResource(R.string.barber_queue_status_waiting)
                "assigned" -> stringResource(R.string.barber_queue_status_assigned)
                "in_service" -> stringResource(R.string.barber_queue_status_in_service)
                else -> status
            }
            BarberCard {
                Text(
                    stringResource(
                        R.string.barber_queue_turn,
                        (row["position"] as? Number)?.toInt() ?: 0,
                        statusLabel
                    ),
                    color = BladeGold,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    (row["client"] as? Map<*, *>)?.get("name")?.toString()
                        ?: stringResource(R.string.barber_queue_client_fallback),
                    color = BladeTextPrimary
                )
                Text(
                    (row["services"] as? List<*>)
                        ?.mapNotNull { (it as? Map<*, *>)?.get("name")?.toString() }
                        ?.joinToString()
                        .orEmpty(),
                    color = BladeTextSecondary
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (status == "waiting" || status == "assigned") {
                        Button(
                            enabled = !busy &&
                                nextTurnId?.toInt() == id &&
                                !barberHasActiveService &&
                                (assignedBarberId == null || assignedBarberId == state.barberId),
                            onClick = {
                                viewModel.performQueueAction(BarberQueueAction.StartTurn(id), actionError)
                            }
                        ) {
                            Text(stringResource(R.string.barber_queue_start))
                        }
                    }
                    if (status == "in_service") {
                        Button(
                            enabled = !busy,
                            onClick = {
                                viewModel.performQueueAction(BarberQueueAction.FinishTurn(id), actionError)
                            }
                        ) {
                            Text(stringResource(R.string.barber_queue_finish))
                        }
                    }
                    if (status != "in_service") {
                        OutlinedButton(
                            enabled = !busy,
                            onClick = {
                                viewModel.performQueueAction(BarberQueueAction.CancelTurn(id), actionError)
                            }
                        ) {
                            Text(stringResource(R.string.barber_queue_cancel))
                        }
                    }
                }
            }
        }
        OutlinedButton(
            enabled = !busy,
            onClick = { viewModel.loadQueue(loadError) },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(stringResource(R.string.barber_queue_refresh))
        }
    }
}
