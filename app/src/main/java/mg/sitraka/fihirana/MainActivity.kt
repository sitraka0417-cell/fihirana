package mg.sitraka.fihirana

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { Root() }
    }

    override fun onDestroy() {
        if (isFinishing) Audio.stop()
        super.onDestroy()
    }
}

@Composable
fun Root() {
    val ctx = LocalContext.current
    val dark = isDarkMode()
    DisposableEffect(dark) {
        (ctx as? ComponentActivity)?.enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = if (dark) SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
            else SystemBarStyle.light(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT)
        )
        onDispose { }
    }
    var ready by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(Unit) {
        try {
            withContext(Dispatchers.IO) { Repo.prepare(ctx.applicationContext) }
            ready = true
        } catch (e: Throwable) {
            error = e.message ?: e.toString()
        }
    }
    AppTheme {
        if (ready) MainShell() else Splash(error)
    }
}

@Composable
fun Splash(error: String?) {
    Box(
        Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF123C86), Color(0xFF040A1A)))),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(32.dp)) {
            Icon(Ico.Book, null, tint = Color.White, modifier = Modifier.size(72.dp))
            Spacer(Modifier.height(18.dp))
            Text("Baiboly & Fihirana SDA", color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Bold)
            Text("Sitraka Nambinintsoa", color = Color(0xCCFFFFFF), fontSize = 14.sp)
            Spacer(Modifier.height(32.dp))
            if (error == null) {
                CircularProgressIndicator(color = Color.White, strokeWidth = 3.dp)
                Spacer(Modifier.height(14.dp))
                Text("Mamboatra ny angona… (indray mandeha ihany)", color = Color(0xCCFFFFFF), fontSize = 13.sp)
            } else {
                Text("Nisy olana: $error", color = Color(0xFFFFB4AB), fontSize = 14.sp)
            }
        }
    }
}

@Composable
fun MainShell() {
    val nav = remember { Nav() }
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    nav.openDrawer = { scope.launch { drawerState.open() } }
    val ex = LocalExtra.current
    val view = androidx.compose.ui.platform.LocalView.current
    DisposableEffect(Prefs.keepOn) {
        view.keepScreenOn = Prefs.keepOn
        onDispose { }
    }

    CompositionLocalProvider(LocalNav provides nav) {
        BackHandler(nav.stack.size > 1) { nav.back() }
        BackHandler(drawerState.isOpen) { scope.launch { drawerState.close() } }
        ModalNavigationDrawer(
            drawerState = drawerState,
            gesturesEnabled = drawerState.isOpen ||
                !(nav.current is Screen.HymnView || nav.current is Screen.BibleRead || nav.current is Screen.Compare),
            drawerContent = { DrawerContent(nav) { scope.launch { drawerState.close() } } }
        ) {
            val playerOn = Audio.key.isNotEmpty()
            val dlOn = Dl.running
            val barOn = nav.current !is Screen.HymnView
            val consume = Modifier.consumeWindowInsets(WindowInsets.navigationBars)
            Column(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(ex.bgTop, ex.bgBottom)))) {
                Box(
                    Modifier
                        .weight(1f)
                        .then(if (playerOn || dlOn || barOn) consume else Modifier)
                ) {
                    AnimatedContent(
                        targetState = nav.current,
                        transitionSpec = {
                            (fadeIn(tween(220)) + slideInVertically(tween(260)) { it / 24 }) togetherWith fadeOut(tween(140))
                        },
                        label = "screens",
                        contentKey = { s ->
                            when (s) {
                                is Screen.HymnView -> "hymn:" + s.lang
                                is Screen.BibleRead -> "bible"
                                is Screen.Compare -> "compare"
                                else -> s
                            }
                        }
                    ) { s -> ScreenHost(s) }
                }
                if (dlOn) Box(if (barOn) consume else Modifier) { DownloadBar(!playerOn && !barOn) }
                if (playerOn) Box(if (barOn) consume else Modifier) { PlayerBar() }
                if (barOn) GlassBottomBar(nav)
            }
        }
        AudioPromptHost()
        AudioLinkHost()
    }
}

