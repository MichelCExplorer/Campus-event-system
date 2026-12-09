package ui

import model.CommunityEvent
import model.EventStatus
import service.AdminEventService
import service.EventDetails

class AdminConsoleMenu(private val service: AdminEventService,
                       private val input: () -> String? = { readlnOrNull() },
                       private val output: (String) -> Unit = { println(it) }) {
    private class EndOfInput : RuntimeException()
    private fun read(prompt: String): String {
        output(prompt)
        return input()?.trim() ?: throw EndOfInput()
    }
    private fun heading(title: String) = output("================================================\n$title\n================================================")
    private fun <T> validated(prompt: String, convert: (String) -> T): T {
        while (true) {
            val value = read(prompt)
            try { return convert(value) } catch (e: IllegalArgumentException) { output(e.message ?: "Invalid input.") }
        }
    }
    private fun text(prompt: String) = validated(prompt) { require(it.isNotBlank()) { "Value cannot be empty." }; it }
    private fun capacity() = validated("Enter maximum capacity:") {
        val number = it.toIntOrNull()
        require(number != null && number > 0) { "Enter a positive whole number." }
        number
    }
    private fun date() = validated("Enter event date (dd MMM yyyy):") { AdminEventService.parseDate(it); it }
    private fun time() = validated("Enter event time (HH:mm):") { AdminEventService.parseTime(it); it }
    private fun operation(action: () -> Unit) {
        try { action() } catch (e: IllegalArgumentException) { output(e.message ?: "Invalid operation.") }
    }
    fun run() {
        try {
            while (true) {
                heading("       CAMPUS COMMUNITY MANAGEMENT SYSTEM\n             ADMINISTRATOR MODULE\n                  MEMBER B")
                output("1. View Community Events\n2. Add and Modify Community Events\n3. Cancel Community Event\n0. Exit Application")
                when (read("Enter your choice:")) {
                    "1" -> viewMenu()
                    "2" -> editMenu()
                    "3" -> cancel()
                    "0" -> { output("Goodbye."); return }
                    else -> output("Invalid menu option. Please try again.")
                }
            }
        } catch (_: EndOfInput) { output("End of input. Goodbye.") }
    }
    private fun viewMenu() {
        while (true) {
            heading("          VIEW COMMUNITY EVENTS")
            output("1. View All Events\n2. View Upcoming Events\n3. View Completed Events\n4. View Cancelled Events\n0. Back to Administrator Menu")
            val events = when (read("Enter your choice:")) {
                "1" -> service.viewAllEvents()
                "2" -> service.viewUpcomingEvents()
                "3" -> service.viewCompletedEvents()
                "4" -> service.viewCancelledEvents()
                "0" -> return
                else -> { output("Invalid menu option. Please try again."); continue }
            }
            display(events)
        }
    }
    private fun display(events: List<CommunityEvent>) {
        if (events.isEmpty()) output("No events match this selection.")
        events.forEach { show(it) }
    }
    private fun show(event: CommunityEvent) {
        output("--------------------------------------------")
        val fields = linkedMapOf(
            "Event ID" to event.eventId, "Event Title" to event.title, "Category" to event.category,
            "Organiser" to event.organiser.organiserName, "Date" to event.date.format(AdminEventService.dateFormat),
            "Time" to event.time.format(AdminEventService.timeFormat), "Location" to event.location,
            "Maximum Capacity" to event.maximumCapacity, "Reservations" to service.getReservationCount(event.eventId),
            "Remaining Capacity" to service.getRemainingCapacity(event.eventId), "Event Status" to event.status,
            "Availability" to service.availability(event.eventId))
        fields.forEach { (label, value) -> output("${label.padEnd(19)}: $value") }
        output("--------------------------------------------")
    }
    private fun editMenu() {
        while (true) {
            heading("          ADD AND MODIFY EVENTS")
            output("1. Add New Community Event\n2. Modify Existing Community Event\n0. Back to Administrator Menu")
            when (read("Enter your choice:")) {
                "1" -> operation {
                    heading("             ADD NEW EVENT")
                    val event = service.addEvent(EventDetails(text("Enter event title:"), text("Enter category:"),
                        text("Enter organiser:"), date(), time(), text("Enter location:"), capacity()))
                    output("Event successfully created!")
                    show(event)
                }
                "2" -> operation { modify() }
                "0" -> return
                else -> output("Invalid menu option. Please try again.")
            }
        }
    }
    private fun modify() {
        val event = service.findEventById(read("Enter Event ID:")) ?: throw IllegalArgumentException("Event ID not found.")
        show(event)
        require(event.status == EventStatus.UPCOMING) { "Only upcoming events can be modified." }
        while (true) {
            heading("              MODIFY EVENT")
            output("1. Modify Event Title\n2. Modify Category\n3. Modify Organiser\n4. Modify Date\n5. Modify Time\n6. Modify Location\n7. Modify Maximum Capacity\n0. Back")
            val choice = read("Enter your choice:")
            if (choice == "0") return
            operation {
                val current = EventDetails(event.title, event.category, event.organiser.organiserName,
                    event.date.format(AdminEventService.dateFormat), event.time.format(AdminEventService.timeFormat),
                    event.location, event.maximumCapacity)
                val updated = when (choice) {
                    "1" -> current.copy(title = text("Enter event title:"))
                    "2" -> current.copy(category = text("Enter category:"))
                    "3" -> current.copy(organiserName = text("Enter organiser:"))
                    "4" -> current.copy(date = date())
                    "5" -> current.copy(time = time())
                    "6" -> current.copy(location = text("Enter location:"))
                    "7" -> current.copy(maximumCapacity = capacity())
                    else -> throw IllegalArgumentException("Invalid menu option. Please try again.")
                }
                service.modifyEvent(event.eventId, updated)
                output("Event successfully modified!")
                show(event)
            }
        }
    }
    private fun cancel() = operation {
        heading("           CANCEL COMMUNITY EVENT")
        val upcoming = service.viewUpcomingEvents()
        display(upcoming)
        if (upcoming.isEmpty()) return@operation
        val event = service.findEventById(read("Enter Event ID (0 to return):" ).also { if (it == "0") return@operation })
            ?: throw IllegalArgumentException("Event ID not found.")
        require(event.status == EventStatus.UPCOMING) { "Only upcoming events can be cancelled." }
        show(event)
        val confirmation = validated("Are you sure you want to cancel this event? (Y/N):") {
            require(it.equals("Y", true) || it.equals("N", true)) { "Enter Y or N." }; it
        }
        if (confirmation.equals("N", true)) { output("Cancellation declined. Data unchanged."); return@operation }
        val count = service.cancelEvent(event.eventId)
        output("Event cancelled successfully.\nEvent ID: ${event.eventId}\nUpdated Status: ${event.status}\nAffected Reservations: $count")
    }
}
