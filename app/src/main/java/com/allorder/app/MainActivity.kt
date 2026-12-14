package com.allorder.app

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.compose.AsyncImagePainter
import coil.request.ImageRequest

private val BgDark = Color(0xFF0D0E15)
private val CardDark = Color(0xFF161824)
private val ElevatedDark = Color(0xFF222536)
private val BorderSubtle = Color(0xFF2B2F45)
private val TextMuted = Color(0xFF9AA0B8)
private val AccentPurple = Color(0xFF9D8CFF)
private val DoneGreen = Color(0xFF38C172)

/**
 * Real poster/cover artwork resolved live via Wikipedia (with Wikimedia-compliant User-Agent).
 * Shows a refined gradient placeholder while loading or if offline.
 */
@Composable
fun CoverImage(
    entry: Entry,
    accent: Color,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop
) {
    val ctx = LocalContext.current
    var url by remember(entry.id) {
        mutableStateOf(entry.coverUrl.ifBlank { CoverResolver.cached(ctx, entry.id) })
    }
    var imageLoaded by remember(entry.id) { mutableStateOf(false) }

    LaunchedEffect(entry.id) {
        if (url.isNullOrBlank()) {
            val resolved = CoverResolver.resolve(ctx, entry)
            if (!resolved.isNullOrBlank()) url = resolved
        }
    }

    Box(
        modifier.background(
            Brush.verticalGradient(
                listOf(accent.copy(alpha = 0.35f), CardDark)
            )
        ),
        contentAlignment = Alignment.Center
    ) {
        if (!imageLoaded) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(6.dp)
            ) {
                Text(entry.type.emoji, fontSize = 22.sp)
                Spacer(Modifier.height(2.dp))
                Text(
                    entry.title.take(1).uppercase(),
                    fontSize = 22.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = accent.copy(alpha = 0.9f)
                )
            }
        }
        if (!url.isNullOrBlank()) {
            AsyncImage(
                model = ImageRequest.Builder(ctx)
                    .data(url)
                    .addHeader("User-Agent", CoverResolver.USER_AGENT)
                    .crossfade(true)
                    .build(),
                contentDescription = entry.title,
                contentScale = contentScale,
                onState = { state ->
                    imageLoaded = state is AsyncImagePainter.State.Success
                },
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

// ---------- persistence ----------
class ProgressStore(context: Context) {
    private val prefs = context.getSharedPreferences("allorder_progress", Context.MODE_PRIVATE)
    fun load(): MutableState<Set<String>> =
        mutableStateOf(prefs.getStringSet("done", emptySet())?.toSet() ?: emptySet())
    fun save(ids: Set<String>) {
        prefs.edit().putStringSet("done", ids).apply()
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        setContent {
            MaterialTheme(
                colorScheme = darkColorScheme(
                    primary = AccentPurple,
                    background = BgDark,
                    surface = CardDark,
                    surfaceVariant = ElevatedDark,
                    onBackground = Color.White,
                    onSurface = Color.White,
                    onSurfaceVariant = TextMuted
                )
            ) {
                AllOrderApp()
            }
        }
    }
}

sealed interface Screen {
    data object Home : Screen
    data class Detail(val franchiseId: String) : Screen
    data object Search : Screen
    data object Progress : Screen
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AllOrderApp() {
    val ctx = LocalContext.current
    val store = remember { ProgressStore(ctx) }
    var doneIds by remember { store.load() }
    var screen by remember { mutableStateOf<Screen>(Screen.Home) }
    var orderMode by remember { mutableStateOf(OrderMode.RELEASE) }

    fun toggleDone(id: String) {
        doneIds = if (id in doneIds) doneIds - id else doneIds + id
        store.save(doneIds)
    }

    BackHandler(enabled = screen !is Screen.Home) {
        screen = Screen.Home
    }

    Scaffold(
        containerColor = BgDark,
        topBar = {
            TopAppBar(
                title = {
                    val title = when (val s = screen) {
                        Screen.Home -> "AllOrder"
                        is Screen.Detail -> FranchiseData.byId(s.franchiseId)?.name ?: "AllOrder"
                        Screen.Search -> "Search"
                        Screen.Progress -> "My Progress"
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (screen is Screen.Home) {
                            Box(
                                Modifier
                                    .size(30.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(
                                        Brush.linearGradient(
                                            listOf(AccentPurple, Color(0xFF5C4CE0))
                                        )
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("A", fontWeight = FontWeight.ExtraBold, fontSize = 16.sp, color = Color.White)
                            }
                            Spacer(Modifier.width(10.dp))
                        }
                        Text(
                            title,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                },
                navigationIcon = {
                    if (screen !is Screen.Home) {
                        IconButton(onClick = { screen = Screen.Home }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        }
                    }
                },
                actions = {
                    if (screen is Screen.Home) {
                        IconButton(onClick = { screen = Screen.Search }) {
                            Icon(Icons.Filled.Search, contentDescription = "Search")
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = BgDark,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White,
                    actionIconContentColor = Color.White
                )
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = CardDark,
                tonalElevation = 0.dp
            ) {
                NavigationBarItem(
                    selected = screen is Screen.Home || screen is Screen.Detail,
                    onClick = { screen = Screen.Home },
                    icon = { Icon(Icons.Filled.Home, contentDescription = "Home") },
                    label = { Text("Franchises") },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = AccentPurple,
                        selectedTextColor = AccentPurple,
                        indicatorColor = AccentPurple.copy(alpha = 0.16f),
                        unselectedIconColor = TextMuted,
                        unselectedTextColor = TextMuted
                    )
                )
                NavigationBarItem(
                    selected = screen is Screen.Search,
                    onClick = { screen = Screen.Search },
                    icon = { Icon(Icons.Filled.Search, contentDescription = "Search") },
                    label = { Text("Search") },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = AccentPurple,
                        selectedTextColor = AccentPurple,
                        indicatorColor = AccentPurple.copy(alpha = 0.16f),
                        unselectedIconColor = TextMuted,
                        unselectedTextColor = TextMuted
                    )
                )
                NavigationBarItem(
                    selected = screen is Screen.Progress,
                    onClick = { screen = Screen.Progress },
                    icon = { Icon(Icons.Filled.CheckCircle, contentDescription = "Progress") },
                    label = { Text("Progress") },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = AccentPurple,
                        selectedTextColor = AccentPurple,
                        indicatorColor = AccentPurple.copy(alpha = 0.16f),
                        unselectedIconColor = TextMuted,
                        unselectedTextColor = TextMuted
                    )
                )
            }
        }
    ) { padding ->
        Box(Modifier.padding(padding).fillMaxSize()) {
            when (val s = screen) {
                Screen.Home -> HomeScreen(
                    onOpen = { screen = Screen.Detail(it) },
                    doneIds = doneIds
                )
                is Screen.Detail -> {
                    val f = FranchiseData.byId(s.franchiseId)
                    if (f != null) FranchiseDetail(
                        franchise = f,
                        mode = orderMode,
                        onModeChange = { orderMode = it },
                        doneIds = doneIds,
                        onToggle = { toggleDone(it) }
                    )
                }
                Screen.Search -> SearchScreen(
                    doneIds = doneIds,
                    onToggle = { toggleDone(it) },
                    onOpenFranchise = { screen = Screen.Detail(it) }
                )
                Screen.Progress -> ProgressScreen(
                    doneIds = doneIds,
                    onOpenFranchise = { screen = Screen.Detail(it) }
                )
            }
        }
    }
}

// ---------- HOME ----------
@Composable
fun HomeScreen(onOpen: (String) -> Unit, doneIds: Set<String>) {
    var selectedCategory by remember { mutableStateOf<FranchiseCategory?>(null) }

    val filteredFranchises = remember(selectedCategory) {
        if (selectedCategory == null) FranchiseData.franchises
        else FranchiseData.franchises.filter { it.category == selectedCategory }
    }
    val inProgress = remember(doneIds) {
        FranchiseData.franchises.filter { f ->
            val count = f.entries.count { it.id in doneIds }
            count in 1 until f.entries.size
        }
    }
    val totalTitles = remember { FranchiseData.franchises.sumOf { it.entries.size } }
    val pct = if (totalTitles == 0) 0f else doneIds.size.toFloat() / totalTitles

    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        // Header + overall progress card
        item(span = { GridItemSpan(2) }) {
            Column {
                Text(
                    "Watch & Read in Order",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.ExtraBold
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    "${FranchiseData.franchises.size} franchises • $totalTitles movies, books, comics & shows",
                    color = TextMuted,
                    style = MaterialTheme.typography.bodySmall
                )
                Spacer(Modifier.height(12.dp))
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = CardDark,
                    border = BorderStroke(1.dp, BorderSubtle)
                ) {
                    Column(Modifier.padding(12.dp)) {
                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "Overall Progress",
                                style = MaterialTheme.typography.labelMedium,
                                color = TextMuted
                            )
                            Text(
                                "${doneIds.size} / $totalTitles  (${(pct * 100).toInt()}%)",
                                style = MaterialTheme.typography.labelMedium,
                                color = AccentPurple,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        LinearProgressIndicator(
                            progress = { pct },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp)),
                            color = AccentPurple,
                            trackColor = ElevatedDark
                        )
                    }
                }
            }
        }

        // Continue strip (only if user has started something)
        if (inProgress.isNotEmpty()) {
            item(span = { GridItemSpan(2) }) {
                Column {
                    Text(
                        "Continue",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(8.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(inProgress, key = { "cont_${it.id}" }) { f ->
                            val doneCount = f.entries.count { it.id in doneIds }
                            val nextUp = f.entries.firstOrNull { it.id !in doneIds }
                            Surface(
                                modifier = Modifier
                                    .width(240.dp)
                                    .clickable { onOpen(f.id) },
                                shape = RoundedCornerShape(14.dp),
                                color = CardDark,
                                border = BorderStroke(1.dp, Color(f.colorHex).copy(alpha = 0.45f))
                            ) {
                                Row(Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                                    if (nextUp != null) {
                                        CoverImage(
                                            entry = nextUp,
                                            accent = Color(f.colorHex),
                                            modifier = Modifier
                                                .width(44.dp)
                                                .height(66.dp)
                                                .clip(RoundedCornerShape(8.dp))
                                        )
                                        Spacer(Modifier.width(10.dp))
                                    }
                                    Column(Modifier.weight(1f)) {
                                        Text(
                                            f.name,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        if (nextUp != null) {
                                            Text(
                                                "Next: ${nextUp.title}",
                                                color = TextMuted,
                                                fontSize = 11.sp,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        Spacer(Modifier.height(6.dp))
                                        LinearProgressIndicator(
                                            progress = { doneCount.toFloat() / f.entries.size },
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(5.dp)
                                                .clip(RoundedCornerShape(3.dp)),
                                            color = Color(f.colorHex),
                                            trackColor = ElevatedDark
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Category filter chips
        item(span = { GridItemSpan(2) }) {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = selectedCategory == null,
                        onClick = { selectedCategory = null },
                        label = { Text("All (${FranchiseData.franchises.size})") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = AccentPurple,
                            selectedLabelColor = Color.White,
                            containerColor = CardDark,
                            labelColor = TextMuted
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selectedCategory == null,
                            borderColor = BorderSubtle
                        )
                    )
                }
                items(FranchiseCategory.entries) { cat ->
                    val selected = selectedCategory == cat
                    FilterChip(
                        selected = selected,
                        onClick = { selectedCategory = if (selected) null else cat },
                        label = { Text("${cat.emoji} ${cat.label}") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = AccentPurple,
                            selectedLabelColor = Color.White,
                            containerColor = CardDark,
                            labelColor = TextMuted
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selected,
                            borderColor = BorderSubtle
                        )
                    )
                }
            }
        }

        // Poster-backed Franchise Grid
        items(filteredFranchises, key = { it.id }) { f ->
            FranchiseGridCard(
                franchise = f,
                doneCount = f.entries.count { it.id in doneIds },
                onClick = { onOpen(f.id) }
            )
        }

        item(span = { GridItemSpan(2) }) { Spacer(Modifier.height(16.dp)) }
    }
}

@Composable
private fun FranchiseGridCard(
    franchise: Franchise,
    doneCount: Int,
    onClick: () -> Unit
) {
    val accent = Color(franchise.colorHex)
    val progress = if (franchise.entries.isEmpty()) 0f else doneCount.toFloat() / franchise.entries.size
    val hero = franchise.heroEntry

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(255.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CardDark),
        border = BorderStroke(1.dp, BorderSubtle)
    ) {
        Box(Modifier.fillMaxSize()) {
            // Top poster artwork with smooth dark fade
            if (hero != null) {
                CoverImage(
                    entry = hero,
                    accent = accent,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(165.dp)
                )
            }
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(168.dp)
                    .background(
                        Brush.verticalGradient(
                            colorStops = arrayOf(
                                0.0f to Color.Black.copy(alpha = 0.15f),
                                0.55f to CardDark.copy(alpha = 0.45f),
                                1.0f to CardDark
                            )
                        )
                    )
            )

            // Entry count pill top-right
            Surface(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(8.dp),
                shape = RoundedCornerShape(20.dp),
                color = Color.Black.copy(alpha = 0.65f)
            ) {
                Text(
                    "${franchise.entries.size} titles",
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White
                )
            }

            // Emoji badge top-left
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(8.dp)
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.65f))
                    .border(1.5.dp, accent, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(franchise.emoji, fontSize = 15.sp)
            }

            // Bottom details
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth()
                    .padding(12.dp)
            ) {
                Text(
                    franchise.name,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    lineHeight = 18.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    color = Color.White
                )
                Spacer(Modifier.height(3.dp))
                Text(
                    franchise.tagline,
                    color = TextMuted,
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(5.dp)
                        .clip(RoundedCornerShape(3.dp)),
                    color = if (doneCount == franchise.entries.size && franchise.entries.isNotEmpty()) DoneGreen else accent,
                    trackColor = ElevatedDark
                )
                Spacer(Modifier.height(4.dp))
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        "$doneCount/${franchise.entries.size} done",
                        color = TextMuted,
                        fontSize = 10.sp
                    )
                    if (doneCount == franchise.entries.size && franchise.entries.isNotEmpty()) {
                        Text("🏆 Complete", color = DoneGreen, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun ChipSmall(text: String, tint: Color = ElevatedDark, textColor: Color = Color(0xFFD5D9EA)) {
    Surface(shape = RoundedCornerShape(20.dp), color = tint) {
        Text(
            text,
            Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            fontSize = 11.sp,
            color = textColor,
            maxLines = 1
        )
    }
}

// ---------- FRANCHISE DETAIL ----------
@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun FranchiseDetail(
    franchise: Franchise,
    mode: OrderMode,
    onModeChange: (OrderMode) -> Unit,
    doneIds: Set<String>,
    onToggle: (String) -> Unit
) {
    val accent = Color(franchise.colorHex)
    var mediaFilter by remember(franchise.id) { mutableStateOf<MediaType?>(null) }
    var selectedEntry by remember { mutableStateOf<Pair<Int, Entry>?>(null) }

    val availableTypes = remember(franchise.id) {
        franchise.entries.map { it.type }.distinct()
    }

    val ordered = remember(franchise, mode, mediaFilter) {
        val base = when (mode) {
            OrderMode.RELEASE -> franchise.entries.sortedWith(compareBy<Entry>({ it.year }, { it.chronologicalSort }))
            OrderMode.CHRONOLOGICAL -> franchise.entries.sortedBy { it.chronologicalSort }
        }
        if (mediaFilter == null) base else base.filter { it.type == mediaFilter }
    }

    val doneCount = franchise.entries.count { it.id in doneIds }
    val pct = if (franchise.entries.isEmpty()) 0f else doneCount.toFloat() / franchise.entries.size

    LazyColumn(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        // Hero Header Card
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = CardDark,
                border = BorderStroke(1.dp, accent.copy(alpha = 0.4f))
            ) {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(
                                listOf(accent.copy(alpha = 0.18f), Color.Transparent)
                            )
                        )
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    franchise.heroEntry?.let { hero ->
                        CoverImage(
                            entry = hero,
                            accent = accent,
                            modifier = Modifier
                                .width(68.dp)
                                .height(102.dp)
                                .clip(RoundedCornerShape(10.dp))
                        )
                        Spacer(Modifier.width(14.dp))
                    }
                    Column(Modifier.weight(1f)) {
                        Text(
                            franchise.description,
                            color = Color(0xFFDDE1F2),
                            style = MaterialTheme.typography.bodySmall,
                            lineHeight = 18.sp
                        )
                        Spacer(Modifier.height(10.dp))
                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                "$doneCount of ${franchise.entries.size} completed",
                                color = accent,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                            Text(
                                "${(pct * 100).toInt()}%",
                                color = TextMuted,
                                fontSize = 12.sp
                            )
                        }
                        Spacer(Modifier.height(5.dp))
                        LinearProgressIndicator(
                            progress = { pct },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp)),
                            color = accent,
                            trackColor = ElevatedDark
                        )
                    }
                }
            }
        }

        // Release vs Chronological Segmented Toggle
        item {
            Row(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(CardDark)
                    .border(1.dp, BorderSubtle, RoundedCornerShape(14.dp))
                    .padding(4.dp)
            ) {
                OrderMode.entries.forEach { m ->
                    val selected = m == mode
                    Box(
                        Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (selected) accent else Color.Transparent)
                            .clickable { onModeChange(m) }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            m.label,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            color = if (selected) Color.White else TextMuted,
                            fontSize = 14.sp
                        )
                    }
                }
            }
        }

        // Timeline Tip
        if (franchise.tip.isNotEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = ElevatedDark.copy(alpha = 0.8f),
                    border = BorderStroke(1.dp, BorderSubtle)
                ) {
                    Text(
                        "💡 ${franchise.tip}",
                        Modifier.padding(12.dp),
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFD5D9EA),
                        lineHeight = 18.sp
                    )
                }
            }
        }

        // In-franchise Media Type Filter (only if franchise mixes 2+ types)
        if (availableTypes.size > 1) {
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = mediaFilter == null,
                            onClick = { mediaFilter = null },
                            label = { Text("All (${franchise.entries.size})") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = accent,
                                selectedLabelColor = Color.White,
                                containerColor = CardDark,
                                labelColor = TextMuted
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = mediaFilter == null,
                                borderColor = BorderSubtle
                            )
                        )
                    }
                    items(availableTypes) { t ->
                        val count = franchise.entries.count { it.type == t }
                        val sel = mediaFilter == t
                        FilterChip(
                            selected = sel,
                            onClick = { mediaFilter = if (sel) null else t },
                            label = { Text("${t.emoji} ${t.label} ($count)") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = accent,
                                selectedLabelColor = Color.White,
                                containerColor = CardDark,
                                labelColor = TextMuted
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = sel,
                                borderColor = BorderSubtle
                            )
                        )
                    }
                }
            }
        }

        // Timeline Entries
        itemsIndexed(ordered, key = { _, e -> e.id }) { index, entry ->
            val isDone = entry.id in doneIds
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { selectedEntry = (index + 1) to entry },
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (isDone) CardDark.copy(alpha = 0.7f) else CardDark
                ),
                border = BorderStroke(
                    1.dp,
                    if (isDone) DoneGreen.copy(alpha = 0.35f) else BorderSubtle
                )
            ) {
                Row(
                    Modifier.padding(12.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    // 2:3 real poster with order badge
                    Box(
                        Modifier
                            .width(76.dp)
                            .height(114.dp)
                            .clip(RoundedCornerShape(10.dp))
                    ) {
                        CoverImage(entry, accent, Modifier.fillMaxSize())
                        Box(
                            Modifier
                                .align(Alignment.TopStart)
                                .padding(5.dp)
                                .clip(CircleShape)
                                .background(if (isDone) DoneGreen else accent),
                            contentAlignment = Alignment.Center
                        ) {
                            if (isDone) {
                                Icon(
                                    Icons.Filled.Check,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp).padding(3.dp)
                                )
                            } else {
                                Text(
                                    "${index + 1}",
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 11.sp,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                )
                            }
                        }
                    }

                    Spacer(Modifier.width(12.dp))

                    Column(Modifier.weight(1f)) {
                        Text(
                            entry.title,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            textDecoration = if (isDone) TextDecoration.LineThrough else TextDecoration.None,
                            color = if (isDone) TextMuted else Color.White,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (entry.synopsis.isNotEmpty()) {
                            Spacer(Modifier.height(3.dp))
                            Text(
                                entry.synopsis,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextMuted,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            ChipSmall("${entry.type.emoji} ${entry.type.label}")
                            ChipSmall("${entry.year}")
                            if (entry.runtimeNote.isNotEmpty()) ChipSmall(entry.runtimeNote)
                            if (entry.phase.isNotEmpty()) ChipSmall(entry.phase, accent.copy(alpha = 0.22f), Color.White)
                        }
                    }

                    Checkbox(
                        checked = isDone,
                        onCheckedChange = { onToggle(entry.id) },
                        colors = CheckboxDefaults.colors(
                            checkedColor = DoneGreen,
                            uncheckedColor = TextMuted
                        )
                    )
                }
            }
        }

        item { Spacer(Modifier.height(24.dp)) }
    }

    // Entry Detail Bottom Sheet
    selectedEntry?.let { (orderNum, entry) ->
        val isDone = entry.id in doneIds
        ModalBottomSheet(
            onDismissRequest = { selectedEntry = null },
            containerColor = CardDark,
            contentColor = Color.White
        ) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp)
            ) {
                Row(verticalAlignment = Alignment.Top) {
                    CoverImage(
                        entry = entry,
                        accent = accent,
                        modifier = Modifier
                            .width(110.dp)
                            .height(165.dp)
                            .clip(RoundedCornerShape(12.dp))
                    )
                    Spacer(Modifier.width(16.dp))
                    Column(Modifier.weight(1f)) {
                        ChipSmall("#$orderNum in ${mode.label}", accent.copy(alpha = 0.25f), Color.White)
                        Spacer(Modifier.height(8.dp))
                        Text(
                            entry.title,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Spacer(Modifier.height(6.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            ChipSmall("${entry.type.emoji} ${entry.type.label}")
                            ChipSmall("📅 ${entry.year}")
                            if (entry.runtimeNote.isNotEmpty()) ChipSmall("⏱ ${entry.runtimeNote}")
                            if (entry.phase.isNotEmpty()) ChipSmall(entry.phase)
                        }
                    }
                }
                if (entry.synopsis.isNotEmpty()) {
                    Spacer(Modifier.height(16.dp))
                    Text(
                        entry.synopsis,
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFFDDE1F2),
                        lineHeight = 22.sp
                    )
                }
                Spacer(Modifier.height(20.dp))
                Button(
                    onClick = { onToggle(entry.id) },
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isDone) DoneGreen else accent
                    )
                ) {
                    Icon(
                        if (isDone) Icons.Filled.CheckCircle else Icons.Filled.Check,
                        contentDescription = null
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        if (isDone) "Completed — Tap to Unmark" else "Mark as Completed",
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

// ---------- SEARCH ----------
@Composable
fun SearchScreen(
    doneIds: Set<String>,
    onToggle: (String) -> Unit,
    onOpenFranchise: (String) -> Unit
) {
    var query by remember { mutableStateOf("") }
    var typeFilter by remember { mutableStateOf<MediaType?>(null) }

    val results = remember(query, typeFilter) {
        FranchiseData.allEntries().filter { (f, e) ->
            (query.isBlank() || e.title.contains(query, true) || f.name.contains(query, true)) &&
                (typeFilter == null || e.type == typeFilter)
        }
    }

    Column(Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 8.dp)) {
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            placeholder = { Text("Search movies, books, cartoons, franchises…", color = TextMuted) },
            leadingIcon = { Icon(Icons.Filled.Search, null, tint = TextMuted) },
            trailingIcon = {
                if (query.isNotEmpty()) {
                    IconButton(onClick = { query = "" }) {
                        Icon(Icons.Filled.Close, contentDescription = "Clear", tint = TextMuted)
                    }
                }
            },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = CardDark,
                unfocusedContainerColor = CardDark,
                focusedBorderColor = AccentPurple,
                unfocusedBorderColor = BorderSubtle
            )
        )
        Spacer(Modifier.height(10.dp))

        // Horizontally scrollable filter chips (fixed!)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            item {
                FilterChip(
                    selected = typeFilter == null,
                    onClick = { typeFilter = null },
                    label = { Text("All") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = AccentPurple,
                        selectedLabelColor = Color.White,
                        containerColor = CardDark,
                        labelColor = TextMuted
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = typeFilter == null,
                        borderColor = BorderSubtle
                    )
                )
            }
            items(MediaType.entries) { t ->
                val sel = typeFilter == t
                FilterChip(
                    selected = sel,
                    onClick = { typeFilter = if (sel) null else t },
                    label = { Text("${t.emoji} ${t.label}") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = AccentPurple,
                        selectedLabelColor = Color.White,
                        containerColor = CardDark,
                        labelColor = TextMuted
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = sel,
                        borderColor = BorderSubtle
                    )
                )
            }
        }

        Spacer(Modifier.height(10.dp))
        Text(
            "${results.size} result${if (results.size == 1) "" else "s"}",
            color = TextMuted,
            style = MaterialTheme.typography.labelMedium
        )
        Spacer(Modifier.height(8.dp))

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            itemsIndexed(results, key = { _, p -> p.second.id }) { _, (f, e) ->
                val isDone = e.id in doneIds
                Card(
                    modifier = Modifier.fillMaxWidth().clickable { onOpenFranchise(f.id) },
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = CardDark),
                    border = BorderStroke(1.dp, BorderSubtle)
                ) {
                    Row(Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                        CoverImage(
                            entry = e,
                            accent = Color(f.colorHex),
                            modifier = Modifier
                                .width(50.dp)
                                .height(74.dp)
                                .clip(RoundedCornerShape(8.dp))
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                e.title,
                                fontWeight = FontWeight.SemiBold,
                                textDecoration = if (isDone) TextDecoration.LineThrough else TextDecoration.None,
                                color = if (isDone) TextMuted else Color.White,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                "${f.emoji} ${f.name} • ${e.year}",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextMuted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Checkbox(
                            checked = isDone,
                            onCheckedChange = { onToggle(e.id) },
                            colors = CheckboxDefaults.colors(
                                checkedColor = DoneGreen,
                                uncheckedColor = TextMuted
                            )
                        )
                    }
                }
            }
            item { Spacer(Modifier.height(16.dp)) }
        }
    }
}

