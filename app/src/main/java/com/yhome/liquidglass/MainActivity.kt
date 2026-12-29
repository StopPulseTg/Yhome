package com.yhome.liquidglass

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.LocalTime

private val Night = Color(0xFF080B12)
private val Ice = Color(0xFF9BE9FF)
private val Cyan = Color(0xFF64D9D5)
private val SoftWhite = Color(0xFFF3F7FC)
private val Muted = Color(0xFF9AA8B8)

data class SmartDevice(
    val title: String,
    val room: String,
    val subtitle: String,
    val icon: ImageVector,
    val active: Boolean,
    val controllable: Boolean
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { YHomeApp() }
    }
}

@Composable
fun YHomeApp() {
    var page by remember { mutableStateOf("Дом") }
    var devices by remember {
        mutableStateOf(
            listOf(
                SmartDevice("Основной свет", "Гостиная", "Яркость · 80%", Icons.Default.Lightbulb, true, true),
                SmartDevice("LED-подсветка", "Гостиная", "Цвет · холодный белый", Icons.Default.WbIncandescent, false, true),
                SmartDevice("Розетка ТВ", "Гостиная", "Питание", Icons.Default.Power, true, true),
                SmartDevice("Датчик климата", "Спальня", "22.4° · влажность 46%", Icons.Default.Thermostat, false, false),
                SmartDevice("Выключатель", "Коридор", "Канал 1", Icons.Default.ToggleOn, false, true),
                SmartDevice("Телевизор", "Гостиная", "Ожидает подключения", Icons.Default.Tv, false, true)
            )
        )
    }
    MaterialTheme(colorScheme = darkColorScheme(
        primary = Cyan, secondary = Ice, background = Night, surface = Color(0xFF151C29),
        onBackground = SoftWhite, onSurface = SoftWhite
    )) {
        Box(Modifier.fillMaxSize().background(Night)) {
            AmbientGlow(Modifier.align(Alignment.TopEnd).offset(x = 75.dp, y = (-85).dp))
            AmbientGlow(Modifier.align(Alignment.BottomStart).offset(x = (-100).dp, y = 450.dp), violet = true)
            Scaffold(
                containerColor = Color.Transparent,
                bottomBar = {
                    GlassNavigation(page) { page = it }
                }
            ) { inset ->
                when (page) {
                    "Дом" -> Dashboard(devices, Modifier.padding(inset)) { index ->
                        devices = devices.toMutableList().also { old -> old[index] = old[index].copy(active = !old[index].active) }
                    }
                    "Устройства" -> DeviceList(devices, Modifier.padding(inset)) { index ->
                        devices = devices.toMutableList().also { old -> old[index] = old[index].copy(active = !old[index].active) }
                    }
                    "Сценарии" -> Scenes(Modifier.padding(inset))
                    else -> Settings(Modifier.padding(inset))
                }
            }
        }
    }
}

@Composable
fun AmbientGlow(modifier: Modifier = Modifier, violet: Boolean = false) {
    Box(modifier.size(240.dp).blur(75.dp).background(
        if (violet) Color(0xFF6549C8).copy(alpha = .30f) else Color(0xFF2A9FBD).copy(alpha = .25f),
        CircleShape
    ))
}

@Composable
fun Dashboard(devices: List<SmartDevice>, modifier: Modifier = Modifier, toggle: (Int) -> Unit) {
    Column(modifier.fillMaxSize().padding(horizontal = 20.dp)) {
        Spacer(Modifier.height(20.dp))
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.weight(1f)) {
                Text("Y H O M E", color = Ice, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 3.sp)
                Text("Твой дом.", color = SoftWhite, fontSize = 31.sp, fontWeight = FontWeight.SemiBold)
            }
            Box(Modifier.size(44.dp).glassSurface(CircleShape), contentAlignment = Alignment.Center) {
                Icon(Icons.Default.WbSunny, null, tint = Ice)
            }
        }
        Spacer(Modifier.height(17.dp))
        GlassPanel(Modifier.fillMaxWidth(), radius = 28.dp) {
            Column(Modifier.padding(19.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(8.dp).background(Cyan, CircleShape))
                    Spacer(Modifier.width(8.dp))
                    Text("МОЙ УМНЫЙ ДОМ", color = Muted, fontSize = 10.sp, letterSpacing = 1.8.sp)
                    Spacer(Modifier.weight(1f))
                    Text("DEMO", color = Color(0xFFFFC77A), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(17.dp))
                Text(greeting(), color = SoftWhite, fontSize = 24.sp, fontWeight = FontWeight.Medium)
                Text("Всё нужное — под рукой", color = Muted, fontSize = 13.sp)
                Spacer(Modifier.height(19.dp))
                Row(verticalAlignment = Alignment.Bottom) {
                    Column(Modifier.weight(1f)) {
                        Text("${devices.count { it.controllable && it.active }}", color = SoftWhite, fontSize = 35.sp, fontWeight = FontWeight.Light)
                        Text("устройств активно", color = Muted, fontSize = 11.sp)
                    }
                    Icon(Icons.Default.AutoAwesome, null, tint = Ice, modifier = Modifier.size(27.dp))
                }
                Spacer(Modifier.height(10.dp))
                Text("Демонстрационные состояния · Яндекс пока не подключён", color = Color(0xFFFFC77A), fontSize = 10.sp)
            }
        }
        Spacer(Modifier.height(22.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Пространства", color = SoftWhite, fontSize = 19.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.weight(1f))
            Text("ВСЕ УСТРОЙСТВА", color = Ice, fontSize = 9.sp, letterSpacing = 1.sp)
        }
        Spacer(Modifier.height(12.dp))
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            horizontalArrangement = Arrangement.spacedBy(11.dp),
            verticalArrangement = Arrangement.spacedBy(11.dp),
            contentPadding = PaddingValues(bottom = 20.dp)
        ) {
            items(devices) { device ->
                val index = devices.indexOf(device)
                GlassDeviceCard(device) { if (device.controllable) toggle(index) }
            }
        }
    }
}

