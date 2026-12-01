package com.example.bladebarber.features.admin.presentation.views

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
import androidx.compose.material3.Button
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.bladebarber.core.theme.BladeGold
import com.example.bladebarber.core.theme.BladeSuccess
import com.example.bladebarber.core.theme.BladeTextPrimary
import com.example.bladebarber.core.theme.BladeTextSecondary
import com.example.bladebarber.features.admin.data.datasources.remote.AdminApi
import com.example.bladebarber.features.admin.data.datasources.remote.CreateBarberRequest
import com.example.bladebarber.features.admin.data.datasources.remote.CreateBarberResponse
import com.example.bladebarber.features.shared.data.datasources.remote.SharedApi
import com.example.bladebarber.features.shared.data.datasources.remote.createPostImagePart
import com.example.bladebarber.features.shared.presentation.views.PostImage
import com.example.bladebarber.features.shared.presentation.views.PostImagePicker
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody

@Composable
fun AdminWorkflowPanel(
    section: String,
    adminApi: AdminApi?,
    sharedApi: SharedApi?,
    onNavigate: (AdminSection) -> Unit,
    onPasswordChanged: () -> Unit
) {
    if (adminApi == null || sharedApi == null) {
        Text("La vista previa no tiene conexión con el servidor.", color = BladeTextSecondary)
        return
    }

    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    var data by remember(section) { mutableStateOf<Any?>(null) }
    var loading by remember(section) { mutableStateOf(true) }
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var message by remember { mutableStateOf<String?>(null) }
    var name by remember { mutableStateOf("") }
    var username by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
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
    var visitsThreshold by remember { mutableStateOf("10") }
    var benefitDescription by remember { mutableStateOf("") }
    var percentage by remember { mutableStateOf("10") }
    var effectiveFrom by remember { mutableStateOf("") }
    var effectiveUntil by remember { mutableStateOf("") }
    var serviceId by remember { mutableStateOf("") }
    var savedSchedules by remember { mutableStateOf<List<Map<*, *>>>(emptyList()) }
    var editingPromotionId by remember { mutableStateOf<Int?>(null) }
    var inventoryItemId by remember { mutableStateOf<Int?>(null) }
    var stockAmount by remember { mutableStateOf("") }
    var stockReason by remember { mutableStateOf("") }
    var adjustedQuantity by remember { mutableStateOf("") }
    var movementRows by remember { mutableStateOf<List<Map<String, Any?>>>(emptyList()) }
    var expenseId by remember { mutableStateOf<Int?>(null) }
    var itemName by remember { mutableStateOf("") }
    var itemUnit by remember { mutableStateOf("") }
    var quantity by remember { mutableStateOf("") }
    var minimumQuantity by remember { mutableStateOf("") }
    var expenseCategory by remember { mutableStateOf("") }
    var expenseDescription by remember { mutableStateOf("") }
    var expenseAmount by remember { mutableStateOf("") }
    var expenseDate by remember { mutableStateOf("") }
    var postContent by remember { mutableStateOf("") }
    var selectedPostImage by remember { mutableStateOf<Uri?>(null) }

    error?.let { message ->
        AlertDialog(
            onDismissRequest = { error = null },
            title = { Text("No se pudo completar") },
            text = { Text(message) },
            confirmButton = {
                TextButton(onClick = { error = null }) { Text("Entendido") }
            }
        )
    }

    suspend fun reload() {
        loading = true
        error = null
        try {
            data = when (section) {
                "ProfileView", "ProfileEdit" -> adminApi.profile()
                "PostsWall" -> sharedApi.posts()
                "NovedadesAdmin" -> adminApi.availabilityNotices()
                "FilaConfig" -> adminApi.queueConfiguration()
                "HistorialBarberos" -> adminApi.barberHistory()
                "FidelidadConfig" -> adminApi.loyalty()
                "Notificaciones" -> sharedApi.notifications()
                "Comisiones" -> mapOf(
                    "commissions" to adminApi.commissions(),
                    "configurations" to adminApi.commissionConfigurations()
                )
                "Reportes" -> adminApi.reports()
                "Ingresos" -> adminApi.income()
                "InventarioEgresos" -> mapOf(
                    "inventory" to adminApi.inventory(),
                    "expenses" to adminApi.expenses()
                )
                else -> adminApi.dashboard()
            }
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
        } catch (exception: CancellationException) {
            throw exception
        } catch (exception: Exception) {
            error = exception.message ?: "No se pudo cargar la información."
        } finally {
            loading = false
        }
    }

    fun perform(
        logOutAfter: Boolean = false,
        onSuccess: () -> Unit = {},
        action: suspend () -> Any?
    ) {
        scope.launch {
            busy = true
            error = null
            message = null
            try {
                val result = action()
                message = when (result) {
                    is CreateBarberResponse -> result.message
                    is Map<*, *> -> result["message"]?.toString()
                    else -> null
                } ?: "Operación completada."
                onSuccess()
                if (logOutAfter) onPasswordChanged() else reload()
            } catch (exception: CancellationException) {
                throw exception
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
        message?.let { Text(it, color = BladeSuccess, fontSize = 13.sp) }

        when (section) {
            "Welcome" -> {
                val dashboard = data as? Map<*, *>
                Text("Panel de administración", color = BladeTextPrimary, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                Text("Barberos: ${dashboard?.get("barbers").asRows().size}", color = BladeTextPrimary)
                Text("Servicios: ${dashboard?.get("services").asRows().size}", color = BladeTextPrimary)
                Text("Citas de la semana: ${dashboard?.get("appointments_by_week").asRows().size}", color = BladeTextPrimary)
                Text("Avisos pendientes: ${dashboard?.get("pending_notices") ?: 0}", color = BladeTextPrimary)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = { onNavigate(AdminSection.BarbersList) }, modifier = Modifier.weight(1f)) { Text("Barberos") }
                    Button(onClick = { onNavigate(AdminSection.ServicesList) }, modifier = Modifier.weight(1f)) { Text("Servicios") }
                }
                Button(onClick = { onNavigate(AdminSection.Agenda) }, modifier = Modifier.fillMaxWidth()) { Text("Ver agenda") }
            }
            "ProfileView" -> {
                val user = (data as? Map<*, *>)?.get("user") as? Map<*, *>
                AdminCard("Mi perfil") {
                    AdminData(user ?: emptyMap<String, Any?>())
                    Button(onClick = { onNavigate(AdminSection.ProfileEdit) }, modifier = Modifier.fillMaxWidth()) {
                        Text("Editar perfil")
                    }
                }
            }
            "ProfileEdit" -> AdminCard("Editar perfil") {
                AdminField("Nombre", name) { name = it }
                AdminField("Usuario", username) { username = it }
                AdminField("Correo", email) { email = it }
                AdminField("Teléfono", phone) { phone = it }
                Button(
                    enabled = !busy,
                    onClick = {
                        perform(onSuccess = { onNavigate(AdminSection.ProfileView) }) {
                            adminApi.updateProfile(
                                mapOf("name" to name, "username" to username, "email" to email, "phone" to phone)
                            )
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Guardar perfil") }
            }
            "ChangePass" -> AdminCard("Cambiar contraseña") {
                AdminField("Contraseña actual", currentPassword) { currentPassword = it }
                AdminField("Nueva contraseña", newPassword) { newPassword = it }
                AdminField("Confirmar contraseña", confirmation) { confirmation = it }
                Button(
                    enabled = !busy,
                    onClick = {
                        if (newPassword.length < 8 || newPassword != confirmation) {
                            error = "La contraseña debe tener 8 caracteres y coincidir con la confirmación."
                        } else perform(logOutAfter = true) {
                            adminApi.updatePassword(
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
            "PostsWall" -> {
                Text("Publicaciones", color = BladeTextPrimary, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Button(onClick = { onNavigate(AdminSection.PostCreate) }, modifier = Modifier.fillMaxWidth()) { Text("Nueva publicación") }
                (data as? List<*>)?.filterIsInstance<Map<*, *>>().orEmpty().forEach { post ->
                    val id = post["post_id"].asInt()
                    AdminCard(post["date"]?.toString() ?: "Publicación") {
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
                            ) { Text("Editar") }
                            OutlinedButton(
                                enabled = !busy,
                                onClick = { perform { sharedApi.deletePost(id) } },
                                modifier = Modifier.weight(1f)
                            ) { Text("Eliminar") }
                        }
                    }
                }
            }
            "PostCreate" -> AdminCard("Crear publicación") {
                AdminField("Contenido", postContent) { postContent = it }
                PostImagePicker(selectedPostImage) { selectedPostImage = it }
                Button(
                    enabled = !busy && postContent.isNotBlank(),
                    onClick = {
                        perform(onSuccess = {
                            editingPostId = null
                            postContent = ""
                            selectedPostImage = null
                            onNavigate(AdminSection.PostsWall)
                        }) {
                            val body = postContent.toRequestBody("text/plain".toMediaType())
                            val image = selectedPostImage?.let(context::createPostImagePart)
                            val id = editingPostId
                            if (id == null) sharedApi.createPost(body, image)
                            else sharedApi.updatePost(id, body, image)
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) { Text(if (editingPostId == null) "Publicar" else "Guardar cambios") }
            }
            "BarbersList", "BarberRegister" -> {
                val dashboard = data as? Map<*, *>
                val barbers = dashboard?.get("barbers").asRows()
                if (section == "BarbersList") {
                    Text("Barberos", color = BladeTextPrimary, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    barbers.forEach { barber ->
                        val id = barber["barber_id"].asInt()
                        val user = barber["username"] as? Map<*, *>
                        AdminCard(user?.get("name")?.toString() ?: "Barbero") {
                            Text("ID: $id · ${user?.get("email") ?: ""}", color = BladeTextSecondary)
                            if (id != null) OutlinedButton(
                                enabled = !busy,
                                onClick = { perform { adminApi.toggleBarber(id) } },
                                modifier = Modifier.fillMaxWidth()
                            ) { Text("Cambiar estado") }
                        }
                    }
                    Button(onClick = { onNavigate(AdminSection.BarberRegister) }, modifier = Modifier.fillMaxWidth()) {
                        Text("Registrar barbero")
                    }
                } else AdminCard("Registrar barbero") {
                    AdminField("Nombre", name) { name = it }
                    AdminField("Usuario", username) { username = it }
                    AdminField("Correo", email) { email = it }
                    AdminField("Teléfono", phone) { phone = it }
                    AdminField("Contraseña temporal (mínimo 8 caracteres)", password) { password = it }
                    Button(
                        enabled = !busy,
                        onClick = {
                            if (name.isBlank() || username.isBlank() || email.isBlank() || password.length < 8) {
                                error = "Completa los datos; la contraseña requiere al menos 8 caracteres."
                            } else perform {
                                adminApi.createBarber(
                                    CreateBarberRequest(
                                        name = name.trim(),
                                        username = username.trim(),
                                        email = email.trim(),
                                        phone = phone.trim().ifEmpty { null },
                                        password = password
                                    )
                                )
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Crear barbero") }
                }
            }
            "NovedadesAdmin" -> (data as? List<*>)?.filterIsInstance<Map<*, *>>().orEmpty().forEach { row ->
                val id = row["id"].asInt()
                AdminCard("${row["type"] ?: "Aviso"} · ${row["status"] ?: ""}") {
                    Text("${row["barber"]?.let { (it as? Map<*, *>)?.get("name") } ?: "Barbero"} · ${row["date"] ?: ""}", color = BladeTextSecondary)
                    Text(row["reason"]?.toString().orEmpty(), color = BladeTextPrimary)
                    if (id != null && row["status"] == "pending") Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = { perform { adminApi.respondAvailabilityNotice(id, mapOf("decision" to "approved")) } }, modifier = Modifier.weight(1f)) {
                            Text("Aprobar")
                        }
                        OutlinedButton(onClick = { perform { adminApi.respondAvailabilityNotice(id, mapOf("decision" to "rejected")) } }, modifier = Modifier.weight(1f)) {
                            Text("Rechazar")
                        }
                    }
                }
            }
            "Agenda" -> {
                val rows = (data as? Map<*, *>)?.get("appointments_by_week").asRows()
                Text("Agenda semanal", color = BladeTextPrimary, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                if (rows.isEmpty()) Text("No hay citas registradas esta semana.", color = BladeTextSecondary)
                rows.forEach { AdminCard("${it["appointment_date"] ?: ""} · ${it["appointment_time"] ?: ""}") {
                    Text("Estado: ${it["status"] ?: ""}", color = BladeTextSecondary)
                    Text("Cliente: ${(it["client"] as? Map<*, *>)?.get("name") ?: "—"}", color = BladeTextPrimary)
                    Text("Barbero: ${(it["barber"] as? Map<*, *>)?.get("name") ?: "—"}", color = BladeTextPrimary)
                    Text("Servicios: ${it["services"].asRows().joinToString { service -> service["name"].toString() }}", color = BladeTextSecondary)
                } }
            }
            "Schedule" -> {
                val scheduleData = data as? Map<*, *>
                val barbers = scheduleData?.get("barbers").asRows()
                val schedules = savedSchedules
                val selectedBarberName = barbers.firstOrNull {
                    it["barber_id"].asInt() == barberId.toIntOrNull()
                }?.let { (it["username"] as? Map<*, *>)?.get("name")?.toString() }
                AdminCard("Asignar horario semanal") {
                    Box {
                        OutlinedButton(
                            enabled = !busy && barbers.isNotEmpty(),
                            onClick = { barberMenuExpanded = true },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(selectedBarberName ?: "Selecciona un barbero")
                        }
                        DropdownMenu(
                            expanded = barberMenuExpanded,
                            onDismissRequest = { barberMenuExpanded = false }
                        ) {
                            barbers.forEach { barber ->
                                val id = barber["barber_id"].asInt() ?: return@forEach
                                val name = (barber["username"] as? Map<*, *>)?.get("name")
                                    ?.toString() ?: "Barbero $id"
                                DropdownMenuItem(
                                    text = { Text(name) },
                                    onClick = {
                                        barberMenuExpanded = false
                                        barberId = id.toString()
                                        savedSchedules = emptyList()
                                        scope.launch {
                                            try {
                                                savedSchedules = adminApi.schedules(id)
                                                    .get("schedules")
                                                    .asRows()
                                                error = null
                                            } catch (exception: CancellationException) {
                                                throw exception
                                            } catch (exception: Exception) {
                                                error = exception.message
                                                    ?: "No se pudo consultar el horario."
                                            }
                                        }
                                    }
                                )
                            }
                        }
                    }
                    if (barbers.isEmpty()) {
                        Text("No hay barberos para asignar horarios.", color = BladeTextSecondary)
                    }
                    AdminField("Día a modificar (monday…sunday)", weekday) { weekday = it }
                    AdminField("Hora de apertura", openTime) { openTime = it }
                    AdminField("Hora de cierre", closeTime) { closeTime = it }
                    Text(
                        "Horario actual: ${schedules.joinToString { "${it["weekday"]} ${it["start_time"]}-${it["end_time"]}" }.ifBlank { "Sin horarios" }}",
                        color = BladeTextSecondary
                    )
                    Button(
                        enabled = !busy && barberId.toIntOrNull() != null,
                        onClick = {
                            val id = barberId.toIntOrNull()
                            if (id == null || weekday !in setOf("monday", "tuesday", "wednesday", "thursday", "friday", "saturday", "sunday")) {
                                error = "Selecciona un barbero y un día de la semana válidos."
                            } else perform {
                                val allSchedules = schedules.mapNotNull { row ->
                                    val day = scheduleDays.getOrNull((row["weekday"].asInt() ?: 0) - 1)
                                    day?.let {
                                        it to mapOf(
                                            "start_time" to row["start_time"],
                                            "end_time" to row["end_time"]
                                        )
                                    }
                                }.toMap().toMutableMap()
                                allSchedules[weekday] = mapOf("start_time" to openTime, "end_time" to closeTime)
                                adminApi.updateSchedule(
                                    mapOf(
                                        "barber_id" to id,
                                        "schedules" to allSchedules
                                    )
                                )
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Guardar horario de ese día") }
                }
            }
            "Barberia" -> {
                val settings = (data as? Map<*, *>)?.get("settings") as? Map<*, *>
                AdminCard("Estado y horario de la barbería") {
                    Text("Estado actual: ${if (settings?.get("is_open") == true) "Abierta" else "Cerrada"}", color = BladeTextPrimary)
                    AdminField("Nombre del negocio", businessName) { businessName = it }
                    AdminField("Apertura (HH:MM)", openTime) { openTime = it }
                    AdminField("Cierre (HH:MM)", closeTime) { closeTime = it }
                    Button(
                        enabled = !busy,
                        onClick = { perform { adminApi.updateBarbershop(mapOf("business_name" to businessName, "opening_time" to openTime, "closing_time" to closeTime)) } },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Guardar datos y horario") }
                    OutlinedButton(
                        enabled = !busy,
                        onClick = { perform { adminApi.toggleBarbershop() } },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Abrir / cerrar barbería") }
                }
            }
            "ServiceRegister", "ServicesList" -> {
                val services = (data as? Map<*, *>)?.get("services").asRows()
                if (section == "ServicesList") {
                    Text("Servicios", color = BladeTextPrimary, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    services.forEach { row ->
                        val id = row["service_id"].asInt()
                        AdminCard(row["name"]?.toString() ?: "Servicio") {
                            Text("${row["price"] ?: "—"} · ${row["duration_minutes"] ?: "—"} min", color = BladeTextSecondary)
                            if (id != null) OutlinedButton(
                                enabled = !busy,
                                onClick = { perform { adminApi.deleteService(id) } },
                                modifier = Modifier.fillMaxWidth()
                            ) { Text("Eliminar servicio") }
                        }
                    }
                    Button(onClick = { onNavigate(AdminSection.ServiceRegister) }, modifier = Modifier.fillMaxWidth()) { Text("Agregar servicio") }
                } else AdminCard("Crear servicio") {
                    AdminField("Nombre", name) { name = it }
                    AdminField("Descripción", description) { description = it }
                    AdminField("Precio", price) { price = it }
                    AdminField("Duración (minutos)", duration) { duration = it }
                    Button(enabled = !busy, onClick = {
                        val amount = price.toDoubleOrNull()
                        val minutes = duration.toIntOrNull()
                        if (name.isBlank() || amount == null || minutes == null || minutes < 1) error = "Completa nombre, precio y duración válidos."
                        else perform { adminApi.createService(mapOf("name" to name, "description" to description.ifBlank { null }, "price" to amount, "duration_minutes" to minutes)) }
                    }, modifier = Modifier.fillMaxWidth()) { Text("Guardar servicio") }
                }
            }
            "FilaConfig" -> {
                val configuration = (data as? Map<*, *>)?.get("configuration") as? Map<*, *>
                AdminCard("Configuración de fila virtual") {
                    Text(if (configuration == null) "No hay una fila programada." else "Activa: ${configuration["start_date"]} a ${configuration["end_date"]}", color = BladeTextPrimary)
                    AdminField("Inicio ISO (AAAA-MM-DDTHH:MM:SS)", queueStart) { queueStart = it }
                    AdminField("Fin ISO (AAAA-MM-DDTHH:MM:SS)", queueEnd) { queueEnd = it }
                    AdminField("Intervalo en minutos (5-120)", queueInterval) { queueInterval = it }
                    Button(enabled = !busy, onClick = {
                        val interval = queueInterval.toIntOrNull()
                        if (queueStart.isBlank() || queueEnd.isBlank() || interval !in 5..120) error = "Indica fechas ISO válidas e intervalo entre 5 y 120."
                        else perform { adminApi.updateQueueConfiguration(mapOf("start_date" to queueStart, "end_date" to queueEnd, "service_interval_minutes" to interval)) }
                    }, modifier = Modifier.fillMaxWidth()) { Text("Activar / actualizar fila") }
                    OutlinedButton(enabled = !busy, onClick = { perform { adminApi.deactivateQueue() } }, modifier = Modifier.fillMaxWidth()) { Text("Desactivar fila") }
                }
            }
            "Promociones" -> {
                val promotions = (data as? Map<*, *>)?.get("promotions").asRows()
                promotions.forEach { row ->
                    val id = row["promotion_id"].asInt()
                    AdminCard(row["name"]?.toString() ?: "Promoción") {
                        Text(row["description"]?.toString().orEmpty(), color = BladeTextSecondary)
                        Text("${row["start_date"]} – ${row["expiration_date"]} · activa: ${row["active"]}", color = BladeTextSecondary)
                        if (id != null) Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(onClick = {
                                editingPromotionId = id
                                promotionName = row["name"]?.toString().orEmpty()
                                promotionDescription = row["description"]?.toString().orEmpty()
                                promotionTerms = row["terms"]?.toString().orEmpty()
                                startDate = row["start_date"]?.toString().orEmpty()
                                endDate = row["expiration_date"]?.toString().orEmpty()
                            }, modifier = Modifier.weight(1f)) { Text("Editar") }
                            OutlinedButton(onClick = { perform { adminApi.togglePromotion(id) } }, modifier = Modifier.weight(1f)) {
                                Text("Activar / desactivar")
                            }
                        }
                    }
                }
                AdminCard("Crear promoción") {
                    AdminField("Nombre", promotionName) { promotionName = it }
                    AdminField("Descripción", promotionDescription) { promotionDescription = it }
                    AdminField("Términos", promotionTerms) { promotionTerms = it }
                    AdminField("Inicio (AAAA-MM-DD)", startDate) { startDate = it }
                    AdminField("Vencimiento (AAAA-MM-DD)", endDate) { endDate = it }
                    Button(enabled = !busy, onClick = {
                        if (promotionName.isBlank() || promotionDescription.isBlank() || startDate.isBlank() || endDate.isBlank()) error = "Completa nombre, descripción y fechas."
                        else perform(onSuccess = {
                            editingPromotionId = null
                            promotionName = ""
                            promotionDescription = ""
                            promotionTerms = ""
                            startDate = ""
                            endDate = ""
                        }) {
                            val payload = mapOf(
                                "name" to promotionName,
                                "description" to promotionDescription,
                                "terms" to promotionTerms.ifBlank { null },
                                "start_date" to startDate,
                                "expiration_date" to endDate
                            )
                            val id = editingPromotionId
                            if (id == null) adminApi.createPromotion(payload)
                            else adminApi.updatePromotion(id, payload)
                        }
                    }, modifier = Modifier.fillMaxWidth()) {
                        Text(if (editingPromotionId == null) "Guardar promoción" else "Actualizar promoción")
                    }
                }
            }
            "HistorialBarberos" -> AdminRows(data)
            "FidelidadConfig" -> {
                val loyalty = data as? Map<*, *>
                AdminCard("Configuración de fidelidad") {
                    AdminField("Visitas necesarias", visitsThreshold) { visitsThreshold = it }
                    AdminField("Beneficio", benefitDescription) { benefitDescription = it }
                    Button(enabled = !busy, onClick = {
                        val threshold = visitsThreshold.toIntOrNull()
                        if (threshold == null) error = "Indica un número de visitas válido."
                        else perform { adminApi.updateLoyalty(mapOf("visit_threshold" to threshold, "benefit_description" to benefitDescription)) }
                    }, modifier = Modifier.fillMaxWidth()) { Text("Guardar configuración") }
                    AdminField("ID del cliente para canjear", clientId) { clientId = it }
                    OutlinedButton(enabled = !busy, onClick = {
                        val id = clientId.toIntOrNull()
                        if (id == null) error = "Indica un ID de cliente válido."
                        else perform { adminApi.redeemLoyalty(id) }
                    }, modifier = Modifier.fillMaxWidth()) { Text("Canjear beneficio") }
                    AdminRows(loyalty?.get("loyalty_cards"))
                }
            }
            "Notificaciones" -> {
                val rows = (data as? Map<*, *>)?.get("notifications").asRows()
                Button(enabled = !busy, onClick = { perform { sharedApi.markAllNotificationsRead() } }, modifier = Modifier.fillMaxWidth()) {
                    Text("Marcar todas como leídas")
                }
                rows.forEach { row ->
                    val id = row["id"].asInt()
                    AdminCard(row["type"]?.toString() ?: "Notificación") {
                        Text(row["message"]?.toString().orEmpty(), color = BladeTextPrimary)
                        Text(if (row["read"] == true) "Leída" else "Sin leer", color = BladeTextSecondary)
                        if (id != null && row["read"] != true) OutlinedButton(onClick = { perform { sharedApi.markNotificationRead(id) } }) { Text("Marcar leída") }
                    }
                }
            }
            "Comisiones" -> {
                val commissionData = data as? Map<*, *>
                AdminRows(commissionData?.get("commissions"))
                AdminCard("Reglas de comisión") {
                    (commissionData?.get("configurations") as? List<*>)?.filterIsInstance<Map<*, *>>().orEmpty().forEach { config ->
                        val id = config["id"].asInt()
                        Text(
                            "${config["percentage"]}% · ${config["effective_from"]} – ${config["effective_until"] ?: "sin vencimiento"}",
                            color = BladeTextSecondary
                        )
                        if (id != null) OutlinedButton(
                            enabled = !busy,
                            onClick = { perform { adminApi.deleteCommissionConfiguration(id) } },
                            modifier = Modifier.fillMaxWidth()
                        ) { Text("Eliminar regla #$id") }
                    }
                    AdminField("Porcentaje", percentage) { percentage = it }
                    AdminField("Vigente desde (AAAA-MM-DD)", effectiveFrom) { effectiveFrom = it }
                    AdminField("Vigente hasta (opcional)", effectiveUntil) { effectiveUntil = it }
                    AdminField("ID de servicio (opcional)", serviceId) { serviceId = it }
                    Button(enabled = !busy, onClick = {
                        val percent = percentage.toDoubleOrNull()
                        if (percent == null || effectiveFrom.isBlank()) error = "Indica porcentaje y fecha de inicio."
                        else perform {
                            adminApi.createCommissionConfiguration(
                                mapOf(
                                    "percentage" to percent,
                                    "effective_from" to effectiveFrom,
                                    "effective_until" to effectiveUntil.ifBlank { null },
                                    "service_id" to serviceId.toIntOrNull()
                                )
                            )
                        }
                    }, modifier = Modifier.fillMaxWidth()) { Text("Guardar regla") }
                    AdminField("Calcular desde (AAAA-MM-DD)", startDate) { startDate = it }
                    AdminField("Calcular hasta (AAAA-MM-DD)", endDate) { endDate = it }
                    OutlinedButton(onClick = {
                        if (startDate.isBlank() || endDate.isBlank()) error = "Indica el rango de fechas."
                        else perform { adminApi.calculateCommissions(mapOf("start_date" to startDate, "end_date" to endDate)) }
                    }, modifier = Modifier.fillMaxWidth()) { Text("Calcular comisiones") }
                }
            }
            "Reportes" -> AdminRows(data)
            "Ingresos" -> AdminRows(data)
            "InventarioEgresos" -> {
                val bundle = data as? Map<*, *>
                AdminCard("Inventario") {
                    bundle?.get("inventory").asRows().forEach { item ->
                        val id = item["id"].asInt()
                        AdminCard(item["name"]?.toString() ?: "Artículo") {
                            Text(
                                "Stock: ${item["current_quantity"] ?: "—"} ${item["unit"] ?: ""} · mínimo ${item["minimum_quantity"] ?: "—"}",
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
                                }, modifier = Modifier.weight(1f)) { Text("Editar") }
                                OutlinedButton(
                                    enabled = !busy,
                                    onClick = { perform { adminApi.deleteInventory(id) } },
                                    modifier = Modifier.weight(1f)
                                ) { Text("Eliminar") }
                            }
                            if (id != null) OutlinedButton(onClick = {
                                scope.launch {
                                    try {
                                        movementRows = adminApi.inventoryMovements(id)
                                        inventoryItemId = id
                                    } catch (exception: CancellationException) {
                                        throw exception
                                    } catch (exception: Exception) {
                                        error = exception.message ?: "No se pudieron cargar los movimientos."
                                    }
                                }
                            }, modifier = Modifier.fillMaxWidth()) { Text("Ver movimientos") }
                        }
                    }
                    AdminField("Nombre", itemName) { itemName = it }
                    AdminField("Unidad", itemUnit) { itemUnit = it }
                    AdminField("Cantidad inicial", quantity) { quantity = it }
                    AdminField("Cantidad mínima", minimumQuantity) { minimumQuantity = it }
                    AdminField("Descripción", description) { description = it }
                    Button(enabled = !busy, onClick = {
                        val current = quantity.toDoubleOrNull()
                        val min = minimumQuantity.toDoubleOrNull()
                        if (itemName.isBlank() || itemUnit.isBlank() || current == null || min == null) error = "Completa nombre, unidad y cantidades válidas."
                        else perform(onSuccess = {
                            inventoryItemId = null
                            itemName = ""
                            itemUnit = ""
                            quantity = ""
                            minimumQuantity = ""
                            description = ""
                        }) {
                            val id = inventoryItemId
                            if (id == null) {
                                adminApi.createInventory(
                                    mapOf(
                                        "name" to itemName,
                                        "unit" to itemUnit,
                                        "current_quantity" to current,
                                        "minimum_quantity" to min,
                                        "description" to description.ifBlank { null }
                                    )
                                )
                            } else {
                                adminApi.updateInventory(
                                    id,
                                    mapOf(
                                        "name" to itemName,
                                        "unit" to itemUnit,
                                        "minimum_quantity" to min,
                                        "description" to description.ifBlank { null }
                                    )
                                )
                            }
                        }
                    }, modifier = Modifier.fillMaxWidth()) {
                        Text(if (inventoryItemId == null) "Agregar al inventario" else "Guardar cambios del artículo")
                    }
                    if (inventoryItemId != null) {
                        AdminField("Cantidad para entrada/salida", stockAmount) { stockAmount = it }
                        AdminField("Motivo del movimiento", stockReason) { stockReason = it }
                        AdminField("Nuevo stock para ajuste", adjustedQuantity) { adjustedQuantity = it }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(enabled = !busy, onClick = {
                                val amount = stockAmount.toDoubleOrNull()
                                val id = inventoryItemId
                                if (amount == null || amount <= 0 || id == null) error = "Indica una cantidad positiva."
                                else perform { adminApi.stockIn(id, mapOf("quantity" to amount, "reason" to stockReason)) }
                            }, modifier = Modifier.weight(1f)) { Text("Entrada") }
                            OutlinedButton(enabled = !busy, onClick = {
                                val amount = stockAmount.toDoubleOrNull()
                                val id = inventoryItemId
                                if (amount == null || amount <= 0 || id == null) error = "Indica una cantidad positiva."
                                else perform { adminApi.stockOut(id, mapOf("quantity" to amount, "reason" to stockReason)) }
                            }, modifier = Modifier.weight(1f)) { Text("Salida") }
                        }
                        OutlinedButton(enabled = !busy, onClick = {
                            val amount = adjustedQuantity.toDoubleOrNull()
                            val id = inventoryItemId
                            if (amount == null || amount < 0 || id == null) error = "Indica una cantidad válida."
                            else perform { adminApi.adjustStock(id, mapOf("new_quantity" to amount, "reason" to stockReason)) }
                        }, modifier = Modifier.fillMaxWidth()) { Text("Ajustar inventario") }
                        movementRows.forEach { AdminData(it) }
                    }
                }
                AdminCard("Registrar egreso") {
                    AdminField("Categoría", expenseCategory) { expenseCategory = it }
                    AdminField("Descripción", expenseDescription) { expenseDescription = it }
                    AdminField("Monto", expenseAmount) { expenseAmount = it }
                    AdminField("Fecha (AAAA-MM-DD)", expenseDate) { expenseDate = it }
                    Button(enabled = !busy, onClick = {
                        val amount = expenseAmount.toDoubleOrNull()
                        if (expenseCategory.isBlank() || expenseDescription.isBlank() || amount == null || expenseDate.isBlank()) error = "Completa categoría, descripción, monto y fecha."
                        else perform(onSuccess = {
                            expenseId = null
                            expenseCategory = ""
                            expenseDescription = ""
                            expenseAmount = ""
                            expenseDate = ""
                        }) {
                            val payload = mapOf(
                                "category" to expenseCategory,
                                "description" to expenseDescription,
                                "amount" to amount,
                                "date" to expenseDate
                            )
                            val id = expenseId
                            if (id == null) adminApi.createExpense(payload)
                            else adminApi.updateExpense(id, payload)
                        }
                    }, modifier = Modifier.fillMaxWidth()) {
                        Text(if (expenseId == null) "Guardar egreso" else "Actualizar egreso")
                    }
                    Text("Egresos registrados", color = BladeTextPrimary, fontWeight = FontWeight.Bold)
                    bundle?.get("expenses").asRows().forEach { expense ->
                        val id = expense["id"].asInt()
                        AdminCard(expense["description"]?.toString() ?: "Egreso") {
                            Text(
                                "${expense["date"]} · ${expense["amount"]} · ${expense["category"]}",
                                color = BladeTextSecondary
                            )
                            if (id != null) Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(onClick = {
                                    expenseId = id
                                    expenseCategory = expense["category"]?.toString().orEmpty()
                                    expenseDescription = expense["description"]?.toString().orEmpty()
                                    expenseAmount = expense["amount"]?.toString().orEmpty()
                                    expenseDate = expense["date"]?.toString().orEmpty()
                                }, modifier = Modifier.weight(1f)) { Text("Editar") }
                                OutlinedButton(
                                    enabled = !busy,
                                    onClick = { perform { adminApi.deleteExpense(id) } },
                                    modifier = Modifier.weight(1f)
                                ) { Text("Eliminar") }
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
        colors = androidx.compose.material3.CardDefaults.cardColors(containerColor = com.example.bladebarber.core.theme.BladeCardBg)
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(title, color = BladeGold, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            content()
        }
    }
}

@Composable
private fun AdminField(label: String, value: String, onChange: (String) -> Unit) {
    val isPassword = label.contains("contraseña", ignoreCase = true)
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
private fun AdminRows(value: Any?) {
    val rows = value.asRows()
    if (rows.isEmpty()) {
        Text("Sin registros.", color = BladeTextSecondary)
        return
    }
    rows.forEach { row ->
        val title = row["name"]?.toString() ?: row["date"]?.toString() ?: row["appointment_date"]?.toString() ?: "Registro"
        AdminCard(title) { AdminData(row) }
    }
}

@Composable
private fun AdminData(row: Map<*, *>) {
    row.entries.filter { it.key.toString() !in setOf("password_hash", "id") }.forEach { (key, value) ->
        Text("${key.toString().replace('_', ' ')}: ${value ?: "—"}", color = BladeTextSecondary, fontSize = 12.sp)
    }
}

private fun Any?.asRows(): List<Map<*, *>> {
    val direct = this as? List<*>
    if (direct != null) return direct.filterIsInstance<Map<*, *>>()
    val wrapped = this as? Map<*, *>
    return (wrapped?.get("data") as? List<*>)?.filterIsInstance<Map<*, *>>().orEmpty()
}

private fun Any?.asInt(): Int? = (this as? Number)?.toInt()

private val scheduleDays = listOf(
    "monday", "tuesday", "wednesday", "thursday", "friday", "saturday", "sunday"
)
