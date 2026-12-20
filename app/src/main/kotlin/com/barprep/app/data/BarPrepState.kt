package com.barprep.app.data

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import kotlinx.coroutines.delay
import org.json.JSONArray
import org.json.JSONObject

class BarPrepState(context: Context) {
    private val appContext = context.applicationContext
    private val prefs = appContext.getSharedPreferences("barprep_offline_v2", Context.MODE_PRIVATE)

    var darkOliveTheme by mutableStateOf(prefs.getBoolean("dark_olive_theme", true))
        private set

    var fastMode by mutableStateOf(prefs.getBoolean("fast_mode", true))
        private set

    var nowMillis by mutableLongStateOf(System.currentTimeMillis())
        private set

    val books = mutableStateListOf<VenueBook>()
    val recipes = mutableStateListOf<RecipeSpec>()
    val prepBatches = mutableStateListOf<PrepBatch>()
    val dialIns = mutableStateListOf<DialInEntry>()
    val activeTimers = mutableStateListOf<ActiveTimer>()
    val favoriteRecipeIds = mutableStateListOf<String>()
    val eightySixedIngredients = mutableStateListOf<String>()

    init {
        books.addAll(loadBooks())
        recipes.addAll(loadRecipes())
        prepBatches.addAll(loadBatches())
        dialIns.addAll(loadDialIns())
        favoriteRecipeIds.addAll(loadFavoriteRecipeIds())
        eightySixedIngredients.addAll(loadEightySixed())
    }

    fun toggleTheme() {
        darkOliveTheme = !darkOliveTheme
        prefs.edit().putBoolean("dark_olive_theme", darkOliveTheme).apply()
    }

    fun toggleFastMode() {
        fastMode = !fastMode
        prefs.edit().putBoolean("fast_mode", fastMode).apply()
    }

    fun isRecipeFavorite(recipeId: String): Boolean = favoriteRecipeIds.contains(recipeId)

    fun toggleRecipeFavorite(recipeId: String) {
        if (favoriteRecipeIds.contains(recipeId)) {
            favoriteRecipeIds.remove(recipeId)
        } else {
            favoriteRecipeIds.add(0, recipeId)
        }
        prefs.edit().putStringSet("favorite_recipe_ids", favoriteRecipeIds.toSet()).apply()
    }

    fun isIngredientEightySixed(name: String): Boolean =
        eightySixedIngredients.any { it.equals(name.trim(), ignoreCase = true) }

    fun toggleIngredientEightySix(name: String) {
        val clean = name.trim()
        if (clean.isEmpty()) return
        val existingIdx = eightySixedIngredients.indexOfFirst { it.equals(clean, ignoreCase = true) }
        if (existingIdx >= 0) {
            eightySixedIngredients.removeAt(existingIdx)
        } else {
            eightySixedIngredients.add(0, clean)
        }
        prefs.edit().putStringSet("eighty_sixed_set", eightySixedIngredients.toSet()).apply()
    }

    fun recipeEightySixedItems(recipe: RecipeSpec): List<String> =
        recipe.ingredients.map { it.name }.filter { isIngredientEightySixed(it) }

    fun allKnownIngredients(): List<String> =
        recipes.flatMap { r -> r.ingredients.map { it.name } }.distinct().sorted()

    private fun loadEightySixed(): List<String> =
        prefs.getStringSet("eighty_sixed_set", emptySet())?.toList()?.sorted() ?: emptyList()

    fun tickTimers() {
        nowMillis = System.currentTimeMillis()
        for (i in activeTimers.indices) {
            val t = activeTimers[i]
            if (t.isRunning && t.remainingSeconds > 0) {
                val next = t.remainingSeconds - 1
                activeTimers[i] = t.copy(remainingSeconds = next, isRunning = next > 0)
                if (next == 0) {
                    TimerAlertHelper.notifyTimerDone(appContext, t.label)
                }
            }
        }
    }

    fun startOrToggleTimer(id: String, label: String, totalSeconds: Int, recipeId: String? = null) {
        val idx = activeTimers.indexOfFirst { it.id == id }
        if (idx >= 0) {
            val cur = activeTimers[idx]
            val nextRemaining = if (cur.remainingSeconds <= 0) cur.totalSeconds else cur.remainingSeconds
            activeTimers[idx] = cur.copy(
                remainingSeconds = nextRemaining,
                isRunning = !cur.isRunning,
            )
        } else {
            activeTimers.add(
                0,
                ActiveTimer(
                    id = id,
                    label = label,
                    recipeId = recipeId,
                    totalSeconds = totalSeconds,
                    remainingSeconds = totalSeconds,
                    isRunning = true,
                ),
            )
        }
    }

