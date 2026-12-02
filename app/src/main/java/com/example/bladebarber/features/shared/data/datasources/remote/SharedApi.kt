package com.example.bladebarber.features.shared.data.datasources.remote

import okhttp3.RequestBody
import okhttp3.MultipartBody
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.HTTP
import retrofit2.http.Multipart
import retrofit2.http.PATCH
import retrofit2.http.Body
import retrofit2.http.Part
import retrofit2.http.Path
import retrofit2.http.PUT
import retrofit2.http.POST

data class DeviceTokenRequest(val token: String)

interface SharedApi {
    @GET("posts")
    suspend fun posts(): List<Map<String, Any?>>

    @GET("notifications")
    suspend fun notifications(): Map<String, Any?>

    @PUT("notifications/device-token")
    suspend fun registerDeviceToken(@Body body: DeviceTokenRequest): Map<String, Any?>

    @HTTP(method = "DELETE", path = "notifications/device-token", hasBody = true)
    suspend fun unregisterDeviceToken(@Body body: DeviceTokenRequest): Map<String, Any?>

    @PATCH("notifications/{id}/read")
    suspend fun markNotificationRead(@Path("id") id: Int): Map<String, Any?>

    @PATCH("notifications/read-all")
    suspend fun markAllNotificationsRead(): Map<String, Any?>

    @Multipart
    @retrofit2.http.POST("posts")
    suspend fun createPost(
        @Part("content") content: RequestBody,
        @Part image: MultipartBody.Part? = null
    ): Map<String, Any?>

    @DELETE("posts/{id}")
    suspend fun deletePost(@Path("id") id: Int): Map<String, Any?>

    @Multipart
    @retrofit2.http.PUT("posts/{id}")
    suspend fun updatePost(
        @Path("id") id: Int,
        @Part("content") content: RequestBody,
        @Part image: MultipartBody.Part? = null
    ): Map<String, Any?>

    @Multipart
    @retrofit2.http.PUT("profile/photo")
    suspend fun uploadProfilePhoto(
        @Part image: MultipartBody.Part
    ): Map<String, Any?>
}
