package com.barprep.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.barprep.app.data.BarPrepState
import com.barprep.app.data.DialInEntry
import com.barprep.app.ui.theme.LocalBarPrepPalette
import com.barprep.app.ui.theme.tabular
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DialInLogScreen(
    state: BarPrepState,
    venueId: String,
    onBack: () -> Unit,
) {
    val palette = LocalBarPrepPalette.current
    var showLogSheet by remember { mutableStateOf(false) }

    val venueName = state.books.firstOrNull { it.id == venueId }?.title ?: "Coffee Venue"
    val entries = state.dialIns.filter { it.venueId == venueId }
    val locked = state.latestLockedDialIn(venueId)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.canvas)
            .statusBarsPadding(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TextButton(onClick = onBack, modifier = Modifier.height(44.dp)) {
                Text("‹ Back", color = palette.primaryText, fontWeight = FontWeight.SemiBold)
            }
            Text("Espresso Dial-In Log", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = palette.primaryText)
            Button(
                onClick = { showLogSheet = true },
                modifier = Modifier.height(44.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = palette.sageMoss,
                    contentColor = palette.warmOatCream,
                ),
            ) {
                Text("+ Log Shot", fontWeight = FontWeight.Bold)
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Text(venueName, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = palette.softEucalyptus)
            }

            if (locked != null) {
                item {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.5.dp, palette.softEucalyptus, RoundedCornerShape(20.dp)),
                        shape = RoundedCornerShape(20.dp),
                        color = palette.elevated,
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Surface(color = palette.softEucalyptus, shape = RoundedCornerShape(999.dp)) {
                                    Text(
                                        text = "✓ LOCKED IN",
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = palette.warmOlive,
                                    )
                                }
                                Text(
                                    text = "${locked.timestampLabel} · ${locked.author}",
                                    fontSize = 12.sp,
                                    color = palette.secondaryText,
                                )
                            }

                            Text(
                                text = "${locked.beanName} · Day ${locked.roastDaysOff} off roast",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = palette.primaryText,
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                StatReadout("Dose", "${locked.doseGrams}g")
                                StatReadout("Yield", "${locked.yieldGrams}g")
                                StatReadout("Time", "${locked.timeSeconds}s")
                                StatReadout("Ratio", locked.ratioLabel)
                            }

                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Surface(color = palette.canvas, shape = RoundedCornerShape(8.dp)) {
                                    Text(
                                        text = "Grind: ${locked.grinderSetting}",
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                        style = MaterialTheme.typography.labelLarge.tabular(),
                                        color = palette.goldenCrema,
                                        fontWeight = FontWeight.Bold,
                                    )
                                }
                                locked.tastingTags.forEach { tag ->
                                    Surface(color = palette.canvas, shape = RoundedCornerShape(8.dp)) {
                                        Text(
                                            text = tag,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                            fontSize = 12.sp,
                                            color = palette.secondaryText,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                item {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, palette.elevatedBorder, RoundedCornerShape(18.dp)),
                        shape = RoundedCornerShape(18.dp),
                        color = palette.elevated,
                    ) {
                        Text(
                            text = "No morning dial-in logged yet. Tap \"+ Log Shot\" to record your first shot.",
                            modifier = Modifier.padding(20.dp),
                            color = palette.secondaryText,
                        )
                    }
                }
            }

            item {
                Text("Shift History", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = palette.primaryText)
            }

            items(entries, key = { it.id }) { entry ->
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, palette.elevatedBorder, RoundedCornerShape(16.dp)),
                    shape = RoundedCornerShape(16.dp),
                    color = palette.elevated,
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "${entry.doseGrams}g → ${entry.yieldGrams}g (${entry.timeSeconds}s · ${entry.ratioLabel}) · Grind ${entry.grinderSetting}",
                                style = MaterialTheme.typography.bodyMedium.tabular(),
                                fontWeight = FontWeight.Bold,
                                color = palette.primaryText,
                                modifier = Modifier.weight(1f),
                            )
                            FilterChip(
                                selected = entry.isLockedIn,
                                onClick = { state.toggleDialInLock(entry.id) },
                                modifier = Modifier.height(36.dp),
                                label = { Text(if (entry.isLockedIn) "Locked" else "Lock", fontSize = 11.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = palette.softEucalyptus,
                                    selectedLabelColor = palette.warmOlive,
                                ),
                            )
                        }
                        if (entry.notes.isNotBlank()) {
                            Text(entry.notes, fontSize = 13.sp, color = palette.secondaryText)
                        }
                        Text(
                            text = "${entry.timestampLabel} · ${entry.author} · ${entry.tastingTags.joinToString(", ")}",
                            fontSize = 11.sp,
                            color = palette.captionText,
                        )
                    }
                }
            }
        }
    }

    if (showLogSheet) {
        val seed = entries.firstOrNull()
        LogShotBottomSheet(
            venueId = venueId,
            seed = seed,
            onDismiss = { showLogSheet = false },
            onSave = { entry ->
                state.logDialInShot(entry)
                showLogSheet = false
            },
        )
    }
}

