package com.example.bladebarber.features.shared.presentation.views

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.example.bladebarber.R
import java.text.NumberFormat
import java.util.Currency
import java.util.Locale

@Composable
fun localizedDataFieldLabel(fieldName: String): String {
    val resourceId = when (fieldName) {
        "name" -> R.string.workflow_name
        "username" -> R.string.workflow_username
        "email" -> R.string.workflow_email
        "phone" -> R.string.workflow_phone
        "role" -> R.string.user
        "status" -> R.string.workflow_field_status
        "date", "appointment_date", "start_date", "expiration_date",
        "effective_from", "effective_until" -> R.string.date_label
        "time", "appointment_time", "start_time", "end_time" -> R.string.workflow_field_time
        "client" -> R.string.client
        "barber" -> R.string.barber
        "services" -> R.string.workflow_field_services
        "total", "amount", "base_amount", "commission_amount" -> R.string.admin_workflow_amount
        "price" -> R.string.service_price
        "duration_minutes" -> R.string.duration_minutes
        "message" -> R.string.workflow_field_message
        "type" -> R.string.workflow_field_type
        "read" -> R.string.workflow_field_read
        "payment_method" -> R.string.workflow_field_payment_method
        "reason" -> R.string.workflow_reason
        "description", "benefit_description" -> R.string.field_description
        "specialty" -> R.string.field_specialty
        "unit" -> R.string.admin_workflow_unit
        "category" -> R.string.admin_workflow_category
        "current_quantity", "quantity" -> R.string.admin_workflow_initial_quantity
        "minimum_quantity" -> R.string.admin_workflow_minimum_quantity
        else -> null
    }
    return if (resourceId != null) stringResource(resourceId)
    else fieldName.replace('_', ' ').replaceFirstChar { it.uppercase() }
}

fun formatCopAmount(value: Double, locale: Locale): String =
    NumberFormat.getCurrencyInstance(locale).apply {
        currency = Currency.getInstance("COP")
        minimumFractionDigits = 0
        maximumFractionDigits = 0
    }.format(value)

@Composable
fun localizedWorkflowMessage(message: String): String {
    val serverCode = if (message.startsWith("Error del servidor (")) {
        message.substringAfter('(').substringBefore(')').toIntOrNull()
    } else {
        null
    }
    if (serverCode != null) return stringResource(R.string.error_server_code, serverCode)

    return when (message) {
        "Ingresa tu usuario y contraseña." -> stringResource(R.string.validation_login_required)
        "Completa todos los campos." -> stringResource(R.string.validation_register_required)
        "Ingresa un correo válido." -> stringResource(R.string.validation_email)
        "El teléfono debe tener al menos 7 caracteres." ->
            stringResource(R.string.validation_phone_min_length, 7)
        "La contraseña debe tener al menos 6 caracteres." ->
            stringResource(R.string.validation_password_min_length, 6)
        "Las contraseñas no coinciden." -> stringResource(R.string.validation_password_mismatch)
        "Cuenta creada. Ya puedes iniciar sesión." -> stringResource(R.string.register_success)
        "Revisa el código y confirma una contraseña de al menos 6 caracteres." ->
            stringResource(R.string.forgot_password_invalid_code)
        "No fue posible conectar con el servidor." -> stringResource(R.string.error_network)
        "Ocurrió un error inesperado." -> stringResource(R.string.error_unexpected)
        "No fue posible proteger la sesión.",
        "The saved access token could not be decrypted.",
        "The saved access token is malformed.",
        "An empty access token cannot be stored.",
        "The access token could not be persisted.",
        "The access token could not be encrypted.",
        "The saved access token could not be removed.",
        "The Android Keystore token key is missing." ->
            stringResource(R.string.error_session_storage)
        "Operación completada." -> stringResource(R.string.workflow_operation_completed)
        "Cambios guardados correctamente." -> stringResource(R.string.workflow_changes_saved)
        "No se pudo completar la operación." -> stringResource(R.string.error_complete_operation)
        "No se pudieron cargar los horarios disponibles." -> stringResource(R.string.booking_slots_failed)
        "No se pudo consultar la fila." -> stringResource(R.string.queue_panel_load_error)
        "No se pudo consultar el número de notificaciones." ->
            stringResource(R.string.error_notifications_count)
        "No se pudo cargar la información." -> stringResource(R.string.error_load_info)
        "No se pudo consultar el horario." -> stringResource(R.string.workflow_schedule_load_failed)
        "No se pudieron cargar los movimientos." -> stringResource(R.string.workflow_movements_load_failed)
        "No se pudo cargar el perfil del administrador." ->
            stringResource(R.string.workflow_admin_profile_load_failed)
        else -> message
    }
}
