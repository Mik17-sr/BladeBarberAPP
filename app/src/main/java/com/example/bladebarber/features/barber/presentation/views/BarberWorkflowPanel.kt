package com.example.bladebarber.features.barber.presentation.views

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.EditCalendar
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.EventAvailable
import androidx.compose.material.icons.filled.EventBusy
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.NotificationsNone
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Sell
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.bladebarber.core.theme.BladeGold
import com.example.bladebarber.core.theme.BladeGoldVariant
import com.example.bladebarber.core.theme.BladeSuccess
import com.example.bladebarber.core.theme.BladeTextMuted
import com.example.bladebarber.core.theme.BladeTextPrimary
import com.example.bladebarber.core.theme.BladeTextSecondary
import com.example.bladebarber.features.barber.presentation.viewmodels.BarberWorkflowAction
import com.example.bladebarber.features.barber.presentation.viewmodels.BarberWorkflowViewModel
import com.example.bladebarber.features.shared.presentation.views.BladeAvatar
import com.example.bladebarber.features.shared.presentation.views.BladeCard
import com.example.bladebarber.features.shared.presentation.views.BladeEmptyState
import com.example.bladebarber.features.shared.presentation.views.BladeHeroHeader
import com.example.bladebarber.features.shared.presentation.views.BladeIconBadge
import com.example.bladebarber.features.shared.presentation.views.BladeInfoRow
import com.example.bladebarber.features.shared.presentation.views.BladeInsetRow
import com.example.bladebarber.features.shared.presentation.views.BladeLoadingBar
import com.example.bladebarber.features.shared.presentation.views.BladeNoticeBanner
import com.example.bladebarber.features.shared.presentation.views.BladePrimaryButton
import com.example.bladebarber.features.shared.presentation.views.BladeSecondaryButton
import com.example.bladebarber.features.shared.presentation.views.BladeSectionCard
import com.example.bladebarber.features.shared.presentation.views.BladeSectionTitle
import com.example.bladebarber.features.shared.presentation.views.BladeStatusPill
import com.example.bladebarber.features.shared.presentation.views.BladeTone
import com.example.bladebarber.features.shared.presentation.views.bladeTextFieldColors
import com.example.bladebarber.features.shared.presentation.views.bladeToneForStatus
import com.example.bladebarber.features.shared.presentation.views.formatCopAmount
import com.example.bladebarber.features.shared.presentation.views.localizedWorkflowMessage
import com.example.bladebarber.features.shared.presentation.views.ProfilePhotoEditor
import com.example.bladebarber.features.shared.presentation.views.DashboardActivityCard
import com.example.bladebarber.features.shared.presentation.views.DashboardActivityPoint
import com.example.bladebarber.features.shared.presentation.views.DashboardMetricCard
import com.example.bladebarber.R