    fun resetTimer(id: String) {
        val idx = activeTimers.indexOfFirst { it.id == id }
        if (idx >= 0) {
            val cur = activeTimers[idx]
            activeTimers[idx] = cur.copy(remainingSeconds = cur.totalSeconds, isRunning = false)
        }
    }

    fun dismissTimer(id: String) {
        activeTimers.removeAll { it.id == id }
    }

    fun saveRecipe(recipe: RecipeSpec) {
        val idx = recipes.indexOfFirst { it.id == recipe.id }
        if (idx >= 0) {
            recipes[idx] = recipe
        } else {
            recipes.add(0, recipe)
        }
        saveRecipes()
    }

    fun deleteRecipe(recipeId: String) {
        recipes.removeAll { it.id == recipeId }
        saveRecipes()
    }

    fun updateBookCover(
        bookId: String,
        title: String? = null,
        coverColorHex: Long,
        textColorHex: Long,
        material: BookMaterial,
        typography: BookTypography,
        emblem: BookEmblem,
        customLogoUri: String? = null,
    ) {
        val idx = books.indexOfFirst { it.id == bookId }
        if (idx >= 0) {
            books[idx] = books[idx].copy(
                title = title?.trim()?.takeIf { it.isNotEmpty() } ?: books[idx].title,
                coverColorHex = coverColorHex,
                textColorHex = textColorHex,
                material = material,
                typography = typography,
                emblem = emblem,
                customLogoUri = customLogoUri,
            )
            saveBooks()
        }
    }

    fun addBook(title: String, isCoffeeVenue: Boolean, coverHex: Long, textHex: Long) {
        val id = "book-${System.currentTimeMillis()}"
        books.add(
            VenueBook(
                id = id,
                title = title.uppercase(),
                subtitle = "0 Recipes",
                categoryTag = "My Bars",
                isFavorite = false,
                isCoffeeVenue = isCoffeeVenue,
                coverColorHex = coverHex,
                textColorHex = textHex,
                material = BookMaterial.LINEN,
                typography = BookTypography.SERIF,
                emblem = if (isCoffeeVenue) BookEmblem.BARPREP_CUP else BookEmblem.COCKTAIL_SHAKER,
                prepCount = 0,
            ),
        )
        saveBooks()
    }

    fun toggleBookFavorite(bookId: String) {
        val idx = books.indexOfFirst { it.id == bookId }
        if (idx >= 0) {
            books[idx] = books[idx].copy(isFavorite = !books[idx].isFavorite)
            saveBooks()
        }
    }

    fun completePrepBatch(recipe: RecipeSpec, volumeLabel: String) {
        val now = System.currentTimeMillis()
        val shelfHours = recipe.shelfLifeHours ?: 72
        val venueName = books.firstOrNull { it.id == recipe.venueId }?.title ?: "BarPrep"
        val batch = PrepBatch(
            id = "batch-$now",
            recipeId = recipe.id,
            name = recipe.name,
            venueId = recipe.venueId,
            venueName = venueName,
            containerLabel = volumeLabel,
            madeAtMillis = now,
            expiresAtMillis = now + (shelfHours.toLong() * 3600L * 1000L),
        )
        prepBatches.add(0, batch)
        saveBatches()
    }

    fun discardBatch(batchId: String): PrepBatch? {
        val idx = prepBatches.indexOfFirst { it.id == batchId }
        if (idx < 0) return null
        val prev = prepBatches[idx]
        prepBatches[idx] = prev.copy(isDiscarded = true)
        saveBatches()
        return prev
    }

    fun restoreBatch(batch: PrepBatch) {
        val idx = prepBatches.indexOfFirst { it.id == batch.id }
        if (idx >= 0) {
            prepBatches[idx] = batch
            saveBatches()
        }
    }

