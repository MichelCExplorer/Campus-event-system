package model

import java.time.LocalDate
import java.time.LocalTime

data class CommunityEvent(
    val id: String,
    var title: String,
    var  category: String,
    var organiser: Organiser,
    var date: LocalDate,
    var time: LocalTime,
    var location: String,
    var maxCapacity: Int,
    var status: EventStatus
)