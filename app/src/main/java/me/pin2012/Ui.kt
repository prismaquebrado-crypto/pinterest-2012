package me.pin2012
import androidx.compose.material.Text
import androidx.compose.material.Icon
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.foundation.lazy.staggeredgrid.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.*
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.*
import androidx.compose.material.icons.filled.Group
import coil.compose.AsyncImage
import android.content.Intent
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.*

val PRed = Color(0xFFCB2027); val Line = Color(0xFFBDBDBD)
val RedTop = Brush.verticalGradient(listOf(Color(0xFFEE3A42), Color(0xFFC8141C)))
val LightBar = Brush.verticalGradient(listOf(Color.White, Color(0xFFE4E4E4)))
val DarkBar = Brush.verticalGradient(listOf(Color(0xFF4A4A4A), Color(0xFF151515)))
val Script = FontFamily.Cursive

@Composable fun Logo(c: Color) = Text("Pinterest", color = c, fontFamily = Script, fontWeight = FontWeight.Bold, fontSize = 30.sp)

@Composable fun Header(red: Boolean, left: @Composable () -> Unit = {}, right: @Composable () -> Unit = {}) {
    Box(Modifier.fillMaxWidth().height(50.dp).background(if (red) RedTop else LightBar).drawBehind {
        if (!red) drawLine(Line, Offset(0f, size.height), Offset(size.width, size.height), 2f) }.padding(horizontal = 8.dp)) {
        Box(Modifier.align(Alignment.CenterStart)) { left() }
        Box(Modifier.align(Alignment.Center)) { Logo(if (red) Color.White else PRed) }
        Box(Modifier.align(Alignment.CenterEnd)) { right() }
    }
}
@Composable fun SquareBtn(icon: ImageVector) = Box(Modifier.size(width = 52.dp, height = 34.dp).clip(RoundedCornerShape(6.dp))
    .background(LightBar).border(1.dp, Line, RoundedCornerShape(6.dp)), contentAlignment = Alignment.Center) { Icon(icon, null, tint = Color.Gray) }
@Composable fun Pill(text: String, bold: Boolean = false, modifier: Modifier = Modifier, onClick: () -> Unit = {}) =
    Box(modifier.clip(RoundedCornerShape(8.dp)).background(LightBar).border(1.dp, Line, RoundedCornerShape(8.dp)).clickable { onClick() }
        .padding(horizontal = 14.dp, vertical = 9.dp)) { Text(text, color = Color(0xFF555555), fontWeight = FontWeight.Bold, fontSize = 15.sp) }

@Composable fun TabBar(dark: Boolean, sel: String, set: (String) -> Unit) {
    val items = listOf("Following", "Popular", "cam", "Activity", "Profile")
    Row(Modifier.fillMaxWidth().height(58.dp).background(if (dark) DarkBar else LightBar)) {
        items.forEach { n ->
            val on = n == sel; val cam = n == "cam"
            val ic = when (n) { "Following" -> Icons.Default.Group; "Popular" -> if (dark) Icons.Default.Favorite else Icons.Default.GridView
                "cam" -> Icons.Default.PhotoCamera; "Activity" -> if (dark) Icons.Default.GridView else Icons.Default.PushPin; else -> Icons.Default.Person }
            val label = when (n) { "Popular" -> if (dark) "Popular" else "Explore"; "Activity" -> if (dark) "Activity" else "News"; else -> n }
            val tint = when { cam && dark -> Color.White; on && dark && n == "Popular" -> Color(0xFF4FA3E8); on -> PRed; else -> if (dark) Color(0xFFAAAAAA) else Color(0xFF999999) }
            Column(Modifier.weight(1f).fillMaxHeight().then(if (cam && dark) Modifier.background(PRed) else if (on && dark) Modifier.background(Color(0x33FFFFFF)) else Modifier)
                .clickable { set(n) }, horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                Icon(ic, null, tint = tint, modifier = Modifier.size(28.dp))
                if (!cam) Text(label, fontSize = 11.sp, color = if (on && !dark) Color.Black else if (dark) Color(0xFFCCCCCC) else Color(0xFF999999),
                    fontWeight = if (on) FontWeight.Bold else FontWeight.Normal)
            }
        }
    }
}

fun ago(sec: Long): String { val d = System.currentTimeMillis() / 1000 - sec
    return when { d < 3600 -> "${maxOf(1, d / 60)} minutes ago"; d < 86400 -> "${d / 3600} hours ago"; else -> "${d / 86400} days ago" } }

@Composable fun App(hasPerm: Boolean, ask: () -> Unit) {
    val ctx = LocalContext.current
    if (!hasPerm) { Column(Modifier.fillMaxSize().background(PRed), Arrangement.Center, Alignment.CenterHorizontally) {
        Logo(Color.White); Spacer(Modifier.height(12.dp)); Text("Suas fotos viram pins", color = Color.White, fontSize = 16.sp)
        Spacer(Modifier.height(24.dp)); Pill("Permitir fotos", onClick = ask) }; return }
    var tab by remember { mutableStateOf("Popular") }
    var pin by remember { mutableStateOf<Pin?>(null) }
    var pins by remember { mutableStateOf(listOf<Pin>()) }
    var likes by remember { mutableStateOf(Media.likes(ctx)) }
    LaunchedEffect(Unit) { pins = withContext(Dispatchers.IO) { Media.load(ctx) } }
    val boards = remember(pins) { Media.boards(pins) }
    val dark = tab != "Profile" && pin == null
    Column(Modifier.fillMaxSize().background(Color.White).statusBarsPadding()) {
        Box(Modifier.weight(1f)) {
            val p = pin
            when {
                p != null -> PinScreen(p, p.id.toString() in likes, {
                    val k = p.id.toString(); likes = if (k in likes) likes - k else likes + k; Media.saveLikes(ctx, likes) }) { pin = null }
                tab == "Profile" -> ProfileScreen(pins, boards, likes.size)
                tab == "Activity" -> Column { Header(true); BoardsGrid(boards) }
                else -> Column { Header(true); Grid(if (tab == "Following") pins.filter { it.id.toString() in likes } else pins) { pin = it } }
            }
        }
        TabBar(dark, if (pin != null) "Popular" else tab) {
            if (it == "cam") ctx.startActivity(Intent(android.provider.MediaStore.INTENT_ACTION_STILL_IMAGE_CAMERA))
            else { pin = null; tab = it } }
    }
}

