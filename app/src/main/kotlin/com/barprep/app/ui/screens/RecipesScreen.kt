package com.barprep.app.ui.screens

import android.app.Activity
import android.view.WindowManager
import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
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
import com.barprep.app.ui.components.SmashToggle
import com.barprep.app.ui.components.StarIcon
import com.barprep.app.ui.components.SwipeActionCard
import com.barprep.app.ui.components.TrashIcon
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
    onClearSearch: () -> Unit,
    onSelectBook: (VenueBook?) -> Unit,
    onOpenRecipe: (RecipeSpec) -> Unit,
    onDeleteRecipe: (RecipeSpec) -> Unit,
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
            top = 4.dp,
            bottom = bottomContentPadding + 16.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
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

        if (recipes.isEmpty()) {
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, palette.elevatedBorder, RoundedCornerShape(20.dp)),
                    shape = RoundedCornerShape(20.dp),
                    color = palette.elevated,
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Text(
                            text = if (searchQuery.isNotBlank()) "No drinks match \"$searchQuery\"" else "No recipes in this book yet",
                            fontWeight = FontWeight.SemiBold,
                            color = palette.primaryText,
                            textAlign = TextAlign.Center,
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            if (searchQuery.isNotBlank() || tempFilter != "All" || selectedBook != null) {
                                OutlinedButton(
                                    onClick = {
                                        tempFilter = "All"
                                        onSelectBook(null)
                                        onClearSearch()
                                    },
                                    modifier = Modifier.height(44.dp),
                                ) {
                                    Text("Clear Filters", color = palette.goldenCrema)
                                }
                            }
                            Button(
                                onClick = { showCreateRecipe = true },
                                modifier = Modifier.height(44.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = palette.sageMoss, contentColor = palette.warmOatCream),
                            ) {
                                Text("+ Add Recipe")
                            }
                        }
                    }
                }
            }
        } else {
            val recipeRows = recipes.chunked(2)
            items(recipeRows) { pair ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .velocityTilt(tilt),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    pair.forEach { recipe ->
                        Box(modifier = Modifier.weight(1f)) {
                            SwipeActionCard(
                                onSwipeLeft = { onDeleteRecipe(recipe) },
                                onSwipeRight = { state.toggleRecipeFavorite(recipe.id) },
                                leftLabel = "Delete",
                                rightLabel = if (state.isRecipeFavorite(recipe.id)) "Unstar" else "Star",
                                leftColor = palette.roastedTerracotta,
                                rightColor = palette.sageMoss,
                                modifier = Modifier.dragLift(),
                            ) {
                                SimpleDrinkTileCard(
                                    recipe = recipe,
                                    isFavorite = state.isRecipeFavorite(recipe.id),
                                    onClick = { onOpenRecipe(recipe) },
                                )
                            }
                        }
                    }
                    if (pair.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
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
            books = state.books,
            defaultVenueId = selectedBook?.id ?: state.books.firstOrNull()?.id ?: "noli-cafe",
            fastMode = state.fastMode,
            onDismiss = { showCreateRecipe = false },
            onSave = { newRecipe ->
                state.saveRecipe(newRecipe)
                showCreateRecipe = false
            },
            onDelete = null,
        )
    }
}

