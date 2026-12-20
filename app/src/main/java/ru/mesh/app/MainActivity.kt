package ru.mesh.app

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.browser.customtabs.CustomTabsIntent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Canvas = Color(0xFFF4F6FB)
private val Navy = Color(0xFF17264A)
private val Blue = Color(0xFF356AE6)
private val Sky = Color(0xFFE7EEFF)
private val Ink = Color(0xFF202A3D)
private val Muted = Color(0xFF7C879B)
private val White = Color.White

class MainActivity : ComponentActivity() {
    private lateinit var meshOAuth: MeshOAuthClient

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        meshOAuth = MeshOAuthClient(this)
        setContent { MeshApp() }
    }

    fun startMeshOAuth() {
        val authorizationIntent = meshOAuth.createAuthorizationIntent()
        if (authorizationIntent == null) {
            openOfficialMeshPortal(this)
            Toast.makeText(this, "OAuth СУДИР ещё не настроен: нужны выданные параметры приложения", Toast.LENGTH_LONG).show()
            return
        }
        startActivityForResult(authorizationIntent, MESH_AUTH_REQUEST)
    }

    @Deprecated("AppAuth result is handled through the activity result callback")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode != MESH_AUTH_REQUEST) return
        if (data == null) {
            Toast.makeText(this, "Вход отменён", Toast.LENGTH_SHORT).show()
            return
        }
        meshOAuth.handleAuthorizationResult(data) { success, message ->
            runOnUiThread {
                Toast.makeText(
                    this,
                    if (success) "Вход выполнен. Токен сохранён защищённо." else (message ?: "Не удалось завершить вход"),
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    override fun onDestroy() {
        if (::meshOAuth.isInitialized) meshOAuth.dispose()
        super.onDestroy()
    }

    companion object {
        private const val MESH_AUTH_REQUEST = 4107
    }
}

@Composable
private fun MeshApp() {
    var redesigned by remember { mutableStateOf(false) }
    if (redesigned) RedesignedMeshApp(onSwitch = { redesigned = false })
    else OriginalMeshApp(onSwitch = { redesigned = true })
}

@Composable
private fun OriginalMeshApp(onSwitch: () -> Unit) {
    var selected by remember { mutableStateOf("Главная") }
    val context = LocalContext.current

    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = Blue,
            secondary = Navy,
            background = Canvas,
            surface = White,
            onPrimary = White,
            onBackground = Ink,
            onSurface = Ink
        )
    ) {
        Scaffold(
            containerColor = Canvas,
            bottomBar = {
                NavigationBar(
                    containerColor = White,
                    contentColor = Muted,
                    tonalElevation = 8.dp
                ) {
                    val tabs = listOf(
                        Triple("Главная", Icons.Default.Home, "Главная"),
                        Triple("Расписание", Icons.Default.CalendarMonth, "Расписание"),
                        Triple("Оценки", Icons.Default.Grade, "Оценки"),
                        Triple("Задания", Icons.Default.Assignment, "Задания"),
                        Triple("Профиль", Icons.Default.Person, "Профиль")
                    )
                    tabs.forEach { (label, icon, key) ->
                        NavigationBarItem(
                            selected = selected == key,
                            onClick = { selected = key },
                            icon = { Icon(icon, contentDescription = label) },
                            label = { Text(label, fontSize = 10.sp, fontWeight = FontWeight.Medium) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = Blue,
                                selectedTextColor = Blue,
                                indicatorColor = Sky,
                                unselectedIconColor = Muted,
                                unselectedTextColor = Muted
                            )
                        )
                    }
                }
            }
        ) { padding ->
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 18.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("МЭШ", color = Navy, fontSize = 27.sp, fontWeight = FontWeight.ExtraBold)
                            Text("ТВОЯ УЧЁБА · В ОДНОМ МЕСТЕ", color = Muted, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            TextButton(onClick = onSwitch) { Text("Новый вид", color = Blue, fontSize = 12.sp) }
                            Box(
                                modifier = Modifier.size(44.dp).background(White, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.NotificationsNone, contentDescription = "Уведомления", tint = Navy)
                            }
                        }
                    }
                }

                item {
                    Box(
                        modifier = Modifier.fillMaxWidth()
                            .background(
                                Brush.linearGradient(listOf(Navy, Color(0xFF304F91), Blue)),
                                RoundedCornerShape(26.dp)
                            )
                            .padding(22.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text(
                                when (selected) {
                                    "Главная" -> "Привет! 👋"
                                    "Расписание" -> "Твой учебный день"
                                    "Оценки" -> "Успехи в учёбе"
                                    "Задания" -> "Всё под контролем"
                                    else -> "Твой профиль"
                                },
                                color = White, fontSize = 25.sp, fontWeight = FontWeight.Bold
                            )
                            Text(
                                when (selected) {
                                    "Главная" -> "Планируй дела и следи за учёбой без лишней суеты."
                                    "Расписание" -> "Открой официальный дневник, чтобы увидеть актуальные уроки."
                                    "Оценки" -> "Проверяй результаты в своём личном кабинете МЭШ."
                                    "Задания" -> "Смотри домашнюю работу и сроки выполнения на портале."
                                    else -> "Подключение аккаунта пока не завершено."
                                },
                                color = Color(0xFFDCE6FF), fontSize = 14.sp, lineHeight = 20.sp
                            )
                            if (selected == "Главная" || selected == "Профиль") {
                                Button(
                                    onClick = { openMesh(context) },
                                    colors = ButtonDefaults.buttonColors(containerColor = White, contentColor = Navy),
                                    shape = RoundedCornerShape(14.dp),
                                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 11.dp)
                                ) {
                                    Icon(Icons.Default.Login, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Text("Открыть вход МЭШ", fontWeight = FontWeight.Bold)
                                    Spacer(Modifier.width(4.dp))
                                    Icon(Icons.Default.ArrowOutward, contentDescription = null, modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }
                }

                item {
                    Text(
                        when (selected) {
                            "Главная" -> "Быстрый доступ"
                            "Расписание" -> "Расписание"
                            "Оценки" -> "Оценки"
                            "Задания" -> "Домашние задания"
                            else -> "Аккаунт"
                        },
                        color = Navy, fontSize = 19.sp, fontWeight = FontWeight.Bold
                    )
                }

                when (selected) {
                    "Главная" -> {
                        item {
                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                QuickCard("Расписание", "Уроки и звонки", Icons.Default.CalendarMonth, Modifier.weight(1f)) { selected = "Расписание" }
                                QuickCard("Оценки", "Твои результаты", Icons.Default.Grade, Modifier.weight(1f)) { selected = "Оценки" }
                            }
                        }
                        item {
                            QuickCard("Домашние задания", "Что нужно выполнить", Icons.Default.MenuBook, Modifier.fillMaxWidth()) { selected = "Задания" }
                        }
                        item { InfoCard("Начни с подключения", "Войди на официальном сайте МЭШ. Страница откроется в безопасной вкладке браузера.") }
                    }
                    "Расписание" -> item { InfoCard("Актуальное расписание", "Данные расписания пока не загружаются напрямую в приложение. Открой официальный портал МЭШ, чтобы посмотреть уроки и изменения.") }
                    "Оценки" -> item { InfoCard("Твои оценки", "Для просмотра актуальных оценок перейди в личный кабинет МЭШ.") }
                    "Задания" -> item { InfoCard("Домашняя работа", "Список заданий и сроки выполнения доступны в официальном дневнике МЭШ.") }
                    else -> {
                        item {
                            InfoCard("Ожидается настройка OAuth СУДИР", "Android-компонент возврата после авторизации и библиотека OAuth подготовлены. Для настоящего входа нужны официальные параметры приложения, согласованный redirect URI и подтверждённый доступ к API МЭШ.")
                        }
                        item {
                            OutlinedButton(
                                onClick = { openMesh(context) },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp)
                            ) {
                                Icon(Icons.Default.OpenInNew, contentDescription = null)
                                Spacer(Modifier.width(8.dp))
                                Text("Открыть официальный вход СУДИР")
                            }
                        }
                    }
                }

                item {
                    Text(
                        "Безопасность: пароль вводится только на официальном сайте МЭШ. Приложение не запрашивает и не сохраняет пароль. Автоматическая синхронизация пока недоступна.",
                        color = Muted, fontSize = 11.sp, lineHeight = 16.sp
                    )
                }
            }
        }
    }
}

