package model

enum class EventStatus(private val label: String) {
    UPCOMING("Upcoming"), COMPLETED("Completed"), CANCELLED("Cancelled");
    override fun toString() = label
}
