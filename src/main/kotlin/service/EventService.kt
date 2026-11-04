package service

import model.CommunityEvent
import model.EventStatus
import java.time.LocalDate

class EventService {
    private val events: MutableList<CommunityEvent> = mutableListOf()

    fun addEvent(event: CommunityEvent) {
        events.add(event)
    }
    fun getAllEvents(): List<CommunityEvent> = events

    fun findEventById(id: String): CommunityEvent? =
        events.find { it.id == id }

    fun findByTitle(text: String): List<CommunityEvent> =
        events.filter { it.title.contains(text, true) }

    fun findByCategory(text: String): List<CommunityEvent> =
        events.filter { it.category.contains(text, true) }

    fun findByOrganiser(text: String): List<CommunityEvent> =
        events.filter { it.organiser.name.contains(text, ignoreCase = true) }

    fun findByDate(date: LocalDate): List<CommunityEvent> =
        events.filter { it.date == date }

    fun getByStatus(status: EventStatus): List<CommunityEvent> =
        events.filter { it.status == status }

    fun updateEvent(updatedEvent: CommunityEvent): Boolean {
        val index = events.indexOfFirst { it.id == updatedEvent.id }
        if (index == -1) return false

        events[index] = updatedEvent
        return true
    }

    fun cancelEvent(id: String): Boolean {
        val event = findEventById(id) ?: return false
        if (event.status != EventStatus.UPCOMING) return false

        event.status = EventStatus.CANCELLED
        return true
    }

}