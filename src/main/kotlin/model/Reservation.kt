package model

data class Reservation(
    val id: String,
    val student: Student,
    val event: CommunityEvent,
    var status: ReservationStatus,
)