@Composable
fun ScreenPage(s: Screen) {
    when (s) {
        Screen.Home -> HomeScreen()
        is Screen.HymnList -> HymnListScreen(s.lang)
        is Screen.HymnView -> HymnScreen(s.lang, s.num)
        is Screen.BibleRead -> BibleReadScreen(s.book, s.chapter, s.verse)
        is Screen.Compare -> CompareScreen(s.book, s.chapter, s.verses)
        Screen.BibleSearch -> BibleSearchScreen()
        Screen.Favorites -> FavoritesScreen()
        Screen.AudioFiles -> AudioFilesScreen()
        Screen.SettingsScreen -> SettingsScreen()
        Screen.About -> AboutScreen()
    }
}

@Composable
private fun drawerColors() = NavigationDrawerItemDefaults.colors(
    selectedContainerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.18f),
    unselectedContainerColor = Color.Transparent,
    selectedIconColor = MaterialTheme.colorScheme.primary,
    unselectedIconColor = MaterialTheme.colorScheme.onSurface,
    selectedTextColor = MaterialTheme.colorScheme.onSurface,
    unselectedTextColor = MaterialTheme.colorScheme.onSurface,
)

@Composable
private fun DrawerItem(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    badge: (@Composable () -> Unit)? = null,
    onClick: () -> Unit,
) {
    val cs = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(16.dp)
    NavigationDrawerItem(
        label = { Text(label) },
        selected = selected,
        icon = { Icon(icon, null) },
        badge = badge,
        onClick = onClick,
        colors = drawerColors(),
        shape = shape,
        modifier = Modifier
            .padding(NavigationDrawerItemDefaults.ItemPadding)
            .then(if (selected) Modifier.border(1.dp, cs.primary.copy(alpha = 0.6f), shape) else Modifier)
    )
}

@Composable
private fun CountPill(n: Int) {
    val cs = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(50)
    Text(
        "$n", fontWeight = FontWeight.Bold, fontSize = 15.sp,
        modifier = Modifier
            .clip(shape)
            .background(Brush.verticalGradient(listOf(cs.primaryContainer, cs.surface)))
            .border(1.dp, cs.primary.copy(alpha = 0.6f), shape)
            .padding(horizontal = 14.dp, vertical = 4.dp)
    )
}

