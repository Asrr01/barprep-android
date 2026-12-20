package com.barprep.app.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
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
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.barprep.app.data.BarPrepState
import com.barprep.app.data.BookEmblem
import com.barprep.app.data.BookMaterial
import com.barprep.app.data.BookTypography
import com.barprep.app.data.PrepStatus
import com.barprep.app.data.VenueBook
import com.barprep.app.ui.components.BookEmblemIcon
import com.barprep.app.ui.theme.LocalBarPrepPalette

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LibraryScreen(
    state: BarPrepState,
    searchQuery: String,
    onSearchChange: (String) -> Unit,
    onOpenBook: (VenueBook) -> Unit,
    bottomContentPadding: androidx.compose.ui.unit.Dp,
) {
    val palette = LocalBarPrepPalette.current
    var activeFilter by remember { mutableStateOf("My Bars") }
    var editingBook by remember { mutableStateOf<VenueBook?>(null) }
    var showAddBookDialog by remember { mutableStateOf(false) }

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
            book.subtitle.lowercase().contains(q) ||
            state.recipes.any { it.venueId == book.id && it.name.lowercase().contains(q) }
        matchesFilter && matchesQuery
    }

    val rows = filteredBooks.chunked(2)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = 8.dp,
            bottom = bottomContentPadding + 16.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchChange,
                modifier = Modifier.fillMaxWidth(),
                placeholder = {
                    Text(
                        "Search books, bars, recipes...",
                        color = palette.captionText,
                    )
                },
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
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        TextButton(onClick = { onSearchChange("") }) {
                            Text("Clear", color = palette.goldenCrema)
                        }
                    }
                },
            )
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
                        label = {
                            Text(
                                text = label,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            )
                        },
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

        item {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "Venue Menu Library",
                    fontSize = 22.sp,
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

        if (rows.isEmpty()) {
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, palette.elevatedBorder, RoundedCornerShape(18.dp)),
                    shape = RoundedCornerShape(18.dp),
                    color = palette.elevated,
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(
                            "No venue books match your filter",
                            fontWeight = FontWeight.SemiBold,
                            color = palette.primaryText,
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedButton(onClick = {
                            activeFilter = "All Books"
                            onSearchChange("")
                        }) {
                            Text("Show All Books", color = palette.goldenCrema)
                        }
                    }
                }
            }
        } else {
            items(rows) { pair ->
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        pair.forEach { book ->
                            VenueBookCoverCard(
                                book = book,
                                prepAlert = state.venueHasExpiringOrExpired(book.id),
                                modifier = Modifier.weight(1f),
                                onClick = { onOpenBook(book) },
                                onEditCover = { editingBook = book },
                            )
                        }
                        if (pair.size == 1) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                    // Warm wood/bronze shelf ledge with subtle contact shadow
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(bottomStart = 6.dp, bottomEnd = 6.dp))
                            .background(
                                Brush.verticalGradient(
                                    listOf(
                                        Color(0xFF6B523E),
                                        Color(0xFF473628),
                                    ),
                                ),
                            ),
                    )
                }
            }
        }

        item {
            Button(
                onClick = { showAddBookDialog = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = palette.elevated,
                    contentColor = palette.goldenCrema,
                ),
            ) {
                Text(
                    text = "+ Add New Menu Book",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }
    }

    val bookToEdit = editingBook
    if (bookToEdit != null) {
        EditMenuBookCoverSheet(
            book = bookToEdit,
            recipeCount = state.recipes.count { it.venueId == bookToEdit.id },
            onDismiss = { editingBook = null },
            onSave = { coverHex, textHex, material, typography, emblem, logoUri ->
                state.updateBookCover(
                    bookId = bookToEdit.id,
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

    if (showAddBookDialog) {
        AddMenuBookDialog(
            onDismiss = { showAddBookDialog = false },
            onAdd = { title, isCoffee ->
                state.addBook(
                    title = title,
                    isCoffeeVenue = isCoffee,
                    coverHex = if (isCoffee) 0xFF6B8064 else 0xFF5A7478,
                    textHex = 0xFFD9B878,
                )
                showAddBookDialog = false
            },
        )
    }
}

@Composable
fun VenueBookCoverCard(
    book: VenueBook,
    prepAlert: PrepStatus?,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
    onEditCover: (() -> Unit)? = null,
) {
    val palette = LocalBarPrepPalette.current
    val fontFamily = when (book.typography) {
        BookTypography.SERIF -> FontFamily.Serif
        BookTypography.MODERN -> FontFamily.SansSerif
        BookTypography.CRAFT -> FontFamily.Monospace
    }

    Box(
        modifier = modifier
            .aspectRatio(0.74f)
            .shadow(8.dp, RoundedCornerShape(topStart = 6.dp, bottomStart = 6.dp, topEnd = 14.dp, bottomEnd = 14.dp))
            .clip(RoundedCornerShape(topStart = 6.dp, bottomStart = 6.dp, topEnd = 14.dp, bottomEnd = 14.dp))
            .background(book.coverColor)
            .clickable(onClick = onClick),
    ) {
        // Subtle material texture overlay
        Canvas(modifier = Modifier.matchParentSize()) {
            // Book spine crease on left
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

        // Expiring / Expired corner dot
        if (prepAlert != null) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(10.dp)
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(
                        if (prepAlert == PrepStatus.EXPIRED) palette.roastedTerracotta else palette.goldenCrema,
                    ),
            )
        }

        // Edit Cover action button (44dp touch target)
        if (onEditCover != null) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(start = 10.dp, top = 4.dp)
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.18f))
                    .clickable(onClick = onEditCover),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "✎",
                    color = book.textColor,
                    fontSize = 14.sp,
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(start = 18.dp, end = 12.dp, top = 28.dp, bottom = 14.dp),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(modifier = Modifier.height(6.dp))
            BookEmblemIcon(
                emblem = book.emblem,
                tint = book.textColor,
                size = 36.dp,
            )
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
                text = book.subtitle,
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
    onDismiss: () -> Unit,
    onSave: (Long, Long, BookMaterial, BookTypography, BookEmblem, String?) -> Unit,
) {
    val palette = LocalBarPrepPalette.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = false)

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
        0xFF6B8064L to 0xFFD9B878L, // Sage Moss + Golden Crema
        0xFF93A88BL to 0xFF303D2EL, // Soft Eucalyptus + Warm Olive
        0xFFE4DCCDL to 0xFF5F7659L, // Oat Linen + Dark Sage
        0xFF5A7478L to 0xFFD9B878L, // Slate Juniper + Golden Crema
        0xFFB86E4BL to 0xFFEFEADFL, // Rich Terracotta + Warm Oat Cream
        0xFFD9B878L to 0xFF303D2EL, // Golden Crema + Warm Olive
    )

    val previewBook = book.copy(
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
                TextButton(onClick = onDismiss) {
                    Text("Close", color = palette.secondaryText)
                }
                Text(
                    text = "Edit Menu Book Cover",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = palette.primaryText,
                )
                TextButton(onClick = { previewMode = !previewMode }) {
                    Text(if (previewMode) "Edit" else "Preview", color = palette.goldenCrema)
                }
            }

            // Live Interactive Book Preview
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center,
            ) {
                VenueBookCoverCard(
                    book = previewBook,
                    prepAlert = null,
                    modifier = Modifier.width(156.dp),
                    onClick = {},
                )
            }

            if (!previewMode) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "Cover Background & Material",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = palette.primaryText,
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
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

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        BookMaterial.entries.forEach { mat ->
                            val selected = material == mat
                            FilterChip(
                                selected = selected,
                                onClick = { material = mat },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(44.dp),
                                label = {
                                    Text(
                                        mat.label,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                },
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
                    Text(
                        "Custom Logo / Brandmark",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = palette.primaryText,
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        OutlinedButton(
                            onClick = { logoPicker.launch("image/*") },
                            modifier = Modifier.height(44.dp),
                        ) {
                            Text("+ Upload Logo", color = palette.goldenCrema, fontSize = 13.sp)
                        }
                        BookEmblem.entries.forEach { em ->
                            val selected = emblem == em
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
                                    .clickable { emblem = em },
                                contentAlignment = Alignment.Center,
                            ) {
                                BookEmblemIcon(
                                    emblem = em,
                                    tint = palette.warmOatCream,
                                    size = 24.dp,
                                )
                            }
                        }
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "Typography",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = palette.primaryText,
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        BookTypography.entries.forEach { type ->
                            val selected = typography == type
                            FilterChip(
                                selected = selected,
                                onClick = { typography = type },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(44.dp),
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

            Button(
                onClick = { onSave(coverHex, textHex, material, typography, emblem, logoUri) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = palette.goldenCrema,
                    contentColor = palette.warmOlive,
                ),
            ) {
                Text(
                    "Save Cover Style",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Active for: ${book.title} · $recipeCount Recipes",
                    fontSize = 13.sp,
                    color = palette.secondaryText,
                )
                Text("›", color = palette.secondaryText, fontSize = 18.sp)
            }
        }
    }
}

@Composable
private fun AddMenuBookDialog(
    onDismiss: () -> Unit,
    onAdd: (String, Boolean) -> Unit,
) {
    val palette = LocalBarPrepPalette.current
    var title by remember { mutableStateOf("") }
    var isCoffee by remember { mutableStateOf(true) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = palette.elevated,
        titleContentColor = palette.primaryText,
        textContentColor = palette.secondaryText,
        title = { Text("Add New Menu Book", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Venue / Book Title") },
                    singleLine = true,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = isCoffee,
                        onClick = { isCoffee = true },
                        label = { Text("Coffee / Roastery") },
                    )
                    FilterChip(
                        selected = !isCoffee,
                        onClick = { isCoffee = false },
                        label = { Text("Cocktail Bar") },
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { if (title.isNotBlank()) onAdd(title.trim(), isCoffee) },
                colors = ButtonDefaults.buttonColors(
                    containerColor = palette.sageMoss,
                    contentColor = palette.warmOatCream,
                ),
            ) {
                Text("Create Book")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = palette.secondaryText)
            }
        },
    )
}
