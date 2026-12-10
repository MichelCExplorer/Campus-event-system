package service

import model.CommunityEvent
import java.time.format.DateTimeFormatter

class EventService {
    private val dateDisplay = DateTimeFormatter.ofPattern("dd/MM/yyyy")
    private val timeDisplay = DateTimeFormatter.ofPattern("HH:mm")

    private val events: MutableList<CommunityEvent> = mutableListOf()

    fun addEvent(event: CommunityEvent) {
        events.add(event)
    }

    fun getAllEvents(): List<CommunityEvent> = events

    fun searchEvents(keyword: String): List<CommunityEvent> {
        val k = keyword.trim()
        return events.filter {
            it.title.contains(k, ignoreCase = true) ||
                    it.category.contains(k, ignoreCase = true) ||
                    it.organiser.name.contains(k, ignoreCase = true) ||
                    it.date.format(dateDisplay).contains(k)
        }
    }

    fun getEventById(id: String): CommunityEvent? = events.find { it.id == id }

    fun incrementReservationCount(eventId: String) {
        events.find { it.id == eventId }?.let {
            it.reservationCount++
        }
    }

    fun decrementReservationCount(eventId: String) {
        events.find { it.id == eventId }?.let {
            if (it.reservationCount > 0) it.reservationCount--
        }
    }

    fun getDateFormatter() = dateDisplay
    fun getTimeFormatter() = timeDisplay
}
