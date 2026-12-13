package ru.mesh.companion

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ru.mesh.companion.data.MeshRepository
import ru.mesh.companion.data.MeshSnapshot

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            MeshScreen()
        }
    }
}

@Composable
fun MeshScreen() {
    val context = androidx.compose.ui.platform.LocalContext.current

    var snapshot by remember {
        mutableStateOf<MeshSnapshot?>(null)
    }

    var loading by remember {
        mutableStateOf(true)
    }

    LaunchedEffect(Unit) {
        snapshot = runCatching {
            MeshRepository(context).loadSnapshot()
        }.getOrNull()

        loading = false
    }

    MaterialTheme {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = Color(0xFF101722)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp)
            ) {
                Text(
                    text = "мэш",
                    color = Color.White,
                    fontSize = 32.sp
                )

                Text(
                    text = "расписание и оценки",
                    color = Color(0xFFADB8CA),
                    fontSize = 14.sp
                )

                Spacer(modifier = Modifier.height(24.dp))

                when {
                    loading -> {
                        Text(
                            text = "загрузка...",
                            color = Color.White
                        )
                    }

                    snapshot == null -> {
                        Text(
                            text = "данные пока недоступны",
                            color = Color.White
                        )
                    }

                    else -> {
                        Text(
                            text = "расписание",
                            color = Color.White,
                            fontSize = 22.sp
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(snapshot!!.schedule.lessons) { lesson ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(
                                            Color(0xFF202C3D),
                                            RoundedCornerShape(14.dp)
                                        )
                                        .padding(14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text(
                                            text = "${lesson.number}. ${lesson.subject}",
                                            color = Color.White,
                                            fontSize = 16.sp
                                        )

                                        Text(
                                            text = "${lesson.startTime}–${lesson.endTime} • каб. ${lesson.room}",
                                            color = Color(0xFFADB8CA),
                                            fontSize = 12.sp
                                        )
                                    }

                                    Text(
                                        text = lesson.averageGrade?.toString() ?: "—",
                                        color = Color(0xFF35C98A),
                                        fontSize = 18.sp
                                    )
                                }
                            }
                        }

                        if (snapshot!!.isDemo) {
                            Spacer(modifier = Modifier.height(12.dp))

                            Text(
                                text = "демо-режим • тестовые данные",
                                color = Color(0xFFE9B949),
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }
        }
    }
}