@Composable
fun GlassDeviceCard(device: SmartDevice, onClick: () -> Unit) {
    val tint by animateColorAsState(if (device.active) Ice else Muted, label = "deviceTint")
    val glow by animateFloatAsState(if (device.active) 1f else 0f, label = "deviceGlow")
    GlassPanel(Modifier.fillMaxWidth().clickable(enabled = device.controllable, onClick = onClick), radius = 23.dp) {
        Column(Modifier.padding(15.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(39.dp).clip(RoundedCornerShape(14.dp)).background(
                    Brush.linearGradient(listOf(tint.copy(alpha = .22f), Color.White.copy(alpha = .035f)))
                ), contentAlignment = Alignment.Center) {
                    Icon(device.icon, null, tint = tint, modifier = Modifier.size(21.dp))
                }
                Spacer(Modifier.weight(1f))
                if (device.controllable) {
                    Switch(
                        checked = device.active,
                        onCheckedChange = { onClick() },
                        modifier = Modifier.height(26.dp),
                        colors = SwitchDefaults.colors(checkedThumbColor = Night, checkedTrackColor = Cyan, uncheckedTrackColor = Color(0xFF343E4C))
                    )
                } else {
                    Icon(Icons.Default.Sensors, null, tint = Muted, modifier = Modifier.size(18.dp))
                }
            }
            Spacer(Modifier.height(16.dp))
            Text(device.title, color = SoftWhite, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, maxLines = 1)
            Spacer(Modifier.height(3.dp))
            Text(device.room, color = Muted, fontSize = 10.sp)
            Spacer(Modifier.height(8.dp))
            Text(device.subtitle, color = if (device.active) Ice else Muted, fontSize = 10.sp, maxLines = 2)
        }
    }
}

