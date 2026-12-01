import data.SeedData
import model.ReservationStatus
import service.EventService
import service.ReservationService
import service.StudentService
import ui.ConsoleMenu

fun main() {
    println("=== Campus Community Event System ===")
    println("Loading data...\n")

    // Initialize services
    val studentService = StudentService()
    for (student in SeedData.students) {
        studentService.addStudent(student)
    }

    val eventService = EventService()
    for (event in SeedData.events) {
        eventService.addEvent(event)
    }

    val reservationService = ReservationService()
    for (reservation in SeedData.reservations) {
        reservationService.addReservation(reservation)
    }

    // Calculate reservation counts AFTER all reservations are loaded
    for (event in SeedData.events) {
        event.reservationCount = reservationService.activeCountForEvent(event.id)
    }

    // Confirm data loaded
    println("✅ Students loaded: ${SeedData.students.size}")
    println("✅ Events loaded: ${SeedData.events.size}")
    println("✅ Reservations loaded: ${SeedData.reservations.size}")
    println("\nReady! Opening Student Portal...\n")

    // Start the menu
    ConsoleMenu(eventService, reservationService, studentService).start()
}
