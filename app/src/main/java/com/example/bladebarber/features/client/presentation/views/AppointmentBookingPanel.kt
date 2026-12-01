package com.example.bladebarber.features.client.presentation.views

import android.app.DatePickerDialog
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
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
import com.example.bladebarber.features.client.data.models.AppointmentDto
import com.example.bladebarber.features.client.data.models.GameRewardDto
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@Composable
fun AppointmentBookingPanel(
    dashboard: ClientDashboardDto?,
    rewards: List<GameRewardDto>,
    api: ClientApi,
    busy: Boolean,
    appointment: AppointmentDto? = null,
    onBook: (Map<String, Any?>) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val currency = remember {
        NumberFormat.getCurrencyInstance(Locale.forLanguageTag("es-CO")).apply {
            maximumFractionDigits = 0
        }
    }
    var selectedServiceIds by remember(appointment?.id) {
        mutableStateOf(appointment?.services?.map { it.id }?.toSet().orEmpty())
    }
    var selectedBarberId by remember(appointment?.id) {
        mutableStateOf(appointment?.barberId)
    }
    var selectedDate by remember(appointment?.id) {
        mutableStateOf(appointment?.date.orEmpty())
    }
    var selectedTime by remember(appointment?.id) { mutableStateOf<String?>(null) }
    var selectedRewardId by remember(appointment?.id) { mutableStateOf<Int?>(null) }
    var availableSlots by remember(appointment?.id) { mutableStateOf<List<String>>(emptyList()) }
    var loadingSlots by remember(appointment?.id) { mutableStateOf(false) }
    var slotError by remember(appointment?.id) { mutableStateOf<String?>(null) }

    val selectedServices = dashboard?.services.orEmpty().filter {
        it.id in selectedServiceIds
    }
    val subtotal = selectedServices.sumOf { it.price }
    val duration = selectedServices.sumOf { it.durationMinutes }
    val selectedReward = rewards.firstOrNull { it.id == selectedRewardId }
    val displaySubtotal = appointment?.subtotal ?: subtotal
    val discount = appointment?.discount ?: minOf(subtotal, selectedReward?.amount ?: 0.0)
    val displayTotal = appointment?.total ?: subtotal - discount
    val displayDuration = appointment?.durationMinutes ?: duration
    val canFindSlots = selectedServiceIds.isNotEmpty() &&
        selectedBarberId != null && selectedDate.isNotBlank()
    val canBook = canFindSlots && selectedTime != null && availableSlots.contains(selectedTime)

    Column(
        Modifier.fillMaxWidth().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            stringResource(
                if (appointment == null) R.string.booking_flow_title
                else R.string.booking_reschedule_title
            ),
            color = BladeTextPrimary,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            stringResource(
                if (appointment == null) R.string.booking_flow_help
                else R.string.booking_reschedule_help
            ),
            color = BladeTextSecondary
        )

        SectionCard(stringResource(R.string.booking_flow_services)) {
            if (dashboard?.services.isNullOrEmpty()) {
                Text(stringResource(R.string.booking_no_services), color = BladeTextSecondary)
            } else {
                dashboard?.services.orEmpty().forEach { service ->
                    val selected = service.id in selectedServiceIds
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(enabled = appointment == null) {
                                selectedServiceIds = if (selected) {
                                    selectedServiceIds - service.id
                                } else {
                                    selectedServiceIds + service.id
                                }
                                selectedTime = null
                                availableSlots = emptyList()
                                slotError = null
                            }
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = selected,
                            enabled = appointment == null,
                            onCheckedChange = { checked ->
                                selectedServiceIds = if (checked) {
                                    selectedServiceIds + service.id
                                } else {
                                    selectedServiceIds - service.id
                                }
                                selectedTime = null
                                availableSlots = emptyList()
                                slotError = null
                            }
                        )
                        Column(Modifier.weight(1f)) {
                            Text(service.name, color = BladeTextPrimary, fontWeight = FontWeight.SemiBold)
                            Text(
                                "${currency.format(service.price)} · ${service.durationMinutes} min",
                                color = BladeTextSecondary,
                                fontSize = 13.sp
                            )
                        }
                    }
                }
            }
        }

        SectionCard(stringResource(R.string.booking_flow_barber)) {
            if (dashboard?.barbers.isNullOrEmpty()) {
                Text(stringResource(R.string.booking_no_barbers), color = BladeTextSecondary)
            } else {
                dashboard?.barbers.orEmpty().forEach { barber ->
                    FilterChip(
                        selected = selectedBarberId == barber.id,
                        onClick = {
                            selectedBarberId = barber.id
                            selectedTime = null
                            availableSlots = emptyList()
                            slotError = null
                        },
                        label = { Text(barber.user.name) }
                    )
                }
            }
        }

        SectionCard(stringResource(R.string.booking_flow_date_time)) {
            OutlinedButton(
                enabled = !busy && !loadingSlots,
                onClick = {
                    val calendar = Calendar.getInstance()
                    if (selectedDate.isNotBlank()) {
                        selectedDate.split("-").takeIf { it.size == 3 }?.let { parts ->
                            val year = parts[0].toIntOrNull()
                            val month = parts[1].toIntOrNull()
                            val day = parts[2].toIntOrNull()
                            if (year != null && month != null && day != null) {
                                calendar.set(year, month - 1, day)
                            }
                        }
                    }
                    DatePickerDialog(
                        context,
                        { _, year, month, day ->
                            selectedDate = "%04d-%02d-%02d".format(year, month + 1, day)
                            selectedTime = null
                            availableSlots = emptyList()
                            slotError = null
                        },
                        calendar.get(Calendar.YEAR),
                        calendar.get(Calendar.MONTH),
                        calendar.get(Calendar.DAY_OF_MONTH)
                    ).apply {
                        datePicker.minDate = Calendar.getInstance().timeInMillis
                    }.show()
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    if (selectedDate.isBlank()) stringResource(R.string.booking_choose_date_button)
                    else formatBookingDate(selectedDate)
                )
            }
            Button(
                enabled = !busy && !loadingSlots && canFindSlots,
                onClick = {
                    val barberId = selectedBarberId ?: return@Button
                    loadingSlots = true
                    slotError = null
                    selectedTime = null
                    availableSlots = emptyList()
                    scope.launch {
                        try {
                            availableSlots = api.availableSlots(
                                date = selectedDate,
                                barberId = barberId,
                                appointmentId = appointment?.id,
                                durationMinutes = duration
                            ).filter { it["available"] == true }
                                .mapNotNull { it["time"]?.toString() }
                        } catch (exception: CancellationException) {
                            throw exception
                        } catch (exception: Exception) {
                            slotError = exception.message
                                ?: context.getString(R.string.booking_slots_failed)
                        } finally {
                            loadingSlots = false
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(stringResource(R.string.booking_find_times))
            }
            if (loadingSlots) LinearProgressIndicator(Modifier.fillMaxWidth())
            slotError?.let { Text(it, color = BladeError, fontSize = 13.sp) }
            when {
                !loadingSlots && availableSlots.isEmpty() && canFindSlots && slotError == null ->
                    Text(stringResource(R.string.booking_no_times), color = BladeTextSecondary)
                availableSlots.isNotEmpty() ->
                    availableSlots.chunked(3).forEach { row ->
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            row.forEach { time ->
                                FilterChip(
                                    selected = selectedTime == time,
                                    onClick = { selectedTime = time },
                                    label = { Text(formatBookingTime(time)) }
                                )
                            }
                        }
                    }
            }
        }

        if (appointment == null && rewards.isNotEmpty()) {
            SectionCard(stringResource(R.string.game_booking_reward_title)) {
                Text(
                    stringResource(R.string.game_booking_reward_description),
                    color = BladeTextSecondary
                )
                FilterChip(
                    selected = selectedRewardId == null,
                    onClick = { selectedRewardId = null },
                    label = { Text(stringResource(R.string.game_booking_no_reward)) }
                )
                rewards.forEach { reward ->
                    FilterChip(
                        selected = selectedRewardId == reward.id,
                        onClick = { selectedRewardId = reward.id },
                        label = {
                            Text(
                                stringResource(
                                    R.string.game_booking_apply_reward,
                                    reward.amount,
                                    reward.expiresAt.take(10)
                                )
                            )
                        }
                    )
                }
            }
        }

        if (selectedServices.isNotEmpty()) {
            SectionCard(stringResource(R.string.booking_review_title)) {
                Text(selectedServices.joinToString { it.name }, color = BladeTextPrimary)
                Text(
                    stringResource(R.string.booking_duration_summary, displayDuration),
                    color = BladeTextSecondary
                )
                Text(
                    stringResource(
                        R.string.booking_total_summary,
                        currency.format(displaySubtotal),
                        currency.format(discount),
                        currency.format(displayTotal)
                    ),
                    color = if (discount > 0) BladeSuccess else BladeGold,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Button(
            enabled = !busy && canBook,
            onClick = {
                val barberId = selectedBarberId ?: return@Button
                val time = selectedTime ?: return@Button
                onBook(
                    mapOf(
                        "services" to selectedServices.map { it.id },
                        "barber_id" to barberId,
                        "appointment_date" to selectedDate,
                        "appointment_time" to time,
                        "game_reward_id" to selectedRewardId
                    )
                )
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                stringResource(
                    if (appointment == null) R.string.booking_confirm_button
                    else R.string.booking_reschedule_button
                )
            )
        }
        if (busy) LinearProgressIndicator(Modifier.fillMaxWidth())
        Spacer(Modifier.height(8.dp))
    }
}

private fun formatBookingDate(isoDate: String): String = try {
    val parts = isoDate.split("-").map(String::toInt)
    val calendar = Calendar.getInstance().apply {
        set(parts[0], parts[1] - 1, parts[2])
    }
    SimpleDateFormat("EEE, d MMM yyyy", Locale.getDefault()).format(
        Date(calendar.timeInMillis)
    )
} catch (_: Exception) {
    isoDate
}

private fun formatBookingTime(time: String): String = try {
    val parsed = SimpleDateFormat("HH:mm", Locale.ROOT).parse(time)
    if (parsed == null) time
    else SimpleDateFormat("h:mm a", Locale.getDefault()).format(parsed)
} catch (_: Exception) {
    time
}
