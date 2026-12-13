package com.allorder.app

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import kotlinx.coroutines.launch

/**
 * Real cover/poster for an entry, resolved live (hardcoded URL -> cache -> Wikipedia).
 * Falls back to a styled placeholder with the entry's emoji + initial when offline/blocked.
 */
@Composable
fun CoverImage(
    entry: Entry,
    accent: Color,
    modifier: Modifier = Modifier,
    contentScale: androidx.compose.ui.layout.ContentScale = androidx.compose.ui.layout.ContentScale.Crop
) {
    val ctx = LocalContext.current
    var url by remember(entry.id) { mutableStateOf(entry.coverUrl.ifBlank { CoverResolver.cached(ctx, entry.id) }) }
    val scope = rememberCoroutineScope()
    LaunchedEffect(entry.id) {
        if (url.isNullOrBlank()) {
            scope.launch {
                val resolved = CoverResolver.resolve(ctx, entry)
                if (!resolved.isNullOrBlank()) url = resolved
            }
        }
    }
    Box(
        modifier.background(accent.copy(alpha = 0.18f)),
        contentAlignment = Alignment.Center
    ) {
        if (!url.isNullOrBlank()) {
            AsyncImage(
                model = ImageRequest.Builder(ctx).data(url).crossfade(true).build(),
                contentDescription = entry.title,
                contentScale = contentScale,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(entry.type.emoji, fontSize = 26.sp)
                Text(
                    entry.title.take(1),
                    fontSize = 28.sp, fontWeight = FontWeight.Bold,
                    color = accent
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
        setContent {
            MaterialTheme(
                colorScheme = darkColorScheme(
                    primary = Color(0xFF8B7CFF),
                    background = Color(0xFF121218),
                    surface = Color(0xFF1C1C26),
                    onBackground = Color.White,
                    onSurface = Color.White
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

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        when (val s = screen) {
                            Screen.Home -> "AllOrder 📚"
                            is Screen.Detail -> FranchiseData.byId(s.franchiseId)?.name ?: "AllOrder"
                            Screen.Search -> "Search"
                            Screen.Progress -> "My Progress"
                        },
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    if (screen !is Screen.Home) {
                        IconButton(onClick = { screen = Screen.Home }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF1C1C26))
            )
        },
        bottomBar = {
            NavigationBar(containerColor = Color(0xFF1C1C26)) {
                NavigationBarItem(
                    selected = screen is Screen.Home,
                    onClick = { screen = Screen.Home },
                    icon = { Text("🏠", fontSize = 20.sp) },
                    label = { Text("Home") }
                )
                NavigationBarItem(
                    selected = screen is Screen.Search,
                    onClick = { screen = Screen.Search },
                    icon = { Icon(Icons.Filled.Search, contentDescription = "Search") },
                    label = { Text("Search") }
                )
                NavigationBarItem(
                    selected = screen is Screen.Progress,
                    onClick = { screen = Screen.Progress },
                    icon = { Icon(Icons.Filled.Check, contentDescription = "Progress") },
                    label = { Text("Progress") }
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
                    onToggle = { toggleDone(it) },
                    onOpenFranchise = { screen = Screen.Detail(it) }
                )
            }
        }
    }
}

// ---------- HOME ----------
@Composable
fun HomeScreen(onOpen: (String) -> Unit, doneIds: Set<String>) {
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text("Franchise Order Guides", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text(
            "Movies • Books • Comics • Animations • Cartoons — in the right order.",
            color = Color.Gray, style = MaterialTheme.typography.bodyMedium
        )
        Spacer(Modifier.height(8.dp))
        val total = FranchiseData.franchises.sumOf { it.entries.size }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("✅ ${doneIds.size} of $total completed", color = Color(0xFF8B7CFF), fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.width(12.dp))
            val pct = if (total == 0) 0f else doneIds.size.toFloat() / total
            LinearProgressIndicator(progress = { pct }, modifier = Modifier.weight(1f).height(8.dp).clip(RoundedCornerShape(4.dp)))
            Spacer(Modifier.width(8.dp))
            Text("${(pct * 100).toInt()}%", color = Color.Gray)
        }
        Spacer(Modifier.height(16.dp))
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(FranchiseData.franchises) { f ->
                val doneCount = f.entries.count { it.id in doneIds }
                val color = Color(f.colorHex)
                Card(
                    modifier = Modifier.clickable { onOpen(f.id) },
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1C1C26))
                ) {
                    Column(Modifier.padding(14.dp)) {
                        Box(
                            Modifier.size(52.dp).clip(CircleShape).background(color.copy(alpha = 0.25f))
                                .border(2.dp, color, CircleShape),
                            contentAlignment = Alignment.Center
                        ) { Text(f.emoji, fontSize = 26.sp) }
                        Spacer(Modifier.height(10.dp))
                        Text(f.name, fontWeight = FontWeight.Bold, fontSize = 16.sp, maxLines = 2)
                        Text(f.tagline, color = Color.Gray, style = MaterialTheme.typography.bodySmall, maxLines = 2)
                        Spacer(Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            ChipSmall("🎬 ${f.entries.count { it.type == MediaType.MOVIE }}")
                            ChipSmall("📚 ${f.entries.count { it.type == MediaType.BOOK }}")
                            ChipSmall("🎨 ${f.entries.count { it.type == MediaType.ANIMATION || it.type == MediaType.CARTOON }}")
                        }
                        Spacer(Modifier.height(10.dp))
                        LinearProgressIndicator(
                            progress = { if (f.entries.isEmpty()) 0f else doneCount.toFloat() / f.entries.size },
                            modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)),
                            color = color
                        )
                        Text("$doneCount/${f.entries.size} done", color = Color.Gray, style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        }
    }
}

@Composable
fun ChipSmall(text: String) {
    Surface(shape = RoundedCornerShape(20.dp), color = Color(0xFF2A2A38)) {
        Text(text, Modifier.padding(horizontal = 8.dp, vertical = 3.dp), fontSize = 11.sp, color = Color.LightGray)
    }
}

// ---------- FRANCHISE DETAIL ----------
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FranchiseDetail(
    franchise: Franchise,
    mode: OrderMode,
    onModeChange: (OrderMode) -> Unit,
    doneIds: Set<String>,
    onToggle: (String) -> Unit
) {
    val ordered = remember(franchise, mode) {
        when (mode) {
            OrderMode.RELEASE -> franchise.entries.sortedWith(compareBy<Entry>({ it.year }, { it.chronologicalSort }))
            OrderMode.CHRONOLOGICAL -> franchise.entries.sortedBy { it.chronologicalSort }
        }
    }
    Column(Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        Text(franchise.description, color = Color.LightGray, style = MaterialTheme.typography.bodyMedium)
        Spacer(Modifier.height(12.dp))
        // Order toggle
        Row(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(Color(0xFF2A2A38)).padding(4.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            OrderMode.entries.forEach { m ->
                val selected = m == mode
                Box(
                    Modifier.weight(1f).clip(RoundedCornerShape(10.dp))
                        .background(if (selected) Color(franchise.colorHex) else Color.Transparent)
                        .clickable { onModeChange(m) }.padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(m.label, fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                        color = if (selected) Color.White else Color.Gray, fontSize = 14.sp)
                }
            }
        }
        if (franchise.tip.isNotEmpty()) {
            Spacer(Modifier.height(10.dp))
            Surface(shape = RoundedCornerShape(12.dp), color = Color(0xFF2A2A38)) {
                Text("💡 ${franchise.tip}", Modifier.padding(12.dp), style = MaterialTheme.typography.bodySmall, color = Color.LightGray)
            }
        }
        Spacer(Modifier.height(12.dp))
        val doneCount = franchise.entries.count { it.id in doneIds }
        Text(
            if (mode == OrderMode.RELEASE) "Release order — as they came out ($doneCount/${franchise.entries.size} done)"
            else "Story order — chronological by in-universe timeline ($doneCount/${franchise.entries.size} done)",
            color = Color.Gray, style = MaterialTheme.typography.bodySmall
        )
        Spacer(Modifier.height(8.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxSize()) {
            itemsIndexed(ordered, key = { _, e -> e.id }) { index, entry ->
                val isDone = entry.id in doneIds
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1C1C26))
                ) {
                    Row(Modifier.padding(12.dp), verticalAlignment = Alignment.Top) {
                        // Real poster / cover (2:3), with order badge on top
                        Box(Modifier.width(72.dp).height(108.dp).clip(RoundedCornerShape(8.dp))) {
                            CoverImage(entry, Color(franchise.colorHex), Modifier.fillMaxSize())
                            Box(
                                Modifier.align(Alignment.TopStart).padding(4.dp).clip(CircleShape)
                                    .background(if (isDone) Color(0xFF43A047) else Color(franchise.colorHex)),
                                contentAlignment = Alignment.Center
                            ) {
                                if (isDone) Icon(Icons.Filled.Check, null, tint = Color.White, modifier = Modifier.size(18.dp).padding(2.dp))
                                else Text("${index + 1}", fontWeight = FontWeight.Bold, fontSize = 12.sp, modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp))
                            }
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                entry.title,
                                fontWeight = FontWeight.Bold,
                                textDecoration = if (isDone) TextDecoration.LineThrough else TextDecoration.None,
                                color = if (isDone) Color.Gray else Color.White
                            )
                            if (entry.synopsis.isNotEmpty())
                                Text(entry.synopsis, style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                            Spacer(Modifier.height(4.dp))
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                ChipSmall("${entry.type.emoji} ${entry.type.label}")
                                ChipSmall("📅 ${entry.year}")
                                if (entry.runtimeNote.isNotEmpty()) ChipSmall("⏱ ${entry.runtimeNote}")
                                if (entry.phase.isNotEmpty()) ChipSmall(entry.phase)
                            }
                        }
                        Checkbox(checked = isDone, onCheckedChange = { onToggle(entry.id) },
                            colors = CheckboxDefaults.colors(checkedColor = Color(0xFF43A047)))
                    }
                }
            }
            item { Spacer(Modifier.height(24.dp)) }
        }
    }
}

