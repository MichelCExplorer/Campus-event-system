package service
import model.CommunityEvent
import model.EventStatus
import model.ReservationStatus
import model.Reservation
import model.Student

class ReservationService {
    private val reservations = mutableListOf<Reservation>()
    fun addReservation(reservation: Reservation) {
        reservations.add(reservation)
    }
    fun findByStudent(studentId: String): List<Reservation>  =
        reservations.filter{ it.student.id == studentId }

    fun getAllReservations(): List<Reservation> = reservations

    fun findByEvent(eventId: String): List<Reservation> =
        reservations.filter{ it.event.id == eventId }

    fun activeCountForEvent(eventId: String): Int =
        reservations.count{
            it.event.id == eventId && it.status == ReservationStatus.ACTIVE
        }

    fun remainingCapacity(event: CommunityEvent): Int =
        (event.maxCapacity - activeCountForEvent(event.id )).coerceAtLeast(0)

    fun canReserve(student: Student, event: CommunityEvent): Boolean {
        if (event.status != EventStatus.UPCOMING) return false
        if (remainingCapacity(event) == 0) return false

        val alreadyReserved = reservations.any {
            it.student.id == student.id &&
                    it.event.id == event.id &&
                    it.status == ReservationStatus.ACTIVE
        }
       if (alreadyReserved) return false
        return true
    }
    fun createReservation(student: Student, event: CommunityEvent): Boolean{
        if(!canReserve(student, event)) return false

        val nextNumber = reservations.size + 1
        val newId = "R${nextNumber.toString().padStart(3, '0')}"

        val reservation = Reservation(
            newId,
            student,
            event,
            ReservationStatus.ACTIVE
        )
        reservations.add(reservation)
        return true
        }
    fun cancelReservation(reservationId: String, studentId: String): Boolean{
        val reservation = reservations.find{
            it.id == reservationId && it.student.id == studentId
        }?: return false

        if (reservation.status != ReservationStatus.ACTIVE) return false
        reservation.status = ReservationStatus.USER_CANCELLED
        return true
    }
    fun cancelActiveReservationsForEvent(eventId: String){
        for (reservation in reservations){
            if (reservation.event.id == eventId &&
                reservation.status == ReservationStatus.ACTIVE)
            {
                reservation.status = ReservationStatus.EVENT_CANCELLED
            }
        }
    }

    }