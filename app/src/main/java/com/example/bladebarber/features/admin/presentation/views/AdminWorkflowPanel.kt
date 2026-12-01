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
import com.example.bladebarber.features.admin.data.datasources.remote.AdminAppointmentDto
import com.example.bladebarber.features.admin.data.datasources.remote.AdminMessageResponse
import com.example.bladebarber.features.admin.data.datasources.remote.AdminPasswordUpdateRequest
import com.example.bladebarber.features.admin.data.datasources.remote.AdminProfileUpdateRequest
import com.example.bladebarber.features.admin.data.datasources.remote.AdminReportsDto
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
import com.example.bladebarber.features.admin.data.datasources.remote.InventoryMovementDto
import com.example.bladebarber.features.admin.data.datasources.remote.InventoryQuantityRequest
import com.example.bladebarber.features.admin.data.datasources.remote.InventoryUpdateRequest
import com.example.bladebarber.features.admin.data.datasources.remote.LoyaltyConfigurationRequest
import com.example.bladebarber.features.admin.data.datasources.remote.PromotionRequest
import com.example.bladebarber.features.admin.data.datasources.remote.QueueConfigurationRequest
import com.example.bladebarber.features.admin.data.datasources.remote.ScheduleHoursRequest
import com.example.bladebarber.features.admin.data.datasources.remote.ScheduleUpdateRequest
import com.example.bladebarber.features.admin.data.datasources.remote.ServiceCreateRequest
import com.example.bladebarber.features.admin.data.datasources.remote.CreateBarberResponse
import com.example.bladebarber.features.shared.data.datasources.remote.SharedApi
import com.example.bladebarber.features.shared.data.datasources.remote.createPostImagePart
import com.example.bladebarber.features.shared.presentation.views.PostImage
import com.example.bladebarber.features.shared.presentation.views.PostImagePicker
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody
import java.text.NumberFormat
import java.text.ParsePosition
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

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
    var savedSchedules by remember { mutableStateOf<List<Map<*, *>>>(emptyList()) }
    var editingPromotionId by remember { mutableStateOf<Int?>(null) }
    var inventoryItemId by remember { mutableStateOf<Int?>(null) }
    var stockAmount by remember { mutableStateOf("") }
    var stockReason by remember { mutableStateOf("") }
    var adjustedQuantity by remember { mutableStateOf("") }
    var movementRows by remember { mutableStateOf<List<InventoryMovementDto>>(emptyList()) }
    var movementItemId by remember { mutableStateOf<Int?>(null) }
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
                "HistorialBarberos" -> adminApi.barberHistory(
                    startDate = historyStartDate.ifBlank { null },
                    endDate = historyEndDate.ifBlank { null }
                )
                "FidelidadConfig" -> adminApi.loyalty()
                "Notificaciones" -> sharedApi.notifications()
                "Comisiones" -> mapOf(
                    "commissions" to adminApi.commissions(
                        startDate = commissionStartDate.ifBlank { null },
                        endDate = commissionEndDate.ifBlank { null }
                    ),
                    "configurations" to adminApi.commissionConfigurations()
                )
                "Reportes" -> adminApi.reports(reportStartDate, reportEndDate)
                "Ingresos" -> adminApi.income(
                    startDate = incomeStartDate.ifBlank { null },
                    endDate = incomeEndDate.ifBlank { null }
                )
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
            if (section == "FilaConfig") {
                val configuration = (data as? Map<*, *>)?.get("configuration") as? Map<*, *>
                queueStart = configuration?.get("start_date")?.toString().orEmpty()
                queueEnd = configuration?.get("end_date")?.toString().orEmpty()
                queueInterval = configuration?.get("service_interval_minutes")?.toString() ?: "30"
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
                    is AdminMessageResponse -> result.message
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
                                AdminProfileUpdateRequest(
                                    name = name.trim(),
                                    username = username.trim(),
                                    email = email.trim(),
                                    phone = phone.trim()
                                )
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
                                AdminPasswordUpdateRequest(
                                    currentPassword = currentPassword,
                                    password = newPassword,
                                    passwordConfirmation = confirmation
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
                        Button(onClick = { perform { adminApi.respondAvailabilityNotice(id, AvailabilityNoticeDecisionRequest("approved")) } }, modifier = Modifier.weight(1f)) {
                            Text("Aprobar")
                        }
                        OutlinedButton(onClick = { perform { adminApi.respondAvailabilityNotice(id, AvailabilityNoticeDecisionRequest("rejected")) } }, modifier = Modifier.weight(1f)) {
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
                    AdminWeekdayField("Día a modificar", weekday) { weekday = it }
                    AdminField("Hora de apertura", openTime) { openTime = it }
                    AdminField("Hora de cierre", closeTime) { closeTime = it }
                    Text(
                        "Horario actual: ${schedules.joinToString {
                            "${scheduleDayLabel(scheduleDays.getOrNull((it["weekday"].asInt() ?: 0) - 1).orEmpty())} " +
                                "${it["start_time"]}-${it["end_time"]}"
                        }.ifBlank { "Sin horarios" }}",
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
                                adminApi.updateSchedule(
                                    ScheduleUpdateRequest(id, allSchedules)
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
                        onClick = {
                            perform {
                                adminApi.updateBarbershop(
                                    BarbershopUpdateRequest(businessName.trim(), openTime, closeTime)
                                )
                            }
                        },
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
                        else perform {
                            adminApi.createService(
                                ServiceCreateRequest(
                                    name = name.trim(),
                                    description = description.trim().ifEmpty { null },
                                    price = amount,
                                    durationMinutes = minutes
                                )
                            )
                        }
                    }, modifier = Modifier.fillMaxWidth()) { Text("Guardar servicio") }
                }
            }
            "FilaConfig" -> {
                val configuration = (data as? Map<*, *>)?.get("configuration") as? Map<*, *>
                AdminCard("Configuración de fila virtual") {
                    Text(
                        if (configuration == null) "No hay una fila programada."
                        else "Vigencia: ${formatDateTime(queueStart)} – ${formatDateTime(queueEnd)}",
                        color = BladeTextPrimary
                    )
                    AdminDateTimeField("Inicio de la fila", queueStart) { queueStart = it }
                    AdminDateTimeField("Fin de la fila", queueEnd) { queueEnd = it }
                    AdminField("Tiempo estimado por turno (minutos)", queueInterval) { queueInterval = it }
                    Button(enabled = !busy, onClick = {
                        val interval = queueInterval.toIntOrNull()
                        val startMillis = parseDateTimeMillis(queueStart)
                        val endMillis = parseDateTimeMillis(queueEnd)
                        if (
                            startMillis == null ||
                            endMillis == null ||
                            endMillis <= startMillis ||
                            interval !in 5..120
                        ) error = "Selecciona un inicio y fin válidos, y un intervalo entre 5 y 120 minutos."
                        else perform {
                            adminApi.updateQueueConfiguration(
                                QueueConfigurationRequest(queueStart, queueEnd, interval ?: 30)
                            )
                        }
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
                        Text(
                            "${formatDate(row["start_date"]?.toString())} – ${formatDate(row["expiration_date"]?.toString())} · ${if (row["active"] == true) "Activa" else "Inactiva"}",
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
                            }, modifier = Modifier.weight(1f)) { Text("Editar") }
                            OutlinedButton(onClick = { perform { adminApi.togglePromotion(id) } }, modifier = Modifier.weight(1f)) {
                                Text("Activar / desactivar")
                            }
                        }
                    }
                }
                AdminCard(if (editingPromotionId == null) "Crear promoción" else "Editar promoción") {
                    AdminField("Nombre", promotionName) { promotionName = it }
                    AdminField("Descripción", promotionDescription) { promotionDescription = it }
                    AdminField("Términos", promotionTerms) { promotionTerms = it }
                    AdminDatePickerField("Fecha de inicio", startDate) { startDate = it }
                    AdminDatePickerField("Fecha de vencimiento", endDate) { endDate = it }
                    Button(enabled = !busy, onClick = {
                        if (
                            promotionName.isBlank() || promotionDescription.isBlank() ||
                            parseDateMillis(startDate) == null || parseDateMillis(endDate) == null ||
                            endDate < startDate
                        ) error = "Completa nombre y descripción, y revisa que las fechas sean válidas."
                        else perform(onSuccess = {
                            editingPromotionId = null
                            promotionName = ""
                            promotionDescription = ""
                            promotionTerms = ""
                            startDate = ""
                            endDate = ""
                        }) {
                            val payload = PromotionRequest(
                                name = promotionName.trim(),
                                description = promotionDescription.trim(),
                                terms = promotionTerms.trim().ifEmpty { null },
                                startDate = startDate,
                                expirationDate = endDate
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
            "HistorialBarberos" -> {
                val history = data as? BarberHistoryDto
                AdminCard("Filtrar historial") {
                    AdminDatePickerField("Desde", historyStartDate) { historyStartDate = it }
                    AdminDatePickerField("Hasta", historyEndDate) { historyEndDate = it }
                    Button(
                        enabled = !busy,
                        onClick = {
                            if (historyStartDate > historyEndDate) error = "La fecha inicial debe ser anterior a la fecha final."
                            else perform {
                                adminApi.barberHistory(
                                    startDate = historyStartDate,
                                    endDate = historyEndDate
                                )
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Buscar citas completadas") }
                }
                Text(
                    "${history?.total ?: 0} citas completadas",
                    color = BladeTextPrimary,
                    fontWeight = FontWeight.SemiBold
                )
                history?.data.orEmpty().forEach { appointment ->
                    AdminAppointmentCard(appointment)
                }
                if (!loading && history?.data.isNullOrEmpty()) {
                    Text("No hay citas completadas en este rango.", color = BladeTextSecondary)
                }
            }
            "FidelidadConfig" -> {
                val loyalty = data as? Map<*, *>
                AdminCard("Configuración de fidelidad") {
                    AdminField("Visitas necesarias", visitsThreshold) { visitsThreshold = it }
                    AdminField("Beneficio", benefitDescription) { benefitDescription = it }
                    Button(enabled = !busy, onClick = {
                        val threshold = visitsThreshold.toIntOrNull()
                        if (threshold == null) error = "Indica un número de visitas válido."
                        else perform {
                            adminApi.updateLoyalty(
                                LoyaltyConfigurationRequest(threshold, benefitDescription.trim())
                            )
                        }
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
                AdminCard("Comisiones generadas") {
                    AdminDatePickerField("Desde", commissionStartDate) { commissionStartDate = it }
                    AdminDatePickerField("Hasta", commissionEndDate) { commissionEndDate = it }
                    Button(
                        enabled = !busy,
                        onClick = {
                            if (commissionStartDate > commissionEndDate) {
                                error = "La fecha inicial debe ser anterior a la fecha final."
                            } else perform { adminApi.commissions(commissionStartDate, commissionEndDate) }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Consultar comisiones") }
                    val commissions = (commissionData?.get("commissions") as? List<*>)
                        ?.filterIsInstance<CommissionDto>()
                        .orEmpty()
                    if (commissions.isEmpty()) {
                        Text("No hay comisiones para este período.", color = BladeTextSecondary)
                    }
                    commissions.forEach { commission ->
                        AdminCard("${formatDate(commission.date)} · Cita #${commission.appointmentId}") {
                            Text("Barbero #${commission.barberId}", color = BladeTextSecondary)
                            Text(
                                "Base ${formatMoney(commission.baseAmount)} · ${commission.percentage}% · Comisión ${formatMoney(commission.commissionAmount)}",
                                color = BladeTextPrimary
                            )
                        }
                    }
                }
                AdminCard("Reglas de comisión") {
                    (commissionData?.get("configurations") as? List<*>)
                        ?.filterIsInstance<CommissionConfigurationDto>()
                        .orEmpty()
                        .forEach { config ->
                        Text(
                            "${config.percentage}% · ${formatDate(config.effectiveFrom)} – ${config.effectiveUntil?.let(::formatDate) ?: "Sin fecha de fin"}",
                            color = BladeTextSecondary
                        )
                        OutlinedButton(
                            enabled = !busy,
                            onClick = { perform { adminApi.deleteCommissionConfiguration(config.id) } },
                            modifier = Modifier.fillMaxWidth()
                        ) { Text("Eliminar regla") }
                    }
                    AdminField("Porcentaje", percentage) { percentage = it }
                    AdminDatePickerField("Vigente desde", effectiveFrom) { effectiveFrom = it }
                    AdminDatePickerField("Vigente hasta (opcional)", effectiveUntil, allowClear = true) { effectiveUntil = it }
                    AdminField("ID de servicio (opcional)", serviceId) { serviceId = it }
                    Button(enabled = !busy, onClick = {
                        val percent = percentage.toDoubleOrNull()
                        if (
                            percent == null || percent !in 0.0..100.0 ||
                            parseDateMillis(effectiveFrom) == null ||
                            (effectiveUntil.isNotBlank() &&
                                (parseDateMillis(effectiveUntil) == null || effectiveUntil < effectiveFrom)) ||
                            (serviceId.isNotBlank() && serviceId.toIntOrNull() == null)
                        ) error = "Revisa el porcentaje, las fechas y el servicio seleccionado."
                        else perform {
                            adminApi.createCommissionConfiguration(
                                CommissionConfigurationRequest(
                                    percentage = percent,
                                    effectiveFrom = effectiveFrom,
                                    effectiveUntil = effectiveUntil.ifBlank { null },
                                    serviceId = serviceId.toIntOrNull()
                                )
                            )
                        }
                    }, modifier = Modifier.fillMaxWidth()) { Text("Guardar regla") }
                    AdminDatePickerField("Calcular desde", commissionStartDate) { commissionStartDate = it }
                    AdminDatePickerField("Calcular hasta", commissionEndDate) { commissionEndDate = it }
                    OutlinedButton(onClick = {
                        if (
                            parseDateMillis(commissionStartDate) == null ||
                            parseDateMillis(commissionEndDate) == null ||
                            commissionStartDate > commissionEndDate
                        ) error = "Selecciona un rango de fechas válido."
                        else perform {
                            adminApi.calculateCommissions(
                                CommissionCalculationRequest(commissionStartDate, commissionEndDate)
                            )
                        }
                    }, modifier = Modifier.fillMaxWidth()) { Text("Calcular comisiones") }
                }
            }
            "Reportes" -> {
                val report = data as? AdminReportsDto
                AdminCard("Período del reporte") {
                    AdminDatePickerField("Desde", reportStartDate) { reportStartDate = it }
                    AdminDatePickerField("Hasta", reportEndDate) { reportEndDate = it }
                    Button(
                        enabled = !busy,
                        onClick = {
                            if (
                                parseDateMillis(reportStartDate) == null ||
                                parseDateMillis(reportEndDate) == null ||
                                reportStartDate > reportEndDate
                            ) error = "Selecciona un rango de fechas válido."
                            else perform { adminApi.reports(reportStartDate, reportEndDate) }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Actualizar reporte") }
                }
                if (report != null) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        AdminMetricCard("Ventas", formatMoney(report.totalRevenue), Modifier.weight(1f))
                        AdminMetricCard("Citas", report.appointmentCount.toString(), Modifier.weight(1f))
                    }
                    AdminCard("Resumen") {
                        Text("Promedio por cita: ${formatMoney(report.averageTicket)}", color = BladeTextPrimary)
                        Text(
                            "${formatDate(report.startDate)} – ${formatDate(report.endDate)}",
                            color = BladeTextSecondary
                        )
                    }
                    AdminCard("Ventas por día") {
                        if (report.dailyRevenue.isEmpty()) {
                            Text("No hay ventas registradas en este período.", color = BladeTextSecondary)
                        }
                        report.dailyRevenue.forEach { row ->
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(formatDate(row.date), color = BladeTextPrimary)
                                Text(formatMoney(row.total), color = BladeTextPrimary)
                            }
                        }
                    }
                    AdminCard("Servicios más solicitados") {
                        if (report.popularServices.isEmpty()) {
                            Text("No hay servicios completados en este período.", color = BladeTextSecondary)
                        }
                        report.popularServices.forEach { row ->
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("${row.name} · ${row.frequency} citas", color = BladeTextPrimary)
                                Text(formatMoney(row.totalRevenue), color = BladeTextPrimary)
                            }
                        }
                    }
                }
            }
            "Ingresos" -> {
                val income = data as? Map<*, *>
                val summary = income?.get("summary") as? Map<*, *>
                AdminCard("Filtrar ingresos") {
                    AdminDatePickerField("Desde", incomeStartDate) { incomeStartDate = it }
                    AdminDatePickerField("Hasta", incomeEndDate) { incomeEndDate = it }
                    Button(
                        enabled = !busy,
                        onClick = {
                            if (
                                parseDateMillis(incomeStartDate) == null ||
                                parseDateMillis(incomeEndDate) == null ||
                                incomeStartDate > incomeEndDate
                            ) error = "Selecciona un rango de fechas válido."
                            else perform { adminApi.income(incomeStartDate, incomeEndDate) }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Consultar ingresos") }
                }
                if (summary != null) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        AdminMetricCard(
                            "Total",
                            formatMoney(summary["total"].asDouble() ?: 0.0),
                            Modifier.weight(1f)
                        )
                        AdminMetricCard(
                            "Pagos",
                            (summary["appointment_count"].asInt() ?: 0).toString(),
                            Modifier.weight(1f)
                        )
                    }
                }
                (income?.get("data") as? List<*>)?.filterIsInstance<Map<*, *>>()
                    .orEmpty().forEach { payment ->
                        AdminCard("Pago · ${formatDateTime(payment["payment_date"]?.toString())}") {
                            Text(formatMoney(payment["amount"].asDouble() ?: 0.0), color = BladeTextPrimary)
                            Text(
                                "Método: ${payment["payment_method"]?.toString()?.ifBlank { "Sin especificar" } ?: "Sin especificar"}",
                                color = BladeTextSecondary
                            )
                        }
                    }
                if (income != null && (income["data"] as? List<*>)?.isEmpty() != false) {
                    Text("No hay ingresos registrados en este período.", color = BladeTextSecondary)
                }
            }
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
                                    movementItemId = null
                                    movementRows = emptyList()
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
                                        movementItemId = id
                                    } catch (exception: CancellationException) {
                                        throw exception
                                    } catch (exception: Exception) {
                                        error = exception.message ?: "No se pudieron cargar los movimientos."
                                    }
                                }
                            }, modifier = Modifier.fillMaxWidth()) { Text("Ver movimientos") }
                            if (movementItemId == id) {
                                Text("Movimientos recientes", color = BladeTextPrimary, fontWeight = FontWeight.SemiBold)
                                if (movementRows.isEmpty()) {
                                    Text("Este artículo todavía no tiene movimientos.", color = BladeTextSecondary)
                                }
                                movementRows.forEach { movement ->
                                    Text(
                                        "${movementTypeLabel(movement.type)} · ${movement.quantity} ${item["unit"] ?: ""}",
                                        color = BladeTextPrimary
                                    )
                                    Text(
                                        "${movement.reason ?: "Sin motivo"} · ${formatDateTime(movement.date)} · ${movement.username}",
                                        color = BladeTextSecondary,
                                        fontSize = 12.sp
                                    )
                                }
                            }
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
                                    InventoryCreateRequest(
                                        name = itemName.trim(),
                                        unit = itemUnit.trim(),
                                        currentQuantity = current,
                                        minimumQuantity = min,
                                        description = description.trim().ifEmpty { null }
                                    )
                                )
                            } else {
                                adminApi.updateInventory(
                                    id,
                                    InventoryUpdateRequest(
                                        name = itemName.trim(),
                                        unit = itemUnit.trim(),
                                        minimumQuantity = min,
                                        description = description.trim().ifEmpty { null }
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
                                else perform {
                                    adminApi.stockIn(
                                        id,
                                        InventoryQuantityRequest(amount, stockReason.trim().ifEmpty { null })
                                    ).also {
                                        movementRows = adminApi.inventoryMovements(id)
                                        movementItemId = id
                                    }
                                }
                            }, modifier = Modifier.weight(1f)) { Text("Entrada") }
                            OutlinedButton(enabled = !busy, onClick = {
                                val amount = stockAmount.toDoubleOrNull()
                                val id = inventoryItemId
                                if (amount == null || amount <= 0 || id == null) error = "Indica una cantidad positiva."
                                else perform {
                                    adminApi.stockOut(
                                        id,
                                        InventoryQuantityRequest(amount, stockReason.trim().ifEmpty { null })
                                    ).also {
                                        movementRows = adminApi.inventoryMovements(id)
                                        movementItemId = id
                                    }
                                }
                            }, modifier = Modifier.weight(1f)) { Text("Salida") }
                        }
                        OutlinedButton(enabled = !busy, onClick = {
                            val amount = adjustedQuantity.toDoubleOrNull()
                            val id = inventoryItemId
                            if (amount == null || amount < 0 || id == null) error = "Indica una cantidad válida."
                            else perform {
                                adminApi.adjustStock(
                                    id,
                                    InventoryAdjustmentRequest(amount, stockReason.trim().ifEmpty { null })
                                ).also {
                                    movementRows = adminApi.inventoryMovements(id)
                                    movementItemId = id
                                }
                            }
                        }, modifier = Modifier.fillMaxWidth()) { Text("Ajustar inventario") }
                    }
                }
                AdminCard("Registrar egreso") {
                    AdminField("Categoría", expenseCategory) { expenseCategory = it }
                    AdminField("Descripción", expenseDescription) { expenseDescription = it }
                    AdminField("Monto", expenseAmount) { expenseAmount = it }
                    AdminDatePickerField("Fecha del egreso", expenseDate) { expenseDate = it }
                    Button(enabled = !busy, onClick = {
                        val amount = expenseAmount.toDoubleOrNull()
                        if (
                            expenseCategory.isBlank() || expenseDescription.isBlank() ||
                            amount == null || amount <= 0 || parseDateMillis(expenseDate) == null
                        ) error = "Completa categoría, descripción, un monto positivo y una fecha."
                        else perform(onSuccess = {
                            expenseId = null
                            expenseCategory = ""
                            expenseDescription = ""
                            expenseAmount = ""
                            expenseDate = todayDate()
                        }) {
                            val payload = ExpenseRequest(
                                category = expenseCategory.trim(),
                                description = expenseDescription.trim(),
                                amount = amount,
                                date = expenseDate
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
            Text("$label: ${formatDate(value).takeUnless { value.isBlank() } ?: "Seleccionar fecha"}")
        }
        if (allowClear && value.isNotBlank()) {
            TextButton(onClick = { onChange("") }) { Text("Quitar fecha") }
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
                    ) { Text("Aceptar") }
                },
                dismissButton = {
                    TextButton(onClick = { pickerVisible = false }) { Text("Cancelar") }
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
        Text("$label: ${formatDateTime(value).takeUnless { value.isBlank() } ?: "Elegir fecha y hora"}")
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
        Text("Cliente: ${appointment.client?.name ?: "—"}", color = BladeTextPrimary)
        Text("Barbero: ${appointment.barber?.name ?: "—"}", color = BladeTextSecondary)
        Text(
            "Servicios: ${appointment.services.joinToString { it.name }.ifBlank { "Sin servicios" }}",
            color = BladeTextSecondary
        )
        Text(
            "Duración: ${appointment.durationMinutes} min · Total: ${formatMoney(appointment.total)}",
            color = BladeTextPrimary
        )
        Text("Estado: ${appointmentStatusLabel(appointment.status)}", color = BladeTextSecondary)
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
private fun AdminWeekdayField(label: String, value: String, onChange: (String) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        OutlinedButton(onClick = { expanded = true }, modifier = Modifier.fillMaxWidth()) {
            Text("$label: ${scheduleDayLabel(value)}")
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            scheduleDays.forEach { day ->
                DropdownMenuItem(
                    text = { Text(scheduleDayLabel(day)) },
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

private fun Any?.asDouble(): Double? = (this as? Number)?.toDouble()

private fun todayDate(): String = formatIsoDate(System.currentTimeMillis())

private fun monthStartDate(): String {
    val calendar = Calendar.getInstance().apply {
        set(Calendar.DAY_OF_MONTH, 1)
    }
    return SimpleDateFormat("yyyy-MM-dd", Locale.US).format(calendar.time)
}

private fun scheduleDayLabel(day: String): String = when (day) {
    "monday" -> "Lunes"
    "tuesday" -> "Martes"
    "wednesday" -> "Miércoles"
    "thursday" -> "Jueves"
    "friday" -> "Viernes"
    "saturday" -> "Sábado"
    "sunday" -> "Domingo"
    else -> "Seleccionar día"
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

private fun formatDate(value: String?): String {
    if (value.isNullOrBlank()) return "Sin fecha"
    val millis = parseDateMillis(value) ?: return value
    return SimpleDateFormat("d MMM yyyy", Locale.forLanguageTag("es-CO")).apply {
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

private fun formatDateTime(value: String?): String {
    if (value.isNullOrBlank()) return "Sin fecha"
    val millis = parseDateTimeMillis(value) ?: return value
    return SimpleDateFormat("d MMM yyyy, HH:mm", Locale.forLanguageTag("es-CO")).format(Date(millis))
}

private fun formatMoney(value: Double): String =
    NumberFormat.getCurrencyInstance(Locale.forLanguageTag("es-CO")).apply {
        minimumFractionDigits = 0
        maximumFractionDigits = 0
    }.format(value)

private fun appointmentStatusLabel(status: String): String = when (status) {
    "pending" -> "Pendiente"
    "confirmed" -> "Confirmada"
    "completed" -> "Completada"
    "cancelled" -> "Cancelada"
    else -> status.replaceFirstChar { it.uppercase() }
}

private fun movementTypeLabel(type: String): String = when (type) {
    "stock_in" -> "Entrada"
    "stock_out" -> "Salida"
    "adjustment" -> "Ajuste"
    else -> type.replace('_', ' ').replaceFirstChar { it.uppercase() }
}

private val scheduleDays = listOf(
    "monday", "tuesday", "wednesday", "thursday", "friday", "saturday", "sunday"
)
