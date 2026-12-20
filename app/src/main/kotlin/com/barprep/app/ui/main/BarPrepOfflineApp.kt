package com.barprep.app.ui.main

import android.content.Intent
import android.os.Build
import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.barprep.app.data.RecipeSpec
import com.barprep.app.data.VenueBook
import com.barprep.app.data.formatSeconds
import com.barprep.app.data.rememberBarPrepState
import com.barprep.app.ui.components.BarPrepCupLogo
import com.barprep.app.ui.components.CloseIcon
import com.barprep.app.ui.components.ExpandableSearchPill
import com.barprep.app.ui.components.GlidingTabBar
import com.barprep.app.ui.components.InkWipeThemeOverlay
import com.barprep.app.ui.components.SettingsIcon
import com.barprep.app.ui.components.SkeletonHandoff
import com.barprep.app.ui.components.SmashToggle
import com.barprep.app.ui.screens.LibraryScreen
import com.barprep.app.ui.screens.RecipeDetailScreen
import com.barprep.app.ui.screens.RecipesScreen
import com.barprep.app.ui.screens.TimerProgressRing
import com.barprep.app.ui.theme.LocalBarPrepPalette
import com.barprep.app.ui.theme.ProvideBarPrepPalette
import com.barprep.app.ui.theme.tabular
import kotlinx.coroutines.launch

enum class BarPrepTab(val label: String) {
    LIBRARY("Library"),
    RECIPES("Recipes"),
}

