package com.example.pixelos26

import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.drawable.Drawable
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Widgets
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import kotlinx.coroutines.delay

data class LaunchApp(val label: String, val packageName: String, val icon: Drawable)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = android.graphics.Color.TRANSPARENT
        window.navigationBarColor = android.graphics.Color.TRANSPARENT
        window.decorView.systemUiVisibility =
            (android.view.View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                    or android.view.View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                    or android.view.View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                    or android.view.View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR)
        val apps = loadApps()
        setContent { LauncherScreen(apps) }
    }

    @Suppress("DEPRECATION")
    private fun loadApps(): List<LaunchApp> {
        val intent = Intent(Intent.ACTION_MAIN, null).addCategory(Intent.CATEGORY_LAUNCHER)
        return packageManager.queryIntentActivities(intent, PackageManager.MATCH_ALL)
            .mapNotNull { info ->
                val activity = info.activityInfo ?: return@mapNotNull null
                if (activity.packageName == packageName) return@mapNotNull null
                LaunchApp(
                    info.loadLabel(packageManager).toString(),
                    activity.packageName,
                    info.loadIcon(packageManager)
                )
            }
            .distinctBy { it.packageName }
            .sortedBy { it.label.lowercase() }
    }
}

@Composable
private fun LauncherScreen(apps: List<LaunchApp>) {
    val context = LocalContext.current
    var drawer by remember { mutableStateOf(false) }
    var query by remember { mutableStateOf("") }
    var clock by remember { mutableStateOf("9:41") }

    LaunchedEffect(Unit) {
        while (true) {
            val now = java.text.SimpleDateFormat("H:mm", java.util.Locale.getDefault())
                .format(java.util.Date())
            clock = now
            delay(15_000)
        }
    }

    val bg = Brush.linearGradient(
        listOf(Color(0xFF182B48), Color(0xFF536B8B), Color(0xFFB8C6D9), Color(0xFFE7DDE0))
    )
    val shown = apps.filter { it.label.contains(query, ignoreCase = true) }

    Box(
        Modifier.fillMaxSize().background(bg)
            .pointerInput(Unit) {
                var total = 0f
                detectVerticalDragGestures(
                    onVerticalDrag = { _, amount -> total += amount },
                    onDragEnd = {
                        if (total < -45) drawer = true
                        if (total > 45) drawer = false
                        total = 0f
                    }
                )
            }
    ) {
        // Soft glass-like decorative shapes
        Box(Modifier.offset(x = 190.dp, y = 110.dp).size(230.dp)
            .blur(42.dp).background(Color.White.copy(alpha = .20f), CircleShape))
        Box(Modifier.offset(x = (-55).dp, y = 420.dp).size(210.dp)
            .blur(48.dp).background(Color(0xFF8DA8C7).copy(alpha = .35f), CircleShape))

        Column(
            Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding()
                .padding(horizontal = 22.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Пятница, 4 декабря", color = Color.White, fontSize = 14.sp,
                    fontWeight = FontWeight.Medium)
                Text("●  Wi-Fi  ▰", color = Color.White, fontSize = 12.sp)
            }
            Spacer(Modifier.height(24.dp))
            Text(clock, color = Color.White, fontSize = 64.sp, fontWeight = FontWeight.Light)
            Text("Добро пожаловать", color = Color.White.copy(.9f), fontSize = 15.sp)
            Spacer(Modifier.height(30.dp))

            val homeApps = apps.take(16)
            LazyVerticalGrid(
                columns = GridCells.Fixed(4),
                modifier = Modifier.weight(1f, fill = false).fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp),
                userScrollEnabled = false
            ) {
                items(homeApps) { app -> AppTile(app) { launch(context, app) } }
            }

            Spacer(Modifier.weight(1f))
            Row(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(30.dp))
                    .background(Color.White.copy(alpha = .24f))
                    .padding(horizontal = 12.dp, vertical = 13.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                apps.takeLast(4).forEach { app ->
                    AppIcon(app) { launch(context, app) }
                }
                Box(
                    Modifier.size(52.dp).clip(CircleShape)
                        .background(Color.White.copy(.24f)).clickable { drawer = true },
                    contentAlignment = Alignment.Center
                ) { Icon(Icons.Default.Widgets, null, tint = Color.White, modifier = Modifier.size(27.dp)) }
            }
            Spacer(Modifier.height(14.dp))
            Text("Проведите вверх, чтобы открыть приложения",
                color = Color.White.copy(.85f), fontSize = 11.sp)
        }

        AnimatedVisibility(
            visible = drawer,
            enter = fadeIn(), exit = fadeOut()
        ) {
            Column(
                Modifier.fillMaxSize().background(Color(0xF2E9EDF3))
                    .statusBarsPadding().navigationBarsPadding().padding(18.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Библиотека приложений", fontSize = 23.sp,
                        fontWeight = FontWeight.SemiBold, color = Color(0xFF20232A),
                        modifier = Modifier.weight(1f))
                    Text("Готово", color = Color(0xFF3569B8),
                        modifier = Modifier.clickable { drawer = false })
                }
                Spacer(Modifier.height(16.dp))
                OutlinedTextField(
                    value = query, onValueChange = { query = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("Поиск") },
                    leadingIcon = { Icon(Icons.Default.Search, null) },
                    singleLine = true,
                    shape = RoundedCornerShape(18.dp)
                )
                Spacer(Modifier.height(12.dp))
                LazyVerticalGrid(
                    columns = GridCells.Fixed(4),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(shown) { app ->
                        AppTile(app) {
                            launch(context, app)
                            drawer = false
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AppTile(app: LaunchApp, onClick: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable(onClick = onClick).width(66.dp)) {
        AppIcon(app, onClick)
        Spacer(Modifier.height(5.dp))
        Text(app.label, color = Color.White, fontSize = 10.sp,
            maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun AppIcon(app: LaunchApp, onClick: () -> Unit) {
    val context = LocalContext.current
    val drawable = remember(app.packageName) {
        app.icon.toBitmapDrawable(context.resources)
    }
    androidx.compose.foundation.Image(
        painter = androidx.compose.ui.graphics.painter.BitmapPainter(drawable),
        contentDescription = app.label,
        modifier = Modifier.size(52.dp).clip(RoundedCornerShape(15.dp))
            .clickable(onClick = onClick)
    )
}

private fun Drawable.toBitmapDrawable(resources: android.content.res.Resources): androidx.compose.ui.graphics.ImageBitmap {
    val width = if (intrinsicWidth > 0) intrinsicWidth else 96
    val height = if (intrinsicHeight > 0) intrinsicHeight else 96
    val bitmap = android.graphics.Bitmap.createBitmap(width, height, android.graphics.Bitmap.Config.ARGB_8888)
    val canvas = android.graphics.Canvas(bitmap)
    setBounds(0, 0, canvas.width, canvas.height)
    draw(canvas)
    return bitmap.asImageBitmap()
}

private fun launch(context: android.content.Context, app: LaunchApp) {
    val intent = context.packageManager.getLaunchIntentForPackage(app.packageName)
    if (intent != null) context.startActivity(intent)
}
