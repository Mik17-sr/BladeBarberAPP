package com.example.bladebarber.features.client.presentation.views

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.bladebarber.R
import com.example.bladebarber.core.theme.BladeCardBg
import com.example.bladebarber.core.theme.BladeError
import com.example.bladebarber.core.theme.BladeGold
import com.example.bladebarber.core.theme.BladeSuccess
import com.example.bladebarber.core.theme.BladeTextPrimary
import com.example.bladebarber.core.theme.BladeTextSecondary
import com.example.bladebarber.features.client.data.datasources.remote.ClientApi
import com.example.bladebarber.features.client.data.models.BarberSlotSpinDto
import com.example.bladebarber.features.client.data.models.BarberSlotStatusDto
import com.example.bladebarber.features.client.data.models.GameRewardDto
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.random.Random

private val slotSymbols = mapOf(
    "scissors" to "✂️",
    "comb" to "🪮",
    "clippers" to "💇",
    "razor" to "🪒",
    "brush" to "🧴",
    "barber_pole" to "💈",
    "soap" to "🧼",
    "mustache" to "🥸"
)

private val slotSymbolKeys = slotSymbols.keys.toList()

@Composable
fun BarberSlotGamePanel(
    api: ClientApi,
    onRewardsChanged: (List<GameRewardDto>) -> Unit
) {
    val scope = rememberCoroutineScope()
    var status by remember { mutableStateOf<BarberSlotStatusDto?>(null) }
    var latestSpin by remember { mutableStateOf<BarberSlotSpinDto?>(null) }
    var displayGrid by remember { mutableStateOf<List<List<String>>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var spinning by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    val loadFailed = stringResource(R.string.barber_slot_load_failed)
    val spinFailed = stringResource(R.string.barber_slot_spin_failed)

    suspend fun refreshStatus() {
        val refreshed = api.barberSlotStatus()
        status = refreshed
        latestSpin = refreshed.spins.lastOrNull()
        displayGrid = latestSpin?.symbols.orEmpty()
        onRewardsChanged(refreshed.rewards)
    }

    LaunchedEffect(api) {
        loading = true
        try {
            refreshStatus()
        } catch (exception: CancellationException) {
            throw exception
        } catch (exception: Exception) {
            error = exception.message ?: loadFailed
        } finally {
            loading = false
        }
    }

    LaunchedEffect(spinning) {
        while (spinning) {
            displayGrid = randomSlotGrid()
            delay(100)
        }
    }

    SectionCard(stringResource(R.string.barber_slot_title)) {
        Text(stringResource(R.string.barber_slot_instructions), color = BladeTextSecondary)
        Text(stringResource(R.string.barber_slot_paytable), color = BladeGold, fontWeight = FontWeight.SemiBold)
        status?.let {
            Text(
                stringResource(R.string.barber_slot_spins_left, it.spinsRemaining, it.spinsLimit),
                color = BladeTextPrimary,
                fontWeight = FontWeight.Bold
            )
        }

        if (loading || spinning) {
            LinearProgressIndicator(Modifier.fillMaxWidth())
        }
        SlotReels(displayGrid)

        latestSpin?.let { spin ->
            val reward = spin.reward
            Text(
                if (reward == null) stringResource(R.string.barber_slot_no_reward)
                else stringResource(R.string.barber_slot_reward, reward.amount),
                color = if (reward == null) BladeTextSecondary else BladeSuccess,
                fontWeight = FontWeight.SemiBold
            )
        }

        val spinsRemaining = status?.spinsRemaining ?: 0
        Button(
            enabled = !loading && !spinning && status != null && spinsRemaining > 0,
            onClick = {
                scope.launch {
                    spinning = true
                    error = null
                    try {
                        val result = api.spinBarberSlots()
                        delay(1_200)
                        latestSpin = result
                        displayGrid = result.symbols
                        status = status?.copy(
                            spinsUsed = result.spinNumber,
                            spinsRemaining = result.spinsRemaining,
                            spins = status?.spins.orEmpty() + result,
                            rewards = result.rewards
                        )
                        onRewardsChanged(result.rewards)
                    } catch (exception: CancellationException) {
                        throw exception
                    } catch (exception: Exception) {
                        error = exception.message ?: spinFailed
                        try {
                            refreshStatus()
                        } catch (cancelled: CancellationException) {
                            throw cancelled
                        } catch (refreshException: Exception) {
                            error = refreshException.message ?: error
                        }
                    } finally {
                        spinning = false
                    }
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                if (spinning) stringResource(R.string.barber_slot_spinning)
                else stringResource(R.string.barber_slot_spin)
            )
        }
        if (status?.spinsRemaining == 0) {
            Text(stringResource(R.string.barber_slot_out_of_spins), color = BladeTextSecondary)
        }
        if (status == null && !loading) {
            OutlinedButton(
                onClick = {
                    scope.launch {
                        loading = true
                        error = null
                        try {
                            refreshStatus()
                        } catch (exception: CancellationException) {
                            throw exception
                        } catch (exception: Exception) {
                            error = exception.message ?: loadFailed
                        } finally {
                            loading = false
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(stringResource(R.string.barber_slot_retry))
            }
        }
        error?.let { Text(it, color = BladeError, fontSize = 13.sp) }
    }
}

@Composable
private fun SlotReels(grid: List<List<String>>) {
    if (grid.isEmpty()) return

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(BladeCardBg)
            .padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        grid.forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                row.forEach { symbol ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .aspectRatio(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0xFF17191E))
                            .border(1.dp, BladeGold.copy(alpha = 0.35f), RoundedCornerShape(10.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            slotSymbols[symbol] ?: "✂️",
                            fontSize = 25.sp
                        )
                    }
                }
            }
        }
    }
}

private fun randomSlotGrid(): List<List<String>> {
    val symbols = List(15) { slotSymbolKeys[Random.nextInt(slotSymbolKeys.size)] }
    return symbols.chunked(5)
}
