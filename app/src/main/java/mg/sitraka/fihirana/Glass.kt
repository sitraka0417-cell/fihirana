package mg.sitraka.fihirana

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Carte « verre 3D » : dégradé bleu nuit (ou blanc bleuté en mode clair), liseré lumineux,
 * reflet en haut et lueur colorée autour.
 */
@Composable
fun Modifier.glassCard(
    shape: Shape = RoundedCornerShape(22.dp),
    glow: Boolean = true,
): Modifier {
    val ex = LocalExtra.current
    val base = if (glow) this.shadow(12.dp, shape, ambientColor = ex.glow, spotColor = ex.glow) else this
    return base
        .clip(shape)
        .background(Brush.verticalGradient(listOf(ex.cardTop, ex.cardBottom)))
        .drawBehind {
            // reflet spéculaire sur le tiers supérieur
            drawRect(
                Brush.verticalGradient(
                    listOf(Color.White.copy(alpha = if (ex.dark) 0.08f else 0.55f), Color.Transparent),
                    endY = size.height * 0.45f
                )
            )
        }
        .border(1.dp, Brush.verticalGradient(listOf(ex.rimTop, ex.rimBottom)), shape)
}

/** Gros bouton rond-carré lumineux (clavier numérique). */
@Composable
fun GlowFab(icon: ImageVector, desc: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val cs = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(20.dp)
    Box(
        modifier
            .size(60.dp)
            .shadow(16.dp, shape, ambientColor = cs.primary, spotColor = cs.primary)
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    listOf(lerp(cs.primary, Color.White, 0.35f), cs.primary, lerp(cs.primary, Color.Black, 0.3f))
                )
            )
            .border(1.dp, Brush.verticalGradient(listOf(Color(0xAAFFFFFF), Color(0x1AFFFFFF))), shape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) { Icon(icon, desc, tint = cs.onPrimary, modifier = Modifier.size(26.dp)) }
}

/** Image qui s'estompe vers la couleur de la carte (à droite des cartes de l'accueil). */
@Composable
fun FadeImage(res: Int, modifier: Modifier = Modifier) {
    val ctx = LocalContext.current
    val ex = LocalExtra.current
    val bmp by produceState<ImageBitmap?>(null, res) {
        value = withContext(Dispatchers.IO) { Bg.load(ctx, res) }
    }
    val pic = bmp
    Box(modifier) {
        if (pic != null) {
            Image(bitmap = pic, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.matchParentSize())
        }
        Box(
            Modifier.matchParentSize()
                .background(Brush.horizontalGradient(listOf(ex.cardBottom, ex.cardBottom.copy(alpha = 0.0f))))
        )
    }
}

/** Liseré doré/cyan lumineux le long du bas d'un en-tête. */
fun DrawScope.drawRimSwoosh(gold: Color, cyan: Color) {
    val w = size.width
    val h = size.height
    val y0 = h - 8.dp.toPx()
    val y1 = h - 20.dp.toPx()
    val p = Path().apply {
        moveTo(w * 0.08f, y0)
        quadraticBezierTo(w * 0.5f, y1, w * 0.92f, y0)
    }
    val brush = Brush.horizontalGradient(listOf(Color.Transparent, gold, cyan, Color.Transparent))
    drawPath(p, brush, alpha = 0.22f, style = Stroke(width = 9.dp.toPx(), cap = StrokeCap.Round))
    drawPath(p, brush, style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round))
}

// ------------------------------------------------------------------ barre du bas

@Composable
fun GlassBottomBar(nav: Nav) {
    val ex = LocalExtra.current
    val cur = nav.current
    val sel = when (cur) {
        Screen.Home -> 0
        is Screen.BibleRead, is Screen.Compare, Screen.BibleSearch -> 1
        is Screen.HymnList, is Screen.HymnView -> 2
        else -> 3
    }
    val shape = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp)
    Row(
        Modifier
            .fillMaxWidth()
            .shadow(18.dp, shape, ambientColor = ex.glow, spotColor = ex.glow)
            .clip(shape)
            .background(Brush.verticalGradient(listOf(ex.cardTop, ex.cardBottom)))
            .border(1.dp, Brush.verticalGradient(listOf(ex.rimTop, ex.rimBottom)), shape)
            .navigationBarsPadding()
            .padding(horizontal = 8.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        BarItem("Fandraisana", Icons.Default.Home, sel == 0, Modifier.weight(1f)) { nav.root(Screen.Home) }
        BarItem("Baiboly", Ico.Book, sel == 1, Modifier.weight(1f)) {
            val (b, c) = Prefs.lastBible()
            nav.root(Screen.BibleRead(b, c))
        }
        BarItem("Fihirana", Ico.Music, sel == 2, Modifier.weight(1f)) {
            nav.root(Screen.HymnList(Prefs.lastHymn()?.first ?: "mg"))
        }
        BarItem("Hafa", Icons.Default.Menu, sel == 3, Modifier.weight(1f)) { nav.openDrawer() }
    }
}

@Composable
private fun BarItem(label: String, icon: ImageVector, selected: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val cs = MaterialTheme.colorScheme
    val tint = if (selected) cs.primary else LocalExtra.current.muted
    Column(
        modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            Modifier
                .width(34.dp)
                .height(3.dp)
                .clip(RoundedCornerShape(50))
                .background(if (selected) cs.primary else Color.Transparent)
        )
        Spacer(Modifier.height(5.dp))
        Icon(icon, null, tint = tint, modifier = Modifier.size(26.dp))
        Text(
            label, color = tint, fontSize = 12.sp, maxLines = 1,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
        )
    }
}
