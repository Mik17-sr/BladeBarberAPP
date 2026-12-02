package com.example.bladebarber.features.barber.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bladebarber.core.network.ApiErrorMapper
import com.example.bladebarber.features.barber.data.datasources.remote.BarberApi
import com.example.bladebarber.features.shared.data.datasources.remote.SharedApi
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import okhttp3.MultipartBody

data class BarberWorkflowUiState(
    val data: Any? = null,
    val isLoading: Boolean = false,
    val isBusy: Boolean = false,
    val errorMessage: String? = null,
    val message: String? = null,
    val queueRows: List<Map<*, *>> = emptyList(),
    val barberId: Int? = null,
    val isQueueLoading: Boolean = false,
    val isQueueBusy: Boolean = false,
    val queueError: String? = null
)

sealed interface BarberWorkflowAction {
    data class UpdateAppointmentStatus(val id: Int, val status: String) : BarberWorkflowAction
    data class CompleteAppointment(val id: Int) : BarberWorkflowAction
    data class CancelAppointment(val id: Int) : BarberWorkflowAction
    data class RescheduleAppointment(val id: Int, val body: Map<String, String>) : BarberWorkflowAction
    data class CreateService(val body: Map<String, Any?>) : BarberWorkflowAction
    data class CreateLunchBlock(val body: Map<String, String>) : BarberWorkflowAction
    data class CreateAvailabilityNotice(val body: Map<String, String>) : BarberWorkflowAction
    object MarkAllNotificationsRead : BarberWorkflowAction
    data class MarkNotificationRead(val id: Int) : BarberWorkflowAction
    data class UpdateProfile(val body: Map<String, Any?>) : BarberWorkflowAction
    data class UpdatePassword(val body: Map<String, String>) : BarberWorkflowAction
    data class UploadProfilePhoto(val image: MultipartBody.Part) : BarberWorkflowAction
}

sealed interface BarberQueueAction {
    data class StartTurn(val id: Int) : BarberQueueAction
    data class FinishTurn(val id: Int) : BarberQueueAction
    data class CancelTurn(val id: Int) : BarberQueueAction
}

