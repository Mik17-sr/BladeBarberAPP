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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.bladebarber.core.theme.BladeError
import com.example.bladebarber.core.theme.BladeSuccess
import com.example.bladebarber.core.theme.BladeTextPrimary
import com.example.bladebarber.core.theme.BladeTextSecondary
import com.example.bladebarber.features.barber.data.datasources.remote.BarberApi
import com.example.bladebarber.features.shared.data.datasources.remote.SharedApi
import kotlinx.coroutines.launch

@Composable
fun BarberWorkflowPanel(
    section: String,
    barberName: String,
    api: BarberApi,
    sharedApi: SharedApi,
    onPasswordChanged: () -> Unit
) {
    val scope = rememberCoroutineScope()
    var data by remember(section) { mutableStateOf<Any?>(null) }
    var loading by remember(section) { mutableStateOf(true) }
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var message by remember { mutableStateOf<String?>(null) }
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

    suspend fun reload() {
        loading = true
        error = null
        try {
            data = when (section) {
                "Today", "Appointments" -> api.dashboard()
                "Team" -> api.team()
                "Schedule" -> api.schedule()
                "Shop" -> api.shop()
                "Services", "ServiceNew" -> api.dashboard()
                "Lunch" -> api.schedule(selectedDate = lunchDate.ifBlank { null })
                "News" -> api.dashboard()
                "History" -> api.history()
                "Notifications" -> sharedApi.notifications()
                "EditProfile" -> api.profile()
                "Password" -> null
                else -> api.dashboard()
            }
            if (section == "EditProfile") {
                val user = (data as? Map<*, *>)?.get("user") as? Map<*, *>
                name = user?.get("name")?.toString().orEmpty()
                email = user?.get("email")?.toString().orEmpty()
                phone = user?.get("phone")?.toString().orEmpty()
                specialty = user?.get("specialty")?.toString().orEmpty()
                bio = user?.get("bio")?.toString().orEmpty()
            }
        } catch (exception: Exception) {
            error = exception.message ?: "No se pudo cargar la información."
        } finally {
            loading = false
        }
    }

    fun perform(logOutAfter: Boolean = false, action: suspend () -> Any?) {
        scope.launch {
            busy = true
            error = null
            message = null
            try {
                val result = action()
                message = (result as? Map<*, *>)?.get("message")?.toString() ?: "Operación completada."
                if (logOutAfter) onPasswordChanged() else reload()
            } catch (exception: Exception) {
                error = exception.message ?: "No se pudo completar la operación."
            } finally {
                busy = false
            }
        }
    }

    LaunchedEffect(section) { reload() }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (loading) LinearProgressIndicator(Modifier.fillMaxWidth())
        error?.let { Text(it, color = BladeError, fontSize = 13.sp) }
        message?.let { Text(it, color = BladeSuccess, fontSize = 13.sp) }

        when (section) {
            "Today", "Appointments" -> {
                val dashboard = data as? Map<*, *>
                Text(
                    "Hola, $barberName · ${dashboard?.get("appointments_today_count") ?: 0} citas hoy",
                    color = BladeTextPrimary,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
                val rows = dashboard?.get("appointments_today").asMapList()
                if (rows.isEmpty()) Text("No hay citas para hoy.", color = BladeTextSecondary)
                rows.forEach { appointment ->
                    val id = appointment["appointment_id"].asInt() ?: return@forEach
                    val status = appointment["status"]?.toString()
                    BarberCard {
                        Text(
                            "${appointment["appointment_time"] ?: ""} · ${status ?: ""}",
                            color = BladeTextPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            (appointment["client"] as? Map<*, *>)?.get("name")?.toString() ?: "Cliente",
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
                                        onClick = { perform { api.updateAppointmentStatus(id, mapOf("status" to "confirmed")) } },
                                        modifier = Modifier.weight(1f)
                                    ) { Text("Confirmar") }
                                }
                                if (status == "confirmed" || status == "rescheduled") {
                                    Button(
                                        enabled = !busy,
                                        onClick = { perform { api.completeAppointment(id, mapOf("payment_method" to "Cash")) } },
                                        modifier = Modifier.weight(1f)
                                    ) { Text("Completar") }
                                }
                                OutlinedButton(
                                    enabled = !busy,
                                    onClick = { perform { api.cancelAppointment(id) } },
                                    modifier = Modifier.weight(1f)
                                ) { Text("Cancelar") }
                            }
                            OutlinedButton(
                                onClick = {
                                    rescheduleId = id
                                    rescheduleDateTime = "${appointment["appointment_date"]}T${appointment["appointment_time"]}"
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) { Text("Solicitar cambio de horario") }
                        }
                    }
                }
                rescheduleId?.let { id ->
                    BarberCard {
                        BarberField("Nueva fecha y hora (AAAA-MM-DDTHH:MM)", rescheduleDateTime) { rescheduleDateTime = it }
                        BarberField("Motivo", rescheduleReason) { rescheduleReason = it }
                        Button(
                            enabled = !busy,
                            onClick = {
                                if (rescheduleDateTime.isBlank() || rescheduleReason.isBlank()) {
                                    error = "Indica fecha, hora y motivo."
                                } else perform {
                                    val result = api.rescheduleAppointment(
                                        id,
                                        mapOf("new_time" to rescheduleDateTime, "reschedule_reason" to rescheduleReason)
                                    )
                                    rescheduleId = null
                                    rescheduleReason = ""
                                    result
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) { Text("Enviar solicitud") }
                    }
                }
            }
            "Team" -> {
                Text("Equipo de barberos", color = BladeTextPrimary, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                (data as? Map<*, *>)?.get("barbers").asMapList().forEach { barber ->
                    BarberCard {
                        Text(barber["name"]?.toString().orEmpty(), color = BladeTextPrimary, fontWeight = FontWeight.Bold)
                        Text(barber["specialty"]?.toString() ?: "Sin especialidad", color = BladeTextSecondary)
                        Text("Citas completadas: ${barber["completed_appointments"] ?: 0}", color = BladeTextSecondary)
                    }
                }
            }
            "Schedule" -> {
                val schedule = data as? Map<*, *>
                Text("Horario semanal", color = BladeTextPrimary, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                schedule?.get("weekly_schedule").asMapList().forEach { row ->
                    BarberCard {
                        Text("Día ${row["weekday"]}: ${row["start_time"]} – ${row["end_time"]}", color = BladeTextPrimary)
                    }
                }
                (schedule?.get("appointments_for_day")).asMapList().forEach { AppointmentSummary(it) }
            }
            "Shop" -> {
                val shop = data as? Map<*, *>
                BarberCard {
                    Text(shop?.get("business_name")?.toString() ?: "Barbería", color = BladeTextPrimary, fontWeight = FontWeight.Bold)
                    Text("Horario: ${shop?.get("opening_time") ?: "—"} – ${shop?.get("closing_time") ?: "—"}", color = BladeTextSecondary)
                    Text(if (shop?.get("is_open") == true) "Abierta" else "Cerrada", color = BladeTextPrimary)
                    Text("El horario y estado de la barbería los administra el administrador.", color = BladeTextSecondary)
                }
            }
            "Services", "ServiceNew" -> {
                val services = (data as? Map<*, *>)?.get("services").asMapList()
                Text("Servicios", color = BladeTextPrimary, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                services.forEach { service ->
                    BarberCard {
                        Text(service["name"]?.toString().orEmpty(), color = BladeTextPrimary, fontWeight = FontWeight.Bold)
                        Text("${service["price"] ?: "—"} · ${service["duration_minutes"] ?: "—"} min", color = BladeTextSecondary)
                        service["description"]?.toString()?.takeIf(String::isNotBlank)?.let {
                            Text(it, color = BladeTextSecondary)
                        }
                    }
                }
                if (section == "ServiceNew") BarberCard {
                    BarberField("Nombre", serviceName) { serviceName = it }
                    BarberField("Descripción", serviceDescription) { serviceDescription = it }
                    BarberField("Precio", servicePrice) { servicePrice = it }
                    BarberField("Duración en minutos", serviceDuration) { serviceDuration = it }
                    Button(
                        enabled = !busy,
                        onClick = {
                            val price = servicePrice.toDoubleOrNull()
                            val duration = serviceDuration.toIntOrNull()
                            if (serviceName.isBlank() || price == null || duration == null || duration < 1) {
                                error = "Completa un nombre, precio y duración válidos."
                            } else perform(logOutAfter = true) {
                                api.createService(
                                    mapOf(
                                        "name" to serviceName,
                                        "description" to serviceDescription.ifBlank { null },
                                        "price" to price,
                                        "duration_minutes" to duration
                                    )
                                )
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Crear servicio") }
                }
            }
            "Lunch" -> {
                val schedule = data as? Map<*, *>
                val lunch = schedule?.get("today_lunch_block") as? Map<*, *>
                BarberCard {
                    Text("Descanso", color = BladeTextPrimary, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    if (lunch != null) Text("Registrado: ${lunch["start_time"]} – ${lunch["end_time"]}", color = BladeTextSecondary)
                    BarberField("Fecha (AAAA-MM-DD)", lunchDate) { lunchDate = it }
                    BarberField("Hora de inicio (12:00 o 13:00)", lunchTime) { lunchTime = it }
                    Button(
                        enabled = !busy,
                        onClick = {
                            if (lunchDate.isBlank() || lunchTime !in setOf("12:00", "13:00")) {
                                error = "Indica una fecha y una hora de inicio válida."
                            } else perform {
                                api.createLunchBlock(mapOf("date" to lunchDate, "start_time" to lunchTime))
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Registrar descanso") }
                }
            }
            "News" -> {
                val notices = (data as? Map<*, *>)?.get("availability_notices").asMapList()
                Text("Avisos de disponibilidad", color = BladeTextPrimary, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                notices.forEach { notice ->
                    BarberCard {
                        Text("${notice["type"] ?: "Aviso"} · ${notice["status"] ?: ""}", color = BladeTextPrimary)
                        Text(notice["reason"]?.toString().orEmpty(), color = BladeTextSecondary)
                    }
                }
                BarberCard {
                    BarberField("Fecha (AAAA-MM-DD)", noticeDate) { noticeDate = it }
                    BarberField("Tipo (no_show, advance_cancellation, other)", noticeType) { noticeType = it }
                    BarberField("Motivo", noticeReason) { noticeReason = it }
                    BarberField("Hora afectada (opcional, HH:MM)", affectedTime) { affectedTime = it }
                    Button(
                        enabled = !busy,
                        onClick = {
                            if (noticeDate.isBlank() || noticeReason.isBlank() ||
                                noticeType !in setOf("no_show", "advance_cancellation", "other")
                            ) {
                                error = "Completa fecha, motivo y un tipo de aviso válido."
                            } else {
                                val body = mutableMapOf("date" to noticeDate, "type" to noticeType, "reason" to noticeReason)
                                if (affectedTime.isNotBlank()) body["affected_time"] = affectedTime
                                perform { api.createAvailabilityNotice(body) }
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Enviar aviso") }
                }
            }
            "History" -> {
                val history = data as? Map<*, *>
                val stats = history?.get("stats") as? Map<*, *>
                val completedAppointments =
                    (stats?.get("appointment_count") as? Number)?.toInt() ?: 0
                val totalRevenue = stats?.get("total_revenue") ?: "—"
                BarberCard {
                    Text("Historial de servicios", color = BladeTextPrimary, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Text("Citas completadas: $completedAppointments", color = BladeTextSecondary)
                    Text("Ingresos: $totalRevenue", color = BladeTextSecondary)
                }
                history?.get("data").asMapList().forEach { AppointmentSummary(it) }
            }
            "Notifications" -> {
                val notifications = (data as? Map<*, *>)?.get("notifications").asMapList()
                Button(
                    enabled = !busy,
                    onClick = { perform { sharedApi.markAllNotificationsRead() } },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Marcar todas como leídas") }
                notifications.forEach { row ->
                    BarberCard {
                        Text(row["message"]?.toString().orEmpty(), color = BladeTextPrimary)
                        Text(if (row["read"] == true) "Leída" else "Sin leer", color = BladeTextSecondary)
                        val id = row["id"].asInt()
                        if (id != null && row["read"] != true) {
                            OutlinedButton(
                                enabled = !busy,
                                onClick = { perform { sharedApi.markNotificationRead(id) } }
                            ) { Text("Marcar leída") }
                        }
                    }
                }
            }
            "EditProfile" -> BarberCard {
                Text("Editar perfil", color = BladeTextPrimary, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                BarberField("Nombre", name) { name = it }
                BarberField("Correo", email) { email = it }
                BarberField("Teléfono", phone) { phone = it }
                BarberField("Especialidad", specialty) { specialty = it }
                BarberField("Descripción", bio) { bio = it }
                Button(
                    enabled = !busy,
                    onClick = {
                        perform {
                            api.updateProfile(
                                mapOf(
                                    "name" to name,
                                    "email" to email,
                                    "phone" to phone,
                                    "specialty" to specialty,
                                    "bio" to bio
                                )
                            )
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Guardar perfil") }
            }
            "Password" -> BarberCard {
                Text("Cambiar contraseña", color = BladeTextPrimary, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                BarberField("Contraseña actual", currentPassword) { currentPassword = it }
                BarberField("Nueva contraseña", newPassword) { newPassword = it }
                BarberField("Confirmar contraseña", confirmation) { confirmation = it }
                Button(
                    enabled = !busy,
                    onClick = {
                        if (newPassword.length < 8 || newPassword != confirmation) {
                            error = "La contraseña debe tener 8 caracteres y coincidir con la confirmación."
                        } else perform {
                            api.updatePassword(
                                mapOf(
                                    "current_password" to currentPassword,
                                    "password" to newPassword,
                                    "password_confirmation" to confirmation
                                )
                            )
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Actualizar contraseña") }
            }
        }
    }
}

@Composable
private fun BarberField(label: String, value: String, onChange: (String) -> Unit) {
    val isPassword = label.contains("contraseña", ignoreCase = true)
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
        Text("Estado: ${appointment["status"] ?: "—"}", color = BladeTextSecondary)
        Text((appointment["client"] as? Map<*, *>)?.get("name")?.toString() ?: "Cliente", color = BladeTextSecondary)
    }
}

private fun Any?.asMapList(): List<Map<*, *>> =
    (this as? List<*>)?.filterIsInstance<Map<*, *>>().orEmpty()

private fun Any?.asInt(): Int? = (this as? Number)?.toInt()
