package com.example.bladebarber.features.admin.presentation.views

import android.app.DatePickerDialog as PlatformDatePickerDialog
import android.app.TimePickerDialog
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.foundation.layout.height
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.bladebarber.core.theme.BladeBorder
import com.example.bladebarber.core.theme.BladeError
import com.example.bladebarber.core.theme.BladeGold
import com.example.bladebarber.core.theme.BladeGoldVariant
import com.example.bladebarber.core.theme.BladeInfo
import com.example.bladebarber.core.theme.BladeSuccess
import com.example.bladebarber.core.theme.BladeSurfaceHigh
import com.example.bladebarber.core.theme.BladeTextMuted
import com.example.bladebarber.core.theme.BladeTextPrimary
import com.example.bladebarber.core.theme.BladeTextSecondary
import com.example.bladebarber.core.theme.BladeViolet
import com.example.bladebarber.core.theme.BladeWarning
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
import com.example.bladebarber.features.shared.presentation.views.BladeAvatar
import com.example.bladebarber.features.shared.presentation.views.BladeCard
import com.example.bladebarber.features.shared.presentation.views.BladeDivider
import com.example.bladebarber.features.shared.presentation.views.BladeEmptyState
import com.example.bladebarber.features.shared.presentation.views.BladeEyebrow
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
import com.example.bladebarber.features.shared.presentation.views.BladeStatTile
import com.example.bladebarber.features.shared.presentation.views.BladeStatusPill
import com.example.bladebarber.features.shared.presentation.views.BladeTone
import com.example.bladebarber.features.shared.presentation.views.bladeTextFieldColors
import com.example.bladebarber.features.shared.presentation.views.bladeToneForStatus
import com.example.bladebarber.features.shared.presentation.views.color
import com.example.bladebarber.features.shared.presentation.views.PostImage
import com.example.bladebarber.features.shared.presentation.views.PostImagePicker
import com.example.bladebarber.features.shared.presentation.views.ProfilePhotoEditor
import com.example.bladebarber.features.shared.presentation.views.DashboardActivityCard
import com.example.bladebarber.features.shared.presentation.views.DashboardActivityPoint
import com.example.bladebarber.features.shared.presentation.views.DashboardMetricCard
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
        BladeEmptyState(stringResource(R.string.admin_preview_no_connection), Modifier.padding(16.dp), icon = Icons.Default.CloudOff)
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
    var loyaltySearch by remember(section) { mutableStateOf("") }
    var redeemCandidate by remember(section) { mutableStateOf<Pair<Int, String>?>(null) }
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
            queueInterval = queueIntervalDisplayValue(configuration?.get("service_interval_minutes"))
        }
    }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        if (loading) BladeLoadingBar()
        message?.let { BladeNoticeBanner(localizedWorkflowMessage(it)) }

        when (section) {
            "Welcome" -> {
                val dashboard = data as? Map<*, *>
                val barbers = dashboard?.get("barbers").asRows()
                val services = dashboard?.get("services").asRows()
                val appointments = dashboard?.get("appointments_by_week").asRows()
                val activity = appointments
                    .mapNotNull { appointment ->
                        appointment["appointment_date"]?.toString()?.take(10)
                    }
                    .groupingBy { it }
                    .eachCount()
                    .toSortedMap()
                    .map { (date, count) ->
                        DashboardActivityPoint(date.takeLast(5), count)
                    }
                BladeHeroHeader(
                    title = stringResource(R.string.admin_panel),
                    subtitle = stringResource(R.string.admin_welcome_subtitle),
                    icon = AdminSection.Welcome.icon,
                    eyebrow = stringResource(R.string.dashboard_overview)
                )
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    DashboardMetricCard(
                        stringResource(R.string.admin_category_barbers),
                        barbers.size.toString(),
                        Icons.Default.Group,
                        Modifier.weight(1f),
                        accent = BladeGold
                    )
                    DashboardMetricCard(
                        stringResource(R.string.admin_category_services),
                        services.size.toString(),
                        Icons.Default.ContentCut,
                        Modifier.weight(1f),
                        accent = BladeInfo
                    )
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    DashboardMetricCard(
                        stringResource(R.string.dashboard_week_appointments),
                        appointments.size.toString(),
                        Icons.Default.CalendarMonth,
                        Modifier.weight(1f),
                        accent = BladeSuccess
                    )
                    DashboardMetricCard(
                        stringResource(R.string.availability_notices),
                        (dashboard?.get("pending_notices").asInt() ?: 0).toString(),
                        Icons.Default.Notifications,
                        Modifier.weight(1f),
                        accent = BladeViolet
                    )
                }
                DashboardActivityCard(
                    title = stringResource(R.string.dashboard_week_activity),
                    points = activity,
                    emptyMessage = stringResource(R.string.admin_workflow_no_weekly_appointments)
                )
                AdminCard(stringResource(R.string.quick_access), icon = Icons.Default.Bolt) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        BladeSecondaryButton(
                            text = stringResource(R.string.admin_category_barbers),
                            onClick = { onNavigate(AdminSection.BarbersList) },
                            modifier = Modifier.weight(1f),
                            icon = Icons.Default.Group
                        )
                        BladeSecondaryButton(
                            text = stringResource(R.string.admin_category_services),
                            onClick = { onNavigate(AdminSection.ServicesList) },
                            modifier = Modifier.weight(1f),
                            icon = Icons.Default.ContentCut
                        )
                    }
                    BladePrimaryButton(
                        text = stringResource(R.string.admin_nav_view_schedule),
                        onClick = { onNavigate(AdminSection.Agenda) },
                        modifier = Modifier.fillMaxWidth(),
                        icon = Icons.Default.CalendarMonth
                    )
                }
            }
            "ProfileView" -> {
                val user = (data as? Map<*, *>)?.get("user") as? Map<*, *>
                BladeCard(highlighted = true) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        BladeAvatar(user?.get("name")?.toString().orEmpty(), size = 64.dp)
                        Spacer(Modifier.width(14.dp))
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            BladeEyebrow(stringResource(R.string.admin_nav_view_profile))
                            Text(
                                user?.get("name")?.toString() ?: "—",
                                color = BladeTextPrimary,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            user?.get("email")?.toString()?.let {
                                Text(it, color = BladeTextSecondary, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                    BladeDivider()
                    AdminData(user ?: emptyMap<String, Any?>())
                    BladePrimaryButton(
                        text = stringResource(R.string.edit_profile),
                        onClick = { onNavigate(AdminSection.ProfileEdit) },
                        modifier = Modifier.fillMaxWidth(),
                        icon = Icons.Default.Edit
                    )
                }
            }
            "ProfileEdit" -> AdminCard(stringResource(R.string.edit_profile), icon = AdminSection.ProfileEdit.icon) {
                val user = (data as? Map<*, *>)?.get("user") as? Map<*, *>
                ProfilePhotoEditor(
                    currentPhoto = user?.get("photo")?.toString(),
                    isBusy = busy,
                    onUpload = { image ->
                        perform(AdminWorkflowAction.UploadProfilePhoto(image))
                    },
                    onError = viewModel::showError
                )
                AdminField(stringResource(R.string.workflow_name), name, icon = Icons.Default.Person) { name = it }
                AdminField(stringResource(R.string.auth_username), username, icon = Icons.Default.AlternateEmail) { username = it }
                AdminField(stringResource(R.string.auth_email), email, icon = Icons.Default.Email) { email = it }
                AdminField(stringResource(R.string.auth_phone), phone, icon = Icons.Default.Phone) { phone = it }
                BladePrimaryButton(
                    text = stringResource(R.string.save_profile),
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
                    modifier = Modifier.fillMaxWidth(),
                    icon = Icons.Default.Save
                )
            }
            "ChangePass" -> AdminCard(stringResource(R.string.change_password), icon = AdminSection.ChangePass.icon) {
                AdminField(stringResource(R.string.profile_current_password), currentPassword, icon = Icons.Default.Lock) { currentPassword = it }
                AdminField(stringResource(R.string.profile_new_password), newPassword, icon = Icons.Default.LockReset) { newPassword = it }
                AdminField(stringResource(R.string.profile_confirm_password), confirmation, icon = Icons.Default.Key) { confirmation = it }
                BladePrimaryButton(
                    text = stringResource(R.string.update_password),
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
                    modifier = Modifier.fillMaxWidth(),
                    icon = Icons.Default.LockReset
                )
            }
            "PostsWall" -> {
                val posts = (data as? List<*>)?.filterIsInstance<Map<*, *>>().orEmpty()
                AdminListHeader(stringResource(R.string.community_wall_title), posts.size)
                BladePrimaryButton(
                    text = stringResource(R.string.new_post),
                    onClick = { onNavigate(AdminSection.PostCreate) },
                    modifier = Modifier.fillMaxWidth(),
                    icon = Icons.Default.Add
                )
                if (!loading && posts.isEmpty()) {
                    BladeEmptyState(stringResource(R.string.admin_workflow_no_records), icon = AdminSection.PostsWall.icon)
                }
                posts.forEach { post ->
                    val id = post["post_id"].asInt()
                    BladeCard {
                        AdminItemHeader(
                            icon = AdminSection.PostsWall.icon,
                            title = post["date"]?.toString() ?: stringResource(R.string.new_post)
                        )
                        Text(
                            post["content"]?.toString().orEmpty(),
                            color = BladeTextPrimary,
                            fontSize = 14.sp,
                            lineHeight = 20.sp
                        )
                        (post["images"] as? List<*>)?.filterIsInstance<String>()?.forEach { image ->
                            PostImage(image)
                        }
                        if (id != null) Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            BladeSecondaryButton(
                                text = stringResource(R.string.workflow_edit),
                                enabled = !busy,
                                onClick = {
                                    editingPostId = id
                                    postContent = post["content"]?.toString().orEmpty()
                                    selectedPostImage = null
                                    onNavigate(AdminSection.PostCreate)
                                },
                                modifier = Modifier.weight(1f),
                                icon = Icons.Default.Edit
                            )
                            BladeSecondaryButton(
                                text = stringResource(R.string.workflow_delete),
                                enabled = !busy,
                                onClick = { perform(AdminWorkflowAction.DeletePost(id)) },
                                modifier = Modifier.weight(1f),
                                icon = Icons.Default.Delete,
                                tone = BladeTone.Danger
                            )
                        }
                    }
                }
            }
            "PostCreate" -> AdminCard(
                stringResource(R.string.new_post),
                icon = if (editingPostId == null) AdminSection.PostCreate.icon else Icons.Default.Edit,
                highlighted = editingPostId != null
            ) {
                AdminField(stringResource(R.string.share_prompt_upper), postContent, icon = Icons.Default.EditNote) { postContent = it }
                PostImagePicker(selectedPostImage) { selectedPostImage = it }
                BladePrimaryButton(
                    text = stringResource(if (editingPostId == null) R.string.publish else R.string.save_changes),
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
                    modifier = Modifier.fillMaxWidth(),
                    icon = if (editingPostId == null) Icons.Default.Publish else Icons.Default.Save
                )
            }
            "BarbersList", "BarberRegister" -> {
                val dashboard = data as? Map<*, *>
                val barbers = dashboard?.get("barbers").asRows()
                if (section == "BarbersList") {
                    AdminListHeader(stringResource(R.string.admin_category_barbers), barbers.size)
                    if (!loading && barbers.isEmpty()) {
                        BladeEmptyState(stringResource(R.string.workflow_no_barbers), icon = Icons.Default.Group)
                    }
                    barbers.forEach { barber ->
                        val id = barber["barber_id"].asInt()
                        val user = barber["username"] as? Map<*, *>
                        val barberName = user?.get("name")?.toString() ?: stringResource(R.string.barber)
                        BladeCard {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                BladeAvatar(barberName, size = 48.dp)
                                Spacer(Modifier.width(12.dp))
                                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        barberName,
                                        color = BladeTextPrimary,
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        stringResource(R.string.admin_workflow_barber_id_email, id ?: "—", user?.get("email") ?: ""),
                                        color = BladeTextSecondary,
                                        fontSize = 12.sp,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Icon(Icons.Default.ContentCut, contentDescription = null, tint = BladeGold.copy(alpha = 0.6f), modifier = Modifier.size(18.dp))
                            }
                            if (id != null) BladeSecondaryButton(
                                text = stringResource(R.string.admin_workflow_toggle_status),
                                enabled = !busy,
                                onClick = { perform(AdminWorkflowAction.ToggleBarber(id)) },
                                modifier = Modifier.fillMaxWidth(),
                                icon = Icons.Default.PowerSettingsNew
                            )
                        }
                    }
                    BladePrimaryButton(
                        text = stringResource(R.string.register_barber),
                        onClick = { onNavigate(AdminSection.BarberRegister) },
                        modifier = Modifier.fillMaxWidth(),
                        icon = Icons.Default.PersonAdd
                    )
                } else AdminCard(stringResource(R.string.register_barber), icon = AdminSection.BarberRegister.icon) {
                    AdminField(stringResource(R.string.workflow_name), name, icon = Icons.Default.Person) { name = it }
                    AdminField(stringResource(R.string.auth_username), username, icon = Icons.Default.AlternateEmail) { username = it }
                    AdminField(stringResource(R.string.auth_email), email, icon = Icons.Default.Email) { email = it }
                    AdminField(stringResource(R.string.auth_phone), phone, icon = Icons.Default.Phone) { phone = it }
                    AdminField(stringResource(R.string.admin_workflow_temporary_password), password, icon = Icons.Default.Key) { password = it }
                    BladePrimaryButton(
                        text = stringResource(R.string.register_barber),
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
                        modifier = Modifier.fillMaxWidth(),
                        icon = Icons.Default.PersonAdd
                    )
                }
            }
            "NovedadesAdmin" -> {
                val notices = (data as? List<*>)?.filterIsInstance<Map<*, *>>().orEmpty()
                AdminListHeader(stringResource(R.string.availability_notices), notices.size)
                if (!loading && notices.isEmpty()) {
                    BladeEmptyState(stringResource(R.string.admin_workflow_no_records), icon = AdminSection.NovedadesAdmin.icon)
                }
                notices.forEach { row ->
                    val id = row["id"].asInt()
                    val tone = bladeToneForStatus(row["status"]?.toString())
                    BladeCard(highlighted = row["status"] == "pending") {
                        AdminItemHeader(
                            icon = Icons.Default.EventBusy,
                            title = noticeTypeLabel(row["type"]?.toString()),
                            subtitle = "${row["barber"]?.let { (it as? Map<*, *>)?.get("name") } ?: stringResource(R.string.barber)} · ${row["date"] ?: ""}",
                            accent = tone.color()
                        ) {
                            BladeStatusPill(noticeStatusLabel(row["status"]?.toString()), tone)
                        }
                        val reason = row["reason"]?.toString().orEmpty()
                        if (reason.isNotBlank()) {
                            BladeInsetRow {
                                Icon(Icons.Default.FormatQuote, contentDescription = null, tint = BladeGold, modifier = Modifier.size(18.dp))
                                Text(reason, color = BladeTextPrimary, fontSize = 13.sp, lineHeight = 18.sp, modifier = Modifier.weight(1f))
                            }
                        }
                        if (id != null && row["status"] == "pending") Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            BladePrimaryButton(
                                text = stringResource(R.string.approve),
                                onClick = { perform(AdminWorkflowAction.RespondToNotice(id, AvailabilityNoticeDecisionRequest("approved"))) },
                                modifier = Modifier.weight(1f),
                                icon = Icons.Default.Check
                            )
                            BladeSecondaryButton(
                                text = stringResource(R.string.reject),
                                onClick = { perform(AdminWorkflowAction.RespondToNotice(id, AvailabilityNoticeDecisionRequest("rejected"))) },
                                modifier = Modifier.weight(1f),
                                icon = Icons.Default.Close,
                                tone = BladeTone.Danger
                            )
                        }
                    }
                }
            }
            "Agenda" -> {
                val rows = (data as? Map<*, *>)?.get("appointments_by_week").asRows()
                AdminListHeader(stringResource(R.string.weekly_schedule), rows.size)
                if (rows.isEmpty()) {
                    BladeEmptyState(stringResource(R.string.admin_workflow_no_weekly_appointments), icon = Icons.Default.EventBusy)
                }
                rows.forEach {
                    val status = it["status"]?.toString()
                    BladeCard {
                        AdminItemHeader(
                            icon = Icons.Default.Event,
                            title = "${it["appointment_date"] ?: ""}",
                            subtitle = "${it["appointment_time"] ?: ""}",
                            accent = bladeToneForStatus(status).color()
                        ) {
                            BladeStatusPill(appointmentStatusLabel(status), bladeToneForStatus(status))
                        }
                        BladeDivider()
                        BladeInfoRow(
                            localizedDataFieldLabel("client"),
                            "${(it["client"] as? Map<*, *>)?.get("name") ?: "—"}",
                            icon = Icons.Default.Person
                        )
                        BladeInfoRow(
                            localizedDataFieldLabel("barber"),
                            "${(it["barber"] as? Map<*, *>)?.get("name") ?: "—"}",
                            icon = Icons.Default.ContentCut
                        )
                        BladeInfoRow(
                            localizedDataFieldLabel("services"),
                            it["services"].asRows().joinToString { service -> service["name"].toString() },
                            icon = Icons.Default.Spa
                        )
                    }
                }
            }
            "Schedule" -> {
                val scheduleData = data as? Map<*, *>
                val barbers = scheduleData?.get("barbers").asRows()
                val schedules = savedSchedules
                val selectedBarberName = barbers.firstOrNull {
                    it["barber_id"].asInt() == barberId.toIntOrNull()
                }?.let { (it["username"] as? Map<*, *>)?.get("name")?.toString() }
                AdminCard(stringResource(R.string.assign_schedule), icon = AdminSection.Schedule.icon) {
                    Box {
                        AdminPickerButton(
                            label = stringResource(R.string.barber),
                            value = selectedBarberName ?: stringResource(R.string.select_barber),
                            icon = Icons.Default.Person,
                            enabled = !busy && barbers.isNotEmpty(),
                            onClick = { barberMenuExpanded = true }
                        )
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
                        BladeNoticeBanner(stringResource(R.string.admin_workflow_no_barbers_for_schedule), tone = BladeTone.Info)
                    }
                    AdminWeekdayField(stringResource(R.string.admin_workflow_day_to_change), weekday) { weekday = it }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        AdminField(stringResource(R.string.admin_workflow_opening_time), openTime, Modifier.weight(1f), Icons.Default.WbSunny) { openTime = it }
                        AdminField(stringResource(R.string.admin_workflow_closing_time), closeTime, Modifier.weight(1f), Icons.Default.Bedtime) { closeTime = it }
                    }
                    BladeInsetRow {
                        Icon(Icons.Default.Schedule, contentDescription = null, tint = BladeGold, modifier = Modifier.size(18.dp))
                        Text(
                            stringResource(R.string.admin_workflow_current_schedule, schedules.joinToString {
                                "${scheduleDayLabel(scheduleDays.getOrNull((it["weekday"].asInt() ?: 0) - 1).orEmpty(), context)} " +
                                    "${it["start_time"]}-${it["end_time"]}"
                            }.ifBlank { context.getString(R.string.admin_workflow_no_schedules) }),
                            color = BladeTextSecondary,
                            fontSize = 13.sp,
                            lineHeight = 18.sp,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    BladePrimaryButton(
                        text = stringResource(R.string.admin_workflow_save_day_schedule),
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
                        modifier = Modifier.fillMaxWidth(),
                        icon = Icons.Default.Save
                    )
                }
            }
            "Barberia" -> {
                val settings = (data as? Map<*, *>)?.get("settings") as? Map<*, *>
                val isOpen = settings?.get("is_open") == true
                val statusLabel = stringResource(if (isOpen) R.string.workflow_open_female else R.string.workflow_closed_female)
                AdminCard(
                    stringResource(R.string.admin_workflow_shop_status_hours),
                    icon = AdminSection.Barberia.icon,
                    highlighted = isOpen,
                    trailing = {
                        BladeStatusPill(statusLabel, if (isOpen) BladeTone.Success else BladeTone.Danger)
                    }
                ) {
                    BladeInsetRow {
                        BladeIconBadge(
                            icon = if (isOpen) Icons.Default.Storefront else Icons.Default.DoNotDisturbOn,
                            tint = if (isOpen) BladeSuccess else BladeError,
                            size = 34.dp
                        )
                        Text(
                            stringResource(R.string.admin_workflow_current_status, statusLabel),
                            color = BladeTextPrimary,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    AdminField(stringResource(R.string.admin_workflow_business_name), businessName, icon = Icons.Default.Storefront) { businessName = it }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        AdminField(stringResource(R.string.admin_workflow_opening_time), openTime, Modifier.weight(1f), Icons.Default.WbSunny) { openTime = it }
                        AdminField(stringResource(R.string.admin_workflow_closing_time), closeTime, Modifier.weight(1f), Icons.Default.Bedtime) { closeTime = it }
                    }
                    BladePrimaryButton(
                        text = stringResource(R.string.admin_workflow_save_shop),
                        enabled = !busy,
                        onClick = {
                            perform(
                                AdminWorkflowAction.UpdateBarbershop(
                                    BarbershopUpdateRequest(businessName.trim(), openTime, closeTime)
                                )
                            )
                        },
                        modifier = Modifier.fillMaxWidth(),
                        icon = Icons.Default.Save
                    )
                    BladeSecondaryButton(
                        text = stringResource(R.string.admin_workflow_toggle_shop),
                        enabled = !busy,
                        onClick = { perform(AdminWorkflowAction.ToggleBarbershop) },
                        modifier = Modifier.fillMaxWidth(),
                        icon = Icons.Default.PowerSettingsNew,
                        tone = if (isOpen) BladeTone.Danger else BladeTone.Success
                    )
                }
            }
            "ServiceRegister", "ServicesList" -> {
                val services = (data as? Map<*, *>)?.get("services").asRows()
                if (section == "ServicesList") {
                    AdminListHeader(stringResource(R.string.admin_category_services), services.size)
                    if (!loading && services.isEmpty()) {
                        BladeEmptyState(stringResource(R.string.booking_no_services), icon = Icons.Default.ContentCut)
                    }
                    services.forEach { row ->
                        val id = row["service_id"].asInt()
                        val price = row["price"].asDouble()?.let { formatMoney(it) } ?: "—"
                        BladeCard {
                            AdminItemHeader(
                                icon = Icons.Default.ContentCut,
                                title = row["name"]?.toString() ?: stringResource(R.string.workflow_service_fallback),
                                subtitle = stringResource(
                                    R.string.workflow_service_price_duration,
                                    price,
                                    row["duration_minutes"].asInt() ?: "—"
                                )
                            ) {
                                Text(price, color = BladeGoldVariant, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
                            }
                            if (id != null) BladeSecondaryButton(
                                text = stringResource(R.string.admin_workflow_delete_service),
                                enabled = !busy,
                                onClick = { perform(AdminWorkflowAction.DeleteService(id)) },
                                modifier = Modifier.fillMaxWidth(),
                                icon = Icons.Default.Delete,
                                tone = BladeTone.Danger
                            )
                        }
                    }
                    BladePrimaryButton(
                        text = stringResource(R.string.admin_workflow_add_service),
                        onClick = { onNavigate(AdminSection.ServiceRegister) },
                        modifier = Modifier.fillMaxWidth(),
                        icon = Icons.Default.Add
                    )
                } else AdminCard(stringResource(R.string.service_register_title), icon = AdminSection.ServiceRegister.icon) {
                    AdminField(stringResource(R.string.workflow_name), name, icon = Icons.Default.ContentCut) { name = it }
                    AdminField(stringResource(R.string.field_description), description, icon = Icons.Default.Description) { description = it }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        AdminField(stringResource(R.string.service_price), price, Modifier.weight(1f), Icons.Default.Payments) { price = it }
                        AdminField(stringResource(R.string.duration_minutes), duration, Modifier.weight(1f), Icons.Default.Timer) { duration = it }
                    }
                    BladePrimaryButton(text = stringResource(R.string.save_service), enabled = !busy, onClick = {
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
                    }, modifier = Modifier.fillMaxWidth(), icon = Icons.Default.Save)
                }
            }
            "FilaConfig" -> {
                val configuration = (data as? Map<*, *>)?.get("configuration") as? Map<*, *>
                AdminCard(
                    stringResource(R.string.admin_workflow_queue_configuration),
                    icon = AdminSection.FilaConfig.icon,
                    highlighted = configuration != null
                ) {
                    BladeInsetRow {
                        BladeIconBadge(
                            icon = if (configuration == null) Icons.Default.EventBusy else Icons.Default.EventAvailable,
                            tint = if (configuration == null) BladeTextSecondary else BladeSuccess,
                            size = 34.dp
                        )
                        Text(
                            if (configuration == null) stringResource(R.string.admin_workflow_queue_not_scheduled)
                            else stringResource(R.string.admin_workflow_queue_validity, formatDateTime(queueStart), formatDateTime(queueEnd)),
                            color = BladeTextPrimary,
                            fontSize = 13.sp,
                            lineHeight = 18.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    AdminDateTimeField(stringResource(R.string.admin_workflow_queue_start), queueStart) { queueStart = it }
                    AdminDateTimeField(stringResource(R.string.admin_workflow_queue_end), queueEnd) { queueEnd = it }
                    AdminField(stringResource(R.string.admin_workflow_queue_interval), queueInterval, icon = Icons.Default.Timer) { queueInterval = it }
                    BladePrimaryButton(text = stringResource(R.string.admin_workflow_queue_activate), enabled = !busy, onClick = {
                        val interval = parseQueueIntervalMinutes(queueInterval)
                        val startMillis = parseDateTimeMillis(queueStart)
                        val endMillis = parseDateTimeMillis(queueEnd)
                        if (
                            startMillis == null ||
                            endMillis == null ||
                            endMillis <= startMillis ||
                            interval == null
                        ) viewModel.showError(context.getString(R.string.admin_workflow_queue_invalid))
                        else perform(
                            AdminWorkflowAction.UpdateQueue(
                                QueueConfigurationRequest(queueStart, queueEnd, interval)
                            )
                        )
                    }, modifier = Modifier.fillMaxWidth(), icon = Icons.Default.PlayArrow)
                    BladeSecondaryButton(
                        text = stringResource(R.string.admin_workflow_queue_deactivate),
                        enabled = !busy,
                        onClick = { perform(AdminWorkflowAction.DeactivateQueue) },
                        modifier = Modifier.fillMaxWidth(),
                        icon = Icons.Default.Stop,
                        tone = BladeTone.Danger
                    )
                }
            }
            "Promociones" -> {
                val promotions = (data as? Map<*, *>)?.get("promotions").asRows()
                AdminListHeader(stringResource(R.string.admin_nav_promotions), promotions.size)
                if (!loading && promotions.isEmpty()) {
                    BladeEmptyState(stringResource(R.string.admin_workflow_no_records), icon = Icons.Default.LocalOffer)
                }
                promotions.forEach { row ->
                    val id = row["promotion_id"].asInt()
                    val active = row["active"] == true
                    BladeCard(highlighted = active) {
                        AdminItemHeader(
                            icon = Icons.Default.LocalOffer,
                            title = row["name"]?.toString() ?: stringResource(R.string.admin_workflow_promotion_fallback),
                            accent = if (active) BladeGold else BladeTextSecondary
                        ) {
                            BladeStatusPill(
                                stringResource(if (active) R.string.promotion_current_status else R.string.promotion_inactive_status),
                                if (active) BladeTone.Success else BladeTone.Neutral
                            )
                        }
                        val promoDescription = row["description"]?.toString().orEmpty()
                        if (promoDescription.isNotBlank()) {
                            Text(promoDescription, color = BladeTextSecondary, fontSize = 13.sp, lineHeight = 18.sp)
                        }
                        BladeInfoRow(
                            localizedDataFieldLabel("start_date"),
                            "${formatDate(row["start_date"]?.toString())} – ${formatDate(row["expiration_date"]?.toString())}",
                            icon = Icons.Default.DateRange
                        )
                        if (id != null) Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            BladeSecondaryButton(
                                text = stringResource(R.string.workflow_edit),
                                onClick = {
                                    editingPromotionId = id
                                    promotionName = row["name"]?.toString().orEmpty()
                                    promotionDescription = row["description"]?.toString().orEmpty()
                                    promotionTerms = row["terms"]?.toString().orEmpty()
                                    startDate = row["start_date"]?.toString().orEmpty()
                                    endDate = row["expiration_date"]?.toString().orEmpty()
                                },
                                modifier = Modifier.weight(1f),
                                icon = Icons.Default.Edit
                            )
                            BladeSecondaryButton(
                                text = stringResource(R.string.admin_workflow_toggle_promotion),
                                onClick = { perform(AdminWorkflowAction.TogglePromotion(id)) },
                                modifier = Modifier.weight(1f),
                                icon = Icons.Default.PowerSettingsNew,
                                tone = BladeTone.Neutral
                            )
                        }
                    }
                }
                AdminCard(
                    stringResource(if (editingPromotionId == null) R.string.new_promotion else R.string.workflow_edit_promotion),
                    icon = if (editingPromotionId == null) Icons.Default.AddCircle else Icons.Default.Edit,
                    highlighted = editingPromotionId != null
                ) {
                    AdminField(stringResource(R.string.workflow_name), promotionName, icon = Icons.Default.LocalOffer) { promotionName = it }
                    AdminField(stringResource(R.string.field_description), promotionDescription, icon = Icons.Default.Description) { promotionDescription = it }
                    AdminField(stringResource(R.string.admin_workflow_terms), promotionTerms, icon = Icons.Default.Gavel) { promotionTerms = it }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        AdminDatePickerField(stringResource(R.string.admin_workflow_start_date), startDate, Modifier.weight(1f)) { startDate = it }
                        AdminDatePickerField(stringResource(R.string.admin_workflow_expiration_date), endDate, Modifier.weight(1f)) { endDate = it }
                    }
                    BladePrimaryButton(
                        text = stringResource(if (editingPromotionId == null) R.string.admin_workflow_save_promotion else R.string.admin_workflow_update_promotion),
                        enabled = !busy,
                        onClick = {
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
                        },
                        modifier = Modifier.fillMaxWidth(),
                        icon = Icons.Default.Save
                    )
                }
            }
            "HistorialBarberos" -> {
                val history = data as? BarberHistoryDto
                AdminCard(stringResource(R.string.admin_workflow_filter_history), icon = AdminSection.HistorialBarberos.icon) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        AdminDatePickerField(stringResource(R.string.admin_workflow_from), historyStartDate, Modifier.weight(1f)) { historyStartDate = it }
                        AdminDatePickerField(stringResource(R.string.admin_workflow_until), historyEndDate, Modifier.weight(1f)) { historyEndDate = it }
                    }
                    BladePrimaryButton(
                        text = stringResource(R.string.admin_workflow_search_completed_appointments),
                        enabled = !busy,
                        onClick = {
                            if (historyStartDate > historyEndDate) {
                                viewModel.showError(context.getString(R.string.admin_workflow_date_order_invalid))
                            } else {
                                viewModel.load(requestForSection())
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        icon = Icons.Default.Search
                    )
                }
                BladeInsetRow {
                    BladeIconBadge(icon = Icons.Default.TaskAlt, tint = BladeSuccess, size = 36.dp)
                    Text(
                        stringResource(R.string.admin_workflow_completed_count, history?.total ?: 0),
                        color = BladeTextPrimary,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f)
                    )
                }
                history?.data.orEmpty().forEach { appointment ->
                    AdminAppointmentCard(appointment)
                }
                if (!loading && history?.data.isNullOrEmpty()) {
                    BladeEmptyState(stringResource(R.string.admin_workflow_no_completed_appointments), icon = Icons.Default.History)
                }
            }
            "FidelidadConfig" -> {
                val loyalty = data as? Map<*, *>
                AdminCard(stringResource(R.string.loyalty_program), icon = AdminSection.FidelidadConfig.icon, highlighted = true) {
                    AdminField(stringResource(R.string.visits_required), visitsThreshold, icon = Icons.Default.Repeat) { visitsThreshold = it }
                    AdminField(stringResource(R.string.benefit_description), benefitDescription, icon = Icons.Default.Redeem) { benefitDescription = it }
                    BladePrimaryButton(text = stringResource(R.string.save_configuration), enabled = !busy, onClick = {
                        val threshold = visitsThreshold.toIntOrNull()
                        if (threshold == null) viewModel.showError(context.getString(R.string.admin_workflow_visits_invalid))
                        else perform(
                            AdminWorkflowAction.UpdateLoyalty(
                                LoyaltyConfigurationRequest(threshold, benefitDescription.trim())
                            )
                        )
                    }, modifier = Modifier.fillMaxWidth(), icon = Icons.Default.Save)
                }
                val loyaltyCards = loyalty?.get("loyalty_cards").asRows()
                val threshold = visitsThreshold.toIntOrNull()
                    ?: loyalty?.get("visit_threshold").asInt()
                    ?: 10
                val query = loyaltySearch.trim()
                val visibleCards = loyaltyCards
                    .filter { card ->
                        if (query.isEmpty()) true
                        else {
                            val client = card["client"] as? Map<*, *>
                            listOf(client?.get("name"), client?.get("username"), client?.get("email"))
                                .any { it?.toString()?.contains(query, ignoreCase = true) == true }
                        }
                    }
                    .sortedByDescending { it["benefit_active"] == true }
                AdminCard(
                    stringResource(R.string.admin_loyalty_clients_title),
                    icon = Icons.Default.Redeem,
                    accent = BladeViolet,
                    subtitle = stringResource(R.string.admin_loyalty_clients_subtitle)
                ) {
                    AdminField(stringResource(R.string.admin_loyalty_search), loyaltySearch, icon = Icons.Default.Search) { loyaltySearch = it }
                    if (!loading && visibleCards.isEmpty()) {
                        BladeEmptyState(stringResource(R.string.admin_loyalty_no_clients), icon = Icons.Default.CardGiftcard)
                    }
                    visibleCards.forEach { card ->
                        val cardClientId = card["client_id"].asInt()
                        val client = card["client"] as? Map<*, *>
                        val clientName = client?.get("name")?.toString()
                            ?: stringResource(R.string.client)
                        val visits = card["accumulated_visits"].asInt() ?: 0
                        val benefitActive = card["benefit_active"] == true
                        AdminInsetBlock(highlighted = benefitActive) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                BladeAvatar(name = clientName, size = 42.dp, filled = benefitActive)
                                Spacer(Modifier.width(12.dp))
                                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        clientName,
                                        color = BladeTextPrimary,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    client?.get("email")?.toString()?.takeIf { it.isNotBlank() }?.let {
                                        Text(it, color = BladeTextSecondary, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    }
                                }
                                BladeStatusPill(
                                    stringResource(if (benefitActive) R.string.admin_loyalty_ready else R.string.admin_loyalty_in_progress),
                                    if (benefitActive) BladeTone.Success else BladeTone.Neutral
                                )
                            }
                            Text(
                                stringResource(R.string.workflow_loyalty_visits, visits, threshold),
                                color = BladeTextSecondary,
                                fontSize = 12.sp
                            )
                            LinearProgressIndicator(
                                progress = { (visits.toFloat() / threshold.coerceAtLeast(1)).coerceIn(0f, 1f) },
                                modifier = Modifier.fillMaxWidth().height(6.dp).clip(CircleShape),
                                color = if (benefitActive) BladeSuccess else BladeGold,
                                trackColor = BladeBorder
                            )
                            if (benefitActive && cardClientId != null) {
                                BladePrimaryButton(
                                    text = stringResource(R.string.admin_workflow_redeem_benefit),
                                    enabled = !busy,
                                    onClick = { redeemCandidate = cardClientId to clientName },
                                    modifier = Modifier.fillMaxWidth(),
                                    icon = Icons.Default.Redeem
                                )
                            }
                        }
                    }
                }
                redeemCandidate?.let { (candidateId, candidateName) ->
                    AlertDialog(
                        onDismissRequest = { redeemCandidate = null },
                        icon = { Icon(Icons.Default.Redeem, contentDescription = null, tint = BladeGold) },
                        title = { Text(stringResource(R.string.admin_loyalty_redeem_confirm_title)) },
                        text = { Text(stringResource(R.string.admin_loyalty_redeem_confirm_message, candidateName)) },
                        confirmButton = {
                            TextButton(onClick = {
                                redeemCandidate = null
                                perform(AdminWorkflowAction.RedeemLoyalty(candidateId))
                            }) { Text(stringResource(R.string.admin_workflow_redeem_benefit), color = BladeGold) }
                        },
                        dismissButton = {
                            TextButton(onClick = { redeemCandidate = null }) {
                                Text(stringResource(R.string.cancel), color = BladeTextSecondary)
                            }
                        }
                    )
                }
            }
            "Notificaciones" -> {
                val rows = (data as? Map<*, *>)?.get("notifications").asRows()
                AdminListHeader(stringResource(R.string.notifications), rows.size)
                BladeSecondaryButton(
                    text = stringResource(R.string.mark_all_read),
                    enabled = !busy,
                    onClick = { perform(AdminWorkflowAction.MarkAllNotificationsRead) },
                    modifier = Modifier.fillMaxWidth(),
                    icon = Icons.Default.DoneAll
                )
                if (!loading && rows.isEmpty()) {
                    BladeEmptyState(stringResource(R.string.no_notifications), icon = Icons.Default.NotificationsNone)
                }
                rows.forEach { row ->
                    val id = row["id"].asInt()
                    val isRead = row["read"] == true
                    BladeCard(highlighted = !isRead) {
                        AdminItemHeader(
                            icon = if (isRead) Icons.Default.NotificationsNone else Icons.Default.NotificationsActive,
                            title = row["type"]?.toString() ?: stringResource(R.string.notifications),
                            accent = if (isRead) BladeTextSecondary else BladeGold
                        ) {
                            BladeStatusPill(
                                stringResource(if (isRead) R.string.workflow_notification_read else R.string.workflow_notification_unread),
                                if (isRead) BladeTone.Neutral else BladeTone.Gold
                            )
                        }
                        Text(row["message"]?.toString().orEmpty(), color = BladeTextPrimary, fontSize = 14.sp, lineHeight = 20.sp)
                        if (id != null && row["read"] != true) BladeSecondaryButton(
                            text = stringResource(R.string.workflow_mark_read),
                            onClick = { perform(AdminWorkflowAction.MarkNotificationRead(id)) },
                            icon = Icons.Default.Done
                        )
                    }
                }
            }
            "Comisiones" -> {
                val commissionData = data as? Map<*, *>
                AdminCard(stringResource(R.string.admin_workflow_commissions_generated), icon = AdminSection.Comisiones.icon) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        AdminDatePickerField(stringResource(R.string.admin_workflow_from), commissionStartDate, Modifier.weight(1f)) { commissionStartDate = it }
                        AdminDatePickerField(stringResource(R.string.admin_workflow_until), commissionEndDate, Modifier.weight(1f)) { commissionEndDate = it }
                    }
                    BladePrimaryButton(
                        text = stringResource(R.string.admin_workflow_query_commissions),
                        enabled = !busy,
                        onClick = {
                            if (commissionStartDate > commissionEndDate) {
                                viewModel.showError(context.getString(R.string.admin_workflow_date_order_invalid))
                            } else viewModel.load(requestForSection())
                        },
                        modifier = Modifier.fillMaxWidth(),
                        icon = Icons.Default.Search
                    )
                    val commissions = (commissionData?.get("commissions") as? List<*>)
                        ?.filterIsInstance<CommissionDto>()
                        .orEmpty()
                    if (commissions.isEmpty()) {
                        BladeEmptyState(stringResource(R.string.admin_workflow_no_commissions), icon = Icons.Default.Percent)
                    }
                    commissions.forEach { commission ->
                        AdminInsetBlock {
                            AdminItemHeader(
                                icon = Icons.Default.Receipt,
                                title = "${formatDate(commission.date)} · Cita #${commission.appointmentId}",
                                subtitle = stringResource(R.string.admin_workflow_barber_id, commission.barberId)
                            ) {
                                Text(
                                    formatMoney(commission.commissionAmount),
                                    color = BladeGoldVariant,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                            Text(
                                stringResource(
                                    R.string.admin_workflow_commission_breakdown,
                                    formatMoney(commission.baseAmount),
                                    commission.percentage,
                                    formatMoney(commission.commissionAmount)
                                ),
                                color = BladeTextSecondary,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
                AdminCard(stringResource(R.string.admin_workflow_commission_rules), icon = Icons.Default.Tune, accent = BladeInfo) {
                    (commissionData?.get("configurations") as? List<*>)
                        ?.filterIsInstance<CommissionConfigurationDto>()
                        .orEmpty()
                        .forEach { config ->
                        AdminInsetBlock {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                BladeIconBadge(icon = Icons.Default.Percent, tint = BladeInfo, size = 34.dp)
                                Spacer(Modifier.width(12.dp))
                                Text(
                                    stringResource(
                                        R.string.admin_workflow_commission_effective_dates,
                                        config.percentage,
                                        formatDate(config.effectiveFrom),
                                        config.effectiveUntil?.let { formatDate(it) } ?: stringResource(R.string.admin_workflow_no_end_date)
                                    ),
                                    color = BladeTextPrimary,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            BladeSecondaryButton(
                                text = stringResource(R.string.admin_workflow_delete_rule),
                                enabled = !busy,
                                onClick = { perform(AdminWorkflowAction.DeleteCommissionConfiguration(config.id)) },
                                modifier = Modifier.fillMaxWidth(),
                                icon = Icons.Default.Delete,
                                tone = BladeTone.Danger
                            )
                        }
                    }
                    BladeDivider()
                    AdminField(stringResource(R.string.admin_workflow_percentage), percentage, icon = Icons.Default.Percent) { percentage = it }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        AdminDatePickerField(stringResource(R.string.admin_workflow_effective_from), effectiveFrom, Modifier.weight(1f)) { effectiveFrom = it }
                        AdminDatePickerField(stringResource(R.string.admin_workflow_effective_until), effectiveUntil, Modifier.weight(1f), allowClear = true) { effectiveUntil = it }
                    }
                    AdminField(stringResource(R.string.admin_workflow_service_id_optional), serviceId, icon = Icons.Default.Tag) { serviceId = it }
                    BladePrimaryButton(text = stringResource(R.string.admin_workflow_save_rule), enabled = !busy, onClick = {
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
                    }, modifier = Modifier.fillMaxWidth(), icon = Icons.Default.Save)
                    BladeDivider()
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        AdminDatePickerField(stringResource(R.string.admin_workflow_calculate_from), commissionStartDate, Modifier.weight(1f)) { commissionStartDate = it }
                        AdminDatePickerField(stringResource(R.string.admin_workflow_calculate_until), commissionEndDate, Modifier.weight(1f)) { commissionEndDate = it }
                    }
                    BladeSecondaryButton(text = stringResource(R.string.admin_workflow_calculate_commissions), onClick = {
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
                    }, modifier = Modifier.fillMaxWidth(), icon = Icons.Default.Calculate)
                }
            }
            "Reportes" -> {
                val report = data as? AdminReportsDto
                AdminCard(stringResource(R.string.admin_workflow_report_period), icon = AdminSection.Reportes.icon) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        AdminDatePickerField(stringResource(R.string.admin_workflow_from), reportStartDate, Modifier.weight(1f)) { reportStartDate = it }
                        AdminDatePickerField(stringResource(R.string.admin_workflow_until), reportEndDate, Modifier.weight(1f)) { reportEndDate = it }
                    }
                    BladePrimaryButton(
                        text = stringResource(R.string.admin_workflow_update_report),
                        enabled = !busy,
                        onClick = {
                            if (
                                parseDateMillis(reportStartDate) == null ||
                                parseDateMillis(reportEndDate) == null ||
                                reportStartDate > reportEndDate
                            ) viewModel.showError(context.getString(R.string.admin_workflow_date_range_invalid))
                            else viewModel.load(requestForSection())
                        },
                        modifier = Modifier.fillMaxWidth(),
                        icon = Icons.Default.Refresh
                    )
                }
                if (report != null) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        AdminMetricCard(
                            stringResource(R.string.admin_workflow_sales),
                            formatMoney(report.totalRevenue),
                            Modifier.weight(1f),
                            icon = Icons.Default.AttachMoney,
                            accent = BladeGold
                        )
                        AdminMetricCard(
                            stringResource(R.string.appointments_label),
                            report.appointmentCount.toString(),
                            Modifier.weight(1f),
                            icon = Icons.Default.CalendarMonth,
                            accent = BladeInfo
                        )
                    }
                    AdminCard(stringResource(R.string.admin_workflow_summary), icon = Icons.Default.Insights, accent = BladeViolet) {
                        BladeInsetRow {
                            Icon(Icons.Default.Receipt, contentDescription = null, tint = BladeGold, modifier = Modifier.size(18.dp))
                            Text(
                                stringResource(R.string.admin_workflow_average_ticket, formatMoney(report.averageTicket)),
                                color = BladeTextPrimary,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        BladeInsetRow {
                            Icon(Icons.Default.DateRange, contentDescription = null, tint = BladeGold, modifier = Modifier.size(18.dp))
                            Text(
                                "${formatDate(report.startDate)} – ${formatDate(report.endDate)}",
                                color = BladeTextSecondary,
                                fontSize = 13.sp,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                    AdminCard(stringResource(R.string.admin_workflow_sales_by_day), icon = Icons.Default.Today, accent = BladeSuccess) {
                        if (report.dailyRevenue.isEmpty()) {
                            Text(stringResource(R.string.admin_workflow_no_sales), color = BladeTextSecondary, fontSize = 13.sp)
                        }
                        report.dailyRevenue.forEachIndexed { index, row ->
                            if (index > 0) BladeDivider()
                            BladeInfoRow(
                                formatDate(row.date),
                                formatMoney(row.total),
                                icon = Icons.Default.Event,
                                valueColor = BladeGoldVariant
                            )
                        }
                    }
                    AdminCard(stringResource(R.string.popular_services), icon = Icons.Default.Star) {
                        if (report.popularServices.isEmpty()) {
                            Text(stringResource(R.string.admin_workflow_no_services_completed), color = BladeTextSecondary, fontSize = 13.sp)
                        }
                        report.popularServices.forEachIndexed { index, row ->
                            BladeInsetRow {
                                Box(
                                    Modifier
                                        .size(28.dp)
                                        .clip(CircleShape)
                                        .background(if (index == 0) BladeGold else BladeGold.copy(alpha = 0.16f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        "${index + 1}",
                                        color = if (index == 0) Color.Black else BladeGoldVariant,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                                Text(
                                    stringResource(R.string.admin_workflow_popular_service_count, row.name, row.frequency),
                                    color = BladeTextPrimary,
                                    fontSize = 13.sp,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(formatMoney(row.totalRevenue), color = BladeGoldVariant, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
            "Ingresos" -> {
                val income = data as? Map<*, *>
                val summary = income?.get("summary") as? Map<*, *>
                AdminCard(stringResource(R.string.admin_workflow_filter_income), icon = AdminSection.Ingresos.icon) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        AdminDatePickerField(stringResource(R.string.admin_workflow_from), incomeStartDate, Modifier.weight(1f)) { incomeStartDate = it }
                        AdminDatePickerField(stringResource(R.string.admin_workflow_until), incomeEndDate, Modifier.weight(1f)) { incomeEndDate = it }
                    }
                    BladePrimaryButton(
                        text = stringResource(R.string.admin_workflow_query_income),
                        enabled = !busy,
                        onClick = {
                            if (
                                parseDateMillis(incomeStartDate) == null ||
                                parseDateMillis(incomeEndDate) == null ||
                                incomeStartDate > incomeEndDate
                            ) viewModel.showError(context.getString(R.string.admin_workflow_date_range_invalid))
                            else viewModel.load(requestForSection())
                        },
                        modifier = Modifier.fillMaxWidth(),
                        icon = Icons.Default.Search
                    )
                }
                if (summary != null) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        AdminMetricCard(
                            stringResource(R.string.total_collected),
                            formatMoney(summary["total"].asDouble() ?: 0.0),
                            Modifier.weight(1f),
                            icon = Icons.Default.AttachMoney,
                            accent = BladeGold
                        )
                        AdminMetricCard(
                            stringResource(R.string.admin_workflow_payments),
                            (summary["appointment_count"].asInt() ?: 0).toString(),
                            Modifier.weight(1f),
                            icon = Icons.Default.Payments,
                            accent = BladeSuccess
                        )
                    }
                }
                (income?.get("data") as? List<*>)?.filterIsInstance<Map<*, *>>()
                    .orEmpty().forEach { payment ->
                        BladeCard(contentPadding = PaddingValues(14.dp)) {
                            AdminItemHeader(
                                icon = Icons.Default.Payments,
                                title = stringResource(R.string.admin_workflow_payment_date, formatDateTime(payment["payment_date"]?.toString())),
                                subtitle = stringResource(
                                    R.string.admin_workflow_payment_method,
                                    payment["payment_method"]?.toString()?.ifBlank { null }
                                        ?: stringResource(R.string.admin_workflow_unspecified)
                                ),
                                accent = BladeSuccess
                            ) {
                                Text(
                                    formatMoney(payment["amount"].asDouble() ?: 0.0),
                                    color = BladeGoldVariant,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }
                    }
                if (income != null && (income["data"] as? List<*>)?.isEmpty() != false) {
                    BladeEmptyState(stringResource(R.string.admin_workflow_no_income), icon = Icons.Default.Payments)
                }
            }
            "InventarioEgresos" -> {
                val bundle = data as? Map<*, *>
                AdminCard(stringResource(R.string.admin_workflow_inventory_title), icon = AdminSection.InventarioEgresos.icon) {
                    bundle?.get("inventory").asRows().forEach { item ->
                        val id = item["id"].asInt()
                        AdminInsetBlock(highlighted = id != null && inventoryItemId == id) {
                            AdminItemHeader(
                                icon = Icons.Default.Inventory2,
                                title = item["name"]?.toString() ?: stringResource(R.string.admin_workflow_item_fallback),
                                subtitle = stringResource(
                                    R.string.admin_workflow_stock_summary,
                                    item["current_quantity"] ?: "—",
                                    item["unit"] ?: "",
                                    item["minimum_quantity"] ?: "—"
                                )
                            )
                            if (id != null) Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                BladeSecondaryButton(
                                    text = stringResource(R.string.workflow_edit),
                                    onClick = {
                                        inventoryItemId = id
                                        itemName = item["name"]?.toString().orEmpty()
                                        itemUnit = item["unit"]?.toString().orEmpty()
                                        minimumQuantity = item["minimum_quantity"]?.toString().orEmpty()
                                        quantity = item["current_quantity"]?.toString().orEmpty()
                                        description = item["description"]?.toString().orEmpty()
                                        viewModel.clearInventoryMovements()
                                    },
                                    modifier = Modifier.weight(1f),
                                    icon = Icons.Default.Edit
                                )
                                BladeSecondaryButton(
                                    text = stringResource(R.string.workflow_delete),
                                    enabled = !busy,
                                    onClick = { perform(AdminWorkflowAction.DeleteInventory(id)) },
                                    modifier = Modifier.weight(1f),
                                    icon = Icons.Default.Delete,
                                    tone = BladeTone.Danger
                                )
                            }
                            if (id != null) BladeSecondaryButton(
                                text = stringResource(R.string.admin_workflow_view_movements),
                                onClick = { viewModel.loadInventoryMovements(id) },
                                modifier = Modifier.fillMaxWidth(),
                                icon = Icons.Default.History,
                                tone = BladeTone.Info
                            )
                            if (movementItemId == id) {
                                BladeEyebrow(stringResource(R.string.admin_workflow_recent_movements))
                                if (movementRows.isEmpty()) {
                                    Text(stringResource(R.string.admin_workflow_no_movements), color = BladeTextSecondary, fontSize = 12.sp)
                                }
                                movementRows.forEach { movement ->
                                    val (movementIcon, movementColor) = when (movement.type) {
                                        "stock_in" -> Icons.Default.ArrowDownward to BladeSuccess
                                        "stock_out" -> Icons.Default.ArrowUpward to BladeError
                                        else -> Icons.Default.Tune to BladeInfo
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        BladeIconBadge(icon = movementIcon, tint = movementColor, size = 30.dp)
                                        Spacer(Modifier.width(10.dp))
                                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
                                            Text(
                                                "${movementTypeLabel(movement.type)} · ${movement.quantity} ${item["unit"] ?: ""}",
                                                color = BladeTextPrimary,
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.SemiBold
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
                        }
                    }
                    BladeDivider()
                    AdminField(stringResource(R.string.workflow_name), itemName, icon = Icons.Default.Inventory2) { itemName = it }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        AdminField(stringResource(R.string.admin_workflow_unit), itemUnit, Modifier.weight(1f), Icons.Default.Straighten) { itemUnit = it }
                        AdminField(stringResource(R.string.admin_workflow_initial_quantity), quantity, Modifier.weight(1f), Icons.Default.Numbers) { quantity = it }
                    }
                    AdminField(stringResource(R.string.admin_workflow_minimum_quantity), minimumQuantity, icon = Icons.Default.Warning) { minimumQuantity = it }
                    AdminField(stringResource(R.string.field_description), description, icon = Icons.Default.Description) { description = it }
                    BladePrimaryButton(
                        text = stringResource(if (inventoryItemId == null) R.string.admin_workflow_add_inventory_item else R.string.admin_workflow_save_inventory_item),
                        enabled = !busy,
                        onClick = {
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
                        },
                        modifier = Modifier.fillMaxWidth(),
                        icon = if (inventoryItemId == null) Icons.Default.Add else Icons.Default.Save
                    )
                    if (inventoryItemId != null) {
                        BladeDivider()
                        AdminField(stringResource(R.string.admin_workflow_stock_in_out_quantity), stockAmount, icon = Icons.Default.Numbers) { stockAmount = it }
                        AdminField(stringResource(R.string.admin_workflow_movement_reason), stockReason, icon = Icons.Default.Description) { stockReason = it }
                        AdminField(stringResource(R.string.admin_workflow_adjusted_stock), adjustedQuantity, icon = Icons.Default.Tune) { adjustedQuantity = it }
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            BladeSecondaryButton(text = stringResource(R.string.barber_queue_start), enabled = !busy, onClick = {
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
                            }, modifier = Modifier.weight(1f), icon = Icons.Default.ArrowDownward, tone = BladeTone.Success)
                            BladeSecondaryButton(text = stringResource(R.string.admin_workflow_stock_out), enabled = !busy, onClick = {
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
                            }, modifier = Modifier.weight(1f), icon = Icons.Default.ArrowUpward, tone = BladeTone.Warning)
                        }
                        BladeSecondaryButton(text = stringResource(R.string.admin_workflow_adjust_inventory), enabled = !busy, onClick = {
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
                        }, modifier = Modifier.fillMaxWidth(), icon = Icons.Default.Tune, tone = BladeTone.Info)
                    }
                }
                AdminCard(
                    stringResource(R.string.admin_workflow_register_expense),
                    icon = Icons.Default.Receipt,
                    accent = BladeWarning,
                    highlighted = expenseId != null
                ) {
                    AdminField(stringResource(R.string.admin_workflow_category), expenseCategory, icon = Icons.Default.Category) { expenseCategory = it }
                    AdminField(stringResource(R.string.field_description), expenseDescription, icon = Icons.Default.Description) { expenseDescription = it }
                    AdminField(stringResource(R.string.admin_workflow_amount), expenseAmount, icon = Icons.Default.Payments) { expenseAmount = it }
                    AdminDatePickerField(stringResource(R.string.admin_workflow_expense_date), expenseDate) { expenseDate = it }
                    BladePrimaryButton(
                        text = stringResource(if (expenseId == null) R.string.admin_workflow_save_expense else R.string.admin_workflow_update_expense),
                        enabled = !busy,
                        onClick = {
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
                        },
                        modifier = Modifier.fillMaxWidth(),
                        icon = Icons.Default.Save
                    )
                    BladeDivider()
                    BladeEyebrow(stringResource(R.string.admin_workflow_registered_expenses))
                    bundle?.get("expenses").asRows().forEach { expense ->
                        val id = expense["id"].asInt()
                        AdminInsetBlock(highlighted = id != null && expenseId == id) {
                            AdminItemHeader(
                                icon = Icons.Default.Receipt,
                                title = expense["description"]?.toString() ?: stringResource(R.string.admin_workflow_expense_fallback),
                                subtitle = "${formatDate(expense["date"]?.toString())} · ${expense["category"]}",
                                accent = BladeWarning
                            ) {
                                Text(
                                    formatMoney(expense["amount"].asDouble() ?: 0.0),
                                    color = BladeGoldVariant,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                            if (id != null) Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                BladeSecondaryButton(
                                    text = stringResource(R.string.workflow_edit),
                                    onClick = {
                                        expenseId = id
                                        expenseCategory = expense["category"]?.toString().orEmpty()
                                        expenseDescription = expense["description"]?.toString().orEmpty()
                                        expenseAmount = expense["amount"]?.toString().orEmpty()
                                        expenseDate = expense["date"]?.toString().orEmpty()
                                    },
                                    modifier = Modifier.weight(1f),
                                    icon = Icons.Default.Edit
                                )
                                BladeSecondaryButton(
                                    text = stringResource(R.string.workflow_delete),
                                    enabled = !busy,
                                    onClick = { perform(AdminWorkflowAction.DeleteExpense(id)) },
                                    modifier = Modifier.weight(1f),
                                    icon = Icons.Default.Delete,
                                    tone = BladeTone.Danger
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/** Section card used by every admin screen: icon badge + title header, then content. */
@Composable
private fun AdminCard(
    title: String,
    icon: ImageVector? = null,
    subtitle: String? = null,
    highlighted: Boolean = false,
    accent: Color = BladeGold,
    trailing: (@Composable RowScope.() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    BladeSectionCard(
        title = title,
        subtitle = subtitle,
        icon = icon,
        accent = accent,
        highlighted = highlighted,
        trailing = trailing,
        content = content
    )
}

/** Title for list screens, with a gold count pill and an optional trailing action. */
@Composable
private fun AdminListHeader(
    title: String,
    count: Int? = null,
    action: (@Composable RowScope.() -> Unit)? = null
) {
    BladeSectionTitle(
        title = title,
        trailing = {
            if (count != null) BladeStatusPill(count.toString(), BladeTone.Gold)
            if (action != null) {
                Spacer(Modifier.width(8.dp))
                action()
            }
        }
    )
}

/** Header row for list items: icon badge, title, subtitle and an optional trailing slot (pill, amount...). */
@Composable
private fun AdminItemHeader(
    icon: ImageVector,
    title: String,
    subtitle: String? = null,
    accent: Color = BladeGold,
    trailing: (@Composable RowScope.() -> Unit)? = null
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        BladeIconBadge(icon = icon, tint = accent, size = 40.dp)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                title,
                color = BladeTextPrimary,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            if (!subtitle.isNullOrBlank()) {
                Text(subtitle, color = BladeTextSecondary, fontSize = 12.sp, lineHeight = 16.sp)
            }
        }
        if (trailing != null) {
            Spacer(Modifier.width(8.dp))
            trailing()
        }
    }
}

/** Darker inset container used for nested records inside a section card. */
@Composable
private fun AdminInsetBlock(
    highlighted: Boolean = false,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(16.dp)
    Column(
        Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(BladeSurfaceHigh.copy(alpha = 0.55f))
            .border(1.dp, if (highlighted) BladeGold.copy(alpha = 0.7f) else BladeBorder, shape)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        content = content
    )
}

/** Field-like clickable row used for pickers (dates, weekdays, barbers). */
@Composable
private fun AdminPickerButton(
    label: String,
    value: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    trailingIcon: ImageVector = Icons.Default.ArrowDropDown
) {
    val shape = RoundedCornerShape(14.dp)
    Row(
        modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .clip(shape)
            .background(BladeSurfaceHigh.copy(alpha = if (enabled) 0.35f else 0.2f))
            .border(1.dp, BladeBorder, shape)
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            icon,
            contentDescription = null,
            tint = if (enabled) BladeGold else BladeTextMuted,
            modifier = Modifier.size(20.dp)
        )
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
            Text(label, color = BladeTextSecondary, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(
                value,
                color = if (enabled) BladeTextPrimary else BladeTextMuted,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Icon(trailingIcon, contentDescription = null, tint = BladeTextSecondary, modifier = Modifier.size(20.dp))
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AdminDatePickerField(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    allowClear: Boolean = false,
    onChange: (String) -> Unit
) {
    var pickerVisible by remember { mutableStateOf(false) }
    Column(modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        AdminPickerButton(
            label = label,
            value = formatDate(value).takeUnless { value.isBlank() }
                ?: stringResource(R.string.admin_workflow_select_date),
            icon = Icons.Default.CalendarMonth,
            onClick = { pickerVisible = true },
            trailingIcon = Icons.Default.EditCalendar
        )
        if (allowClear && value.isNotBlank()) {
            TextButton(onClick = { onChange("") }) {
                Icon(Icons.Default.Close, contentDescription = null, tint = BladeError, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text(stringResource(R.string.admin_workflow_clear_date), color = BladeError, fontSize = 12.sp)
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
    AdminPickerButton(
        label = label,
        value = formatDateTime(value).takeUnless { value.isBlank() }
            ?: stringResource(R.string.admin_workflow_choose_datetime),
        icon = Icons.Default.Event,
        trailingIcon = Icons.Default.AccessTime,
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
        }
    )
}

@Composable
private fun AdminMetricCard(
    title: String,
    value: String,
    modifier: Modifier = Modifier,
    icon: ImageVector = Icons.Default.Insights,
    accent: Color = BladeGold
) {
    BladeStatTile(label = title, value = value, icon = icon, modifier = modifier, accent = accent)
}

@Composable
private fun AdminAppointmentCard(appointment: AdminAppointmentDto) {
    val tone = bladeToneForStatus(appointment.status)
    BladeCard {
        AdminItemHeader(
            icon = Icons.Default.Event,
            title = formatDate(appointment.date),
            subtitle = appointment.time,
            accent = tone.color()
        ) {
            BladeStatusPill(appointmentStatusLabel(appointment.status), tone)
        }
        BladeDivider()
        BladeInfoRow(localizedDataFieldLabel("client"), appointment.client?.name ?: "—", icon = Icons.Default.Person)
        BladeInfoRow(localizedDataFieldLabel("barber"), appointment.barber?.name ?: "—", icon = Icons.Default.ContentCut)
        BladeInfoRow(
            localizedDataFieldLabel("services"),
            appointment.services.joinToString { it.name }.ifBlank {
                stringResource(R.string.admin_workflow_no_services)
            },
            icon = Icons.Default.Spa
        )
        BladeInfoRow(
            localizedDataFieldLabel("duration_minutes"),
            appointment.durationMinutes.toString(),
            icon = Icons.Default.Timer
        )
        BladeInfoRow(
            localizedDataFieldLabel("total"),
            formatMoney(appointment.total),
            icon = Icons.Default.AttachMoney,
            valueColor = BladeGoldVariant,
            emphasize = true
        )
    }
}

@Composable
private fun AdminField(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    onChange: (String) -> Unit
) {
    val isPassword = label.contains("contraseña", ignoreCase = true) ||
        label.contains("password", ignoreCase = true)
    OutlinedTextField(
        value,
        onChange,
        label = { Text(label) },
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = bladeTextFieldColors(),
        leadingIcon = if (icon != null) {
            { Icon(icon, contentDescription = null, modifier = Modifier.size(20.dp)) }
        } else null,
        visualTransformation = if (isPassword) PasswordVisualTransformation() else androidx.compose.ui.text.input.VisualTransformation.None,
        keyboardOptions = if (isPassword) KeyboardOptions(keyboardType = KeyboardType.Password) else KeyboardOptions.Default
    )
}

@Composable
private fun AdminWeekdayField(label: String, value: String, onChange: (String) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    val context = LocalContext.current
    Box {
        AdminPickerButton(
            label = label,
            value = scheduleDayLabel(value, context),
            icon = Icons.Default.Today,
            onClick = { expanded = true }
        )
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
        BladeEmptyState(stringResource(R.string.admin_workflow_no_records))
        return
    }
    rows.forEach { row ->
        val title = row["name"]?.toString() ?: row["date"]?.toString()
            ?: row["appointment_date"]?.toString() ?: stringResource(R.string.workflow_information)
        BladeCard {
            AdminItemHeader(icon = Icons.Default.Description, title = title)
            BladeDivider()
            AdminData(row)
        }
    }
}

@Composable
private fun AdminData(row: Map<*, *>) {
    row.entries.filter { it.key.toString() !in setOf("password_hash", "id") }.forEach { (key, value) ->
        BladeInfoRow(
            label = localizedDataFieldLabel(key.toString()),
            value = "${value ?: "—"}",
            icon = adminFieldIcon(key.toString())
        )
    }
}

/** Purely decorative icon for a generic data key. */
private fun adminFieldIcon(key: String): ImageVector = when (key) {
    "name" -> Icons.Default.Person
    "username" -> Icons.Default.AlternateEmail
    "email" -> Icons.Default.Email
    "phone" -> Icons.Default.Phone
    "role" -> Icons.Default.Badge
    "status", "active", "read" -> Icons.Default.Info
    "date", "appointment_date", "start_date", "expiration_date", "created_at", "updated_at" -> Icons.Default.Event
    "time", "appointment_time", "start_time", "end_time" -> Icons.Default.AccessTime
    "total", "amount", "price", "base_amount", "commission_amount" -> Icons.Default.AttachMoney
    "visits", "visit_count", "completed_visits" -> Icons.Default.Repeat
    "client", "client_id" -> Icons.Default.Person
    "barber", "barber_id" -> Icons.Default.ContentCut
    else -> Icons.Default.Tag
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
    // The API stores and returns naive UTC datetimes (utc_now()), so interpret them as UTC.
    val formatter = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US).apply {
        isLenient = false
        timeZone = TimeZone.getTimeZone("UTC")
    }
    val position = ParsePosition(0)
    return formatter.parse(normalized, position)?.time
        ?.takeIf { position.index == normalized.length }
}

internal fun queueIntervalDisplayValue(value: Any?): String {
    val rawValue = value?.toString()?.trim().orEmpty()
    return parseQueueIntervalMinutes(rawValue)?.toString() ?: rawValue.ifEmpty { "30" }
}

internal fun parseQueueIntervalMinutes(value: String): Int? {
    val minutes = value.trim().toDoubleOrNull() ?: return null
    if (!minutes.isFinite() || minutes !in 5.0..120.0 || minutes % 1.0 != 0.0) {
        return null
    }
    return minutes.toInt()
}

// Sent to the API as naive UTC, matching how the backend compares against utc_now().
private fun formatIsoDateTime(date: Date): String =
    SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US).apply {
        timeZone = TimeZone.getTimeZone("UTC")
    }.format(date)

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
