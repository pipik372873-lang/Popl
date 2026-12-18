package com.example.`3pf`

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

data class AuditIssue(
    val category: String,
    val severity: String,
    val title: String,
    val description: String
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    AppScreen3pf()
                }
            }
        }
    }
}

@Composable
fun AppScreen3pf() {
    var urlInput by remember { mutableStateOf("https://") }
    var isLoading by remember { mutableStateOf(false) }
    var issues by remember { mutableStateOf<List<AuditIssue>>(emptyList()) }
    val coroutineScope = rememberCoroutineScope()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "3pf",
            fontSize = 28.sp,
            fontWeight = FontWeight.ExtraBold,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        OutlinedTextField(
            value = urlInput,
            onValueChange = { urlInput = it },
            label = { Text("Введите URL сайта") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        Button(
            onClick = {
                isLoading = true
                coroutineScope.launch {
                    delay(2000)
                    issues = listOf(
                        AuditIssue(
                            "UI / Верстка",
                            "Критично",
                            "Наложение текста на мобильном экране",
                            "В блоке Hero заголовок H1 перекрывает кнопку CTA при ширине 360px."
                        ),
                        AuditIssue(
                            "Консоль / JS",
                            "Важно",
                            "Uncaught TypeError в main.js",
                            "Ошибка при инициализации слайдера на строке 42."
                        ),
                        AuditIssue(
                            "SEO",
                            "Совет",
                            "Отсутствует meta description",
                            "Добавьте описание страницы длиной 120–160 символов для поисковиков."
                        )
                    )
                    isLoading = false
                }
            },
            enabled = !isLoading && urlInput.length > 8,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
        ) {
            Text(if (isLoading) "Анализируем..." else "Разобрать по полочкам")
        }

        Spacer(modifier = Modifier.height(20.dp))

        if (isLoading) {
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(issues) { issue ->
                    IssueCard(issue)
                }
            }
        }
    }
}

@Composable
fun IssueCard(issue: AuditIssue) {
    val badgeColor = when (issue.severity) {
        "Критично" -> Color(0xFFFFCDD2)
        "Важно" -> Color(0xFFFFE0B2)
        else -> Color(0xFFBBDEFB)
    }
    val textColor = when (issue.severity) {
        "Критично" -> Color(0xFFB71C1C)
        "Важно" -> Color(0xFFE65100)
        else -> Color(0xFF0D47A1)
    }

    Card(
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = issue.category,
                    fontSize = 12.sp,
                    color = Color.Gray,
                    fontWeight = FontWeight.Medium
                )
                Box(
                    modifier = Modifier
                        .background(badgeColor, RoundedCornerShape(6.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = issue.severity,
                        color = textColor,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = issue.title,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = issue.description,
                fontSize = 14.sp,
                color = Color.DarkGray
            )
        }
    }
}
