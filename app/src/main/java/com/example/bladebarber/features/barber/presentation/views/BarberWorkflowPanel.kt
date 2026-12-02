package com.example.bladebarber.features.barber.presentation.views

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.bladebarber.core.theme.BladeError
import com.example.bladebarber.core.theme.BladeSuccess
import com.example.bladebarber.core.theme.BladeTextPrimary
import com.example.bladebarber.core.theme.BladeTextSecondary
import com.example.bladebarber.features.barber.presentation.viewmodels.BarberWorkflowAction
import com.example.bladebarber.features.barber.presentation.viewmodels.BarberWorkflowViewModel
import com.example.bladebarber.features.shared.presentation.views.formatCopAmount
import com.example.bladebarber.features.shared.presentation.views.localizedWorkflowMessage
import com.example.bladebarber.features.shared.presentation.views.ProfilePhotoEditor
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
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (loading) LinearProgressIndicator(Modifier.fillMaxWidth())
        error?.let { Text(localizedWorkflowMessage(it), color = BladeError, fontSize = 13.sp) }
        message?.let { Text(localizedWorkflowMessage(it), color = BladeSuccess, fontSize = 13.sp) }

        when (section) {
            "Today", "Appointments" -> {
                val dashboard = data as? Map<*, *>
                val appointmentsTodayCount =
                    dashboard?.get("appointments_today_count").asInt() ?: 0
                Text(
                    stringResource(
                        R.string.workflow_barber_greeting,
                        barberName,
                        appointmentsTodayCount
                    ),
                    color = BladeTextPrimary,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
                val rows = dashboard?.get("appointments_today").asMapList()
                if (rows.isEmpty()) Text(stringResource(R.string.no_appointments_today), color = BladeTextSecondary)
                rows.forEach { appointment ->
                    val id = appointment["appointment_id"].asInt() ?: return@forEach
                    val status = appointment["status"]?.toString()
                    BarberCard {
                        Text(
                            "${appointment["appointment_time"] ?: ""} · ${if (status == null) "" else appointmentStatusLabel(status)}",
                            color = BladeTextPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            (appointment["client"] as? Map<*, *>)?.get("name")?.toString()
                                ?: stringResource(R.string.barber_queue_client_fallback),
                            color = BladeTextSecondary
                        )
                        Text(
                            appointment["services"].asMapList().joinToString { it["name"]?.toString().orEmpty() },
                            color = BladeTextSecondary
                        )
                        if (status in setOf("pending", "confirmed", "rescheduled")) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                if (status == "pending") {
                                    OutlinedButton(
                                        enabled = !busy,
                                        onClick = { perform(BarberWorkflowAction.UpdateAppointmentStatus(id, "confirmed")) },
                                        modifier = Modifier.weight(1f)
                                    ) { Text(stringResource(R.string.workflow_confirm)) }
                                }
                                if (status == "confirmed" || status == "rescheduled") {
                                    Button(
                                        enabled = !busy,
                                        onClick = { perform(BarberWorkflowAction.CompleteAppointment(id)) },
                                        modifier = Modifier.weight(1f)
                                    ) { Text(stringResource(R.string.workflow_complete)) }
                                }
                                OutlinedButton(
                                    enabled = !busy,
                                    onClick = { perform(BarberWorkflowAction.CancelAppointment(id)) },
                                    modifier = Modifier.weight(1f)
                                ) { Text(stringResource(R.string.cancel)) }
                            }
                            OutlinedButton(
                                onClick = {
                                    rescheduleId = id
                                    rescheduleDateTime = "${appointment["appointment_date"]}T${appointment["appointment_time"]}"
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) { Text(stringResource(R.string.workflow_request_schedule_change)) }
                        }
                    }
                }
                rescheduleId?.let { id ->
                    BarberCard {
                        BarberField(stringResource(R.string.workflow_datetime_format_hint), rescheduleDateTime) { rescheduleDateTime = it }
                        BarberField(stringResource(R.string.workflow_reason), rescheduleReason) { rescheduleReason = it }
                        Button(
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
                            modifier = Modifier.fillMaxWidth()
                        ) { Text(stringResource(R.string.workflow_submit_request)) }
                    }
                }
            }
            "Team" -> {
                Text(stringResource(R.string.barber_team), color = BladeTextPrimary, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                (data as? Map<*, *>)?.get("barbers").asMapList().forEach { barber ->
                    BarberCard {
                        Text(barber["name"]?.toString().orEmpty(), color = BladeTextPrimary, fontWeight = FontWeight.Bold)
                        Text(barber["specialty"]?.toString() ?: stringResource(R.string.workflow_no_specialty), color = BladeTextSecondary)
                        Text(
                            stringResource(
                                R.string.workflow_completed_count,
                                barber["completed_appointments"].asInt() ?: 0
                            ),
                            color = BladeTextSecondary
                        )
                    }
                }
            }
            "Schedule" -> {
                val schedule = data as? Map<*, *>
                Text(stringResource(R.string.weekly_schedule_header), color = BladeTextPrimary, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                schedule?.get("weekly_schedule").asMapList().forEach { row ->
                    BarberCard {
                        Text(
                            stringResource(
                                R.string.workflow_weekday_hours,
                                row["weekday"].toString(),
                                row["start_time"].toString(),
                                row["end_time"].toString()
                            ),
                            color = BladeTextPrimary
                        )
                    }
                }
                (schedule?.get("appointments_for_day")).asMapList().forEach { AppointmentSummary(it) }
            }
            "Shop" -> {
                val shop = data as? Map<*, *>
                BarberCard {
                    Text(shop?.get("business_name")?.toString() ?: stringResource(R.string.barber), color = BladeTextPrimary, fontWeight = FontWeight.Bold)
                    Text(
                        stringResource(
                            R.string.workflow_opening_hours,
                            shop?.get("opening_time") ?: "—",
                            shop?.get("closing_time") ?: "—"
                        ),
                        color = BladeTextSecondary
                    )
                    Text(
                        stringResource(if (shop?.get("is_open") == true) R.string.workflow_open_female else R.string.workflow_closed_female),
                        color = BladeTextPrimary
                    )
                    Text(stringResource(R.string.admin_only_shop_change), color = BladeTextSecondary)
                }
            }
            "Services", "ServiceNew" -> {
                val services = (data as? Map<*, *>)?.get("services").asMapList()
                Text(stringResource(R.string.barber_nav_services), color = BladeTextPrimary, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                services.forEach { service ->
                    BarberCard {
                        Text(service["name"]?.toString().orEmpty(), color = BladeTextPrimary, fontWeight = FontWeight.Bold)
                        val price = (service["price"] as? Number)?.toDouble()?.let {
                            formatCopAmount(it, context.resources.configuration.locales[0])
                        } ?: "—"
                        Text(
                            stringResource(
                                R.string.workflow_service_price_duration,
                                price,
                                service["duration_minutes"].asInt() ?: "—"
                            ),
                            color = BladeTextSecondary
                        )
                        service["description"]?.toString()?.takeIf(String::isNotBlank)?.let {
                            Text(it, color = BladeTextSecondary)
                        }
                    }
                }
                if (section == "ServiceNew") BarberCard {
                    BarberField(stringResource(R.string.workflow_name), serviceName) { serviceName = it }
                    BarberField(stringResource(R.string.field_description), serviceDescription) { serviceDescription = it }
                    BarberField(stringResource(R.string.service_price), servicePrice) { servicePrice = it }
                    BarberField(stringResource(R.string.service_duration), serviceDuration) { serviceDuration = it }
                    Button(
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
                        modifier = Modifier.fillMaxWidth()
                    ) { Text(stringResource(R.string.workflow_create_service)) }
                }
            }
            "Lunch" -> {
                val schedule = data as? Map<*, *>
                val lunch = schedule?.get("today_lunch_block") as? Map<*, *>
                BarberCard {
                    Text(stringResource(R.string.workflow_lunch_title), color = BladeTextPrimary, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    if (lunch != null) Text(
                        stringResource(
                            R.string.workflow_lunch_registered,
                            lunch["start_time"] ?: "—",
                            lunch["end_time"] ?: "—"
                        ),
                        color = BladeTextSecondary
                    )
                    BarberField(stringResource(R.string.workflow_date_format), lunchDate) { lunchDate = it }
                    BarberField(stringResource(R.string.workflow_lunch_start_time), lunchTime) { lunchTime = it }
                    Button(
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
                        modifier = Modifier.fillMaxWidth()
                    ) { Text(stringResource(R.string.workflow_lunch_register)) }
                }
            }
            "News" -> {
                val notices = (data as? Map<*, *>)?.get("availability_notices").asMapList()
                Text(stringResource(R.string.availability_notices), color = BladeTextPrimary, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                notices.forEach { notice ->
                    BarberCard {
                        Text(
                            "${noticeTypeLabel(notice["type"]?.toString())} · ${noticeStatusLabel(notice["status"]?.toString())}",
                            color = BladeTextPrimary
                        )
                        Text(notice["reason"]?.toString().orEmpty(), color = BladeTextSecondary)
                    }
                }
                BarberCard {
                    BarberField(stringResource(R.string.workflow_date_format), noticeDate) { noticeDate = it }
                    BarberField(stringResource(R.string.workflow_notice_type), noticeType) { noticeType = it }
                    BarberField(stringResource(R.string.workflow_reason), noticeReason) { noticeReason = it }
                    BarberField(stringResource(R.string.workflow_affected_time), affectedTime) { affectedTime = it }
                    Button(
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
                        modifier = Modifier.fillMaxWidth()
                    ) { Text(stringResource(R.string.workflow_send_notice)) }
                }
            }
            "History" -> {
                val history = data as? Map<*, *>
                val stats = history?.get("stats") as? Map<*, *>
                val completedAppointments =
                    (stats?.get("appointment_count") as? Number)?.toInt() ?: 0
                val totalRevenue = stats?.get("total_revenue") ?: "—"
                BarberCard {
                    Text(stringResource(R.string.workflow_history_title), color = BladeTextPrimary, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Text(stringResource(R.string.workflow_completed_count, completedAppointments), color = BladeTextSecondary)
                    Text(stringResource(R.string.workflow_income_value, totalRevenue), color = BladeTextSecondary)
                }
                history?.get("data").asMapList().forEach { AppointmentSummary(it) }
            }
            "Notifications" -> {
                val notifications = (data as? Map<*, *>)?.get("notifications").asMapList()
                Button(
                    enabled = !busy,
                    onClick = { perform(BarberWorkflowAction.MarkAllNotificationsRead) },
                    modifier = Modifier.fillMaxWidth()
                ) { Text(stringResource(R.string.mark_all_read)) }
                notifications.forEach { row ->
                    BarberCard {
                        Text(row["message"]?.toString().orEmpty(), color = BladeTextPrimary)
                        Text(
                            stringResource(if (row["read"] == true) R.string.workflow_notification_read else R.string.workflow_notification_unread),
                            color = BladeTextSecondary
                        )
                        val id = row["id"].asInt()
                        if (id != null && row["read"] != true) {
                            OutlinedButton(
                                enabled = !busy,
                                onClick = { perform(BarberWorkflowAction.MarkNotificationRead(id)) }
                            ) { Text(stringResource(R.string.workflow_mark_read)) }
                        }
                    }
                }
            }
            "EditProfile" -> BarberCard {
                Text(stringResource(R.string.edit_profile), color = BladeTextPrimary, fontSize = 20.sp, fontWeight = FontWeight.Bold)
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
                Button(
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
                    modifier = Modifier.fillMaxWidth()
                ) { Text(stringResource(R.string.save_profile)) }
            }
            "Password" -> BarberCard {
                Text(stringResource(R.string.change_password), color = BladeTextPrimary, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                BarberField(stringResource(R.string.profile_current_password), currentPassword) { currentPassword = it }
                BarberField(stringResource(R.string.profile_new_password), newPassword) { newPassword = it }
                BarberField(stringResource(R.string.profile_confirm_password), confirmation) { confirmation = it }
                Button(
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
                    modifier = Modifier.fillMaxWidth()
                ) { Text(stringResource(R.string.update_password)) }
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
        label = { Text(label) },
        modifier = Modifier.fillMaxWidth(),
        visualTransformation = if (isPassword) PasswordVisualTransformation() else androidx.compose.ui.text.input.VisualTransformation.None,
        keyboardOptions = if (isPassword) KeyboardOptions(keyboardType = KeyboardType.Password) else KeyboardOptions.Default
    )
}

@Composable
private fun AppointmentSummary(appointment: Map<*, *>) {
    BarberCard {
        Text(
            "${appointment["appointment_date"] ?: ""} · ${appointment["appointment_time"] ?: ""}",
            color = BladeTextPrimary,
            fontWeight = FontWeight.Bold
        )
        Text(
            stringResource(R.string.workflow_appointment_status, appointmentStatusLabel(appointment["status"]?.toString())),
            color = BladeTextSecondary
        )
        Text(
            (appointment["client"] as? Map<*, *>)?.get("name")?.toString()
                ?: stringResource(R.string.barber_queue_client_fallback),
            color = BladeTextSecondary
        )
    }
}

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
