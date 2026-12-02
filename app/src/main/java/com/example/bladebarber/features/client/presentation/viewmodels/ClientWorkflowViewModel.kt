package com.example.bladebarber.features.client.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bladebarber.features.client.data.datasources.remote.ClientApi
import com.example.bladebarber.features.client.data.models.BarberGameFinishRequestDto
import com.example.bladebarber.features.client.data.models.BarberGameResultDto
import com.example.bladebarber.features.client.data.models.BarberGameRoundDto
import com.example.bladebarber.features.client.data.models.BarberGameStatusDto
import com.example.bladebarber.features.client.data.models.BarberSlotSpinDto
import com.example.bladebarber.features.client.data.models.BarberSlotStatusDto
import com.example.bladebarber.features.client.data.models.ClientDashboardDto
import com.example.bladebarber.features.client.data.models.GameRewardDto
import com.example.bladebarber.features.shared.data.datasources.remote.SharedApi
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import okhttp3.MultipartBody
import okhttp3.RequestBody

data class ClientWorkflowUiState(
    val data: Any? = null,
    val dashboard: ClientDashboardDto? = null,
    val gameRewards: List<GameRewardDto> = emptyList(),
    val isLoading: Boolean = false,
    val isBusy: Boolean = false,
    val errorMessage: String? = null,
    val notice: String? = null,
    val queueDashboard: ClientDashboardDto? = null,
    val queueStatus: Map<String, Any?>? = null,
    val isQueueLoading: Boolean = false,
    val isQueueBusy: Boolean = false,
    val queueError: String? = null,
    val queuePosition: Int? = null,
    val unreadNotifications: Int? = null,
    val badgeError: String? = null,
    val availableSlots: List<String> = emptyList(),
    val isLoadingSlots: Boolean = false,
    val slotError: String? = null
)

sealed interface ClientWorkflowAction {
    data class UpdateProfile(val body: Map<String, Any?>) : ClientWorkflowAction
    data class UpdatePassword(val body: Map<String, String>) : ClientWorkflowAction
    data class CancelAppointment(val id: Int) : ClientWorkflowAction
    data class CreateAppointment(val body: Map<String, Any?>) : ClientWorkflowAction
    data class RescheduleAppointment(val id: Int, val body: Map<String, Any?>) : ClientWorkflowAction
    data class SubmitReview(val id: Int, val body: Map<String, Any?>) : ClientWorkflowAction
    data class DeletePost(val id: Int) : ClientWorkflowAction
    data class SavePost(
        val postId: Int?,
        val content: RequestBody,
        val image: MultipartBody.Part?
    ) : ClientWorkflowAction
    data class UploadProfilePhoto(val image: MultipartBody.Part) : ClientWorkflowAction
    object MarkAllNotificationsRead : ClientWorkflowAction
    data class MarkNotificationRead(val id: Int) : ClientWorkflowAction
}