@OptIn(ExperimentalMaterial3Api::class)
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
    var showSettingsSheet by remember { mutableStateOf(false) }

    var wipeColor by remember { mutableStateOf<Color?>(null) }
    var wipeOrigin by remember { mutableStateOf(Offset(800f, 120f)) }

    // System Back Button handling across the navigation stack
    BackHandler(enabled = showSettingsSheet || searchExpanded || activeRecipe != null || activeTab == BarPrepTab.RECIPES) {
        when {
            showSettingsSheet -> showSettingsSheet = false
            searchExpanded -> {
                searchQuery = ""
                searchExpanded = false
            }
            activeRecipe != null -> activeRecipe = null
            activeTab == BarPrepTab.RECIPES -> {
                selectedBook = null
                activeTab = BarPrepTab.LIBRARY
            }
        }
    }

    val imeBottomPx = WindowInsets.ime.getBottom(LocalDensity.current)
    val keyboardVisible = imeBottomPx > 0

    ProvideBarPrepPalette(darkTheme = state.darkOliveTheme) {
        val palette = LocalBarPrepPalette.current

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(palette.canvas),
        ) {
            if (activeRecipe != null) {
                val openRecipe = activeRecipe!!
                val venue = state.books.firstOrNull { it.id == openRecipe.venueId }
                SkeletonHandoff(key = openRecipe.id, fastMode = state.fastMode) {
                    RecipeDetailScreen(
                        state = state,
                        recipe = openRecipe,
                        venue = venue,
                        onBack = { activeRecipe = null },
                        onSwitchRecipe = { target -> activeRecipe = target },
                        onDeleteRecipe = { target ->
                            val removed = state.deleteRecipe(target.id)
                            activeRecipe = null
                            if (removed != null) {
                                scope.launch {
                                    val res = snackbarHostState.showSnackbar(
                                        message = "Deleted ${removed.name}",
                                        actionLabel = "Undo",
                                        duration = SnackbarDuration.Short,
                                    )
                                    if (res == SnackbarResult.ActionPerformed) {
                                        state.saveRecipe(removed)
                                    }
                                }
                            }
                        },
                    )
                }
            } else {
                val runningTimer = state.activeTimers.firstOrNull { it.isRunning || it.remainingSeconds > 0 }
                val bottomPad = when {
                    keyboardVisible -> 16.dp
                    runningTimer != null -> 144.dp
                    else -> 88.dp
                }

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
                    // Top Header: Standalone Cup Logo left, Search Expand + Settings right
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        if (!searchExpanded) {
                            BarPrepCupLogo(darkSurface = palette.isDark, size = 44.dp)
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = if (searchExpanded) Modifier.fillMaxWidth() else Modifier,
                        ) {
                            ExpandableSearchPill(
                                expanded = searchExpanded,
                                query = searchQuery,
                                onQueryChange = { searchQuery = it },
                                onToggleExpand = { searchExpanded = !searchExpanded },
                                modifier = if (searchExpanded) Modifier.weight(1f) else Modifier,
                            )

                            CircularHeaderButton(
                                label = "Settings",
                                onClick = { showSettingsSheet = true },
                            ) {
                                SettingsIcon(tint = palette.primaryText, size = 18.dp)
                            }
                        }
                    }

                    Box(modifier = Modifier.weight(1f)) {
                        when (activeTab) {
                            BarPrepTab.LIBRARY -> LibraryScreen(
                                state = state,
                                searchQuery = searchQuery,
                                onClearSearch = {
                                    searchQuery = ""
                                    searchExpanded = false
                                },
                                onOpenBook = { book ->
                                    selectedBook = book
                                    searchQuery = ""
                                    searchExpanded = false
                                    activeTab = BarPrepTab.RECIPES
                                },
                                onOpenRecipe = { r -> activeRecipe = r },
                                onDeleteBook = { book ->
                                    val removed = state.deleteBook(book.id)
                                    if (removed != null) {
                                        scope.launch {
                                            val res = snackbarHostState.showSnackbar(
                                                message = "Deleted ${removed.title}",
                                                actionLabel = "Undo",
                                                duration = SnackbarDuration.Short,
                                            )
                                            if (res == SnackbarResult.ActionPerformed) {
                                                state.restoreBook(removed)
                                            }
                                        }
                                    }
                                },
                                bottomContentPadding = bottomPad,
                            )
                            BarPrepTab.RECIPES -> SkeletonHandoff(key = selectedBook?.id ?: "all", fastMode = state.fastMode) {
                                RecipesScreen(
                                    state = state,
                                    selectedBook = selectedBook,
                                    searchQuery = searchQuery,
                                    onClearSearch = {
                                        searchQuery = ""
                                        searchExpanded = false
                                    },
                                    onSelectBook = { selectedBook = it },
                                    onOpenRecipe = { r -> activeRecipe = r },
                                    onDeleteRecipe = { target ->
                                        val removed = state.deleteRecipe(target.id)
                                        if (removed != null) {
                                            scope.launch {
                                                val res = snackbarHostState.showSnackbar(
                                                    message = "Deleted ${removed.name}",
                                                    actionLabel = "Undo",
                                                    duration = SnackbarDuration.Short,
                                                )
                                                if (res == SnackbarResult.ActionPerformed) {
                                                    state.saveRecipe(removed)
                                                }
                                            }
                                        }
                                    },
                                    bottomContentPadding = bottomPad,
                                )
                            }
                        }
                    }
                }

                // Bottom Floating Chrome (hidden automatically when keyboard is open)
                if (!keyboardVisible) {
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
                                        if (r != null) activeRecipe = r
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
                                        TimerProgressRing(progress = progress, ringColor = palette.softEucalyptus, size = 22.dp)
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
            }

            if (showSettingsSheet) {
                SettingsSheet(
                    state = state,
                    onDismiss = { showSettingsSheet = false },
                    onTriggerInkWipe = { targetDark, origin ->
                        wipeOrigin = origin
                        wipeColor = if (targetDark) Color(0xFF303D2E) else Color(0xFFEFEADF)
                        state.toggleTheme()
                    },
                )
            }

            InkWipeThemeOverlay(
                wipeColor = wipeColor,
                origin = wipeOrigin,
                onWipeComplete = { wipeColor = null },
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SettingsSheet(
    state: com.barprep.app.data.BarPrepState,
    onDismiss: () -> Unit,
    onTriggerInkWipe: (Boolean, Offset) -> Unit,
) {
    val palette = LocalBarPrepPalette.current
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var toggleOrigin by remember { mutableStateOf(Offset(700f, 360f)) }
    var showImportDialog by remember { mutableStateOf(false) }
    var importText by remember { mutableStateOf("") }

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
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text("Settings", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = palette.primaryText)

            Surface(
                modifier = Modifier.fillMaxWidth().border(1.dp, palette.elevatedBorder, RoundedCornerShape(16.dp)),
                shape = RoundedCornerShape(16.dp),
                color = palette.elevated,
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Dark Mode (Olive Canvas)", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = palette.primaryText)
                        Text("Low-glare dark mode (off = Warm Oat Light)", fontSize = 12.sp, color = palette.secondaryText)
                    }
                    SmashToggle(
                        checked = state.darkOliveTheme,
                        onCheckedChange = { targetDark -> onTriggerInkWipe(targetDark, toggleOrigin) },
                        modifier = Modifier.onGloballyPositioned { coords ->
                            val pos = coords.positionInRoot()
                            toggleOrigin = Offset(pos.x + coords.size.width / 2f, pos.y + coords.size.height / 2f)
                        },
                    )
                }
            }

            Surface(
                modifier = Modifier.fillMaxWidth().border(1.dp, palette.elevatedBorder, RoundedCornerShape(16.dp)),
                shape = RoundedCornerShape(16.dp),
                color = palette.elevated,
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Fast Mode (Rush)", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = palette.primaryText)
                        Text("Instant recipe opens & saves during peak rush", fontSize = 12.sp, color = palette.secondaryText)
                    }
                    SmashToggle(checked = state.fastMode, onCheckedChange = { state.toggleFastMode() })
                }
            }

            Surface(
                modifier = Modifier.fillMaxWidth().border(1.dp, palette.elevatedBorder, RoundedCornerShape(16.dp)),
                shape = RoundedCornerShape(16.dp),
                color = palette.elevated,
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("BACKUP", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = palette.goldenCrema)
                    Text("${state.books.size} Books · ${state.recipes.size} Recipes stored offline", fontSize = 13.sp, color = palette.secondaryText)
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
            Spacer(modifier = Modifier.height(16.dp))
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
        }
    }
}
