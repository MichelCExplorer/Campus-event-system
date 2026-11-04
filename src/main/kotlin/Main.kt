import data.SeedData
import service.EventService
import service.StudentService
import service.ReservationService
import ui.ConsoleMenu

fun main(){
    // Initialise services

    val studentService = StudentService()
    for (student in SeedData.students){
        studentService.addStudent(student)
    }
    val eventService = EventService()
    for (event in SeedData.events){
        eventService.addEvent(event)
    }

    val reservationService = ReservationService()
    for (reservation in SeedData.reservations){
        reservationService.addReservation(reservation)
    }
   // Confirm loading
    println("Students loaded: ${studentService.getAllStudents().size}")
    println("Events loaded: ${eventService.getAllEvents().size}")
    println("Reservations loaded: ${reservationService.getAllReservations().size}")

    // Start menu
    ConsoleMenu(eventService, reservationService, studentService).start()
}