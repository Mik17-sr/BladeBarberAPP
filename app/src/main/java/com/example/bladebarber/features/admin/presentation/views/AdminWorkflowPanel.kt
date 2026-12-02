package com.example.bladebarber.features.admin.presentation.views

import android.app.DatePickerDialog as PlatformDatePickerDialog
import android.app.TimePickerDialog
import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.Button
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.bladebarber.core.theme.BladeGold
import com.example.bladebarber.core.theme.BladeSuccess
import com.example.bladebarber.core.theme.BladeTextPrimary
import com.example.bladebarber.core.theme.BladeTextSecondary
import com.example.bladebarber.features.admin.data.datasources.remote.AdminAppointmentDto
import com.example.bladebarber.features.admin.data.datasources.remote.AdminReportsDto
import com.example.bladebarber.features.admin.data.datasources.remote.AdminPasswordUpdateRequest
import com.example.bladebarber.features.admin.data.datasources.remote.AdminProfileUpdateRequest
import com.example.bladebarber.features.admin.data.datasources.remote.AvailabilityNoticeDecisionRequest
import com.example.bladebarber.features.admin.data.datasources.remote.BarberHistoryDto
import com.example.bladebarber.features.admin.data.datasources.remote.BarbershopUpdateRequest
import com.example.bladebarber.features.admin.data.datasources.remote.CommissionCalculationRequest
import com.example.bladebarber.features.admin.data.datasources.remote.CommissionConfigurationDto
import com.example.bladebarber.features.admin.data.datasources.remote.CommissionConfigurationRequest
import com.example.bladebarber.features.admin.data.datasources.remote.CommissionDto
import com.example.bladebarber.features.admin.data.datasources.remote.CreateBarberRequest
import com.example.bladebarber.features.admin.data.datasources.remote.ExpenseRequest
import com.example.bladebarber.features.admin.data.datasources.remote.InventoryAdjustmentRequest
import com.example.bladebarber.features.admin.data.datasources.remote.InventoryCreateRequest
import com.example.bladebarber.features.admin.data.datasources.remote.InventoryQuantityRequest
import com.example.bladebarber.features.admin.data.datasources.remote.InventoryUpdateRequest
import com.example.bladebarber.features.admin.data.datasources.remote.LoyaltyConfigurationRequest
import com.example.bladebarber.features.admin.data.datasources.remote.PromotionRequest
import com.example.bladebarber.features.admin.data.datasources.remote.QueueConfigurationRequest
import com.example.bladebarber.features.admin.data.datasources.remote.ScheduleHoursRequest
import com.example.bladebarber.features.admin.data.datasources.remote.ScheduleUpdateRequest
import com.example.bladebarber.features.admin.data.datasources.remote.ServiceCreateRequest
import com.example.bladebarber.features.admin.presentation.viewmodels.AdminWorkflowAction
import com.example.bladebarber.features.admin.presentation.viewmodels.AdminWorkflowRequest
import com.example.bladebarber.features.admin.presentation.viewmodels.AdminWorkflowViewModel
import com.example.bladebarber.features.shared.data.datasources.remote.createPostImagePart
import com.example.bladebarber.features.shared.presentation.views.PostImage
import com.example.bladebarber.features.shared.presentation.views.PostImagePicker
import com.example.bladebarber.features.shared.presentation.views.ProfilePhotoEditor
import com.example.bladebarber.features.shared.presentation.views.localizedDataFieldLabel
import com.example.bladebarber.features.shared.presentation.views.formatCopAmount
import com.example.bladebarber.features.shared.presentation.views.localizedWorkflowMessage
import com.example.bladebarber.R
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody
import java.text.ParsePosition
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

