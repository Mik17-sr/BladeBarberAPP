package com.example.bladebarber.features.client.presentation.views

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.bladebarber.core.theme.BladeCardBg
import com.example.bladebarber.core.theme.BladeError
import com.example.bladebarber.core.theme.BladeGold
import com.example.bladebarber.core.theme.BladeSuccess
import com.example.bladebarber.core.theme.BladeTextPrimary
import com.example.bladebarber.core.theme.BladeTextSecondary
import com.example.bladebarber.R
import com.example.bladebarber.features.client.data.datasources.remote.ClientApi
import com.example.bladebarber.features.client.data.models.BarberGameFinishRequestDto
import com.example.bladebarber.features.client.data.models.BarberGameHitDto
import com.example.bladebarber.features.client.data.models.BarberGameObjectDto
import com.example.bladebarber.features.client.data.models.BarberGameResultDto
import com.example.bladebarber.features.client.data.models.BarberGameRoundDto
import com.example.bladebarber.features.client.data.models.BarberGameStatusDto
import com.example.bladebarber.features.client.data.models.GameRewardDto
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import kotlin.math.max
import kotlin.math.sqrt

@Composable
fun BarberSliceGamePanel(
    api: ClientApi,
    hitTimes: Map<String, Int>,
    onHitTimesChanged: (Map<String, Int>) -> Unit,
    showRewards: Boolean = true,
    onRewardsChanged: (List<GameRewardDto>) -> Unit = {}
) {
    val scope = rememberCoroutineScope()
    var status by remember { mutableStateOf<BarberGameStatusDto?>(null) }
    var round by remember { mutableStateOf<BarberGameRoundDto?>(null) }
    var result by remember { mutableStateOf<BarberGameResultDto?>(null) }
    var elapsedMs by remember { mutableLongStateOf(0L) }
    var loading by remember { mutableStateOf(true) }
    var submitting by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    val latestElapsedMs = rememberUpdatedState(elapsedMs)
    val latestHitTimes = rememberUpdatedState(hitTimes)
    val loadFailedMessage = stringResource(R.string.game_load_failed)
    val resultFailedMessage = stringResource(R.string.game_result_failed)
    val startFailedMessage = stringResource(R.string.game_start_failed)

    suspend fun refreshStatus() {
        val refreshed = api.barberGameStatus()
        status = refreshed
        onRewardsChanged(refreshed.rewards)
        if (round == null && refreshed.activeRound != null) {
            round = refreshed.activeRound
            elapsedMs = refreshed.activeRound.elapsedMs.toLong()
        }
    }

    LaunchedEffect(api) {
        loading = true
        try {
            refreshStatus()
        } catch (exception: CancellationException) {
            throw exception
        } catch (exception: Exception) {
            error = exception.message ?: loadFailedMessage
        } finally {
            loading = false
        }
    }

    LaunchedEffect(round?.id) {
        val activeRound = round ?: return@LaunchedEffect
        val elapsedAtStart = activeRound.elapsedMs.toLong()
        val frameStart = withFrameNanos { it }
        while (latestElapsedMs.value < activeRound.durationMs) {
            val frame = withFrameNanos { it }
            elapsedMs = (elapsedAtStart + (frame - frameStart) / 1_000_000L)
                .coerceAtMost(activeRound.durationMs.toLong())
        }
        elapsedMs = activeRound.durationMs.toLong()
        submitting = true
        error = null
        try {
            result = api.finishBarberGame(
                activeRound.id,
                BarberGameFinishRequestDto(
                    hits = latestHitTimes.value.map { (objectId, hitElapsedMs) ->
                        BarberGameHitDto(objectId = objectId, elapsedMs = hitElapsedMs)
                    }
                )
            )
            status = api.barberGameStatus()
            onRewardsChanged(status!!.rewards)
            round = null
        } catch (exception: CancellationException) {
            throw exception
        } catch (exception: Exception) {
            error = exception.message ?: resultFailedMessage
            round = null
            try {
                status = api.barberGameStatus()
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (refreshException: Exception) {
                error = refreshException.message ?: error
            }
        } finally {
            submitting = false
        }
    }

    val currentRound = round
    val score = currentRound?.objects.orEmpty().filter { it.id in hitTimes.keys }
        .sumOf { if (it.kind == "herramienta") 1 else -2 }.coerceAtLeast(0)

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SectionCard(stringResource(R.string.game_title)) {
            Text(
                stringResource(R.string.game_instructions),
                color = BladeTextSecondary
            )
            status?.let { gameStatus ->
                Text(
                    stringResource(
                        R.string.game_prize,
                        gameStatus.targetScore,
                        gameStatus.rewardAmount
                    ),
                    color = BladeTextSecondary,
                    fontSize = 13.sp
                )
            }
            when {
                currentRound != null -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            stringResource(R.string.game_points, score, currentRound.targetScore),
                            color = BladeTextPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            stringResource(
                                R.string.game_time_seconds,
                                max(0, (currentRound.durationMs - elapsedMs.toInt() + 999) / 1000)
                            ),
                            color = BladeTextPrimary
                        )
                    }
                    LinearProgressIndicator(
                        progress = { (elapsedMs / currentRound.durationMs.toFloat()).coerceIn(0f, 1f) },
                        modifier = Modifier.fillMaxWidth()
                    )
                    BarberSliceArena(
                        round = currentRound,
                        elapsedMs = elapsedMs,
                        hitTimes = hitTimes,
                        onHit = onHitTimesChanged
                    )
                    if (submitting) Text(stringResource(R.string.game_validating), color = BladeTextSecondary)
                }
                status?.playedToday == true -> {
                    val todayResult = result
                    Text(
                        when {
                            todayResult?.won == true || status?.won == true -> stringResource(R.string.game_won_ready)
                            status?.roundState == "expired" -> stringResource(R.string.game_expired)
                            status?.score != null -> stringResource(R.string.game_score_today, status?.score ?: 0)
                            else -> stringResource(R.string.game_played_today)
                        },
                        color = if (todayResult?.won == true || status?.won == true) BladeSuccess else BladeTextSecondary,
                        fontWeight = FontWeight.SemiBold
                    )
                    status?.activeRound?.let { active ->
                        Button(
                            enabled = !loading && !submitting,
                            onClick = {
                                round = active
                                elapsedMs = active.elapsedMs.toLong()
                                result = null
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) { Text(stringResource(R.string.game_continue)) }
                    }
                }
                else -> {
                    Button(
                        enabled = !loading && !submitting,
                        onClick = {
                            scope.launch {
                                loading = true
                                error = null
                                try {
                                    val started = api.startBarberGame()
                                    round = started
                                    onHitTimesChanged(emptyMap())
                                    elapsedMs = started.elapsedMs.toLong()
                                    result = null
                                    status = status?.copy(
                                        playedToday = true,
                                        roundState = "in_progress",
                                        activeRound = started
                                    )
                                } catch (exception: CancellationException) {
                                    throw exception
                                } catch (exception: Exception) {
                                    error = exception.message ?: startFailedMessage
                                    try {
                                        refreshStatus()
                                    } catch (cancelled: CancellationException) {
                                        throw cancelled
                                    } catch (refreshException: Exception) {
                                        error = refreshException.message ?: error
                                    }
                                } finally {
                                    loading = false
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            if (loading) stringResource(R.string.game_loading)
                            else stringResource(R.string.game_play)
                        )
                    }
                }
            }
        }

        if (showRewards) {
            SectionCard(stringResource(R.string.game_rewards_title)) {
                val rewards = status?.rewards.orEmpty()
                if (rewards.isEmpty()) {
                    Text(stringResource(R.string.game_no_rewards), color = BladeTextSecondary)
                } else {
                    rewards.forEach { reward ->
                        RewardRow(reward)
                    }
                }
            }
        }
        error?.let { Text(it, color = BladeError, fontSize = 13.sp) }
    }
}