// ---------- SEARCH ----------
@Composable
fun SearchScreen(doneIds: Set<String>, onToggle: (String) -> Unit, onOpenFranchise: (String) -> Unit) {
    var query by remember { mutableStateOf("") }
    var typeFilter by remember { mutableStateOf<MediaType?>(null) }
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        OutlinedTextField(
            value = query, onValueChange = { query = it },
            label = { Text("Search titles or franchises…") },
            leadingIcon = { Icon(Icons.Filled.Search, null) },
            modifier = Modifier.fillMaxWidth(), singleLine = true,
            shape = RoundedCornerShape(14.dp)
        )
        Spacer(Modifier.height(10.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(selected = typeFilter == null, onClick = { typeFilter = null }, label = { Text("All") })
            MediaType.entries.forEach { t ->
                FilterChip(
                    selected = typeFilter == t, onClick = { typeFilter = if (typeFilter == t) null else t },
                    label = { Text("${t.emoji} ${t.label}") }
                )
            }
        }
        Spacer(Modifier.height(12.dp))
        val results = FranchiseData.allEntries().filter { (f, e) ->
            (query.isBlank() || e.title.contains(query, true) || f.name.contains(query, true)) &&
                (typeFilter == null || e.type == typeFilter)
        }
        Text("${results.size} result${if (results.size == 1) "" else "s"}", color = Color.Gray)
        Spacer(Modifier.height(8.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxSize()) {
            itemsIndexed(results, key = { _, p -> p.second.id }) { _, (f, e) ->
                val isDone = e.id in doneIds
                Card(
                    Modifier.clickable { onOpenFranchise(f.id) },
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1C1C26))
                ) {
                    Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.width(48.dp).height(72.dp).clip(RoundedCornerShape(6.dp))) {
                            CoverImage(e, Color(f.colorHex), Modifier.fillMaxSize())
                        }
                        Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f)) {
                            Text(e.title, fontWeight = FontWeight.SemiBold,
                                textDecoration = if (isDone) TextDecoration.LineThrough else TextDecoration.None,
                                color = if (isDone) Color.Gray else Color.White)
                            Text("${f.name} • ${e.year}", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                        }
                        Checkbox(checked = isDone, onCheckedChange = { onToggle(e.id) },
                            colors = CheckboxDefaults.colors(checkedColor = Color(0xFF43A047)))
                    }
                }
            }
        }
    }
}