private enum class ProgressFilter(val label: String) {
    ALL("All"),
    IN_PROGRESS("In Progress"),
    COMPLETED("Completed"),
    NOT_STARTED("Not Started")
}

// ---------- PROGRESS ----------
@Composable
fun ProgressScreen(
    doneIds: Set<String>,
    onOpenFranchise: (String) -> Unit
) {
    var filter by remember { mutableStateOf(ProgressFilter.ALL) }
    val totalTitles = remember { FranchiseData.franchises.sumOf { it.entries.size } }
    val finishedFranchises = remember(doneIds) {
        FranchiseData.franchises.count { f ->
            f.entries.isNotEmpty() && f.entries.all { it.id in doneIds }
        }
    }
    val startedFranchises = remember(doneIds) {
        FranchiseData.franchises.count { f ->
            val c = f.entries.count { it.id in doneIds }
            c in 1 until f.entries.size
        }
    }
    val list = remember(doneIds, filter) {
        FranchiseData.franchises.filter { f ->
            val c = f.entries.count { it.id in doneIds }
            when (filter) {
                ProgressFilter.ALL -> true
                ProgressFilter.IN_PROGRESS -> c in 1 until f.entries.size
                ProgressFilter.COMPLETED -> f.entries.isNotEmpty() && c == f.entries.size
                ProgressFilter.NOT_STARTED -> c == 0
            }
        }
    }

    Column(Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 8.dp)) {
        // 3-stat dashboard
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            StatCard("Completed", "${doneIds.size}/$totalTitles", AccentPurple, Modifier.weight(1f))
            StatCard("Active", "$startedFranchises", Color(0xFFFFB74D), Modifier.weight(1f))
            StatCard("Finished 🏆", "$finishedFranchises", DoneGreen, Modifier.weight(1f))
        }

        Spacer(Modifier.height(12.dp))

        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(ProgressFilter.entries) { pf ->
                val sel = filter == pf
                FilterChip(
                    selected = sel,
                    onClick = { filter = pf },
                    label = { Text(pf.label) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = AccentPurple,
                        selectedLabelColor = Color.White,
                        containerColor = CardDark,
                        labelColor = TextMuted
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = sel,
                        borderColor = BorderSubtle
                    )
                )
            }
        }

        Spacer(Modifier.height(12.dp))

        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxSize()) {
            items(list, key = { it.id }) { f ->
                val doneCount = f.entries.count { it.id in doneIds }
                val pct = if (f.entries.isEmpty()) 0f else doneCount.toFloat() / f.entries.size
                val nextUp = f.entries.firstOrNull { it.id !in doneIds }
                val accent = Color(f.colorHex)

                Card(
                    modifier = Modifier.fillMaxWidth().clickable { onOpenFranchise(f.id) },
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = CardDark),
                    border = BorderStroke(1.dp, BorderSubtle)
                ) {
                    Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        (nextUp ?: f.heroEntry)?.let { coverEntry ->
                            CoverImage(
                                entry = coverEntry,
                                accent = accent,
                                modifier = Modifier
                                    .width(46.dp)
                                    .height(68.dp)
                                    .clip(RoundedCornerShape(8.dp))
                            )
                            Spacer(Modifier.width(12.dp))
                        }
                        Column(Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    f.name,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.weight(1f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    "$doneCount/${f.entries.size}",
                                    color = if (doneCount == f.entries.size) DoneGreen else TextMuted,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 12.sp
                                )
                                if (doneCount == f.entries.size && f.entries.isNotEmpty()) {
                                    Text(" 🏆", fontSize = 14.sp)
                                }
                            }
                            if (nextUp != null && doneCount > 0) {
                                Text(
                                    "Next up: ${nextUp.title}",
                                    color = TextMuted,
                                    fontSize = 12.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Spacer(Modifier.height(8.dp))
                            LinearProgressIndicator(
                                progress = { pct },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(3.dp)),
                                color = if (doneCount == f.entries.size) DoneGreen else accent,
                                trackColor = ElevatedDark
                            )
                        }
                    }
                }
            }
            item { Spacer(Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun StatCard(label: String, value: String, color: Color, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = CardDark,
        border = BorderStroke(1.dp, BorderSubtle)
    ) {
        Column(Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(value, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp, color = color)
            Spacer(Modifier.height(2.dp))
            Text(label, fontSize = 11.sp, color = TextMuted)
        }
    }
}
