package com.barprep.app.ui.main

import android.content.Context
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.barprep.app.data.DrinkCatalog
import com.barprep.app.data.DrinkCategory
import com.barprep.app.data.DrinkRecipe
import com.barprep.app.data.DrinkTemp

private val EspressoBrown = Color(0xFF4A2C1D)
private val CremaAmber = Color(0xFFB45309)
private val CreamSurface = Color(0xFFFAF7F2)
private val IcedBlue = Color(0xFF0369A1)
private val IcedBg = Color(0xFFE0F2FE)
private val HotBg = Color(0xFFFEF3C7)

@Composable
fun BarPrepOfflineApp() {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("barprep_prefs", Context.MODE_PRIVATE) }

    var searchQuery by remember { mutableStateOf("") }
    var selectedTemp by remember { mutableStateOf<DrinkTemp?>(null) }
    var selectedCategory by remember { mutableStateOf<DrinkCategory?>(null) }
    var showFavoritesOnly by remember { mutableStateOf(false) }
    var selectedDrink by remember { mutableStateOf<DrinkRecipe?>(null) }
    var favoriteIds by remember {
        mutableStateOf(prefs.getStringSet("favorites", emptySet())?.toSet() ?: emptySet())
    }

    fun toggleFavorite(id: String) {
        val next = if (favoriteIds.contains(id)) favoriteIds - id else favoriteIds + id
        favoriteIds = next
        prefs.edit().putStringSet("favorites", next).apply()
    }

    val activeDrink = selectedDrink
    if (activeDrink != null) {
        DrinkDetailScreen(
            drink = activeDrink,
            isFavorite = favoriteIds.contains(activeDrink.id),
            onToggleFavorite = { toggleFavorite(activeDrink.id) },
            onBack = { selectedDrink = null },
            onSwitchCounterpart = { counterpartId ->
                DrinkCatalog.findById(counterpartId)?.let { selectedDrink = it }
            },
        )
        return
    }

    val filteredDrinks = remember(searchQuery, selectedTemp, selectedCategory, showFavoritesOnly, favoriteIds) {
        val q = searchQuery.trim().lowercase()
        DrinkCatalog.allDrinks.filter { drink ->
            val matchesTemp = selectedTemp == null || drink.temp == selectedTemp
            val matchesCat = selectedCategory == null || drink.category == selectedCategory
            val matchesFav = !showFavoritesOnly || favoriteIds.contains(drink.id)
            val matchesQuery = q.isEmpty() ||
                drink.name.lowercase().contains(q) ||
                drink.nickname.lowercase().contains(q) ||
                drink.ingredients.any { it.lowercase().contains(q) } ||
                drink.directions.any { it.lowercase().contains(q) }
            matchesTemp && matchesCat && matchesFav && matchesQuery
        }
    }

    Scaffold(
        containerColor = CreamSurface,
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White)
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Text(
                            text = "BarPrep Offline",
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            color = EspressoBrown,
                        )
                        Text(
                            text = "${DrinkCatalog.allDrinks.size} shift recipes · Works offline",
                            fontSize = 12.sp,
                            color = Color(0xFF57534E),
                        )
                    }
                    Surface(
                        color = Color(0xFFD1FAE5),
                        shape = RoundedCornerShape(999.dp),
                    ) {
                        Text(
                            text = "OFFLINE READY",
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF065F46),
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("Search drink, nickname, or ingredient...") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            TextButton(onClick = { searchQuery = "" }) {
                                Text("Clear")
                            }
                        }
                    },
                )

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    FilterChip(
                        selected = showFavoritesOnly,
                        onClick = { showFavoritesOnly = !showFavoritesOnly },
                        label = { Text("★ Starred (${favoriteIds.size})") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = CremaAmber,
                            selectedLabelColor = Color.White,
                        ),
                    )
                    FilterChip(
                        selected = selectedTemp == DrinkTemp.ICED,
                        onClick = {
                            selectedTemp = if (selectedTemp == DrinkTemp.ICED) null else DrinkTemp.ICED
                        },
                        label = { Text("Iced") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = IcedBlue,
                            selectedLabelColor = Color.White,
                        ),
                    )
                    FilterChip(
                        selected = selectedTemp == DrinkTemp.HOT,
                        onClick = {
                            selectedTemp = if (selectedTemp == DrinkTemp.HOT) null else DrinkTemp.HOT
                        },
                        label = { Text("Hot") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = CremaAmber,
                            selectedLabelColor = Color.White,
                        ),
                    )
                    DrinkCategory.entries.forEach { cat ->
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = {
                                selectedCategory = if (selectedCategory == cat) null else cat
                            },
                            label = { Text(cat.label) },
                        )
                    }
                }
            }
        },
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (filteredDrinks.isEmpty()) {
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = Color.White,
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Text("No drinks match your filters.", fontWeight = FontWeight.SemiBold)
                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedButton(
                                onClick = {
                                    searchQuery = ""
                                    selectedTemp = null
                                    selectedCategory = null
                                    showFavoritesOnly = false
                                },
                            ) {
                                Text("Reset Filters")
                            }
                        }
                    }
                }
            } else {
                items(filteredDrinks, key = { it.id }) { drink ->
                    DrinkListCard(
                        drink = drink,
                        isFavorite = favoriteIds.contains(drink.id),
                        onToggleFavorite = { toggleFavorite(drink.id) },
                        onClick = { selectedDrink = drink },
                    )
                }
            }
        }
    }
}

