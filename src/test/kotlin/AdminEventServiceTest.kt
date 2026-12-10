import data.SeedData
import model.*
import service.*
import ui.AdminConsoleMenu
import kotlin.test.*

class AdminEventServiceTest {
    private val data = SeedData.fresh()
    private val service = AdminEventService(data.events, data.reservations)
    private fun details() = EventDetails("Java Programming Workshop", "Academic", "David Smith", "20 Dec 2026", "10:00", "Computing Lab B15", 30)
    private fun event(id: String = "E001") = service.findEventById(id)!!
    private fun existing(id: String = "E001"): EventDetails = event(id).let {
        EventDetails(it.title, it.category, it.organiser.name, it.date.format(AdminEventService.dateFormat),
            it.time.format(AdminEventService.timeFormat), it.location, it.maxCapacity)
    }
    @Test fun sixInitialEvents() { assertEquals(6, service.viewAllEvents().size) }
    @Test fun exactSeededStudentsAndReservationLinks() {
        assertEquals(listOf(
            Student("S001", "Aisha Khan", "Computing", "aisha.khan@student.ac.uk", "aisha", "Student123"),
            Student("S002", "Daniel Green", "Business Management", "daniel.green@student.ac.uk", "daniel", "Student123"),
            Student("S003", "Maya Patel", "Cyber Security", "maya.patel@student.ac.uk", "maya", "Student123"),
            Student("S004", "Omar Hassan", "Software Engineering", "omar.hassan@student.ac.uk", "omar", "Student123"),
            Student("S005", "Emily Carter", "Psychology", "emily.carter@student.ac.uk", "emily", "Student123"),
            Student("S006", "Lucas Martin", "Digital Marketing", "lucas.martin@student.ac.uk", "lucas", "Student123")
        ), data.students)
        assertEquals(listOf("S001:E001", "S002:E001", "S003:E001", "S001:E002", "S002:E002", "S004:E002",
            "S005:E002", "S006:E003", "S001:E004", "S003:E004", "S004:E005", "S005:E005", "S002:E006", "S006:E006"),
            data.reservations.map { "${it.studentId}:${it.eventId}" })
        assertEquals((1..14).map { "R" + it.toString().padStart(3, '0') }, data.reservations.map { it.id })
    }
    @Test fun exactSeededEventDetails() {
        val expected = listOf(
            "E001|Python Coding Workshop|Academic|Helen Moore|14 Oct 2026|14:00|Computing Lab B12|6",
            "E002|Five-a-Side Football|Sports|Alex Turner|16 Oct 2026|17:00|Sports Hall|4",
            "E003|Careers in Technology|Careers|Rachel Adams|20 Oct 2026|13:00|Lecture Hall 2|6",
            "E004|Student Wellbeing Workshop|Wellbeing|Sarah Lewis|05 Oct 2026|11:00|Room C05|5",
            "E005|Community Volunteering Day|Volunteering|James Wilson|02 Oct 2026|09:00|Community Hub|6",
            "E006|International Students Social|Social|Maria Costa|18 Oct 2026|18:00|Student Union|5")
        assertEquals(expected, data.events.map { listOf(it.id, it.title, it.category, it.organiser.name,
            it.date.format(AdminEventService.dateFormat), it.time.format(AdminEventService.timeFormat), it.location,
            it.maxCapacity).joinToString("|") })
    }
    @Test fun modifyCategoryDateTimeAndPreserveAssociations() {
        val reservations = data.reservations.toList()
        val original = event()
        service.modifyEvent("E001", existing().copy(category = "New category", date = "29 Feb 2028", time = "23:59"))
        assertSame(original, event())
        assertEquals("E001", event().id)
        assertEquals("New category", event().category)
        assertEquals("2028-02-29", event().date.toString())
        assertEquals("23:59", event().time.toString())
        assertEquals(reservations, data.reservations)
    }
    @Test fun threeUpcoming() { assertEquals(listOf("E001", "E002", "E003"), service.viewUpcomingEvents().map { it.id }) }
    @Test fun twoCompleted() { assertEquals(listOf("E004", "E005"), service.viewCompletedEvents().map { it.id }) }
    @Test fun oneCancelled() { assertEquals(listOf("E006"), service.viewCancelledEvents().map { it.id }) }
    @Test fun e001Reservations() { assertEquals(2, service.getReservationCount("E001")) }
    @Test fun e001Capacity() { assertEquals(4, service.getRemainingCapacity("E001")) }
    @Test fun e002Full() {
        assertEquals(0, service.getRemainingCapacity("E002"))
        assertEquals("Full", service.availability("E002"))
        assertFalse(service.isAvailableForReservations("E002"))
        assertEquals(EventStatus.UPCOMING, event("E002").status)
    }
    @Test fun e003Capacity() { assertEquals(5, service.getRemainingCapacity("E003")) }
    @Test fun addValidEvent() {
        val added = service.addEvent(details())
        assertSame(added, data.events.last())
        assertEquals("Java Programming Workshop", added.title)
        assertEquals(EventStatus.UPCOMING, added.status)
    }
    @Test fun firstId() { assertEquals("E007", service.addEvent(details()).id) }
    @Test fun uniqueSubsequentIds() {
        assertEquals(listOf("E007", "E008", "E009"), List(3) { service.addEvent(details()).id })
    }
    @Test fun emptyTitlesRejected() {
        assertFailsWith<IllegalArgumentException> { service.addEvent(details().copy(title = "  ")) }
        assertEquals(6, data.events.size)
    }
    @Test fun invalidDatesRejected() {
        listOf("31 Feb 2026", "29 Feb 2026", "2026-12-20", "1 Dec 2026").forEach {
            assertFailsWith<IllegalArgumentException> { service.addEvent(details().copy(date = it)) }
        }
    }
    @Test fun invalidTimesRejected() {
        listOf("24:00", "12:60", "9:00", "10:00:00", "abc").forEach {
            assertFailsWith<IllegalArgumentException> { service.addEvent(details().copy(time = it)) }
        }
    }
    @Test fun nonPositiveCapacityRejected() {
        listOf(0, -1).forEach { assertFailsWith<IllegalArgumentException> { service.addEvent(details().copy(maximumCapacity = it)) } }
    }
    @Test fun modifyTitle() { service.modifyEvent("E001", existing().copy(title = "New title")); assertEquals("New title", event().title) }
    @Test fun modifyOrganiser() { service.modifyEvent("E001", existing().copy(organiserName = "New organiser")); assertEquals("New organiser", event().organiser.name) }
    @Test fun modifyLocation() { service.modifyEvent("E001", existing().copy(location = "New location")); assertEquals("New location", event().location) }
    @Test fun increaseCapacity() {
        service.modifyEvent("E002", existing("E002").copy(maximumCapacity = 6))
        assertEquals(2, service.getRemainingCapacity("E002"))
    }
    @Test fun rejectCapacityBelowOccupancyAtomically() {
        assertFailsWith<IllegalArgumentException> { service.modifyEvent("E002", existing("E002").copy(title = "Changed", maximumCapacity = 3)) }
        assertEquals(4, event("E002").maxCapacity)
        assertEquals("Five-a-Side Football", event("E002").title)
    }
    @Test fun rejectInvalidId() {
        assertNull(service.findEventById("E999"))
        assertFailsWith<IllegalArgumentException> { service.modifyEvent("E999", details()) }
        assertFailsWith<IllegalArgumentException> { service.cancelEvent("E999") }
    }
    @Test fun cancelUpcoming() { assertEquals(2, service.cancelEvent("E001")); assertEquals(EventStatus.CANCELLED, event().status) }
    @Test fun activeReservationsCancelled() {
        service.cancelEvent("E001")
        assertTrue(data.reservations.take(2).all { it.status == ReservationStatus.EVENT_CANCELLED })
    }
    @Test fun userCancellationPreserved() { service.cancelEvent("E001"); assertEquals(ReservationStatus.USER_CANCELLED, data.reservations[2].status) }
    @Test fun rejectCompletedCancellation() { assertFailsWith<IllegalArgumentException> { service.cancelEvent("E004") } }
    @Test fun rejectAlreadyCancelled() {
        assertFailsWith<IllegalArgumentException> { service.cancelEvent("E006") }
        service.cancelEvent("E001")
        assertFailsWith<IllegalArgumentException> { service.cancelEvent("E001") }
    }
    @Test fun cancelledEventRetained() {
        val original = event()
        service.cancelEvent("E001")
        assertSame(original, event())
        assertTrue(service.viewCancelledEvents().contains(original))
        assertEquals(6, data.events.size)
    }
    @Test fun reservationsRetained() {
        val original = data.reservations.toList()
        service.cancelEvent("E001")
        assertEquals(14, data.reservations.size)
        original.forEachIndexed { index, reservation -> assertSame(reservation, data.reservations[index]) }
    }
    @Test fun cancellationExcludesUpcoming() { service.cancelEvent("E001"); assertFalse(service.viewUpcomingEvents().any { it.id == "E001" }) }
    @Test fun seededStatusesIndependentOfClock() {
        assertEquals(listOf(EventStatus.UPCOMING, EventStatus.UPCOMING, EventStatus.UPCOMING,
            EventStatus.COMPLETED, EventStatus.COMPLETED, EventStatus.CANCELLED), data.events.map { it.status })
        assertEquals(listOf(ReservationStatus.ACTIVE, ReservationStatus.ACTIVE, ReservationStatus.USER_CANCELLED,
            ReservationStatus.ACTIVE, ReservationStatus.ACTIVE, ReservationStatus.ACTIVE, ReservationStatus.ACTIVE,
            ReservationStatus.ACTIVE, ReservationStatus.COMPLETED, ReservationStatus.COMPLETED, ReservationStatus.COMPLETED,
            ReservationStatus.USER_CANCELLED, ReservationStatus.EVENT_CANCELLED, ReservationStatus.EVENT_CANCELLED), data.reservations.map { it.status })
    }
    @Test fun completedCountsAndClosedCapacity() {
        assertEquals(2, service.getReservationCount("E004"))
        assertEquals(3, service.getRemainingCapacity("E004"))
        assertFalse(service.isAvailableForReservations("E004"))
        assertFalse(service.isAvailableForReservations("E006"))
    }
    @Test fun protectHistoricalRecords() {
        listOf("E004", "E006").forEach { assertFailsWith<IllegalArgumentException> { service.modifyEvent(it, details()) } }
    }
    @Test fun completedReservationsPreservedDuringCancellation() {
        val record = Reservation(
            "R015",
            data.students.first { it.id == "S003" },
            data.events.first { it.id == "E001" },
            ReservationStatus.COMPLETED
        )
        data.reservations.add(record)
        service.cancelEvent("E001")
        assertEquals(ReservationStatus.COMPLETED, record.status)
    }
    @Test fun allTextFieldsValidated() {
        listOf(details().copy(category = ""), details().copy(organiserName = " "), details().copy(location = "")).forEach {
            assertFailsWith<IllegalArgumentException> { service.addEvent(it) }
        }
    }
    @Test fun whitespaceTrimmed() {
        val result = service.addEvent(details().copy(title = "  Java  ", date = " 20 Dec 2026 "))
        assertEquals("Java", result.title)
        assertSame(event(), service.findEventById(" e001 "))
    }
    @Test fun duplicateIdsRejected() {
        data.events.add(event())
        assertFailsWith<IllegalArgumentException> { AdminEventService(data.events, data.reservations) }
    }
    @Test fun idsFollowHighestExistingId() {
        data.events.add(CommunityEvent("E099", "Test", "Test", Organiser("Test"), event().date, event().time, "Test", 1, EventStatus.UPCOMING))
        assertEquals("E100", service.generateEventId())
    }
    @Test fun independentSeedsAndSharedSingleton() {
        assertSame(SeedData.shared, SeedData.shared)
        service.cancelEvent("E001")
        assertEquals(EventStatus.UPCOMING, SeedData.fresh().events.first().status)
        assertEquals(6, data.students.size)
        assertEquals(Administrator("admin", "Admin123", "Administrator"), data.administrators.single())
    }
    private fun console(vararg lines: String): String {
        val iterator = lines.iterator()
        val output = mutableListOf<String>()
        AdminConsoleMenu(service, { if (iterator.hasNext()) iterator.next() else null }, { output.add(it) }).run()
        return output.joinToString("\n")
    }
    @Test fun decliningCancellationChangesNothing() {
        val output = console("3", "E001", "maybe", "n", "0")
        assertTrue(output.contains("Enter Y or N."))
        assertEquals(EventStatus.UPCOMING, event().status)
        assertEquals(2, service.getReservationCount("E001"))
    }
    @Test fun eofGracefullyExitsNestedPrompt() { assertTrue(console("2", "1").contains("End of input. Goodbye.")) }
    @Test fun invalidInputRetriesAndAdds() {
        val output = console("bad", "2", "1", "", "Title", "Academic", "Name", "31 Feb 2026", "20 Dec 2026",
            "24:00", "10:00", "Room", "abc", "0", "30", "0", "0")
        assertTrue(output.contains("Event successfully created!"))
        assertEquals(7, data.events.size)
    }
    @Test fun consoleViewModifyCancelWorkflow() {
        val output = console("1", "1", "2", "3", "4", "0", "2", "2", "E002", "7", "3", "7", "6", "0", "0", "3", "E001", "Y", "0")
        assertTrue(output.contains("Full"))
        assertTrue(output.contains("Capacity cannot be below occupied reservations."))
        assertTrue(output.contains("Affected Reservations: 2"))
        assertEquals(2, service.getRemainingCapacity("E002"))
        assertEquals(EventStatus.CANCELLED, event().status)
    }
}
