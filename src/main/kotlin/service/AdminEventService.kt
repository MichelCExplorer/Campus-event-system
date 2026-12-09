package service

import model.*
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException
import java.time.format.ResolverStyle
import java.util.Locale

/** Input shared by creation and atomic modification; parsing belongs to business validation. */
data class EventDetails(val title: String, val category: String, val organiserName: String,
                        val date: String, val time: String, val location: String, val maximumCapacity: Int)

class AdminEventService(private val events: MutableList<CommunityEvent>,
                        private val reservations: MutableList<Reservation>) {
    init { require(events.map { it.eventId }.distinct().size == events.size) { "Duplicate event IDs." } }

    fun viewAllEvents(): List<CommunityEvent> = events.toList()
    fun viewUpcomingEvents() = events.filter { it.status == EventStatus.UPCOMING }
    fun viewCompletedEvents() = events.filter { it.status == EventStatus.COMPLETED }
    fun viewCancelledEvents() = events.filter { it.status == EventStatus.CANCELLED }
    fun findEventById(id: String) = events.find { it.eventId.equals(id.trim(), ignoreCase = true) }
    private fun requireEvent(id: String) = requireNotNull(findEventById(id)) { "Event ID not found: ${id.trim()}" }

    fun getReservationCount(id: String): Int {
        val event = requireEvent(id)
        val status = when (event.status) {
            EventStatus.UPCOMING -> ReservationStatus.ACTIVE
            EventStatus.COMPLETED -> ReservationStatus.COMPLETED
            EventStatus.CANCELLED -> return 0
        }
        return reservations.count { it.eventId == event.eventId && it.status == status }
    }
    fun getRemainingCapacity(id: String) = (requireEvent(id).maximumCapacity - getReservationCount(id)).coerceAtLeast(0)
    fun isAvailableForReservations(id: String) = requireEvent(id).status == EventStatus.UPCOMING && getRemainingCapacity(id) > 0
    fun availability(id: String): String = when (requireEvent(id).status) {
        EventStatus.UPCOMING -> if (getRemainingCapacity(id) == 0) "Full" else "Available"
        else -> "Reservations closed"
    }

    fun generateEventId(): String {
        val highest = events.mapNotNull { Regex("E(\\d+)").matchEntire(it.eventId)?.groupValues?.get(1)?.toLongOrNull() }.maxOrNull() ?: 0L
        require(highest < Long.MAX_VALUE) { "Event ID range exhausted." }
        val id = "E" + (highest + 1).toString().padStart(3, '0')
        require(events.none { it.eventId == id }) { "Duplicate event ID." }
        return id
    }

    fun validateEventDetails(details: EventDetails) {
        require(details.title.isNotBlank()) { "Event title cannot be empty." }
        require(details.category.isNotBlank()) { "Category cannot be empty." }
        require(details.organiserName.isNotBlank()) { "Organiser cannot be empty." }
        require(details.location.isNotBlank()) { "Location cannot be empty." }
        require(details.maximumCapacity > 0) { "Maximum capacity must be a positive whole number." }
        parseDate(details.date)
        parseTime(details.time)
    }

    fun addEvent(details: EventDetails): CommunityEvent {
        validateEventDetails(details)
        val event = CommunityEvent(generateEventId(), details.title.trim(), details.category.trim(),
            Organiser(details.organiserName.trim()), parseDate(details.date), parseTime(details.time),
            details.location.trim(), details.maximumCapacity, EventStatus.UPCOMING)
        events.add(event)
        return event
    }

    fun modifyEvent(id: String, details: EventDetails): CommunityEvent {
        val event = requireEvent(id)
        require(event.status == EventStatus.UPCOMING) { "Only upcoming events can be modified." }
        validateEventDetails(details)
        require(details.maximumCapacity >= getReservationCount(id)) { "Capacity cannot be below occupied reservations." }
        // All checks precede mutation, so invalid changes leave the shared record intact.
        event.title = details.title.trim()
        event.category = details.category.trim()
        event.organiser = Organiser(details.organiserName.trim())
        event.date = parseDate(details.date)
        event.time = parseTime(details.time)
        event.location = details.location.trim()
        event.maximumCapacity = details.maximumCapacity
        return event
    }

    /** Confirmation is collected by the UI. Returns the number of active reservations changed. */
    fun cancelEvent(id: String): Int {
        val event = requireEvent(id)
        require(event.status == EventStatus.UPCOMING) { "Only upcoming events can be cancelled." }
        val affected = reservations.filter { it.eventId == event.eventId && it.status == ReservationStatus.ACTIVE }
        event.status = EventStatus.CANCELLED
        affected.forEach { it.status = ReservationStatus.EVENT_CANCELLED }
        return affected.size
    }

    companion object {
        val dateFormat: DateTimeFormatter = DateTimeFormatter.ofPattern("dd MMM uuuu", Locale.ENGLISH).withResolverStyle(ResolverStyle.STRICT)
        val timeFormat: DateTimeFormatter = DateTimeFormatter.ofPattern("HH:mm", Locale.ENGLISH).withResolverStyle(ResolverStyle.STRICT)
        fun parseDate(value: String): LocalDate = try { LocalDate.parse(value.trim(), dateFormat) }
            catch (e: DateTimeParseException) { throw IllegalArgumentException("Enter a valid date as dd MMM yyyy (e.g. 20 Dec 2026).", e) }
        fun parseTime(value: String): LocalTime = try { LocalTime.parse(value.trim(), timeFormat) }
            catch (e: DateTimeParseException) { throw IllegalArgumentException("Enter a valid time as HH:mm (e.g. 10:00).", e) }
    }
}