@Composable
fun AdminWorkflowPanel(
    section: String,
    viewModel: AdminWorkflowViewModel?,
    onNavigate: (AdminSection) -> Unit,
    onPasswordChanged: () -> Unit
) {
    if (viewModel == null) {
        Text(stringResource(R.string.admin_preview_no_connection), color = BladeTextSecondary)
        return
    }

    val uiState by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val data = uiState.data
    val loading = uiState.isLoading
    val busy = uiState.isBusy
    val error = uiState.errorMessage
    val message = uiState.message
    var name by remember(section) { mutableStateOf("") }
    var username by remember(section) { mutableStateOf("") }
    var email by remember(section) { mutableStateOf("") }
    var phone by remember(section) { mutableStateOf("") }
    var password by remember(section) { mutableStateOf("") }
    var currentPassword by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }
    var confirmation by remember { mutableStateOf("") }
    var editingPostId by remember { mutableStateOf<Int?>(null) }
    var description by remember { mutableStateOf("") }
    var price by remember { mutableStateOf("") }
    var duration by remember { mutableStateOf("30") }
    var barberId by remember { mutableStateOf("") }
    var barberMenuExpanded by remember { mutableStateOf(false) }
    var clientId by remember { mutableStateOf("") }
    var weekday by remember { mutableStateOf("monday") }
    var openTime by remember { mutableStateOf("08:00") }
    var closeTime by remember { mutableStateOf("18:00") }
    var businessName by remember { mutableStateOf("") }
    var queueStart by remember { mutableStateOf("") }
    var queueEnd by remember { mutableStateOf("") }
    var queueInterval by remember { mutableStateOf("30") }
    var promotionName by remember { mutableStateOf("") }
    var promotionDescription by remember { mutableStateOf("") }
    var promotionTerms by remember { mutableStateOf("") }
    var startDate by remember { mutableStateOf("") }
    var endDate by remember { mutableStateOf("") }
    var commissionStartDate by remember { mutableStateOf(monthStartDate()) }
    var commissionEndDate by remember { mutableStateOf(todayDate()) }
    var reportStartDate by remember { mutableStateOf(monthStartDate()) }
    var reportEndDate by remember { mutableStateOf(todayDate()) }
    var incomeStartDate by remember { mutableStateOf(monthStartDate()) }
    var incomeEndDate by remember { mutableStateOf(todayDate()) }
    var historyStartDate by remember { mutableStateOf(monthStartDate()) }
    var historyEndDate by remember { mutableStateOf(todayDate()) }
    var visitsThreshold by remember { mutableStateOf("10") }
    var benefitDescription by remember { mutableStateOf("") }
    var percentage by remember { mutableStateOf("10") }
    var effectiveFrom by remember { mutableStateOf("") }
    var effectiveUntil by remember { mutableStateOf("") }
    var serviceId by remember { mutableStateOf("") }
    val savedSchedules = uiState.schedules
    var editingPromotionId by remember { mutableStateOf<Int?>(null) }
    var inventoryItemId by remember { mutableStateOf<Int?>(null) }
    var stockAmount by remember { mutableStateOf("") }
    var stockReason by remember { mutableStateOf("") }
    var adjustedQuantity by remember { mutableStateOf("") }
    val movementRows = uiState.movementRows
    val movementItemId = uiState.movementItemId
    var expenseId by remember { mutableStateOf<Int?>(null) }
    var itemName by remember { mutableStateOf("") }
    var itemUnit by remember { mutableStateOf("") }
    var quantity by remember { mutableStateOf("") }
    var minimumQuantity by remember { mutableStateOf("") }
    var expenseCategory by remember { mutableStateOf("") }
    var expenseDescription by remember { mutableStateOf("") }
    var expenseAmount by remember { mutableStateOf("") }
    var expenseDate by remember { mutableStateOf(todayDate()) }
    var postContent by remember { mutableStateOf("") }
    var selectedPostImage by remember { mutableStateOf<Uri?>(null) }

    error?.let { errorMessage ->
        AlertDialog(
            onDismissRequest = viewModel::dismissError,
            title = { Text(stringResource(R.string.workflow_error_title)) },
            text = { Text(localizedWorkflowMessage(errorMessage)) },
            confirmButton = {
                TextButton(onClick = viewModel::dismissError) {
                    Text(stringResource(R.string.workflow_acknowledge))
                }
            }
        )
    }

    fun requestForSection(): AdminWorkflowRequest = when (section) {
        "HistorialBarberos" -> AdminWorkflowRequest(
            section,
            historyStartDate.ifBlank { null },
            historyEndDate.ifBlank { null }
        )
        "Comisiones" -> AdminWorkflowRequest(
            section,
            commissionStartDate.ifBlank { null },
            commissionEndDate.ifBlank { null }
        )
        "Reportes" -> AdminWorkflowRequest(section, reportStartDate, reportEndDate)
        "Ingresos" -> AdminWorkflowRequest(
            section,
            incomeStartDate.ifBlank { null },
            incomeEndDate.ifBlank { null }
        )
        else -> AdminWorkflowRequest(section)
    }

    fun perform(
        action: AdminWorkflowAction,
        reloadAfter: Boolean = true,
        onSuccess: (Any?) -> Unit = {}
    ) {
        viewModel.perform(
            action = action,
            request = requestForSection(),
            reloadAfter = reloadAfter,
            onSuccess = onSuccess
        )
    }

    LaunchedEffect(section) { viewModel.load(requestForSection()) }

    LaunchedEffect(section, data) {
        if (section == "ProfileEdit") {
            val user = (data as? Map<*, *>)?.get("user") as? Map<*, *>
            name = user?.get("name")?.toString().orEmpty()
            username = user?.get("username")?.toString().orEmpty()
            email = user?.get("email")?.toString().orEmpty()
            phone = user?.get("phone")?.toString().orEmpty()
        }
        if (section == "Barberia") {
            val settings = (data as? Map<*, *>)?.get("settings") as? Map<*, *>
            businessName = settings?.get("business_name")?.toString().orEmpty()
            openTime = settings?.get("opening_time")?.toString()?.take(5) ?: "08:00"
            closeTime = settings?.get("closing_time")?.toString()?.take(5) ?: "20:00"
        }
        if (section == "FidelidadConfig") {
            val loyalty = data as? Map<*, *>
            visitsThreshold = loyalty?.get("visit_threshold")?.toString() ?: "10"
            benefitDescription = loyalty?.get("benefit_description")?.toString().orEmpty()
        }
        if (section == "FilaConfig") {
            val configuration = (data as? Map<*, *>)?.get("configuration") as? Map<*, *>
            queueStart = configuration?.get("start_date")?.toString().orEmpty()
            queueEnd = configuration?.get("end_date")?.toString().orEmpty()
            queueInterval = configuration?.get("service_interval_minutes")?.toString() ?: "30"
        }
    }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (loading) LinearProgressIndicator(Modifier.fillMaxWidth())
        message?.let { Text(localizedWorkflowMessage(it), color = BladeSuccess, fontSize = 13.sp) }

        when (section) {
            "Welcome" -> {
                val dashboard = data as? Map<*, *>
                Text(stringResource(R.string.admin_panel), color = BladeTextPrimary, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                Text(stringResource(R.string.admin_workflow_barbers_count, dashboard?.get("barbers").asRows().size), color = BladeTextPrimary)
                Text(stringResource(R.string.admin_workflow_services_count, dashboard?.get("services").asRows().size), color = BladeTextPrimary)
                Text(stringResource(R.string.admin_workflow_appointments_count, dashboard?.get("appointments_by_week").asRows().size), color = BladeTextPrimary)
                Text(
                    stringResource(
                        R.string.admin_workflow_notices_count,
                        dashboard?.get("pending_notices").asInt() ?: 0
                    ),
                    color = BladeTextPrimary
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = { onNavigate(AdminSection.BarbersList) }, modifier = Modifier.weight(1f)) {
                        Text(stringResource(R.string.admin_category_barbers))
                    }
                    Button(onClick = { onNavigate(AdminSection.ServicesList) }, modifier = Modifier.weight(1f)) {
                        Text(stringResource(R.string.admin_category_services))
                    }
                }
                Button(onClick = { onNavigate(AdminSection.Agenda) }, modifier = Modifier.fillMaxWidth()) {
                    Text(stringResource(R.string.admin_nav_view_schedule))
                }
            }
            "ProfileView" -> {
                val user = (data as? Map<*, *>)?.get("user") as? Map<*, *>
                AdminCard(stringResource(R.string.admin_nav_view_profile)) {
                    AdminData(user ?: emptyMap<String, Any?>())
                    Button(onClick = { onNavigate(AdminSection.ProfileEdit) }, modifier = Modifier.fillMaxWidth()) {
                        Text(stringResource(R.string.edit_profile))
                    }
                }
            }
            "ProfileEdit" -> AdminCard(stringResource(R.string.edit_profile)) {
                val user = (data as? Map<*, *>)?.get("user") as? Map<*, *>
                ProfilePhotoEditor(
                    currentPhoto = user?.get("photo")?.toString(),
                    isBusy = busy,
                    onUpload = { image ->
                        perform(AdminWorkflowAction.UploadProfilePhoto(image))
                    },
                    onError = viewModel::showError
                )
                AdminField(stringResource(R.string.workflow_name), name) { name = it }
                AdminField(stringResource(R.string.auth_username), username) { username = it }
                AdminField(stringResource(R.string.auth_email), email) { email = it }
                AdminField(stringResource(R.string.auth_phone), phone) { phone = it }
                Button(
                    enabled = !busy,
                    onClick = {
                        perform(
                            action = AdminWorkflowAction.UpdateProfile(
                                AdminProfileUpdateRequest(
                                    name = name.trim(),
                                    username = username.trim(),
                                    email = email.trim(),
                                    phone = phone.trim()
                                )
                            ),
                            onSuccess = { onNavigate(AdminSection.ProfileView) }
                        )
                    },
                    modifier = Modifier.fillMaxWidth()
                ) { Text(stringResource(R.string.save_profile)) }
            }
            "ChangePass" -> AdminCard(stringResource(R.string.change_password)) {
                AdminField(stringResource(R.string.profile_current_password), currentPassword) { currentPassword = it }
                AdminField(stringResource(R.string.profile_new_password), newPassword) { newPassword = it }
                AdminField(stringResource(R.string.profile_confirm_password), confirmation) { confirmation = it }
                Button(
                    enabled = !busy,
                    onClick = {
                        if (newPassword.length < 8 || newPassword != confirmation) {
                            viewModel.showError(context.getString(R.string.workflow_password_invalid))
                        } else perform(
                            action = AdminWorkflowAction.UpdatePassword(
                                AdminPasswordUpdateRequest(
                                    currentPassword = currentPassword,
                                    password = newPassword,
                                    passwordConfirmation = confirmation
                                )
                            ),
                            reloadAfter = false,
                            onSuccess = { onPasswordChanged() }
                        )
                    },
                    modifier = Modifier.fillMaxWidth()
                ) { Text(stringResource(R.string.update_password)) }
            }
            "PostsWall" -> {
                Text(stringResource(R.string.community_wall_title), color = BladeTextPrimary, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Button(onClick = { onNavigate(AdminSection.PostCreate) }, modifier = Modifier.fillMaxWidth()) {
                    Text(stringResource(R.string.new_post))
                }
                (data as? List<*>)?.filterIsInstance<Map<*, *>>().orEmpty().forEach { post ->
                    val id = post["post_id"].asInt()
                    AdminCard(post["date"]?.toString() ?: stringResource(R.string.new_post)) {
                        Text(post["content"]?.toString().orEmpty(), color = BladeTextPrimary)
                        (post["images"] as? List<*>)?.filterIsInstance<String>()?.forEach { image ->
                            PostImage(image)
                        }
                        if (id != null) Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                enabled = !busy,
                                onClick = {
                                    editingPostId = id
                                    postContent = post["content"]?.toString().orEmpty()
                                    selectedPostImage = null
                                    onNavigate(AdminSection.PostCreate)
                                },
                                modifier = Modifier.weight(1f)
                            ) { Text(stringResource(R.string.workflow_edit)) }
                            OutlinedButton(
                                enabled = !busy,
                                onClick = { perform(AdminWorkflowAction.DeletePost(id)) },
                                modifier = Modifier.weight(1f)
                            ) { Text(stringResource(R.string.workflow_delete)) }
                        }
                    }
                }
            }
            "PostCreate" -> AdminCard(stringResource(R.string.new_post)) {
                AdminField(stringResource(R.string.share_prompt_upper), postContent) { postContent = it }
                PostImagePicker(selectedPostImage) { selectedPostImage = it }
                Button(
                    enabled = !busy && postContent.isNotBlank(),
                    onClick = {
                        val body = postContent.toRequestBody("text/plain".toMediaType())
                        val image = selectedPostImage?.let(context::createPostImagePart)
                        perform(
                            action = AdminWorkflowAction.SavePost(editingPostId, body, image),
                            reloadAfter = false,
                            onSuccess = {
                                editingPostId = null
                                postContent = ""
                                selectedPostImage = null
                                onNavigate(AdminSection.PostsWall)
                            }
                        )
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(stringResource(if (editingPostId == null) R.string.publish else R.string.save_changes))
                }
            }
            "BarbersList", "BarberRegister" -> {
                val dashboard = data as? Map<*, *>
                val barbers = dashboard?.get("barbers").asRows()
                if (section == "BarbersList") {
                    Text(stringResource(R.string.admin_category_barbers), color = BladeTextPrimary, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    barbers.forEach { barber ->
                        val id = barber["barber_id"].asInt()
                        val user = barber["username"] as? Map<*, *>
                        AdminCard(user?.get("name")?.toString() ?: stringResource(R.string.barber)) {
                            Text(stringResource(R.string.admin_workflow_barber_id_email, id ?: "—", user?.get("email") ?: ""), color = BladeTextSecondary)
                            if (id != null) OutlinedButton(
                                enabled = !busy,
                                onClick = { perform(AdminWorkflowAction.ToggleBarber(id)) },
                                modifier = Modifier.fillMaxWidth()
                            ) { Text(stringResource(R.string.admin_workflow_toggle_status)) }
                        }
                    }
                    Button(onClick = { onNavigate(AdminSection.BarberRegister) }, modifier = Modifier.fillMaxWidth()) {
                        Text(stringResource(R.string.register_barber))
                    }
                } else AdminCard(stringResource(R.string.register_barber)) {
                    AdminField(stringResource(R.string.workflow_name), name) { name = it }
                    AdminField(stringResource(R.string.auth_username), username) { username = it }
                    AdminField(stringResource(R.string.auth_email), email) { email = it }
                    AdminField(stringResource(R.string.auth_phone), phone) { phone = it }
                    AdminField(stringResource(R.string.admin_workflow_temporary_password), password) { password = it }
                    Button(
                        enabled = !busy,
                        onClick = {
                            if (name.isBlank() || username.isBlank() || email.isBlank() || password.length < 8) {
                                viewModel.showError(context.getString(R.string.admin_workflow_barber_invalid))
                            } else perform(
                                AdminWorkflowAction.CreateBarber(
                                    CreateBarberRequest(
                                        name = name.trim(),
                                        username = username.trim(),
                                        email = email.trim(),
                                        phone = phone.trim().ifEmpty { null },
                                        password = password
                                    )
                                )
                            )
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text(stringResource(R.string.register_barber)) }
                }
            }
            "NovedadesAdmin" -> (data as? List<*>)?.filterIsInstance<Map<*, *>>().orEmpty().forEach { row ->
                val id = row["id"].asInt()
                AdminCard("${noticeTypeLabel(row["type"]?.toString())} · ${noticeStatusLabel(row["status"]?.toString())}") {
                    Text("${row["barber"]?.let { (it as? Map<*, *>)?.get("name") } ?: stringResource(R.string.barber)} · ${row["date"] ?: ""}", color = BladeTextSecondary)
                    Text(row["reason"]?.toString().orEmpty(), color = BladeTextPrimary)
                    if (id != null && row["status"] == "pending") Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = { perform(AdminWorkflowAction.RespondToNotice(id, AvailabilityNoticeDecisionRequest("approved"))) }, modifier = Modifier.weight(1f)) {
                            Text(stringResource(R.string.approve))
                        }
                        OutlinedButton(onClick = { perform(AdminWorkflowAction.RespondToNotice(id, AvailabilityNoticeDecisionRequest("rejected"))) }, modifier = Modifier.weight(1f)) {
                            Text(stringResource(R.string.reject))
                        }
                    }
                }
            }
            "Agenda" -> {
                val rows = (data as? Map<*, *>)?.get("appointments_by_week").asRows()
                Text(stringResource(R.string.weekly_schedule), color = BladeTextPrimary, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                if (rows.isEmpty()) Text(stringResource(R.string.admin_workflow_no_weekly_appointments), color = BladeTextSecondary)
                rows.forEach { AdminCard("${it["appointment_date"] ?: ""} · ${it["appointment_time"] ?: ""}") {
                    Text(stringResource(R.string.workflow_appointment_status, appointmentStatusLabel(it["status"]?.toString())), color = BladeTextSecondary)
                    Text(stringResource(R.string.admin_workflow_client_name, (it["client"] as? Map<*, *>)?.get("name") ?: "—"), color = BladeTextPrimary)
                    Text(stringResource(R.string.barber_label, (it["barber"] as? Map<*, *>)?.get("name") ?: "—"), color = BladeTextPrimary)
                    Text(stringResource(R.string.workflow_services, it["services"].asRows().joinToString { service -> service["name"].toString() }), color = BladeTextSecondary)
                } }
            }
            "Schedule" -> {
                val scheduleData = data as? Map<*, *>
                val barbers = scheduleData?.get("barbers").asRows()
                val schedules = savedSchedules
                val selectedBarberName = barbers.firstOrNull {
                    it["barber_id"].asInt() == barberId.toIntOrNull()
                }?.let { (it["username"] as? Map<*, *>)?.get("name")?.toString() }
                AdminCard(stringResource(R.string.assign_schedule)) {
                    Box {
                        OutlinedButton(
                            enabled = !busy && barbers.isNotEmpty(),
                            onClick = { barberMenuExpanded = true },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(selectedBarberName ?: stringResource(R.string.select_barber))
                        }
                        DropdownMenu(
                            expanded = barberMenuExpanded,
                            onDismissRequest = { barberMenuExpanded = false }
                        ) {
                            barbers.forEach { barber ->
                                val id = barber["barber_id"].asInt() ?: return@forEach
                                val name = (barber["username"] as? Map<*, *>)?.get("name")
                                    ?.toString() ?: stringResource(R.string.admin_workflow_barber_id, id)
                                DropdownMenuItem(
                                    text = { Text(name) },
                                    onClick = {
                                        barberMenuExpanded = false
                                        barberId = id.toString()
                                        viewModel.loadSchedules(id)
                                    }
                                )
                            }
                        }
                    }
                    if (barbers.isEmpty()) {
                        Text(stringResource(R.string.admin_workflow_no_barbers_for_schedule), color = BladeTextSecondary)
                    }
                    AdminWeekdayField(stringResource(R.string.admin_workflow_day_to_change), weekday) { weekday = it }
                    AdminField(stringResource(R.string.admin_workflow_opening_time), openTime) { openTime = it }
                    AdminField(stringResource(R.string.admin_workflow_closing_time), closeTime) { closeTime = it }
                    Text(
                        stringResource(R.string.admin_workflow_current_schedule, schedules.joinToString {
                            "${scheduleDayLabel(scheduleDays.getOrNull((it["weekday"].asInt() ?: 0) - 1).orEmpty(), context)} " +
                                "${it["start_time"]}-${it["end_time"]}"
                        }.ifBlank { context.getString(R.string.admin_workflow_no_schedules) }),
                        color = BladeTextSecondary
                    )
                    Button(
                        enabled = !busy && barberId.toIntOrNull() != null,
                        onClick = {
                            val id = barberId.toIntOrNull()
                            if (id == null || weekday !in setOf("monday", "tuesday", "wednesday", "thursday", "friday", "saturday", "sunday")) {
                                viewModel.showError(context.getString(R.string.admin_workflow_schedule_invalid))
                            } else {
                                val allSchedules = schedules.mapNotNull { row ->
                                    val day = scheduleDays.getOrNull((row["weekday"].asInt() ?: 0) - 1)
                                    day?.let {
                                        it to ScheduleHoursRequest(
                                            startTime = row["start_time"].toString().take(5),
                                            endTime = row["end_time"].toString().take(5)
                                        )
                                    }
                                }.toMap().toMutableMap()
                                allSchedules[weekday] = ScheduleHoursRequest(
                                    startTime = openTime,
                                    endTime = closeTime
                                )
                                perform(
                                    AdminWorkflowAction.UpdateSchedule(
                                        ScheduleUpdateRequest(id, allSchedules)
                                    )
                                )
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text(stringResource(R.string.admin_workflow_save_day_schedule)) }
                }
            }
            "Barberia" -> {
                val settings = (data as? Map<*, *>)?.get("settings") as? Map<*, *>
                AdminCard(stringResource(R.string.admin_workflow_shop_status_hours)) {
                    Text(
                        stringResource(
                            R.string.admin_workflow_current_status,
                            stringResource(if (settings?.get("is_open") == true) R.string.workflow_open_female else R.string.workflow_closed_female)
                        ),
                        color = BladeTextPrimary
                    )
                    AdminField(stringResource(R.string.admin_workflow_business_name), businessName) { businessName = it }
                    AdminField(stringResource(R.string.admin_workflow_opening_time), openTime) { openTime = it }
                    AdminField(stringResource(R.string.admin_workflow_closing_time), closeTime) { closeTime = it }
                    Button(
                        enabled = !busy,
                        onClick = {
                            perform(
                                AdminWorkflowAction.UpdateBarbershop(
                                    BarbershopUpdateRequest(businessName.trim(), openTime, closeTime)
                                )
                            )
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text(stringResource(R.string.admin_workflow_save_shop)) }
                    OutlinedButton(
                        enabled = !busy,
                        onClick = { perform(AdminWorkflowAction.ToggleBarbershop) },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text(stringResource(R.string.admin_workflow_toggle_shop)) }
                }
            }
            "ServiceRegister", "ServicesList" -> {
                val services = (data as? Map<*, *>)?.get("services").asRows()
                if (section == "ServicesList") {
                    Text(stringResource(R.string.admin_category_services), color = BladeTextPrimary, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    services.forEach { row ->
                        val id = row["service_id"].asInt()
                        val price = row["price"].asDouble()?.let { formatMoney(it) } ?: "—"
                        AdminCard(row["name"]?.toString() ?: stringResource(R.string.workflow_service_fallback)) {
                            Text(
                                stringResource(
                                    R.string.workflow_service_price_duration,
                                    price,
                                    row["duration_minutes"].asInt() ?: "—"
                                ),
                                color = BladeTextSecondary
                            )
                            if (id != null) OutlinedButton(
                                enabled = !busy,
                                onClick = { perform(AdminWorkflowAction.DeleteService(id)) },
                                modifier = Modifier.fillMaxWidth()
                            ) { Text(stringResource(R.string.admin_workflow_delete_service)) }
                        }
                    }
                    Button(onClick = { onNavigate(AdminSection.ServiceRegister) }, modifier = Modifier.fillMaxWidth()) {
                        Text(stringResource(R.string.admin_workflow_add_service))
                    }
                } else AdminCard(stringResource(R.string.service_register_title)) {
                    AdminField(stringResource(R.string.workflow_name), name) { name = it }
                    AdminField(stringResource(R.string.field_description), description) { description = it }
                    AdminField(stringResource(R.string.service_price), price) { price = it }
                    AdminField(stringResource(R.string.duration_minutes), duration) { duration = it }
                    Button(enabled = !busy, onClick = {
                        val amount = price.toDoubleOrNull()
                        val minutes = duration.toIntOrNull()
                        if (name.isBlank() || amount == null || minutes == null || minutes < 1) {
                            viewModel.showError(context.getString(R.string.workflow_service_invalid))
                        } else perform(
                            AdminWorkflowAction.CreateService(
                                ServiceCreateRequest(
                                    name = name.trim(),
                                    description = description.trim().ifEmpty { null },
                                    price = amount,
                                    durationMinutes = minutes
                                )
                            )
                        )
                    }, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.save_service)) }
                }
            }
            "FilaConfig" -> {
                val configuration = (data as? Map<*, *>)?.get("configuration") as? Map<*, *>
                AdminCard(stringResource(R.string.admin_workflow_queue_configuration)) {
                    Text(
                        if (configuration == null) stringResource(R.string.admin_workflow_queue_not_scheduled)
                        else stringResource(R.string.admin_workflow_queue_validity, formatDateTime(queueStart), formatDateTime(queueEnd)),
                        color = BladeTextPrimary
                    )
                    AdminDateTimeField(stringResource(R.string.admin_workflow_queue_start), queueStart) { queueStart = it }
                    AdminDateTimeField(stringResource(R.string.admin_workflow_queue_end), queueEnd) { queueEnd = it }
                    AdminField(stringResource(R.string.admin_workflow_queue_interval), queueInterval) { queueInterval = it }
                    Button(enabled = !busy, onClick = {
                        val interval = queueInterval.toIntOrNull()
                        val startMillis = parseDateTimeMillis(queueStart)
                        val endMillis = parseDateTimeMillis(queueEnd)
                        if (
                            startMillis == null ||
                            endMillis == null ||
                            endMillis <= startMillis ||
                            interval !in 5..120
                        ) viewModel.showError(context.getString(R.string.admin_workflow_queue_invalid))
                        else perform(
                            AdminWorkflowAction.UpdateQueue(
                                QueueConfigurationRequest(queueStart, queueEnd, interval ?: 30)
                            )
                        )
                    }, modifier = Modifier.fillMaxWidth()) {
                        Text(stringResource(R.string.admin_workflow_queue_activate))
                    }
                    OutlinedButton(enabled = !busy, onClick = { perform(AdminWorkflowAction.DeactivateQueue) }, modifier = Modifier.fillMaxWidth()) {
                        Text(stringResource(R.string.admin_workflow_queue_deactivate))
                    }
                }
            }
            "Promociones" -> {
                val promotions = (data as? Map<*, *>)?.get("promotions").asRows()
                promotions.forEach { row ->
                    val id = row["promotion_id"].asInt()
                    AdminCard(row["name"]?.toString() ?: stringResource(R.string.admin_workflow_promotion_fallback)) {
                        Text(row["description"]?.toString().orEmpty(), color = BladeTextSecondary)
                        Text(
                            stringResource(
                                R.string.admin_workflow_promotion_dates_status,
                                formatDate(row["start_date"]?.toString()),
                                formatDate(row["expiration_date"]?.toString()),
                                stringResource(if (row["active"] == true) R.string.promotion_current_status else R.string.promotion_inactive_status)
                            ),
                            color = BladeTextSecondary
                        )
                        if (id != null) Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(onClick = {
                                editingPromotionId = id
                                promotionName = row["name"]?.toString().orEmpty()
                                promotionDescription = row["description"]?.toString().orEmpty()
                                promotionTerms = row["terms"]?.toString().orEmpty()
                                startDate = row["start_date"]?.toString().orEmpty()
                                endDate = row["expiration_date"]?.toString().orEmpty()
                            }, modifier = Modifier.weight(1f)) { Text(stringResource(R.string.workflow_edit)) }
                            OutlinedButton(onClick = { perform(AdminWorkflowAction.TogglePromotion(id)) }, modifier = Modifier.weight(1f)) {
                                Text(stringResource(R.string.admin_workflow_toggle_promotion))
                            }
                        }
                    }
                }
                AdminCard(stringResource(if (editingPromotionId == null) R.string.new_promotion else R.string.workflow_edit_promotion)) {
                    AdminField(stringResource(R.string.workflow_name), promotionName) { promotionName = it }
                    AdminField(stringResource(R.string.field_description), promotionDescription) { promotionDescription = it }
                    AdminField(stringResource(R.string.admin_workflow_terms), promotionTerms) { promotionTerms = it }
                    AdminDatePickerField(stringResource(R.string.admin_workflow_start_date), startDate) { startDate = it }
                    AdminDatePickerField(stringResource(R.string.admin_workflow_expiration_date), endDate) { endDate = it }
                    Button(enabled = !busy, onClick = {
                        if (
                            promotionName.isBlank() || promotionDescription.isBlank() ||
                            parseDateMillis(startDate) == null || parseDateMillis(endDate) == null ||
                            endDate < startDate
                        ) viewModel.showError(context.getString(R.string.admin_workflow_promotion_invalid))
                        else {
                            val payload = PromotionRequest(
                                name = promotionName.trim(),
                                description = promotionDescription.trim(),
                                terms = promotionTerms.trim().ifEmpty { null },
                                startDate = startDate,
                                expirationDate = endDate
                            )
                            perform(
                                AdminWorkflowAction.SavePromotion(editingPromotionId, payload),
                                onSuccess = {
                                    editingPromotionId = null
                                    promotionName = ""
                                    promotionDescription = ""
                                    promotionTerms = ""
                                    startDate = ""
                                    endDate = ""
                                }
                            )
                        }
                    }, modifier = Modifier.fillMaxWidth()) {
                        Text(stringResource(if (editingPromotionId == null) R.string.admin_workflow_save_promotion else R.string.admin_workflow_update_promotion))
                    }
                }
            }
            "HistorialBarberos" -> {
                val history = data as? BarberHistoryDto
                AdminCard(stringResource(R.string.admin_workflow_filter_history)) {
                    AdminDatePickerField(stringResource(R.string.admin_workflow_from), historyStartDate) { historyStartDate = it }
                    AdminDatePickerField(stringResource(R.string.admin_workflow_until), historyEndDate) { historyEndDate = it }
                    Button(
                        enabled = !busy,
                        onClick = {
                            if (historyStartDate > historyEndDate) {
                                viewModel.showError(context.getString(R.string.admin_workflow_date_order_invalid))
                            } else {
                                viewModel.load(requestForSection())
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text(stringResource(R.string.admin_workflow_search_completed_appointments)) }
                }
                Text(
                    stringResource(R.string.admin_workflow_completed_count, history?.total ?: 0),
                    color = BladeTextPrimary,
                    fontWeight = FontWeight.SemiBold
                )
                history?.data.orEmpty().forEach { appointment ->
                    AdminAppointmentCard(appointment)
                }
                if (!loading && history?.data.isNullOrEmpty()) {
                    Text(stringResource(R.string.admin_workflow_no_completed_appointments), color = BladeTextSecondary)
                }
            }
            "FidelidadConfig" -> {
                val loyalty = data as? Map<*, *>
                AdminCard(stringResource(R.string.loyalty_program)) {
                    AdminField(stringResource(R.string.visits_required), visitsThreshold) { visitsThreshold = it }
                    AdminField(stringResource(R.string.benefit_description), benefitDescription) { benefitDescription = it }
                    Button(enabled = !busy, onClick = {
                        val threshold = visitsThreshold.toIntOrNull()
                        if (threshold == null) viewModel.showError(context.getString(R.string.admin_workflow_visits_invalid))
                        else perform(
                            AdminWorkflowAction.UpdateLoyalty(
                                LoyaltyConfigurationRequest(threshold, benefitDescription.trim())
                            )
                        )
                    }, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.save_configuration)) }
                    AdminField(stringResource(R.string.admin_workflow_client_id), clientId) { clientId = it }
                    OutlinedButton(enabled = !busy, onClick = {
                        val id = clientId.toIntOrNull()
                        if (id == null) viewModel.showError(context.getString(R.string.admin_workflow_client_id_invalid))
                        else perform(AdminWorkflowAction.RedeemLoyalty(id))
                    }, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.admin_workflow_redeem_benefit)) }
                    AdminRows(loyalty?.get("loyalty_cards"))
                }
            }
            "Notificaciones" -> {
                val rows = (data as? Map<*, *>)?.get("notifications").asRows()
                Button(enabled = !busy, onClick = { perform(AdminWorkflowAction.MarkAllNotificationsRead) }, modifier = Modifier.fillMaxWidth()) {
                    Text(stringResource(R.string.mark_all_read))
                }
                rows.forEach { row ->
                    val id = row["id"].asInt()
                    AdminCard(row["type"]?.toString() ?: stringResource(R.string.notifications)) {
                        Text(row["message"]?.toString().orEmpty(), color = BladeTextPrimary)
                        Text(
                            stringResource(if (row["read"] == true) R.string.workflow_notification_read else R.string.workflow_notification_unread),
                            color = BladeTextSecondary
                        )
                        if (id != null && row["read"] != true) OutlinedButton(onClick = { perform(AdminWorkflowAction.MarkNotificationRead(id)) }) {
                            Text(stringResource(R.string.workflow_mark_read))
                        }
                    }
                }
            }
            "Comisiones" -> {
                val commissionData = data as? Map<*, *>
                AdminCard(stringResource(R.string.admin_workflow_commissions_generated)) {
                    AdminDatePickerField(stringResource(R.string.admin_workflow_from), commissionStartDate) { commissionStartDate = it }
                    AdminDatePickerField(stringResource(R.string.admin_workflow_until), commissionEndDate) { commissionEndDate = it }
                    Button(
                        enabled = !busy,
                        onClick = {
                            if (commissionStartDate > commissionEndDate) {
                                viewModel.showError(context.getString(R.string.admin_workflow_date_order_invalid))
                            } else viewModel.load(requestForSection())
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text(stringResource(R.string.admin_workflow_query_commissions)) }
                    val commissions = (commissionData?.get("commissions") as? List<*>)
                        ?.filterIsInstance<CommissionDto>()
                        .orEmpty()
                    if (commissions.isEmpty()) {
                        Text(stringResource(R.string.admin_workflow_no_commissions), color = BladeTextSecondary)
                    }
                    commissions.forEach { commission ->
                        AdminCard("${formatDate(commission.date)} · Cita #${commission.appointmentId}") {
                            Text(stringResource(R.string.admin_workflow_barber_id, commission.barberId), color = BladeTextSecondary)
                            Text(
                                stringResource(
                                    R.string.admin_workflow_commission_breakdown,
                                    formatMoney(commission.baseAmount),
                                    commission.percentage,
                                    formatMoney(commission.commissionAmount)
                                ),
                                color = BladeTextPrimary
                            )
                        }
                    }
                }
                AdminCard(stringResource(R.string.admin_workflow_commission_rules)) {
                    (commissionData?.get("configurations") as? List<*>)
                        ?.filterIsInstance<CommissionConfigurationDto>()
                        .orEmpty()
                        .forEach { config ->
                        Text(
                            stringResource(
                                R.string.admin_workflow_commission_effective_dates,
                                config.percentage,
                                formatDate(config.effectiveFrom),
                                config.effectiveUntil?.let { formatDate(it) } ?: stringResource(R.string.admin_workflow_no_end_date)
                            ),
                            color = BladeTextSecondary
                        )
                        OutlinedButton(
                            enabled = !busy,
                            onClick = { perform(AdminWorkflowAction.DeleteCommissionConfiguration(config.id)) },
                            modifier = Modifier.fillMaxWidth()
                        ) { Text(stringResource(R.string.admin_workflow_delete_rule)) }
                    }
                    AdminField(stringResource(R.string.admin_workflow_percentage), percentage) { percentage = it }
                    AdminDatePickerField(stringResource(R.string.admin_workflow_effective_from), effectiveFrom) { effectiveFrom = it }
                    AdminDatePickerField(stringResource(R.string.admin_workflow_effective_until), effectiveUntil, allowClear = true) { effectiveUntil = it }
                    AdminField(stringResource(R.string.admin_workflow_service_id_optional), serviceId) { serviceId = it }
                    Button(enabled = !busy, onClick = {
                        val percent = percentage.toDoubleOrNull()
                        if (
                            percent == null || percent !in 0.0..100.0 ||
                            parseDateMillis(effectiveFrom) == null ||
                            (effectiveUntil.isNotBlank() &&
                                (parseDateMillis(effectiveUntil) == null || effectiveUntil < effectiveFrom)) ||
                            (serviceId.isNotBlank() && serviceId.toIntOrNull() == null)
                        ) viewModel.showError(context.getString(R.string.admin_workflow_commission_invalid))
                        else perform(
                            AdminWorkflowAction.CreateCommissionConfiguration(
                                CommissionConfigurationRequest(
                                    percentage = percent,
                                    effectiveFrom = effectiveFrom,
                                    effectiveUntil = effectiveUntil.ifBlank { null },
                                    serviceId = serviceId.toIntOrNull()
                                )
                            )
                        )
                    }, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.admin_workflow_save_rule)) }
                    AdminDatePickerField(stringResource(R.string.admin_workflow_calculate_from), commissionStartDate) { commissionStartDate = it }
                    AdminDatePickerField(stringResource(R.string.admin_workflow_calculate_until), commissionEndDate) { commissionEndDate = it }
                    OutlinedButton(onClick = {
                        if (
                            parseDateMillis(commissionStartDate) == null ||
                            parseDateMillis(commissionEndDate) == null ||
                            commissionStartDate > commissionEndDate
                        ) viewModel.showError(context.getString(R.string.admin_workflow_date_range_invalid))
                        else perform(
                            AdminWorkflowAction.CalculateCommissions(
                                CommissionCalculationRequest(commissionStartDate, commissionEndDate)
                            )
                        )
                    }, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.admin_workflow_calculate_commissions)) }
                }
            }
            "Reportes" -> {
                val report = data as? AdminReportsDto
                AdminCard(stringResource(R.string.admin_workflow_report_period)) {
                    AdminDatePickerField(stringResource(R.string.admin_workflow_from), reportStartDate) { reportStartDate = it }
                    AdminDatePickerField(stringResource(R.string.admin_workflow_until), reportEndDate) { reportEndDate = it }
                    Button(
                        enabled = !busy,
                        onClick = {
                            if (
                                parseDateMillis(reportStartDate) == null ||
                                parseDateMillis(reportEndDate) == null ||
                                reportStartDate > reportEndDate
                            ) viewModel.showError(context.getString(R.string.admin_workflow_date_range_invalid))
                            else viewModel.load(requestForSection())
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text(stringResource(R.string.admin_workflow_update_report)) }
                }
                if (report != null) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        AdminMetricCard(stringResource(R.string.admin_workflow_sales), formatMoney(report.totalRevenue), Modifier.weight(1f))
                        AdminMetricCard(stringResource(R.string.appointments_label), report.appointmentCount.toString(), Modifier.weight(1f))
                    }
                    AdminCard(stringResource(R.string.admin_workflow_summary)) {
                        Text(stringResource(R.string.admin_workflow_average_ticket, formatMoney(report.averageTicket)), color = BladeTextPrimary)
                        Text(
                            "${formatDate(report.startDate)} – ${formatDate(report.endDate)}",
                            color = BladeTextSecondary
                        )
                    }
                    AdminCard(stringResource(R.string.admin_workflow_sales_by_day)) {
                        if (report.dailyRevenue.isEmpty()) {
                            Text(stringResource(R.string.admin_workflow_no_sales), color = BladeTextSecondary)
                        }
                        report.dailyRevenue.forEach { row ->
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(formatDate(row.date), color = BladeTextPrimary)
                                Text(formatMoney(row.total), color = BladeTextPrimary)
                            }
                        }
                    }
                    AdminCard(stringResource(R.string.popular_services)) {
                        if (report.popularServices.isEmpty()) {
                            Text(stringResource(R.string.admin_workflow_no_services_completed), color = BladeTextSecondary)
                        }
                        report.popularServices.forEach { row ->
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(stringResource(R.string.admin_workflow_popular_service_count, row.name, row.frequency), color = BladeTextPrimary)
                                Text(formatMoney(row.totalRevenue), color = BladeTextPrimary)
                            }
                        }
                    }
                }
            }
            "Ingresos" -> {
                val income = data as? Map<*, *>
                val summary = income?.get("summary") as? Map<*, *>
                AdminCard(stringResource(R.string.admin_workflow_filter_income)) {
                    AdminDatePickerField(stringResource(R.string.admin_workflow_from), incomeStartDate) { incomeStartDate = it }
                    AdminDatePickerField(stringResource(R.string.admin_workflow_until), incomeEndDate) { incomeEndDate = it }
                    Button(
                        enabled = !busy,
                        onClick = {
                            if (
                                parseDateMillis(incomeStartDate) == null ||
                                parseDateMillis(incomeEndDate) == null ||
                                incomeStartDate > incomeEndDate
                            ) viewModel.showError(context.getString(R.string.admin_workflow_date_range_invalid))
                            else viewModel.load(requestForSection())
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text(stringResource(R.string.admin_workflow_query_income)) }
                }
                if (summary != null) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        AdminMetricCard(
                            stringResource(R.string.total_collected),
                            formatMoney(summary["total"].asDouble() ?: 0.0),
                            Modifier.weight(1f)
                        )
                        AdminMetricCard(
                            stringResource(R.string.admin_workflow_payments),
                            (summary["appointment_count"].asInt() ?: 0).toString(),
                            Modifier.weight(1f)
                        )
                    }
                }
                (income?.get("data") as? List<*>)?.filterIsInstance<Map<*, *>>()
                    .orEmpty().forEach { payment ->
                        AdminCard(stringResource(R.string.admin_workflow_payment_date, formatDateTime(payment["payment_date"]?.toString()))) {
                            Text(formatMoney(payment["amount"].asDouble() ?: 0.0), color = BladeTextPrimary)
                            Text(
                                stringResource(
                                    R.string.admin_workflow_payment_method,
                                    payment["payment_method"]?.toString()?.ifBlank { null }
                                        ?: stringResource(R.string.admin_workflow_unspecified)
                                ),
                                color = BladeTextSecondary
                            )
                        }
                    }
                if (income != null && (income["data"] as? List<*>)?.isEmpty() != false) {
                    Text(stringResource(R.string.admin_workflow_no_income), color = BladeTextSecondary)
                }
            }
            "InventarioEgresos" -> {
                val bundle = data as? Map<*, *>
                AdminCard(stringResource(R.string.admin_workflow_inventory_title)) {
                    bundle?.get("inventory").asRows().forEach { item ->
                        val id = item["id"].asInt()
                        AdminCard(item["name"]?.toString() ?: stringResource(R.string.admin_workflow_item_fallback)) {
                            Text(
                                stringResource(
                                    R.string.admin_workflow_stock_summary,
                                    item["current_quantity"] ?: "—",
                                    item["unit"] ?: "",
                                    item["minimum_quantity"] ?: "—"
                                ),
                                color = BladeTextSecondary
                            )
                            if (id != null) Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(onClick = {
                                    inventoryItemId = id
                                    itemName = item["name"]?.toString().orEmpty()
                                    itemUnit = item["unit"]?.toString().orEmpty()
                                    minimumQuantity = item["minimum_quantity"]?.toString().orEmpty()
                                    quantity = item["current_quantity"]?.toString().orEmpty()
                                    description = item["description"]?.toString().orEmpty()
                                    viewModel.clearInventoryMovements()
                                }, modifier = Modifier.weight(1f)) { Text(stringResource(R.string.workflow_edit)) }
                                OutlinedButton(
                                    enabled = !busy,
                                    onClick = { perform(AdminWorkflowAction.DeleteInventory(id)) },
                                    modifier = Modifier.weight(1f)
                                ) { Text(stringResource(R.string.workflow_delete)) }
                            }
                            if (id != null) OutlinedButton(
                                onClick = { viewModel.loadInventoryMovements(id) },
                                modifier = Modifier.fillMaxWidth()
                            ) { Text(stringResource(R.string.admin_workflow_view_movements)) }
                            if (movementItemId == id) {
                                Text(stringResource(R.string.admin_workflow_recent_movements), color = BladeTextPrimary, fontWeight = FontWeight.SemiBold)
                                if (movementRows.isEmpty()) {
                                    Text(stringResource(R.string.admin_workflow_no_movements), color = BladeTextSecondary)
                                }
                                movementRows.forEach { movement ->
                                    Text(
                                        "${movementTypeLabel(movement.type)} · ${movement.quantity} ${item["unit"] ?: ""}",
                                        color = BladeTextPrimary
                                    )
                                    Text(
                                        "${movement.reason ?: stringResource(R.string.admin_workflow_no_reason)} · ${formatDateTime(movement.date)} · ${movement.username}",
                                        color = BladeTextSecondary,
                                        fontSize = 12.sp
                                    )
                                }
                            }
                        }
                    }
                    AdminField(stringResource(R.string.workflow_name), itemName) { itemName = it }
                    AdminField(stringResource(R.string.admin_workflow_unit), itemUnit) { itemUnit = it }
                    AdminField(stringResource(R.string.admin_workflow_initial_quantity), quantity) { quantity = it }
                    AdminField(stringResource(R.string.admin_workflow_minimum_quantity), minimumQuantity) { minimumQuantity = it }
                    AdminField(stringResource(R.string.field_description), description) { description = it }
                    Button(enabled = !busy, onClick = {
                        val current = quantity.toDoubleOrNull()
                        val min = minimumQuantity.toDoubleOrNull()
                        if (itemName.isBlank() || itemUnit.isBlank() || current == null || min == null) {
                            viewModel.showError(context.getString(R.string.admin_workflow_inventory_invalid))
                        } else {
                            val id = inventoryItemId
                            val action = if (id == null) {
                                AdminWorkflowAction.CreateInventory(
                                    InventoryCreateRequest(
                                        name = itemName.trim(),
                                        unit = itemUnit.trim(),
                                        currentQuantity = current,
                                        minimumQuantity = min,
                                        description = description.trim().ifEmpty { null }
                                    )
                                )
                            } else {
                                AdminWorkflowAction.UpdateInventory(
                                    id,
                                    InventoryUpdateRequest(
                                        name = itemName.trim(),
                                        unit = itemUnit.trim(),
                                        minimumQuantity = min,
                                        description = description.trim().ifEmpty { null }
                                    )
                                )
                            }
                            perform(
                                action,
                                onSuccess = {
                                    inventoryItemId = null
                                    itemName = ""
                                    itemUnit = ""
                                    quantity = ""
                                    minimumQuantity = ""
                                    description = ""
                                }
                            )
                        }
                    }, modifier = Modifier.fillMaxWidth()) {
                        Text(stringResource(if (inventoryItemId == null) R.string.admin_workflow_add_inventory_item else R.string.admin_workflow_save_inventory_item))
                    }
                    if (inventoryItemId != null) {
                        AdminField(stringResource(R.string.admin_workflow_stock_in_out_quantity), stockAmount) { stockAmount = it }
                        AdminField(stringResource(R.string.admin_workflow_movement_reason), stockReason) { stockReason = it }
                        AdminField(stringResource(R.string.admin_workflow_adjusted_stock), adjustedQuantity) { adjustedQuantity = it }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(enabled = !busy, onClick = {
                                val amount = stockAmount.toDoubleOrNull()
                                val id = inventoryItemId
                                if (amount == null || amount <= 0 || id == null) {
                                    viewModel.showError(context.getString(R.string.admin_workflow_positive_quantity))
                                } else perform(
                                    AdminWorkflowAction.StockIn(
                                        id,
                                        InventoryQuantityRequest(amount, stockReason.trim().ifEmpty { null })
                                    ),
                                    onSuccess = { viewModel.loadInventoryMovements(id) }
                                )
                            }, modifier = Modifier.weight(1f)) { Text(stringResource(R.string.barber_queue_start)) }
                            OutlinedButton(enabled = !busy, onClick = {
                                val amount = stockAmount.toDoubleOrNull()
                                val id = inventoryItemId
                                if (amount == null || amount <= 0 || id == null) {
                                    viewModel.showError(context.getString(R.string.admin_workflow_positive_quantity))
                                } else perform(
                                    AdminWorkflowAction.StockOut(
                                        id,
                                        InventoryQuantityRequest(amount, stockReason.trim().ifEmpty { null })
                                    ),
                                    onSuccess = { viewModel.loadInventoryMovements(id) }
                                )
                            }, modifier = Modifier.weight(1f)) { Text(stringResource(R.string.admin_workflow_stock_out)) }
                        }
                        OutlinedButton(enabled = !busy, onClick = {
                            val amount = adjustedQuantity.toDoubleOrNull()
                            val id = inventoryItemId
                            if (amount == null || amount < 0 || id == null) {
                                viewModel.showError(context.getString(R.string.admin_workflow_quantity_invalid))
                            } else perform(
                                AdminWorkflowAction.AdjustStock(
                                    id,
                                    InventoryAdjustmentRequest(amount, stockReason.trim().ifEmpty { null })
                                ),
                                onSuccess = { viewModel.loadInventoryMovements(id) }
                            )
                        }, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.admin_workflow_adjust_inventory)) }
                    }
                }
                AdminCard(stringResource(R.string.admin_workflow_register_expense)) {
                    AdminField(stringResource(R.string.admin_workflow_category), expenseCategory) { expenseCategory = it }
                    AdminField(stringResource(R.string.field_description), expenseDescription) { expenseDescription = it }
                    AdminField(stringResource(R.string.admin_workflow_amount), expenseAmount) { expenseAmount = it }
                    AdminDatePickerField(stringResource(R.string.admin_workflow_expense_date), expenseDate) { expenseDate = it }
                    Button(enabled = !busy, onClick = {
                        val amount = expenseAmount.toDoubleOrNull()
                        if (
                            expenseCategory.isBlank() || expenseDescription.isBlank() ||
                            amount == null || amount <= 0 || parseDateMillis(expenseDate) == null
                        ) viewModel.showError(context.getString(R.string.admin_workflow_expense_invalid))
                        else {
                            val payload = ExpenseRequest(
                                category = expenseCategory.trim(),
                                description = expenseDescription.trim(),
                                amount = amount,
                                date = expenseDate
                            )
                            val action = expenseId?.let {
                                AdminWorkflowAction.UpdateExpense(it, payload)
                            } ?: AdminWorkflowAction.CreateExpense(payload)
                            perform(
                                action,
                                onSuccess = {
                                    expenseId = null
                                    expenseCategory = ""
                                    expenseDescription = ""
                                    expenseAmount = ""
                                    expenseDate = todayDate()
                                }
                            )
                        }
                    }, modifier = Modifier.fillMaxWidth()) {
                        Text(stringResource(if (expenseId == null) R.string.admin_workflow_save_expense else R.string.admin_workflow_update_expense))
                    }
                    Text(stringResource(R.string.admin_workflow_registered_expenses), color = BladeTextPrimary, fontWeight = FontWeight.Bold)
                    bundle?.get("expenses").asRows().forEach { expense ->
                        val id = expense["id"].asInt()
                        AdminCard(expense["description"]?.toString() ?: stringResource(R.string.admin_workflow_expense_fallback)) {
                            Text(
                                "${formatDate(expense["date"]?.toString())} · ${formatMoney(expense["amount"].asDouble() ?: 0.0)} · ${expense["category"]}",
                                color = BladeTextSecondary
                            )
                            if (id != null) Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(onClick = {
                                    expenseId = id
                                    expenseCategory = expense["category"]?.toString().orEmpty()
                                    expenseDescription = expense["description"]?.toString().orEmpty()
                                    expenseAmount = expense["amount"]?.toString().orEmpty()
                                    expenseDate = expense["date"]?.toString().orEmpty()
                                }, modifier = Modifier.weight(1f)) { Text(stringResource(R.string.workflow_edit)) }
                                OutlinedButton(
                                    enabled = !busy,
                                    onClick = { perform(AdminWorkflowAction.DeleteExpense(id)) },
                                    modifier = Modifier.weight(1f)
                                ) { Text(stringResource(R.string.workflow_delete)) }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminCard(title: String, content: @Composable ColumnScope.() -> Unit) {
    androidx.compose.material3.Card(
        modifier = Modifier.fillMaxWidth(),
        shape = androidx.compose.foundation.shape.RoundedCornerShape(20.dp),
        elevation = androidx.compose.material3.CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = androidx.compose.material3.CardDefaults.cardColors(containerColor = com.example.bladebarber.core.theme.BladeCardBg)
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(title, color = BladeGold, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            content()
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AdminDatePickerField(
    label: String,
    value: String,
    allowClear: Boolean = false,
    onChange: (String) -> Unit
) {
    var pickerVisible by remember { mutableStateOf(false) }
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        OutlinedButton(onClick = { pickerVisible = true }, modifier = Modifier.fillMaxWidth()) {
            Text(
                stringResource(
                    R.string.admin_workflow_field_value,
                    label,
                    formatDate(value).takeUnless { value.isBlank() }
                        ?: stringResource(R.string.admin_workflow_select_date)
                )
            )
        }
        if (allowClear && value.isNotBlank()) {
            TextButton(onClick = { onChange("") }) {
                Text(stringResource(R.string.admin_workflow_clear_date))
            }
        }
    }
    if (pickerVisible) {
        key(value) {
            val datePickerState = rememberDatePickerState(
                initialSelectedDateMillis = parseDateMillis(value) ?: todayUtcMillis()
            )
            DatePickerDialog(
                onDismissRequest = { pickerVisible = false },
                confirmButton = {
                    TextButton(
                        enabled = datePickerState.selectedDateMillis != null,
                        onClick = {
                            datePickerState.selectedDateMillis?.let { onChange(formatIsoDate(it)) }
                            pickerVisible = false
                        }
                    ) { Text(stringResource(R.string.workflow_accept)) }
                },
                dismissButton = {
                    TextButton(onClick = { pickerVisible = false }) {
                        Text(stringResource(R.string.cancel))
                    }
                }
            ) {
                DatePicker(state = datePickerState)
            }
        }
    }
}

@Composable
private fun AdminDateTimeField(label: String, value: String, onChange: (String) -> Unit) {
    val context = LocalContext.current
    OutlinedButton(
        onClick = {
            val calendar = Calendar.getInstance().apply {
                timeInMillis = parseDateTimeMillis(value) ?: System.currentTimeMillis()
            }
            PlatformDatePickerDialog(
                context,
                { _, year, month, day ->
                    calendar.set(year, month, day)
                    TimePickerDialog(
                        context,
                        { _, hour, minute ->
                            calendar.set(Calendar.HOUR_OF_DAY, hour)
                            calendar.set(Calendar.MINUTE, minute)
                            calendar.set(Calendar.SECOND, 0)
                            calendar.set(Calendar.MILLISECOND, 0)
                            onChange(formatIsoDateTime(calendar.time))
                        },
                        calendar.get(Calendar.HOUR_OF_DAY),
                        calendar.get(Calendar.MINUTE),
                        true
                    ).show()
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
            ).show()
        },
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            stringResource(
                R.string.admin_workflow_field_value,
                label,
                formatDateTime(value).takeUnless { value.isBlank() }
                    ?: stringResource(R.string.admin_workflow_choose_datetime)
            )
        )
    }
}

@Composable
private fun AdminMetricCard(title: String, value: String, modifier: Modifier = Modifier) {
    AdminCard(title) {
        Text(value, color = BladeTextPrimary, fontSize = 20.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun AdminAppointmentCard(appointment: AdminAppointmentDto) {
    AdminCard("${formatDate(appointment.date)} · ${appointment.time}") {
        Text(stringResource(R.string.admin_workflow_client_name, appointment.client?.name ?: "—"), color = BladeTextPrimary)
        Text(stringResource(R.string.barber_label, appointment.barber?.name ?: "—"), color = BladeTextSecondary)
        Text(
            stringResource(
                R.string.workflow_services,
                appointment.services.joinToString { it.name }.ifBlank {
                    stringResource(R.string.admin_workflow_no_services)
                }
            ),
            color = BladeTextSecondary
        )
        Text(
            stringResource(
                R.string.admin_workflow_duration_total,
                appointment.durationMinutes,
                formatMoney(appointment.total)
            ),
            color = BladeTextPrimary
        )
        Text(stringResource(R.string.workflow_appointment_status, appointmentStatusLabel(appointment.status)), color = BladeTextSecondary)
    }
}

@Composable
private fun AdminField(label: String, value: String, onChange: (String) -> Unit) {
    val isPassword = label.contains("contraseña", ignoreCase = true) ||
        label.contains("password", ignoreCase = true)
    OutlinedTextField(
        value,
        onChange,
        label = { Text(label) },
        modifier = Modifier.fillMaxWidth(),
        visualTransformation = if (isPassword) PasswordVisualTransformation() else androidx.compose.ui.text.input.VisualTransformation.None,
        keyboardOptions = if (isPassword) KeyboardOptions(keyboardType = KeyboardType.Password) else KeyboardOptions.Default
    )
}

@Composable
private fun AdminWeekdayField(label: String, value: String, onChange: (String) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    val context = LocalContext.current
    Box {
        OutlinedButton(onClick = { expanded = true }, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(R.string.admin_workflow_field_value, label, scheduleDayLabel(value, context)))
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            scheduleDays.forEach { day ->
                DropdownMenuItem(
                    text = { Text(scheduleDayLabel(day, context)) },
                    onClick = {
                        onChange(day)
                        expanded = false
                    }
                )
            }
        }
    }
}

@Composable
private fun AdminRows(value: Any?) {
    val rows = value.asRows()
    if (rows.isEmpty()) {
        Text(stringResource(R.string.admin_workflow_no_records), color = BladeTextSecondary)
        return
    }
    rows.forEach { row ->
        val title = row["name"]?.toString() ?: row["date"]?.toString()
            ?: row["appointment_date"]?.toString() ?: stringResource(R.string.workflow_information)
        AdminCard(title) { AdminData(row) }
    }
}

@Composable
private fun AdminData(row: Map<*, *>) {
    row.entries.filter { it.key.toString() !in setOf("password_hash", "id") }.forEach { (key, value) ->
        Text(
            "${localizedDataFieldLabel(key.toString())}: ${value ?: "—"}",
            color = BladeTextSecondary,
            fontSize = 12.sp
        )
    }
}

private fun Any?.asRows(): List<Map<*, *>> {
    val direct = this as? List<*>
    if (direct != null) return direct.filterIsInstance<Map<*, *>>()
    val wrapped = this as? Map<*, *>
    return (wrapped?.get("data") as? List<*>)?.filterIsInstance<Map<*, *>>().orEmpty()
}

private fun Any?.asInt(): Int? = (this as? Number)?.toInt()

private fun Any?.asDouble(): Double? = (this as? Number)?.toDouble()

private fun todayDate(): String = formatIsoDate(System.currentTimeMillis())

private fun monthStartDate(): String {
    val calendar = Calendar.getInstance().apply {
        set(Calendar.DAY_OF_MONTH, 1)
    }
    return SimpleDateFormat("yyyy-MM-dd", Locale.US).format(calendar.time)
}

private fun scheduleDayLabel(day: String, context: android.content.Context): String = when (day) {
    "monday" -> context.getString(R.string.day_monday)
    "tuesday" -> context.getString(R.string.day_tuesday)
    "wednesday" -> context.getString(R.string.day_wednesday)
    "thursday" -> context.getString(R.string.day_thursday)
    "friday" -> context.getString(R.string.day_friday)
    "saturday" -> context.getString(R.string.day_saturday)
    "sunday" -> context.getString(R.string.day_sunday)
    else -> context.getString(R.string.admin_workflow_select_day)
}

private fun todayUtcMillis(): Long {
    val calendar = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }
    return calendar.timeInMillis
}

private fun parseDateMillis(value: String): Long? {
    if (value.isBlank()) return null
    val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
        isLenient = false
        timeZone = TimeZone.getTimeZone("UTC")
    }
    val position = ParsePosition(0)
    val parsed = formatter.parse(value.take(10), position) ?: return null
    return parsed.time.takeIf { position.index == 10 }
}

private fun formatIsoDate(millis: Long): String =
    SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
        timeZone = TimeZone.getTimeZone("UTC")
    }.format(Date(millis))

@Composable
private fun formatDate(value: String?): String {
    if (value.isNullOrBlank()) return stringResource(R.string.admin_workflow_no_date)
    val millis = parseDateMillis(value) ?: return value
    val locale = LocalContext.current.resources.configuration.locales[0]
    return SimpleDateFormat("d MMM yyyy", locale).apply {
        timeZone = TimeZone.getTimeZone("UTC")
    }.format(Date(millis))
}

private fun parseDateTimeMillis(value: String): Long? {
    if (value.isBlank()) return null
    val normalized = value.take(19)
    val formatter = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US).apply {
        isLenient = false
    }
    val position = ParsePosition(0)
    return formatter.parse(normalized, position)?.time
        ?.takeIf { position.index == normalized.length }
}

private fun formatIsoDateTime(date: Date): String =
    SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US).format(date)

@Composable
private fun formatDateTime(value: String?): String {
    if (value.isNullOrBlank()) return stringResource(R.string.admin_workflow_no_date)
    val millis = parseDateTimeMillis(value) ?: return value
    val locale = LocalContext.current.resources.configuration.locales[0]
    return SimpleDateFormat("d MMM yyyy, HH:mm", locale).format(Date(millis))
}

@Composable
private fun formatMoney(value: Double): String =
    formatCopAmount(value, LocalContext.current.resources.configuration.locales[0])

@Composable
private fun appointmentStatusLabel(status: String?): String = stringResource(
    when (status) {
        "pending" -> R.string.appointment_status_pending
        "confirmed" -> R.string.appointment_status_confirmed
        "completed" -> R.string.appointment_status_done
        "cancelled" -> R.string.appointment_status_cancelled
        else -> R.string.workflow_unknown_status
    }
)

@Composable
private fun movementTypeLabel(type: String): String = stringResource(
    when (type) {
        "stock_in" -> R.string.admin_workflow_stock_in
        "stock_out" -> R.string.admin_workflow_stock_out
        "adjustment" -> R.string.admin_workflow_adjustment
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

private val scheduleDays = listOf(
    "monday", "tuesday", "wednesday", "thursday", "friday", "saturday", "sunday"
)
