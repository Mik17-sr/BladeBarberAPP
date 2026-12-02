package com.example.bladebarber.features.admin.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.async
import com.example.bladebarber.features.admin.data.datasources.remote.AdminApi
import com.example.bladebarber.features.admin.data.datasources.remote.AdminMessageResponse
import com.example.bladebarber.features.admin.data.datasources.remote.AdminPasswordUpdateRequest
import com.example.bladebarber.features.admin.data.datasources.remote.AdminProfileUpdateRequest
import com.example.bladebarber.features.admin.data.datasources.remote.AvailabilityNoticeDecisionRequest
import com.example.bladebarber.features.admin.data.datasources.remote.BarbershopUpdateRequest
import com.example.bladebarber.features.admin.data.datasources.remote.CommissionCalculationRequest
import com.example.bladebarber.features.admin.data.datasources.remote.CommissionConfigurationRequest
import com.example.bladebarber.features.admin.data.datasources.remote.CreateBarberRequest
import com.example.bladebarber.features.admin.data.datasources.remote.CreateBarberResponse
import com.example.bladebarber.features.admin.data.datasources.remote.ExpenseRequest
import com.example.bladebarber.features.admin.data.datasources.remote.InventoryAdjustmentRequest
import com.example.bladebarber.features.admin.data.datasources.remote.InventoryCreateRequest
import com.example.bladebarber.features.admin.data.datasources.remote.InventoryMovementDto
import com.example.bladebarber.features.admin.data.datasources.remote.InventoryQuantityRequest
import com.example.bladebarber.features.admin.data.datasources.remote.InventoryUpdateRequest
import com.example.bladebarber.features.admin.data.datasources.remote.LoyaltyConfigurationRequest
import com.example.bladebarber.features.admin.data.datasources.remote.PromotionRequest
import com.example.bladebarber.features.admin.data.datasources.remote.QueueConfigurationRequest
import com.example.bladebarber.features.admin.data.datasources.remote.ScheduleUpdateRequest
import com.example.bladebarber.features.admin.data.datasources.remote.ServiceCreateRequest
import com.example.bladebarber.features.shared.data.datasources.remote.SharedApi
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import okhttp3.MultipartBody
import okhttp3.RequestBody

data class AdminWorkflowRequest(
    val section: String,
    val startDate: String? = null,
    val endDate: String? = null
)

data class AdminWorkflowUiState(
    val data: Any? = null,
    val profile: Map<*, *>? = null,
    val profileError: String? = null,
    val schedules: List<Map<*, *>> = emptyList(),
    val movementRows: List<InventoryMovementDto> = emptyList(),
    val movementItemId: Int? = null,
    val isLoading: Boolean = false,
    val isBusy: Boolean = false,
    val errorMessage: String? = null,
    val message: String? = null
)

sealed interface AdminWorkflowAction {
    data class UpdateProfile(val request: AdminProfileUpdateRequest) : AdminWorkflowAction
    data class UpdatePassword(val request: AdminPasswordUpdateRequest) : AdminWorkflowAction
    data class DeletePost(val id: Int) : AdminWorkflowAction
    data class SavePost(
        val postId: Int?,
        val content: RequestBody,
        val image: MultipartBody.Part?
    ) : AdminWorkflowAction
    data class UploadProfilePhoto(val image: MultipartBody.Part) : AdminWorkflowAction
    data class ToggleBarber(val id: Int) : AdminWorkflowAction
    data class CreateBarber(val request: CreateBarberRequest) : AdminWorkflowAction
    data class RespondToNotice(val id: Int, val request: AvailabilityNoticeDecisionRequest) : AdminWorkflowAction
    data class UpdateSchedule(val request: ScheduleUpdateRequest) : AdminWorkflowAction
    data class UpdateBarbershop(val request: BarbershopUpdateRequest) : AdminWorkflowAction
    object ToggleBarbershop : AdminWorkflowAction
    data class DeleteService(val id: Int) : AdminWorkflowAction
    data class CreateService(val request: ServiceCreateRequest) : AdminWorkflowAction
    data class UpdateQueue(val request: QueueConfigurationRequest) : AdminWorkflowAction
    object DeactivateQueue : AdminWorkflowAction
    data class TogglePromotion(val id: Int) : AdminWorkflowAction
    data class SavePromotion(val id: Int?, val request: PromotionRequest) : AdminWorkflowAction
    data class UpdateLoyalty(val request: LoyaltyConfigurationRequest) : AdminWorkflowAction
    data class RedeemLoyalty(val clientId: Int) : AdminWorkflowAction
    object MarkAllNotificationsRead : AdminWorkflowAction
    data class MarkNotificationRead(val id: Int) : AdminWorkflowAction
    data class DeleteCommissionConfiguration(val id: Int) : AdminWorkflowAction
    data class CreateCommissionConfiguration(val request: CommissionConfigurationRequest) : AdminWorkflowAction
    data class CalculateCommissions(val request: CommissionCalculationRequest) : AdminWorkflowAction
    data class DeleteInventory(val id: Int) : AdminWorkflowAction
    data class CreateInventory(val request: InventoryCreateRequest) : AdminWorkflowAction
    data class UpdateInventory(val id: Int, val request: InventoryUpdateRequest) : AdminWorkflowAction
    data class StockIn(val id: Int, val request: InventoryQuantityRequest) : AdminWorkflowAction
    data class StockOut(val id: Int, val request: InventoryQuantityRequest) : AdminWorkflowAction
    data class AdjustStock(val id: Int, val request: InventoryAdjustmentRequest) : AdminWorkflowAction
    data class CreateExpense(val request: ExpenseRequest) : AdminWorkflowAction
    data class UpdateExpense(val id: Int, val request: ExpenseRequest) : AdminWorkflowAction
    data class DeleteExpense(val id: Int) : AdminWorkflowAction
}

