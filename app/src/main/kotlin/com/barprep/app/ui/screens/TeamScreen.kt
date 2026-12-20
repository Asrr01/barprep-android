package com.barprep.app.ui.screens

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
    var toggleOrigin by remember { mutableStateOf(Offset(700f, 360f)) }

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
                    // Toggle Smash (#1) + Ink Wipe (#8)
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
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("OFFLINE STORAGE", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = palette.goldenCrema)
                    Text(
                        "${state.books.size} Menu Books · ${state.recipes.size} Recipes · ${state.prepBatches.size} Prep Batches",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = palette.primaryText,
                    )
                    Text(
                        "All recipes, cover styles, dial-in logs, and prep timers are stored locally on your device.",
                        fontSize = 12.sp,
                        color = palette.secondaryText,
                    )
                }
            }
        }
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
