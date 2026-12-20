package com.barprep.app.ui.screens

import android.app.Activity
import android.content.Intent
import android.view.WindowManager
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.barprep.app.data.BarPrepState
import com.barprep.app.data.IngredientSpec
import com.barprep.app.data.RecipeSpec
import com.barprep.app.data.RecipeStepSpec
import com.barprep.app.data.VenueBook
import com.barprep.app.data.formatSeconds
import com.barprep.app.ui.components.BackChevronIcon
import com.barprep.app.ui.components.CheckIcon
import com.barprep.app.ui.components.ClockIcon
import com.barprep.app.ui.components.DrinkVectorIllustration
import com.barprep.app.ui.components.ForwardChevronIcon
import com.barprep.app.ui.components.MorphProgressButton
import com.barprep.app.ui.components.OdometerText
import com.barprep.app.ui.components.StarIcon
import com.barprep.app.ui.components.dragLift
import com.barprep.app.ui.components.rememberScrollVelocityTilt
import com.barprep.app.ui.components.velocityTilt
import com.barprep.app.ui.theme.LocalBarPrepPalette
import com.barprep.app.ui.theme.tabular
import kotlin.math.roundToInt

@Composable
fun RecipesScreen(
    state: BarPrepState,
    selectedBook: VenueBook?,
    searchQuery: String,
    onSearchChange: (String) -> Unit,
    onSelectBook: (VenueBook?) -> Unit,
    onOpenRecipe: (RecipeSpec) -> Unit,
    onOpenDialIn: (String) -> Unit,
    bottomContentPadding: Dp,
) {
    val palette = LocalBarPrepPalette.current
    var tempFilter by remember { mutableStateOf("All") }
    var showCreateRecipe by remember { mutableStateOf(false) }
    val listState = rememberLazyListState()
    val tilt = if (state.fastMode) 0f else rememberScrollVelocityTilt(listState)

    val recipes = state.recipes.filter { r ->
        val matchesBook = selectedBook == null || r.venueId == selectedBook.id
        val matchesTemp = tempFilter == "All" || r.temp == tempFilter
        val q = searchQuery.trim().lowercase()
        val matchesQ = q.isEmpty() ||
            r.name.lowercase().contains(q) ||
            r.nickname.lowercase().contains(q) ||
            r.ingredients.any { it.name.lowercase().contains(q) }
        matchesBook && matchesTemp && matchesQ
    }

    LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = 8.dp,
            bottom = bottomContentPadding + 16.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchChange,
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Search drink, nickname, or ingredient...", color = palette.captionText) },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = palette.elevated,
                    unfocusedContainerColor = palette.elevated,
                    focusedBorderColor = palette.softEucalyptus,
                    unfocusedBorderColor = palette.elevatedBorder,
                    focusedTextColor = palette.primaryText,
                    unfocusedTextColor = palette.primaryText,
                ),
            )
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                FilterChip(
                    selected = selectedBook == null,
                    onClick = { onSelectBook(null) },
                    modifier = Modifier.height(44.dp),
                    label = { Text("All Books") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = palette.sageMoss,
                        selectedLabelColor = palette.warmOatCream,
                        containerColor = palette.elevated,
                        labelColor = palette.secondaryText,
                    ),
                )
                state.books.forEach { book ->
                    val selected = selectedBook?.id == book.id
                    FilterChip(
                        selected = selected,
                        onClick = { onSelectBook(if (selected) null else book) },
                        modifier = Modifier.height(44.dp),
                        label = { Text(book.title, maxLines = 1, overflow = TextOverflow.Ellipsis) },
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
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                listOf("All", "Iced", "Hot", "Prep").forEach { t ->
                    val selected = tempFilter == t
                    FilterChip(
                        selected = selected,
                        onClick = { tempFilter = t },
                        modifier = Modifier.height(44.dp),
                        label = { Text(t) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = palette.softEucalyptus,
                            selectedLabelColor = palette.warmOlive,
                            containerColor = palette.elevated,
                            labelColor = palette.secondaryText,
                        ),
                    )
                }
            }
        }

        // Coffee Venue Dial-In Quick-Link
        val dialInVenueId = selectedBook?.takeIf { it.isCoffeeVenue }?.id ?: "verdant"
        val lockedShot = state.latestLockedDialIn(dialInVenueId)
        if (lockedShot != null) {
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, palette.softEucalyptus.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { onOpenDialIn(dialInVenueId) },
                    color = palette.elevated,
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "ESPRESSO DIAL-IN LOG",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = palette.softEucalyptus,
                            )
                            Text(
                                text = "Active: ${lockedShot.doseGrams}g in · ${lockedShot.yieldGrams}g out · ${lockedShot.timeSeconds}s · Grind ${lockedShot.grinderSetting}",
                                style = MaterialTheme.typography.bodySmall.tabular(),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = palette.primaryText,
                            )
                        }
                        Text("Open ›", color = palette.goldenCrema, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }
            }
        }

        val recipeRows = recipes.chunked(2)
        items(recipeRows) { pair ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .velocityTilt(tilt),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                pair.forEach { recipe ->
                    SimpleDrinkTileCard(
                        recipe = recipe,
                        hasEightySix = state.recipeEightySixedItems(recipe).isNotEmpty(),
                        modifier = Modifier
                            .weight(1f)
                            .dragLift(),
                        onClick = { onOpenRecipe(recipe) },
                    )
                }
                if (pair.size == 1) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }

        item {
            Button(
                onClick = { showCreateRecipe = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = palette.elevated,
                    contentColor = palette.goldenCrema,
                ),
            ) {
                Text("+ Add New Recipe", fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }

    if (showCreateRecipe) {
        EditRecipeSheet(
            existing = null,
            defaultVenueId = selectedBook?.id ?: "noli-cafe",
            onDismiss = { showCreateRecipe = false },
            onSave = { newRecipe ->
                state.saveRecipe(newRecipe)
                showCreateRecipe = false
            },
        )
    }
}

@Composable
fun SimpleDrinkTileCard(
    recipe: RecipeSpec,
    hasEightySix: Boolean = false,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val palette = LocalBarPrepPalette.current
    Surface(
        modifier = modifier
            .border(
                1.dp,
                if (hasEightySix) palette.roastedTerracotta else palette.elevatedBorder,
                RoundedCornerShape(20.dp),
            )
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick),
        color = palette.elevated,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = if (hasEightySix) Arrangement.SpaceBetween else Arrangement.End,
            ) {
                if (hasEightySix) {
                    Surface(
                        color = palette.roastedTerracotta,
                        shape = RoundedCornerShape(999.dp),
                    ) {
                        Text(
                            text = "86'd",
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = palette.warmOatCream,
                        )
                    }
                }
                Surface(
                    color = if (recipe.isSignature) palette.roastedTerracotta else palette.sageMoss,
                    shape = RoundedCornerShape(999.dp),
                ) {
                    Text(
                        text = if (recipe.isSignature) "Signature" else recipe.temp,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = palette.warmOatCream,
                    )
                }
            }

            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(CircleShape)
                    .background(palette.canvas.copy(alpha = 0.55f)),
                contentAlignment = Alignment.Center,
            ) {
                DrinkVectorIllustration(
                    recipe = recipe,
                    primaryTint = palette.primaryText,
                    accentTint = palette.goldenCrema,
                    size = 48.dp,
                )
            }

            Text(
                text = recipe.name,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = palette.primaryText,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                modifier = Modifier.height(40.dp),
            )
        }
    }
}