@Composable
private fun BarberSliceArena(
    round: BarberGameRoundDto,
    elapsedMs: Long,
    hitTimes: Map<String, Int>,
    onHit: (Map<String, Int>) -> Unit
) {
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .height(340.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(BladeCardBg)
    ) {
        val density = LocalDensity.current
        val widthPx = with(density) { maxWidth.toPx() }
        val heightPx = with(density) { maxHeight.toPx() }
        val arenaWidth = maxWidth
        val arenaHeight = maxHeight
        val hitRadiusPx = with(density) { 30.dp.toPx() }
        val latestElapsedMs = rememberUpdatedState(elapsedMs)
        val latestHitTimes = rememberUpdatedState(hitTimes)
        val latestOnHit = rememberUpdatedState(onHit)

        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(round.id, widthPx, heightPx) {
                    var previous: Offset? = null
                    var gestureHitTimes = latestHitTimes.value
                    detectDragGestures(
                        onDragStart = { point ->
                            gestureHitTimes = latestHitTimes.value
                            gestureHitTimes = registerSwipeHit(
                                point, null, round.objects, latestElapsedMs.value,
                                gestureHitTimes, latestOnHit.value,
                                widthPx, heightPx, hitRadiusPx
                            )
                            previous = point
                        },
                        onDragEnd = { previous = null },
                        onDragCancel = { previous = null }
                    ) { change, _ ->
                        val point = change.position
                        gestureHitTimes = registerSwipeHit(
                            point, previous, round.objects, latestElapsedMs.value,
                            gestureHitTimes, latestOnHit.value,
                            widthPx, heightPx, hitRadiusPx
                        )
                        previous = point
                        change.consume()
                    }
                }
        ) {
            round.objects.forEach { item ->
                val activeTime = elapsedMs - item.spawnMs
                if (activeTime in 0..item.durationMs.toLong() && item.id !in hitTimes) {
                    val progress = activeTime.toFloat() / item.durationMs
                    val centerY = arenaHeight * (0.8f - 0.9f * progress)
                    Box(
                        modifier = Modifier
                            .offset(
                                x = arenaWidth * item.x - 28.dp,
                                y = centerY - 28.dp
                            )
                            .size(56.dp)
                            .clip(CircleShape)
                            .background(if (item.kind == "herramienta") BladeGold else Color(0xFF80DEEA)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(item.icon, fontSize = 29.sp)
                    }
                }
            }
        }
    }
}

