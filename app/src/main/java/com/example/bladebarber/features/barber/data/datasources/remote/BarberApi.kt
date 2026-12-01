package com.example.bladebarber.features.barber.data.datasources.remote

import kotlin.jvm.JvmSuppressWildcards
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface BarberApi {
    @GET("barber/dashboard") suspend fun dashboard(): Map<String, Any?>
    @GET("barber/profile") suspend fun profile(): Map<String, Any?>
    @JvmSuppressWildcards
    @PUT("barber/profile") suspend fun updateProfile(@Body body: Map<String, Any?>): Map<String, Any?>
    @PUT("barber/password") suspend fun updatePassword(@Body body: Map<String, String>): Map<String, Any?>
    @GET("barber/schedule")
    suspend fun schedule(
        @Query("week_start") weekStart: String? = null,
        @Query("selected_date") selectedDate: String? = null
    ): Map<String, Any?>
    @GET("barber/team") suspend fun team(): Map<String, Any?>
    @GET("barber/shop") suspend fun shop(): Map<String, Any?>
    @GET("barber/appointments/to-serve") suspend fun appointmentsToServe(): List<Map<String, Any?>>
    @PATCH("barber/appointments/{id}/status")
    suspend fun updateAppointmentStatus(
        @Path("id") id: Int,
        @Body body: Map<String, String>
    ): Map<String, Any?>
    @DELETE("barber/appointments/{id}")
    suspend fun cancelAppointment(@Path("id") id: Int): Map<String, Any?>
    @POST("barber/appointments/{id}/complete")
    @JvmSuppressWildcards
    suspend fun completeAppointment(
        @Path("id") id: Int,
        @Body body: Map<String, Any?>
    ): Map<String, Any?>
    @PATCH("barber/appointments/{id}/reschedule")
    suspend fun rescheduleAppointment(
        @Path("id") id: Int,
        @Body body: Map<String, String>
    ): Map<String, Any?>
    @GET("barber/queue") suspend fun queue(): Map<String, Any?>
    @POST("barber/queue/{id}/start") suspend fun startTurn(@Path("id") id: Int): Map<String, Any?>
    @POST("barber/queue/{id}/finish") suspend fun finishTurn(@Path("id") id: Int, @Body body: Map<String, String>): Map<String, Any?>
    @POST("barber/queue/{id}/cancel") suspend fun cancelTurn(@Path("id") id: Int): Map<String, Any?>
    @JvmSuppressWildcards
    @POST("barber/services") suspend fun createService(@Body body: Map<String, Any?>): Map<String, Any?>
    @POST("barber/lunch-blocks") suspend fun createLunchBlock(@Body body: Map<String, String>): Map<String, Any?>
    @POST("barber/availability-notices")
    suspend fun createAvailabilityNotice(@Body body: Map<String, String>): Map<String, Any?>
    @GET("barber/history")
    suspend fun history(
        @Query("start_date") startDate: String? = null,
        @Query("end_date") endDate: String? = null,
        @Query("page") page: Int = 1
    ): Map<String, Any?>
    @DELETE("barber/posts/{id}")
    suspend fun deletePost(@Path("id") id: Int): Map<String, Any?>
}