@Composable
fun RecipeDetailScreen(
    state: BarPrepState,
    recipe: RecipeSpec,
    venue: VenueBook?,
    onBack: () -> Unit,
    onOpenDialIn: (String) -> Unit,
    onSwitchRecipe: (RecipeSpec) -> Unit,
    onCompletePrepBatch: (RecipeSpec, String) -> Unit,
) {
    val palette = LocalBarPrepPalette.current
    val context = LocalContext.current

    var multiplier by remember(recipe.id) { mutableFloatStateOf(1f) }
    var dilutionPct by remember(recipe.id) { mutableIntStateOf(recipe.defaultDilutionPct) }
    var showDilutionSlider by remember(recipe.id) { mutableStateOf(recipe.defaultDilutionPct > 0) }
    var isSlidingDilution by remember { mutableStateOf(false) }
    var showCustomMultiplierDialog by remember { mutableStateOf(false) }
    var customMultText by remember { mutableStateOf("") }
    var inServiceMode by remember(recipe.id) { mutableStateOf(false) }
    var showEditSheet by remember(recipe.id) { mutableStateOf(false) }
    val completedSteps = remember(recipe.id) { mutableStateListOf<Int>() }

    if (inServiceMode) {
        ServiceModeOverlay(
            state = state,
            recipe = recipe,
            multiplier = multiplier,
            onExit = { inServiceMode = false },
        )
        return
    }

    val totalScaledLiquidMl = recipe.ingredients
        .filter { it.isScalable && (it.unit == "ml" || it.unit == "cc" || it.unit == "g") && it.quantity != null }
        .sumOf { (it.quantity ?: 0.0) * multiplier }
    val dilutionWaterMl = (totalScaledLiquidMl * dilutionPct / 100.0)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.canvas),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Top Toolbar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TextButton(
                    onClick = onBack,
                    modifier = Modifier.height(44.dp),
                ) {
                    BackChevronIcon(tint = palette.primaryText, size = 16.dp)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(venue?.title ?: "Recipes", color = palette.primaryText, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .clickable { state.toggleRecipeFavorite(recipe.id) },
                        contentAlignment = Alignment.Center,
                    ) {
                        StarIcon(
                            filled = state.isRecipeFavorite(recipe.id),
                            tint = palette.goldenCrema,
                            size = 20.dp,
                        )
                    }
                    OutlinedButton(
                        onClick = { showEditSheet = true },
                        modifier = Modifier.height(44.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp),
                    ) {
                        Text("Edit", color = palette.primaryText, fontSize = 13.sp)
                    }
                    OutlinedButton(
                        onClick = { inServiceMode = true },
                        modifier = Modifier.height(44.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp),
                    ) {
                        Text("Service", color = palette.goldenCrema, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            // Hero Card with Drink Visual on the right
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(palette.elevated)
                    .border(1.dp, palette.elevatedBorder, RoundedCornerShape(22.dp)),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(100.dp)
                        .background(
                            Brush.verticalGradient(
                                listOf(palette.softEucalyptus.copy(alpha = 0.22f), Color.Transparent),
                            ),
                        ),
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Surface(
                                color = if (recipe.isSignature) palette.roastedTerracotta else palette.sageMoss,
                                shape = RoundedCornerShape(999.dp),
                            ) {
                                Text(
                                    text = if (recipe.isSignature) "Signature" else recipe.temp,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = palette.warmOatCream,
                                )
                            }
                            Surface(
                                color = palette.canvas.copy(alpha = 0.6f),
                                shape = RoundedCornerShape(999.dp),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    ClockIcon(tint = palette.primaryText, size = 12.dp)
                                    Text(
                                        text = recipe.durationLabel,
                                        style = MaterialTheme.typography.labelMedium.tabular(),
                                        color = palette.primaryText,
                                    )
                                }
                            }
                        }

                        Text(
                            text = recipe.name,
                            fontSize = 23.sp,
                            fontWeight = FontWeight.Bold,
                            color = palette.primaryText,
                        )
                        if (recipe.nickname.isNotBlank()) {
                            Text(
                                text = "\"${recipe.nickname}\"",
                                fontSize = 14.sp,
                                color = palette.goldenCrema,
                            )
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            TagChip(recipe.glassware)
                            if (recipe.iceType != "None") TagChip(recipe.iceType)
                        }

                        if (recipe.counterpartId != null) {
                            val cp = state.recipes.firstOrNull { it.id == recipe.counterpartId }
                            if (cp != null) {
                                TextButton(
                                    onClick = { onSwitchRecipe(cp) },
                                    contentPadding = PaddingValues(0.dp),
                                ) {
                                    Text("Switch to ${cp.temp}", color = palette.goldenCrema, fontSize = 12.sp)
                                    Spacer(modifier = Modifier.width(2.dp))
                                    ForwardChevronIcon(tint = palette.goldenCrema, size = 12.dp)
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Box(
                        modifier = Modifier
                            .size(84.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .background(palette.canvas.copy(alpha = 0.55f))
                            .border(1.dp, palette.elevatedBorder, RoundedCornerShape(18.dp)),
                        contentAlignment = Alignment.Center,
                    ) {
                        DrinkVectorIllustration(
                            recipe = recipe,
                            primaryTint = palette.primaryText,
                            accentTint = palette.goldenCrema,
                            size = 56.dp,
                        )
                    }
                }
            }

            // 86'd Ingredient Banner
            val eightySixed = state.recipeEightySixedItems(recipe)
            if (eightySixed.isNotEmpty()) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, palette.roastedTerracotta, RoundedCornerShape(14.dp)),
                    shape = RoundedCornerShape(14.dp),
                    color = palette.roastedTerracotta.copy(alpha = 0.16f),
                ) {
                    Text(
                        text = "86'd Ingredient Out of Stock: ${eightySixed.joinToString(", ")}",
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = palette.roastedTerracotta,
                    )
                }
            }

            // Coffee Venue Dial-In Quick-Link
            if (venue?.isCoffeeVenue == true) {
                val locked = state.latestLockedDialIn(venue.id)
                if (locked != null) {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, palette.softEucalyptus.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onOpenDialIn(venue.id) },
                        color = palette.elevated,
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "Active Dial-In: ${locked.doseGrams}g in · ${locked.yieldGrams}g out · ${locked.timeSeconds}s · Grind ${locked.grinderSetting}",
                                style = MaterialTheme.typography.labelMedium.tabular(),
                                color = palette.primaryText,
                                modifier = Modifier.weight(1f),
                            )
                            Text("Log ›", color = palette.goldenCrema, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }
                }
            }

            // Batch Scaler Bar
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, palette.elevatedBorder, RoundedCornerShape(18.dp)),
                shape = RoundedCornerShape(18.dp),
                color = palette.elevated,
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("Batch Scaler", fontWeight = FontWeight.Bold, color = palette.primaryText, fontSize = 14.sp)
                        TextButton(onClick = { showDilutionSlider = !showDilutionSlider }) {
                            Text(if (showDilutionSlider) "Hide Dilution" else "+ Dilution %", color = palette.softEucalyptus, fontSize = 12.sp)
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        listOf(1f to "1x", 2f to "2x", 5f to "5x").forEach { (mult, label) ->
                            val selected = multiplier == mult
                            FilterChip(
                                selected = selected,
                                onClick = { multiplier = mult },
                                modifier = Modifier.height(44.dp),
                                label = { Text(label, style = MaterialTheme.typography.labelLarge.tabular()) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = palette.sageMoss,
                                    selectedLabelColor = palette.warmOatCream,
                                    containerColor = palette.canvas,
                                    labelColor = palette.secondaryText,
                                ),
                            )
                        }
                        if (recipe.baseYieldMl != null && recipe.baseYieldMl > 0) {
                            listOf(500.0 to "500ml", 750.0 to "750ml", 1000.0 to "1L").forEach { (targetMl, label) ->
                                val targetMult = (targetMl / recipe.baseYieldMl).toFloat()
                                FilterChip(
                                    selected = kotlin.math.abs(multiplier - targetMult) < 0.05f,
                                    onClick = { multiplier = targetMult },
                                    modifier = Modifier.height(44.dp),
                                    label = { Text(label, style = MaterialTheme.typography.labelLarge.tabular()) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = palette.sageMoss,
                                        selectedLabelColor = palette.warmOatCream,
                                        containerColor = palette.canvas,
                                        labelColor = palette.secondaryText,
                                    ),
                                )
                            }
                        }
                        FilterChip(
                            selected = multiplier !in listOf(1f, 2f, 5f),
                            onClick = {
                                customMultText = formatScaledQty(multiplier.toDouble())
                                showCustomMultiplierDialog = true
                            },
                            modifier = Modifier.height(44.dp),
                            label = { Text("Custom…") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = palette.goldenCrema,
                                selectedLabelColor = palette.warmOlive,
                                containerColor = palette.canvas,
                                labelColor = palette.secondaryText,
                            ),
                        )
                    }

                    if (showDilutionSlider) {
                        Column {
                            Text(
                                text = "Dilution: $dilutionPct% (+${formatScaledQty(dilutionWaterMl)} ml water)",
                                style = MaterialTheme.typography.labelMedium.tabular(),
                                color = palette.secondaryText,
                            )
                            Slider(
                                value = dilutionPct.toFloat(),
                                onValueChange = {
                                    isSlidingDilution = true
                                    dilutionPct = it.roundToInt()
                                },
                                onValueChangeFinished = { isSlidingDilution = false },
                                valueRange = 0f..30f,
                                colors = SliderDefaults.colors(
                                    thumbColor = palette.softEucalyptus,
                                    activeTrackColor = palette.sageMoss,
                                ),
                            )
                        }
                    }

                    if (multiplier != 1f) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(palette.goldenCrema.copy(alpha = 0.16f))
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "Scaled ${formatScaledQty(multiplier.toDouble())}x from base spec",
                                style = MaterialTheme.typography.labelMedium.tabular(),
                                color = palette.goldenCrema,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = "Reset to 1x",
                                color = palette.primaryText,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.clickable { multiplier = 1f },
                            )
                        }
                    }
                }
            }

            // Ingredients & Tools
            Text("Ingredients & Tools", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = palette.primaryText)
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, palette.elevatedBorder, RoundedCornerShape(18.dp)),
                shape = RoundedCornerShape(18.dp),
                color = palette.elevated,
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    recipe.ingredients.forEach { ing ->
                        val is86d = state.isIngredientEightySixed(ing.name)
                        val qtyText = if (ing.quantity != null) {
                            val scaled = if (ing.isScalable) ing.quantity * multiplier else ing.quantity
                            "${formatScaledQty(scaled)} ${ing.unit}"
                        } else {
                            ing.unit
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(
                                        text = ing.name,
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (is86d) palette.roastedTerracotta else palette.primaryText,
                                    )
                                    if (is86d) {
                                        Text(
                                            text = "86'd",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = palette.roastedTerracotta,
                                        )
                                    }
                                }
                                if (ing.secondaryLabel != null) {
                                    Text(ing.secondaryLabel, fontSize = 13.sp, color = palette.secondaryText)
                                }
                            }
                            if (state.fastMode || isSlidingDilution) {
                                Text(
                                    text = qtyText,
                                    style = MaterialTheme.typography.bodyLarge.tabular().copy(fontWeight = FontWeight.Bold),
                                    color = if (multiplier != 1f && ing.isScalable) palette.goldenCrema else palette.primaryText,
                                )
                            } else {
                                OdometerText(
                                    text = qtyText,
                                    style = MaterialTheme.typography.bodyLarge.tabular().copy(fontWeight = FontWeight.Bold),
                                    color = if (multiplier != 1f && ing.isScalable) palette.goldenCrema else palette.primaryText,
                                )
                            }
                        }
                    }
                    if (dilutionPct > 0 && dilutionWaterMl > 0) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text("Added Dilution Water ($dilutionPct%)", fontSize = 15.sp, color = palette.softEucalyptus)
                            Text(
                                text = "${formatScaledQty(dilutionWaterMl)} ml",
                                style = MaterialTheme.typography.bodyLarge.tabular(),
                                fontWeight = FontWeight.Bold,
                                color = palette.softEucalyptus,
                            )
                        }
                    }
                }
            }

            // Procedural Guide
            Text("Procedural Guide", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = palette.primaryText)
            recipe.steps.forEach { step ->
                val done = completedSteps.contains(step.number)
                val timerId = "step-${recipe.id}-${step.number}"
                val activeTimer = state.activeTimers.firstOrNull { it.id == timerId }

                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, palette.elevatedBorder, RoundedCornerShape(18.dp))
                        .clip(RoundedCornerShape(18.dp))
                        .clickable {
                            if (done) completedSteps.remove(step.number) else completedSteps.add(step.number)
                        },
                    color = palette.elevated,
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.Top,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(if (done) palette.sageMoss else palette.canvas),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = if (done) "✓" else "${step.number}",
                                color = palette.warmOatCream,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = step.title,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (done) palette.captionText else palette.primaryText,
                                textDecoration = if (done) TextDecoration.LineThrough else TextDecoration.None,
                            )
                            Text(
                                text = step.description,
                                fontSize = 14.sp,
                                color = palette.secondaryText,
                            )
                            if (step.timerSeconds != null) {
                                Spacer(modifier = Modifier.height(4.dp))
                                val rem = activeTimer?.remainingSeconds ?: step.timerSeconds
                                val progress = rem.toFloat() / step.timerSeconds.toFloat()
                                Row(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(999.dp))
                                        .background(palette.canvas)
                                        .clickable {
                                            state.startOrToggleTimer(
                                                id = timerId,
                                                label = "${recipe.name}: ${step.title}",
                                                totalSeconds = step.timerSeconds,
                                                recipeId = recipe.id,
                                            )
                                        }
                                        .padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    TimerProgressRing(
                                        progress = progress,
                                        ringColor = palette.softEucalyptus,
                                        size = 18.dp,
                                    )
                                    Text(
                                        text = if (activeTimer?.isRunning == true) "Pause · ${formatSeconds(rem)}" else "Timer · ${formatSeconds(rem)}",
                                        style = MaterialTheme.typography.labelLarge.tabular(),
                                        color = palette.softEucalyptus,
                                        fontWeight = FontWeight.Bold,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Notes
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, palette.goldenCrema.copy(alpha = 0.4f), RoundedCornerShape(16.dp)),
                shape = RoundedCornerShape(16.dp),
                color = palette.goldenCrema.copy(alpha = 0.12f),
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text("BARISTA NOTES", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = palette.goldenCrema)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(recipe.notes, fontSize = 14.sp, color = palette.primaryText)
                }
            }

            if (recipe.shelfLifeHours != null) {
                Button(
                    onClick = {
                        val vol = recipe.baseYieldMl?.let { "${(it * multiplier).roundToInt()}ml batch" } ?: "1 batch"
                        onCompletePrepBatch(recipe, vol)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = palette.goldenCrema,
                        contentColor = palette.warmOlive,
                    ),
                ) {
                    Text("+ Complete & Start Shelf-Life Timer", fontWeight = FontWeight.Bold)
                }
            }
        }

        // Sticky Bottom Action Bar
        Surface(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth(),
            color = palette.glassChrome,
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                MorphProgressButton(
                    text = "Start Guide · ${formatSeconds(recipe.durationSeconds)}",
                    doneText = "Started",
                    containerColor = palette.sageMoss,
                    contentColor = palette.warmOatCream,
                    fastMode = state.fastMode,
                    onAction = {
                        state.startOrToggleTimer(
                            id = "guide-${recipe.id}",
                            label = recipe.name,
                            totalSeconds = recipe.durationSeconds,
                            recipeId = recipe.id,
                        )
                    },
                    modifier = Modifier.weight(1f),
                )
                OutlinedButton(
                    onClick = { inServiceMode = true },
                    modifier = Modifier.height(52.dp),
                    shape = RoundedCornerShape(999.dp),
                ) {
                    Text("Service Mode", color = palette.goldenCrema, fontWeight = FontWeight.Bold)
                }
            }
        }
    }

    if (showEditSheet) {
        EditRecipeSheet(
            existing = recipe,
            defaultVenueId = recipe.venueId,
            onDismiss = { showEditSheet = false },
            onSave = { updated ->
                state.saveRecipe(updated)
                showEditSheet = false
                onSwitchRecipe(updated)
            },
        )
    }

    if (showCustomMultiplierDialog) {
        AlertDialog(
            onDismissRequest = { showCustomMultiplierDialog = false },
            containerColor = palette.elevated,
            title = { Text("Custom Batch Multiplier", color = palette.primaryText, fontWeight = FontWeight.Bold) },
            text = {
                OutlinedTextField(
                    value = customMultText,
                    onValueChange = { customMultText = it },
                    label = { Text("Multiplier (e.g. 3.5 or 12)") },
                    singleLine = true,
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val parsed = customMultText.toFloatOrNull()
                        if (parsed != null && parsed > 0f) {
                            multiplier = parsed
                            showCustomMultiplierDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = palette.sageMoss, contentColor = palette.warmOatCream),
                ) {
                    Text("Apply")
                }
            },
            dismissButton = {
                TextButton(onClick = { showCustomMultiplierDialog = false }) {
                    Text("Cancel", color = palette.secondaryText)
                }
            },
        )
    }
}

