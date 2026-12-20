package com.barprep.app.ui.main

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.barprep.app.data.PrepStatus
import com.barprep.app.data.RecipeSpec
import com.barprep.app.data.VenueBook
import com.barprep.app.data.formatSeconds
import com.barprep.app.data.rememberBarPrepState
import com.barprep.app.ui.components.BarPrepCupLogo
import com.barprep.app.ui.screens.DialInLogScreen
import com.barprep.app.ui.screens.LibraryScreen
import com.barprep.app.ui.screens.PrepHubScreen
import com.barprep.app.ui.screens.RecipeDetailScreen
import com.barprep.app.ui.screens.RecipesScreen
import com.barprep.app.ui.screens.TeamScreen
import com.barprep.app.ui.screens.TimerProgressRing
import com.barprep.app.ui.theme.LocalBarPrepPalette
import com.barprep.app.ui.theme.ProvideBarPrepPalette
import com.barprep.app.ui.theme.tabular
import kotlinx.coroutines.launch

enum class BarPrepTab(val label: String, val iconGlyph: String) {
    LIBRARY("Library", "▤"),
    RECIPES("Recipes", "☕"),
    PREP("Prep", "◷"),
    TEAM("Team", "☺"),
}

@Composable
fun BarPrepOfflineApp() {
    val context = LocalContext.current
    val state = rememberBarPrepState(context)
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    var activeTab by remember { mutableStateOf(BarPrepTab.LIBRARY) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedBook by remember { mutableStateOf<VenueBook?>(null) }
    var activeRecipe by remember { mutableStateOf<RecipeSpec?>(null) }
    var dialInVenueId by remember { mutableStateOf<String?>(null) }

    ProvideBarPrepPalette(darkTheme = state.darkOliveTheme) {
        val palette = LocalBarPrepPalette.current

        // Focused Full-Screen Subviews (TabBar hidden automatically)
        val openDialInId = dialInVenueId
        if (openDialInId != null) {
            DialInLogScreen(
                state = state,
                venueId = openDialInId,
                onBack = { dialInVenueId = null },
            )
            return@ProvideBarPrepPalette
        }

        val openRecipe = activeRecipe
        if (openRecipe != null) {
            val venue = state.books.firstOrNull { it.id == openRecipe.venueId }
            RecipeDetailScreen(
                state = state,
                recipe = openRecipe,
                venue = venue,
                onBack = { activeRecipe = null },
                onOpenDialIn = { vId -> dialInVenueId = vId },
                onSwitchRecipe = { target -> activeRecipe = target },
                onCompletePrepBatch = { r, vol ->
                    state.completePrepBatch(r, vol)
                    activeRecipe = null
                    activeTab = BarPrepTab.PREP
                    scope.launch {
                        snackbarHostState.showSnackbar("Started shelf-life timer for ${r.name}")
                    }
                },
            )
            return@ProvideBarPrepPalette
        }

        val runningTimer = state.activeTimers.firstOrNull { it.isRunning || it.remainingSeconds > 0 }
        val bottomPad = if (runningTimer != null) 144.dp else 88.dp

        val alertCount = state.prepBatches.count {
            val st = it.status(state.nowMillis)
            st == PrepStatus.EXPIRING_SOON || st == PrepStatus.EXPIRED
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(palette.canvas),
        ) {
            // Subtle top-edge radial Soft Eucalyptus glow
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                palette.softEucalyptus.copy(alpha = if (palette.isDark) 0.16f else 0.10f),
                                Color.Transparent,
                            ),
                        ),
                    ),
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding(),
            ) {
                // Top Header: Standalone cup mark on left, circular glass controls on right
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    BarPrepCupLogo(
                        darkSurface = palette.isDark,
                        size = 44.dp,
                    )

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        CircularGlassIcon(
                            glyph = "⌕",
                            label = "Quick Search Recipes",
                            onClick = { activeTab = BarPrepTab.RECIPES },
                        )
                        Box {
                            CircularGlassIcon(
                                glyph = "🔔",
                                label = "Prep Expiration Alerts",
                                onClick = { activeTab = BarPrepTab.PREP },
                            )
                            if (alertCount > 0) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .size(10.dp)
                                        .clip(CircleShape)
                                        .background(palette.roastedTerracotta),
                                )
                            }
                        }
                        CircularGlassIcon(
                            glyph = if (palette.isDark) "◐" else "☀",
                            label = "Team and Theme Settings",
                            onClick = { activeTab = BarPrepTab.TEAM },
                        )
                    }
                }

                Box(modifier = Modifier.weight(1f)) {
                    when (activeTab) {
                        BarPrepTab.LIBRARY -> LibraryScreen(
                            state = state,
                            searchQuery = searchQuery,
                            onSearchChange = { searchQuery = it },
                            onOpenBook = { book ->
                                selectedBook = book
                                activeTab = BarPrepTab.RECIPES
                            },
                            bottomContentPadding = bottomPad,
                        )
                        BarPrepTab.RECIPES -> RecipesScreen(
                            state = state,
                            selectedBook = selectedBook,
                            searchQuery = searchQuery,
                            onSearchChange = { searchQuery = it },
                            onSelectBook = { selectedBook = it },
                            onOpenRecipe = { r -> activeRecipe = r },
                            onOpenDialIn = { vId -> dialInVenueId = vId },
                            bottomContentPadding = bottomPad,
                        )
                        BarPrepTab.PREP -> PrepHubScreen(
                            state = state,
                            onRemakeRecipe = { r -> activeRecipe = r },
                            onDiscardBatch = { batch ->
                                val prev = state.discardBatch(batch.id)
                                if (prev != null) {
                                    scope.launch {
                                        val res = snackbarHostState.showSnackbar(
                                            message = "Discarded ${batch.name}",
                                            actionLabel = "Undo",
                                            duration = SnackbarDuration.Short,
                                        )
                                        if (res == SnackbarResult.ActionPerformed) {
                                            state.restoreBatch(prev)
                                        }
                                    }
                                }
                            },
                            bottomContentPadding = bottomPad,
                        )
                        BarPrepTab.TEAM -> TeamScreen(
                            state = state,
                            bottomContentPadding = bottomPad,
                        )
                    }
                }
            }

            // Bottom Floating Chrome: Active Timer Mini-Bar + Floating Capsule Tab Bar
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 21.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                SnackbarHost(hostState = snackbarHostState)

                if (runningTimer != null) {
                    val progress = runningTimer.remainingSeconds.toFloat() / runningTimer.totalSeconds.coerceAtLeast(1).toFloat()
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .shadow(10.dp, RoundedCornerShape(999.dp))
                            .border(1.dp, palette.glassBorder, RoundedCornerShape(999.dp))
                            .clip(RoundedCornerShape(999.dp))
                            .clickable {
                                val r = state.recipes.firstOrNull { it.id == runningTimer.recipeId }
                                if (r != null) activeRecipe = r else activeTab = BarPrepTab.PREP
                            },
                        color = palette.glassChrome,
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.weight(1f),
                            ) {
                                TimerProgressRing(
                                    progress = progress,
                                    ringColor = palette.softEucalyptus,
                                    size = 22.dp,
                                )
                                Text(
                                    text = "${runningTimer.label} · ${formatSeconds(runningTimer.remainingSeconds)}",
                                    style = MaterialTheme.typography.labelLarge.tabular(),
                                    color = palette.primaryText,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            Text(
                                text = "✕",
                                color = palette.secondaryText,
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .clickable { state.dismissTimer(runningTimer.id) }
                                    .padding(horizontal = 8.dp, vertical = 4.dp),
                            )
                        }
                    }
                }

                // Floating Capsule Tab Bar (inset 21dp)
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(12.dp, RoundedCornerShape(999.dp))
                        .border(1.dp, palette.glassBorder, RoundedCornerShape(999.dp)),
                    shape = RoundedCornerShape(999.dp),
                    color = palette.glassChrome,
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        BarPrepTab.entries.forEach { tab ->
                            val selected = activeTab == tab
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .clip(RoundedCornerShape(999.dp))
                                    .background(if (selected) palette.sageMoss.copy(alpha = 0.35f) else Color.Transparent)
                                    .clickable { activeTab = tab },
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center,
                            ) {
                                Text(
                                    text = tab.iconGlyph,
                                    fontSize = 15.sp,
                                    color = if (selected) palette.goldenCrema else palette.secondaryText,
                                )
                                Text(
                                    text = tab.label,
                                    fontSize = 11.sp,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (selected) palette.primaryText else palette.secondaryText,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CircularGlassIcon(
    glyph: String,
    label: String,
    onClick: () -> Unit,
) {
    val palette = LocalBarPrepPalette.current
    Box(
        modifier = Modifier
            .size(44.dp)
            .clip(CircleShape)
            .background(palette.glassChrome)
            .border(1.dp, palette.glassBorder, CircleShape)
            .semantics { contentDescription = label }
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = glyph,
            fontSize = 17.sp,
            color = palette.primaryText,
        )
    }
}
