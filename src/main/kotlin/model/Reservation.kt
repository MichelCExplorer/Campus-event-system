package model

data class Reservation(val reservationId: String, val studentId: String, val eventId: String,
                       var status: ReservationStatus)
