package com.barprep.app.ui.main

import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.barprep.app.data.PrepStatus
import com.barprep.app.data.RecipeSpec
import com.barprep.app.data.VenueBook
import com.barprep.app.data.formatSeconds
import com.barprep.app.data.rememberBarPrepState
import com.barprep.app.ui.components.BarPrepCupLogo
import com.barprep.app.ui.components.CloseIcon
import com.barprep.app.ui.components.ExpandableSearchPill
import com.barprep.app.ui.components.GlidingTabBar
import com.barprep.app.ui.components.InkWipeThemeOverlay
import com.barprep.app.ui.components.SkeletonHandoff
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

enum class BarPrepTab(val label: String) {
    LIBRARY("Library"),
    RECIPES("Recipes"),
    PREP("Prep"),
    TEAM("Team"),
}

@Composable
fun BarPrepOfflineApp() {
    val context = LocalContext.current
    val state = rememberBarPrepState(context)
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    val notifLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) {}
    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            notifLauncher.launch(android.Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    var activeTab by remember { mutableStateOf(BarPrepTab.LIBRARY) }
    var searchExpanded by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedBook by remember { mutableStateOf<VenueBook?>(null) }
    var activeRecipe by remember { mutableStateOf<RecipeSpec?>(null) }
    var dialInVenueId by remember { mutableStateOf<String?>(null) }

    // Ink-wipe state (#8)
    var wipeColor by remember { mutableStateOf<Color?>(null) }
    var wipeOrigin by remember { mutableStateOf(Offset(800f, 120f)) }

    ProvideBarPrepPalette(darkTheme = state.darkOliveTheme) {
        val palette = LocalBarPrepPalette.current

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(palette.canvas),
        ) {
            val openDialInId = dialInVenueId
            if (openDialInId != null) {
                DialInLogScreen(
                    state = state,
                    venueId = openDialInId,
                    onBack = { dialInVenueId = null },
                )
            } else if (activeRecipe != null) {
                val openRecipe = activeRecipe!!
                val venue = state.books.firstOrNull { it.id == openRecipe.venueId }
                // Skeleton Handoff (#3)
                SkeletonHandoff(key = openRecipe.id, fastMode = state.fastMode) {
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
                }
            } else {
                val runningTimer = state.activeTimers.firstOrNull { it.isRunning || it.remainingSeconds > 0 }
                val bottomPad = if (runningTimer != null) 144.dp else 88.dp

                val prepAlertCount = state.prepBatches.count {
                    val st = it.status(state.nowMillis)
                    st == PrepStatus.EXPIRING_SOON || st == PrepStatus.EXPIRED
                }
                val alertCount = prepAlertCount + state.eightySixedIngredients.size

                // Top-edge Soft Eucalyptus ambient glow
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
                    // Calm Top Header: Standalone cup logo left, Search Expand + Alerts + Theme right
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
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            // Search Expand (#6)
                            ExpandableSearchPill(
                                expanded = searchExpanded,
                                query = searchQuery,
                                onQueryChange = {
                                    searchQuery = it
                                    if (it.isNotEmpty() && activeTab == BarPrepTab.TEAM) {
                                        activeTab = BarPrepTab.RECIPES
                                    }
                                },
                                onToggleExpand = { searchExpanded = !searchExpanded },
                            )

                            Box {
                                CircularHeaderButton(
                                    label = "Prep Expiration and 86d Alerts",
                                    onClick = {
                                        activeTab = if (state.eightySixedIngredients.isNotEmpty() && prepAlertCount == 0) {
                                            BarPrepTab.TEAM
                                        } else {
                                            BarPrepTab.PREP
                                        }
                                    },
                                ) {
                                    Canvas(modifier = Modifier.size(18.dp)) {
                                        drawArc(
                                            color = palette.primaryText,
                                            startAngle = 180f,
                                            sweepAngle = 180f,
                                            useCenter = false,
                                            topLeft = Offset(size.width * 0.2f, size.height * 0.18f),
                                            size = Size(size.width * 0.6f, size.height * 0.6f),
                                            style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round),
                                        )
                                        drawLine(
                                            color = palette.primaryText,
                                            start = Offset(size.width * 0.15f, size.height * 0.72f),
                                            end = Offset(size.width * 0.85f, size.height * 0.72f),
                                            strokeWidth = 2.dp.toPx(),
                                            cap = StrokeCap.Round,
                                        )
                                    }
                                }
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

                            CircularHeaderButton(
                                label = "Team and Theme",
                                onClick = { activeTab = BarPrepTab.TEAM },
                            ) {
                                Canvas(modifier = Modifier.size(18.dp)) {
                                    drawCircle(
                                        color = palette.primaryText,
                                        radius = size.minDimension * 0.22f,
                                        center = Offset(size.width * 0.5f, size.height * 0.34f),
                                        style = Stroke(width = 2.dp.toPx()),
                                    )
                                    drawArc(
                                        color = palette.primaryText,
                                        startAngle = 180f,
                                        sweepAngle = 180f,
                                        useCenter = false,
                                        topLeft = Offset(size.width * 0.2f, size.height * 0.60f),
                                        size = Size(size.width * 0.6f, size.height * 0.45f),
                                        style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round),
                                    )
                                }
                            }
                        }
                    }

                    Box(modifier = Modifier.weight(1f)) {
                        when (activeTab) {
                            BarPrepTab.LIBRARY -> LibraryScreen(
                                state = state,
                                searchQuery = searchQuery,
                                onOpenBook = { book ->
                                    selectedBook = book
                                    activeTab = BarPrepTab.RECIPES
                                },
                                onOpenRecipe = { r -> activeRecipe = r },
                                bottomContentPadding = bottomPad,
                            )
                            BarPrepTab.RECIPES -> SkeletonHandoff(key = selectedBook?.id ?: "all", fastMode = state.fastMode) {
                                RecipesScreen(
                                    state = state,
                                    selectedBook = selectedBook,
                                    searchQuery = searchQuery,
                                    onSearchChange = { searchQuery = it },
                                    onSelectBook = { selectedBook = it },
                                    onOpenRecipe = { r -> activeRecipe = r },
                                    onOpenDialIn = { vId -> dialInVenueId = vId },
                                    bottomContentPadding = bottomPad,
                                )
                            }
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
                                onTriggerInkWipe = { targetDark, origin ->
                                    wipeOrigin = origin
                                    wipeColor = if (targetDark) Color(0xFF303D2E) else Color(0xFFEFEADF)
                                    state.toggleTheme()
                                },
                                bottomContentPadding = bottomPad,
                            )
                        }
                    }
                }

                // Bottom Floating Chrome: Active Timer Mini-Bar + Gliding Tab Bar (#2)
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
                                Box(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .clickable { state.dismissTimer(runningTimer.id) }
                                        .padding(6.dp),
                                ) {
                                    CloseIcon(tint = palette.secondaryText, size = 14.dp)
                                }
                            }
                        }
                    }

                    GlidingTabBar(
                        items = BarPrepTab.entries,
                        selectedItem = activeTab,
                        onSelect = { activeTab = it },
                        labelOf = { it.label },
                        iconOf = { tab, selected ->
                            val iconTint = if (selected) palette.goldenCrema else palette.secondaryText
                            TabVectorIcon(tab = tab, tint = iconTint)
                        },
                    )
                }
            }

            // Dark Mode Ink Wipe Overlay (#8)
            InkWipeThemeOverlay(
                wipeColor = wipeColor,
                origin = wipeOrigin,
                onWipeComplete = { wipeColor = null },
            )
        }
    }
}

