package com.example.bladebarber.features.client.presentation.views

import android.net.Uri
import androidx.compose.material3.AlertDialog
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.TextButton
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
import com.example.bladebarber.core.theme.BladeGold
import com.example.bladebarber.core.theme.BladeSuccess
import com.example.bladebarber.core.theme.BladeTextPrimary
import com.example.bladebarber.core.theme.BladeTextSecondary
import com.example.bladebarber.R
import com.example.bladebarber.features.client.data.models.AppointmentDto
import com.example.bladebarber.features.client.presentation.viewmodels.ClientWorkflowAction
import com.example.bladebarber.features.client.presentation.viewmodels.ClientWorkflowViewModel
import com.example.bladebarber.features.shared.data.datasources.remote.createPostImagePart
import com.example.bladebarber.features.shared.presentation.views.PostImage
import com.example.bladebarber.features.shared.presentation.views.PostImagePicker
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody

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
            title = { Text("No se pudo completar") },
            text = { Text(message) },
            confirmButton = {
                TextButton(onClick = viewModel::dismissError) { Text("Entendido") }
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
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (loading) LinearProgressIndicator(Modifier.fillMaxWidth())
        notice?.let { Text(it, color = BladeSuccess, fontSize = 13.sp) }

        when (panel) {
            "welcome" -> {
                val summary = dashboard
                Text("Hola, $clientName", color = BladeTextPrimary, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                summary?.appointments?.filter { it.status == "pending" || it.status == "confirmed" }
                    ?.take(3)?.forEach {
                        AppointmentCard(
                            it,
                            onCancel = { perform(ClientWorkflowAction.CancelAppointment(it.id)) }
                        )
                    }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = { onNavigate("agenda") }, modifier = Modifier.weight(1f)) { Text("Reservar cita") }
                    OutlinedButton(onClick = { onNavigate("mis-citas") }, modifier = Modifier.weight(1f)) { Text("Mis citas") }
                }
            }
            "profile-view" -> {
                val user = (data as? Map<*, *>)?.get("user") as? Map<*, *>
                SectionCard("Mi perfil") {
                    Text("Nombre: ${user?.get("name")?.toString().orEmpty()}", color = BladeTextPrimary)
                    Text("Usuario: ${user?.get("username")?.toString().orEmpty()}", color = BladeTextPrimary)
                    Text("Correo: ${user?.get("email")?.toString().orEmpty()}", color = BladeTextPrimary)
                    Text("Teléfono: ${user?.get("phone") ?: "Sin registrar"}", color = BladeTextPrimary)
                    Button(onClick = { onNavigate("profile-edit") }, modifier = Modifier.fillMaxWidth()) { Text("Editar perfil") }
                }
            }
            "profile-edit" -> SectionCard("Editar perfil") {
                FormField("Nombre", profileName) { profileName = it }
                FormField("Usuario", profileUsername) { profileUsername = it }
                FormField("Correo electrónico", profileEmail) { profileEmail = it }
                FormField("Teléfono", profilePhone) { profilePhone = it }
                Button(
                    enabled = !busy,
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
                ) { Text("Guardar perfil") }
            }
            "change-pass" -> SectionCard("Cambiar contraseña") {
                FormField("Contraseña actual", currentPassword) { currentPassword = it }
                FormField("Nueva contraseña (mínimo 8 caracteres)", newPassword) { newPassword = it }
                FormField("Confirmar contraseña", passwordConfirmation) { passwordConfirmation = it }
                Button(
                    enabled = !busy,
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
                ) { Text("Actualizar contraseña") }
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
                dashboard?.appointments.orEmpty().forEach { appointment ->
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
                    SectionCard("Calificar cita #$id") {
                        FormField("Calificación de la cita (1-5)", appointmentRating) { appointmentRating = it }
                        FormField("Calificación del servicio (1-5)", serviceRating) { serviceRating = it }
                        FormField("Calificación del resultado (1-5)", resultRating) { resultRating = it }
                        FormField("Comentario", reviewNotes) { reviewNotes = it }
                        Button(onClick = {
                            val appointmentScore = appointmentRating.toIntOrNull()
                            val serviceScore = serviceRating.toIntOrNull()
                            val resultScore = resultRating.toIntOrNull()
                            if (appointmentScore !in 1..5 || serviceScore !in 1..5 || resultScore !in 1..5) {
                                viewModel.showError("Las calificaciones deben estar entre 1 y 5.")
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
                        }, modifier = Modifier.fillMaxWidth()) { Text("Enviar reseña") }
                    }
                }
            }
            "fila" -> ClientQueuePanel(viewModel = viewModel, onNavigate = onNavigate)
            "barberos" -> {
                val barbers = dashboard?.barbers.orEmpty()
                barbers.forEach { barber ->
                    SectionCard(barber.user.name) {
                        Text("Barbero #${barber.id}", color = BladeTextSecondary)
                        Button(
                            onClick = { viewModel.loadBarberReviews(barber.id) },
                            modifier = Modifier.fillMaxWidth()
                        ) { Text("Ver reseñas") }
                    }
                }
                if (!loading && barbers.isEmpty()) {
                    SectionCard("Nuestros barberos") {
                        Text(
                            "No hay barberos disponibles en este momento.",
                            color = BladeTextSecondary
                        )
                    }
                }
                if (data is Map<*, *> && (data as Map<*, *>).containsKey("reviews")) {
                    DataList((data as Map<*, *>)["reviews"])
                }
            }
            "muro" -> {
                (data as? List<*>)?.filterIsInstance<Map<*, *>>().orEmpty().forEach { post ->
                    val id = (post["post_id"] as? Number)?.toInt()
                    SectionCard("${post["author"] ?: "BladeBarber"} · ${post["date"] ?: ""}") {
                        Text(post["content"]?.toString().orEmpty(), color = BladeTextPrimary)
                        (post["images"] as? List<*>)?.filterIsInstance<String>()?.forEach { image ->
                            PostImage(image)
                        }
                        if (id != null && post["can_edit"] == true) Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(onClick = {
                                editingPostId = id
                                postContent = post["content"]?.toString().orEmpty()
                                selectedPostImage = null
                                onNavigate("publicar")
                            }, modifier = Modifier.weight(1f)) { Text("Editar") }
                            OutlinedButton(
                                onClick = { perform(ClientWorkflowAction.DeletePost(id)) },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Eliminar")
                            }
                        }
                    }
                }
            }
            "publicar" -> SectionCard("Publicar en la comunidad") {
                FormField("Escribe tu publicación", postContent) { postContent = it }
                PostImagePicker(selectedPostImage) { selectedPostImage = it }
                Button(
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
                ) { Text(if (editingPostId == null) "Publicar" else "Guardar cambios") }
            }
            "promociones" -> DataList(data)
            "juegos" -> Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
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
                SectionCard(stringResource(R.string.game_rewards_title)) {
                    if (gameRewards.isEmpty()) {
                        Text(stringResource(R.string.game_no_rewards), color = BladeTextSecondary)
                    } else {
                        gameRewards.forEach { RewardRow(it) }
                    }
                }
            }
            "fidelidad" -> {
                val loyalty = data as? Map<*, *>
                SectionCard("Mi tarjeta de fidelidad") {
                    Text("Visitas: ${loyalty?.get("visits") ?: 0} / ${loyalty?.get("threshold") ?: 0}", color = BladeTextPrimary)
                    Text("Beneficio: ${loyalty?.get("description") ?: "Sin beneficio configurado"}", color = BladeTextSecondary)
                    Text("Progreso: ${loyalty?.get("percentage") ?: 0}%", color = BladeTextPrimary)
                    Text("Beneficio activo: ${loyalty?.get("benefit_active") ?: false}", color = BladeTextPrimary)
                }
            }
            "notificaciones" -> {
                val notifications = (data as? Map<*, *>)?.get("notifications")
                Button(
                    enabled = !busy,
                    onClick = { perform(ClientWorkflowAction.MarkAllNotificationsRead) },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Marcar todas como leídas") }
                DataList(notifications, onItemClick = { row ->
                    val id = (row["id"] as? Number)?.toInt()
                    if (id != null) perform(ClientWorkflowAction.MarkNotificationRead(id))
                })
            }
            else -> Text("Sección no disponible.", color = BladeTextSecondary)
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
    SectionCard("${appointment.date} · ${appointment.time}") {
        Text("Barbero: ${appointment.barber?.name ?: "No asignado"}", color = BladeTextPrimary)
        Text("Servicios: ${appointment.services.joinToString { it.name }}", color = BladeTextSecondary)
        if (appointment.discount > 0) {
            Text(
                stringResource(
                    R.string.appointment_reward_discount,
                    appointment.discount,
                    appointment.subtotal
                ),
                color = BladeSuccess
            )
        }
        Text(
            stringResource(R.string.appointment_total_status, appointment.total, appointment.status),
            color = BladeTextPrimary
        )
        if (appointment.status == "pending" || appointment.status == "confirmed") {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                onCancel?.let { OutlinedButton(onClick = it, modifier = Modifier.weight(1f)) { Text("Cancelar") } }
                onReschedule?.let { OutlinedButton(onClick = it, modifier = Modifier.weight(1f)) { Text("Reprogramar") } }
            }
        }
        if (appointment.status == "completed") {
            onReview?.let { OutlinedButton(onClick = it, modifier = Modifier.fillMaxWidth()) { Text("Calificar") } }
        }
    }
}

