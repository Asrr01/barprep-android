package com.barprep.app.ui.screens

import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.barprep.app.data.BarPrepState
import com.barprep.app.data.BookEmblem
import com.barprep.app.data.BookMaterial
import com.barprep.app.data.BookTypography
import com.barprep.app.data.RecipeSpec
import com.barprep.app.data.VenueBook
import com.barprep.app.ui.components.BookEmblemIcon
import com.barprep.app.ui.components.DrinkVectorIllustration
import com.barprep.app.ui.components.ForwardChevronIcon
import com.barprep.app.ui.components.MoreDotsIcon
import com.barprep.app.ui.components.MorphProgressButton
import com.barprep.app.ui.components.OriginAwareMenu
import com.barprep.app.ui.components.carouselDepth
import com.barprep.app.ui.components.dragLift
import com.barprep.app.ui.components.rememberScrollVelocityTilt
import com.barprep.app.ui.components.velocityTilt
import com.barprep.app.ui.theme.LocalBarPrepPalette

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LibraryScreen(
    state: BarPrepState,
    searchQuery: String,
    onClearSearch: () -> Unit,
    onOpenBook: (VenueBook) -> Unit,
    onOpenRecipe: (RecipeSpec) -> Unit,
    onDeleteBook: (VenueBook) -> Unit,
    bottomContentPadding: Dp,
) {
    val palette = LocalBarPrepPalette.current
    var activeFilter by remember { mutableStateOf("All Books") }
    var editingBook by remember { mutableStateOf<VenueBook?>(null) }
    var bookToDelete by remember { mutableStateOf<VenueBook?>(null) }
    var showAddBookSheet by remember { mutableStateOf(false) }
    val listState = rememberLazyListState()
    val tilt = if (state.fastMode) 0f else rememberScrollVelocityTilt(listState)

    val filters = listOf("All Books", "My Bars", "Shared", "Favorites")

    val filteredBooks = state.books.filter { book ->
        val matchesFilter = when (activeFilter) {
            "My Bars" -> book.categoryTag == "My Bars"
            "Shared" -> book.categoryTag == "Shared"
            "Favorites" -> book.isFavorite
            else -> true
        }
        val q = searchQuery.trim().lowercase()
        val matchesQuery = q.isEmpty() ||
            book.title.lowercase().contains(q) ||
            state.recipes.any { it.venueId == book.id && it.name.lowercase().contains(q) }
        matchesFilter && matchesQuery
    }

    val rows = filteredBooks.chunked(2)

    LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = 4.dp,
            bottom = bottomContentPadding + 16.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "Venue Menu Library",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = palette.primaryText,
                )
                Text(
                    text = "Select a bar or shop book to open",
                    fontSize = 14.sp,
                    color = palette.secondaryText,
                )
            }
        }

        // Direct Drink Search Results right from Library
        val q = searchQuery.trim().lowercase()
        if (q.isNotEmpty()) {
            val matchingDrinks = state.recipes.filter { r ->
                r.name.lowercase().contains(q) ||
                    r.nickname.lowercase().contains(q) ||
                    r.ingredients.any { it.name.lowercase().contains(q) }
            }
            if (matchingDrinks.isNotEmpty()) {
                item {
                    Text(
                        text = "MATCHING DRINKS (${matchingDrinks.size})",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = palette.goldenCrema,
                    )
                }
                items(matchingDrinks.chunked(2)) { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        pair.forEach { drink ->
                            SimpleDrinkTileCard(
                                recipe = drink,
                                modifier = Modifier.weight(1f),
                                onClick = { onOpenRecipe(drink) },
                            )
                        }
                        if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
                    }
                }
            } else if (filteredBooks.isEmpty()) {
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
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text("No books or drinks match \"$searchQuery\"", color = palette.primaryText, fontWeight = FontWeight.SemiBold)
                            OutlinedButton(onClick = onClearSearch, modifier = Modifier.height(44.dp)) {
                                Text("Clear Search", color = palette.goldenCrema)
                            }
                        }
                    }
                }
            }
        }

        // Pinned / Favorite Shift Books Carousel
        val pinnedBooks = state.books.filter { it.isFavorite }
        if (pinnedBooks.isNotEmpty() && searchQuery.isBlank()) {
            item {
                val pagerState = rememberPagerState(pageCount = { pinnedBooks.size })
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "PINNED SHIFT BOOKS",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = palette.softEucalyptus,
                    )
                    HorizontalPager(
                        state = pagerState,
                        contentPadding = PaddingValues(horizontal = 64.dp),
                        pageSpacing = 14.dp,
                        modifier = Modifier.fillMaxWidth(),
                    ) { page ->
                        val pageOffset = (pagerState.currentPage - page) + pagerState.currentPageOffsetFraction
                        val book = pinnedBooks[page]
                        VenueBookCoverCard(
                            book = book,
                            recipeCount = state.recipeCountForBook(book.id),
                            modifier = Modifier
                                .fillMaxWidth()
                                .carouselDepth(pageOffset),
                            onClick = { onOpenBook(book) },
                            onEditCover = { editingBook = book },
                            onToggleFavorite = { state.toggleBookFavorite(book.id) },
                            onRequestDelete = { bookToDelete = book },
                        )
                    }
                }
            }
        }

        // 1-Tap Rush Favorites Drink Strip
        val rushDrinks = state.favoriteRecipeIds.mapNotNull { id -> state.recipes.firstOrNull { it.id == id } }
        if (rushDrinks.isNotEmpty() && searchQuery.isBlank()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "RUSH FAVORITES",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = palette.goldenCrema,
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        rushDrinks.forEach { drink ->
                            Surface(
                                modifier = Modifier
                                    .width(120.dp)
                                    .border(1.dp, palette.elevatedBorder, RoundedCornerShape(16.dp))
                                    .clip(RoundedCornerShape(16.dp))
                                    .clickable { onOpenRecipe(drink) },
                                color = palette.elevated,
                            ) {
                                Column(
                                    modifier = Modifier.fillMaxWidth().padding(10.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    DrinkVectorIllustration(
                                        recipe = drink,
                                        primaryTint = palette.primaryText,
                                        accentTint = palette.goldenCrema,
                                        size = 38.dp,
                                    )
                                    Text(
                                        text = drink.name,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = palette.primaryText,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                        textAlign = TextAlign.Center,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                filters.forEach { label ->
                    val selected = activeFilter == label
                    FilterChip(
                        selected = selected,
                        onClick = { activeFilter = label },
                        modifier = Modifier.height(44.dp),
                        label = { Text(label, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium) },
                        shape = RoundedCornerShape(999.dp),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = palette.sageMoss,
                            selectedLabelColor = palette.warmOatCream,
                            containerColor = palette.elevated,
                            labelColor = palette.secondaryText,
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selected,
                            borderColor = palette.elevatedBorder,
                            selectedBorderColor = palette.softEucalyptus,
                        ),
                    )
                }
            }
        }

        if (rows.isEmpty() && searchQuery.isBlank()) {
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
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text("No venue books in \"$activeFilter\"", fontWeight = FontWeight.SemiBold, color = palette.primaryText)
                        OutlinedButton(onClick = { activeFilter = "All Books" }, modifier = Modifier.height(44.dp)) {
                            Text("Show All Books", color = palette.goldenCrema)
                        }
                    }
                }
            }
        } else {
            items(rows) { pair ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .velocityTilt(tilt),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        pair.forEach { book ->
                            VenueBookCoverCard(
                                book = book,
                                recipeCount = state.recipeCountForBook(book.id),
                                modifier = Modifier
                                    .weight(1f)
                                    .dragLift(),
                                onClick = { onOpenBook(book) },
                                onEditCover = { editingBook = book },
                                onToggleFavorite = { state.toggleBookFavorite(book.id) },
                                onRequestDelete = { bookToDelete = book },
                            )
                        }
                        if (pair.size == 1) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(bottomStart = 6.dp, bottomEnd = 6.dp))
                            .background(
                                Brush.verticalGradient(listOf(Color(0xFF6B523E), Color(0xFF473628))),
                            ),
                    )
                }
            }
        }

        item {
            Button(
                onClick = { showAddBookSheet = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = palette.elevated,
                    contentColor = palette.goldenCrema,
                ),
            ) {
                Text("+ Add New Menu Book", fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }

    val bookToEdit = editingBook
    if (bookToEdit != null) {
        EditMenuBookCoverSheet(
            book = bookToEdit,
            recipeCount = state.recipeCountForBook(bookToEdit.id),
            fastMode = state.fastMode,
            onDismiss = { editingBook = null },
            onSave = { title, coverHex, textHex, material, typography, emblem, logoUri ->
                state.updateBookCover(
                    bookId = bookToEdit.id,
                    title = title,
                    coverColorHex = coverHex,
                    textColorHex = textHex,
                    material = material,
                    typography = typography,
                    emblem = emblem,
                    customLogoUri = logoUri,
                )
                editingBook = null
            },
        )
    }

    if (showAddBookSheet) {
        AddMenuBookSheet(
            fastMode = state.fastMode,
            onDismiss = { showAddBookSheet = false },
            onAdd = { title, coverHex, textHex, emblem ->
                state.addBook(title = title, coverHex = coverHex, textHex = textHex, emblem = emblem)
                showAddBookSheet = false
            },
        )
    }

    val delBook = bookToDelete
    if (delBook != null) {
        AlertDialog(
            onDismissRequest = { bookToDelete = null },
            containerColor = palette.elevated,
            title = { Text("Delete Menu Book?", color = palette.primaryText, fontWeight = FontWeight.Bold) },
            text = { Text("Remove \"${delBook.title}\" from your library?", color = palette.secondaryText) },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteBook(delBook)
                        bookToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = palette.roastedTerracotta, contentColor = palette.warmOatCream),
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { bookToDelete = null }) {
                    Text("Cancel", color = palette.secondaryText)
                }
            },
        )
    }
}

