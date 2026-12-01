package com.example.bladebarber.features.client.data.models

import com.google.gson.annotations.SerializedName

data class ClientDashboardDto(
    val services: List<ServiceDto>,
    val barbers: List<BarberDto>,
    val posts: List<PostDto>,
    val appointments: List<AppointmentDto>,
    @SerializedName("queue_active")
    val queueActive: Boolean
)

data class ServiceDto(
    @SerializedName("service_id")
    val id: Int,
    val name: String,
    val description: String?,
    val price: Double,
    @SerializedName("duration_minutes")
    val durationMinutes: Int
)

data class BarberDto(
    @SerializedName("barber_id")
    val id: Int,
    @SerializedName("username")
    val user: PublicUserDto
)

data class PostDto(
    @SerializedName("post_id")
    val id: Int,
    val content: String,
    val date: String,
    val images: List<String>
)

data class AppointmentDto(
    @SerializedName("appointment_id")
    val id: Int,
    @SerializedName("appointment_date")
    val date: String,
    @SerializedName("appointment_time")
    val time: String,
    val status: String,
    @SerializedName("barber_id")
    val barberId: Int,
    val barber: PublicUserDto?,
    val services: List<ServiceDto>,
    val subtotal: Double = 0.0,
    val discount: Double = 0.0,
    val total: Double,
    @SerializedName("duration_minutes")
    val durationMinutes: Int
)

data class BarberGameObjectDto(
    @SerializedName("object_id")
    val id: String,
    val kind: String,
    val item: String,
    val icon: String,
    @SerializedName("spawn_ms")
    val spawnMs: Int,
    @SerializedName("duration_ms")
    val durationMs: Int,
    val x: Float
)

data class BarberGameRoundDto(
    @SerializedName("round_id")
    val id: Int,
    @SerializedName("duration_ms")
    val durationMs: Int,
    @SerializedName("target_score")
    val targetScore: Int,
    @SerializedName("elapsed_ms")
    val elapsedMs: Int = 0,
    val objects: List<BarberGameObjectDto>
)

data class GameRewardDto(
    @SerializedName("reward_id")
    val id: Int,
    val amount: Double,
    @SerializedName("expires_at")
    val expiresAt: String
)

data class BarberGameStatusDto(
    @SerializedName("played_today")
    val playedToday: Boolean,
    @SerializedName("round_state")
    val roundState: String?,
    val score: Int?,
    val won: Boolean?,
    @SerializedName("target_score")
    val targetScore: Int,
    @SerializedName("reward_amount")
    val rewardAmount: Double,
    @SerializedName("active_round")
    val activeRound: BarberGameRoundDto?,
    val rewards: List<GameRewardDto>
)

data class BarberGameHitDto(
    @SerializedName("object_id")
    val objectId: String,
    @SerializedName("elapsed_ms")
    val elapsedMs: Int
)

data class BarberGameFinishRequestDto(
    val hits: List<BarberGameHitDto>
)

data class BarberGameResultDto(
    val score: Int,
    @SerializedName("target_score")
    val targetScore: Int,
    val won: Boolean,
    val reward: GameRewardDto?
)

data class BarberSlotSpinDto(
    @SerializedName("spin_id")
    val id: Int,
    @SerializedName("spin_number")
    val spinNumber: Int,
    val symbols: List<List<String>>,
    val reward: GameRewardDto?,
    @SerializedName("spins_remaining")
    val spinsRemaining: Int = 0,
    val rewards: List<GameRewardDto> = emptyList()
)

data class BarberSlotStatusDto(
    @SerializedName("spins_limit")
    val spinsLimit: Int,
    @SerializedName("spins_used")
    val spinsUsed: Int,
    @SerializedName("spins_remaining")
    val spinsRemaining: Int,
    val spins: List<BarberSlotSpinDto>,
    val rewards: List<GameRewardDto>
)

data class PublicUserDto(
    @SerializedName("user_id")
    val id: Int,
    val name: String,
    val username: String,
    val email: String,
    val phone: String?,
    val role: String,
    val photo: String?
)