@Composable
private fun ServiceModeOverlay(
    state: BarPrepState,
    recipe: RecipeSpec,
    multiplier: Float,
    onExit: () -> Unit,
) {
    val palette = LocalBarPrepPalette.current
    val context = LocalContext.current
    var stepIndex by remember { mutableIntStateOf(0) }
    var showNotes by remember { mutableStateOf(false) }
    var sunlightMode by remember { mutableStateOf(!palette.isDark) }

    val bgCanvas = if (sunlightMode) Color(0xFFEFEADF) else Color(0xFF303D2E)
    val cardSurface = if (sunlightMode) Color(0xFFF7F3EA) else Color(0xFF41513D)
    val textPrimary = if (sunlightMode) Color(0xFF303D2E) else Color(0xFFEFEADF)
    val textSecondary = if (sunlightMode) Color(0xB3303D2E) else palette.secondaryText

    // Screen Wake-Lock (FLAG_KEEP_SCREEN_ON) while Service Mode is visible
    DisposableEffect(Unit) {
        val window = (context as? Activity)?.window
        window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        onDispose {
            window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
    }

    val currentStep = recipe.steps.getOrNull(stepIndex)
    val timerId = currentStep?.let { "svc-${recipe.id}-${it.number}" }
    val activeTimer = timerId?.let { id -> state.activeTimers.firstOrNull { it.id == id } }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(bgCanvas)
            .statusBarsPadding()
            .padding(18.dp),
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        // Top Awake Bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(cardSurface)
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(palette.roastedTerracotta),
                )
                Text(
                    text = "Awake · Service",
                    color = textPrimary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                )
            }

            if (multiplier != 1f) {
                Surface(color = palette.goldenCrema, shape = RoundedCornerShape(999.dp)) {
                    Text(
                        text = "${formatScaledQty(multiplier.toDouble())}x",
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        color = palette.warmOlive,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                OutlinedButton(
                    onClick = { sunlightMode = !sunlightMode },
                    modifier = Modifier.height(44.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp),
                ) {
                    Text(if (sunlightMode) "Dark" else "Light", color = textPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
                Button(
                    onClick = onExit,
                    modifier = Modifier.height(44.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = cardSurface,
                        contentColor = textPrimary,
                    ),
                ) {
                    Text("Exit", fontWeight = FontWeight.Bold)
                }
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text(
                text = recipe.name,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = textPrimary,
            )

            // Enlarged Ingredient Weights (24sp+ tabular)
            recipe.ingredients.forEach { ing ->
                val qtyText = if (ing.quantity != null) {
                    val scaled = if (ing.isScalable) ing.quantity * multiplier else ing.quantity
                    "${formatScaledQty(scaled)} ${ing.unit}"
                } else {
                    ing.unit
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(ing.name, fontSize = 19.sp, color = textSecondary, modifier = Modifier.weight(1f))
                    Text(
                        text = qtyText,
                        style = MaterialTheme.typography.headlineSmall.tabular(),
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = textPrimary,
                    )
                }
            }

            // Current Step Spotlight Card (swipeable)
            if (currentStep != null) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .pointerInput(stepIndex, recipe.steps.size) {
                            detectHorizontalDragGestures { _, dragAmount ->
                                if (dragAmount < -40f && stepIndex < recipe.steps.lastIndex) {
                                    stepIndex++
                                } else if (dragAmount > 40f && stepIndex > 0) {
                                    stepIndex--
                                }
                            }
                        },
                    shape = RoundedCornerShape(22.dp),
                    color = cardSurface,
                ) {
                    Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = "STEP ${currentStep.number} OF ${recipe.steps.size}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = palette.goldenCrema,
                        )
                        Text(
                            text = currentStep.title,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            color = textPrimary,
                        )
                        Text(
                            text = currentStep.description,
                            fontSize = 17.sp,
                            lineHeight = 24.sp,
                            color = textPrimary.copy(alpha = 0.90f),
                        )
                        if (currentStep.timerSeconds != null && timerId != null) {
                            val rem = activeTimer?.remainingSeconds ?: currentStep.timerSeconds
                            Button(
                                onClick = {
                                    state.startOrToggleTimer(
                                        id = timerId,
                                        label = "${recipe.name}: ${currentStep.title}",
                                        totalSeconds = currentStep.timerSeconds,
                                        recipeId = recipe.id,
                                    )
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(58.dp),
                                shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = palette.sageMoss,
                                    contentColor = palette.warmOatCream,
                                ),
                            ) {
                                Text(
                                    text = if (activeTimer?.isRunning == true) "Pause Timer · ${formatSeconds(rem)}" else "Start Timer · ${formatSeconds(rem)}",
                                    style = MaterialTheme.typography.titleMedium.tabular(),
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }
                    }
                }
            }

            OutlinedButton(
                onClick = { showNotes = !showNotes },
                modifier = Modifier.height(48.dp),
            ) {
                Text(if (showNotes) "Hide Notes" else "Notes", color = palette.goldenCrema)
            }
            if (showNotes) {
                Text(recipe.notes, fontSize = 15.sp, color = palette.secondaryText)
            }
        }

        // Oversized 56dp+ Prev / Next Controls
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            OutlinedButton(
                onClick = { if (stepIndex > 0) stepIndex-- },
                enabled = stepIndex > 0,
                modifier = Modifier
                    .weight(1f)
                    .height(60.dp),
                shape = RoundedCornerShape(18.dp),
            ) {
                Text("‹ Prev", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = textPrimary)
            }
            Button(
                onClick = { if (stepIndex < recipe.steps.lastIndex) stepIndex++ else onExit() },
                modifier = Modifier
                    .weight(1f)
                    .height(60.dp),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = palette.sageMoss,
                    contentColor = palette.warmOatCream,
                ),
            ) {
                Text(
                    text = if (stepIndex < recipe.steps.lastIndex) "Next Step ›" else "Finish ✓",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    }
}

@Composable
private fun TagChip(label: String) {
    val palette = LocalBarPrepPalette.current
    Surface(
        color = palette.canvas.copy(alpha = 0.65f),
        shape = RoundedCornerShape(999.dp),
    ) {
        Text(
            text = label,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            fontSize = 12.sp,
            color = palette.secondaryText,
        )
    }
}

@Composable
fun TimerProgressRing(
    progress: Float,
    ringColor: Color,
    size: Dp,
) {
    Canvas(modifier = Modifier.size(size)) {
        drawArc(
            color = ringColor.copy(alpha = 0.25f),
            startAngle = 0f,
            sweepAngle = 360f,
            useCenter = false,
            style = Stroke(width = 3.dp.toPx()),
        )
        drawArc(
            color = ringColor,
            startAngle = -90f,
            sweepAngle = (progress.coerceIn(0f, 1f)) * 360f,
            useCenter = false,
            style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round),
        )
    }
}