    fun logDialInShot(entry: DialInEntry) {
        if (entry.isLockedIn) {
            for (i in dialIns.indices) {
                if (dialIns[i].venueId == entry.venueId && dialIns[i].isLockedIn) {
                    dialIns[i] = dialIns[i].copy(isLockedIn = false)
                }
            }
        }
        dialIns.add(0, entry)
        saveDialIns()
    }

    fun toggleDialInLock(entryId: String) {
        val target = dialIns.firstOrNull { it.id == entryId } ?: return
        val newState = !target.isLockedIn
        for (i in dialIns.indices) {
            val item = dialIns[i]
            if (item.id == entryId) {
                dialIns[i] = item.copy(isLockedIn = newState)
            } else if (newState && item.venueId == target.venueId && item.isLockedIn) {
                dialIns[i] = item.copy(isLockedIn = false)
            }
        }
        saveDialIns()
    }

    fun latestLockedDialIn(venueId: String): DialInEntry? =
        dialIns.firstOrNull { it.venueId == venueId && it.isLockedIn }
            ?: dialIns.firstOrNull { it.venueId == venueId }

    fun venueHasExpiringOrExpired(venueId: String): PrepStatus? {
        val statuses = prepBatches.filter { it.venueId == venueId && !it.isDiscarded }.map { it.status(nowMillis) }
        return when {
            statuses.contains(PrepStatus.EXPIRED) -> PrepStatus.EXPIRED
            statuses.contains(PrepStatus.EXPIRING_SOON) -> PrepStatus.EXPIRING_SOON
            else -> null
        }
    }

    fun exportBackupJson(): String {
        return JSONObject().apply {
            put("recipes", serializeRecipes(recipes))
        }.toString(2)
    }

    fun importBackupJson(raw: String): Boolean {
        return runCatching {
            val obj = JSONObject(raw)
            val arr = obj.getJSONArray("recipes")
            val parsed = parseRecipes(arr)
            if (parsed.isNotEmpty()) {
                recipes.clear()
                recipes.addAll(parsed)
                saveRecipes()
                true
            } else {
                false
            }
        }.getOrDefault(false)
    }

    private fun loadFavoriteRecipeIds(): List<String> {
        val saved = prefs.getStringSet("favorite_recipe_ids", null)
        return saved?.toList() ?: listOf(
            "iced-spanish-latte",
            "iced-americano",
            "iced-cafe-latte",
            "matcha-espresso-tonic",
        )
    }

    private fun serializeRecipes(list: List<RecipeSpec>): JSONArray {
        val arr = JSONArray()
        list.forEach { r ->
            arr.put(
                JSONObject().apply {
                    put("id", r.id)
                    put("venueId", r.venueId)
                    put("name", r.name)
                    put("nickname", r.nickname)
                    put("temp", r.temp)
                    put("isSignature", r.isSignature)
                    put("durationLabel", r.durationLabel)
                    put("durationSeconds", r.durationSeconds)
                    put("glassware", r.glassware)
                    put("iceType", r.iceType)
                    put("garnish", r.garnish)
                    if (r.baseYieldMl != null) put("baseYieldMl", r.baseYieldMl)
                    put("defaultDilutionPct", r.defaultDilutionPct)
                    if (r.shelfLifeHours != null) put("shelfLifeHours", r.shelfLifeHours)
                    put("notes", r.notes)
                    if (r.counterpartId != null) put("counterpartId", r.counterpartId)
                    put(
                        "ingredients",
                        JSONArray().apply {
                            r.ingredients.forEach { ing ->
                                put(
                                    JSONObject().apply {
                                        put("name", ing.name)
                                        if (ing.quantity != null) put("quantity", ing.quantity)
                                        put("unit", ing.unit)
                                        if (ing.secondaryLabel != null) put("secondaryLabel", ing.secondaryLabel)
                                        put("isScalable", ing.isScalable)
                                    },
                                )
                            }
                        },
                    )
                    put(
                        "steps",
                        JSONArray().apply {
                            r.steps.forEach { st ->
                                put(
                                    JSONObject().apply {
                                        put("number", st.number)
                                        put("title", st.title)
                                        put("description", st.description)
                                        if (st.timerSeconds != null) put("timerSeconds", st.timerSeconds)
                                    },
                                )
                            }
                        },
                    )
                },
            )
        }
        return arr
    }

