package com.example.bladebarber.features.client.presentation.views

import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AlternateEmail
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EditCalendar
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.EventAvailable
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockReset
import androidx.compose.material.icons.filled.Loyalty
import androidx.compose.material.icons.filled.ManageAccounts
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.PostAdd
import androidx.compose.material.icons.filled.Redeem
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarRate
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material.icons.outlined.Inbox
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
import com.example.bladebarber.R
import com.example.bladebarber.core.theme.BladeBorder
import com.example.bladebarber.core.theme.BladeCardBg
import com.example.bladebarber.core.theme.BladeGold
import com.example.bladebarber.core.theme.BladeGoldVariant
import com.example.bladebarber.core.theme.BladeSuccess
import com.example.bladebarber.core.theme.BladeTextMuted
import com.example.bladebarber.core.theme.BladeTextPrimary
import com.example.bladebarber.core.theme.BladeTextSecondary
import com.example.bladebarber.features.client.data.models.AppointmentDto
import com.example.bladebarber.features.client.presentation.viewmodels.ClientWorkflowAction
import com.example.bladebarber.features.client.presentation.viewmodels.ClientWorkflowViewModel
import com.example.bladebarber.features.shared.data.datasources.remote.createPostImagePart
import com.example.bladebarber.features.shared.presentation.views.BladeAvatar
import com.example.bladebarber.features.shared.presentation.views.BladeCard
import com.example.bladebarber.features.shared.presentation.views.BladeDivider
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
import com.example.bladebarber.features.shared.presentation.views.PostImage
import com.example.bladebarber.features.shared.presentation.views.PostImagePicker
import com.example.bladebarber.features.shared.presentation.views.ProfilePhotoEditor
import com.example.bladebarber.features.shared.presentation.views.bladeTextFieldColors
import com.example.bladebarber.features.shared.presentation.views.bladeToneForStatus
import com.example.bladebarber.features.shared.presentation.views.formatCopAmount
import com.example.bladebarber.features.shared.presentation.views.localizedDataFieldLabel
import com.example.bladebarber.features.shared.presentation.views.localizedWorkflowMessage
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody
import java.util.Locale

