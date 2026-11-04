package ui

import model.ReservationStatus
import service.EventService
import service.ReservationService
import service.StudentService

class ConsoleMenu(
    private val eventService: EventService,
    private val reservationService: ReservationService,
    private val studentService: StudentService
) {
    private val df = eventService.getDateFormatter()
    private val tf = eventService.getTimeFormatter()

    fun start() {
        while (true) {
            println("\n=== CAMPUS COMMUNITY EVENT SYSTEM ===")
            println("--- STUDENT PORTAL ---")
            println("1. View All Events")
            println("2. Search Events")
            println("3. Make a Reservation")
            println("4. View My Reservations")
            println("5. Cancel Reservation")
            println("0. Exit")
            print("Enter your choice: ")

            when (readlnOrNull()?.trim()) {
                "1" -> viewAllEvents()
                "2" -> searchEvents()
                "3" -> makeReservationFlow()
                "4" -> viewReservationsFlow()
                "5" -> cancelReservationFlow()
                "0" -> { println("Goodbye!"); return }
                else -> println("❌ Invalid Option — please enter a valid option")
            }
        }
    }

    // ======================================
    // TASK 1 — VIEW ALL EVENTS
    // ======================================
    private fun viewAllEvents() {
        println("\n=== ALL COMMUNITY EVENTS ===")
        val list = eventService.getAllEvents()
        if (list.isEmpty()) {
            println("No events available.")
            return
        }
        list.forEachIndexed { index, event ->
            println("${index + 1}. [${event.id}] ${event.title}")
            println("   Category: ${event.category} | Organiser: ${event.organiser}")
            println("   Date: ${event.date.format(df)} | Status: ${event.displayStatus}")
            println("   ----------------------------------------")
        }
        viewEventDetailsPrompt()
    }

    // ======================================
    // TASK 1 — SEARCH EVENTS
    // ======================================
    private fun searchEvents() {
        print("\nEnter search keyword (title/category/organiser/date): ")
        val keyword = readlnOrNull()?.trim() ?: return

        val results = eventService.searchEvents(keyword)
        if (results.isEmpty()) {
            println("No events found matching '$keyword'.")
            return
        }

        println("\n=== SEARCH RESULTS ===")
        results.forEachIndexed { index, event ->
            println("${index + 1}. [${event.id}] ${event.title}")
            println("   Category: ${event.category} | Organiser: ${event.organiser}")
            println("   Date: ${event.date.format(df)} | Status: ${event.displayStatus}")
            println("   ----------------------------------------")
        }
        viewEventDetailsPrompt()
    }

    // ======================================
    // TASK 1 — VIEW FULL EVENT DETAILS
    // ======================================
    private fun viewEventDetailsPrompt() {
        print("\nEnter Event ID to view full details (or 0 to go back): ")
        val input = readlnOrNull()?.trim() ?: return
        if (input == "0") return

        val event = eventService.getEventById(input)
        if (event == null) {
            println("❌ Event ID not found.")
            return
        }

        println("\n==========================================")
        println("          EVENT DETAILS")
        println("==========================================")
        println("Event Title:      ${event.title}")
        println("Category:         ${event.category}")
        println("Organiser:        ${event.organiser}")
        println("Date:             ${event.date.format(df)}")
        println("Time:             ${event.time.format(tf)}")
        println("Location:         ${event.location}")
        println("Maximum Capacity: ${event.maxCapacity}")
        println("Reservations:     ${event.reservationCount}")
        println("Remaining Spaces: ${event.remainingCapacity}")
        println("Status:           ${event.displayStatus}")
        println("==========================================")
    }

    // ======================================
    // TASK 2 — MAKE RESERVATION + CONFIRMATION
    // ======================================
    private fun makeReservationFlow() {
        println("\n=== MAKE A RESERVATION ===")

        print("Enter your Student ID: ")
        val studentId = readlnOrNull()?.trim() ?: return

        // Check: student exists?
        val student = studentService.findStudentById(studentId)
        if (student == null) {
            println("❌ Student ID not recognised. Please try again.")
            return
        }

        print("Enter Event ID to reserve: ")
        val eventId = readlnOrNull()?.trim() ?: return

        // Check: event exists?
        val event = eventService.getEventById(eventId)
        if (event == null) {
            println("❌ Event not found.")
            return
        }

        // ✅ Let ReservationService check ALL rules for us
        if (!reservationService.canReserve(student, event)) {
            println("❌ Cannot make reservation.")
            println("   (Event may be cancelled/completed, full, or you already reserved it)")
            return
        }

        // ✅ Create reservation — returns true/false
        val success = reservationService.createReservation(student, event)
        if (success) {
            eventService.incrementReservationCount(eventId)

            // Get the NEWEST reservation (the one we just created)
            val newReservation = reservationService.findByStudent(studentId).last()

            // Print confirmation — EXACT format from Task 2
            println("\n******************************")
            println("CAMPUS COMMUNITY")
            println("EVENT RESERVATION")
            println("Student: ${student.name}")
            println("Student ID: ${student.id}")
            println("Event: ${event.title}")
            println("Category: ${event.category}")
            println("Date: ${event.date.format(df)}")
            println("Time: ${event.time.format(tf)}")
            println("Location: ${event.location}")
            println("Reservation ID: ${newReservation.id}")
            println("******************************")
        } else {
            println("❌ Something went wrong — could not create reservation.")
        }
    }

    // ======================================
    // TASK 3 — VIEW ALL MY RESERVATIONS
    // ======================================
    private fun viewReservationsFlow() {
        println("\n=== MY RESERVATIONS ===")
        print("Enter your Student ID: ")
        val studentId = readlnOrNull()?.trim() ?: return

        val myReservations = reservationService.findByStudent(studentId)
        if (myReservations.isEmpty()) {
            println("No reservations found for this Student ID.")
            return
        }

        myReservations.forEach { res ->
            val statusLabel = when (res.status) {
                ReservationStatus.ACTIVE -> "Active"
                ReservationStatus.USER_CANCELLED -> "User Cancelled"
                ReservationStatus.EVENT_CANCELLED -> "Event Cancelled"
                ReservationStatus.COMPLETED -> "Completed"
            }
            println("[${res.id}] ${res.event.title} — Status: $statusLabel")
        }
    }

    // ======================================
    // TASK 3 — CANCEL ACTIVE RESERVATION
    // ======================================
    private fun cancelReservationFlow() {
        println("\n=== CANCEL RESERVATION ===")
        print("Enter your Student ID: ")
        val studentId = readlnOrNull()?.trim() ?: return

        print("Enter Reservation ID to cancel: ")
        val reservationId = readlnOrNull()?.trim() ?: return

        // ✅ Use the service method — it does ALL the checks for us!
        val success = reservationService.cancelReservation(reservationId, studentId)

        if (success) {
            // Find the event so we can update its count
            val allRes = reservationService.findByStudent(studentId)
            val cancelledRes = allRes.find { it.id == reservationId }
            if (cancelledRes != null) {
                eventService.decrementReservationCount(cancelledRes.event.id)
            }
            println("✅ Reservation cancelled successfully.")
        } else {
            println("❌ Could not cancel.")
            println("   (Reservation not found, wrong Student ID, or not Active)")
        }
    }
}