private fun registerSwipeHit(
    point: Offset,
    previous: Offset?,
    objects: List<BarberGameObjectDto>,
    elapsedMs: Long,
    hitTimes: Map<String, Int>,
    onHit: (Map<String, Int>) -> Unit,
    widthPx: Float,
    heightPx: Float,
    radiusPx: Float
): Map<String, Int> {
    val updatedHitTimes = hitTimes.toMutableMap()
    objects.forEach { item ->
        val activeTime = elapsedMs - item.spawnMs
        if (item.id in updatedHitTimes || activeTime !in 0..item.durationMs.toLong()) return@forEach
        val progress = activeTime.toFloat() / item.durationMs
        val center = Offset(widthPx * item.x, heightPx * (0.8f - 0.9f * progress))
        if (distanceToSegment(center, previous ?: point, point) <= radiusPx) {
            updatedHitTimes[item.id] = elapsedMs.toInt()
        }
    }
    if (updatedHitTimes.size != hitTimes.size) onHit(updatedHitTimes)
    return updatedHitTimes
}

private fun distanceToSegment(point: Offset, start: Offset, end: Offset): Float {
    val dx = end.x - start.x
    val dy = end.y - start.y
    val lengthSquared = dx * dx + dy * dy
    if (lengthSquared == 0f) return distance(point, start)
    val projection = (((point.x - start.x) * dx + (point.y - start.y) * dy) / lengthSquared)
        .coerceIn(0f, 1f)
    return distance(point, Offset(start.x + projection * dx, start.y + projection * dy))
}

private fun distance(first: Offset, second: Offset): Float {
    val dx = first.x - second.x
    val dy = first.y - second.y
    return sqrt(dx * dx + dy * dy)
}

@Composable
internal fun RewardRow(reward: GameRewardDto) {
    Text(
        stringResource(R.string.game_reward_item, reward.amount.toInt(), reward.expiresAt.take(10)),
        color = BladeSuccess,
        fontWeight = FontWeight.SemiBold
    )
}