private fun formatScaledQty(value: Double): String {
    val rounded = (value * 100.0).roundToInt() / 100.0
    return if (rounded % 1.0 == 0.0) {
        rounded.toInt().toString()
    } else {
        String.format(java.util.Locale.US, "%.1f", rounded)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditRecipeSheet(
    existing: RecipeSpec?,
    defaultVenueId: String,
    onDismiss: () -> Unit,
    onSave: (RecipeSpec) -> Unit,
) {
    val palette = LocalBarPrepPalette.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var name by remember { mutableStateOf(existing?.name ?: "") }
    var nickname by remember { mutableStateOf(existing?.nickname ?: "") }
    var temp by remember { mutableStateOf(existing?.temp ?: "Iced") }
    var glassware by remember { mutableStateOf(existing?.glassware ?: "16oz Clear Cup") }
    var notes by remember { mutableStateOf(existing?.notes ?: "") }
    var ingredientsText by remember {
        mutableStateOf(
            existing?.ingredients?.joinToString("\n") { ing ->
                if (ing.quantity != null) "${ing.name} | ${ing.quantity} | ${ing.unit}"
                else "${ing.name} | | ${ing.unit}"
            } ?: "Espresso | 1 | shot\nMilk | 200 | ml",
        )
    }
    var stepsText by remember {
        mutableStateOf(
            existing?.steps?.joinToString("\n") { "${it.title} | ${it.description}" }
                ?: "Brew Espresso | Pull 1 shot of espresso.\nBuild & Serve | Pour over milk and ice.",
        )
    }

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
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = if (existing == null) "Add New Recipe" else "Edit Recipe",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = palette.primaryText,
            )

            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Drink Name") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
            )
            OutlinedTextField(
                value = nickname,
                onValueChange = { nickname = it },
                label = { Text("Nickname / Subtitle") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Iced", "Hot", "Prep").forEach { t ->
                    FilterChip(
                        selected = temp == t,
                        onClick = { temp = t },
                        label = { Text(t) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = palette.sageMoss,
                            selectedLabelColor = palette.warmOatCream,
                        ),
                    )
                }
            }
            OutlinedTextField(
                value = glassware,
                onValueChange = { glassware = it },
                label = { Text("Glassware / Vessel") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
            )
            OutlinedTextField(
                value = ingredientsText,
                onValueChange = { ingredientsText = it },
                label = { Text("Ingredients (Name | Qty | Unit per line)") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 3,
            )
            OutlinedTextField(
                value = stepsText,
                onValueChange = { stepsText = it },
                label = { Text("Steps (Title | Description per line)") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 3,
            )
            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text("Barista Notes") },
                modifier = Modifier.fillMaxWidth(),
            )

            Button(
                onClick = {
                    if (name.isBlank()) return@Button
                    val parsedIngs = ingredientsText.lines()
                        .map { it.trim() }
                        .filter { it.isNotEmpty() }
                        .map { line ->
                            val parts = line.split("|").map { it.trim() }
                            val ingName = parts.getOrElse(0) { line }
                            val qty = parts.getOrNull(1)?.toDoubleOrNull()
                            val unit = parts.getOrElse(2) { if (qty != null) "ml" else "as needed" }
                            IngredientSpec(ingName, qty, unit, isScalable = qty != null)
                        }
                    val parsedSteps = stepsText.lines()
                        .map { it.trim() }
                        .filter { it.isNotEmpty() }
                        .mapIndexed { idx, line ->
                            val parts = line.split("|").map { it.trim() }
                            RecipeStepSpec(
                                number = idx + 1,
                                title = parts.getOrElse(0) { "Step ${idx + 1}" },
                                description = parts.getOrElse(1) { parts.getOrElse(0) { "" } },
                            )
                        }
                    val saved = RecipeSpec(
                        id = existing?.id ?: "custom-${System.currentTimeMillis()}",
                        venueId = existing?.venueId ?: defaultVenueId,
                        name = name.trim(),
                        nickname = nickname.trim(),
                        temp = temp,
                        isSignature = existing?.isSignature ?: false,
                        durationLabel = existing?.durationLabel ?: "02:00 min",
                        durationSeconds = existing?.durationSeconds ?: 120,
                        glassware = glassware.ifBlank { "16oz Clear Cup" },
                        iceType = if (temp == "Iced") "Full Ice" else "None",
                        garnish = existing?.garnish ?: "None",
                        baseYieldMl = existing?.baseYieldMl,
                        defaultDilutionPct = existing?.defaultDilutionPct ?: 0,
                        shelfLifeHours = existing?.shelfLifeHours,
                        ingredients = parsedIngs.ifEmpty { listOf(IngredientSpec("Espresso", 1.0, "shot")) },
                        steps = parsedSteps.ifEmpty { listOf(RecipeStepSpec(1, "Prepare", "Build and serve.")) },
                        notes = notes.trim(),
                        counterpartId = existing?.counterpartId,
                    )
                    onSave(saved)
                },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = palette.sageMoss, contentColor = palette.warmOatCream),
            ) {
                Text("Save Recipe", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
