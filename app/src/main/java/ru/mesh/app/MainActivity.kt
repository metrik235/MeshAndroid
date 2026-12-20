package ru.mesh.app

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Paper = Color(0xFFF5F5F5)
private val Ink = Color(0xFF171717)
private val Muted = Color(0xFF777777)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MeshApp() }
    }
}

@Composable
private fun MeshApp() {
    var selected by remember { mutableStateOf("Главная") }
    val context = LocalContext.current
    MaterialTheme(colorScheme = lightColorScheme(
        primary = Ink, background = Paper, surface = Color.White,
        onPrimary = Color.White, onBackground = Ink, onSurface = Ink
    )) {
        Scaffold(
            containerColor = Paper,
            bottomBar = {
                NavigationBar(containerColor = Color.White) {
                    val tabs = listOf(
                        "Главная" to Icons.Default.Home,
                        "Расписание" to Icons.Default.CalendarMonth,
                        "Оценки" to Icons.Default.Grade,
                        "Задания" to Icons.Default.CheckCircle,
                        "Профиль" to Icons.Default.Person
                    )
                    tabs.forEach { (name, icon) ->
                        NavigationBarItem(
                            selected = selected == name,
                            onClick = { selected = name },
                            icon = { Icon(icon, contentDescription = name) },
                            label = { Text(name, fontSize = 10.sp) }
                        )
                    }
                }
            }
        ) { padding ->
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("МэШ", fontSize = 30.sp, fontWeight = FontWeight.Bold)
                            Text("Московская электронная школа", color = Muted, fontSize = 13.sp)
                        }
                        Icon(Icons.Default.AccountCircle, null, modifier = Modifier.size(36.dp))
                    }
                }
                item { Text(selected, fontSize = 24.sp, fontWeight = FontWeight.Bold) }
                when (selected) {
                    "Главная" -> {
                        item { InfoCard("Добро пожаловать!", "Твои школьные дела — в одном месте.") }
                        item { InfoCard("Сегодня", "Открой официальный портал, чтобы посмотреть актуальные школьные данные.") }
                    }
                    "Расписание" -> item { InfoCard("Расписание", "Актуальное расписание доступно в официальном портале МЭШ.") }
                    "Оценки" -> item { InfoCard("Оценки", "Актуальные оценки доступны в официальном портале МЭШ.") }
                    "Задания" -> item { InfoCard("Домашние задания", "Проверь задания и сроки выполнения на официальном портале.") }
                    else -> item { InfoCard("Профиль", "Данные профиля доступны после входа на официальный портал МЭШ.") }
                }
                item {
                    Button(
                        onClick = { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://school.mos.ru/"))) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Ink)
                    ) {
                        Icon(Icons.Default.OpenInNew, null)
                        Spacer(Modifier.width(8.dp))
                        Text("Открыть официальный портал МЭШ")
                    }
                }
                item {
                    Text("Приложение не запрашивает пароль и не получает школьные данные самостоятельно.",
                        color = Muted, fontSize = 12.sp)
                }
            }
        }
    }
}

@Composable
private fun InfoCard(title: String, description: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(title, fontWeight = FontWeight.Bold, fontSize = 18.sp)
            Text(description, color = Muted, fontSize = 14.sp)
        }
    }
}