@Composable
fun SimpleDrinkTileCard(
    recipe: RecipeSpec,
    isFavorite: Boolean = false,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val palette = LocalBarPrepPalette.current
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, palette.elevatedBorder, RoundedCornerShape(20.dp))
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
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (isFavorite) {
                    StarIcon(filled = true, tint = palette.goldenCrema, size = 14.dp)
                } else {
                    Spacer(modifier = Modifier.size(14.dp))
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
                    .size(68.dp)
                    .clip(CircleShape)
                    .background(palette.canvas.copy(alpha = 0.55f)),
                contentAlignment = Alignment.Center,
            ) {
                DrinkVectorIllustration(
                    recipe = recipe,
                    primaryTint = palette.primaryText,
                    accentTint = palette.goldenCrema,
                    size = 46.dp,
                )
            }

            Text(
                text = recipe.name,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = palette.primaryText,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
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
    onSwitchRecipe: (RecipeSpec) -> Unit,
    onDeleteRecipe: (RecipeSpec) -> Unit,
) {
    val palette = LocalBarPrepPalette.current

    var multiplier by remember(recipe.id) { mutableFloatStateOf(1f) }
    var dilutionPct by remember(recipe.id) { mutableIntStateOf(recipe.defaultDilutionPct) }
    var showDilutionSlider by remember(recipe.id) { mutableStateOf(recipe.defaultDilutionPct > 0) }
    var isSlidingDilution by remember { mutableStateOf(false) }
    var showCustomMultiplierDialog by remember { mutableStateOf(false) }
    var customMultText by remember { mutableStateOf("") }
    var customMultError by remember { mutableStateOf(false) }
    var inServiceMode by remember(recipe.id) { mutableStateOf(false) }
    var showEditSheet by remember(recipe.id) { mutableStateOf(false) }
    val checkedIngredients = remember(recipe.id) { mutableStateListOf<Int>() }
    val completedSteps = remember(recipe.id) { mutableStateListOf<Int>() }

    BackHandler(enabled = !inServiceMode && !showEditSheet) {
        onBack()
    }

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
                .padding(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 92.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Top Toolbar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TextButton(onClick = onBack, modifier = Modifier.height(44.dp)) {
                    BackChevronIcon(tint = palette.primaryText, size = 16.dp)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = venue?.title ?: "Recipes",
                        color = palette.primaryText,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .clickable { state.toggleRecipeFavorite(recipe.id) },
                        contentAlignment = Alignment.Center,
                    ) {
                        StarIcon(filled = state.isRecipeFavorite(recipe.id), tint = palette.goldenCrema, size = 20.dp)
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

            // Compact Hero Card so Ingredients & Steps appear above the fold
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(palette.elevated)
                    .border(1.dp, palette.elevatedBorder, RoundedCornerShape(20.dp)),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(80.dp)
                        .background(
                            Brush.verticalGradient(listOf(palette.softEucalyptus.copy(alpha = 0.20f), Color.Transparent)),
                        ),
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                color = if (recipe.isSignature) palette.roastedTerracotta else palette.sageMoss,
                                shape = RoundedCornerShape(999.dp),
                            ) {
                                Text(
                                    text = if (recipe.isSignature) "Signature" else recipe.temp,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = palette.warmOatCream,
                                )
                            }
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                ClockIcon(tint = palette.secondaryText, size = 12.dp)
                                Text(recipe.durationLabel, style = MaterialTheme.typography.labelMedium.tabular(), color = palette.secondaryText)
                            }
                        }

                        Text(recipe.name, fontSize = 21.sp, fontWeight = FontWeight.Bold, color = palette.primaryText)
                        if (recipe.nickname.isNotBlank()) {
                            Text("\"${recipe.nickname}\"", fontSize = 13.sp, color = palette.goldenCrema)
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                            TagChip(recipe.glassware)
                            if (recipe.iceType != "None") TagChip(recipe.iceType)
                        }
                        if (recipe.counterpartId != null) {
                            val cp = state.recipes.firstOrNull { it.id == recipe.counterpartId }
                            if (cp != null) {
                                Row(
                                    modifier = Modifier.clickable { onSwitchRecipe(cp) }.padding(top = 2.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text("Switch to ${cp.temp}", color = palette.goldenCrema, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                    Spacer(modifier = Modifier.width(2.dp))
                                    ForwardChevronIcon(tint = palette.goldenCrema, size = 12.dp)
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(palette.canvas.copy(alpha = 0.55f))
                            .border(1.dp, palette.elevatedBorder, RoundedCornerShape(16.dp)),
                        contentAlignment = Alignment.Center,
                    ) {
                        DrinkVectorIllustration(
                            recipe = recipe,
                            primaryTint = palette.primaryText,
                            accentTint = palette.goldenCrema,
                            size = 48.dp,
                        )
                    }
                }
            }

            // Inline Ingredients Header + Compact Scale Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("Ingredients", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = palette.primaryText)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    listOf(1f to "1x", 2f to "2x", 5f to "5x").forEach { (mult, label) ->
                        FilterChip(
                            selected = multiplier == mult,
                            onClick = { multiplier = mult },
                            modifier = Modifier.height(36.dp),
                            label = { Text(label, fontSize = 12.sp, style = MaterialTheme.typography.labelMedium.tabular()) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = palette.sageMoss,
                                selectedLabelColor = palette.warmOatCream,
                                containerColor = palette.elevated,
                                labelColor = palette.secondaryText,
                            ),
                        )
                    }
                    FilterChip(
                        selected = multiplier !in listOf(1f, 2f, 5f),
                        onClick = {
                            customMultText = formatScaledQty(multiplier.toDouble())
                            customMultError = false
                            showCustomMultiplierDialog = true
                        },
                        modifier = Modifier.height(36.dp),
                        label = {
                            Text(
                                if (multiplier !in listOf(1f, 2f, 5f)) "${formatScaledQty(multiplier.toDouble())}x" else "Custom",
                                fontSize = 12.sp,
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = palette.goldenCrema,
                            selectedLabelColor = palette.warmOlive,
                            containerColor = palette.elevated,
                            labelColor = palette.secondaryText,
                        ),
                    )
                    if (recipe.temp != "Hot") {
                        FilterChip(
                            selected = showDilutionSlider,
                            onClick = { showDilutionSlider = !showDilutionSlider },
                            modifier = Modifier.height(36.dp),
                            label = { Text("Dilute", fontSize = 12.sp) },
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

            if (showDilutionSlider) {
                Surface(
                    modifier = Modifier.fillMaxWidth().border(1.dp, palette.elevatedBorder, RoundedCornerShape(16.dp)),
                    shape = RoundedCornerShape(16.dp),
                    color = palette.elevated,
                ) {
                    Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)) {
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
                            colors = SliderDefaults.colors(thumbColor = palette.softEucalyptus, activeTrackColor = palette.sageMoss),
                        )
                    }
                }
            }

            // Tappable Check-Off Ingredients Card
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, palette.elevatedBorder, RoundedCornerShape(20.dp)),
                shape = RoundedCornerShape(20.dp),
                color = palette.elevated,
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    recipe.ingredients.forEachIndexed { idx, ing ->
                        val checked = checkedIngredients.contains(idx)
                        val qtyText = if (ing.quantity != null) {
                            val scaled = if (ing.isScalable) ing.quantity * multiplier else ing.quantity
                            "${formatScaledQty(scaled)} ${ing.unit}"
                        } else {
                            ing.unit
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    if (checked) checkedIngredients.remove(idx) else checkedIngredients.add(idx)
                                }
                                .padding(vertical = 4.dp, horizontal = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(22.dp)
                                        .clip(CircleShape)
                                        .background(if (checked) palette.sageMoss else palette.canvas)
                                        .border(1.dp, palette.elevatedBorder, CircleShape),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    if (checked) CheckIcon(tint = palette.warmOatCream, size = 12.dp)
                                }
                                Column {
                                    Text(
                                        text = ing.name,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (checked) palette.captionText else palette.primaryText,
                                        textDecoration = if (checked) TextDecoration.LineThrough else TextDecoration.None,
                                    )
                                    if (ing.secondaryLabel != null) {
                                        Text(ing.secondaryLabel, fontSize = 12.sp, color = palette.secondaryText)
                                    }
                                }
                            }
                            if (state.fastMode || isSlidingDilution) {
                                Text(
                                    text = qtyText,
                                    style = MaterialTheme.typography.bodyMedium.tabular().copy(fontWeight = FontWeight.Bold),
                                    color = if (multiplier != 1f && ing.isScalable) palette.goldenCrema else palette.primaryText,
                                )
                            } else {
                                OdometerText(
                                    text = qtyText,
                                    style = MaterialTheme.typography.bodyMedium.tabular().copy(fontWeight = FontWeight.Bold),
                                    color = if (multiplier != 1f && ing.isScalable) palette.goldenCrema else palette.primaryText,
                                )
                            }
                        }
                    }
                    if (dilutionPct > 0 && dilutionWaterMl > 0) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Added Dilution Water ($dilutionPct%)", fontSize = 14.sp, color = palette.softEucalyptus)
                            Text(
                                text = "${formatScaledQty(dilutionWaterMl)} ml",
                                style = MaterialTheme.typography.bodyMedium.tabular(),
                                fontWeight = FontWeight.Bold,
                                color = palette.softEucalyptus,
                            )
                        }
                    }
                }
            }

            // Procedural Guide
            Text("Procedure", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = palette.primaryText)
            recipe.steps.forEach { step ->
                val done = completedSteps.contains(step.number)
                val timerId = "step-${recipe.id}-${step.number}"
                val activeTimer = state.activeTimers.firstOrNull { it.id == timerId }

                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, palette.elevatedBorder, RoundedCornerShape(20.dp))
                        .clip(RoundedCornerShape(20.dp))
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
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(if (done) palette.sageMoss else palette.canvas),
                            contentAlignment = Alignment.Center,
                        ) {
                            if (done) {
                                CheckIcon(tint = palette.warmOatCream, size = 14.dp)
                            } else {
                                Text("${step.number}", color = palette.warmOatCream, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            }
                        }
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = step.title,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (done) palette.captionText else palette.primaryText,
                                textDecoration = if (done) TextDecoration.LineThrough else TextDecoration.None,
                            )
                            Text(step.description, fontSize = 14.sp, color = palette.secondaryText)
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
                                    TimerProgressRing(progress = progress, ringColor = palette.softEucalyptus, size = 18.dp)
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

            if (recipe.notes.isNotBlank()) {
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
            books = state.books,
            defaultVenueId = recipe.venueId,
            fastMode = state.fastMode,
            onDismiss = { showEditSheet = false },
            onSave = { updated ->
                state.saveRecipe(updated)
                showEditSheet = false
                onSwitchRecipe(updated)
            },
            onDelete = {
                showEditSheet = false
                onDeleteRecipe(recipe)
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
                    onValueChange = {
                        customMultText = it
                        customMultError = false
                    },
                    label = { Text("Multiplier (0.5 – 50)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    isError = customMultError,
                    supportingText = if (customMultError) {
                        { Text("Enter a valid number between 0.1 and 50", color = palette.roastedTerracotta) }
                    } else null,
                    singleLine = true,
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val parsed = customMultText.toFloatOrNull()
                        if (parsed != null && parsed in 0.1f..50f) {
                            multiplier = parsed
                            showCustomMultiplierDialog = false
                        } else {
                            customMultError = true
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
    BackHandler(onBack = onExit)
    val palette = LocalBarPrepPalette.current
    val context = LocalContext.current
    var stepIndex by remember(recipe.id) { mutableIntStateOf(0) }
    var showNotes by remember { mutableStateOf(false) }
    var sunlightMode by remember { mutableStateOf(!palette.isDark) }

    val bgCanvas = if (sunlightMode) Color(0xFFEFEADF) else Color(0xFF303D2E)
    val cardSurface = if (sunlightMode) Color(0xFFF7F3EA) else Color(0xFF41513D)
    val textPrimary = if (sunlightMode) Color(0xFF303D2E) else Color(0xFFEFEADF)
    val textSecondary = if (sunlightMode) Color(0xB3303D2E) else palette.secondaryText

    DisposableEffect(Unit) {
        val window = (context as? Activity)?.window
        window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        onDispose { window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON) }
    }

    val safeIndex = stepIndex.coerceIn(0, (recipe.steps.size - 1).coerceAtLeast(0))
    val currentStep = recipe.steps.getOrNull(safeIndex)
    // Unified step timer ID shared with RecipeDetailScreen
    val timerId = currentStep?.let { "step-${recipe.id}-${it.number}" }
    val activeTimer = timerId?.let { id -> state.activeTimers.firstOrNull { it.id == id } }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(bgCanvas)
            .statusBarsPadding()
            .padding(18.dp),
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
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
                Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(palette.roastedTerracotta))
                Text("Awake · Service", color = textPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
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
                    colors = ButtonDefaults.buttonColors(containerColor = cardSurface, contentColor = textPrimary),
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
            Text(recipe.name, fontSize = 28.sp, fontWeight = FontWeight.Bold, color = textPrimary)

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

            if (currentStep != null) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .pointerInput(safeIndex, recipe.steps.size) {
                            detectHorizontalDragGestures { _, dragAmount ->
                                if (dragAmount < -40f && safeIndex < recipe.steps.lastIndex) {
                                    stepIndex = safeIndex + 1
                                } else if (dragAmount > 40f && safeIndex > 0) {
                                    stepIndex = safeIndex - 1
                                }
                            }
                        },
                    shape = RoundedCornerShape(20.dp),
                    color = cardSurface,
                ) {
                    Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("STEP ${currentStep.number} OF ${recipe.steps.size}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = palette.goldenCrema)
                        Text(currentStep.title, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = textPrimary)
                        Text(currentStep.description, fontSize = 17.sp, lineHeight = 24.sp, color = textPrimary.copy(alpha = 0.90f))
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
                                modifier = Modifier.fillMaxWidth().height(58.dp),
                                shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = palette.sageMoss, contentColor = palette.warmOatCream),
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

            if (recipe.notes.isNotBlank()) {
                OutlinedButton(onClick = { showNotes = !showNotes }, modifier = Modifier.height(48.dp)) {
                    Text(if (showNotes) "Hide Notes" else "Notes", color = palette.goldenCrema)
                }
                if (showNotes) {
                    Text(recipe.notes, fontSize = 15.sp, color = textSecondary)
                }
            }
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedButton(
                onClick = { if (safeIndex > 0) stepIndex = safeIndex - 1 },
                enabled = safeIndex > 0,
                modifier = Modifier.weight(1f).height(60.dp),
                shape = RoundedCornerShape(16.dp),
            ) {
                BackChevronIcon(tint = textPrimary, size = 16.dp)
                Spacer(modifier = Modifier.width(6.dp))
                Text("Prev", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = textPrimary)
            }
            Button(
                onClick = { if (safeIndex < recipe.steps.lastIndex) stepIndex = safeIndex + 1 else onExit() },
                modifier = Modifier.weight(1f).height(60.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = palette.sageMoss, contentColor = palette.warmOatCream),
            ) {
                Text(
                    text = if (safeIndex < recipe.steps.lastIndex) "Next Step" else "Finish",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                )
                if (safeIndex < recipe.steps.lastIndex) {
                    Spacer(modifier = Modifier.width(6.dp))
                    ForwardChevronIcon(tint = palette.warmOatCream, size = 16.dp)
                }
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
        Text(label, modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp), fontSize = 12.sp, color = palette.secondaryText)
    }
}

@Composable
fun TimerProgressRing(progress: Float, ringColor: Color, size: Dp) {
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
    return if (rounded % 1.0 == 0.0) rounded.toInt().toString()
    else String.format(java.util.Locale.US, "%.1f", rounded)
}

private data class EditableIngredientRow(
    val name: String,
    val qty: String,
    val unit: String,
)

private data class EditableStepRow(
    val title: String,
    val description: String,
    val timerSeconds: String,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditRecipeSheet(
    existing: RecipeSpec?,
    books: List<VenueBook>,
    defaultVenueId: String,
    fastMode: Boolean,
    onDismiss: () -> Unit,
    onSave: (RecipeSpec) -> Unit,
    onDelete: (() -> Unit)?,
) {
    BackHandler(onBack = onDismiss)
    val palette = LocalBarPrepPalette.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var name by remember { mutableStateOf(existing?.name ?: "") }
    var nameError by remember { mutableStateOf(false) }
    var nickname by remember { mutableStateOf(existing?.nickname ?: "") }
    var selectedVenueId by remember { mutableStateOf(existing?.venueId ?: defaultVenueId) }
    var temp by remember { mutableStateOf(existing?.temp ?: "Iced") }
    var isSignature by remember { mutableStateOf(existing?.isSignature ?: false) }
    var glassware by remember { mutableStateOf(existing?.glassware ?: "16oz Clear Cup") }
    var notes by remember { mutableStateOf(existing?.notes ?: "") }

    val ingredientRows = remember {
        mutableStateListOf<EditableIngredientRow>().apply {
            if (existing != null && existing.ingredients.isNotEmpty()) {
                addAll(
                    existing.ingredients.map {
                        EditableIngredientRow(
                            name = it.name,
                            qty = it.quantity?.let { q -> formatScaledQty(q) } ?: "",
                            unit = it.unit,
                        )
                    },
                )
            } else {
                add(EditableIngredientRow("Espresso", "1", "shot"))
                add(EditableIngredientRow("Milk", "200", "ml"))
            }
        }
    }

    val stepRows = remember {
        mutableStateListOf<EditableStepRow>().apply {
            if (existing != null && existing.steps.isNotEmpty()) {
                addAll(
                    existing.steps.map {
                        EditableStepRow(
                            title = it.title,
                            description = it.description,
                            timerSeconds = it.timerSeconds?.toString() ?: "",
                        )
                    },
                )
            } else {
                add(EditableStepRow("Brew Espresso", "Pull 1 shot of espresso.", "28"))
                add(EditableStepRow("Build & Serve", "Pour over milk and ice.", ""))
            }
        }
    }

    val unitChoices = listOf("ml", "g", "shot", "pump", "scoop", "cc", "oz", "dashes", "pcs", "fill cup")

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
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = if (existing == null) "Add New Recipe" else "Edit Recipe",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = palette.primaryText,
                )
                if (onDelete != null) {
                    TextButton(onClick = onDelete) {
                        TrashIcon(tint = palette.roastedTerracotta, size = 16.dp)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Delete", color = palette.roastedTerracotta, fontWeight = FontWeight.Bold)
                    }
                }
            }

            OutlinedTextField(
                value = name,
                onValueChange = {
                    name = it
                    if (it.isNotBlank()) nameError = false
                },
                label = { Text("Drink Name") },
                isError = nameError,
                supportingText = if (nameError) {
                    { Text("Drink name is required", color = palette.roastedTerracotta) }
                } else null,
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
            )

            OutlinedTextField(
                value = nickname,
                onValueChange = { nickname = it },
                label = { Text("Nickname / Subtitle (optional)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
            )

            Text("Book", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = palette.secondaryText)
            Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                books.forEach { b ->
                    FilterChip(
                        selected = selectedVenueId == b.id,
                        onClick = { selectedVenueId = b.id },
                        modifier = Modifier.height(44.dp),
                        label = { Text(b.title, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = palette.sageMoss,
                            selectedLabelColor = palette.warmOatCream,
                        ),
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Iced", "Hot", "Prep").forEach { t ->
                        FilterChip(
                            selected = temp == t,
                            onClick = { temp = t },
                            modifier = Modifier.height(44.dp),
                            label = { Text(t) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = palette.sageMoss,
                                selectedLabelColor = palette.warmOatCream,
                            ),
                        )
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Signature", fontSize = 13.sp, color = palette.secondaryText)
                    SmashToggle(checked = isSignature, onCheckedChange = { isSignature = it })
                }
            }

            OutlinedTextField(
                value = glassware,
                onValueChange = { glassware = it },
                label = { Text("Glassware / Vessel") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
            )

            // Structured Ingredient Rows
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Ingredients", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = palette.primaryText)
                TextButton(onClick = { ingredientRows.add(EditableIngredientRow("", "", "ml")) }) {
                    Text("+ Add Ingredient", color = palette.goldenCrema, fontWeight = FontWeight.Bold)
                }
            }

            ingredientRows.forEachIndexed { idx, row ->
                var unitMenuOpen by remember { mutableStateOf(false) }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    OutlinedTextField(
                        value = row.name,
                        onValueChange = { ingredientRows[idx] = row.copy(name = it) },
                        label = { Text("Ingredient") },
                        modifier = Modifier.weight(1.4f),
                        singleLine = true,
                    )
                    OutlinedTextField(
                        value = row.qty,
                        onValueChange = { ingredientRows[idx] = row.copy(qty = it) },
                        label = { Text("Qty") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(0.7f),
                        singleLine = true,
                    )
                    Box(modifier = Modifier.weight(0.8f)) {
                        OutlinedButton(
                            onClick = { unitMenuOpen = true },
                            modifier = Modifier.fillMaxWidth().height(54.dp),
                            contentPadding = PaddingValues(horizontal = 6.dp),
                        ) {
                            Text(row.unit, fontSize = 12.sp, color = palette.primaryText, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        DropdownMenu(expanded = unitMenuOpen, onDismissRequest = { unitMenuOpen = false }) {
                            unitChoices.forEach { u ->
                                DropdownMenuItem(
                                    text = { Text(u) },
                                    onClick = {
                                        ingredientRows[idx] = row.copy(unit = u)
                                        unitMenuOpen = false
                                    },
                                )
                            }
                        }
                    }
                    if (ingredientRows.size > 1) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .clickable { ingredientRows.removeAt(idx) },
                            contentAlignment = Alignment.Center,
                        ) {
                            TrashIcon(tint = palette.roastedTerracotta, size = 16.dp)
                        }
                    }
                }
            }

            // Structured Step Rows
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Procedure Steps", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = palette.primaryText)
                TextButton(onClick = { stepRows.add(EditableStepRow("", "", "")) }) {
                    Text("+ Add Step", color = palette.goldenCrema, fontWeight = FontWeight.Bold)
                }
            }

            stepRows.forEachIndexed { idx, sRow ->
                Surface(
                    modifier = Modifier.fillMaxWidth().border(1.dp, palette.elevatedBorder, RoundedCornerShape(16.dp)),
                    shape = RoundedCornerShape(16.dp),
                    color = palette.elevated,
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("Step ${idx + 1}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = palette.goldenCrema)
                            if (stepRows.size > 1) {
                                Box(
                                    modifier = Modifier.size(36.dp).clip(CircleShape).clickable { stepRows.removeAt(idx) },
                                    contentAlignment = Alignment.Center,
                                ) {
                                    TrashIcon(tint = palette.roastedTerracotta, size = 15.dp)
                                }
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = sRow.title,
                                onValueChange = { stepRows[idx] = sRow.copy(title = it) },
                                label = { Text("Step Title") },
                                modifier = Modifier.weight(1.4f),
                                singleLine = true,
                            )
                            OutlinedTextField(
                                value = sRow.timerSeconds,
                                onValueChange = { stepRows[idx] = sRow.copy(timerSeconds = it) },
                                label = { Text("Timer (s)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.weight(0.7f),
                                singleLine = true,
                            )
                        }
                        OutlinedTextField(
                            value = sRow.description,
                            onValueChange = { stepRows[idx] = sRow.copy(description = it) },
                            label = { Text("Instruction") },
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }

            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text("Notes (optional)") },
                modifier = Modifier.fillMaxWidth(),
            )

            MorphProgressButton(
                text = "Save Recipe",
                doneText = "Saved",
                containerColor = palette.sageMoss,
                contentColor = palette.warmOatCream,
                fastMode = fastMode,
                onAction = {
                    if (name.isBlank()) {
                        nameError = true
                        return@MorphProgressButton
                    }
                    val parsedIngs = ingredientRows
                        .filter { it.name.isNotBlank() }
                        .map { r ->
                            val q = r.qty.toDoubleOrNull()
                            IngredientSpec(
                                name = r.name.trim(),
                                quantity = q,
                                unit = r.unit,
                                isScalable = q != null,
                            )
                        }
                    val parsedSteps = stepRows
                        .filter { it.title.isNotBlank() || it.description.isNotBlank() }
                        .mapIndexed { idx, r ->
                            RecipeStepSpec(
                                number = idx + 1,
                                title = r.title.trim().ifBlank { "Step ${idx + 1}" },
                                description = r.description.trim().ifBlank { r.title.trim() },
                                timerSeconds = r.timerSeconds.toIntOrNull()?.takeIf { it > 0 },
                            )
                        }
                    val saved = RecipeSpec(
                        id = existing?.id ?: "custom-${System.currentTimeMillis()}",
                        venueId = selectedVenueId,
                        name = name.trim(),
                        nickname = nickname.trim(),
                        temp = temp,
                        isSignature = isSignature,
                        durationLabel = existing?.durationLabel ?: "02:00 min",
                        durationSeconds = existing?.durationSeconds ?: 120,
                        glassware = glassware.ifBlank { "16oz Clear Cup" },
                        iceType = if (temp == "Iced") "Full Ice" else "None",
                        garnish = existing?.garnish ?: "None",
                        baseYieldMl = existing?.baseYieldMl,
                        defaultDilutionPct = existing?.defaultDilutionPct ?: 0,
                        ingredients = parsedIngs.ifEmpty { listOf(IngredientSpec("Espresso", 1.0, "shot")) },
                        steps = parsedSteps.ifEmpty { listOf(RecipeStepSpec(1, "Prepare", "Build and serve.")) },
                        notes = notes.trim(),
                        counterpartId = existing?.counterpartId,
                    )
                    onSave(saved)
                },
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
