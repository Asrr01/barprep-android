package com.barprep.app.ui.screens

import android.content.Intent
import androidx.compose.foundation.border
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.barprep.app.data.BarPrepState
import com.barprep.app.ui.components.SmashToggle
import com.barprep.app.ui.theme.LocalBarPrepPalette

@Composable
fun TeamScreen(
    state: BarPrepState,
    onTriggerInkWipe: (Boolean, Offset) -> Unit,
    bottomContentPadding: Dp,
) {
    val palette = LocalBarPrepPalette.current
    val context = LocalContext.current
    var toggleOrigin by remember { mutableStateOf(Offset(700f, 360f)) }
    var showImportDialog by remember { mutableStateOf(false) }
    var importText by remember { mutableStateOf("") }
    var ingredientSearch by remember { mutableStateOf("") }

    LazyColumn(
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
            Text(
                text = "Team & Shift Settings",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = palette.primaryText,
            )
        }

        // 86'd / Out-of-Stock Ingredient Tracker
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, palette.elevatedBorder, RoundedCornerShape(20.dp)),
                shape = RoundedCornerShape(20.dp),
                color = palette.elevated,
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "86'D / OUT-OF-STOCK INGREDIENTS (${state.eightySixedIngredients.size})",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = palette.roastedTerracotta,
                    )
                    OutlinedTextField(
                        value = ingredientSearch,
                        onValueChange = { ingredientSearch = it },
                        placeholder = { Text("Tap an ingredient to 86 or restore...") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                    )
                    val matchingIngredients = state.allKnownIngredients().filter {
                        ingredientSearch.isBlank() || it.contains(ingredientSearch.trim(), ignoreCase = true)
                    }.take(18)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        matchingIngredients.forEach { ingName ->
                            val is86d = state.isIngredientEightySixed(ingName)
                            FilterChip(
                                selected = is86d,
                                onClick = { state.toggleIngredientEightySix(ingName) },
                                modifier = Modifier.height(44.dp),
                                label = { Text(if (is86d) "86'd: $ingName" else ingName) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = palette.roastedTerracotta,
                                    selectedLabelColor = palette.warmOatCream,
                                    containerColor = palette.canvas,
                                    labelColor = palette.secondaryText,
                                ),
                            )
                        }
                    }
                }
            }
        }

        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, palette.elevatedBorder, RoundedCornerShape(20.dp)),
                shape = RoundedCornerShape(20.dp),
                color = palette.elevated,
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Dark Olive Canvas", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = palette.primaryText)
                        Text("Low-glare backdrop for bars & cafés (off = Warm Oat Light)", fontSize = 12.sp, color = palette.secondaryText)
                    }
                    SmashToggle(
                        checked = state.darkOliveTheme,
                        onCheckedChange = { targetDark ->
                            onTriggerInkWipe(targetDark, toggleOrigin)
                        },
                        modifier = Modifier.onGloballyPositioned { coords ->
                            val pos = coords.positionInRoot()
                            toggleOrigin = Offset(pos.x + coords.size.width / 2f, pos.y + coords.size.height / 2f)
                        },
                    )
                }
            }
        }

        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, palette.elevatedBorder, RoundedCornerShape(20.dp)),
                shape = RoundedCornerShape(20.dp),
                color = palette.elevated,
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Fast Mode (Rush)", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = palette.primaryText)
                        Text("Skip decorative shimmer & button delays during peak rush", fontSize = 12.sp, color = palette.secondaryText)
                    }
                    SmashToggle(
                        checked = state.fastMode,
                        onCheckedChange = { state.toggleFastMode() },
                    )
                }
            }
        }

        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, palette.elevatedBorder, RoundedCornerShape(20.dp)),
                shape = RoundedCornerShape(20.dp),
                color = palette.elevated,
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("SHIFT ROSTER", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = palette.softEucalyptus)
                    RosterRow("Maya Santos", "Head Barista · Opening", "06:00 AM – 02:00 PM")
                    RosterRow("Sam Rivera", "Espresso Lead · Dial-In", "07:00 AM – 03:00 PM")
                    RosterRow("Leo Cruz", "Barista · Mid Shift", "11:00 AM – 07:00 PM")
                }
            }
        }

        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, palette.elevatedBorder, RoundedCornerShape(20.dp)),
                shape = RoundedCornerShape(20.dp),
                color = palette.elevated,
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("OFFLINE STORAGE & BACKUP", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = palette.goldenCrema)
                    Text(
                        "${state.books.size} Menu Books · ${state.recipes.size} Recipes · ${state.prepBatches.size} Prep Batches",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = palette.primaryText,
                    )
                    Text(
                        "All recipes, cover styles, dial-in logs, 86'd items, and prep timers are stored locally on your device.",
                        fontSize = 12.sp,
                        color = palette.secondaryText,
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedButton(
                            onClick = {
                                val json = state.exportBackupJson()
                                val intent = Intent(Intent.ACTION_SEND).apply {
                                    type = "application/json"
                                    putExtra(Intent.EXTRA_TEXT, json)
                                }
                                context.startActivity(Intent.createChooser(intent, "Export BarPrep JSON"))
                            },
                            modifier = Modifier.weight(1f).height(44.dp),
                        ) {
                            Text("Export JSON", color = palette.goldenCrema, fontSize = 12.sp)
                        }
                        OutlinedButton(
                            onClick = { showImportDialog = true },
                            modifier = Modifier.weight(1f).height(44.dp),
                        ) {
                            Text("Import JSON", color = palette.primaryText, fontSize = 12.sp)
                        }
                    }
                }
            }
        }
    }

    if (showImportDialog) {
        AlertDialog(
            onDismissRequest = { showImportDialog = false },
            containerColor = palette.elevated,
            title = { Text("Import Recipes JSON", color = palette.primaryText, fontWeight = FontWeight.Bold) },
            text = {
                OutlinedTextField(
                    value = importText,
                    onValueChange = { importText = it },
                    label = { Text("Paste exported JSON") },
                    minLines = 4,
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (state.importBackupJson(importText)) {
                            showImportDialog = false
                            importText = ""
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = palette.sageMoss, contentColor = palette.warmOatCream),
                ) {
                    Text("Import")
                }
            },
            dismissButton = {
                TextButton(onClick = { showImportDialog = false }) {
                    Text("Cancel", color = palette.secondaryText)
                }
            },
        )
    }
}

@Composable
private fun RosterRow(name: String, role: String, hours: String) {
    val palette = LocalBarPrepPalette.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column {
            Text(name, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = palette.primaryText)
            Text(role, fontSize = 12.sp, color = palette.secondaryText)
        }
        Text(hours, fontSize = 12.sp, color = palette.captionText)
    }
}
