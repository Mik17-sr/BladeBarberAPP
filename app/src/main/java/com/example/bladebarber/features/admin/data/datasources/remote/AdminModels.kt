package com.example.bladebarber.features.admin.data.datasources.remote

import com.google.gson.annotations.SerializedName

data class AdminMessageResponse(val message: String)

data class AdminProfileUpdateRequest(
    val name: String,
    val username: String,
    val email: String,
    val phone: String
)

data class AdminPasswordUpdateRequest(
    @field:SerializedName("current_password") val currentPassword: String,
    val password: String,
    @field:SerializedName("password_confirmation") val passwordConfirmation: String
)

data class ScheduleHoursRequest(
    @field:SerializedName("start_time") val startTime: String,
    @field:SerializedName("end_time") val endTime: String
)

data class ScheduleUpdateRequest(
    @field:SerializedName("barber_id") val barberId: Int,
    val schedules: Map<String, ScheduleHoursRequest>
)

data class BarbershopUpdateRequest(
    @field:SerializedName("business_name") val businessName: String,
    @field:SerializedName("opening_time") val openingTime: String,
    @field:SerializedName("closing_time") val closingTime: String
)

data class ServiceCreateRequest(
    val name: String,
    val description: String?,
    val price: Double,
    @field:SerializedName("duration_minutes") val durationMinutes: Int
)

data class QueueConfigurationRequest(
    @field:SerializedName("start_date") val startDate: String,
    @field:SerializedName("end_date") val endDate: String,
    @field:SerializedName("service_interval_minutes") val serviceIntervalMinutes: Int
)

data class AvailabilityNoticeDecisionRequest(val decision: String)

data class PromotionRequest(
    val name: String,
    val description: String,
    val terms: String?,
    @field:SerializedName("start_date") val startDate: String,
    @field:SerializedName("expiration_date") val expirationDate: String
)

data class LoyaltyConfigurationRequest(
    @field:SerializedName("visit_threshold") val visitThreshold: Int,
    @field:SerializedName("benefit_description") val benefitDescription: String
)

data class InventoryCreateRequest(
    val name: String,
    val unit: String,
    @field:SerializedName("current_quantity") val currentQuantity: Double,
    @field:SerializedName("minimum_quantity") val minimumQuantity: Double,
    val description: String?
)

data class InventoryUpdateRequest(
    val name: String,
    val unit: String,
    @field:SerializedName("minimum_quantity") val minimumQuantity: Double,
    val description: String?
)

data class InventoryQuantityRequest(val quantity: Double, val reason: String?)

data class InventoryAdjustmentRequest(
    @field:SerializedName("new_quantity") val newQuantity: Double,
    val reason: String?
)

data class ExpenseRequest(
    val category: String,
    val description: String,
    val amount: Double,
    val date: String
)

data class CommissionConfigurationRequest(
    val percentage: Double,
    @field:SerializedName("effective_from") val effectiveFrom: String,
    @field:SerializedName("effective_until") val effectiveUntil: String?,
    @field:SerializedName("service_id") val serviceId: Int?
)

data class CommissionCalculationRequest(
    @field:SerializedName("start_date") val startDate: String,
    @field:SerializedName("end_date") val endDate: String
)

data class InventoryMovementDto(
    val type: String,
    val quantity: Double,
    val reason: String?,
    val username: String,
    val date: String
)

data class AdminReportsDto(
    @field:SerializedName("start_date") val startDate: String,
    @field:SerializedName("end_date") val endDate: String,
    @field:SerializedName("total_revenue") val totalRevenue: Double,
    @field:SerializedName("appointment_count") val appointmentCount: Int,
    @field:SerializedName("average_ticket") val averageTicket: Double,
    @field:SerializedName("daily_revenue") val dailyRevenue: List<DailyRevenueDto>,
    @field:SerializedName("popular_services") val popularServices: List<PopularServiceDto>
)

data class DailyRevenueDto(val date: String, val total: Double)

data class PopularServiceDto(
    val name: String,
    val frequency: Int,
    @field:SerializedName("total_revenue") val totalRevenue: Double
)

data class BarberHistoryDto(
    val data: List<AdminAppointmentDto>,
    val page: Int,
    @field:SerializedName("per_page") val perPage: Int,
    val total: Int
)

data class AdminAppointmentDto(
    @field:SerializedName("appointment_id") val id: Int,
    @field:SerializedName("appointment_date") val date: String,
    @field:SerializedName("appointment_time") val time: String,
    val status: String,
    val client: AdminUserDto?,
    val barber: AdminUserDto?,
    val services: List<AdminAppointmentServiceDto>,
    val subtotal: Double,
    val discount: Double,
    val total: Double,
    @field:SerializedName("duration_minutes") val durationMinutes: Int
)

data class AdminAppointmentServiceDto(
    val name: String,
    val price: Double,
    @field:SerializedName("duration_minutes") val durationMinutes: Int
)

data class AdminUserDto(val name: String)

data class CommissionDto(
    val id: Int,
    @field:SerializedName("barber_id") val barberId: Int,
    @field:SerializedName("appointment_id") val appointmentId: Int,
    @field:SerializedName("base_amount") val baseAmount: Double,
    val percentage: Double,
    @field:SerializedName("commission_amount") val commissionAmount: Double,
    val date: String
)

data class CommissionConfigurationDto(
    val id: Int,
    @field:SerializedName("service_id") val serviceId: Int?,
    val percentage: Double,
    @field:SerializedName("effective_from") val effectiveFrom: String,
    @field:SerializedName("effective_until") val effectiveUntil: String?
)
