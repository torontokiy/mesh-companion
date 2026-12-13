
package ru.mesh.companion.data

import kotlinx.serialization.Serializable

@Serializable
data class Lesson(
    val number: Int,
    val startTime: String,
    val endTime: String,
    val subject: String,
    val room: String,
    val averageGrade: Double? = null
)

@Serializable
data class DaySchedule(
    val date: String,
    val lessons: List<Lesson>
)

@Serializable
data class MeshSnapshot(
    val schedule: DaySchedule,
    val updatedAt: Long,
    val isDemo: Boolean
)

data class MeshCredentials(
    val token: String,
    val profileId: String
)
