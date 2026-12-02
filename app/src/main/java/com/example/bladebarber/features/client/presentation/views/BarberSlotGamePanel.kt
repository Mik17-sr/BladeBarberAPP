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
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Icon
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
import com.example.bladebarber.core.theme.BladeGold
import com.example.bladebarber.core.theme.BladeGoldVariant
import com.example.bladebarber.core.theme.BladeTextPrimary
import com.example.bladebarber.core.theme.BladeTextSecondary
import com.example.bladebarber.features.client.data.models.BarberSlotSpinDto
import com.example.bladebarber.features.client.data.models.BarberSlotStatusDto
import com.example.bladebarber.features.client.data.models.GameRewardDto
import com.example.bladebarber.features.client.presentation.viewmodels.ClientWorkflowViewModel
import com.example.bladebarber.features.shared.presentation.views.BladeInsetRow
import com.example.bladebarber.features.shared.presentation.views.BladeLoadingBar
import com.example.bladebarber.features.shared.presentation.views.BladeNoticeBanner
import com.example.bladebarber.features.shared.presentation.views.BladePrimaryButton
import com.example.bladebarber.features.shared.presentation.views.BladeSecondaryButton
import com.example.bladebarber.features.shared.presentation.views.BladeSectionCard
import com.example.bladebarber.features.shared.presentation.views.BladeStatusPill
import com.example.bladebarber.features.shared.presentation.views.BladeTone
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
    viewModel: ClientWorkflowViewModel,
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

    fun refreshStatus() {
        loading = true
        viewModel.loadBarberSlotStatus(
            onSuccess = { refreshed ->
                status = refreshed
                latestSpin = refreshed.spins.lastOrNull()
                displayGrid = latestSpin?.symbols.orEmpty()
                onRewardsChanged(refreshed.rewards)
                loading = false
            },
            onError = { message ->
                error = message.ifBlank { loadFailed }
                loading = false
            }
        )
    }

    LaunchedEffect(viewModel) { refreshStatus() }

    LaunchedEffect(spinning) {
        while (spinning) {
            displayGrid = randomSlotGrid()
            delay(100)
        }
    }

    BladeSectionCard(
        title = stringResource(R.string.barber_slot_title),
        subtitle = stringResource(R.string.barber_slot_instructions),
        icon = Icons.Default.Casino,
        trailing = status?.let { current ->
            { BladeStatusPill(text = "${current.spinsRemaining}/${current.spinsLimit}", tone = BladeTone.Gold, icon = Icons.Default.Refresh) }
        }
    ) {
        BladeInsetRow {
            Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = BladeGold, modifier = Modifier.size(18.dp))
            Text(
                stringResource(R.string.barber_slot_paytable),
                color = BladeGoldVariant,
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.sp,
                modifier = Modifier.weight(1f)
            )
        }
        status?.let {
            Text(
                stringResource(R.string.barber_slot_spins_left, it.spinsRemaining, it.spinsLimit),
                color = BladeTextPrimary,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp
            )
        }

        if (loading || spinning) {
            BladeLoadingBar()
        }
        SlotReels(displayGrid)

        latestSpin?.let { spin ->
            val reward = spin.reward
            BladeNoticeBanner(
                text = if (reward == null) stringResource(R.string.barber_slot_no_reward)
                else stringResource(R.string.barber_slot_reward, reward.amount),
                tone = if (reward == null) BladeTone.Info else BladeTone.Success
            )
        }

        val spinsRemaining = status?.spinsRemaining ?: 0
        BladePrimaryButton(
            text = if (spinning) stringResource(R.string.barber_slot_spinning)
            else stringResource(R.string.barber_slot_spin),
            icon = Icons.Default.Casino,
            enabled = !loading && !spinning && status != null && spinsRemaining > 0,
            onClick = {
                spinning = true
                error = null
                viewModel.spinBarberSlots(
                    onSuccess = { result ->
                        scope.launch {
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
                        spinning = false
                        }
                    },
                    onError = { message ->
                        error = message.ifBlank { spinFailed }
                        spinning = false
                        refreshStatus()
                    }
                )
            },
            modifier = Modifier.fillMaxWidth()
        )
        if (status?.spinsRemaining == 0) {
            Text(stringResource(R.string.barber_slot_out_of_spins), color = BladeTextSecondary, fontSize = 13.sp)
        }
        if (status == null && !loading) {
            BladeSecondaryButton(
                text = stringResource(R.string.barber_slot_retry),
                icon = Icons.Default.Refresh,
                onClick = {
                    error = null
                    refreshStatus()
                },
                modifier = Modifier.fillMaxWidth()
            )
        }
        error?.let { BladeNoticeBanner(text = it, tone = BladeTone.Danger) }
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
            .border(1.dp, BladeGold.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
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