class ClientWorkflowViewModel(
    private val clientApi: ClientApi,
    private val sharedApi: SharedApi
) : ViewModel() {
    private val _state = MutableStateFlow(ClientWorkflowUiState())
    val state: StateFlow<ClientWorkflowUiState> = _state.asStateFlow()
    private var loadJob: Job? = null
    private var slotsJob: Job? = null
    private var slotsGeneration: Long = 0

    init {
        refreshBadges()
    }

    fun load(panel: String) {
        if (currentPanel != panel) {
            currentPanel = panel
            _state.value = _state.value.copy(data = null, errorMessage = null, notice = null)
        }
        loadJob?.cancel()
        loadJob = viewModelScope.launch { loadPanel(panel) }
    }

    private var currentPanel: String? = null

    fun perform(
        action: ClientWorkflowAction,
        panel: String,
        reloadAfter: Boolean = true,
        onSuccess: (Any?) -> Unit = {},
        onError: (String) -> Unit = {}
    ) {
        viewModelScope.launch {
            _state.value = _state.value.copy(isBusy = true, errorMessage = null, notice = null)
            try {
                val result = execute(action)
                val message = (result as? Map<*, *>)?.get("message")?.toString()
                    ?: "Cambios guardados correctamente."
                _state.value = _state.value.copy(notice = message)
                onSuccess(result)
                if (reloadAfter && currentPanel == panel) load(panel)
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                val message = exception.message ?: "No se pudo completar la operación."
                _state.value = _state.value.copy(errorMessage = message)
                onError(message)
            } finally {
                _state.value = _state.value.copy(isBusy = false)
            }
        }
    }

    fun loadAvailableSlots(
        date: String,
        barberId: Int,
        appointmentId: Int?,
        durationMinutes: Int
    ) {
        val generation = ++slotsGeneration
        slotsJob?.cancel()
        slotsJob = viewModelScope.launch {
            _state.value = _state.value.copy(
                availableSlots = emptyList(),
                isLoadingSlots = true,
                slotError = null
            )
            try {
                val slots = clientApi.availableSlots(
                    date = date,
                    barberId = barberId,
                    appointmentId = appointmentId,
                    durationMinutes = durationMinutes
                ).filter { it["available"] == true }
                    .mapNotNull { it["time"]?.toString() }
                if (generation == slotsGeneration) {
                    _state.value = _state.value.copy(availableSlots = slots)
                }
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                if (generation == slotsGeneration) {
                    _state.value = _state.value.copy(
                        slotError = exception.message ?: "No se pudieron cargar los horarios disponibles."
                    )
                }
            } finally {
                if (generation == slotsGeneration) {
                    _state.value = _state.value.copy(isLoadingSlots = false)
                }
            }
        }
    }

    fun clearAvailableSlots() {
        slotsGeneration++
        slotsJob?.cancel()
        _state.value = _state.value.copy(availableSlots = emptyList(), slotError = null)
    }

    fun updateGameRewards(rewards: List<GameRewardDto>) {
        _state.value = _state.value.copy(gameRewards = rewards)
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
                    queueError = exception.message?.takeIf(String::isNotBlank) ?: loadError
                )
            } finally {
                if (showProgress) _state.value = _state.value.copy(isQueueLoading = false)
            }
    }

    fun joinQueue(services: List<Int>, errorMessage: String, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            if (_state.value.isQueueBusy) return@launch
            _state.value = _state.value.copy(isQueueBusy = true, queueError = null)
            try {
                clientApi.joinQueue(mapOf("services" to services))
                onSuccess()
                loadQueueRequest()
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                _state.value = _state.value.copy(
                    queueError = exception.message?.takeIf(String::isNotBlank) ?: errorMessage
                )
            } finally {
                _state.value = _state.value.copy(isQueueBusy = false)
            }
        }
    }

    fun leaveQueue(errorMessage: String, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            if (_state.value.isQueueBusy) return@launch
            _state.value = _state.value.copy(isQueueBusy = true, queueError = null)
            try {
                clientApi.leaveQueue()
                onSuccess()
                loadQueueRequest()
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                _state.value = _state.value.copy(
                    queueError = exception.message?.takeIf(String::isNotBlank) ?: errorMessage
                )
            } finally {
                _state.value = _state.value.copy(isQueueBusy = false)
            }
        }
    }

    fun loadReviewForm(appointmentId: Int, onSuccess: () -> Unit) {
        request(
            onSuccess = { onSuccess() },
            onError = { message -> _state.value = _state.value.copy(errorMessage = message) }
        ) { clientApi.reviewForm(appointmentId) }
    }

    fun loadBarberReviews(barberId: Int) {
        request(
            onSuccess = { reviews -> _state.value = _state.value.copy(data = reviews) },
            onError = { message -> _state.value = _state.value.copy(errorMessage = message) }
        ) { clientApi.barberReviews(barberId) }
    }

    fun loadBarberGameStatus(
        onSuccess: (BarberGameStatusDto) -> Unit,
        onError: (String) -> Unit
    ) = request(onSuccess, onError) { clientApi.barberGameStatus() }

    fun startBarberGame(
        onSuccess: (BarberGameRoundDto) -> Unit,
        onError: (String) -> Unit
    ) = request(onSuccess, onError) { clientApi.startBarberGame() }

    fun finishBarberGame(
        roundId: Int,
        body: BarberGameFinishRequestDto,
        onSuccess: (BarberGameResultDto) -> Unit,
        onError: (String) -> Unit
    ) = request(onSuccess, onError) { clientApi.finishBarberGame(roundId, body) }

    fun loadBarberSlotStatus(
        onSuccess: (BarberSlotStatusDto) -> Unit,
        onError: (String) -> Unit
    ) = request(onSuccess, onError) { clientApi.barberSlotStatus() }

    fun spinBarberSlots(
        onSuccess: (BarberSlotSpinDto) -> Unit,
        onError: (String) -> Unit
    ) = request(onSuccess, onError) { clientApi.spinBarberSlots() }

    fun refreshBadges() {
        viewModelScope.launch {
            _state.value = _state.value.copy(badgeError = null)
            var errorMessage: String? = null
            try {
                val queue = clientApi.myQueueEntry()
                val entry = queue["entry"] as? Map<*, *>
                val position = if (queue["active"] == true) {
                    (entry?.get("position") as? Number)?.toInt()
                } else {
                    null
                }
                _state.value = _state.value.copy(queuePosition = position)
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                errorMessage = exception.message ?: "No se pudo consultar la fila."
            }
            try {
                val notifications = sharedApi.notifications()
                _state.value = _state.value.copy(
                    unreadNotifications = (notifications["unread_count"] as? Number)?.toInt()
                )
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                errorMessage = exception.message
                    ?: "No se pudo consultar el número de notificaciones."
            }
            _state.value = _state.value.copy(badgeError = errorMessage)
        }
    }

    fun showError(message: String) {
        _state.value = _state.value.copy(errorMessage = message)
    }

    fun dismissError() {
        _state.value = _state.value.copy(errorMessage = null)
    }

    fun dismissBadgeError() {
        _state.value = _state.value.copy(badgeError = null)
    }

    private suspend fun loadPanel(panel: String) {
        _state.value = _state.value.copy(isLoading = true, errorMessage = null)
        try {
            when (panel) {
                "welcome" -> Unit
                "profile-view", "profile-edit" ->
                    _state.value = _state.value.copy(data = clientApi.getProfile())
                "fila" -> Unit
                "agenda" -> {
                    val dashboard = clientApi.getDashboard()
                    _state.value = _state.value.copy(
                        dashboard = dashboard,
                        data = dashboard,
                        gameRewards = clientApi.availableGameRewards()
                    )
                }
                "juegos" ->
                    _state.value = _state.value.copy(gameRewards = clientApi.availableGameRewards())
                "promociones" -> _state.value = _state.value.copy(data = clientApi.activePromotions())
                "fidelidad" -> _state.value = _state.value.copy(data = clientApi.myLoyalty())
                "notificaciones" -> {
                    val notifications = sharedApi.notifications()
                    _state.value = _state.value.copy(
                        data = notifications,
                        unreadNotifications = (notifications["unread_count"] as? Number)?.toInt()
                    )
                }
                "muro" -> _state.value = _state.value.copy(data = sharedApi.posts())
                else -> {
                    val dashboard = clientApi.getDashboard()
                    _state.value = _state.value.copy(dashboard = dashboard, data = dashboard)
                }
            }
            _state.value = _state.value.copy(isLoading = false)
        } catch (exception: CancellationException) {
            throw exception
        } catch (exception: Exception) {
            _state.value = _state.value.copy(
                isLoading = false,
                errorMessage = exception.message ?: "No se pudo cargar la información."
            )
        }
    }

    private suspend fun loadQueueRequest() {
        val dashboard = clientApi.getDashboard()
        val queueStatus = clientApi.myQueueEntry()
        val activeEntry = queueStatus["entry"] as? Map<*, *>
        val position = if (queueStatus["active"] == true) {
            (activeEntry?.get("position") as? Number)?.toInt()
        } else {
            null
        }
        _state.value = _state.value.copy(
            dashboard = dashboard,
            queueDashboard = dashboard,
            queueStatus = queueStatus,
            queuePosition = position,
            queueError = null
        )
    }

    private fun <T> request(
        onSuccess: (T) -> Unit,
        onError: (String) -> Unit,
        action: suspend () -> T
    ) {
        viewModelScope.launch {
            try {
                onSuccess(action())
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                onError(exception.message ?: "No se pudo completar la operación.")
            }
        }
    }

    private suspend fun execute(action: ClientWorkflowAction): Any? = when (action) {
        is ClientWorkflowAction.UpdateProfile -> clientApi.updateProfile(action.body)
        is ClientWorkflowAction.UpdatePassword -> clientApi.updatePassword(action.body)
        is ClientWorkflowAction.CancelAppointment -> clientApi.cancelAppointment(action.id)
        is ClientWorkflowAction.CreateAppointment -> clientApi.createAppointment(action.body)
        is ClientWorkflowAction.RescheduleAppointment ->
            clientApi.rescheduleAppointment(action.id, action.body)
        is ClientWorkflowAction.SubmitReview -> clientApi.submitReview(action.id, action.body)
        is ClientWorkflowAction.DeletePost -> sharedApi.deletePost(action.id)
        is ClientWorkflowAction.SavePost -> if (action.postId == null) {
            sharedApi.createPost(action.content, action.image)
        } else {
            sharedApi.updatePost(action.postId, action.content, action.image)
        }
        is ClientWorkflowAction.UploadProfilePhoto -> sharedApi.uploadProfilePhoto(action.image)
        ClientWorkflowAction.MarkAllNotificationsRead -> sharedApi.markAllNotificationsRead()
        is ClientWorkflowAction.MarkNotificationRead -> sharedApi.markNotificationRead(action.id)
    }
}
