package model

import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter

data class CommunityEvent(
    val id: String,
    val title: String,
    val category: String,
    val organiser: Organiser,
    val date: LocalDate,
    val time: LocalTime,
    val location: String,
    val maxCapacity: Int,
    val status: EventStatus,
    var reservationCount: Int = 0
) {
    val remainingCapacity: Int
        get() = (maxCapacity - reservationCount).coerceAtLeast(0)

    val displayStatus: String
        get() = when {
            status == EventStatus.CANCELLED -> "Cancelled"
            status == EventStatus.COMPLETED -> "Completed"
            status == EventStatus.UPCOMING && remainingCapacity == 0 -> "Upcoming — FULL"
            status == EventStatus.UPCOMING -> "Upcoming"
            else -> "Unknown"
        }
}
