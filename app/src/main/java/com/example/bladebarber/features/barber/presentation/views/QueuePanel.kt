package com.example.bladebarber.features.barber.presentation.views

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.bladebarber.R
import com.example.bladebarber.core.theme.BladeGold
import com.example.bladebarber.core.theme.BladeGoldBrush
import com.example.bladebarber.core.theme.BladeGoldVariant
import com.example.bladebarber.core.theme.BladeSurfaceHigh
import com.example.bladebarber.core.theme.BladeTextPrimary
import com.example.bladebarber.core.theme.BladeTextSecondary
import com.example.bladebarber.features.barber.presentation.viewmodels.BarberQueueAction
import com.example.bladebarber.features.barber.presentation.viewmodels.BarberWorkflowViewModel
import com.example.bladebarber.features.shared.presentation.views.BladeCard
import com.example.bladebarber.features.shared.presentation.views.BladeEmptyState
import com.example.bladebarber.features.shared.presentation.views.BladeHeroHeader
import com.example.bladebarber.features.shared.presentation.views.BladeLoadingBar
import com.example.bladebarber.features.shared.presentation.views.BladeNoticeBanner
import com.example.bladebarber.features.shared.presentation.views.BladePrimaryButton
import com.example.bladebarber.features.shared.presentation.views.BladeSecondaryButton
import com.example.bladebarber.features.shared.presentation.views.BladeStatusPill
import com.example.bladebarber.features.shared.presentation.views.BladeTone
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
        BladeHeroHeader(
            title = stringResource(R.string.barber_nav_queue),
            subtitle = stringResource(R.string.queue_management_subtitle),
            icon = Icons.Default.Groups,
            trailing = {
                BladeStatusPill(text = rows.size.toString(), tone = BladeTone.Gold, icon = Icons.Default.Groups)
            }
        )
        if (busy) BladeLoadingBar()
        state.queueError?.let { BladeNoticeBanner(text = it, tone = BladeTone.Danger) }
        if (rows.isEmpty() && !busy) {
            BladeEmptyState(
                message = stringResource(R.string.barber_queue_empty),
                icon = Icons.Default.Groups
            )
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
            val statusTone = when (status) {
                "waiting" -> BladeTone.Warning
                "assigned" -> BladeTone.Info
                "in_service" -> BladeTone.Success
                else -> BladeTone.Neutral
            }
            val position = (row["position"] as? Number)?.toInt() ?: 0
            val clientName = (row["client"] as? Map<*, *>)?.get("name")?.toString()
                ?: stringResource(R.string.barber_queue_client_fallback)
            val servicesText = (row["services"] as? List<*>)
                ?.mapNotNull { (it as? Map<*, *>)?.get("name")?.toString() }
                ?.joinToString()
                .orEmpty()
            // Visual emphasis only: the client being served or the next in line.
            val prominent = status == "in_service" || nextTurnId?.toInt() == id

            BladeCard(highlighted = prominent, spacing = if (prominent) 14.dp else 10.dp) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    QueuePositionBadge(position = position, prominent = prominent)
                    Spacer(Modifier.width(14.dp))
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            stringResource(R.string.barber_queue_turn, position, statusLabel),
                            color = BladeGold,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            clientName,
                            color = BladeTextPrimary,
                            fontSize = if (prominent) 19.sp else 16.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (servicesText.isNotBlank()) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Default.ContentCut,
                                    contentDescription = null,
                                    tint = BladeGold.copy(alpha = 0.8f),
                                    modifier = Modifier.size(13.dp)
                                )
                                Spacer(Modifier.width(5.dp))
                                Text(
                                    servicesText,
                                    color = BladeTextSecondary,
                                    fontSize = 12.sp,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                    Spacer(Modifier.width(8.dp))
                    BladeStatusPill(text = statusLabel, tone = statusTone)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (status == "waiting" || status == "assigned") {
                        BladePrimaryButton(
                            text = stringResource(R.string.barber_queue_start),
                            enabled = !busy &&
                                nextTurnId?.toInt() == id &&
                                !barberHasActiveService &&
                                (assignedBarberId == null || assignedBarberId == state.barberId),
                            onClick = {
                                viewModel.performQueueAction(BarberQueueAction.StartTurn(id), actionError)
                            },
                            modifier = Modifier.weight(1f),
                            icon = Icons.Default.PlayArrow
                        )
                    }
                    if (status == "in_service") {
                        BladePrimaryButton(
                            text = stringResource(R.string.barber_queue_finish),
                            enabled = !busy,
                            onClick = {
                                viewModel.performQueueAction(BarberQueueAction.FinishTurn(id), actionError)
                            },
                            modifier = Modifier.weight(1f),
                            icon = Icons.Default.TaskAlt
                        )
                    }
                    if (status != "in_service") {
                        BladeSecondaryButton(
                            text = stringResource(R.string.barber_queue_cancel),
                            enabled = !busy,
                            onClick = {
                                viewModel.performQueueAction(BarberQueueAction.CancelTurn(id), actionError)
                            },
                            modifier = Modifier.weight(1f),
                            icon = Icons.Default.Close,
                            tone = BladeTone.Danger
                        )
                    }
                }
            }
        }
        BladeSecondaryButton(
            text = stringResource(R.string.barber_queue_refresh),
            enabled = !busy,
            onClick = { viewModel.loadQueue(loadError) },
            modifier = Modifier.fillMaxWidth(),
            icon = Icons.Default.Refresh
        )
    }
}

/** Circular turn number: solid gold for the prominent turn, outlined for the rest. */
@Composable
private fun QueuePositionBadge(position: Int, prominent: Boolean) {
    val size = if (prominent) 56.dp else 44.dp
    Box(
        Modifier
            .size(size)
            .then(
                if (prominent) Modifier.background(BladeGoldBrush, CircleShape)
                else Modifier
                    .background(BladeSurfaceHigh, CircleShape)
                    .border(1.dp, BladeGold.copy(alpha = 0.5f), CircleShape)
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            position.toString(),
            color = if (prominent) Color.Black else BladeGoldVariant,
            fontSize = if (prominent) 22.sp else 17.sp,
            fontWeight = FontWeight.ExtraBold
        )
    }
}