private fun openMesh(context: android.content.Context) {
    if (context is MainActivity) {
        context.startMeshOAuth()
    } else {
        openOfficialMeshPortal(context)
    }
}

private fun openOfficialMeshPortal(context: android.content.Context) {
    val uri = Uri.parse("https://school.mos.ru/v3/auth/sudir/login")
    try {
        CustomTabsIntent.Builder()
            .setShowTitle(true)
            .build()
            .launchUrl(context, uri)
    } catch (_: Exception) {
        context.startActivity(Intent(Intent.ACTION_VIEW, uri))
    }
}


@Composable
private fun RedesignedMeshApp(onSwitch: () -> Unit) {
    var selected by remember { mutableStateOf("Главная") }
    val context = LocalContext.current
    val tabs = listOf(
        Triple("Главная", Icons.Default.Home, "Главная"),
        Triple("Расписание", Icons.Default.CalendarMonth, "Расписание"),
        Triple("Оценки", Icons.Default.Grade, "Оценки"),
        Triple("Задания", Icons.Default.Assignment, "Задания"),
        Triple("Профиль", Icons.Default.Person, "Профиль")
    )
    MaterialTheme(colorScheme = lightColorScheme(primary = Color(0xFF6750A4), background = Color(0xFFF7F5FA), surface = Color.White)) {
        Scaffold(
            containerColor = Color(0xFFF7F5FA),
            bottomBar = {
                NavigationBar(containerColor = Color.White) {
                    tabs.forEach { (label, icon, key) ->
                        NavigationBarItem(
                            selected = selected == key,
                            onClick = { selected = key },
                            icon = { Icon(icon, contentDescription = label) },
                            label = { Text(label, fontSize = 10.sp) }
                        )
                    }
                }
            }
        ) { padding ->
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("МЭШ", fontSize = 30.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF282333))
                            Text("МОЯ ШКОЛА", fontSize = 10.sp, letterSpacing = 2.sp, color = Color(0xFF817B8B))
                        }
                        TextButton(onClick = onSwitch) { Text("Оригинал") }
                    }
                }
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(28.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF6750A4))
                    ) {
                        Column(Modifier.padding(22.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text(
                                when (selected) {
                                    "Главная" -> "Всё для учёбы"
                                    "Расписание" -> "Твоё расписание"
                                    "Оценки" -> "Твои результаты"
                                    "Задания" -> "План на сегодня"
                                    else -> "Личный профиль"
                                },
                                color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold
                            )
                            Text(
                                when (selected) {
                                    "Главная" -> "Учебные разделы собраны в одном месте."
                                    "Расписание" -> "Открой официальный дневник, чтобы увидеть актуальные уроки."
                                    "Оценки" -> "Актуальные оценки доступны в личном кабинете МЭШ."
                                    "Задания" -> "Проверяй домашнюю работу на официальном портале."
                                    else -> "Управление подключением и настройками приложения."
                                },
                                color = Color(0xFFE9E2FF), fontSize = 14.sp, lineHeight = 20.sp
                            )
                            if (selected == "Главная" || selected == "Профиль") {
                                Button(
                                    onClick = { openMesh(context) },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Color(0xFF514080)),
                                    shape = RoundedCornerShape(16.dp)
                                ) {
                                    Icon(Icons.Default.Login, contentDescription = null)
                                    Spacer(Modifier.width(8.dp))
                                    Text("Войти в МЭШ")
                                }
                            }
                        }
                    }
                }
                item { Text(when (selected) {
                    "Главная" -> "Разделы"
                    "Расписание" -> "Расписание"
                    "Оценки" -> "Оценки"
                    "Задания" -> "Домашние задания"
                    else -> "Аккаунт"
                }, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color(0xFF282333)) }
                when (selected) {
                    "Главная" -> {
                        item {
                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                NewQuickCard("Расписание", "Уроки и звонки", Icons.Default.CalendarMonth, Modifier.weight(1f)) { selected = "Расписание" }
                                NewQuickCard("Оценки", "Успеваемость", Icons.Default.Grade, Modifier.weight(1f)) { selected = "Оценки" }
                            }
                        }
                        item { NewQuickCard("Домашние задания", "Список и сроки", Icons.Default.MenuBook, Modifier.fillMaxWidth()) { selected = "Задания" } }
                        item { NewInfoCard("Подключение", "Вход выполняется на официальном сайте МЭШ. Автоматическая синхронизация пока не подключена.") }
                    }
                    "Расписание" -> item { NewInfoCard("Актуальное расписание", "Данные пока не загружаются напрямую. Открой официальный портал МЭШ, чтобы посмотреть уроки и изменения.") }
                    "Оценки" -> item { NewInfoCard("Твои оценки", "Для просмотра актуальных оценок перейди в личный кабинет МЭШ.") }
                    "Задания" -> item { NewInfoCard("Домашняя работа", "Список заданий и сроки выполнения доступны в официальном дневнике МЭШ.") }
                    else -> item {
                        NewInfoCard("Подключение аккаунта", "Для полноценной авторизации нужны официальные параметры OAuth СУДИР и подтверждённый доступ к API МЭШ.")
                        OutlinedButton(onClick = { openMesh(context) }, modifier = Modifier.fillMaxWidth()) {
                            Icon(Icons.Default.OpenInNew, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("Открыть официальный вход")
                        }
                    }
                }
                item {
                    Text("Пароль вводится только на официальном сайте. Приложение не запрашивает и не сохраняет пароль.", color = Color(0xFF817B8B), fontSize = 11.sp, lineHeight = 16.sp)
                }
            }
        }
    }
}