@Composable
private fun FormField(label: String, value: String, onValueChange: (String) -> Unit) {
    val isPassword = label.contains("contraseña", ignoreCase = true)
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        modifier = Modifier.fillMaxWidth(),
        singleLine = label != "Escribe tu publicación" && label != "Comentario",
        visualTransformation = if (isPassword) PasswordVisualTransformation() else androidx.compose.ui.text.input.VisualTransformation.None,
        keyboardOptions = if (isPassword) KeyboardOptions(keyboardType = KeyboardType.Password) else KeyboardOptions.Default
    )
}

@Composable
private fun DataList(value: Any?, onItemClick: ((Map<*, *>) -> Unit)? = null) {
    val rows = value as? List<*> ?: return
    rows.forEach { row ->
        val values = row as? Map<*, *>
        SectionCard(values?.get("name")?.toString() ?: values?.get("message")?.toString() ?: "Información") {
            if (values == null) Text(row.toString(), color = BladeTextPrimary)
            else {
                values.entries.filter { it.key.toString() != "id" }.forEach { (key, item) ->
                    Text("${key.toString().replace('_', ' ')}: ${item ?: "—"}", color = BladeTextSecondary)
                }
                if (onItemClick != null) {
                    Spacer(Modifier.height(4.dp))
                    OutlinedButton(onClick = { onItemClick(values) }, modifier = Modifier.fillMaxWidth()) {
                        Text("Marcar como leída")
                    }
                }
            }
        }
    }
}
