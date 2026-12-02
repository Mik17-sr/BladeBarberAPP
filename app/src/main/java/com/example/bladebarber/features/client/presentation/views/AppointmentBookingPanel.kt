package com.example.bladebarber.features.client.presentation.views

import android.app.DatePickerDialog
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material.icons.filled.EditCalendar
import androidx.compose.material.icons.filled.EventAvailable
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Redeem
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.bladebarber.R
import com.example.bladebarber.core.theme.BladeBorder
import com.example.bladebarber.core.theme.BladeGold
import com.example.bladebarber.core.theme.BladeGoldVariant
import com.example.bladebarber.core.theme.BladeSuccess
import com.example.bladebarber.core.theme.BladeSurfaceHigh
import com.example.bladebarber.core.theme.BladeTextMuted
import com.example.bladebarber.core.theme.BladeTextPrimary
import com.example.bladebarber.core.theme.BladeTextSecondary
import com.example.bladebarber.features.client.data.models.AppointmentDto
import com.example.bladebarber.features.client.data.models.ClientDashboardDto
import com.example.bladebarber.features.client.data.models.GameRewardDto
import com.example.bladebarber.features.client.presentation.viewmodels.ClientWorkflowViewModel
import com.example.bladebarber.features.shared.presentation.views.BladeAvatar
import com.example.bladebarber.features.shared.presentation.views.BladeChoiceChip
import com.example.bladebarber.features.shared.presentation.views.BladeDivider
import com.example.bladebarber.features.shared.presentation.views.BladeHeroHeader
import com.example.bladebarber.features.shared.presentation.views.BladeInfoRow
import com.example.bladebarber.features.shared.presentation.views.BladeInnerShape
import com.example.bladebarber.features.shared.presentation.views.BladeLoadingBar
import com.example.bladebarber.features.shared.presentation.views.BladeNoticeBanner
import com.example.bladebarber.features.shared.presentation.views.BladePrimaryButton
import com.example.bladebarber.features.shared.presentation.views.BladeSecondaryButton
import com.example.bladebarber.features.shared.presentation.views.BladeSectionCard
import com.example.bladebarber.features.shared.presentation.views.BladeStatusPill
import com.example.bladebarber.features.shared.presentation.views.BladeTone
import com.example.bladebarber.features.shared.presentation.views.localizedDataFieldLabel
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AppointmentBookingPanel(
    dashboard: ClientDashboardDto?,
    rewards: List<GameRewardDto>,
    viewModel: ClientWorkflowViewModel,
    busy: Boolean,
    appointment: AppointmentDto? = null,
    onBook: (Map<String, Any?>) -> Unit
) {
    val context = LocalContext.current
    val workflowState by viewModel.state.collectAsStateWithLifecycle()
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
    val availableSlots = workflowState.availableSlots
    val loadingSlots = workflowState.isLoadingSlots
    val slotError = workflowState.slotError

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
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        BladeHeroHeader(
            title = stringResource(
                if (appointment == null) R.string.booking_flow_title
                else R.string.booking_reschedule_title
            ),
            subtitle = stringResource(
                if (appointment == null) R.string.booking_flow_help
                else R.string.booking_reschedule_help
            ),
            icon = if (appointment == null) Icons.Default.CalendarMonth else Icons.Default.EditCalendar
        )

        BladeSectionCard(
            title = stringResource(R.string.booking_flow_services),
            icon = Icons.Default.ContentCut,
            trailing = if (selectedServiceIds.isNotEmpty()) {
                { BladeStatusPill(text = selectedServiceIds.size.toString(), tone = BladeTone.Gold) }
            } else null
        ) {
            if (dashboard?.services.isNullOrEmpty()) {
                Text(stringResource(R.string.booking_no_services), color = BladeTextSecondary, fontSize = 13.sp)
            } else {
                dashboard?.services.orEmpty().forEach { service ->
                    val selected = service.id in selectedServiceIds
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(BladeInnerShape)
                            .background(
                                if (selected) BladeGold.copy(alpha = 0.10f)
                                else BladeSurfaceHigh.copy(alpha = 0.45f)
                            )
                            .border(
                                1.dp,
                                if (selected) BladeGold.copy(alpha = 0.7f) else BladeBorder,
                                BladeInnerShape
                            )
                            .clickable(enabled = appointment == null) {
                                selectedServiceIds = if (selected) {
                                    selectedServiceIds - service.id
                                } else {
                                    selectedServiceIds + service.id
                                }
                                selectedTime = null
                                viewModel.clearAvailableSlots()
                            }
                            .padding(vertical = 6.dp, horizontal = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = selected,
                            enabled = appointment == null,
                            colors = CheckboxDefaults.colors(
                                checkedColor = BladeGold,
                                uncheckedColor = BladeTextSecondary,
                                checkmarkColor = androidx.compose.ui.graphics.Color.Black,
                                disabledCheckedColor = BladeGold.copy(alpha = 0.5f)
                            ),
                            onCheckedChange = { checked ->
                                selectedServiceIds = if (checked) {
                                    selectedServiceIds + service.id
                                } else {
                                    selectedServiceIds - service.id
                                }
                                selectedTime = null
                                viewModel.clearAvailableSlots()
                            }
                        )
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                service.name,
                                color = BladeTextPrimary,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 14.sp
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                androidx.compose.material3.Icon(
                                    Icons.Default.Timer,
                                    contentDescription = null,
                                    tint = BladeTextMuted,
                                    modifier = Modifier.size(12.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    "${service.durationMinutes} min",
                                    color = BladeTextSecondary,
                                    fontSize = 12.sp
                                )
                            }
                        }
                        Text(
                            currency.format(service.price),
                            color = if (selected) BladeGoldVariant else BladeGold,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            modifier = Modifier.padding(end = 10.dp)
                        )
                    }
                }
            }
        }

        BladeSectionCard(
            title = stringResource(R.string.booking_flow_barber),
            icon = Icons.Default.Face
        ) {
            if (dashboard?.barbers.isNullOrEmpty()) {
                Text(stringResource(R.string.booking_no_barbers), color = BladeTextSecondary, fontSize = 13.sp)
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    dashboard?.barbers.orEmpty().forEach { barber ->
                        val selected = selectedBarberId == barber.id
                        Column(
                            modifier = Modifier
                                .width(92.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(
                                    if (selected) BladeGold.copy(alpha = 0.12f)
                                    else BladeSurfaceHigh.copy(alpha = 0.45f)
                                )
                                .border(
                                    1.dp,
                                    if (selected) BladeGold else BladeBorder,
                                    RoundedCornerShape(16.dp)
                                )
                                .clickable {
                                    selectedBarberId = barber.id
                                    selectedTime = null
                                    viewModel.clearAvailableSlots()
                                }
                                .padding(vertical = 12.dp, horizontal = 6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            BladeAvatar(name = barber.user.name, size = 48.dp, filled = selected)
                            Text(
                                barber.user.name,
                                color = if (selected) BladeGoldVariant else BladeTextPrimary,
                                fontSize = 12.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        BladeSectionCard(
            title = stringResource(R.string.booking_flow_date_time),
            icon = Icons.Default.Schedule
        ) {
            BladeSecondaryButton(
                text = if (selectedDate.isBlank()) stringResource(R.string.booking_choose_date_button)
                else formatBookingDate(selectedDate),
                icon = Icons.Default.CalendarMonth,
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
                            viewModel.clearAvailableSlots()
                        },
                        calendar.get(Calendar.YEAR),
                        calendar.get(Calendar.MONTH),
                        calendar.get(Calendar.DAY_OF_MONTH)
                    ).apply {
                        datePicker.minDate = Calendar.getInstance().timeInMillis
                    }.show()
                },
                modifier = Modifier.fillMaxWidth()
            )
            BladePrimaryButton(
                text = stringResource(R.string.booking_find_times),
                icon = Icons.Default.Search,
                enabled = !busy && !loadingSlots && canFindSlots,
                onClick = {
                    val barberId = selectedBarberId ?: return@BladePrimaryButton
                    selectedTime = null
                    viewModel.loadAvailableSlots(
                        date = selectedDate,
                        barberId = barberId,
                        appointmentId = appointment?.id,
                        durationMinutes = duration
                    )
                },
                modifier = Modifier.fillMaxWidth()
            )
            if (loadingSlots) BladeLoadingBar()
            slotError?.let { BladeNoticeBanner(text = it, tone = BladeTone.Danger) }
            when {
                !loadingSlots && availableSlots.isEmpty() && canFindSlots && slotError == null ->
                    BladeNoticeBanner(text = stringResource(R.string.booking_no_times), tone = BladeTone.Info)
                availableSlots.isNotEmpty() ->
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        availableSlots.forEach { time ->
                            BladeChoiceChip(
                                text = formatBookingTime(time),
                                selected = selectedTime == time,
                                onClick = { selectedTime = time },
                                icon = Icons.Default.Schedule
                            )
                        }
                    }
            }
        }

        if (appointment == null && rewards.isNotEmpty()) {
            BladeSectionCard(
                title = stringResource(R.string.game_booking_reward_title),
                subtitle = stringResource(R.string.game_booking_reward_description),
                icon = Icons.Default.Redeem,
                accent = BladeSuccess
            ) {
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    BladeChoiceChip(
                        text = stringResource(R.string.game_booking_no_reward),
                        selected = selectedRewardId == null,
                        onClick = { selectedRewardId = null }
                    )
                    rewards.forEach { reward ->
                        BladeChoiceChip(
                            text = stringResource(
                                R.string.game_booking_apply_reward,
                                reward.amount,
                                reward.expiresAt.take(10)
                            ),
                            selected = selectedRewardId == reward.id,
                            onClick = { selectedRewardId = reward.id },
                            icon = Icons.Default.Redeem
                        )
                    }
                }
            }
        }

        if (selectedServices.isNotEmpty()) {
            BladeSectionCard(
                title = stringResource(R.string.booking_review_title),
                icon = Icons.AutoMirrored.Filled.ReceiptLong,
                highlighted = true
            ) {
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    selectedServices.forEach {
                        BladeStatusPill(text = it.name, tone = BladeTone.Gold, icon = Icons.Default.ContentCut)
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    androidx.compose.material3.Icon(
                        Icons.Default.Timer,
                        contentDescription = null,
                        tint = BladeGold.copy(alpha = 0.85f),
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(
                        stringResource(R.string.booking_duration_summary, displayDuration),
                        color = BladeTextSecondary,
                        fontSize = 13.sp
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    androidx.compose.material3.Icon(
                        Icons.Default.Redeem,
                        contentDescription = null,
                        tint = if (discount > 0) BladeSuccess else BladeGold.copy(alpha = 0.85f),
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(
                        stringResource(
                            R.string.booking_total_summary,
                            currency.format(displaySubtotal),
                            currency.format(discount),
                            currency.format(displayTotal)
                        ),
                        color = if (discount > 0) BladeSuccess else BladeTextSecondary,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp,
                        lineHeight = 18.sp,
                        modifier = Modifier.weight(1f)
                    )
                }
                BladeDivider()
                BladeInfoRow(
                    label = localizedDataFieldLabel("total"),
                    value = currency.format(displayTotal),
                    icon = Icons.Default.Payments,
                    valueColor = BladeGoldVariant,
                    emphasize = true
                )
            }
        }

        BladePrimaryButton(
            text = stringResource(
                if (appointment == null) R.string.booking_confirm_button
                else R.string.booking_reschedule_button
            ),
            icon = if (appointment == null) Icons.Default.CheckCircle else Icons.Default.EventAvailable,
            enabled = !busy && canBook,
            onClick = {
                val barberId = selectedBarberId ?: return@BladePrimaryButton
                val time = selectedTime ?: return@BladePrimaryButton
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
        )
        if (busy) BladeLoadingBar()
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
