package com.example.bladebarber.features.client.data.datasources.remote

import com.example.bladebarber.features.client.data.models.BarberGameFinishRequestDto
import com.example.bladebarber.features.client.data.models.BarberGameResultDto
import com.example.bladebarber.features.client.data.models.BarberGameRoundDto
import com.example.bladebarber.features.client.data.models.BarberGameStatusDto
import com.example.bladebarber.features.client.data.models.BarberSlotSpinDto
import com.example.bladebarber.features.client.data.models.BarberSlotStatusDto
import com.example.bladebarber.features.client.data.models.ClientDashboardDto
import com.example.bladebarber.features.client.data.models.GameRewardDto
import kotlin.jvm.JvmSuppressWildcards
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface ClientApi {
    @GET("client/dashboard")
    suspend fun getDashboard(): ClientDashboardDto

    @GET("client/profile")
    suspend fun getProfile(): Map<String, Any?>

    @JvmSuppressWildcards
    @PUT("client/profile")
    suspend fun updateProfile(@Body body: Map<String, Any?>): Map<String, Any?>

    @PUT("client/password")
    suspend fun updatePassword(@Body body: Map<String, String>): Map<String, Any?>

    @GET("barbers/{barber_id}/availability")
    suspend fun barberAvailability(@Path("barber_id") barberId: Int): Map<String, Any?>

    @GET("appointments/available-slots")
    suspend fun availableSlots(
        @Query("appointment_date") date: String,
        @Query("barber_id") barberId: Int,
        @Query("appointment_id") appointmentId: Int? = null,
        @Query("duration_minutes") durationMinutes: Int = 30
    ): List<Map<String, Any?>>

    @JvmSuppressWildcards
    @POST("appointments")
    suspend fun createAppointment(@Body body: Map<String, Any?>): Map<String, Any?>

    @GET("appointments/{appointment_id}/reschedule")
    suspend fun rescheduleInfo(@Path("appointment_id") appointmentId: Int): Map<String, Any?>

    @JvmSuppressWildcards
    @PUT("appointments/{appointment_id}/reschedule")
    suspend fun rescheduleAppointment(
        @Path("appointment_id") appointmentId: Int,
        @Body body: Map<String, Any?>
    ): Map<String, Any?>

    @PATCH("appointments/{appointment_id}/cancel")
    suspend fun cancelAppointment(@Path("appointment_id") appointmentId: Int): Map<String, Any?>

    @GET("queue/me")
    suspend fun myQueueEntry(): Map<String, Any?>

    @JvmSuppressWildcards
    @POST("queue/join")
    suspend fun joinQueue(@Body body: Map<String, Any?>): Map<String, Any?>

    @DELETE("queue/leave")
    suspend fun leaveQueue(): Map<String, Any?>

    @GET("reviews/appointments/{appointment_id}")
    suspend fun reviewForm(@Path("appointment_id") appointmentId: Int): Map<String, Any?>

    @JvmSuppressWildcards
    @POST("reviews/appointments/{appointment_id}")
    suspend fun submitReview(
        @Path("appointment_id") appointmentId: Int,
        @Body body: Map<String, Any?>
    ): Map<String, Any?>

    @GET("barbers/{barber_id}/reviews")
    suspend fun barberReviews(@Path("barber_id") barberId: Int): Map<String, Any?>

    @GET("promotions/active")
    suspend fun activePromotions(): List<Map<String, Any?>>

    @GET("loyalty/me")
    suspend fun myLoyalty(): Map<String, Any?>

    @GET("games/barber-slice/status")
    suspend fun barberGameStatus(): BarberGameStatusDto

    @POST("games/barber-slice/rounds")
    suspend fun startBarberGame(): BarberGameRoundDto

    @POST("games/barber-slice/rounds/{round_id}/finish")
    suspend fun finishBarberGame(
        @Path("round_id") roundId: Int,
        @Body body: BarberGameFinishRequestDto
    ): BarberGameResultDto

    @GET("games/barber-slots/status")
    suspend fun barberSlotStatus(): BarberSlotStatusDto

    @POST("games/barber-slots/spin")
    suspend fun spinBarberSlots(): BarberSlotSpinDto

    @GET("game-rewards")
    suspend fun availableGameRewards(): List<GameRewardDto>
}
