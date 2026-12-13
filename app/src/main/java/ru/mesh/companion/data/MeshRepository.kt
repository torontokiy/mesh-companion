
package ru.mesh.companion.data

import android.content.Context
import java.time.LocalDate
import java.time.format.DateTimeFormatter

class MeshRepository(context: Context) {

    private val storage = MeshStorage(context)

    suspend fun loadSnapshot(): MeshSnapshot {
        if (storage.isDemoMode()) {
            return createDemoSnapshot().also {
                storage.saveSnapshot(it)
            }
        }

        return storage.getSnapshot()
            ?: throw IllegalStateException(
                "Нет сохраненных данных МЭШ"
            )
    }

    suspend fun getCachedSnapshot(): MeshSnapshot? {
        return storage.getSnapshot()
    }

    suspend fun setDemoMode(enabled: Boolean) {
        storage.setDemoMode(enabled)
    }

    suspend fun saveCredentials(
        token: String,
        profileId: String
    ) {
        storage.saveCredentials(token, profileId)
    }

    suspend fun getCredentials(): MeshCredentials? {
        return storage.getCredentials()
    }

    private fun createDemoSnapshot(): MeshSnapshot {
        val date = LocalDate.now().format(
            DateTimeFormatter.ISO_LOCAL_DATE
        )

        val lessons = listOf(
            Lesson(1, "08:30", "09:15", "математика", "203", 5.0),
            Lesson(2, "09:25", "10:10", "физика", "315", 4.1),
            Lesson(3, "10:30", "11:15", "информатика", "112", 5.0),
            Lesson(4, "11:40", "12:25", "русский язык", "207", 4.7),
            Lesson(5, "12:35", "13:20", "история", "108", 4.3),
            Lesson(6, "13:30", "14:15", "английский язык", "214", 4.8)
        )

        return MeshSnapshot(
            schedule = DaySchedule(
                date = date,
                lessons = lessons
            ),
            updatedAt = System.currentTimeMillis(),
            isDemo = true
        )
    }
}
