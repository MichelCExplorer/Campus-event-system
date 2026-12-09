package model

import java.time.LocalDate
import java.time.LocalTime

class CommunityEvent(
    val eventId: String,
    title: String,
    category: String,
    organiser: Organiser,
    date: LocalDate,
    time: LocalTime,
    location: String,
    maximumCapacity: Int,
    status: EventStatus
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
    var maximumCapacity = maximumCapacity
        internal set
    var status = status
        internal set
}