@Composable
private fun StatReadout(label: String, value: String) {
    val palette = LocalBarPrepPalette.current
    Column {
        Text(label, fontSize = 11.sp, color = palette.captionText)
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium.tabular(),
            fontWeight = FontWeight.Bold,
            color = palette.primaryText,
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun LogShotBottomSheet(
    venueId: String,
    seed: DialInEntry?,
    onDismiss: () -> Unit,
    onSave: (DialInEntry) -> Unit,
) {
    val palette = LocalBarPrepPalette.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var beanName by remember { mutableStateOf(seed?.beanName ?: "House Seasonal Blend") }
    var roastDays by remember { mutableIntStateOf(seed?.roastDaysOff ?: 9) }
    var waterTempC by remember { mutableIntStateOf(seed?.waterTempC ?: 93) }
    var grinder by remember { mutableDoubleStateOf(seed?.grinderSetting ?: 2.4) }
    var dose by remember { mutableDoubleStateOf(seed?.doseGrams ?: 18.0) }
    var yieldG by remember { mutableDoubleStateOf(seed?.yieldGrams ?: 36.0) }
    var timeS by remember { mutableIntStateOf(seed?.timeSeconds ?: 28) }
    var notes by remember { mutableStateOf("") }
    var lockIn by remember { mutableStateOf(true) }
    val selectedTags = remember { mutableStateListOf("Balanced") }

    val ratioText = if (dose > 0) {
        "1:${String.format(Locale.US, "%.1f", yieldG / dose)}"
    } else "1:2.0"

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = palette.canvas,
        contentColor = palette.primaryText,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text("Log Espresso Shot", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = palette.primaryText)

            OutlinedTextField(
                value = beanName,
                onValueChange = { beanName = it },
                label = { Text("Bean / Blend") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
            )

            StepperRow("Roast Days Off", "${roastDays}d", { if (roastDays > 0) roastDays-- }, { roastDays++ })
            StepperRow("Water Temp (°C)", "${waterTempC}°C", { if (waterTempC > 80) waterTempC-- }, { if (waterTempC < 100) waterTempC++ })
            StepperRow("Grinder Setting", String.format(Locale.US, "%.1f", grinder), { grinder = ((grinder - 0.1) * 10).roundToInt() / 10.0 }, { grinder = ((grinder + 0.1) * 10).roundToInt() / 10.0 })
            StepperRow("Dose (g)", String.format(Locale.US, "%.1f", dose), { dose = ((dose - 0.1) * 10).roundToInt() / 10.0 }, { dose = ((dose + 0.1) * 10).roundToInt() / 10.0 })
            StepperRow("Yield (g)", String.format(Locale.US, "%.1f", yieldG), { yieldG = ((yieldG - 0.5) * 10).roundToInt() / 10.0 }, { yieldG = ((yieldG + 0.5) * 10).roundToInt() / 10.0 })
            StepperRow("Time (s)", "${timeS}s", { if (timeS > 1) timeS-- }, { timeS++ })

            Surface(
                color = palette.elevated,
                shape = RoundedCornerShape(12.dp),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text("Live Ratio", color = palette.secondaryText)
                    Text(ratioText, style = MaterialTheme.typography.titleMedium.tabular(), fontWeight = FontWeight.Bold, color = palette.softEucalyptus)
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                listOf("Balanced", "Sweet", "Bright/Acidic", "Hollow", "Sour", "Bitter", "Channeling").forEach { tag ->
                    val active = selectedTags.contains(tag)
                    FilterChip(
                        selected = active,
                        onClick = { if (active) selectedTags.remove(tag) else selectedTags.add(tag) },
                        label = { Text(tag) },
                    )
                }
            }

            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text("Tasting / Dial-In Note") },
                modifier = Modifier.fillMaxWidth(),
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("Mark as Shift Locked-In", color = palette.primaryText, fontWeight = FontWeight.SemiBold)
                Switch(checked = lockIn, onCheckedChange = { lockIn = it })
            }

            Button(
                onClick = {
                    val timeLabel = SimpleDateFormat("hh:mm a", Locale.US).format(Date())
                    onSave(
                        DialInEntry(
                            id = "dial-${System.currentTimeMillis()}",
                            venueId = venueId,
                            beanName = beanName.ifBlank { "House Seasonal Blend" },
                            roastDaysOff = roastDays,
                            grinderSetting = grinder,
                            doseGrams = dose,
                            yieldGrams = yieldG,
                            timeSeconds = timeS,
                            waterTempC = waterTempC,
                            tastingTags = selectedTags.toList(),
                            notes = notes,
                            isLockedIn = lockIn,
                            author = "Barista",
                            timestampLabel = timeLabel,
                        ),
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = palette.sageMoss,
                    contentColor = palette.warmOatCream,
                ),
            ) {
                Text("Save Shot", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun StepperRow(
    label: String,
    valueText: String,
    onMinus: () -> Unit,
    onPlus: () -> Unit,
) {
    val palette = LocalBarPrepPalette.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, fontSize = 14.sp, color = palette.primaryText, modifier = Modifier.weight(1f))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
            OutlinedButton(onClick = onMinus, modifier = Modifier.height(44.dp)) {
                Text("−", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = palette.primaryText)
            }
            Text(
                text = valueText,
                style = MaterialTheme.typography.titleMedium.tabular(),
                fontWeight = FontWeight.Bold,
                color = palette.goldenCrema,
            )
            OutlinedButton(onClick = onPlus, modifier = Modifier.height(44.dp)) {
                Text("+", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = palette.primaryText)
            }
        }
    }
}
