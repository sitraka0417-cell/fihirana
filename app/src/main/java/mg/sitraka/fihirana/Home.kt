package mg.sitraka.fihirana

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Calendar

private val DailyRefs = listOf(
    Triple(430, 3, 16), Triple(190, 23, 1), Triple(500, 4, 13), Triple(240, 29, 11), Triple(450, 8, 28),
    Triple(230, 41, 10), Triple(200, 3, 5), Triple(400, 11, 28), Triple(190, 46, 1), Triple(60, 1, 9),
    Triple(450, 12, 2), Triple(550, 1, 7), Triple(190, 121, 1), Triple(480, 2, 20), Triple(580, 11, 1),
    Triple(460, 13, 4), Triple(230, 40, 31), Triple(190, 27, 1), Triple(400, 6, 33), Triple(620, 4, 8),
    Triple(490, 2, 8), Triple(190, 119, 105), Triple(250, 3, 22), Triple(500, 4, 6), Triple(510, 3, 23),
    Triple(590, 1, 5), Triple(600, 5, 7), Triple(660, 21, 4), Triple(330, 6, 8), Triple(190, 34, 8),
    Triple(400, 28, 20),
)

@Composable
fun HomeScreen() {
    val nav = LocalNav.current
    val ex = LocalExtra.current
    val listState = rememberLazyListState()
    val trId = Prefs.bibleTr
    val ref = remember {
        val d = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)
        DailyRefs[d % DailyRefs.size]
    }
    val vod by produceState<Verse?>(null, trId) {
        value = withContext(Dispatchers.IO) { Repo.verse(trId, ref.first, ref.second, ref.third) }
    }
    var pad by remember { mutableStateOf(false) }
    var padLang by remember { mutableStateOf("mg") }

    HeroScreen(
        title = "Baiboly & Fihirana SDA",
        heroHeight = 270.dp,
        image = Bg.hymns[1],
        seed = 5,
        listState = listState,
        heroContent = {
            Column(Modifier.align(Alignment.BottomStart)) {
                Icon(
                    Ico.Book, null, tint = Color.White,
                    modifier = Modifier.padding(start = 22.dp).size(40.dp)
                )
                HeroTitle("Baiboly & Fihirana SDA", "Mpamorona: Sitraka Nambinintsoa")
            }
        },
        actions = { GlassButton(Icons.Default.Search, "Hikaroka") { nav.go(Screen.BibleSearch) } },
        body = {
            item(key = "vod") {
                val v = vod
                val cs = MaterialTheme.colorScheme
                Column(
                    Modifier
                        .padding(16.dp)
                        .fillMaxWidth()
                        .glassCard(RoundedCornerShape(26.dp))
                        .clickable { nav.go(Screen.BibleRead(ref.first, ref.second, ref.third)) }
                        .padding(20.dp)
                ) {
                    Text(
                        "ANDININY ANDRO", color = cs.onPrimary,
                        fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.4.sp,
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(Brush.horizontalGradient(listOf(cs.primary, lerp(cs.primary, Color.Black, 0.25f))))
                            .padding(horizontal = 14.dp, vertical = 6.dp)
                    )
                    Spacer(Modifier.height(14.dp))
                    Row(Modifier.height(IntrinsicSize.Min)) {
                        Box(
                            Modifier
                                .width(3.dp)
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(50))
                                .background(ex.gold)
                        )
                        Spacer(Modifier.width(12.dp))
                        Text(
                            v?.text ?: "…",
                            fontFamily = FontFamily.Serif,
                            fontSize = (18 * Prefs.fontScale).sp,
                            lineHeight = (27 * Prefs.fontScale).sp,
                            fontStyle = FontStyle.Italic,
                            maxLines = 6,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Spacer(Modifier.height(14.dp))
                    Text(
                        "${Repo.bookName(trId, ref.first)} ${ref.second}:${ref.third}",
                        color = ex.gold, fontWeight = FontWeight.Bold, fontSize = 14.sp,
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(ex.gold.copy(alpha = 0.16f))
                            .padding(horizontal = 14.dp, vertical = 6.dp)
                    )
                }
            }
            item(key = "resume") {
                val lh = Prefs.lastHymn()
                val lb = Prefs.lastBible()
                Column(Modifier.padding(horizontal = 16.dp)) {
                    SectionTitle("Tohizo", Modifier.padding(horizontal = 0.dp))
                    Row(Modifier.height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        ResumeCard(
                            Ico.Book, "Baiboly",
                            "${Repo.bookName(trId, lb.first)} ${lb.second}",
                            MaterialTheme.colorScheme.primary,
                            Modifier.weight(1f).fillMaxHeight()
                        ) { nav.go(Screen.BibleRead(lb.first, lb.second)) }
                        val h = lh?.let { Repo.hymn(it.first, it.second) }
                        ResumeCard(
                            Ico.Music, "Fihirana",
                            if (h != null) "${h.num} · ${h.title}" else "Mbola tsy nisy",
                            ex.gold,
                            Modifier.weight(1f).fillMaxHeight()
                        ) { if (h != null) nav.go(Screen.HymnView(h.lang, h.num)) else nav.go(Screen.HymnList("mg")) }
                    }
                }
            }
            item(key = "hymns") {
                Column(Modifier.padding(horizontal = 16.dp)) {
                    SectionTitle("Fihirana", Modifier.padding(horizontal = 0.dp))
                    for (l in Repo.langs) {
                        LangRow(l, Modifier.padding(bottom = 10.dp), { nav.go(Screen.HymnList(l.code)) }) {
                            padLang = l.code; pad = true
                        }
                    }
                }
            }
            item(key = "bible") {
                Column(Modifier.padding(horizontal = 16.dp)) {
                    SectionTitle("Baiboly", Modifier.padding(horizontal = 0.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Tile(Ico.Book, "Mamaky", Modifier.weight(1f)) { nav.go(Screen.BibleRead(lb0().first, lb0().second)) }
                        Tile(Icons.Default.Search, "Hikaroka", Modifier.weight(1f)) { nav.go(Screen.BibleSearch) }
                        Tile(Ico.Compare, "Hampitaha", Modifier.weight(1f)) { nav.go(Screen.Compare(lb0().first, lb0().second)) }
                        Tile(Icons.Default.Favorite, "Tiana", Modifier.weight(1f)) { nav.go(Screen.Favorites) }
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        Repo.trs.joinToString("  ·  ") { it.short },
                        color = ex.muted, fontSize = 12.sp, modifier = Modifier.padding(top = 10.dp, start = 4.dp)
                    )
                }
            }
        }
    )
    if (pad) {
        val max = Repo.hymnList(padLang).maxOfOrNull { it.num } ?: 1
        NumberPadDialog(
            title = Repo.langs.firstOrNull { it.code == padLang }?.name ?: "",
            max = max,
            exists = { Repo.hymn(padLang, it) != null },
            onDismiss = { pad = false },
            onGo = { pad = false; nav.go(Screen.HymnView(padLang, it)) }
        )
    }
}

private fun lb0(): Pair<Int, Int> = Prefs.lastBible()

@Composable
private fun ResumeCard(
    icon: ImageVector, label: String, value: String, accent: Color,
    modifier: Modifier, onClick: () -> Unit,
) {
    val cs = MaterialTheme.colorScheme
    val boxShape = RoundedCornerShape(14.dp)
    Row(
        modifier
            .glassCard(RoundedCornerShape(22.dp), glow = false)
            .clickable(onClick = onClick)
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier
                .size(46.dp)
                .shadow(8.dp, boxShape, ambientColor = accent, spotColor = accent)
                .clip(boxShape)
                .background(Brush.verticalGradient(listOf(lerp(accent, Color.White, 0.3f), lerp(accent, Color.Black, 0.25f)))),
            contentAlignment = Alignment.Center
        ) { Icon(icon, null, tint = Color.White, modifier = Modifier.size(26.dp)) }
        Column(Modifier.weight(1f).padding(horizontal = 10.dp)) {
            Text(label, color = LocalExtra.current.muted, fontSize = 12.sp)
            Text(value, fontWeight = FontWeight.Bold, maxLines = 2, overflow = TextOverflow.Ellipsis, fontSize = 14.sp)
        }
        Icon(Icons.Default.KeyboardArrowRight, null, tint = cs.primary)
    }
}