@Composable
fun BarberWorkflowPanel(
    section: String,
    barberName: String,
    viewModel: BarberWorkflowViewModel
) {
    val uiState by viewModel.state.collectAsStateWithLifecycle()
    val data = uiState.data
    val loading = uiState.isLoading
    val busy = uiState.isBusy
    val error = uiState.errorMessage
    val message = uiState.message
    val context = LocalContext.current
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var specialty by remember { mutableStateOf("") }
    var bio by remember { mutableStateOf("") }
    var currentPassword by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }
    var confirmation by remember { mutableStateOf("") }
    var serviceName by remember { mutableStateOf("") }
    var serviceDescription by remember { mutableStateOf("") }
    var servicePrice by remember { mutableStateOf("") }
    var serviceDuration by remember { mutableStateOf("30") }
    var lunchDate by remember { mutableStateOf("") }
    var lunchTime by remember { mutableStateOf("12:00") }
    var noticeDate by remember { mutableStateOf("") }
    var noticeType by remember { mutableStateOf("other") }
    var noticeReason by remember { mutableStateOf("") }
    var affectedTime by remember { mutableStateOf("") }
    var rescheduleId by remember { mutableStateOf<Int?>(null) }
    var rescheduleDateTime by remember { mutableStateOf("") }
    var rescheduleReason by remember { mutableStateOf("") }

    fun perform(
        action: BarberWorkflowAction,
        reloadAfter: Boolean = true,
        onSuccess: () -> Unit = {}
    ) {
        viewModel.perform(
            action = action,
            section = section,
            lunchDate = lunchDate,
            reloadAfter = reloadAfter,
            onSuccess = onSuccess
        )
    }

    LaunchedEffect(section) { viewModel.load(section, lunchDate) }
    LaunchedEffect(section, data) {
        if (section == "EditProfile") {
            val user = (data as? Map<*, *>)?.get("user") as? Map<*, *>
            name = user?.get("name")?.toString().orEmpty()
            email = user?.get("email")?.toString().orEmpty()
            phone = user?.get("phone")?.toString().orEmpty()
            specialty = user?.get("specialty")?.toString().orEmpty()
            bio = user?.get("bio")?.toString().orEmpty()
        }
    }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        if (loading) BladeLoadingBar()
        error?.let { BladeNoticeBanner(text = localizedWorkflowMessage(it), tone = BladeTone.Danger) }
        message?.let { BladeNoticeBanner(text = localizedWorkflowMessage(it), tone = BladeTone.Success) }

        when (section) {
            "Today", "Appointments" -> {
                val dashboard = data as? Map<*, *>
                val appointmentsTodayCount =
                    dashboard?.get("appointments_today_count").asInt() ?: 0
                val rows = dashboard?.get("appointments_today").asMapList()
                val readyToServe = dashboard?.get("appointments_to_serve").asMapList()
                val services = dashboard?.get("services").asMapList()
                val activity = dashboard?.get("appointments_by_week").asMapList()
                    .mapNotNull { appointment ->
                        appointment["appointment_date"]?.toString()?.take(10)
                    }
                    .groupingBy { it }
                    .eachCount()
                    .toSortedMap()
                    .map { (date, count) -> DashboardActivityPoint(date.takeLast(5), count) }

                BladeHeroHeader(
                    title = stringResource(
                        R.string.workflow_barber_greeting,
                        barberName,
                        appointmentsTodayCount
                    ),
                    subtitle = stringResource(R.string.dashboard_overview),
                    icon = Icons.Default.ContentCut,
                    eyebrow = stringResource(
                        if (section == "Today") R.string.barber_nav_home else R.string.barber_nav_appointments
                    )
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    DashboardMetricCard(
                        stringResource(R.string.appointments_today),
                        appointmentsTodayCount.toString(),
                        Icons.Default.CalendarMonth,
                        Modifier.weight(1f)
                    )
                    DashboardMetricCard(
                        stringResource(R.string.dashboard_to_serve),
                        readyToServe.size.toString(),
                        Icons.Default.EventAvailable,
                        Modifier.weight(1f),
                        accent = BladeSuccess
                    )
                    DashboardMetricCard(
                        stringResource(R.string.barber_nav_services),
                        services.size.toString(),
                        Icons.Default.ContentCut,
                        Modifier.weight(1f)
                    )
                }
                DashboardActivityCard(
                    title = stringResource(R.string.dashboard_week_activity),
                    points = activity,
                    emptyMessage = stringResource(R.string.no_appointments_today)
                )
                BladeSectionTitle(
                    title = stringResource(R.string.appointments_today),
                    trailing = {
                        BladeStatusPill(text = rows.size.toString(), tone = BladeTone.Gold, icon = Icons.Default.Event)
                    }
                )
                if (rows.isEmpty()) {
                    BladeEmptyState(
                        message = stringResource(R.string.no_appointments_today),
                        icon = Icons.Default.EventAvailable
                    )
                }
                rows.forEach { appointment ->
                    val id = appointment["appointment_id"].asInt() ?: return@forEach
                    val status = appointment["status"]?.toString()
                    val clientName = (appointment["client"] as? Map<*, *>)?.get("name")?.toString()
                        ?: stringResource(R.string.barber_queue_client_fallback)
                    val servicesText = appointment["services"].asMapList()
                        .joinToString { it["name"]?.toString().orEmpty() }
                    BladeCard(highlighted = status == "pending") {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            BladeAvatar(name = clientName, size = 46.dp)
                            Spacer(Modifier.width(12.dp))
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Text(
                                    clientName,
                                    color = BladeTextPrimary,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        Icons.Default.Schedule,
                                        contentDescription = null,
                                        tint = BladeGold,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Spacer(Modifier.width(5.dp))
                                    Text(
                                        appointment["appointment_time"]?.toString().orEmpty(),
                                        color = BladeGoldVariant,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                            Spacer(Modifier.width(8.dp))
                            BladeStatusPill(
                                text = if (status == null) stringResource(R.string.workflow_unknown_status)
                                else appointmentStatusLabel(status),
                                tone = appointmentTone(status)
                            )
                        }
                        if (servicesText.isNotBlank()) {
                            BladeInsetRow {
                                Icon(
                                    Icons.Default.ContentCut,
                                    contentDescription = null,
                                    tint = BladeGold,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    servicesText,
                                    color = BladeTextSecondary,
                                    fontSize = 13.sp,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                        if (status in setOf("pending", "confirmed", "rescheduled")) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                if (status == "pending") {
                                    BladeSecondaryButton(
                                        text = stringResource(R.string.workflow_confirm),
                                        enabled = !busy,
                                        onClick = { perform(BarberWorkflowAction.UpdateAppointmentStatus(id, "confirmed")) },
                                        modifier = Modifier.weight(1f),
                                        icon = Icons.Default.Check,
                                        tone = BladeTone.Success
                                    )
                                }
                                if (status == "confirmed" || status == "rescheduled") {
                                    BladePrimaryButton(
                                        text = stringResource(R.string.workflow_complete),
                                        enabled = !busy,
                                        onClick = { perform(BarberWorkflowAction.CompleteAppointment(id)) },
                                        modifier = Modifier.weight(1f),
                                        icon = Icons.Default.TaskAlt
                                    )
                                }
                                BladeSecondaryButton(
                                    text = stringResource(R.string.cancel),
                                    enabled = !busy,
                                    onClick = { perform(BarberWorkflowAction.CancelAppointment(id)) },
                                    modifier = Modifier.weight(1f),
                                    icon = Icons.Default.Close,
                                    tone = BladeTone.Danger
                                )
                            }
                            BladeSecondaryButton(
                                text = stringResource(R.string.workflow_request_schedule_change),
                                onClick = {
                                    rescheduleId = id
                                    rescheduleDateTime = "${appointment["appointment_date"]}T${appointment["appointment_time"]}"
                                },
                                modifier = Modifier.fillMaxWidth(),
                                icon = Icons.Default.EditCalendar,
                                tone = BladeTone.Neutral
                            )
                        }
                    }
                }
                rescheduleId?.let { id ->
                    BladeSectionCard(
                        title = stringResource(R.string.workflow_request_schedule_change),
                        icon = Icons.Default.EditCalendar,
                        highlighted = true
                    ) {
                        BarberField(stringResource(R.string.workflow_datetime_format_hint), rescheduleDateTime) { rescheduleDateTime = it }
                        BarberField(stringResource(R.string.workflow_reason), rescheduleReason) { rescheduleReason = it }
                        BladePrimaryButton(
                            text = stringResource(R.string.workflow_submit_request),
                            enabled = !busy,
                            onClick = {
                                if (rescheduleDateTime.isBlank() || rescheduleReason.isBlank()) {
                                    viewModel.showError(context.getString(R.string.workflow_request_fields_required))
                                } else perform(
                                    BarberWorkflowAction.RescheduleAppointment(
                                        id,
                                        mapOf("new_time" to rescheduleDateTime, "reschedule_reason" to rescheduleReason)
                                    ),
                                    onSuccess = {
                                        rescheduleId = null
                                        rescheduleReason = ""
                                    }
                                )
                            },
                            modifier = Modifier.fillMaxWidth(),
                            icon = Icons.AutoMirrored.Filled.Send
                        )
                    }
                }
            }
            "Team" -> {
                val barbers = (data as? Map<*, *>)?.get("barbers").asMapList()
                BladeSectionTitle(
                    title = stringResource(R.string.barber_team),
                    trailing = {
                        BladeStatusPill(text = barbers.size.toString(), tone = BladeTone.Gold, icon = Icons.Default.Groups)
                    }
                )
                if (barbers.isEmpty() && !loading) {
                    BladeEmptyState(
                        message = stringResource(R.string.workflow_no_barbers),
                        icon = Icons.Default.Groups
                    )
                }
                barbers.forEach { barber ->
                    val barberRowName = barber["name"]?.toString().orEmpty()
                    BladeCard {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            BladeAvatar(name = barberRowName, size = 48.dp)
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text(
                                    barberRowName,
                                    color = BladeTextPrimary,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    barber["specialty"]?.toString() ?: stringResource(R.string.workflow_no_specialty),
                                    color = BladeTextSecondary,
                                    fontSize = 13.sp
                                )
                            }
                        }
                        BladeInsetRow {
                            Icon(
                                Icons.Default.TaskAlt,
                                contentDescription = null,
                                tint = BladeSuccess,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                stringResource(
                                    R.string.workflow_completed_count,
                                    barber["completed_appointments"].asInt() ?: 0
                                ),
                                color = BladeTextPrimary,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
            "Schedule" -> {
                val schedule = data as? Map<*, *>
                val weekly = schedule?.get("weekly_schedule").asMapList()
                val dayAppointments = (schedule?.get("appointments_for_day")).asMapList()
                BladeSectionCard(
                    title = stringResource(R.string.weekly_schedule_header),
                    subtitle = stringResource(R.string.schedule_weekly_subtitle),
                    icon = Icons.Default.CalendarMonth
                ) {
                    if (weekly.isEmpty()) {
                        BladeInsetRow {
                            Icon(
                                Icons.Default.EventBusy,
                                contentDescription = null,
                                tint = BladeTextMuted,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                stringResource(R.string.admin_workflow_no_schedules),
                                color = BladeTextSecondary,
                                fontSize = 13.sp,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                    weekly.forEach { row ->
                        BladeInsetRow {
                            BladeIconBadge(icon = Icons.Default.Schedule, size = 32.dp)
                            Text(
                                stringResource(
                                    R.string.workflow_weekday_hours,
                                    row["weekday"].toString(),
                                    row["start_time"].toString(),
                                    row["end_time"].toString()
                                ),
                                color = BladeTextPrimary,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
                if (dayAppointments.isNotEmpty()) {
                    BladeSectionTitle(title = stringResource(R.string.schedule))
                }
                dayAppointments.forEach { AppointmentSummary(it) }
            }
            "Shop" -> {
                val shop = data as? Map<*, *>
                val isOpen = shop?.get("is_open") == true
                BladeHeroHeader(
                    title = shop?.get("business_name")?.toString() ?: stringResource(R.string.barber),
                    subtitle = stringResource(R.string.shop_status_subtitle),
                    icon = Icons.Default.Storefront,
                    eyebrow = stringResource(R.string.barber_shop_status),
                    footer = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            BladeStatusPill(
                                text = stringResource(if (shop?.get("is_open") == true) R.string.workflow_open_female else R.string.workflow_closed_female),
                                tone = if (isOpen) BladeTone.Success else BladeTone.Danger
                            )
                        }
                    }
                )
                BladeSectionCard(
                    title = stringResource(R.string.barber_shop_status),
                    icon = Icons.Default.AccessTime
                ) {
                    BladeInsetRow {
                        Icon(
                            Icons.Default.Schedule,
                            contentDescription = null,
                            tint = BladeGold,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            stringResource(
                                R.string.workflow_opening_hours,
                                shop?.get("opening_time") ?: "—",
                                shop?.get("closing_time") ?: "—"
                            ),
                            color = BladeTextPrimary,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    BladeNoticeBanner(
                        text = stringResource(R.string.admin_only_shop_change),
                        tone = BladeTone.Info
                    )
                }
            }
            "Services", "ServiceNew" -> {
                val services = (data as? Map<*, *>)?.get("services").asMapList()
                if (section == "ServiceNew") BladeSectionCard(
                    title = stringResource(R.string.service_create_title),
                    subtitle = stringResource(R.string.service_create_subtitle),
                    icon = Icons.Default.AddCircle,
                    highlighted = true
                ) {
                    BarberField(stringResource(R.string.workflow_name), serviceName) { serviceName = it }
                    BarberField(stringResource(R.string.field_description), serviceDescription) { serviceDescription = it }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Column(Modifier.weight(1f)) {
                            BarberField(stringResource(R.string.service_price), servicePrice) { servicePrice = it }
                        }
                        Column(Modifier.weight(1f)) {
                            BarberField(stringResource(R.string.service_duration), serviceDuration) { serviceDuration = it }
                        }
                    }
                    BladePrimaryButton(
                        text = stringResource(R.string.workflow_create_service),
                        enabled = !busy,
                        onClick = {
                            val price = servicePrice.toDoubleOrNull()
                            val duration = serviceDuration.toIntOrNull()
                            if (serviceName.isBlank() || price == null || duration == null || duration < 1) {
                                viewModel.showError(context.getString(R.string.workflow_service_invalid))
                            } else perform(
                                BarberWorkflowAction.CreateService(
                                    mapOf(
                                        "name" to serviceName,
                                        "description" to serviceDescription.ifBlank { null },
                                        "price" to price,
                                        "duration_minutes" to duration
                                    )
                                )
                            )
                        },
                        modifier = Modifier.fillMaxWidth(),
                        icon = Icons.Default.Add
                    )
                }
                BladeSectionTitle(
                    title = stringResource(R.string.barber_nav_services),
                    subtitle = stringResource(R.string.services_list_subtitle),
                    trailing = {
                        BladeStatusPill(text = services.size.toString(), tone = BladeTone.Gold, icon = Icons.Default.ContentCut)
                    }
                )
                if (services.isEmpty() && !loading) {
                    BladeEmptyState(
                        message = stringResource(R.string.admin_workflow_no_services),
                        icon = Icons.Default.ContentCut
                    )
                }
                services.forEach { service ->
                    val price = (service["price"] as? Number)?.toDouble()?.let {
                        formatCopAmount(it, context.resources.configuration.locales[0])
                    } ?: "—"
                    BladeCard {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            BladeIconBadge(icon = Icons.Default.ContentCut, size = 42.dp)
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text(
                                    service["name"]?.toString().orEmpty(),
                                    color = BladeTextPrimary,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                service["description"]?.toString()?.takeIf(String::isNotBlank)?.let {
                                    Text(it, color = BladeTextSecondary, fontSize = 13.sp, lineHeight = 18.sp)
                                }
                            }
                        }
                        Row {
                            BladeStatusPill(
                                text = stringResource(
                                    R.string.workflow_service_price_duration,
                                    price,
                                    service["duration_minutes"].asInt() ?: "—"
                                ),
                                tone = BladeTone.Gold,
                                icon = Icons.Default.Sell
                            )
                        }
                    }
                }
            }
            "Lunch" -> {
                val schedule = data as? Map<*, *>
                val lunch = schedule?.get("today_lunch_block") as? Map<*, *>
                BladeSectionCard(
                    title = stringResource(R.string.workflow_lunch_title),
                    subtitle = stringResource(R.string.lunch_subtitle),
                    icon = Icons.Default.Restaurant,
                    highlighted = lunch != null
                ) {
                    if (lunch != null) BladeInsetRow {
                        Icon(
                            Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = BladeSuccess,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            stringResource(
                                R.string.workflow_lunch_registered,
                                lunch["start_time"] ?: "—",
                                lunch["end_time"] ?: "—"
                            ),
                            color = BladeTextPrimary,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    BarberField(stringResource(R.string.workflow_date_format), lunchDate) { lunchDate = it }
                    BarberField(stringResource(R.string.workflow_lunch_start_time), lunchTime) { lunchTime = it }
                    BladePrimaryButton(
                        text = stringResource(R.string.workflow_lunch_register),
                        enabled = !busy,
                        onClick = {
                            if (lunchDate.isBlank() || lunchTime !in setOf("12:00", "13:00")) {
                                viewModel.showError(context.getString(R.string.workflow_lunch_invalid))
                            } else perform(
                                BarberWorkflowAction.CreateLunchBlock(
                                    mapOf("date" to lunchDate, "start_time" to lunchTime)
                                )
                            )
                        },
                        modifier = Modifier.fillMaxWidth(),
                        icon = Icons.Default.Restaurant
                    )
                }
            }
            "News" -> {
                val notices = (data as? Map<*, *>)?.get("availability_notices").asMapList()
                BladeSectionTitle(title = stringResource(R.string.availability_notices))
                notices.forEach { notice ->
                    val noticeStatus = notice["status"]?.toString()
                    BladeCard {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            BladeIconBadge(icon = Icons.Default.EventBusy, size = 40.dp)
                            Spacer(Modifier.width(12.dp))
                            Text(
                                noticeTypeLabel(notice["type"]?.toString()),
                                color = BladeTextPrimary,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(Modifier.width(8.dp))
                            BladeStatusPill(
                                text = noticeStatusLabel(noticeStatus),
                                tone = bladeToneForStatus(noticeStatus)
                            )
                        }
                        notice["reason"]?.toString()?.takeIf(String::isNotBlank)?.let {
                            Text(it, color = BladeTextSecondary, fontSize = 13.sp, lineHeight = 18.sp)
                        }
                    }
                }
                BladeSectionCard(
                    title = stringResource(R.string.workflow_send_notice),
                    icon = Icons.Default.Campaign,
                    highlighted = true
                ) {
                    BarberField(stringResource(R.string.workflow_date_format), noticeDate) { noticeDate = it }
                    BarberField(stringResource(R.string.workflow_notice_type), noticeType) { noticeType = it }
                    BarberField(stringResource(R.string.workflow_reason), noticeReason) { noticeReason = it }
                    BarberField(stringResource(R.string.workflow_affected_time), affectedTime) { affectedTime = it }
                    BladePrimaryButton(
                        text = stringResource(R.string.workflow_send_notice),
                        enabled = !busy,
                        onClick = {
                            if (noticeDate.isBlank() || noticeReason.isBlank() ||
                                noticeType !in setOf("no_show", "advance_cancellation", "other")
                            ) {
                                viewModel.showError(context.getString(R.string.workflow_notice_invalid))
                            } else {
                                val body = mutableMapOf("date" to noticeDate, "type" to noticeType, "reason" to noticeReason)
                                if (affectedTime.isNotBlank()) body["affected_time"] = affectedTime
                                perform(BarberWorkflowAction.CreateAvailabilityNotice(body))
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        icon = Icons.AutoMirrored.Filled.Send
                    )
                }
            }
            "History" -> {
                val history = data as? Map<*, *>
                val stats = history?.get("stats") as? Map<*, *>
                val completedAppointments =
                    (stats?.get("appointment_count") as? Number)?.toInt() ?: 0
                val totalRevenue = stats?.get("total_revenue") ?: "—"
                val historyRows = history?.get("data").asMapList()
                BladeHeroHeader(
                    title = stringResource(R.string.workflow_history_title),
                    subtitle = stringResource(R.string.service_history_subtitle),
                    icon = Icons.Default.History
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    DashboardMetricCard(
                        stringResource(R.string.completed_appointments),
                        completedAppointments.toString(),
                        Icons.Default.TaskAlt,
                        Modifier.weight(1f),
                        accent = BladeSuccess
                    )
                    DashboardMetricCard(
                        stringResource(R.string.income_generated),
                        totalRevenue.toString(),
                        Icons.Default.Payments,
                        Modifier.weight(1f)
                    )
                }
                BladeSectionTitle(title = stringResource(R.string.services_performed))
                if (historyRows.isEmpty() && !loading) {
                    BladeEmptyState(
                        message = stringResource(R.string.admin_workflow_no_completed_appointments),
                        icon = Icons.Default.History
                    )
                }
                historyRows.forEach { AppointmentSummary(it) }
            }
            "Notifications" -> {
                val notifications = (data as? Map<*, *>)?.get("notifications").asMapList()
                BladeSectionTitle(
                    title = stringResource(R.string.notifications),
                    subtitle = stringResource(R.string.notification_alerts_subtitle)
                )
                BladeSecondaryButton(
                    text = stringResource(R.string.mark_all_read),
                    enabled = !busy,
                    onClick = { perform(BarberWorkflowAction.MarkAllNotificationsRead) },
                    modifier = Modifier.fillMaxWidth(),
                    icon = Icons.Default.DoneAll
                )
                if (notifications.isEmpty() && !loading) {
                    BladeEmptyState(
                        message = stringResource(R.string.no_notifications),
                        icon = Icons.Default.NotificationsNone
                    )
                }
                notifications.forEach { row ->
                    val isRead = row["read"] == true
                    BladeCard(highlighted = !isRead) {
                        Row(verticalAlignment = Alignment.Top) {
                            BladeIconBadge(
                                icon = if (isRead) Icons.Default.NotificationsNone else Icons.Default.Notifications,
                                tint = if (isRead) BladeTextMuted else BladeGold,
                                size = 38.dp
                            )
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(
                                    row["message"]?.toString().orEmpty(),
                                    color = if (isRead) BladeTextSecondary else BladeTextPrimary,
                                    fontSize = 14.sp,
                                    lineHeight = 19.sp,
                                    fontWeight = if (isRead) FontWeight.Normal else FontWeight.SemiBold
                                )
                                Row {
                                    BladeStatusPill(
                                        text = stringResource(if (row["read"] == true) R.string.workflow_notification_read else R.string.workflow_notification_unread),
                                        tone = if (isRead) BladeTone.Neutral else BladeTone.Gold
                                    )
                                }
                            }
                        }
                        val id = row["id"].asInt()
                        if (id != null && row["read"] != true) {
                            BladeSecondaryButton(
                                text = stringResource(R.string.workflow_mark_read),
                                enabled = !busy,
                                onClick = { perform(BarberWorkflowAction.MarkNotificationRead(id)) },
                                icon = Icons.Default.Check
                            )
                        }
                    }
                }
            }
            "EditProfile" -> BladeSectionCard(
                title = stringResource(R.string.edit_profile),
                icon = Icons.Default.Person
            ) {
                val user = data as? Map<*, *>
                ProfilePhotoEditor(
                    currentPhoto = user?.get("photo")?.toString(),
                    isBusy = busy,
                    onUpload = { image ->
                        perform(BarberWorkflowAction.UploadProfilePhoto(image))
                    },
                    onError = viewModel::showError
                )
                BarberField(stringResource(R.string.workflow_name), name) { name = it }
                BarberField(stringResource(R.string.workflow_email), email) { email = it }
                BarberField(stringResource(R.string.workflow_phone), phone) { phone = it }
                BarberField(stringResource(R.string.field_specialty), specialty) { specialty = it }
                BarberField(stringResource(R.string.field_description), bio) { bio = it }
                BladePrimaryButton(
                    text = stringResource(R.string.save_profile),
                    enabled = !busy,
                    onClick = {
                        perform(
                            BarberWorkflowAction.UpdateProfile(
                                mapOf(
                                    "name" to name,
                                    "email" to email,
                                    "phone" to phone,
                                    "specialty" to specialty,
                                    "bio" to bio
                                )
                            )
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                    icon = Icons.Default.Save
                )
            }
            "Password" -> BladeSectionCard(
                title = stringResource(R.string.change_password),
                icon = Icons.Default.Lock
            ) {
                BarberField(stringResource(R.string.profile_current_password), currentPassword) { currentPassword = it }
                BarberField(stringResource(R.string.profile_new_password), newPassword) { newPassword = it }
                BarberField(stringResource(R.string.profile_confirm_password), confirmation) { confirmation = it }
                BladePrimaryButton(
                    text = stringResource(R.string.update_password),
                    enabled = !busy,
                    onClick = {
                        if (newPassword.length < 8 || newPassword != confirmation) {
                            viewModel.showError(context.getString(R.string.workflow_password_invalid))
                        } else perform(
                            BarberWorkflowAction.UpdatePassword(
                                mapOf(
                                    "current_password" to currentPassword,
                                    "password" to newPassword,
                                    "password_confirmation" to confirmation
                                )
                            )
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                    icon = Icons.Default.Lock
                )
            }
        }
    }
}

@Composable
private fun BarberField(label: String, value: String, onChange: (String) -> Unit) {
    val isPassword = label.contains("contraseña", ignoreCase = true) ||
        label.contains("password", ignoreCase = true)
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        label = { Text(label, fontSize = 12.sp) },
        modifier = Modifier.fillMaxWidth(),
        visualTransformation = if (isPassword) PasswordVisualTransformation() else androidx.compose.ui.text.input.VisualTransformation.None,
        keyboardOptions = if (isPassword) KeyboardOptions(keyboardType = KeyboardType.Password) else KeyboardOptions.Default,
        shape = RoundedCornerShape(14.dp),
        colors = bladeTextFieldColors()
    )
}

@Composable
private fun AppointmentSummary(appointment: Map<*, *>) {
    val status = appointment["status"]?.toString()
    val clientName = (appointment["client"] as? Map<*, *>)?.get("name")?.toString()
        ?: stringResource(R.string.barber_queue_client_fallback)
    BladeCard(spacing = 10.dp) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            BladeAvatar(name = clientName, size = 42.dp)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    clientName,
                    color = BladeTextPrimary,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.Event,
                        contentDescription = null,
                        tint = BladeGold,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(Modifier.width(5.dp))
                    Text(
                        "${appointment["appointment_date"] ?: ""} · ${appointment["appointment_time"] ?: ""}",
                        color = BladeTextSecondary,
                        fontSize = 13.sp
                    )
                }
            }
            Spacer(Modifier.width(8.dp))
            BladeStatusPill(
                text = appointmentStatusLabel(status),
                tone = appointmentTone(status)
            )
        }
    }
}

/** Visual-only mapping of appointment status to a pill tone. */
private fun appointmentTone(status: String?): BladeTone =
    if (status == "rescheduled") BladeTone.Info else bladeToneForStatus(status)

@Composable
private fun appointmentStatusLabel(status: String?): String = stringResource(
    when (status) {
        "pending" -> R.string.appointment_status_pending
        "confirmed" -> R.string.appointment_status_confirmed
        "completed" -> R.string.appointment_status_done
        "cancelled" -> R.string.appointment_status_cancelled
        "rescheduled" -> R.string.workflow_status_rescheduled
        else -> R.string.workflow_unknown_status
    }
)

@Composable
private fun noticeTypeLabel(type: String?): String = stringResource(
    when (type) {
        "no_show" -> R.string.workflow_notice_no_show
        "advance_cancellation" -> R.string.workflow_notice_advance_cancellation
        "other" -> R.string.workflow_notice_other
        else -> R.string.workflow_notice_fallback
    }
)

@Composable
private fun noticeStatusLabel(status: String?): String = stringResource(
    when (status) {
        "pending" -> R.string.pending
        "approved" -> R.string.workflow_approved
        "rejected" -> R.string.workflow_rejected
        else -> R.string.workflow_unknown_status
    }
)

private fun Any?.asMapList(): List<Map<*, *>> =
    (this as? List<*>)?.filterIsInstance<Map<*, *>>().orEmpty()

private fun Any?.asInt(): Int? = (this as? Number)?.toInt()
