package com.allorder.app

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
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
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.compose.AsyncImagePainter
import coil.request.ImageRequest

// Warm obsidian & editorial cinema palette (no blue/purple tint)
private val BgCanvas = Color(0xFF111111)
private val SurfaceCard = Color(0xFF1A1A1A)
private val SurfaceSubtle = Color(0xFF242424)
private val DividerLine = Color(0xFF262626)
private val InkPrimary = Color(0xFFF3F1EC)
private val InkSecondary = Color(0xFF9E9B94)
private val InkMuted = Color(0xFF6B6862)
private val AccentAmber = Color(0xFFE5A93B)
private val InkOnLight = Color(0xFF141311)
private val DoneSage = Color(0xFF5FB882)

/**
 * Clean poster / cover artwork resolved live via Wikipedia.
 * Uses a quiet typographic monogram placeholder while loading or offline.
 */
@Composable
fun CoverImage(
    entry: Entry,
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
        modifier.background(SurfaceSubtle),
        contentAlignment = Alignment.Center
    ) {
        if (!imageLoaded) {
            Text(
                entry.title.take(1).uppercase(),
                fontSize = 18.sp,
                fontWeight = FontWeight.Medium,
                color = InkMuted
            )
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

@Composable
private fun PillTab(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(if (selected) InkPrimary else SurfaceCard)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            fontSize = 13.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            color = if (selected) InkOnLight else InkSecondary,
            maxLines = 1
        )
    }
}