    private fun parseRecipes(arr: JSONArray): List<RecipeSpec> =
        (0 until arr.length()).map { i ->
            val o = arr.getJSONObject(i)
            val ingArr = o.getJSONArray("ingredients")
            val ings = (0 until ingArr.length()).map { j ->
                val io = ingArr.getJSONObject(j)
                IngredientSpec(
                    name = io.getString("name"),
                    quantity = if (io.has("quantity")) io.getDouble("quantity") else null,
                    unit = io.getString("unit"),
                    secondaryLabel = if (io.has("secondaryLabel")) io.getString("secondaryLabel") else null,
                    isScalable = io.optBoolean("isScalable", true),
                )
            }
            val stArr = o.getJSONArray("steps")
            val steps = (0 until stArr.length()).map { j ->
                val so = stArr.getJSONObject(j)
                RecipeStepSpec(
                    number = so.getInt("number"),
                    title = so.getString("title"),
                    description = so.getString("description"),
                    timerSeconds = if (so.has("timerSeconds")) so.getInt("timerSeconds") else null,
                )
            }
            RecipeSpec(
                id = o.getString("id"),
                venueId = o.getString("venueId"),
                name = o.getString("name"),
                nickname = o.optString("nickname", ""),
                temp = o.optString("temp", "Iced"),
                isSignature = o.optBoolean("isSignature", false),
                durationLabel = o.optString("durationLabel", "02:00 min"),
                durationSeconds = o.optInt("durationSeconds", 120),
                glassware = o.optString("glassware", "16oz Clear Cup"),
                iceType = o.optString("iceType", "Full Ice"),
                garnish = o.optString("garnish", "None"),
                baseYieldMl = if (o.has("baseYieldMl")) o.getDouble("baseYieldMl") else null,
                defaultDilutionPct = o.optInt("defaultDilutionPct", 0),
                shelfLifeHours = if (o.has("shelfLifeHours")) o.getInt("shelfLifeHours") else null,
                ingredients = ings,
                steps = steps,
                notes = o.optString("notes", ""),
                counterpartId = if (o.has("counterpartId")) o.getString("counterpartId") else null,
            )
        }

    private fun saveRecipes() {
        prefs.edit().putString("recipes_json", serializeRecipes(recipes).toString()).apply()
    }

    private fun loadRecipes(): List<RecipeSpec> {
        val raw = prefs.getString("recipes_json", null) ?: return BarPrepSeedData.initialRecipes
        return runCatching { parseRecipes(JSONArray(raw)) }.getOrElse { BarPrepSeedData.initialRecipes }
    }

    private fun saveBooks() {
        val arr = JSONArray()
        books.forEach { b ->
            arr.put(
                JSONObject().apply {
                    put("id", b.id)
                    put("title", b.title)
                    put("subtitle", b.subtitle)
                    put("categoryTag", b.categoryTag)
                    put("isFavorite", b.isFavorite)
                    put("isCoffeeVenue", b.isCoffeeVenue)
                    put("coverColorHex", b.coverColorHex)
                    put("textColorHex", b.textColorHex)
                    put("material", b.material.name)
                    put("typography", b.typography.name)
                    put("emblem", b.emblem.name)
                    put("prepCount", b.prepCount)
                    if (b.customLogoUri != null) put("customLogoUri", b.customLogoUri)
                },
            )
        }
        prefs.edit().putString("books_json", arr.toString()).apply()
    }

    private fun loadBooks(): List<VenueBook> {
        val raw = prefs.getString("books_json", null) ?: return BarPrepSeedData.initialBooks
        return runCatching {
            val arr = JSONArray(raw)
            (0 until arr.length()).map { i ->
                val o = arr.getJSONObject(i)
                VenueBook(
                    id = o.getString("id"),
                    title = o.getString("title"),
                    subtitle = o.getString("subtitle"),
                    categoryTag = o.getString("categoryTag"),
                    isFavorite = o.getBoolean("isFavorite"),
                    isCoffeeVenue = o.getBoolean("isCoffeeVenue"),
                    coverColorHex = o.getLong("coverColorHex"),
                    textColorHex = o.getLong("textColorHex"),
                    material = BookMaterial.valueOf(o.getString("material")),
                    typography = BookTypography.valueOf(o.getString("typography")),
                    emblem = BookEmblem.valueOf(o.getString("emblem")),
                    prepCount = o.getInt("prepCount"),
                    customLogoUri = if (o.has("customLogoUri")) o.getString("customLogoUri") else null,
                )
            }
        }.getOrElse { BarPrepSeedData.initialBooks }
    }

