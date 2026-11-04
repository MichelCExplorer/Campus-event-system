package ui

import service.EventService
import service.ReservationService
import service.StudentService

class ConsoleMenu(
    private val eventService: EventService,
    private val reservationService: ReservationService,
    private val studentService: StudentService
) {
    fun start() {
        while (true) {
            println("\nCampus Community Management System")
            println("1. View events")
            println("0. Exit")
            print("Choose an option:")

            when (readlnOrNull()) {
                "1" -> showEvents()
                "0" -> return
                else -> println("Invalid Option. Try again")
            }
        }
    }
    private fun showEvents() {
        for (event in eventService.getAllEvents()) {
            val spacesLeft = reservationService.remainingCapacity(event)
            println(
                "${event.id} | ${event.title} | ${event.date} | ${event.time} |" +
                "${event.location} | ${event.status} | space left: $spacesLeft"
            )
        }
    }
}
