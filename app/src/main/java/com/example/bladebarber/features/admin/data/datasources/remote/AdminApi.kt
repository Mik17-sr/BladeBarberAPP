package com.example.bladebarber.features.admin.data.datasources.remote

import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

data class CreateBarberRequest(
    val name: String,
    val username: String,
    val email: String,
    val phone: String?,
    val password: String
)

data class CreateBarberResponse(val message: String)

interface AdminApi {
    @GET("admin/dashboard")
    suspend fun dashboard(): Map<String, Any?>

    @GET("admin/profile")
    suspend fun profile(): Map<String, Any?>

    @PUT("admin/profile")
    suspend fun updateProfile(@Body body: AdminProfileUpdateRequest): AdminMessageResponse

    @PUT("admin/password")
    suspend fun updatePassword(@Body body: AdminPasswordUpdateRequest): AdminMessageResponse

    @POST("admin/barbers")
    suspend fun createBarber(@Body body: CreateBarberRequest): CreateBarberResponse

    @PATCH("admin/barbers/{id}/status")
    suspend fun toggleBarber(@Path("id") id: Int): Map<String, Any?>

    @GET("admin/schedules/{barber_id}")
    suspend fun schedules(@Path("barber_id") barberId: Int): Map<String, Any?>

    @PUT("admin/schedules")
    suspend fun updateSchedule(@Body body: ScheduleUpdateRequest): AdminMessageResponse

    @PATCH("admin/barbershop/status")
    suspend fun toggleBarbershop(): Map<String, Any?>

    @PUT("admin/barbershop")
    suspend fun updateBarbershop(@Body body: BarbershopUpdateRequest): AdminMessageResponse

    @POST("admin/services")
    suspend fun createService(@Body body: ServiceCreateRequest): AdminMessageResponse

    @DELETE("admin/services/{id}")
    suspend fun deleteService(@Path("id") id: Int): Map<String, Any?>

    @GET("admin/queue/configuration")
    suspend fun queueConfiguration(): Map<String, Any?>

    @POST("admin/queue/configuration")
    suspend fun updateQueueConfiguration(@Body body: QueueConfigurationRequest): AdminMessageResponse

    @POST("admin/queue/deactivate")
    suspend fun deactivateQueue(): Map<String, Any?>

    @GET("admin/availability-notices")
    suspend fun availabilityNotices(): List<Map<String, Any?>>

    @PATCH("admin/availability-notices/{id}/respond")
    suspend fun respondAvailabilityNotice(
        @Path("id") id: Int,
        @Body body: AvailabilityNoticeDecisionRequest
    ): AdminMessageResponse

    @POST("admin/promotions")
    suspend fun createPromotion(@Body body: PromotionRequest): AdminMessageResponse

    @PUT("admin/promotions/{id}")
    suspend fun updatePromotion(
        @Path("id") id: Int,
        @Body body: PromotionRequest
    ): AdminMessageResponse

    @PATCH("admin/promotions/{id}/status")
    suspend fun togglePromotion(@Path("id") id: Int): Map<String, Any?>

    @GET("admin/barber-history")
    suspend fun barberHistory(
        @Query("barber_id") barberId: Int? = null,
        @Query("start_date") startDate: String? = null,
        @Query("end_date") endDate: String? = null,
        @Query("page") page: Int = 1
    ): BarberHistoryDto

    @GET("admin/loyalty")
    suspend fun loyalty(): Map<String, Any?>

    @PUT("admin/loyalty/configuration")
    suspend fun updateLoyalty(@Body body: LoyaltyConfigurationRequest): AdminMessageResponse

    @POST("admin/loyalty/{client_id}/redeem")
    suspend fun redeemLoyalty(@Path("client_id") clientId: Int): Map<String, Any?>

    @GET("admin/reports")
    suspend fun reports(
        @Query("start_date") startDate: String? = null,
        @Query("end_date") endDate: String? = null
    ): AdminReportsDto

    @GET("admin/income")
    suspend fun income(
        @Query("start_date") startDate: String? = null,
        @Query("end_date") endDate: String? = null,
        @Query("barber_id") barberId: Int? = null,
        @Query("page") page: Int = 1
    ): Map<String, Any?>

    @GET("admin/inventory")
    suspend fun inventory(): List<Map<String, Any?>>

    @POST("admin/inventory")
    suspend fun createInventory(@Body body: InventoryCreateRequest): AdminMessageResponse

    @PUT("admin/inventory/{id}")
    suspend fun updateInventory(@Path("id") id: Int, @Body body: InventoryUpdateRequest): AdminMessageResponse

    @DELETE("admin/inventory/{id}")
    suspend fun deleteInventory(@Path("id") id: Int): Map<String, Any?>

    @GET("admin/inventory/{id}/movements")
    suspend fun inventoryMovements(@Path("id") id: Int): List<InventoryMovementDto>

    @POST("admin/inventory/{id}/stock-in")
    suspend fun stockIn(@Path("id") id: Int, @Body body: InventoryQuantityRequest): AdminMessageResponse

    @POST("admin/inventory/{id}/stock-out")
    suspend fun stockOut(@Path("id") id: Int, @Body body: InventoryQuantityRequest): AdminMessageResponse

    @POST("admin/inventory/{id}/adjust")
    suspend fun adjustStock(@Path("id") id: Int, @Body body: InventoryAdjustmentRequest): AdminMessageResponse

    @GET("admin/expenses")
    suspend fun expenses(
        @Query("start_date") startDate: String? = null,
        @Query("end_date") endDate: String? = null,
        @Query("category") category: String? = null,
        @Query("page") page: Int = 1
    ): Map<String, Any?>

    @POST("admin/expenses")
    suspend fun createExpense(@Body body: ExpenseRequest): AdminMessageResponse

    @PUT("admin/expenses/{id}")
    suspend fun updateExpense(@Path("id") id: Int, @Body body: ExpenseRequest): AdminMessageResponse

    @DELETE("admin/expenses/{id}")
    suspend fun deleteExpense(@Path("id") id: Int): Map<String, Any?>

    @GET("admin/commissions")
    suspend fun commissions(
        @Query("start_date") startDate: String? = null,
        @Query("end_date") endDate: String? = null,
        @Query("barber_id") barberId: Int? = null
    ): List<CommissionDto>

    @GET("admin/commissions/configuration")
    suspend fun commissionConfigurations(): List<CommissionConfigurationDto>

    @POST("admin/commissions/configuration")
    suspend fun createCommissionConfiguration(@Body body: CommissionConfigurationRequest): AdminMessageResponse

    @DELETE("admin/commissions/configuration/{id}")
    suspend fun deleteCommissionConfiguration(@Path("id") id: Int): Map<String, Any?>

    @POST("admin/commissions/calculate")
    suspend fun calculateCommissions(@Body body: CommissionCalculationRequest): AdminMessageResponse
}
