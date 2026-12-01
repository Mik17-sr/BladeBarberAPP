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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.bladebarber.R
import com.example.bladebarber.core.theme.BladeError
import com.example.bladebarber.core.theme.BladeGold
import com.example.bladebarber.core.theme.BladeTextPrimary
import com.example.bladebarber.core.theme.BladeTextSecondary
import com.example.bladebarber.features.barber.data.datasources.remote.BarberApi
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
internal fun BarberQueueView(api: BarberApi? = null) {
    var rows by remember { mutableStateOf<List<Map<*, *>>>(emptyList()) }
    var barberId by remember { mutableStateOf<Int?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    var busy by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val loadError = stringResource(R.string.barber_queue_load_error)
    val actionError = stringResource(R.string.barber_queue_action_error)

    suspend fun refresh(showProgress: Boolean = true, clearError: Boolean = true) {
        val barberApi = api ?: return
        if (showProgress) busy = true
        try {
            val response = barberApi.queue()
            rows = (response["queue_entries"] as? List<*>)
                ?.filterIsInstance<Map<*, *>>()
                .orEmpty()
            if (barberId == null) {
                val profile = barberApi.profile()["user"] as? Map<*, *>
                barberId = (profile?.get("user_id") as? Number)?.toInt()
            }
            if (clearError) error = null
        } catch (exception: CancellationException) {
            throw exception
        } catch (exception: Exception) {
            error = exception.message?.takeIf(String::isNotBlank) ?: loadError
        } finally {
            if (showProgress) busy = false
        }
    }

    fun performQueueAction(action: suspend () -> Any?) {
        scope.launch {
            if (busy) return@launch
            busy = true
            error = null
            try {
                action()
                refresh(showProgress = false, clearError = false)
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                error = exception.message?.takeIf(String::isNotBlank) ?: actionError
            } finally {
                busy = false
            }
        }
    }

    LaunchedEffect(api) {
        refresh()
        while (true) {
            delay(30_000)
            refresh(showProgress = false, clearError = false)
        }
    }

    val nextTurnId = rows
        .filter { it["status"]?.toString() in setOf("waiting", "assigned") }
        .minByOrNull { (it["position"] as? Number)?.toInt() ?: Int.MAX_VALUE }
        ?.get("queue_entry_id") as? Number
    val barberHasActiveService = rows.any {
        it["status"]?.toString() == "in_service" &&
            (it["barber_id"] as? Number)?.toInt() == barberId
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
        error?.let { Text(it, color = BladeError) }
        if (api == null) {
            BarberCard {
                Text(
                    stringResource(R.string.queue_not_active),
                    color = BladeTextSecondary,
                    fontSize = 13.sp,
                    modifier = Modifier.fillMaxWidth().padding(vertical = 22.dp)
                )
            }
        } else if (rows.isEmpty() && !busy) {
            Text(stringResource(R.string.barber_queue_empty), color = BladeTextSecondary)
        }
        rows.forEach { row ->
            val id = (row["queue_entry_id"] as? Number)?.toInt() ?: return@forEach
            val status = row["status"]?.toString().orEmpty()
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
                                barberId != null &&
                                nextTurnId?.toInt() == id &&
                                !barberHasActiveService &&
                                ((row["barber_id"] as? Number)?.toInt() == null ||
                                    (row["barber_id"] as? Number)?.toInt() == barberId),
                            onClick = {
                                val barberApi = api ?: return@Button
                                performQueueAction { barberApi.startTurn(id) }
                            }
                        ) {
                            Text(stringResource(R.string.barber_queue_start))
                        }
                    }
                    if (status == "in_service") {
                        Button(
                            enabled = !busy,
                            onClick = {
                                val barberApi = api ?: return@Button
                                performQueueAction {
                                    barberApi.finishTurn(id, mapOf("payment_method" to "Cash"))
                                }
                            }
                        ) {
                            Text(stringResource(R.string.barber_queue_finish))
                        }
                    }
                    if (status != "in_service") {
                        OutlinedButton(
                            enabled = !busy,
                            onClick = {
                                val barberApi = api ?: return@OutlinedButton
                                performQueueAction { barberApi.cancelTurn(id) }
                            }
                        ) {
                            Text(stringResource(R.string.barber_queue_cancel))
                        }
                    }
                }
            }
        }
        if (api != null) {
            OutlinedButton(
                enabled = !busy,
                onClick = { scope.launch { refresh() } },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(stringResource(R.string.barber_queue_refresh))
            }
        }
    }
}