@Composable
fun DrawerContent(nav: Nav, close: () -> Unit) {
    val ex = LocalExtra.current
    val cs = MaterialTheme.colorScheme
    val cur = nav.current
    val ctx = androidx.compose.ui.platform.LocalContext.current
    ModalDrawerSheet(
        drawerShape = RoundedCornerShape(topEnd = 28.dp, bottomEnd = 28.dp),
        drawerContainerColor = ex.bgBottom,
        drawerTonalElevation = 0.dp
    ) {
        Column(
            Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(ex.bgTop, ex.bgBottom)))
                .verticalScroll(rememberScrollState())
        ) {
            HeroBox(height = 190.dp, seed = 77) {
                Column(
                    Modifier.align(Alignment.BottomStart).padding(start = 20.dp, end = 20.dp, bottom = 26.dp).statusBarsPadding(),
                    verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(4.dp)
                ) {
                    Icon(Ico.Book, null, tint = ex.gold, modifier = Modifier.size(34.dp))
                    Text("Baiboly & Fihirana SDA", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                    Text("Mpamorona: Sitraka Nambinintsoa", color = Color(0xD9FFFFFF), fontSize = 13.sp)
                }
            }
            Spacer(Modifier.height(8.dp))
            fun go(s: Screen) { nav.root(s); close() }
            DrawerItem("Fandraisana", Icons.Default.Home, cur == Screen.Home) { go(Screen.Home) }
            SectionTitle("Fihirana", Modifier.padding(horizontal = 24.dp))
            for (l in Repo.langs) {
                DrawerItem(
                    l.name, Ico.Music,
                    (cur as? Screen.HymnList)?.lang == l.code || (cur as? Screen.HymnView)?.lang == l.code,
                    badge = { CountPill(Repo.count(l.code)) }
                ) { go(Screen.HymnList(l.code)) }
            }
            SectionTitle("Baiboly", Modifier.padding(horizontal = 24.dp))
            DrawerItem("Mamaky Baiboly", Ico.Book, cur is Screen.BibleRead) {
                val (b, c) = Prefs.lastBible(); go(Screen.BibleRead(b, c))
            }
            DrawerItem("Fikarohana ao amin'ny Baiboly", Icons.Default.Search, cur == Screen.BibleSearch) { go(Screen.BibleSearch) }
            DrawerItem("Fampitahana Baiboly", Ico.Compare, cur is Screen.Compare) {
                val (b, c) = Prefs.lastBible(); go(Screen.Compare(b, c))
            }
            SectionTitle("Ahy", Modifier.padding(horizontal = 24.dp))
            DrawerItem("Rakitra audio", Ico.Download, cur == Screen.AudioFiles) { go(Screen.AudioFiles) }
            DrawerItem("Tiana sy naoty", Icons.Default.Favorite, cur == Screen.Favorites) { go(Screen.Favorites) }
            DrawerItem(
                "Fanovana (Paramètres)", Icons.Default.Settings, cur == Screen.SettingsScreen,
                badge = { Icon(Icons.Default.KeyboardArrowRight, null, tint = cs.primary) }
            ) { go(Screen.SettingsScreen) }
            DrawerItem("Zarao ny application", Icons.Default.Share, false) { close(); shareApp(ctx) }
            DrawerItem("Momba ny application", Icons.Default.Info, cur == Screen.About) { go(Screen.About) }
            Spacer(Modifier.height(16.dp))
            Text(
                "© Sitraka Nambinintsoa",
                color = ex.gold, fontSize = 13.sp, fontStyle = androidx.compose.ui.text.font.FontStyle.Italic,
                modifier = Modifier.padding(horizontal = 28.dp).navigationBarsPadding()
            )
            Spacer(Modifier.height(12.dp))
        }
    }
}

@Composable
fun PlayerBar() {
    val cs = MaterialTheme.colorScheme
    LaunchedEffect(Audio.key) {
        while (Audio.key.isNotEmpty()) {
            Audio.tick()
            delay(400)
        }
    }
    var drag by remember { mutableStateOf<Float?>(null) }
    Surface(
        color = cs.surface, tonalElevation = 0.dp, shadowElevation = 12.dp,
        shape = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, cs.primary.copy(alpha = 0.35f))
    ) {
        Row(
            Modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (Audio.loading) {
                Box(Modifier.size(48.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(Modifier.size(24.dp), strokeWidth = 2.5.dp)
                }
            } else {
                IconButton(onClick = { Audio.toggle() }) {
                    Icon(if (Audio.playing) Ico.Pause else Icons.Default.PlayArrow, "Play/Pause", tint = cs.primary)
                }
            }
            Column(Modifier.weight(1f)) {
                Text(Audio.title, maxLines = 1, overflow = TextOverflow.Ellipsis, fontWeight = FontWeight.Medium, fontSize = 14.sp)
                val max = if (Audio.duration > 0) Audio.duration.toFloat() else 1f
                Slider(
                    value = (drag ?: Audio.position.toFloat()).coerceIn(0f, max),
                    onValueChange = { drag = it },
                    onValueChangeFinished = { drag?.let { Audio.seekTo(it.toInt()) }; drag = null },
                    valueRange = 0f..max,
                    colors = SliderDefaults.colors(),
                    modifier = Modifier.height(24.dp)
                )
            }
            IconButton(onClick = { Audio.stop() }) { Icon(Icons.Default.Close, "Akatony") }
        }
    }
}