class AdminWorkflowViewModel(
    private val adminApi: AdminApi,
    private val sharedApi: SharedApi
) : ViewModel() {
    private val _state = MutableStateFlow(AdminWorkflowUiState())
    val state: StateFlow<AdminWorkflowUiState> = _state.asStateFlow()
    private var currentSection: String? = null
    private var loadJob: Job? = null
    private var profileRequest: Deferred<Map<String, Any?>>? = null

    init {
        refreshProfile()
    }

    fun load(request: AdminWorkflowRequest) {
        if (currentSection != request.section) {
            currentSection = request.section
            _state.value = _state.value.copy(data = null, errorMessage = null, message = null)
        }
        loadJob?.cancel()
        loadJob = viewModelScope.launch { loadRequest(request) }
    }

    fun perform(
        action: AdminWorkflowAction,
        request: AdminWorkflowRequest,
        reloadAfter: Boolean = true,
        onSuccess: (Any?) -> Unit = {}
    ) {
        viewModelScope.launch {
            _state.value = _state.value.copy(isBusy = true, errorMessage = null, message = null)
            try {
                val result = execute(action)
                val successMessage = when (result) {
                    is AdminMessageResponse -> result.message
                    is CreateBarberResponse -> result.message
                    is Map<*, *> -> result["message"]?.toString()
                    else -> null
                } ?: "Operación completada."
                _state.value = _state.value.copy(message = successMessage)
                onSuccess(result)
                if (reloadAfter && currentSection == request.section) load(request)
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                _state.value = _state.value.copy(
                    errorMessage = exception.message ?: "No se pudo completar la operación."
                )
            } finally {
                _state.value = _state.value.copy(isBusy = false)
            }
        }
    }

    fun loadSchedules(barberId: Int) {
        _state.value = _state.value.copy(schedules = emptyList(), errorMessage = null)
        viewModelScope.launch {
            try {
                val schedules = (adminApi.schedules(barberId)["schedules"] as? List<*>)
                    .asMapList()
                _state.value = _state.value.copy(schedules = schedules, errorMessage = null)
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                _state.value = _state.value.copy(
                    errorMessage = exception.message ?: "No se pudo consultar el horario."
                )
            }
        }
    }

    fun loadInventoryMovements(itemId: Int) {
        _state.value = _state.value.copy(movementRows = emptyList(), movementItemId = itemId)
        viewModelScope.launch {
            try {
                val movements = adminApi.inventoryMovements(itemId)
                _state.value = _state.value.copy(
                    movementRows = movements,
                    movementItemId = itemId,
                    errorMessage = null
                )
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                _state.value = _state.value.copy(
                    errorMessage = exception.message ?: "No se pudieron cargar los movimientos."
                )
            }
        }
    }

    fun clearInventoryMovements() {
        _state.value = _state.value.copy(movementRows = emptyList(), movementItemId = null)
    }

    fun showError(message: String) {
        _state.value = _state.value.copy(errorMessage = message)
    }

    fun dismissError() {
        _state.value = _state.value.copy(errorMessage = null)
    }

    private fun refreshProfile() {
        viewModelScope.launch {
            try {
                val profile = profileRequest().await()
                _state.value = _state.value.copy(profile = profile, profileError = null)
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                profileRequest = null
                _state.value = _state.value.copy(
                    profile = null,
                    profileError = exception.message ?: "No se pudo cargar el perfil del administrador."
                )
            }
        }
    }

    private fun profileRequest(): Deferred<Map<String, Any?>> {
        profileRequest?.takeUnless { it.isCancelled }?.let { return it }
        return viewModelScope.async { adminApi.profile() }
            .also { profileRequest = it }
    }

    private suspend fun loadRequest(request: AdminWorkflowRequest) {
        _state.value = _state.value.copy(isLoading = true, errorMessage = null)
        try {
            val data = when (request.section) {
                "ProfileView", "ProfileEdit" ->
                    _state.value.profile ?: profileRequest().await()
                "PostsWall" -> sharedApi.posts()
                "NovedadesAdmin" -> adminApi.availabilityNotices()
                "FilaConfig" -> adminApi.queueConfiguration()
                "HistorialBarberos" -> adminApi.barberHistory(
                    startDate = request.startDate,
                    endDate = request.endDate
                )
                "FidelidadConfig" -> adminApi.loyalty()
                "Notificaciones" -> sharedApi.notifications()
                "Comisiones" -> mapOf(
                    "commissions" to adminApi.commissions(request.startDate, request.endDate),
                    "configurations" to adminApi.commissionConfigurations()
                )
                "Reportes" -> adminApi.reports(request.startDate, request.endDate)
                "Ingresos" -> adminApi.income(request.startDate, request.endDate)
                "InventarioEgresos" -> mapOf(
                    "inventory" to adminApi.inventory(),
                    "expenses" to adminApi.expenses()
                )
                else -> adminApi.dashboard()
            }
            val profile = if (request.section == "ProfileView" || request.section == "ProfileEdit") {
                data as? Map<*, *>
            } else {
                _state.value.profile
            }
            _state.value = _state.value.copy(
                data = data,
                profile = profile,
                isLoading = false,
                errorMessage = null
            )
        } catch (exception: CancellationException) {
            throw exception
        } catch (exception: Exception) {
            _state.value = _state.value.copy(
                isLoading = false,
                errorMessage = exception.message ?: "No se pudo cargar la información."
            )
        }
    }

    private suspend fun execute(action: AdminWorkflowAction): Any? = when (action) {
        is AdminWorkflowAction.UpdateProfile -> {
            val result = adminApi.updateProfile(action.request)
            val profile = adminApi.profile()
            _state.value = _state.value.copy(profile = profile, profileError = null)
            result
        }
        is AdminWorkflowAction.UpdatePassword -> adminApi.updatePassword(action.request)
        is AdminWorkflowAction.DeletePost -> sharedApi.deletePost(action.id)
        is AdminWorkflowAction.SavePost -> {
            if (action.postId == null) sharedApi.createPost(action.content, action.image)
            else sharedApi.updatePost(action.postId, action.content, action.image)
        }
        is AdminWorkflowAction.UploadProfilePhoto -> sharedApi.uploadProfilePhoto(action.image)
        is AdminWorkflowAction.ToggleBarber -> adminApi.toggleBarber(action.id)
        is AdminWorkflowAction.CreateBarber -> adminApi.createBarber(action.request)
        is AdminWorkflowAction.RespondToNotice ->
            adminApi.respondAvailabilityNotice(action.id, action.request)
        is AdminWorkflowAction.UpdateSchedule -> adminApi.updateSchedule(action.request)
        is AdminWorkflowAction.UpdateBarbershop -> adminApi.updateBarbershop(action.request)
        AdminWorkflowAction.ToggleBarbershop -> adminApi.toggleBarbershop()
        is AdminWorkflowAction.DeleteService -> adminApi.deleteService(action.id)
        is AdminWorkflowAction.CreateService -> adminApi.createService(action.request)
        is AdminWorkflowAction.UpdateQueue -> adminApi.updateQueueConfiguration(action.request)
        AdminWorkflowAction.DeactivateQueue -> adminApi.deactivateQueue()
        is AdminWorkflowAction.TogglePromotion -> adminApi.togglePromotion(action.id)
        is AdminWorkflowAction.SavePromotion -> if (action.id == null) {
            adminApi.createPromotion(action.request)
        } else {
            adminApi.updatePromotion(action.id, action.request)
        }
        is AdminWorkflowAction.UpdateLoyalty -> adminApi.updateLoyalty(action.request)
        is AdminWorkflowAction.RedeemLoyalty -> adminApi.redeemLoyalty(action.clientId)
        AdminWorkflowAction.MarkAllNotificationsRead -> sharedApi.markAllNotificationsRead()
        is AdminWorkflowAction.MarkNotificationRead -> sharedApi.markNotificationRead(action.id)
        is AdminWorkflowAction.DeleteCommissionConfiguration ->
            adminApi.deleteCommissionConfiguration(action.id)
        is AdminWorkflowAction.CreateCommissionConfiguration ->
            adminApi.createCommissionConfiguration(action.request)
        is AdminWorkflowAction.CalculateCommissions -> adminApi.calculateCommissions(action.request)
        is AdminWorkflowAction.DeleteInventory -> adminApi.deleteInventory(action.id)
        is AdminWorkflowAction.CreateInventory -> adminApi.createInventory(action.request)
        is AdminWorkflowAction.UpdateInventory ->
            adminApi.updateInventory(action.id, action.request)
        is AdminWorkflowAction.StockIn -> adminApi.stockIn(action.id, action.request)
        is AdminWorkflowAction.StockOut -> adminApi.stockOut(action.id, action.request)
        is AdminWorkflowAction.AdjustStock -> adminApi.adjustStock(action.id, action.request)
        is AdminWorkflowAction.CreateExpense -> adminApi.createExpense(action.request)
        is AdminWorkflowAction.UpdateExpense ->
            adminApi.updateExpense(action.id, action.request)
        is AdminWorkflowAction.DeleteExpense -> adminApi.deleteExpense(action.id)
    }

    private fun List<*>?.asMapList(): List<Map<*, *>> =
        this?.filterIsInstance<Map<*, *>>().orEmpty()
}