@Composable
fun ClientWorkflowPanel(
    panel: String,
    clientName: String,
    viewModel: ClientWorkflowViewModel,
    onNavigate: (String) -> Unit,
    onPasswordChanged: () -> Unit
) {
    val uiState by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val data = uiState.data
    val dashboard = uiState.dashboard
    val loading = uiState.isLoading
    val busy = uiState.isBusy
    val error = uiState.errorMessage
    val notice = uiState.notice
    val gameRewards = uiState.gameRewards
    var gameHitTimes by remember { mutableStateOf<Map<String, Int>>(emptyMap()) }
    var selectedAppointmentId by remember { mutableStateOf<Int?>(null) }
    var reschedulingAppointmentId by remember { mutableStateOf<Int?>(null) }
    var postContent by remember { mutableStateOf("") }
    var profileName by remember { mutableStateOf("") }
    var profileUsername by remember { mutableStateOf("") }
    var profileEmail by remember { mutableStateOf("") }
    var profilePhone by remember { mutableStateOf("") }
    var currentPassword by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }
    var passwordConfirmation by remember { mutableStateOf("") }
    var reviewNotes by remember { mutableStateOf("") }
    var appointmentRating by remember { mutableStateOf("5") }
    var serviceRating by remember { mutableStateOf("5") }
    var resultRating by remember { mutableStateOf("5") }
    var editingPostId by remember { mutableStateOf<Int?>(null) }
    var selectedPostImage by remember { mutableStateOf<Uri?>(null) }

    error?.let { message ->
        AlertDialog(
            onDismissRequest = viewModel::dismissError,
            containerColor = BladeCardBg,
            titleContentColor = BladeTextPrimary,
            textContentColor = BladeTextSecondary,
            title = { Text(stringResource(R.string.workflow_error_title), fontWeight = FontWeight.Bold) },
            text = { Text(localizedWorkflowMessage(message)) },
            confirmButton = {
                TextButton(onClick = viewModel::dismissError) {
                    Text(stringResource(R.string.workflow_acknowledge), color = BladeGold, fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    fun perform(
        action: ClientWorkflowAction,
        reloadAfter: Boolean = true,
        onSuccess: (Any?) -> Unit = {},
        onError: (String) -> Unit = {}
    ) {
        viewModel.perform(
            action = action,
            panel = panel,
            reloadAfter = reloadAfter,
            onSuccess = onSuccess,
            onError = onError
        )
    }

    LaunchedEffect(panel) { viewModel.load(panel) }
    LaunchedEffect(panel, data) {
        if (panel == "profile-view" || panel == "profile-edit") {
            val user = (data as? Map<*, *>)?.get("user") as? Map<*, *>
            profileName = user?.get("name")?.toString().orEmpty()
            profileUsername = user?.get("username")?.toString().orEmpty()
            profileEmail = user?.get("email")?.toString().orEmpty()
            profilePhone = user?.get("phone")?.toString().orEmpty()
        }
    }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        if (loading) BladeLoadingBar()
        notice?.let { BladeNoticeBanner(localizedWorkflowMessage(it)) }

        when (panel) {
            "welcome" -> {
                val summary = dashboard
                BladeHeroHeader(
                    title = stringResource(R.string.client_hello, clientName),
                    subtitle = stringResource(R.string.dashboard_overview),
                    icon = Icons.Default.ContentCut,
                    eyebrow = stringResource(R.string.app_name),
                    footer = {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            BladePrimaryButton(
                                text = stringResource(R.string.nav_book_appointment),
                                onClick = { onNavigate("agenda") },
                                icon = Icons.Default.CalendarMonth,
                                modifier = Modifier.weight(1f)
                            )
                            BladeSecondaryButton(
                                text = stringResource(R.string.nav_my_appointments),
                                onClick = { onNavigate("mis-citas") },
                                icon = Icons.Default.EventAvailable,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                )
                BladeSectionTitle(stringResource(R.string.nav_my_appointments))
                val upcomingAppointments = summary?.appointments
                    ?.filter { it.status == "pending" || it.status == "confirmed" }
                    ?.take(3)
                    .orEmpty()
                if (upcomingAppointments.isEmpty()) {
                    BladeEmptyState(
                        message = stringResource(R.string.no_appointments),
                        icon = Icons.Default.EventAvailable
                    )
                }
                upcomingAppointments.forEach {
                    AppointmentCard(
                        it,
                        onCancel = { perform(ClientWorkflowAction.CancelAppointment(it.id)) }
                    )
                }
            }
            "profile-view" -> {
                val user = (data as? Map<*, *>)?.get("user") as? Map<*, *>
                val name = user?.get("name")?.toString().orEmpty()
                val username = user?.get("username")?.toString().orEmpty()
                BladeHeroHeader(
                    title = name,
                    subtitle = if (username.isNotBlank()) "@$username" else null,
                    icon = Icons.Default.Person,
                    eyebrow = stringResource(R.string.nav_my_profile)
                )
                BladeSectionCard(
                    title = stringResource(R.string.nav_my_profile),
                    icon = Icons.Default.Badge
                ) {
                    BladeInfoRow(
                        label = stringResource(R.string.workflow_name),
                        value = name,
                        icon = Icons.Default.Person
                    )
                    BladeDivider()
                    BladeInfoRow(
                        label = stringResource(R.string.workflow_username),
                        value = username,
                        icon = Icons.Default.AlternateEmail
                    )
                    BladeDivider()
                    BladeInfoRow(
                        label = stringResource(R.string.workflow_email),
                        value = user?.get("email")?.toString().orEmpty(),
                        icon = Icons.Default.Email
                    )
                    BladeDivider()
                    BladeInfoRow(
                        label = stringResource(R.string.workflow_phone),
                        value = (user?.get("phone") ?: stringResource(R.string.workflow_missing_phone)).toString(),
                        icon = Icons.Default.Phone
                    )
                    Spacer(Modifier.height(2.dp))
                    BladePrimaryButton(
                        text = stringResource(R.string.edit_profile),
                        onClick = { onNavigate("profile-edit") },
                        icon = Icons.Default.Edit,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
            "profile-edit" -> BladeSectionCard(
                title = stringResource(R.string.edit_profile),
                icon = Icons.Default.ManageAccounts
            ) {
                val user = (data as? Map<*, *>)?.get("user") as? Map<*, *>
                ProfilePhotoEditor(
                    currentPhoto = user?.get("photo")?.toString(),
                    isBusy = busy,
                    onUpload = { image ->
                        perform(ClientWorkflowAction.UploadProfilePhoto(image))
                    },
                    onError = viewModel::showError
                )
                BladeDivider()
                FormField(stringResource(R.string.workflow_name), profileName, Icons.Default.Person) { profileName = it }
                FormField(stringResource(R.string.workflow_username), profileUsername, Icons.Default.AlternateEmail) { profileUsername = it }
                FormField(stringResource(R.string.workflow_email), profileEmail, Icons.Default.Email) { profileEmail = it }
                FormField(stringResource(R.string.workflow_phone), profilePhone, Icons.Default.Phone) { profilePhone = it }
                BladePrimaryButton(
                    text = stringResource(R.string.save_profile),
                    enabled = !busy,
                    icon = Icons.Default.Save,
                    onClick = {
                        perform(
                            ClientWorkflowAction.UpdateProfile(
                                mapOf(
                                    "name" to profileName,
                                    "username" to profileUsername,
                                    "email" to profileEmail,
                                    "phone" to profilePhone
                                )
                            )
                        )
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }
            "change-pass" -> BladeSectionCard(
                title = stringResource(R.string.change_password),
                icon = Icons.Default.LockReset
            ) {
                FormField(stringResource(R.string.profile_current_password), currentPassword, Icons.Default.Lock) { currentPassword = it }
                FormField(stringResource(R.string.workflow_password_minimum), newPassword, Icons.Default.LockReset) { newPassword = it }
                FormField(stringResource(R.string.profile_confirm_password), passwordConfirmation, Icons.Default.LockReset) { passwordConfirmation = it }
                BladePrimaryButton(
                    text = stringResource(R.string.update_password),
                    enabled = !busy,
                    icon = Icons.Default.Save,
                    onClick = {
                        perform(
                            ClientWorkflowAction.UpdatePassword(
                                mapOf(
                                    "current_password" to currentPassword,
                                    "password" to newPassword,
                                    "password_confirmation" to passwordConfirmation
                                )
                            ),
                            reloadAfter = false,
                            onSuccess = { onPasswordChanged() }
                        )
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }
            "agenda" -> AppointmentBookingPanel(
                dashboard = dashboard,
                rewards = gameRewards,
                viewModel = viewModel,
                busy = busy,
                onBook = { body ->
                    perform(
                        ClientWorkflowAction.CreateAppointment(body),
                        onSuccess = { onNavigate("mis-citas") }
                    )
                }
            )
            "mis-citas" -> {
                BladeSectionTitle(stringResource(R.string.nav_my_appointments))
                val appointments = dashboard?.appointments.orEmpty()
                if (!loading && appointments.isEmpty()) {
                    BladeEmptyState(
                        message = stringResource(R.string.no_appointments),
                        icon = Icons.Default.EventAvailable
                    )
                }
                appointments.forEach { appointment ->
                    AppointmentCard(
                        appointment = appointment,
                        onCancel = {
                            perform(ClientWorkflowAction.CancelAppointment(appointment.id))
                        },
                        onReview = {
                            viewModel.loadReviewForm(appointment.id) {
                                selectedAppointmentId = appointment.id
                                reschedulingAppointmentId = null
                            }
                        },
                        onReschedule = {
                            selectedAppointmentId = null
                            reschedulingAppointmentId = appointment.id
                        }
                    )
                }
                reschedulingAppointmentId?.let { id ->
                    dashboard?.appointments?.firstOrNull { it.id == id }?.let { appointment ->
                        AppointmentBookingPanel(
                            dashboard = dashboard,
                            rewards = emptyList(),
                            viewModel = viewModel,
                            busy = busy,
                            appointment = appointment,
                            onBook = { body ->
                                perform(
                                    ClientWorkflowAction.RescheduleAppointment(
                                        id,
                                        mapOf(
                                            "appointment_date" to body["appointment_date"].toString(),
                                            "appointment_time" to body["appointment_time"].toString(),
                                            "barber_id" to (body["barber_id"] as? Number)?.toInt()
                                        )
                                    ),
                                    onSuccess = { reschedulingAppointmentId = null }
                                )
                            }
                        )
                    }
                }
                selectedAppointmentId?.let { id ->
                    BladeSectionCard(
                        title = stringResource(R.string.workflow_review_title, id),
                        icon = Icons.Default.StarRate,
                        highlighted = true
                    ) {
                        FormField(stringResource(R.string.workflow_review_appointment_rating), appointmentRating, Icons.Default.Star) { appointmentRating = it }
                        FormField(stringResource(R.string.workflow_review_service_rating), serviceRating, Icons.Default.Star) { serviceRating = it }
                        FormField(stringResource(R.string.workflow_review_result_rating), resultRating, Icons.Default.Star) { resultRating = it }
                        FormField(stringResource(R.string.workflow_comment), reviewNotes, Icons.Default.Forum) { reviewNotes = it }
                        BladePrimaryButton(
                            text = stringResource(R.string.workflow_submit_review),
                            icon = Icons.AutoMirrored.Filled.Send,
                            onClick = {
                                val appointmentScore = appointmentRating.toIntOrNull()
                                val serviceScore = serviceRating.toIntOrNull()
                                val resultScore = resultRating.toIntOrNull()
                                if (appointmentScore !in 1..5 || serviceScore !in 1..5 || resultScore !in 1..5) {
                                    viewModel.showError(context.getString(R.string.workflow_review_invalid))
                                } else perform(
                                    ClientWorkflowAction.SubmitReview(
                                        id,
                                        mapOf(
                                            "appointment_rating" to appointmentScore,
                                            "service_rating" to serviceScore,
                                            "result_rating" to resultScore,
                                            "notes" to reviewNotes.ifBlank { null }
                                        )
                                    )
                                )
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
            "fila" -> ClientQueuePanel(viewModel = viewModel, onNavigate = onNavigate)
            "barberos" -> {
                val barbers = dashboard?.barbers.orEmpty()
                BladeSectionTitle(stringResource(R.string.nav_our_barbers))
                barbers.forEach { barber ->
                    BladeCard {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            BladeAvatar(name = barber.user.name, size = 52.dp)
                            Spacer(Modifier.width(14.dp))
                            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    barber.user.name,
                                    color = BladeTextPrimary,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                BladeStatusPill(
                                    text = stringResource(R.string.workflow_barber_id, barber.id),
                                    tone = BladeTone.Gold,
                                    icon = Icons.Default.ContentCut
                                )
                            }
                        }
                        BladeSecondaryButton(
                            text = stringResource(R.string.reviews),
                            onClick = { viewModel.loadBarberReviews(barber.id) },
                            icon = Icons.Default.StarRate,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
                if (!loading && barbers.isEmpty()) {
                    BladeEmptyState(
                        title = stringResource(R.string.our_barbers_upper),
                        message = stringResource(R.string.workflow_no_barbers),
                        icon = Icons.Default.Face
                    )
                }
                if (data is Map<*, *> && (data as Map<*, *>).containsKey("reviews")) {
                    BladeSectionTitle(stringResource(R.string.reviews))
                    DataList((data as Map<*, *>)["reviews"], icon = Icons.Default.StarRate)
                }
            }
            "muro" -> {
                BladeSectionTitle(
                    title = stringResource(R.string.community_wall_title),
                    subtitle = stringResource(R.string.community_wall_subtitle)
                )
                (data as? List<*>)?.filterIsInstance<Map<*, *>>().orEmpty().forEach { post ->
                    val id = (post["post_id"] as? Number)?.toInt()
                    val author = (post["author"] ?: "BladeBarber").toString()
                    BladeCard {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            BladeAvatar(name = author, size = 42.dp)
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    author,
                                    color = BladeTextPrimary,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        Icons.Default.Schedule,
                                        contentDescription = null,
                                        tint = BladeTextMuted,
                                        modifier = Modifier.size(12.dp)
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Text((post["date"] ?: "").toString(), color = BladeTextMuted, fontSize = 12.sp)
                                }
                            }
                        }
                        Text(
                            post["content"]?.toString().orEmpty(),
                            color = BladeTextPrimary,
                            fontSize = 14.sp,
                            lineHeight = 20.sp
                        )
                        (post["images"] as? List<*>)?.filterIsInstance<String>()?.forEach { image ->
                            PostImage(image)
                        }
                        if (id != null && post["can_edit"] == true) Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            BladeSecondaryButton(
                                text = stringResource(R.string.workflow_edit),
                                icon = Icons.Default.Edit,
                                onClick = {
                                    editingPostId = id
                                    postContent = post["content"]?.toString().orEmpty()
                                    selectedPostImage = null
                                    onNavigate("publicar")
                                },
                                modifier = Modifier.weight(1f)
                            )
                            BladeSecondaryButton(
                                text = stringResource(R.string.workflow_delete),
                                icon = Icons.Default.Delete,
                                tone = BladeTone.Danger,
                                onClick = { perform(ClientWorkflowAction.DeletePost(id)) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
            "publicar" -> BladeSectionCard(
                title = stringResource(R.string.workflow_publish_community),
                subtitle = stringResource(R.string.community_subtitle),
                icon = if (editingPostId == null) Icons.Default.PostAdd else Icons.Default.Edit,
                highlighted = true
            ) {
                FormField(stringResource(R.string.share_prompt_upper), postContent, Icons.Default.Forum) { postContent = it }
                PostImagePicker(selectedPostImage) { selectedPostImage = it }
                BladePrimaryButton(
                    text = stringResource(
                        if (editingPostId == null) R.string.publish else R.string.save_changes
                    ),
                    icon = if (editingPostId == null) Icons.AutoMirrored.Filled.Send else Icons.Default.Save,
                    enabled = !busy && postContent.isNotBlank(),
                    onClick = {
                        val body = postContent.toRequestBody("text/plain".toMediaType())
                        val image = selectedPostImage?.let(context::createPostImagePart)
                        perform(
                            ClientWorkflowAction.SavePost(editingPostId, body, image),
                            onSuccess = {
                                postContent = ""
                                editingPostId = null
                                selectedPostImage = null
                            }
                        )
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }
            "promociones" -> {
                BladeSectionTitle(
                    title = stringResource(R.string.nav_promotions),
                    subtitle = stringResource(R.string.promotions_all)
                )
                DataList(data, icon = Icons.Default.LocalOffer)
            }
            "juegos" -> Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                BladeSectionTitle(stringResource(R.string.nav_games))
                BarberSliceGamePanel(
                    viewModel = viewModel,
                    hitTimes = gameHitTimes,
                    onHitTimesChanged = { gameHitTimes = it },
                    showRewards = false,
                    onRewardsChanged = viewModel::updateGameRewards
                )
                BarberSlotGamePanel(
                    viewModel = viewModel,
                    onRewardsChanged = viewModel::updateGameRewards
                )
                BladeSectionCard(
                    title = stringResource(R.string.game_rewards_title),
                    icon = Icons.Default.Redeem,
                    accent = BladeSuccess
                ) {
                    if (gameRewards.isEmpty()) {
                        BladeInsetRow {
                            Icon(Icons.Default.SportsEsports, contentDescription = null, tint = BladeTextMuted, modifier = Modifier.size(18.dp))
                            Text(stringResource(R.string.game_no_rewards), color = BladeTextSecondary, fontSize = 13.sp, modifier = Modifier.weight(1f))
                        }
                    } else {
                        gameRewards.forEach { RewardRow(it) }
                    }
                }
            }
            "fidelidad" -> {
                val loyalty = data as? Map<*, *>
                val visits = loyalty?.get("visits").asInt() ?: 0
                val threshold = loyalty?.get("threshold").asInt() ?: 0
                val percentage = loyalty?.get("percentage").asInt() ?: 0
                val benefitActive = loyalty?.get("benefit_active") ?: false
                BladeHeroHeader(
                    title = stringResource(R.string.loyalty_card_upper),
                    subtitle = stringResource(R.string.loyalty_subtitle),
                    icon = Icons.Default.Loyalty,
                    footer = {
                        Text(
                            stringResource(R.string.workflow_loyalty_visits, visits, threshold),
                            color = BladeGoldVariant,
                            fontSize = 26.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        if (threshold in 1..12) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                repeat(threshold) { index ->
                                    val stamped = index < visits
                                    Box(
                                        Modifier
                                            .weight(1f)
                                            .height(30.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(if (stamped) BladeGold.copy(alpha = 0.22f) else BladeCardBg),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            Icons.Default.ContentCut,
                                            contentDescription = null,
                                            tint = if (stamped) BladeGold else BladeBorder,
                                            modifier = Modifier.size(14.dp)
                                        )
                                    }
                                }
                            }
                        }
                        LinearProgressIndicator(
                            progress = { (percentage / 100f).coerceIn(0f, 1f) },
                            modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape),
                            color = BladeGold,
                            trackColor = BladeBorder,
                        )
                        Text(
                            stringResource(R.string.workflow_loyalty_progress, percentage),
                            color = BladeTextSecondary,
                            fontSize = 13.sp
                        )
                    }
                )
                BladeSectionCard(
                    title = stringResource(R.string.loyalty_program),
                    icon = Icons.Default.CardGiftcard,
                    accent = if (benefitActive == true) BladeSuccess else BladeGold,
                    highlighted = benefitActive == true
                ) {
                    BladeInsetRow {
                        Icon(Icons.Default.Redeem, contentDescription = null, tint = BladeGold, modifier = Modifier.size(20.dp))
                        Text(
                            stringResource(
                                R.string.workflow_loyalty_benefit,
                                loyalty?.get("description") ?: stringResource(R.string.workflow_missing_phone)
                            ),
                            color = BladeTextPrimary,
                            fontSize = 14.sp,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    BladeStatusPill(
                        text = stringResource(R.string.workflow_loyalty_active, benefitActive),
                        tone = if (benefitActive == true) BladeTone.Success else BladeTone.Neutral,
                        icon = if (benefitActive == true) Icons.Default.DoneAll else Icons.Default.HourglassTop
                    )
                }
            }
            "notificaciones" -> {
                val notifications = (data as? Map<*, *>)?.get("notifications")
                BladeSectionTitle(stringResource(R.string.nav_notifications))
                BladeSecondaryButton(
                    text = stringResource(R.string.mark_all_read),
                    enabled = !busy,
                    icon = Icons.Default.DoneAll,
                    onClick = { perform(ClientWorkflowAction.MarkAllNotificationsRead) },
                    modifier = Modifier.fillMaxWidth()
                )
                DataList(notifications, icon = Icons.Default.Notifications, onItemClick = { row ->
                    val id = (row["id"] as? Number)?.toInt()
                    if (id != null) perform(ClientWorkflowAction.MarkNotificationRead(id))
                })
            }
            else -> BladeEmptyState(
                message = stringResource(R.string.workflow_section_unavailable),
                icon = Icons.Default.Info
            )
        }
    }
}

@Composable
private fun AppointmentCard(
    appointment: AppointmentDto,
    onCancel: (() -> Unit)? = null,
    onReview: (() -> Unit)? = null,
    onReschedule: (() -> Unit)? = null
) {
    val tone = bladeToneForStatus(appointment.status)
    BladeCard(highlighted = appointment.status == "pending" || appointment.status == "confirmed") {
        Row(verticalAlignment = Alignment.CenterVertically) {
            BladeIconBadge(icon = Icons.Default.CalendarMonth, size = 42.dp)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    appointment.date,
                    color = BladeTextPrimary,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Schedule, contentDescription = null, tint = BladeGold, modifier = Modifier.size(13.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(appointment.time, color = BladeTextSecondary, fontSize = 13.sp)
                }
            }
            Spacer(Modifier.width(8.dp))
            BladeStatusPill(text = appointmentStatusLabel(appointment.status), tone = tone)
        }
        BladeDivider()
        BladeInfoRow(
            label = localizedDataFieldLabel("barber"),
            value = appointment.barber?.name ?: stringResource(R.string.workflow_unassigned_barber),
            icon = Icons.Default.Person
        )
        BladeInfoRow(
            label = localizedDataFieldLabel("services"),
            value = appointment.services.joinToString { it.name },
            icon = Icons.Default.ContentCut
        )
        if (appointment.discount > 0) {
            BladeStatusPill(
                text = stringResource(
                    R.string.appointment_reward_discount,
                    appointment.discount,
                    appointment.subtotal
                ),
                tone = BladeTone.Success,
                icon = Icons.Default.Redeem
            )
        }
        BladeInfoRow(
            label = localizedDataFieldLabel("total"),
            value = formatCopAmount(appointment.total, Locale.forLanguageTag("es-CO")),
            icon = Icons.Default.Payments,
            valueColor = BladeGoldVariant,
            emphasize = true
        )
        if (appointment.status == "pending" || appointment.status == "confirmed") {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                onCancel?.let {
                    BladeSecondaryButton(
                        text = stringResource(R.string.cancel),
                        onClick = it,
                        tone = BladeTone.Danger,
                        modifier = Modifier.weight(1f)
                    )
                }
                onReschedule?.let {
                    BladeSecondaryButton(
                        text = stringResource(R.string.workflow_reschedule),
                        onClick = it,
                        icon = Icons.Default.EditCalendar,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
        if (appointment.status == "completed") {
            onReview?.let {
                BladePrimaryButton(
                    text = stringResource(R.string.workflow_rate),
                    onClick = it,
                    icon = Icons.Default.StarRate,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
private fun FormField(
    label: String,
    value: String,
    icon: ImageVector? = null,
    onValueChange: (String) -> Unit
) {
    val isPassword = label.contains("contraseña", ignoreCase = true) ||
        label.contains("password", ignoreCase = true)
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        leadingIcon = icon?.let { { Icon(it, contentDescription = null) } },
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = bladeTextFieldColors(),
        singleLine = label != stringResource(R.string.share_prompt_upper) &&
            label != stringResource(R.string.workflow_comment),
        visualTransformation = if (isPassword) PasswordVisualTransformation() else androidx.compose.ui.text.input.VisualTransformation.None,
        keyboardOptions = if (isPassword) KeyboardOptions(keyboardType = KeyboardType.Password) else KeyboardOptions.Default
    )
}

@Composable
private fun DataList(
    value: Any?,
    icon: ImageVector = Icons.Outlined.Inbox,
    onItemClick: ((Map<*, *>) -> Unit)? = null
) {
    val rows = value as? List<*> ?: return
    rows.forEach { row ->
        val values = row as? Map<*, *>
        BladeCard {
            Row(verticalAlignment = Alignment.CenterVertically) {
                BladeIconBadge(icon = icon, size = 38.dp)
                Spacer(Modifier.width(12.dp))
                Text(
                    values?.get("name")?.toString()
                        ?: values?.get("message")?.toString()
                        ?: stringResource(R.string.workflow_information),
                    color = BladeTextPrimary,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
            }
            if (values == null) Text(row.toString(), color = BladeTextPrimary)
            else {
                BladeDivider()
                values.entries.filter { it.key.toString() != "id" }.forEach { (key, item) ->
                    BladeInfoRow(
                        label = localizedDataFieldLabel(key.toString()),
                        value = (item ?: "—").toString()
                    )
                }

                if (onItemClick != null) {
                    Spacer(Modifier.height(2.dp))
                    BladeSecondaryButton(
                        text = stringResource(R.string.workflow_mark_read),
                        onClick = { onItemClick(values) },
                        icon = Icons.Default.DoneAll,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

@Composable
private fun appointmentStatusLabel(status: String): String = stringResource(
    when (status) {
        "pending" -> R.string.appointment_status_pending
        "confirmed" -> R.string.appointment_status_confirmed
        "completed" -> R.string.appointment_status_done
        "cancelled" -> R.string.appointment_status_cancelled
        else -> R.string.workflow_unknown_status
    }
)

private fun Any?.asInt(): Int? = (this as? Number)?.toInt()