@Composable
private fun CircularHeaderButton(
    label: String,
    onClick: () -> Unit,
    icon: @Composable () -> Unit,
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
        icon()
    }
}

@Composable
private fun TabVectorIcon(tab: BarPrepTab, tint: Color) {
    Canvas(modifier = Modifier.size(18.dp)) {
        val w = size.width
        val h = size.height
        val stroke = Stroke(width = 1.8.dp.toPx(), cap = StrokeCap.Round)
        when (tab) {
            BarPrepTab.LIBRARY -> {
                drawRoundRect(tint, Offset(w * 0.14f, h * 0.14f), Size(w * 0.30f, h * 0.72f), CornerRadius(3f, 3f), style = stroke)
                drawRoundRect(tint, Offset(w * 0.56f, h * 0.14f), Size(w * 0.30f, h * 0.72f), CornerRadius(3f, 3f), style = stroke)
            }
            BarPrepTab.RECIPES -> {
                drawRoundRect(tint, Offset(w * 0.16f, h * 0.24f), Size(w * 0.56f, h * 0.62f), CornerRadius(5f, 5f), style = stroke)
                drawArc(tint, -80f, 160f, false, Offset(w * 0.64f, h * 0.34f), Size(w * 0.22f, h * 0.32f), style = stroke)
            }
            BarPrepTab.PREP -> {
                drawCircle(tint, radius = w * 0.38f, style = stroke)
                drawLine(tint, Offset(w * 0.5f, h * 0.5f), Offset(w * 0.5f, h * 0.26f), strokeWidth = 1.8.dp.toPx(), cap = StrokeCap.Round)
                drawLine(tint, Offset(w * 0.5f, h * 0.5f), Offset(w * 0.68f, h * 0.5f), strokeWidth = 1.8.dp.toPx(), cap = StrokeCap.Round)
            }
            BarPrepTab.TEAM -> {
                drawCircle(tint, radius = w * 0.20f, center = Offset(w * 0.5f, h * 0.34f), style = stroke)
                drawArc(tint, 180f, 180f, false, Offset(w * 0.20f, h * 0.60f), Size(w * 0.60f, h * 0.44f), style = stroke)
            }
        }
    }
}