@Composable
private fun LangRow(l: HymnLang, modifier: Modifier, onOpen: () -> Unit, onPad: () -> Unit) {
    val cs = MaterialTheme.colorScheme
    val badge = RoundedCornerShape(14.dp)
    val tone = heroColorFor(l.code)
    Box(
        modifier
            .fillMaxWidth()
            .glassCard(RoundedCornerShape(24.dp))
            .clickable(onClick = onOpen)
    ) {
        Box(Modifier.matchParentSize(), contentAlignment = Alignment.CenterEnd) {
            FadeImage(Bg.hymn(l.code, 0), Modifier.fillMaxHeight().fillMaxWidth(0.62f))
        }
        Row(
            Modifier.fillMaxWidth().padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                Modifier
                    .size(52.dp)
                    .shadow(8.dp, badge, ambientColor = tone, spotColor = tone)
                    .clip(badge)
                    .background(Brush.verticalGradient(listOf(lerp(tone, Color.White, 0.25f), lerp(tone, Color.Black, 0.3f))))
                    .border(1.dp, Brush.verticalGradient(listOf(Color(0x99FFFFFF), Color(0x11FFFFFF))), badge),
                contentAlignment = Alignment.Center
            ) { Text(l.short, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp) }
            Column(Modifier.weight(1f).padding(horizontal = 14.dp)) {
                Text(l.name, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                Text("${Repo.count(l.code)} hira", color = LocalExtra.current.muted, fontSize = 14.sp)
            }
            Box(
                Modifier
                    .size(44.dp)
                    .glassCard(RoundedCornerShape(14.dp), glow = false)
                    .clickable(onClick = onPad),
                contentAlignment = Alignment.Center
            ) { Icon(Ico.Dialpad, "Laharana", tint = cs.primary, modifier = Modifier.size(22.dp)) }
        }
    }
}

@Composable
private fun Tile(icon: ImageVector, label: String, modifier: Modifier, onClick: () -> Unit) {
    val cs = MaterialTheme.colorScheme
    Column(
        modifier
            .aspectRatio(0.9f)
            .glassCard(RoundedCornerShape(20.dp), glow = false)
            .clickable(onClick = onClick)
            .padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(icon, null, tint = cs.primary, modifier = Modifier.size(28.dp))
        Spacer(Modifier.height(8.dp))
        Text(label, fontSize = 12.sp, fontWeight = FontWeight.Medium, maxLines = 1)
    }
}