@Composable
private fun DrinkListCard(
    drink: DrinkRecipe,
    isFavorite: Boolean,
    onToggleFavorite: () -> Unit,
    onClick: () -> Unit,
) {
    val isIced = drink.temp == DrinkTemp.ICED
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .border(1.dp, Color(0xFFE7E5E4), RoundedCornerShape(18.dp))
            .clickable(onClick = onClick),
        color = Color.White,
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Surface(
                            color = if (isIced) IcedBg else HotBg,
                            shape = RoundedCornerShape(8.dp),
                        ) {
                            Text(
                                text = drink.temp.label.uppercase(),
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isIced) IcedBlue else CremaAmber,
                            )
                        }
                        Text(
                            text = "${drink.prepMinutes} min · ${drink.category.label}",
                            fontSize = 12.sp,
                            color = Color(0xFF78716C),
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = drink.name,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold,
                        color = EspressoBrown,
                    )
                    Text(
                        text = "\"${drink.nickname}\"",
                        fontSize = 13.sp,
                        color = CremaAmber,
                        fontWeight = FontWeight.Medium,
                    )
                }

                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onToggleFavorite),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = if (isFavorite) "★" else "☆",
                        fontSize = 22.sp,
                        color = if (isFavorite) CremaAmber else Color(0xFFA8A29E),
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = drink.ingredients.joinToString(" · "),
                fontSize = 13.sp,
                color = Color(0xFF44403C),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun DrinkDetailScreen(
    drink: DrinkRecipe,
    isFavorite: Boolean,
    onToggleFavorite: () -> Unit,
    onBack: () -> Unit,
    onSwitchCounterpart: (String) -> Unit,
) {
    val checkedIngredients = remember(drink.id) { mutableStateListOf<Int>() }
    val completedSteps = remember(drink.id) { mutableStateListOf<Int>() }
    val isIced = drink.temp == DrinkTemp.ICED

    Scaffold(
        containerColor = CreamSurface,
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White)
                    .statusBarsPadding()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TextButton(
                    onClick = onBack,
                    modifier = Modifier.height(44.dp),
                ) {
                    Text("← All Drinks", fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (drink.counterpartId != null) {
                        OutlinedButton(
                            onClick = { onSwitchCounterpart(drink.counterpartId) },
                            modifier = Modifier.height(40.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp),
                        ) {
                            Text(
                                text = if (isIced) "Switch to Hot" else "Switch to Iced",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                    }
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .clickable(onClick = onToggleFavorite),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = if (isFavorite) "★" else "☆",
                            fontSize = 24.sp,
                            color = if (isFavorite) CremaAmber else Color(0xFFA8A29E),
                        )
                    }
                }
            }
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Header card
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = Color.White,
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Surface(
                            color = if (isIced) IcedBg else HotBg,
                            shape = RoundedCornerShape(8.dp),
                        ) {
                            Text(
                                text = drink.temp.label.uppercase(),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isIced) IcedBlue else CremaAmber,
                            )
                        }
                        Text(
                            text = "${drink.servingLabel} · ${drink.prepMinutes} minutes",
                            fontSize = 13.sp,
                            color = Color(0xFF57534E),
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = drink.name,
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold,
                        color = EspressoBrown,
                    )
                    Text(
                        text = "\"${drink.nickname}\"",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Medium,
                        color = CremaAmber,
                    )
                }
            }

            // Ingredients Checklist
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = Color.White,
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "INGREDIENTS",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = CremaAmber,
                            letterSpacing = 1.sp,
                        )
                        if (checkedIngredients.isNotEmpty() || completedSteps.isNotEmpty()) {
                            TextButton(
                                onClick = {
                                    checkedIngredients.clear()
                                    completedSteps.clear()
                                },
                            ) {
                                Text("Reset checks", fontSize = 12.sp)
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    drink.ingredients.forEachIndexed { idx, ing ->
                        val checked = checkedIngredients.contains(idx)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable {
                                    if (checked) checkedIngredients.remove(idx) else checkedIngredients.add(idx)
                                }
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Checkbox(
                                checked = checked,
                                onCheckedChange = {
                                    if (checked) checkedIngredients.remove(idx) else checkedIngredients.add(idx)
                                },
                            )
                            Text(
                                text = ing,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Medium,
                                color = if (checked) Color(0xFFA8A29E) else Color(0xFF1C1917),
                                textDecoration = if (checked) TextDecoration.LineThrough else TextDecoration.None,
                            )
                        }
                    }
                }
            }

            // Directions
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = Color.White,
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text(
                        text = "PROCEDURE / DIRECTIONS",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = CremaAmber,
                        letterSpacing = 1.sp,
                    )
                    drink.directions.forEachIndexed { idx, step ->
                        val done = completedSteps.contains(idx)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (done) Color(0xFFF5F5F4) else CreamSurface)
                                .clickable {
                                    if (done) completedSteps.remove(idx) else completedSteps.add(idx)
                                }
                                .padding(12.dp),
                            verticalAlignment = Alignment.Top,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(if (done) Color(0xFF10B981) else EspressoBrown),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = if (done) "✓" else "${idx + 1}",
                                    color = Color.White,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = step,
                                fontSize = 16.sp,
                                lineHeight = 22.sp,
                                color = if (done) Color(0xFF78716C) else Color(0xFF1C1917),
                                textDecoration = if (done) TextDecoration.LineThrough else TextDecoration.None,
                            )
                        }
                    }
                }
            }

            // Barista Notes
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.5.dp, Color(0xFFF59E0B), RoundedCornerShape(18.dp)),
                shape = RoundedCornerShape(18.dp),
                color = HotBg,
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "BARISTA NOTES",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = CremaAmber,
                        letterSpacing = 1.sp,
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = drink.notes,
                        fontSize = 15.sp,
                        lineHeight = 21.sp,
                        color = EspressoBrown,
                        fontWeight = FontWeight.Medium,
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
