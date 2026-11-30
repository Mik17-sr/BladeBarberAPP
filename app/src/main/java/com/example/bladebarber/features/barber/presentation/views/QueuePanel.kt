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
internal fun BarberQueueView(api: com.example.bladebarber.features.barber.data.datasources.remote.BarberApi? = null) {
    var rows by remember { mutableStateOf<List<Map<*, *>>>(emptyList()) }
    var error by remember { mutableStateOf<String?>(null) }
    var busy by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    suspend fun refresh() {
        if (api == null) return
        busy = true
        runCatching { api.queue() }.onSuccess {
            rows = (it["queue_entries"] as? List<*>)?.filterIsInstance<Map<*, *>>().orEmpty()
            error = null
        }.onFailure { error = it.message ?: "No se pudo cargar la fila." }
        busy = false
    }
    LaunchedEffect(api) { refresh() }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        ScreenHeading(stringResource(R.string.barber_nav_queue), stringResource(R.string.queue_management_subtitle))
        if (busy) LinearProgressIndicator(Modifier.fillMaxWidth())
        error?.let { Text(it, color = BladeError) }
        if (api == null) BarberCard {
            Text(stringResource(R.string.queue_not_active), color = BladeTextSecondary, fontSize = 13.sp, modifier = Modifier.fillMaxWidth().padding(vertical = 22.dp))
        }
        if (rows.isEmpty() && api != null && !busy) Text("La fila está vacía.", color = BladeTextSecondary)
        rows.forEach { row ->
            val id = (row["queue_entry_id"] as? Number)?.toInt() ?: return@forEach
            val status = row["status"]?.toString().orEmpty()
            BarberCard {
                Text("Turno ${row["position"] ?: "—"} · $status", color = BladeGold, fontWeight = FontWeight.Bold)
                Text((row["client"] as? Map<*, *>)?.get("name")?.toString() ?: "Cliente", color = BladeTextPrimary)
                Text((row["services"] as? List<*>)?.joinToString { (it as? Map<*, *>)?.get("name").toString() } ?: "", color = BladeTextSecondary)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (status == "waiting" || status == "assigned") Button(onClick = { scope.launch { busy = true; runCatching { api?.startTurn(id) }.onFailure { error = it.message }; refresh() } }) { Text("Iniciar") }
                    if (status == "in_service") Button(onClick = { scope.launch { busy = true; runCatching { api?.finishTurn(id, mapOf("payment_method" to "Cash")) }.onFailure { error = it.message }; refresh() } }) { Text("Finalizar") }
                    Button(onClick = { scope.launch { busy = true; runCatching { api?.cancelTurn(id) }.onFailure { error = it.message }; refresh() } }) { Text("Cancelar") }
                }
            }
        }
    }
}