class BarberWorkflowViewModel(
    private val barberApi: BarberApi,
    private val sharedApi: SharedApi
) : ViewModel() {
    private val _state = MutableStateFlow(BarberWorkflowUiState())
    val state: StateFlow<BarberWorkflowUiState> = _state.asStateFlow()
    private var cachedBarberId: Int? = null
    private var currentSection: String? = null
    private var loadJob: Job? = null

    fun load(section: String, lunchDate: String? = null) {
        if (currentSection != section) {
            currentSection = section
            _state.value = _state.value.copy(data = null, errorMessage = null, message = null)
        }
        loadJob?.cancel()
        loadJob = viewModelScope.launch { loadRequest(section, lunchDate) }
    }

    fun perform(
        action: BarberWorkflowAction,
        section: String,
        lunchDate: String? = null,
        reloadAfter: Boolean = true,
        onSuccess: () -> Unit = {}
    ) {
        viewModelScope.launch {
            _state.value = _state.value.copy(isBusy = true, errorMessage = null, message = null)
            try {
                val result = execute(action)
                val message = (result as? Map<*, *>)?.get("message")?.toString()
                    ?: "Operación completada."
                _state.value = _state.value.copy(message = message)
                onSuccess()
                if (reloadAfter && currentSection == section) load(section, lunchDate)
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                _state.value = _state.value.copy(
                    errorMessage = ApiErrorMapper.map(exception).message ?: "No se pudo completar la operación."
                )
            } finally {
                _state.value = _state.value.copy(isBusy = false)
            }
        }
    }

    fun showError(message: String) {
        _state.value = _state.value.copy(errorMessage = message)
    }

    fun loadQueue(
        loadError: String,
        showProgress: Boolean = true,
        clearError: Boolean = true
    ): Job = viewModelScope.launch {
            if (showProgress) _state.value = _state.value.copy(isQueueLoading = true)
            try {
                loadQueueRequest()
                if (clearError) _state.value = _state.value.copy(queueError = null)
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                _state.value = _state.value.copy(
                    queueError = ApiErrorMapper.map(exception).message?.takeIf(String::isNotBlank) ?: loadError
                )
            } finally {
                if (showProgress) _state.value = _state.value.copy(isQueueLoading = false)
            }
    }

    fun performQueueAction(action: BarberQueueAction, actionError: String) {
        viewModelScope.launch {
            if (_state.value.isQueueBusy) return@launch
            _state.value = _state.value.copy(isQueueBusy = true, queueError = null)
            try {
                when (action) {
                    is BarberQueueAction.StartTurn -> barberApi.startTurn(action.id)
                    is BarberQueueAction.FinishTurn ->
                        barberApi.finishTurn(action.id, mapOf("payment_method" to "Cash"))
                    is BarberQueueAction.CancelTurn -> barberApi.cancelTurn(action.id)
                }
                loadQueueRequest()
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                _state.value = _state.value.copy(
                    queueError = ApiErrorMapper.map(exception).message?.takeIf(String::isNotBlank) ?: actionError
                )
            } finally {
                _state.value = _state.value.copy(isQueueBusy = false)
            }
        }
    }

    private suspend fun loadRequest(section: String, lunchDate: String?) {
        _state.value = _state.value.copy(
            isLoading = true,
            errorMessage = null
        )
        try {
            val data = when (section) {
                "Today", "Appointments", "Services", "ServiceNew", "News" -> barberApi.dashboard()
                "Team" -> barberApi.team()
                "Schedule" -> barberApi.schedule()
                "Shop" -> barberApi.shop()
                "Lunch" -> barberApi.schedule(selectedDate = lunchDate?.ifBlank { null })
                "History" -> barberApi.history()
                "Notifications" -> sharedApi.notifications()
                "EditProfile" -> barberApi.profile()
                "Password" -> null
                else -> barberApi.dashboard()
            }
            _state.value = _state.value.copy(data = data, isLoading = false)
        } catch (exception: CancellationException) {
            throw exception
        } catch (exception: Exception) {
            _state.value = _state.value.copy(
                isLoading = false,
                errorMessage = ApiErrorMapper.map(exception).message ?: "No se pudo cargar la información."
            )
        }
    }

    private suspend fun loadQueueRequest() {
        val response = barberApi.queue()
        val barberId = cachedBarberId ?: (barberApi.profile()["user"] as? Map<*, *>)
            ?.get("user_id")
            .asInt()
            .also { cachedBarberId = it }
        _state.value = _state.value.copy(
            queueRows = (response["queue_entries"] as? List<*>)
                ?.filterIsInstance<Map<*, *>>()
                .orEmpty(),
            barberId = barberId
        )
    }

    private suspend fun execute(action: BarberWorkflowAction): Any? = when (action) {
        is BarberWorkflowAction.UpdateAppointmentStatus ->
            barberApi.updateAppointmentStatus(action.id, mapOf("status" to action.status))
        is BarberWorkflowAction.CompleteAppointment ->
            barberApi.completeAppointment(action.id, mapOf("payment_method" to "Cash"))
        is BarberWorkflowAction.CancelAppointment -> barberApi.cancelAppointment(action.id)
        is BarberWorkflowAction.RescheduleAppointment ->
            barberApi.rescheduleAppointment(action.id, action.body)
        is BarberWorkflowAction.CreateService -> barberApi.createService(action.body)
        is BarberWorkflowAction.CreateLunchBlock -> barberApi.createLunchBlock(action.body)
        is BarberWorkflowAction.CreateAvailabilityNotice ->
            barberApi.createAvailabilityNotice(action.body)
        BarberWorkflowAction.MarkAllNotificationsRead -> sharedApi.markAllNotificationsRead()
        is BarberWorkflowAction.MarkNotificationRead -> sharedApi.markNotificationRead(action.id)
        is BarberWorkflowAction.UpdateProfile -> barberApi.updateProfile(action.body)
        is BarberWorkflowAction.UpdatePassword -> barberApi.updatePassword(action.body)
        is BarberWorkflowAction.UploadProfilePhoto -> sharedApi.uploadProfilePhoto(action.image)
    }

    private fun Any?.asInt(): Int? = (this as? Number)?.toInt()
}
