import data.SeedData
import service.AdminEventService
import service.EventService
import service.ReservationService
import service.StudentService
import ui.AdminConsoleMenu
import ui.ConsoleMenu

fun main() {
    val data = SeedData.shared

    val studentService = StudentService()
    data.students.forEach { studentService.addStudent(it) }

    val eventService = EventService()
    data.events.forEach { eventService.addEvent(it) }

    val reservationService = ReservationService(data.reservations)
    val adminService = AdminEventService(data.events, data.reservations)

    while (true) {
        println("\n=== Campus Community Event System ===")
        println("1. Student Portal")
        println("2. Administrator Portal")
        println("0. Exit")
        print("Enter your choice: ")

        when (readlnOrNull()?.trim()) {
            "1" -> ConsoleMenu(eventService, reservationService, studentService).start()
            "2" -> AdminConsoleMenu(adminService).run()
            "0", null -> return
            else -> println("Invalid option")
        }
    }
}