package data

import model.Administrator
import java.time.LocalDate
import java.time.LocalTime
import model.CommunityEvent
import model.EventStatus
import model.Organiser
import model.Reservation
import model.ReservationStatus
import model.Student

object SeedData {
    val students = listOf(
        Student("S001", "Aisha Khan", "Computing", "aisha.khan@student.ac.uk", "aisha", "Student123"),
        Student("S002", "Daniel Green", "Business Management", "daniel.green@student.ac.uk", "daniel", "Student123"),
        Student("S003", "Maya Patel", "Cyber Security", "maya.patel@student.ac.uk", "maya", "Student123"),
        Student("S004", "Omar Hassan", "Software Engineering", "omar.hassan@student.ac.uk", "omar", "Student123"),
        Student("S005", "Emily Carter", "Psychology", "emily.carter@student.ac.uk", "emily", "Student123"),
        Student("S006", "Lucas Martin", "Digital Marketing", "lucas.martin@student.ac.uk", "lucas", "Student123")
    )

    val events = listOf(
        CommunityEvent(
            "E001",
            "Python Coding Workshop",
            "Academic",
            Organiser("Helen Moore"),
            LocalDate.of(2026, 10, 14),
            LocalTime.of(14, 0),
            "Computing Lab B12",
            25,
            EventStatus.UPCOMING
        ),
        CommunityEvent(
            "E002",
            "Five-a-Side Football",
            "Sports",
            Organiser("Alex Turner"),
            LocalDate.of(2026, 10, 16),
            LocalTime.of(17, 0),
            "Sports Hall",
            12,
            EventStatus.UPCOMING
        ),
        CommunityEvent(
            "E003",
            "Careers in Technology",
            "Careers",
            Organiser("Rachel Adams"),
            LocalDate.of(2026, 10, 20),
            LocalTime.of(13, 0),
            "Lecture Hall 2",
            100,
            EventStatus.UPCOMING
        ),
        CommunityEvent(
            "E004",
            "Student Wellbeing Workshop",
            "Wellbeing",
            Organiser("Sarah Lewis"),
            LocalDate.of(2026, 10, 5),
            LocalTime.of(11, 0),
            "Room C05",
            30,
            EventStatus.COMPLETED
        ),
        CommunityEvent(
            "E005",
            "Community Volunteering Day",
            "Volunteering",
            Organiser("James Wilson"),
            LocalDate.of(2026, 10, 2),
            LocalTime.of(9, 0),
            "Student Hub",
            50,
            EventStatus.COMPLETED
        ),
        CommunityEvent(
            "E006",
            "International Students Social",
            "Social",
            Organiser("Maria Costa"),
            LocalDate.of(2026, 10, 18),
            LocalTime.of(18, 0),
            "Student Union",
            80,
            EventStatus.CANCELLED
        )
    )

    val reservations = listOf(
        Reservation(
            "R001", students.first { it.id == "S001" }, events.first { it.id == "E001" },
            ReservationStatus.ACTIVE
        ),
        Reservation(
            "R002", students.first { it.id == "S002" }, events.first { it.id == "E001" },
            ReservationStatus.ACTIVE
        ),
        Reservation(
            "R003", students.first { it.id == "S003" }, events.first { it.id == "E001" },
            ReservationStatus.USER_CANCELLED
        ),
        Reservation(
            "R004", students.first { it.id == "S001" }, events.first { it.id == "E002" },
            ReservationStatus.ACTIVE
        ),
        Reservation(
            "R005", students.first { it.id == "S002" }, events.first { it.id == "E002" },
            ReservationStatus.ACTIVE
        ),
        Reservation(
            "R006", students.first { it.id == "S004" }, events.first { it.id == "E002" },
            ReservationStatus.ACTIVE
        ),
        Reservation(
            "R007", students.first { it.id == "S005" }, events.first { it.id == "E002" },
            ReservationStatus.ACTIVE
        ),
        Reservation(
            "R008", students.first { it.id == "S006" }, events.first { it.id == "E003" },
            ReservationStatus.ACTIVE
        ),
        Reservation(
            "R009", students.first { it.id == "S001" }, events.first { it.id == "E004" },
            ReservationStatus.COMPLETED
        ),
        Reservation(
            "R010", students.first { it.id == "S003" }, events.first { it.id == "E004" },
            ReservationStatus.COMPLETED
        ),
        Reservation(
            "R011", students.first { it.id == "S004" }, events.first { it.id == "E005" },
            ReservationStatus.COMPLETED
        ),
        Reservation(
            "R012", students.first { it.id == "S005" }, events.first { it.id == "E005" },
            ReservationStatus.USER_CANCELLED
        ),
        Reservation(
            "R013", students.first { it.id == "S002" }, events.first { it.id == "E006" },
            ReservationStatus.EVENT_CANCELLED
        ),
        Reservation(
            "R014", students.first { it.id == "S006" }, events.first { it.id == "E006" },
            ReservationStatus.EVENT_CANCELLED
        )
    )

    val administrator = Administrator("admin", "Admin123", "Administrator")
}
