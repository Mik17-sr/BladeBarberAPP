package com.example.bladebarber.features.client.presentation.views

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
import androidx.compose.material3.FilterChip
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.bladebarber.core.theme.BladeError
import com.example.bladebarber.core.theme.BladeGold
import com.example.bladebarber.core.theme.BladeSuccess
import com.example.bladebarber.core.theme.BladeTextPrimary
import com.example.bladebarber.core.theme.BladeTextSecondary
import com.example.bladebarber.R
import com.example.bladebarber.features.client.data.datasources.remote.ClientApi
import com.example.bladebarber.features.client.data.models.AppointmentDto
import com.example.bladebarber.features.client.data.models.ClientDashboardDto
import com.example.bladebarber.features.client.data.models.GameRewardDto
import com.example.bladebarber.features.shared.data.datasources.remote.SharedApi
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody

@Composable
fun ClientWorkflowPanel(
    panel: String,
    clientName: String,
    api: ClientApi,
    sharedApi: SharedApi,
    onNavigate: (String) -> Unit,
    onPasswordChanged: () -> Unit
) {
    val scope = rememberCoroutineScope()
    var data by remember(panel) { mutableStateOf<Any?>(null) }
    var dashboard by remember(panel) { mutableStateOf<ClientDashboardDto?>(null) }
    var loading by remember(panel) { mutableStateOf(true) }
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var notice by remember { mutableStateOf<String?>(null) }
    var serviceIds by remember { mutableStateOf("") }
    var barberId by remember { mutableStateOf("") }
    var appointmentDate by remember { mutableStateOf("") }
    var appointmentTime by remember { mutableStateOf("") }
    var availableSlots by remember { mutableStateOf<List<Map<String, Any?>>>(emptyList()) }
    var gameRewards by remember { mutableStateOf<List<GameRewardDto>>(emptyList()) }
    var selectedGameRewardId by remember { mutableStateOf<Int?>(null) }
    var gameHitTimes by remember { mutableStateOf<Map<String, Int>>(emptyMap()) }
    var selectedAppointmentId by remember { mutableStateOf<Int?>(null) }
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

    val errLoad = stringResource(R.string.error_load_info)
    val errComplete = stringResource(R.string.error_complete_operation)
    val msgSaved = stringResource(R.string.save_changes)

    suspend fun reload() {
        loading = true
        error = null
        try {
            when (panel) {
                "profile-view", "profile-edit" -> {
                    data = api.getProfile()
                    val user = (data as? Map<*, *>)?.get("user") as? Map<*, *>
                    profileName = user?.get("name")?.toString().orEmpty()
                    profileUsername = user?.get("username")?.toString().orEmpty()
                    profileEmail = user?.get("email")?.toString().orEmpty()
                    profilePhone = user?.get("phone")?.toString().orEmpty()
                }
                "fila" -> data = api.myQueueEntry() + mapOf("queue_active" to api.getDashboard().queueActive)
                "agenda" -> {
                    dashboard = api.getDashboard()
                    gameRewards = api.availableGameRewards()
                    data = dashboard
                }
                "juegos" -> gameRewards = api.availableGameRewards()
                "promociones" -> data = api.activePromotions()
                "fidelidad" -> data = api.myLoyalty()
                "notificaciones" -> data = sharedApi.notifications()
                "muro" -> data = sharedApi.posts()
                else -> {
                    dashboard = api.getDashboard()
                    data = dashboard
                }
            }
        } catch (exception: Exception) {
            error = exception.message ?: errLoad
        } finally {
            loading = false
        }
    }

    fun perform(logOutAfter: Boolean = false, action: suspend () -> Any?) {
        scope.launch {
            busy = true
            error = null
            notice = null
            try {
                val result = action()
                val message = (result as? Map<*, *>)?.get("message")?.toString()
                notice = message ?: msgSaved
                if (logOutAfter) onPasswordChanged() else reload()
            } catch (exception: Exception) {
                error = exception.message ?: errComplete
            } finally {
                busy = false
            }
        }
    }

    LaunchedEffect(panel) { reload() }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (loading) LinearProgressIndicator(Modifier.fillMaxWidth())
        error?.let { Text(it, color = BladeError, fontSize = 13.sp) }
        notice?.let { Text(it, color = BladeSuccess, fontSize = 13.sp) }

        when (panel) {
            "welcome" -> {
                val summary = dashboard
                Text("Hola, $clientName", color = BladeTextPrimary, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                Text(
                    "Servicios: ${summary?.services?.size ?: 0} · Citas: ${summary?.appointments?.size ?: 0} · Fila: ${if (summary?.queueActive == true) "activa" else "inactiva"}",
                    color = BladeTextSecondary
                )
                summary?.appointments?.filter { it.status == "pending" || it.status == "confirmed" }
                    ?.take(3)?.forEach { AppointmentCard(it, onCancel = { perform { api.cancelAppointment(it.id) } }) }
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
                        perform {
                            api.updateProfile(
                                mapOf(
                                    "name" to profileName,
                                    "username" to profileUsername,
                                    "email" to profileEmail,
                                    "phone" to profilePhone
                                )
                            )
                        }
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
                        perform(logOutAfter = true) {
                            api.updatePassword(
                                mapOf(
                                    "current_password" to currentPassword,
                                    "password" to newPassword,
                                    "password_confirmation" to passwordConfirmation
                                )
                            )
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Actualizar contraseña") }
            }
            "agenda" -> {
                SectionCard("Servicios disponibles") {
                    dashboard?.services.orEmpty().forEach {
                        Text("${it.id} · ${it.name} — ${it.price} · ${it.durationMinutes} min", color = BladeTextPrimary)
                    }
                }
                SectionCard("Barberos") {
                    dashboard?.barbers.orEmpty().forEach {
                        Text("${it.id} · ${it.user.name}", color = BladeTextPrimary)
                    }
                }
                SectionCard("Reservar cita") {
                    if (gameRewards.isNotEmpty()) {
                        SectionCard(stringResource(R.string.game_booking_reward_title)) {
                            Text(
                                stringResource(R.string.game_booking_reward_description),
                                color = BladeTextSecondary
                            )
                            FilterChip(
                                selected = selectedGameRewardId == null,
                                onClick = { selectedGameRewardId = null },
                                label = { Text(stringResource(R.string.game_booking_no_reward)) }
                            )
                            gameRewards.forEach { reward ->
                                FilterChip(
                                    selected = selectedGameRewardId == reward.id,
                                    onClick = { selectedGameRewardId = reward.id },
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
                    FormField("IDs de servicios, separados por coma", serviceIds) { serviceIds = it }
                    FormField("ID del barbero", barberId) { barberId = it }
                    FormField("Fecha (AAAA-MM-DD)", appointmentDate) { appointmentDate = it }
                    FormField("Hora (HH:MM)", appointmentTime) { appointmentTime = it }
                    OutlinedButton(
                        enabled = !busy,
                        onClick = {
                            val barber = barberId.toIntOrNull()
                            if (barber == null || appointmentDate.isBlank()) {
                                error = "Indica un barbero y una fecha válida."
                            } else {
                                scope.launch {
                                    try {
                                        availableSlots = api.availableSlots(appointmentDate, barber)
                                            .filter { it["available"] == true }
                                    } catch (exception: Exception) {
                                        error = exception.message ?: "No se pudieron consultar los horarios."
                                    }
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Consultar horarios disponibles") }
                    availableSlots.forEach { slot ->
                        val time = slot["time"]?.toString().orEmpty()
                        FilterChip(
                            selected = appointmentTime == time,
                            onClick = { appointmentTime = time },
                            label = { Text(time) }
                        )
                    }
                    Button(
                        enabled = !busy,
                        onClick = {
                            val ids = serviceIds.split(',').mapNotNull { it.trim().toIntOrNull() }.distinct()
                            val barber = barberId.toIntOrNull()
                            if (ids.isEmpty() || barber == null || appointmentDate.isBlank() || appointmentTime.isBlank()) {
                                error = "Completa servicios, barbero, fecha y hora."
                            } else {
                                perform {
                                    api.createAppointment(
                                        mapOf(
                                            "services" to ids,
                                            "barber_id" to barber,
                                            "appointment_date" to appointmentDate,
                                            "appointment_time" to appointmentTime,
                                            "game_reward_id" to selectedGameRewardId
                                        )
                                    ).also { selectedGameRewardId = null }
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Confirmar reserva") }
                }
            }
            "mis-citas" -> {
                dashboard?.appointments.orEmpty().forEach { appointment ->
                    AppointmentCard(
                        appointment = appointment,
                        onCancel = { perform { api.cancelAppointment(appointment.id) } },
                        onReview = {
                            scope.launch {
                                try {
                                    api.reviewForm(appointment.id)
                                    selectedAppointmentId = appointment.id
                                } catch (exception: Exception) {
                                    error = exception.message ?: "No se pudo abrir la reseña."
                                }
                            }
                        },
                        onReschedule = {
                            selectedAppointmentId = appointment.id
                            appointmentDate = appointment.date
                            appointmentTime = appointment.time
                            barberId = appointment.barberId.toString()
                        }
                    )
                }
                selectedAppointmentId?.let { id ->
                    SectionCard("Reprogramar / calificar cita #$id") {
                        FormField("Nueva fecha (AAAA-MM-DD)", appointmentDate) { appointmentDate = it }
                        FormField("Nueva hora (HH:MM)", appointmentTime) { appointmentTime = it }
                        FormField("ID del barbero", barberId) { barberId = it }
                        Button(onClick = {
                            val newBarber = barberId.toIntOrNull()
                            if (newBarber == null) error = "Indica un ID de barbero válido."
                            else perform {
                                api.rescheduleAppointment(
                                    id,
                                    mapOf(
                                        "appointment_date" to appointmentDate,
                                        "appointment_time" to appointmentTime,
                                        "barber_id" to newBarber
                                    )
                                )
                            }
                        }, modifier = Modifier.fillMaxWidth()) { Text("Guardar reprogramación") }
                        FormField("Calificación de la cita (1-5)", appointmentRating) { appointmentRating = it }
                        FormField("Calificación del servicio (1-5)", serviceRating) { serviceRating = it }
                        FormField("Calificación del resultado (1-5)", resultRating) { resultRating = it }
                        FormField("Comentario", reviewNotes) { reviewNotes = it }
                        Button(onClick = {
                            val appointmentScore = appointmentRating.toIntOrNull()
                            val serviceScore = serviceRating.toIntOrNull()
                            val resultScore = resultRating.toIntOrNull()
                            if (appointmentScore !in 1..5 || serviceScore !in 1..5 || resultScore !in 1..5) {
                                error = "Las calificaciones deben estar entre 1 y 5."
                            } else perform {
                                api.submitReview(
                                    id,
                                    mapOf(
                                        "appointment_rating" to appointmentScore,
                                        "service_rating" to serviceScore,
                                        "result_rating" to resultScore,
                                        "notes" to reviewNotes.ifBlank { null }
                                    )
                                )
                            }
                        }, modifier = Modifier.fillMaxWidth()) { Text("Enviar reseña") }
                    }
                }
            }
            "fila" -> {
                val queue = data as? Map<*, *>
                val entry = queue?.get("entry") as? Map<*, *>
                SectionCard("Fila virtual") {
                    Text(
                        if (queue?.get("queue_active") == true) "La fila está habilitada."
                        else "La fila no está habilitada en este momento.",
                        color = BladeTextSecondary
                    )
                    Text(
                        if (entry == null) "No tienes un turno activo."
                        else "Turno #${entry["position"]} · ${entry["status"]}",
                        color = BladeTextPrimary
                    )
                    if (entry == null) {
                        FormField("IDs de servicios, separados por coma", serviceIds) { serviceIds = it }
                        Button(enabled = !busy && queue?.get("queue_active") == true, onClick = {
                            val ids = serviceIds.split(',').mapNotNull { it.trim().toIntOrNull() }.distinct()
                            if (ids.isEmpty()) error = "Selecciona al menos un servicio."
                            else perform { api.joinQueue(mapOf("services" to ids)) }
                        }, modifier = Modifier.fillMaxWidth()) { Text("Unirme a la fila") }
                    } else {
                        Button(onClick = { perform { api.leaveQueue() } }, modifier = Modifier.fillMaxWidth()) {
                            Text("Salir de la fila")
                        }
                    }
                }
            }
            "barberos" -> {
                dashboard?.barbers.orEmpty().forEach { barber ->
                    SectionCard(barber.user.name) {
                        Text("Barbero #${barber.id}", color = BladeTextSecondary)
                        Button(onClick = {
                            scope.launch {
                                try {
                                    data = api.barberReviews(barber.id)
                                } catch (exception: Exception) {
                                    error = exception.message ?: "No se pudieron cargar las reseñas."
                                }
                            }
                        }, modifier = Modifier.fillMaxWidth()) { Text("Ver reseñas") }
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
                        if (id != null) Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(onClick = {
                                editingPostId = id
                                postContent = post["content"]?.toString().orEmpty()
                            }, modifier = Modifier.weight(1f)) { Text("Editar") }
                            OutlinedButton(onClick = { perform { sharedApi.deletePost(id) } }, modifier = Modifier.weight(1f)) {
                                Text("Eliminar")
                            }
                        }
                    }
                }
            }
            "publicar" -> SectionCard("Publicar en la comunidad") {
                FormField("Escribe tu publicación", postContent) { postContent = it }
                Button(
                    enabled = !busy && postContent.isNotBlank(),
                    onClick = {
                        perform {
                            val body = postContent.toRequestBody("text/plain".toMediaType())
                            val postId = editingPostId
                            if (postId == null) sharedApi.createPost(body)
                            else sharedApi.updatePost(postId, body)
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) { Text(if (editingPostId == null) "Publicar" else "Guardar cambios") }
            }
            "promociones" -> DataList(data)
            "juegos" -> Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                BarberSliceGamePanel(
                    api = api,
                    hitTimes = gameHitTimes,
                    onHitTimesChanged = { gameHitTimes = it },
                    showRewards = false,
                    onRewardsChanged = { gameRewards = it }
                )
                BarberSlotGamePanel(
                    api = api,
                    onRewardsChanged = { gameRewards = it }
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
                    onClick = { perform { sharedApi.markAllNotificationsRead() } },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Marcar todas como leídas") }
                DataList(notifications, onItemClick = { row ->
                    val id = (row["id"] as? Number)?.toInt()
                    if (id != null) perform { sharedApi.markNotificationRead(id) }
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