@Composable
fun VenueBookCoverCard(
    book: VenueBook,
    recipeCount: Int,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
    onEditCover: (() -> Unit)? = null,
    onToggleFavorite: (() -> Unit)? = null,
    onRequestDelete: (() -> Unit)? = null,
) {
    var menuExpanded by remember { mutableStateOf(false) }

    val fontFamily = when (book.typography) {
        BookTypography.SERIF -> FontFamily.Serif
        BookTypography.MODERN -> FontFamily.SansSerif
        BookTypography.CRAFT -> FontFamily.Monospace
    }

    Box(
        modifier = modifier
            .aspectRatio(0.76f)
            .shadow(8.dp, RoundedCornerShape(topStart = 6.dp, bottomStart = 6.dp, topEnd = 16.dp, bottomEnd = 16.dp))
            .clip(RoundedCornerShape(topStart = 6.dp, bottomStart = 6.dp, topEnd = 16.dp, bottomEnd = 16.dp))
            .background(book.coverColor)
            .clickable(onClick = onClick),
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            drawRect(
                color = Color.Black.copy(alpha = 0.16f),
                topLeft = Offset.Zero,
                size = androidx.compose.ui.geometry.Size(14f, size.height),
            )
            if (book.material == BookMaterial.LINEN) {
                var y = 0f
                while (y < size.height) {
                    drawLine(
                        color = Color.White.copy(alpha = 0.03f),
                        start = Offset(0f, y),
                        end = Offset(size.width, y),
                        strokeWidth = 1f,
                    )
                    y += 8f
                }
            } else if (book.material == BookMaterial.LEATHER) {
                drawRoundRect(
                    color = Color.Black.copy(alpha = 0.10f),
                    topLeft = Offset(18f, 12f),
                    size = androidx.compose.ui.geometry.Size(size.width - 30f, size.height - 24f),
                    style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2f),
                )
            }
        }

        if (onEditCover != null) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(4.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.18f))
                        .clickable { menuExpanded = true },
                    contentAlignment = Alignment.Center,
                ) {
                    MoreDotsIcon(tint = book.textColor, size = 18.dp)
                }

                OriginAwareMenu(
                    expanded = menuExpanded,
                    onDismiss = { menuExpanded = false },
                    items = buildList {
                        add("Open Book" to onClick)
                        add("Edit Cover" to onEditCover)
                        if (onToggleFavorite != null) {
                            add((if (book.isFavorite) "Unstar" else "Favorite") to onToggleFavorite)
                        }
                        if (onRequestDelete != null) {
                            add("Delete Book" to onRequestDelete)
                        }
                    },
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(start = 18.dp, end = 12.dp, top = 30.dp, bottom = 14.dp),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(modifier = Modifier.height(6.dp))
            val context = LocalContext.current
            val customBitmap = remember(book.customLogoUri) {
                book.customLogoUri?.let { uriStr ->
                    runCatching {
                        context.contentResolver.openInputStream(Uri.parse(uriStr))?.use { stream ->
                            BitmapFactory.decodeStream(stream)?.asImageBitmap()
                        }
                    }.getOrNull()
                }
            }
            if (customBitmap != null) {
                Image(
                    bitmap = customBitmap,
                    contentDescription = "Book Logo",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(40.dp).clip(RoundedCornerShape(8.dp)),
                )
            } else {
                BookEmblemIcon(emblem = book.emblem, tint = book.textColor, size = 38.dp)
            }
            Text(
                text = book.title,
                color = book.textColor,
                fontFamily = fontFamily,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                lineHeight = 18.sp,
                textAlign = TextAlign.Center,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = if (recipeCount == 1) "1 Recipe" else "$recipeCount Recipes",
                color = book.textColor.copy(alpha = 0.80f),
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EditMenuBookCoverSheet(
    book: VenueBook,
    recipeCount: Int,
    fastMode: Boolean,
    onDismiss: () -> Unit,
    onSave: (String, Long, Long, BookMaterial, BookTypography, BookEmblem, String?) -> Unit,
) {
    BackHandler(onBack = onDismiss)
    val palette = LocalBarPrepPalette.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = false)

    var title by remember { mutableStateOf(book.title) }
    var coverHex by remember { mutableLongStateOf(book.coverColorHex) }
    var textHex by remember { mutableLongStateOf(book.textColorHex) }
    var material by remember { mutableStateOf(book.material) }
    var typography by remember { mutableStateOf(book.typography) }
    var emblem by remember { mutableStateOf(book.emblem) }
    var logoUri by remember { mutableStateOf(book.customLogoUri) }
    var previewMode by remember { mutableStateOf(false) }

    val logoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent(),
    ) { uri ->
        if (uri != null) logoUri = uri.toString()
    }

    val swatches = listOf(
        0xFF6B8064L to 0xFFD9B878L,
        0xFF93A88BL to 0xFF303D2EL,
        0xFFE4DCCDL to 0xFF5F7659L,
        0xFF5A7478L to 0xFFD9B878L,
        0xFFB86E4BL to 0xFFEFEADFL,
        0xFFD9B878L to 0xFF303D2EL,
    )

    val previewBook = book.copy(
        title = title.ifBlank { book.title },
        coverColorHex = coverHex,
        textColorHex = textHex,
        material = material,
        typography = typography,
        emblem = emblem,
        customLogoUri = logoUri,
    )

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
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TextButton(onClick = onDismiss) { Text("Close", color = palette.secondaryText) }
                Text("Edit Menu Book Cover", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = palette.primaryText)
                TextButton(onClick = { previewMode = !previewMode }) {
                    Text(if (previewMode) "Edit" else "Preview", color = palette.goldenCrema)
                }
            }

            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                VenueBookCoverCard(
                    book = previewBook,
                    recipeCount = recipeCount,
                    modifier = Modifier.width(156.dp),
                    onClick = {},
                )
            }

            if (!previewMode) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Book Title") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                )

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Cover Background & Material", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = palette.primaryText)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        swatches.forEach { (bg, fg) ->
                            val selected = coverHex == bg
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(Color(bg))
                                    .border(
                                        width = if (selected) 3.dp else 1.dp,
                                        color = if (selected) palette.goldenCrema else palette.elevatedBorder,
                                        shape = CircleShape,
                                    )
                                    .clickable {
                                        coverHex = bg
                                        textHex = fg
                                    },
                            )
                        }
                    }

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        BookMaterial.entries.forEach { mat ->
                            FilterChip(
                                selected = material == mat,
                                onClick = { material = mat },
                                modifier = Modifier.weight(1f).height(44.dp),
                                label = { Text(mat.label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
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

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Custom Logo / Brandmark", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = palette.primaryText)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        OutlinedButton(onClick = { logoPicker.launch("image/*") }, modifier = Modifier.height(44.dp)) {
                            Text("+ Upload Logo", color = palette.goldenCrema, fontSize = 13.sp)
                        }
                        BookEmblem.entries.forEach { em ->
                            val selected = emblem == em && logoUri == null
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (selected) palette.sageMoss else palette.elevated)
                                    .border(
                                        1.dp,
                                        if (selected) palette.goldenCrema else palette.elevatedBorder,
                                        RoundedCornerShape(12.dp),
                                    )
                                    .clickable {
                                        emblem = em
                                        logoUri = null
                                    },
                                contentAlignment = Alignment.Center,
                            ) {
                                BookEmblemIcon(emblem = em, tint = palette.warmOatCream, size = 24.dp)
                            }
                        }
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Typography", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = palette.primaryText)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        BookTypography.entries.forEach { type ->
                            FilterChip(
                                selected = typography == type,
                                onClick = { typography = type },
                                modifier = Modifier.weight(1f).height(44.dp),
                                label = { Text(type.label) },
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
            }

            MorphProgressButton(
                text = "Save Cover Style",
                doneText = "Saved",
                containerColor = palette.goldenCrema,
                contentColor = palette.warmOlive,
                fastMode = fastMode,
                onAction = { onSave(title, coverHex, textHex, material, typography, emblem, logoUri) },
                modifier = Modifier.fillMaxWidth(),
            )

            Row(
                modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("Active for: ${book.title} · $recipeCount Recipes", fontSize = 13.sp, color = palette.secondaryText)
                ForwardChevronIcon(tint = palette.secondaryText, size = 14.dp)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddMenuBookSheet(
    fastMode: Boolean,
    onDismiss: () -> Unit,
    onAdd: (String, Long, Long, BookEmblem) -> Unit,
) {
    BackHandler(onBack = onDismiss)
    val palette = LocalBarPrepPalette.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var title by remember { mutableStateOf("") }
    var showError by remember { mutableStateOf(false) }
    var coverHex by remember { mutableLongStateOf(0xFF6B8064L) }
    var textHex by remember { mutableLongStateOf(0xFFD9B878L) }
    var emblem by remember { mutableStateOf(BookEmblem.BARPREP_CUP) }

    val swatches = listOf(
        0xFF6B8064L to 0xFFD9B878L,
        0xFF5A7478L to 0xFFD9B878L,
        0xFFE4DCCDL to 0xFF5F7659L,
        0xFFB86E4BL to 0xFFEFEADFL,
    )

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = palette.canvas,
        contentColor = palette.primaryText,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text("Add New Menu Book", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = palette.primaryText)
            OutlinedTextField(
                value = title,
                onValueChange = {
                    title = it
                    if (it.isNotBlank()) showError = false
                },
                label = { Text("Book / Shop Name") },
                isError = showError,
                supportingText = if (showError) {
                    { Text("Please enter a book name", color = palette.roastedTerracotta) }
                } else null,
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
            )

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                swatches.forEach { (bg, fg) ->
                    val selected = coverHex == bg
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(Color(bg))
                            .border(if (selected) 3.dp else 1.dp, if (selected) palette.goldenCrema else palette.elevatedBorder, CircleShape)
                            .clickable {
                                coverHex = bg
                                textHex = fg
                            },
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                BookEmblem.entries.forEach { em ->
                    val selected = emblem == em
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (selected) palette.sageMoss else palette.elevated)
                            .clickable { emblem = em },
                        contentAlignment = Alignment.Center,
                    ) {
                        BookEmblemIcon(emblem = em, tint = palette.warmOatCream, size = 24.dp)
                    }
                }
            }

            MorphProgressButton(
                text = "Create Book",
                doneText = "Created",
                containerColor = palette.sageMoss,
                contentColor = palette.warmOatCream,
                fastMode = fastMode,
                onAction = {
                    if (title.isBlank()) {
                        showError = true
                    } else {
                        onAdd(title.trim(), coverHex, textHex, emblem)
                    }
                },
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