@Composable
private fun NewQuickCard(title: String, subtitle: String, icon: androidx.compose.ui.graphics.vector.ImageVector, modifier: Modifier, onClick: () -> Unit) {
    Card(onClick = onClick, modifier = modifier, shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Box(Modifier.size(42.dp).background(Color(0xFFEDE7F8), RoundedCornerShape(14.dp)), contentAlignment = Alignment.Center) {
                Icon(icon, contentDescription = null, tint = Color(0xFF6750A4))
            }
            Text(title, color = Color(0xFF282333), fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Text(subtitle, color = Color(0xFF817B8B), fontSize = 11.sp)
        }
    }
}

@Composable
private fun NewInfoCard(title: String, description: String) {
    Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
        Row(Modifier.padding(18.dp), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.Top) {
            Box(Modifier.size(40.dp).background(Color(0xFFEDE7F8), RoundedCornerShape(13.dp)), contentAlignment = Alignment.Center) {
                Icon(Icons.Default.School, contentDescription = null, tint = Color(0xFF6750A4))
            }
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(title, color = Color(0xFF282333), fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text(description, color = Color(0xFF817B8B), fontSize = 13.sp, lineHeight = 19.sp)
            }
        }
    }
}

@Composable
private fun QuickCard(title: String, subtitle: String, icon: androidx.compose.ui.graphics.vector.ImageVector, modifier: Modifier, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Box(Modifier.size(40.dp).background(Sky, RoundedCornerShape(13.dp)), contentAlignment = Alignment.Center) {
                Icon(icon, contentDescription = null, tint = Blue)
            }
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(title, color = Navy, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                Text(subtitle, color = Muted, fontSize = 11.sp)
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                Icon(Icons.Default.ChevronRight, contentDescription = null, tint = Blue)
            }
        }
    }
}

@Composable
private fun InfoCard(title: String, description: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(Modifier.padding(18.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Box(Modifier.size(38.dp).background(Sky, RoundedCornerShape(12.dp)), contentAlignment = Alignment.Center) {
                Icon(Icons.Default.School, contentDescription = null, tint = Blue)
            }
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(title, color = Navy, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text(description, color = Muted, fontSize = 13.sp, lineHeight = 19.sp)
            }
        }
    }
}
