
package ru.mesh.companion.widget

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.action.clickable
import androidx.glance.action.actionStartActivity
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.defaultWeight
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import ru.mesh.companion.MainActivity
import ru.mesh.companion.data.MeshRepository
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MeshWidget : GlanceAppWidget() {

    override suspend fun provideGlance(
        context: android.content.Context,
        id: GlanceId
    ) {
        val repository = MeshRepository(context)
        val snapshot = runCatching {
            repository.loadSnapshot()
        }.getOrNull()

        provideContent {
            WidgetContent(
                snapshot = snapshot,
                updatedAt = snapshot?.updatedAt ?: 0L
            )
        }
    }
}

@Composable
private fun WidgetContent(
    snapshot: ru.mesh.companion.data.MeshSnapshot?,
    updatedAt: Long
) {
    val darkBackground = Color(0xE91C2433)
    val white = Color(0xFFFFFFFF)
    val muted = Color(0xFFADB8CA)

    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .background(ColorProvider(darkBackground))
            .padding(14.dp)
    ) {
        Row(
            modifier = GlanceModifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = GlanceModifier.defaultWeight()
            ) {
                Text(
                    text = "мэш • расписание",
                    style = TextStyle(
                        color = ColorProvider(white),
                        fontWeight = FontWeight.Bold
                    )
                )

                Text(
                    text = SimpleDateFormat(
                        "EEEE, d MMMM",
                        Locale("ru")
                    ).format(Date()),
                    style = TextStyle(color = ColorProvider(muted))
                )
            }

            Text(
                text = "↻",
                modifier = GlanceModifier
                    .clickable(actionStartActivity<MainActivity>())
                    .padding(8.dp),
                style = TextStyle(
                    color = ColorProvider(white),
                    fontWeight = FontWeight.Bold
                )
            )
        }

        Spacer(modifier = GlanceModifier.height(10.dp))

        if (snapshot == null) {
            Text(
                text = "нет данных",
                style = TextStyle(color = ColorProvider(white))
            )
            Text(
                text = "открой приложение для обновления",
                style = TextStyle(color = ColorProvider(muted))
            )
        } else if (snapshot.schedule.lessons.isEmpty()) {
            Text(
                text = "уроков нет",
                style = TextStyle(color = ColorProvider(white))
            )
        } else {
            snapshot.schedule.lessons.take(6).forEach { lesson ->
                val grade = lesson.averageGrade

                val gradeColor = when {
                    grade == null -> Color(0xFF8793A5)
                    grade >= 4.5 -> Color(0xFF35C98A)
                    grade >= 3.5 -> Color(0xFFE9B949)
                    else -> Color(0xFFE45B65)
                }

                Row(
                    modifier = GlanceModifier
                        .fillMaxWidth()
                        .padding(vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${lesson.number}",
                        style = TextStyle(color = ColorProvider(muted))
                    )

                    Spacer(modifier = GlanceModifier.width(8.dp))

                    Column(
                        modifier = GlanceModifier.defaultWeight()
                    ) {
                        Text(
                            text = lesson.subject,
                            style = TextStyle(
                                color = ColorProvider(white),
                                fontWeight = FontWeight.Medium
                            )
                        )

                        Text(
                            text = "${lesson.startTime}–${lesson.endTime}  •  каб. ${lesson.room}",
                            style = TextStyle(color = ColorProvider(muted))
                        )
                    }

                    Text(
                        text = grade?.let {
                            String.format(Locale.US, "%.1f", it)
                        } ?: "—",
                        modifier = GlanceModifier
                            .background(ColorProvider(gradeColor))
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        style = TextStyle(
                            color = ColorProvider(Color.White),
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
            }

            Spacer(modifier = GlanceModifier.height(6.dp))

            Text(
                text = if (snapshot.isDemo) {
                    "демо-режим • тестовые данные"
                } else {
                    "обновлено: " + SimpleDateFormat(
                        "HH:mm",
                        Locale.getDefault()
                    ).format(Date(updatedAt))
                },
                style = TextStyle(color = ColorProvider(muted))
            )
        }
    }
}