@Composable fun Grid(pins: List<Pin>, open: (Pin) -> Unit) =
    LazyVerticalStaggeredGrid(StaggeredGridCells.Fixed(3), Modifier.fillMaxSize().background(Color.White),
        contentPadding = PaddingValues(8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalItemSpacing = 8.dp) {
        items(pins.size) { i -> Box(Modifier.border(1.dp, Color(0xFFD5D5D5)).background(Color.White).padding(3.dp).clickable { open(pins[i]) }) {
            AsyncImage(pins[i].uri, null, Modifier.fillMaxWidth().aspectRatio(pins[i].ratio), contentScale = ContentScale.Crop) } } }

@Composable fun PinScreen(p: Pin, liked: Boolean, toggleLike: () -> Unit, back: () -> Unit) {
    val ctx = LocalContext.current
    var toast by remember { mutableStateOf(false) }
    LaunchedEffect(toast) { if (toast) { delay(1200); toast = false } }
    Column(Modifier.fillMaxSize().background(Color.White).verticalScroll(rememberScrollState())) {
        Header(false, left = { Pill("Back", onClick = back) })
        Box { AsyncImage(p.uri, null, Modifier.fillMaxWidth(), contentScale = ContentScale.FillWidth)
            if (toast) Box(Modifier.align(Alignment.Center).clip(RoundedCornerShape(14.dp)).background(Color(0xDD000000)).padding(horizontal = 36.dp, vertical = 30.dp)) {
                Text("Repinned!", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 20.sp) } }
        Column(Modifier.padding(10.dp)) {
            Text("Photo ${p.id}", fontSize = 20.sp)
            Text("${ago(p.date)} from ${p.album}", color = Color.Gray, fontSize = 20.sp)
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Pill("Repin") { toast = true }; Pill(if (liked) "♥ Liked" else "♥ Like", onClick = toggleLike); Spacer(Modifier.weight(1f))
                Pill("More...") { ctx.startActivity(Intent.createChooser(Intent(Intent.ACTION_SEND).apply { type = "image/*"
                    putExtra(Intent.EXTRA_STREAM, p.uri); addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION) }, null)) } }
        }
    }
}

@Composable fun BoardsGrid(boards: List<Board>) =
    LazyVerticalGrid(GridCells.Fixed(2), Modifier.fillMaxSize().background(Color(0xFFD0D0D0)), contentPadding = PaddingValues(10.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        items(boards.size) { i -> val b = boards[i]
            Column(Modifier.border(1.dp, Line, RoundedCornerShape(3.dp)).background(Color(0xFFF7F7F7)).padding(8.dp)) {
                Text(b.name, fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold, fontSize = 15.sp, maxLines = 1)
                Spacer(Modifier.height(6.dp))
                AsyncImage(b.pins[0].uri, null, Modifier.fillMaxWidth().aspectRatio(1.05f).border(1.dp, Line), contentScale = ContentScale.Crop)
                Spacer(Modifier.height(4.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) { repeat(4) { k ->
                    AsyncImage(b.pins.getOrNull(k + 1)?.uri, null, Modifier.weight(1f).aspectRatio(1f).background(Color(0xFFDDDDDD)), contentScale = ContentScale.Crop) } }
            } }
    }

@Composable fun ProfileScreen(pins: List<Pin>, boards: List<Board>, likes: Int) {
    Column(Modifier.fillMaxSize().background(Color(0xFFD0D0D0))) {
        Header(false, left = { SquareBtn(Icons.Default.Settings) }, right = { SquareBtn(Icons.Default.PersonAdd) })
        Row(Modifier.fillMaxWidth().background(Color(0xFFEDEDED)).padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
            AsyncImage(pins.firstOrNull()?.uri, null, Modifier.size(64.dp).clip(RoundedCornerShape(6.dp)).background(Color.Gray), contentScale = ContentScale.Crop)
            Spacer(Modifier.width(10.dp))
            Column { Text("Eu", fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold, fontSize = 24.sp)
                Row { Pill("${pins.size} Photos"); Pill("${boards.size} Albums") } }
        }
        Row(Modifier.fillMaxWidth().background(Color(0xFFE2E2E2)).height(46.dp).drawBehind { drawLine(Line, Offset(0f, size.height), Offset(size.width, size.height), 2f) }) {
            listOf("${boards.size}" to "Boards", "${pins.size}" to "Pins", "$likes" to "Likes").forEachIndexed { i, (n, l) ->
                Box(Modifier.weight(1f).fillMaxHeight().background(if (i == 0) Color(0xFFD0D0D0) else Color.Transparent), contentAlignment = Alignment.Center) {
                    Text("$n $l", color = Color(0xFF555555), fontSize = 16.sp, fontWeight = FontWeight.Medium, textAlign = TextAlign.Center) } }
        }
        BoardsGrid(boards)
    }
}