@Composable
private fun CheckCircleButton(
    checked: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(40.dp)
            .clip(CircleShape)
            .clickable(onClick = onToggle),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(24.dp)
                .clip(CircleShape)
                .background(if (checked) DoneSage else Color.Transparent)
                .border(
                    width = 1.5.dp,
                    color = if (checked) DoneSage else InkMuted,
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            if (checked) {
                Icon(
                    imageVector = Icons.Filled.Check,
                    contentDescription = "Completed",
                    tint = InkOnLight,
                    modifier = Modifier.size(14.dp)
                )
            }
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
                    primary = AccentAmber,
                    onPrimary = InkOnLight,
                    background = BgCanvas,
                    surface = SurfaceCard,
                    surfaceVariant = SurfaceSubtle,
                    onBackground = InkPrimary,
                    onSurface = InkPrimary,
                    onSurfaceVariant = InkSecondary,
                    outline = DividerLine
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
        containerColor = BgCanvas,
        topBar = {
            Column {
                TopAppBar(
                    title = {
                        when (val s = screen) {
                            Screen.Home -> {
                                Text(
                                    buildAnnotatedString {
                                        append("AllOrder")
                                        withStyle(SpanStyle(color = AccentAmber)) { append(".") }
                                    },
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 21.sp,
                                    letterSpacing = (-0.4).sp
                                )
                            }
                            is Screen.Detail -> {
                                Text(
                                    FranchiseData.byId(s.franchiseId)?.name ?: "AllOrder",
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 18.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Screen.Search -> {
                                Text("Search", fontWeight = FontWeight.SemiBold, fontSize = 18.sp)
                            }
                            Screen.Progress -> {
                                Text("Progress", fontWeight = FontWeight.SemiBold, fontSize = 18.sp)
                            }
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
                        containerColor = BgCanvas,
                        titleContentColor = InkPrimary,
                        navigationIconContentColor = InkPrimary,
                        actionIconContentColor = InkSecondary
                    )
                )
                HorizontalDivider(color = DividerLine, thickness = 0.5.dp)
            }
        },
        bottomBar = {
            Column {
                HorizontalDivider(color = DividerLine, thickness = 0.5.dp)
                NavigationBar(
                    containerColor = Color(0xFF141414),
                    tonalElevation = 0.dp
                ) {
                    val navColors = NavigationBarItemDefaults.colors(
                        selectedIconColor = InkPrimary,
                        selectedTextColor = InkPrimary,
                        indicatorColor = SurfaceSubtle,
                        unselectedIconColor = InkMuted,
                        unselectedTextColor = InkMuted
                    )
                    NavigationBarItem(
                        selected = screen is Screen.Home || screen is Screen.Detail,
                        onClick = { screen = Screen.Home },
                        icon = { Icon(Icons.Filled.Home, contentDescription = "Library") },
                        label = { Text("Library", fontSize = 11.sp) },
                        colors = navColors
                    )
                    NavigationBarItem(
                        selected = screen is Screen.Search,
                        onClick = { screen = Screen.Search },
                        icon = { Icon(Icons.Filled.Search, contentDescription = "Search") },
                        label = { Text("Search", fontSize = 11.sp) },
                        colors = navColors
                    )
                    NavigationBarItem(
                        selected = screen is Screen.Progress,
                        onClick = { screen = Screen.Progress },
                        icon = { Icon(Icons.Filled.CheckCircle, contentDescription = "Progress") },
                        label = { Text("Progress", fontSize = 11.sp) },
                        colors = navColors
                    )
                }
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

    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        // Editorial header (no giant bordered progress box)
        item(span = { GridItemSpan(2) }) {
            Column {
                Text(
                    "WATCH & READ GUIDES",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    letterSpacing = 1.1.sp,
                    color = InkMuted
                )
                Spacer(Modifier.height(4.dp))
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    Text(
                        "Franchises",
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = (-0.5).sp,
                        color = InkPrimary
                    )
                    Text(
                        if (doneIds.isEmpty()) "${FranchiseData.franchises.size} guides · $totalTitles titles"
                        else "${doneIds.size} of $totalTitles done",
                        fontSize = 12.sp,
                        color = InkSecondary,
                        modifier = Modifier.padding(bottom = 3.dp)
                    )
                }
            }
        }

        // Continue shelf (only when user has started something)
        if (inProgress.isNotEmpty()) {
            item(span = { GridItemSpan(2) }) {
                Column {
                    Text(
                        "Continue",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = InkSecondary
                    )
                    Spacer(Modifier.height(8.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(inProgress, key = { "cont_${it.id}" }) { f ->
                            val doneCount = f.entries.count { it.id in doneIds }
                            val nextUp = f.entries.firstOrNull { it.id !in doneIds }
                            Row(
                                modifier = Modifier
                                    .width(236.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(SurfaceCard)
                                    .clickable { onOpen(f.id) }
                                    .padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (nextUp != null) {
                                    CoverImage(
                                        entry = nextUp,
                                        modifier = Modifier
                                            .width(42.dp)
                                            .height(63.dp)
                                            .clip(RoundedCornerShape(6.dp))
                                    )
                                    Spacer(Modifier.width(10.dp))
                                }
                                Column(Modifier.weight(1f)) {
                                    Text(
                                        f.name,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 13.sp,
                                        color = InkPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    if (nextUp != null) {
                                        Spacer(Modifier.height(2.dp))
                                        Text(
                                            "Next: ${nextUp.title}",
                                            color = InkSecondary,
                                            fontSize = 11.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Spacer(Modifier.height(8.dp))
                                    LinearProgressIndicator(
                                        progress = { doneCount.toFloat() / f.entries.size },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(3.dp)
                                            .clip(RoundedCornerShape(2.dp)),
                                        color = AccentAmber,
                                        trackColor = SurfaceSubtle,
                                        drawStopIndicator = {}
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Clean text category tabs (no emojis)
        item(span = { GridItemSpan(2) }) {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    PillTab(
                        label = "All",
                        selected = selectedCategory == null,
                        onClick = { selectedCategory = null }
                    )
                }
                items(FranchiseCategory.entries) { cat ->
                    val selected = selectedCategory == cat
                    PillTab(
                        label = cat.label,
                        selected = selected,
                        onClick = { selectedCategory = if (selected) null else cat }
                    )
                }
            }
        }

        // Poster-first 2-column grid (unobstructed artwork)
        items(filteredFranchises, key = { it.id }) { f ->
            FranchisePosterCard(
                franchise = f,
                doneCount = f.entries.count { it.id in doneIds },
                onClick = { onOpen(f.id) }
            )
        }

        item(span = { GridItemSpan(2) }) { Spacer(Modifier.height(12.dp)) }
    }
}

@Composable
private fun FranchisePosterCard(
    franchise: Franchise,
    doneCount: Int,
    onClick: () -> Unit
) {
    val progress = if (franchise.entries.isEmpty()) 0f else doneCount.toFloat() / franchise.entries.size
    val isComplete = doneCount == franchise.entries.size && franchise.entries.isNotEmpty()
    val hero = franchise.heroEntry

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        // Clean 2:3 poster tile — zero stickers or emojis pasted on top
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(0.68f)
                .clip(RoundedCornerShape(10.dp))
                .background(SurfaceCard)
        ) {
            if (hero != null) {
                CoverImage(entry = hero, modifier = Modifier.fillMaxSize())
            }
            // Subtle bottom edge progress bar only when user has progress
            if (doneCount > 0) {
                Box(
                    Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .height(3.dp)
                        .background(Color.Black.copy(alpha = 0.5f))
                ) {
                    Box(
                        Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(progress.coerceIn(0f, 1f))
                            .background(if (isComplete) DoneSage else AccentAmber)
                    )
                }
            }
        }

        Spacer(Modifier.height(8.dp))

        Text(
            franchise.name,
            fontWeight = FontWeight.SemiBold,
            fontSize = 14.sp,
            lineHeight = 18.sp,
            color = InkPrimary,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = when {
                isComplete -> "${franchise.entries.size} titles · Complete"
                doneCount > 0 -> "$doneCount of ${franchise.entries.size} done"
                else -> "${franchise.entries.size} titles"
            },
            fontSize = 12.sp,
            color = if (isComplete) DoneSage else InkMuted,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

// ---------- FRANCHISE DETAIL ----------
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FranchiseDetail(
    franchise: Franchise,
    mode: OrderMode,
    onModeChange: (OrderMode) -> Unit,
    doneIds: Set<String>,
    onToggle: (String) -> Unit
) {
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
    val isComplete = doneCount == franchise.entries.size && franchise.entries.isNotEmpty()

    LazyColumn(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        // Clean editorial header
        item {
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top
            ) {
                franchise.heroEntry?.let { hero ->
                    CoverImage(
                        entry = hero,
                        modifier = Modifier
                            .width(80.dp)
                            .height(120.dp)
                            .clip(RoundedCornerShape(8.dp))
                    )
                    Spacer(Modifier.width(14.dp))
                }
                Column(Modifier.weight(1f)) {
                    Text(
                        franchise.tagline,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = AccentAmber
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        franchise.description,
                        fontSize = 13.sp,
                        lineHeight = 19.sp,
                        color = InkSecondary
                    )
                    Spacer(Modifier.height(12.dp))
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            "$doneCount of ${franchise.entries.size} completed",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = if (isComplete) DoneSage else InkPrimary
                        )
                        Text(
                            "${(pct * 100).toInt()}%",
                            fontSize = 12.sp,
                            color = InkMuted
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    LinearProgressIndicator(
                        progress = { pct },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(3.dp)
                            .clip(RoundedCornerShape(2.dp)),
                        color = if (isComplete) DoneSage else AccentAmber,
                        trackColor = SurfaceSubtle,
                        drawStopIndicator = {}
                    )
                }
            }
            Spacer(Modifier.height(18.dp))
        }

        // Clean neutral segmented control
        item {
            Row(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(SurfaceCard)
                    .padding(3.dp)
            ) {
                OrderMode.entries.forEach { m ->
                    val selected = m == mode
                    Box(
                        Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(7.dp))
                            .background(if (selected) InkPrimary else Color.Transparent)
                            .clickable { onModeChange(m) }
                            .padding(vertical = 9.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            m.label,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                            color = if (selected) InkOnLight else InkSecondary,
                            fontSize = 13.sp
                        )
                    }
                }
            }
            Spacer(Modifier.height(14.dp))
        }

        // Quiet editorial note (left amber bar, no emoji)
        if (franchise.tip.isNotEmpty()) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Min)
                ) {
                    Box(
                        Modifier
                            .width(2.dp)
                            .fillMaxHeight()
                            .background(AccentAmber)
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(
                        franchise.tip,
                        fontSize = 12.sp,
                        lineHeight = 18.sp,
                        color = InkSecondary,
                        modifier = Modifier.padding(vertical = 2.dp)
                    )
                }
                Spacer(Modifier.height(14.dp))
            }
        }

        // Media type filter pills (only when franchise mixes 2+ types)
        if (availableTypes.size > 1) {
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        PillTab(
                            label = "All (${franchise.entries.size})",
                            selected = mediaFilter == null,
                            onClick = { mediaFilter = null }
                        )
                    }
                    items(availableTypes) { t ->
                        val count = franchise.entries.count { it.type == t }
                        val sel = mediaFilter == t
                        PillTab(
                            label = "${t.label} ($count)",
                            selected = sel,
                            onClick = { mediaFilter = if (sel) null else t }
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))
            }
        }

        item {
            HorizontalDivider(color = DividerLine, thickness = 0.5.dp)
        }

        // Clean hairline-separated timeline rows
        itemsIndexed(ordered, key = { _, e -> e.id }) { index, entry ->
            val isDone = entry.id in doneIds
            val metaParts = buildList {
                add(entry.type.label)
                add(entry.year.toString())
                if (entry.runtimeNote.isNotEmpty()) add(entry.runtimeNote)
            }.joinToString(" · ")

            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { selectedEntry = (index + 1) to entry }
                        .padding(vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = (index + 1).toString().padStart(2, '0'),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = if (isDone) DoneSage else InkMuted,
                        modifier = Modifier.width(26.dp)
                    )

                    CoverImage(
                        entry = entry,
                        modifier = Modifier
                            .width(54.dp)
                            .height(81.dp)
                            .clip(RoundedCornerShape(6.dp))
                    )

                    Spacer(Modifier.width(12.dp))

                    Column(Modifier.weight(1f)) {
                        Text(
                            entry.title,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 15.sp,
                            lineHeight = 20.sp,
                            textDecoration = if (isDone) TextDecoration.LineThrough else TextDecoration.None,
                            color = if (isDone) InkMuted else InkPrimary,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(Modifier.height(3.dp))
                        Text(
                            metaParts,
                            fontSize = 12.sp,
                            color = InkSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (entry.phase.isNotEmpty()) {
                            Spacer(Modifier.height(2.dp))
                            Text(
                                entry.phase,
                                fontSize = 11.sp,
                                color = AccentAmber.copy(alpha = 0.9f),
                                maxLines = 1
                            )
                        }
                        if (entry.synopsis.isNotEmpty()) {
                            Spacer(Modifier.height(4.dp))
                            Text(
                                entry.synopsis,
                                fontSize = 12.sp,
                                lineHeight = 16.sp,
                                color = InkMuted,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Spacer(Modifier.width(4.dp))

                    CheckCircleButton(
                        checked = isDone,
                        onToggle = { onToggle(entry.id) }
                    )
                }
                HorizontalDivider(color = DividerLine, thickness = 0.5.dp)
            }
        }

        item { Spacer(Modifier.height(24.dp)) }
    }

    // Entry Detail Bottom Sheet
    selectedEntry?.let { (orderNum, entry) ->
        val isDone = entry.id in doneIds
        val metaParts = buildList {
            add(entry.type.label)
            add(entry.year.toString())
            if (entry.runtimeNote.isNotEmpty()) add(entry.runtimeNote)
            if (entry.phase.isNotEmpty()) add(entry.phase)
        }.joinToString(" · ")

        ModalBottomSheet(
            onDismissRequest = { selectedEntry = null },
            containerColor = SurfaceCard,
            contentColor = InkPrimary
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
                        modifier = Modifier
                            .width(96.dp)
                            .height(144.dp)
                            .clip(RoundedCornerShape(8.dp))
                    )
                    Spacer(Modifier.width(16.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            "#$orderNum · ${mode.label.uppercase()}",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            letterSpacing = 0.8.sp,
                            color = AccentAmber
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            entry.title,
                            fontSize = 20.sp,
                            lineHeight = 25.sp,
                            fontWeight = FontWeight.Bold,
                            color = InkPrimary
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            metaParts,
                            fontSize = 13.sp,
                            lineHeight = 18.sp,
                            color = InkSecondary
                        )
                    }
                }
                if (entry.synopsis.isNotEmpty()) {
                    Spacer(Modifier.height(16.dp))
                    Text(
                        entry.synopsis,
                        fontSize = 14.sp,
                        lineHeight = 21.sp,
                        color = InkSecondary
                    )
                }
                Spacer(Modifier.height(20.dp))
                Button(
                    onClick = { onToggle(entry.id) },
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isDone) DoneSage else InkPrimary,
                        contentColor = InkOnLight
                    )
                ) {
                    Icon(
                        if (isDone) Icons.Filled.CheckCircle else Icons.Filled.Check,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        if (isDone) "Completed" else "Mark as Completed",
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp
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

    Column(Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 12.dp)) {
        TextField(
            value = query,
            onValueChange = { query = it },
            placeholder = { Text("Search movies, books, shows, franchises", color = InkMuted, fontSize = 14.sp) },
            leadingIcon = { Icon(Icons.Filled.Search, null, tint = InkMuted) },
            trailingIcon = {
                if (query.isNotEmpty()) {
                    IconButton(onClick = { query = "" }) {
                        Icon(Icons.Filled.Close, contentDescription = "Clear", tint = InkMuted)
                    }
                }
            },
            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)),
            singleLine = true,
            colors = TextFieldDefaults.colors(
                focusedContainerColor = SurfaceCard,
                unfocusedContainerColor = SurfaceCard,
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent,
                focusedTextColor = InkPrimary,
                unfocusedTextColor = InkPrimary,
                cursorColor = AccentAmber
            )
        )
        Spacer(Modifier.height(10.dp))

        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            item {
                PillTab(label = "All", selected = typeFilter == null, onClick = { typeFilter = null })
            }
            items(MediaType.entries) { t ->
                val sel = typeFilter == t
                PillTab(
                    label = t.label,
                    selected = sel,
                    onClick = { typeFilter = if (sel) null else t }
                )
            }
        }

        Spacer(Modifier.height(12.dp))
        Text(
            "${results.size} result${if (results.size == 1) "" else "s"}",
            color = InkMuted,
            fontSize = 12.sp
        )
        Spacer(Modifier.height(6.dp))
        HorizontalDivider(color = DividerLine, thickness = 0.5.dp)

        LazyColumn(modifier = Modifier.fillMaxSize()) {
            itemsIndexed(results, key = { _, p -> p.second.id }) { _, (f, e) ->
                val isDone = e.id in doneIds
                Column {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpenFranchise(f.id) }
                            .padding(vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CoverImage(
                            entry = e,
                            modifier = Modifier
                                .width(44.dp)
                                .height(66.dp)
                                .clip(RoundedCornerShape(6.dp))
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                e.title,
                                fontWeight = FontWeight.Medium,
                                fontSize = 14.sp,
                                textDecoration = if (isDone) TextDecoration.LineThrough else TextDecoration.None,
                                color = if (isDone) InkMuted else InkPrimary,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                "${f.name} · ${e.type.label} · ${e.year}",
                                fontSize = 12.sp,
                                color = InkSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        CheckCircleButton(
                            checked = isDone,
                            onToggle = { onToggle(e.id) }
                        )
                    }
                    HorizontalDivider(color = DividerLine, thickness = 0.5.dp)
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

    Column(Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 14.dp)) {
        // Editorial 3-column stat bar (no rainbow bordered cards)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min)
                .padding(vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            StatColumn(value = "${doneIds.size}", label = "of $totalTitles done", modifier = Modifier.weight(1f))
            Box(Modifier.width(1.dp).fillMaxHeight().background(DividerLine))
            StatColumn(value = "$startedFranchises", label = "In progress", modifier = Modifier.weight(1f))
            Box(Modifier.width(1.dp).fillMaxHeight().background(DividerLine))
            StatColumn(value = "$finishedFranchises", label = "Finished", modifier = Modifier.weight(1f))
        }

        Spacer(Modifier.height(14.dp))

        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(ProgressFilter.entries) { pf ->
                PillTab(
                    label = pf.label,
                    selected = filter == pf,
                    onClick = { filter = pf }
                )
            }
        }

        Spacer(Modifier.height(14.dp))
        HorizontalDivider(color = DividerLine, thickness = 0.5.dp)

        LazyColumn(modifier = Modifier.fillMaxSize()) {
            items(list, key = { it.id }) { f ->
                val doneCount = f.entries.count { it.id in doneIds }
                val pct = if (f.entries.isEmpty()) 0f else doneCount.toFloat() / f.entries.size
                val isComplete = doneCount == f.entries.size && f.entries.isNotEmpty()
                val nextUp = f.entries.firstOrNull { it.id !in doneIds }

                Column {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpenFranchise(f.id) }
                            .padding(vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        (nextUp ?: f.heroEntry)?.let { coverEntry ->
                            CoverImage(
                                entry = coverEntry,
                                modifier = Modifier
                                    .width(42.dp)
                                    .height(63.dp)
                                    .clip(RoundedCornerShape(6.dp))
                            )
                            Spacer(Modifier.width(12.dp))
                        }
                        Column(Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    f.name,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 14.sp,
                                    color = InkPrimary,
                                    modifier = Modifier.weight(1f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    "$doneCount / ${f.entries.size}",
                                    color = if (isComplete) DoneSage else InkSecondary,
                                    fontSize = 12.sp
                                )
                            }
                            if (nextUp != null && doneCount > 0) {
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    "Next: ${nextUp.title}",
                                    color = InkMuted,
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
                                    .height(3.dp)
                                    .clip(RoundedCornerShape(2.dp)),
                                color = if (isComplete) DoneSage else AccentAmber,
                                trackColor = SurfaceSubtle
                            )
                        }
                    }
                    HorizontalDivider(color = DividerLine, thickness = 0.5.dp)
                }
            }
            item { Spacer(Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun StatColumn(value: String, label: String, modifier: Modifier = Modifier) {
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, fontWeight = FontWeight.Bold, fontSize = 22.sp, color = InkPrimary)
        Spacer(Modifier.height(2.dp))
        Text(label, fontSize = 11.sp, color = InkMuted)
    }
}
