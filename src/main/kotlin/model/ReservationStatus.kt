package model

enum class ReservationStatus(private val label: String) {
    ACTIVE("Active"), COMPLETED("Completed"), USER_CANCELLED("User Cancelled"), EVENT_CANCELLED("Event Cancelled");
    override fun toString() = label
}
