package model

import java.time.LocalDate
import java.time.LocalTime

class CommunityEvent(
    val id: String,
    title: String,
    category: String,
    organiser: Organiser,
    date: LocalDate,
    time: LocalTime,
    location: String,
    maxCapacity: Int,
    status: EventStatus,
    var reservationCount: Int = 0
) {
    var title = title
        internal set
    var category = category
        internal set
    var organiser = organiser
        internal set
    var date = date
        internal set
    var time = time
        internal set
    var location = location
        internal set
    var maxCapacity = maxCapacity
        internal set
    var status = status
        internal set
    val remainingCapacity: Int
        get() = (maxCapacity - reservationCount).coerceAtLeast(0)

    val displayStatus: String
        get() = when {
            status == EventStatus.CANCELLED -> "Cancelled"
            status == EventStatus.COMPLETED -> "Completed"
            status == EventStatus.UPCOMING && remainingCapacity == 0 -> "Full"
            status == EventStatus.UPCOMING -> "Upcoming"
            else -> "Unknown"
        }
}