// ---------- PROGRESS ----------
@Composable
fun ProgressScreen(doneIds: Set<String>, onToggle: (String) -> Unit, onOpenFranchise: (String) -> Unit) {
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text("Your progress", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        val total = FranchiseData.franchises.sumOf { it.entries.size }
        Text("${doneIds.size} of $total completed (${if (total == 0) 0 else (doneIds.size * 100 / total)}%)",
            color = Color.Gray)
        Spacer(Modifier.height(16.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxSize()) {
            itemsIndexed(FranchiseData.franchises, key = { _, f -> f.id }) { _, f ->
                val doneCount = f.entries.count { it.id in doneIds }
                val pct = if (f.entries.isEmpty()) 0f else doneCount.toFloat() / f.entries.size
                Card(
                    Modifier.clickable { onOpenFranchise(f.id) },
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1C1C26))
                ) {
                    Column(Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(f.emoji, fontSize = 22.sp)
                            Spacer(Modifier.width(10.dp))
                            Text(f.name, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                            Text("$doneCount/${f.entries.size}", color = Color.Gray)
                            if (doneCount == f.entries.size && f.entries.isNotEmpty())
                                Text("  🏆", fontSize = 18.sp)
                        }
                        Spacer(Modifier.height(8.dp))
                        LinearProgressIndicator(
                            progress = { pct },
                            modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
                            color = Color(f.colorHex)
                        )
                    }
                }
            }
        }
    }
}