    private fun saveBatches() {
        val arr = JSONArray()
        prepBatches.forEach { b ->
            arr.put(
                JSONObject().apply {
                    put("id", b.id)
                    put("recipeId", b.recipeId ?: "")
                    put("name", b.name)
                    put("venueId", b.venueId)
                    put("venueName", b.venueName)
                    put("containerLabel", b.containerLabel)
                    put("madeAtMillis", b.madeAtMillis)
                    put("expiresAtMillis", b.expiresAtMillis)
                    put("isDiscarded", b.isDiscarded)
                },
            )
        }
        prefs.edit().putString("batches_json", arr.toString()).apply()
    }

    private fun loadBatches(): List<PrepBatch> {
        val raw = prefs.getString("batches_json", null)
            ?: return BarPrepSeedData.initialPrepBatches(System.currentTimeMillis())
        return runCatching {
            val arr = JSONArray(raw)
            (0 until arr.length()).map { i ->
                val o = arr.getJSONObject(i)
                PrepBatch(
                    id = o.getString("id"),
                    recipeId = o.getString("recipeId").ifEmpty { null },
                    name = o.getString("name"),
                    venueId = o.getString("venueId"),
                    venueName = o.getString("venueName"),
                    containerLabel = o.getString("containerLabel"),
                    madeAtMillis = o.getLong("madeAtMillis"),
                    expiresAtMillis = o.getLong("expiresAtMillis"),
                    isDiscarded = o.getBoolean("isDiscarded"),
                )
            }
        }.getOrElse { BarPrepSeedData.initialPrepBatches(System.currentTimeMillis()) }
    }

    private fun saveDialIns() {
        val arr = JSONArray()
        dialIns.forEach { d ->
            arr.put(
                JSONObject().apply {
                    put("id", d.id)
                    put("venueId", d.venueId)
                    put("beanName", d.beanName)
                    put("roastDaysOff", d.roastDaysOff)
                    put("grinderSetting", d.grinderSetting)
                    put("doseGrams", d.doseGrams)
                    put("yieldGrams", d.yieldGrams)
                    put("timeSeconds", d.timeSeconds)
                    put("waterTempC", d.waterTempC)
                    put("tastingTags", JSONArray(d.tastingTags))
                    put("notes", d.notes)
                    put("isLockedIn", d.isLockedIn)
                    put("author", d.author)
                    put("timestampLabel", d.timestampLabel)
                },
            )
        }
        prefs.edit().putString("dialins_json", arr.toString()).apply()
    }

    private fun loadDialIns(): List<DialInEntry> {
        val raw = prefs.getString("dialins_json", null) ?: return BarPrepSeedData.initialDialIns
        return runCatching {
            val arr = JSONArray(raw)
            (0 until arr.length()).map { i ->
                val o = arr.getJSONObject(i)
                val tagsArr = o.getJSONArray("tastingTags")
                val tags = (0 until tagsArr.length()).map { tagsArr.getString(it) }
                DialInEntry(
                    id = o.getString("id"),
                    venueId = o.getString("venueId"),
                    beanName = o.getString("beanName"),
                    roastDaysOff = o.getInt("roastDaysOff"),
                    grinderSetting = o.getDouble("grinderSetting"),
                    doseGrams = o.getDouble("doseGrams"),
                    yieldGrams = o.getDouble("yieldGrams"),
                    timeSeconds = o.getInt("timeSeconds"),
                    waterTempC = o.optInt("waterTempC", 93),
                    tastingTags = tags,
                    notes = o.getString("notes"),
                    isLockedIn = o.getBoolean("isLockedIn"),
                    author = o.getString("author"),
                    timestampLabel = o.getString("timestampLabel"),
                )
            }
        }.getOrElse { BarPrepSeedData.initialDialIns }
    }
}

@Composable
fun rememberBarPrepState(context: Context): BarPrepState {
    val state = remember { BarPrepState(context) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(1000L)
            state.tickTimers()
        }
    }
    return state
}

fun formatSeconds(seconds: Int): String {
    val safe = seconds.coerceAtLeast(0)
    val m = safe / 60
    val s = safe % 60
    return String.format(java.util.Locale.US, "%02d:%02d", m, s)
}
