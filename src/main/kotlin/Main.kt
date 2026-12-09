import data.SeedData
import service.AdminEventService
import ui.AdminConsoleMenu

fun main() {
    val data = SeedData.shared
    AdminConsoleMenu(AdminEventService(data.events, data.reservations)).run()
}
