package com.barprep.app.ui.screens

import android.content.Intent
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.barprep.app.data.BarPrepState
import com.barprep.app.data.PrepBatch
import com.barprep.app.data.PrepStatus
import com.barprep.app.data.RecipeSpec
import com.barprep.app.data.formatSeconds
import com.barprep.app.ui.components.OdometerText
import com.barprep.app.ui.components.SwipeActionCard
import com.barprep.app.ui.components.dragLift
import com.barprep.app.ui.components.rememberScrollVelocityTilt
import com.barprep.app.ui.components.velocityTilt
import com.barprep.app.ui.theme.LocalBarPrepPalette
import com.barprep.app.ui.theme.tabular
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun PrepHubScreen(
    state: BarPrepState,
    onRemakeRecipe: (RecipeSpec) -> Unit,
    onDiscardBatch: (PrepBatch) -> Unit,
    bottomContentPadding: Dp,
) {
    val palette = LocalBarPrepPalette.current
    val context = LocalContext.current
    var segment by remember { mutableStateOf("Active Batches") }
    val listState = rememberLazyListState()
    val tilt = rememberScrollVelocityTilt(listState)

    val now = state.nowMillis
    val activeBatches = state.prepBatches.filter {
        val st = it.status(now)
        st == PrepStatus.FRESH || st == PrepStatus.EXPIRING_SOON
    }
    val expiredOrArchive = state.prepBatches.filter {
        val st = it.status(now)
        st == PrepStatus.EXPIRED || st == PrepStatus.DISCARDED
    }
    val prepRecipes = state.recipes.filter { it.temp == "Prep" }

    val expiringTodayCount = state.prepBatches.count { it.status(now) == PrepStatus.EXPIRING_SOON }
    val expiredCount = state.prepBatches.count { it.status(now) == PrepStatus.EXPIRED }
    val activeTimerCount = state.activeTimers.count { it.isRunning }

    LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = 8.dp,
            bottom = bottomContentPadding + 16.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text("Prep & Shelf-Life Hub", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = palette.primaryText)
                Text("Swipe right to remake · Swipe left to discard", fontSize = 12.sp, color = palette.captionText)
            }
        }

        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MetricTile("Expiring Today", expiringTodayCount.toString(), palette.goldenCrema, Modifier.weight(1f))
                MetricTile("Expired", expiredCount.toString(), palette.roastedTerracotta, Modifier.weight(1f))
                MetricTile("Active Timers", activeTimerCount.toString(), palette.softEucalyptus, Modifier.weight(1f))
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                listOf("Active Batches", "Prep Queue", "Expired / Archive").forEach { seg ->
                    val selected = segment == seg
                    FilterChip(
                        selected = selected,
                        onClick = { segment = seg },
                        modifier = Modifier.height(44.dp),
                        label = { Text(seg, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = palette.sageMoss,
                            selectedLabelColor = palette.warmOatCream,
                            containerColor = palette.elevated,
                            labelColor = palette.secondaryText,
                        ),
                    )
                }
            }
        }

        item {
            Surface(
                modifier = Modifier.fillMaxWidth().border(1.dp, palette.elevatedBorder, RoundedCornerShape(20.dp)),
                shape = RoundedCornerShape(20.dp),
                color = palette.elevated,
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Shift Timers", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = palette.primaryText)
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        listOf(
                            Triple("shift-bloom", "Cold Brew Bloom", 134),
                            Triple("shift-steep", "Thai Tea Steep", 240),
                            Triple("shift-simmer", "Syrup Simmer", 300),
                        ).forEach { (id, label, secs) ->
                            OutlinedButton(
                                onClick = { state.startOrToggleTimer(id, label, secs) },
                                modifier = Modifier.height(44.dp),
                            ) {
                                Text(
                                    text = "$label · ${formatSeconds(secs)}",
                                    style = MaterialTheme.typography.labelMedium.tabular(),
                                    color = palette.softEucalyptus,
                                )
                            }
                        }
                    }
                }
            }
        }

        when (segment) {
            "Active Batches" -> {
                if (activeBatches.isEmpty()) {
                    item { EmptyPrepCard("No active prep batches. Start one from the Prep Queue tab.") }
                } else {
                    items(activeBatches, key = { it.id }) { batch ->
                        // Swipe Actions (#11) + Velocity Tilt (#7) + Drag Lift (#10)
                        SwipeActionCard(
                            onSwipeLeft = { onDiscardBatch(batch) },
                            onSwipeRight = {
                                state.recipes.firstOrNull { it.id == batch.recipeId }?.let(onRemakeRecipe)
                            },
                            leftColor = palette.roastedTerracotta,
                            rightColor = palette.sageMoss,
                            modifier = Modifier.velocityTilt(tilt).dragLift(),
                        ) {
                            PrepBatchCard(
                                batch = batch,
                                nowMillis = now,
                                onRemake = {
                                    state.recipes.firstOrNull { it.id == batch.recipeId }?.let(onRemakeRecipe)
                                },
                                onPrintLabel = {
                                    val df = SimpleDateFormat("MMM dd HH:mm", Locale.US)
                                    val labelPayload = "BARPREP LABEL\n${batch.name} (${batch.containerLabel})\nVenue: ${batch.venueName}\nMade: ${df.format(Date(batch.madeAtMillis))}\nExpires: ${df.format(Date(batch.expiresAtMillis))}"
                                    val intent = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(Intent.EXTRA_TEXT, labelPayload)
                                    }
                                    context.startActivity(Intent.createChooser(intent, "Print / Share Prep Label"))
                                },
                                onDiscard = { onDiscardBatch(batch) },
                            )
                        }
                    }
                }
            }

            "Prep Queue" -> {
                items(prepRecipes, key = { it.id }) { recipe ->
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .velocityTilt(tilt)
                            .dragLift()
                            .border(1.dp, palette.elevatedBorder, RoundedCornerShape(20.dp))
                            .clickable { onRemakeRecipe(recipe) },
                        shape = RoundedCornerShape(20.dp),
                        color = palette.elevated,
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(recipe.name, fontSize = 17.sp, fontWeight = FontWeight.Bold, color = palette.primaryText)
                                Text(
                                    "${recipe.glassware} · Shelf life ${(recipe.shelfLifeHours ?: 72) / 24}d",
                                    fontSize = 13.sp,
                                    color = palette.secondaryText,
                                )
                            }
                            Button(
                                onClick = { onRemakeRecipe(recipe) },
                                modifier = Modifier.height(44.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = palette.sageMoss, contentColor = palette.warmOatCream),
                            ) {
                                Text("Scale & Prep")
                            }
                        }
                    }
                }
            }

            else -> {
                if (expiredOrArchive.isEmpty()) {
                    item { EmptyPrepCard("No expired or discarded batches.") }
                } else {
                    items(expiredOrArchive, key = { it.id }) { batch ->
                        PrepBatchCard(
                            batch = batch,
                            nowMillis = now,
                            onRemake = {
                                state.recipes.firstOrNull { it.id == batch.recipeId }?.let(onRemakeRecipe)
                            },
                            onPrintLabel = {},
                            onDiscard = { onDiscardBatch(batch) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MetricTile(
    label: String,
    value: String,
    accent: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier,
) {
    val palette = LocalBarPrepPalette.current
    Surface(
        modifier = modifier.border(1.dp, palette.elevatedBorder, RoundedCornerShape(16.dp)),
        shape = RoundedCornerShape(16.dp),
        color = palette.elevated,
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            OdometerText(
                text = value,
                style = MaterialTheme.typography.headlineSmall.tabular().copy(fontWeight = FontWeight.Bold),
                color = accent,
            )
            Text(label, fontSize = 11.sp, color = palette.secondaryText)
        }
    }
}

@Composable
private fun PrepBatchCard(
    batch: PrepBatch,
    nowMillis: Long,
    onRemake: () -> Unit,
    onPrintLabel: () -> Unit,
    onDiscard: () -> Unit,
) {
    val palette = LocalBarPrepPalette.current
    val status = batch.status(nowMillis)
    val df = remember { SimpleDateFormat("MMM dd, h:mm a", Locale.US) }

    val (pillBg, pillFg, statusText) = when (status) {
        PrepStatus.FRESH -> {
            val remHours = ((batch.expiresAtMillis - nowMillis) / (3600L * 1000L)).coerceAtLeast(0)
            Triple(palette.sageMoss, palette.warmOatCream, "${remHours / 24}d ${remHours % 24}h left")
        }
        PrepStatus.EXPIRING_SOON -> Triple(
            palette.goldenCrema,
            palette.warmOlive,
            "Expires ${SimpleDateFormat("h:mm a", Locale.US).format(Date(batch.expiresAtMillis))}",
        )
        PrepStatus.EXPIRED -> Triple(palette.roastedTerracotta, palette.warmOatCream, "Expired · Discard")
        PrepStatus.DISCARDED -> Triple(palette.canvas, palette.captionText, "Discarded")
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, palette.elevatedBorder, RoundedCornerShape(20.dp)),
        shape = RoundedCornerShape(20.dp),
        color = palette.elevated,
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(batch.venueName, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = palette.softEucalyptus)
                    Text(batch.name, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = palette.primaryText)
                    Text(batch.containerLabel, fontSize = 13.sp, color = palette.secondaryText)
                }
                Surface(color = pillBg, shape = RoundedCornerShape(999.dp)) {
                    Text(
                        text = statusText,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        style = MaterialTheme.typography.labelSmall.tabular(),
                        fontWeight = FontWeight.Bold,
                        color = pillFg,
                    )
                }
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Made: ${df.format(Date(batch.madeAtMillis))}", fontSize = 12.sp, color = palette.captionText)
                Text("Exp: ${df.format(Date(batch.expiresAtMillis))}", fontSize = 12.sp, color = palette.captionText)
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = onRemake, modifier = Modifier.weight(1f).height(44.dp)) {
                    Text("Remake", fontSize = 12.sp, color = palette.primaryText)
                }
                if (status != PrepStatus.DISCARDED) {
                    OutlinedButton(onClick = onPrintLabel, modifier = Modifier.weight(1f).height(44.dp)) {
                        Text("Print Label", fontSize = 12.sp, color = palette.goldenCrema)
                    }
                    OutlinedButton(onClick = onDiscard, modifier = Modifier.height(44.dp)) {
                        Text("Discard", fontSize = 12.sp, color = palette.roastedTerracotta)
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyPrepCard(message: String) {
    val palette = LocalBarPrepPalette.current
    Surface(
        modifier = Modifier.fillMaxWidth().border(1.dp, palette.elevatedBorder, RoundedCornerShape(20.dp)),
        shape = RoundedCornerShape(20.dp),
        color = palette.elevated,
    ) {
        Text(text = message, modifier = Modifier.padding(24.dp), color = palette.secondaryText)
    }
}