@Composable
fun DeviceList(devices: List<SmartDevice>, modifier: Modifier = Modifier, toggle: (Int) -> Unit) {
    Column(modifier.fillMaxSize().padding(horizontal = 20.dp)) {
        Spacer(Modifier.height(24.dp))
        Text("Устройства", color = SoftWhite, fontSize = 29.sp, fontWeight = FontWeight.SemiBold)
        Text("Все устройства твоего дома", color = Muted, fontSize = 13.sp)
        Spacer(Modifier.height(17.dp))
        devices.forEachIndexed { index, item ->
            GlassPanel(Modifier.fillMaxWidth().padding(bottom = 10.dp), radius = 19.dp) {
                Row(Modifier.padding(13.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(item.icon, null, tint = if (item.active) Ice else Muted, modifier = Modifier.size(25.dp))
                    Spacer(Modifier.width(13.dp))
                    Column(Modifier.weight(1f)) {
                        Text(item.title, color = SoftWhite, fontWeight = FontWeight.Medium, fontSize = 13.sp)
                        Text("${item.room} · ${item.subtitle}", color = Muted, fontSize = 10.sp)
                    }
                    if (item.controllable) Switch(checked = item.active, onCheckedChange = { toggle(index) })
                }
            }
        }
    }
}

@Composable
fun Scenes(modifier: Modifier = Modifier) {
    Column(modifier.fillMaxSize().padding(20.dp)) {
        Spacer(Modifier.height(24.dp))
        Text("Сценарии", color = SoftWhite, fontSize = 29.sp, fontWeight = FontWeight.SemiBold)
        Text("Привычные действия — одним касанием", color = Muted, fontSize = 13.sp)
        Spacer(Modifier.height(18.dp))
        listOf("Кино", "Ночной режим", "Я дома", "Выключить всё").forEachIndexed { i, name ->
            GlassPanel(Modifier.fillMaxWidth().padding(bottom = 11.dp), radius = 20.dp) {
                Row(Modifier.padding(17.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(listOf(Icons.Default.Movie, Icons.Default.NightsStay, Icons.Default.Home, Icons.Default.PowerSettingsNew)[i], null, tint = Ice)
                    Spacer(Modifier.width(13.dp))
                    Text(name, color = SoftWhite, fontWeight = FontWeight.Medium)
                    Spacer(Modifier.weight(1f))
                    Text("ПОЗЖЕ", color = Muted, fontSize = 9.sp, letterSpacing = 1.sp)
                }
            }
        }
        Text("Сценарии станут активными после подключения Яндекса.", color = Muted, fontSize = 11.sp)
    }
}

@Composable
fun Settings(modifier: Modifier = Modifier) {
    Column(modifier.fillMaxSize().padding(20.dp)) {
        Spacer(Modifier.height(24.dp))
        Text("Настройки", color = SoftWhite, fontSize = 29.sp, fontWeight = FontWeight.SemiBold)
        Text("YHome · версия 0.2.0", color = Muted, fontSize = 13.sp)
        Spacer(Modifier.height(18.dp))
        GlassPanel(Modifier.fillMaxWidth(), radius = 20.dp) {
            Column(Modifier.padding(17.dp)) {
                Text("Подключение Яндекса", color = SoftWhite, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(6.dp))
                Text("Не настроено. Для реального управления потребуется OAuth-приложение и безопасная авторизация.", color = Muted, fontSize = 12.sp)
                Spacer(Modifier.height(12.dp))
                Text("СТАТУС: ДЕМО-РЕЖИМ", color = Color(0xFFFFC77A), fontSize = 10.sp, fontWeight = FontWeight.Bold)
            }
        }
        Spacer(Modifier.height(12.dp))
        GlassPanel(Modifier.fillMaxWidth(), radius = 20.dp) {
            Column(Modifier.padding(17.dp)) {
                Text("О приложении", color = SoftWhite, fontWeight = FontWeight.SemiBold)
                Text("Премиальный интерфейс умного дома. Переключатели пока меняют только локальные демонстрационные состояния.", color = Muted, fontSize = 12.sp)
            }
        }
    }
}

@Composable
fun GlassNavigation(selected: String, onSelect: (String) -> Unit) {
    Row(
        Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, bottom = 10.dp)
            .clip(RoundedCornerShape(28.dp))
            .background(Color(0xCC18212D))
            .border(1.dp, Color.White.copy(alpha = .13f), RoundedCornerShape(28.dp))
            .padding(horizontal = 5.dp, vertical = 7.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        listOf("Дом", "Устройства", "Сценарии", "Настройки").forEach { label ->
            val icon = when (label) {
                "Дом" -> Icons.Default.Home
                "Устройства" -> Icons.Default.Devices
                "Сценарии" -> Icons.Default.AutoAwesome
                else -> Icons.Default.Settings
            }
            val active = selected == label
            Column(
                Modifier.weight(1f).clip(RoundedCornerShape(18.dp))
                    .background(if (active) Color.White.copy(alpha = .10f) else Color.Transparent)
                    .clickable { onSelect(label) }.padding(vertical = 7.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(icon, null, tint = if (active) Ice else Muted, modifier = Modifier.size(19.dp))
                Spacer(Modifier.height(3.dp))
                Text(label, color = if (active) SoftWhite else Muted, fontSize = 9.sp)
            }
        }
    }
}

@Composable
fun GlassPanel(
    modifier: Modifier = Modifier,
    radius: androidx.compose.ui.unit.Dp = 22.dp,
    content: @Composable () -> Unit
) {
    val shape = RoundedCornerShape(radius)
    Box(
        modifier.clip(shape)
            .background(Brush.linearGradient(listOf(
                Color(0xB82B394A), Color(0x66303D4C), Color(0x44202B38)
            )))
            .border(1.dp, Brush.linearGradient(listOf(
                Color.White.copy(alpha = .24f), Color.White.copy(alpha = .045f), Ice.copy(alpha = .10f)
            )), shape)
    ) {
        Box(Modifier.fillMaxWidth().height(1.dp).background(
            Brush.horizontalGradient(listOf(Color.Transparent, Color.White.copy(alpha = .28f), Color.Transparent))
        ))
        content()
    }
}

fun greeting(): String = when (LocalTime.now().hour) {
    in 5..11 -> "Доброе утро."
    in 12..17 -> "Добрый день."
    in 18..22 -> "Добрый вечер."
    else -> "Доброй ночи."
}

fun Modifier.glassSurface(
    shape: androidx.compose.ui.graphics.Shape = RoundedCornerShape(16.dp)
): Modifier {
    return this
        .clip(shape)
        .background(
            Brush.linearGradient(
                listOf(
                    Color(0xB82B394A),
                    Color(0x66303D4C),
                    Color(0x44202B38)
                )
            )
        )
        .border(
            1.dp,
            Color.White.copy(alpha = 0.18f),
            shape
        )
}
