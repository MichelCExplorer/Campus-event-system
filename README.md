# Campus Community Management System

## Member B: Community Event Management (QHO543 AE1)

This two-member group project currently runs Member B's administrator module directly, without login. Tasks 4, 5 and 6 are implemented. Member A's student-facing services and menu are reserved for later integration. No database, authentication, student registration, analytics or Member C functionality is required or implemented.

### Responsibilities and behaviour

- **Task 4:** View all, upcoming, completed or cancelled events. Each record shows its organiser, schedule, location, capacity, reservation count, remaining capacity, status and availability. Empty filters produce a message. E002 is Upcoming with Full availability.
- **Task 5:** Add an Upcoming event with a generated ID (E007, E008, etc.). Modify title, category, organiser, date, time, location or capacity. IDs and reservations are preserved. Only Upcoming events can be modified; this additional rule protects historical records. Status cannot be edited here.
- **Task 6:** List upcoming events, select one and confirm Y/N. Cancellation retains the event, changes only Active reservations to Event Cancelled, and reports the affected count. N leaves all data unchanged. Completed and Cancelled events cannot be cancelled.

### Technology and setup

Kotlin/JVM 2.4.0, Java 17, Gradle 9.6.0 with Kotlin DSL and the existing wrapper, Kotlin Test with JUnit 5, console I/O, Git/GitHub. Existing Kotlin and wrapper versions are preserved.

Open this directory in IntelliJ IDEA as a Gradle project. Under Project Structure choose an installed JDK 17 as Project SDK. Under Settings > Build Tools > Gradle choose JDK 17 as Gradle JVM and use the Gradle wrapper. Sync Gradle, then run the gutter action beside `main` in `Main.kt`. The Gradle toolchain also targets JDK 17. Dependency downloads require network access on the first build.

Windows PowerShell:

```powershell
.\gradlew.bat clean build
.\gradlew.bat test
.\gradlew.bat run --console=plain
```

Linux/macOS:

```sh
./gradlew clean build
./gradlew test
./gradlew run --console=plain
```

Gradle run forwards standard input. Alternatively run the installed distribution after `gradlew.bat installDist` using `build/install/CampusCommunityManagementSystem/bin/CampusCommunityManagementSystem.bat`.

### Directory structure

```text
CampusCommunityManagementSystem/
|-- gradle/wrapper/
|   |-- gradle-wrapper.jar
|   `-- gradle-wrapper.properties
|-- src/
|   |-- main/
|   |   |-- kotlin/
|   |   |   |-- data/SeedData.kt
|   |   |   |-- model/
|   |   |   |   |-- Administrator.kt
|   |   |   |   |-- CommunityEvent.kt
|   |   |   |   |-- EventStatus.kt
|   |   |   |   |-- Organiser.kt
|   |   |   |   |-- Reservation.kt
|   |   |   |   |-- ReservationStatus.kt
|   |   |   |   `-- Student.kt
|   |   |   |-- service/AdminEventService.kt
|   |   |   |-- ui/AdminConsoleMenu.kt
|   |   |   `-- Main.kt
|   |   `-- resources/
|   `-- test/kotlin/AdminEventServiceTest.kt
|-- .gitignore
|-- build.gradle.kts
|-- gradle.properties
|-- gradlew
|-- gradlew.bat
|-- settings.gradle.kts
`-- README.md
```

Member A's `EventService.kt`, `ReservationService.kt`, `StudentService.kt`, `ConsoleMenu.kt`, `EventServiceTest.kt` and `ReservationServiceTest.kt` were absent and deliberately remain unimplemented. They will occupy their specified service, ui and test directories during integration. Empty resources is intentional.

### OOP design and shared models

`Main.kt` only wires dependencies. `AdminConsoleMenu` owns iterative menus, prompts and formatting; its injected input/output functions allow console behaviour to be tested. `AdminEventService` owns validation, filtering, atomic modification, cancellation and capacity rules. It receives shared mutable collections through its constructor and returns records, lists or counts. Invalid operations throw meaningful `IllegalArgumentException`s that the UI catches.

- `Student`: immutable seeded student ID, name, course, email, username and password.
- `Administrator`: seeded username, password and role; no authentication logic.
- `Organiser`: immutable organiser name, associated with each event.
- `CommunityEvent`: immutable event ID, LocalDate/LocalTime schedule, organiser association and editable attributes with module-internal setters. All application changes pass through the service. Kotlin internal visibility is a module boundary; integration code must follow the same service discipline.
- `Reservation`: immutable reservation/student/event IDs and mutable status for shared reservation workflows.
- `EventStatus` and `ReservationStatus`: type-safe enums with readable display labels.
- `EventDetails`: validated input value object used for creation and modification.

Models did not exist at inspection, so no existing shared constructors or Member A implementations were changed.

### Shared memory and exact initial data

`SeedData.shared` is lazy and initialized once per execution. The single store contains six students (S001-S006), one administrator (`admin`, `Admin123`, Administrator), six events (E001-E006) and fourteen reservations (R001-R014), with the exact assessment values. Tests use `SeedData.fresh()` for independent object graphs. The application never resets or reseeds the shared store while running. Restart restores the original data. Runtime changes are never written to files.

| Event | Title | Date/time (2026) | Capacity | Status | Count / remaining |
|---|---|---|---:|---|---|
| E001 | Python Coding Workshop | 14 Oct 14:00 | 6 | Upcoming | 2 / 4 |
| E002 | Five-a-Side Football | 16 Oct 17:00 | 4 | Upcoming (Full) | 4 / 0 |
| E003 | Careers in Technology | 20 Oct 13:00 | 6 | Upcoming | 1 / 5 |
| E004 | Student Wellbeing Workshop | 05 Oct 11:00 | 5 | Completed | 2 / 3 |
| E005 | Community Volunteering Day | 02 Oct 09:00 | 6 | Completed | 1 / 5 |
| E006 | International Students Social | 18 Oct 18:00 | 5 | Cancelled | 0 / 5 |

Counts are calculated on every request: Upcoming counts Active reservations, Completed counts Completed reservations, and Cancelled counts zero. User Cancelled and Event Cancelled records occupy no capacity. Remaining capacity is numerical capacity minus the relevant count, clamped to zero. Reservations are permitted only if status is Upcoming and capacity remains; numerical space on a historical event does not make it available. Statuses never change automatically with the computer date.

### Validation and cancellation

Text fields are trimmed and cannot be blank. Categories are free text. Strict English dates use `dd MMM yyyy` (internally `uuuu` for strict year parsing); times use exactly `HH:mm`. Impossible dates, 24:00, malformed times, nonnumeric capacities, and nonpositive capacities are rejected and reprompted. Service validation also protects programmatic callers. New IDs derive from the highest existing numeric E suffix; duplicate initial IDs are rejected. IDs entered at the console are trimmed and matched without case sensitivity. Capacity cannot fall below occupied reservations. Validation happens before mutation. Invalid menu choices retry, menus use loops, and EOF exits gracefully even from nested prompts.

Cancelling E001 changes E001 from Upcoming to Cancelled, R001 and R002 from Active to Event Cancelled, and preserves R003 as User Cancelled. All fourteen reservations and all six events remain stored. E001 moves from the Upcoming filter to Cancelled. Completed reservations are also preserved. The service's cancellation method represents an already-confirmed command; the UI obtains confirmation before calling it.

### Demonstration

1. Choose `1`, then `2`: E001 shows 2 reservations / 4 places, E002 shows Full, E003 shows 5 places. Choose `0` to return.
2. Choose `2`, then `1`. Enter `Java Programming Workshop`, `Academic`, `David Smith`, `20 Dec 2026`, `10:00`, `Computing Lab B15`, `30`. Output includes `Event successfully created!`, E007 and Upcoming.
3. In Add and Modify choose `2`, enter E002, choose `7`, enter `3`: capacity is rejected. Choose `7`, enter `6`: modification succeeds and remaining capacity is 2. Use `0` twice to return.
4. Choose `3`, E001, Y. Output includes:

```text
Event cancelled successfully.
Event ID: E001
Updated Status: Cancelled
Affected Reservations: 2
```

5. View Upcoming and Cancelled filters to verify E001 moved. Choose `0` to exit from the main menu. Repeat cancellation with N to demonstrate unchanged data.

### Tests

`AdminEventServiceTest.kt` covers the 30 required scenarios plus historical record protection, atomic failures, trimming, blank fields, generated ID gaps, duplicate initial IDs, singleton/fresh seeds, completed reservation preservation, declined confirmation, invalid console input and EOF. Each JUnit test gets a fresh store. Reports are generated at `build/reports/tests/test/index.html`. Build/test results for this implementation are reported separately after execution.

### Git and integration

Work is on branch `memberB`. The repository initially had no commits and had staged starter/IDE files; those were preserved. No commits, pushes, merges or history rewrites are performed automatically. To start later from a shared committed repository: `git switch memberB` (or `git switch -c memberB` when absent). Review changes before staging. Push only with the owner's approval.

Suggested meaningful commits for actual reviewed changes:

- Implement Member B administrator menu and event viewing
- Implement event creation validation and modification
- Implement event cancellation and associated reservation updates
- Add administrator service unit tests
- Document Member B implementation

For Member A integration, inject `SeedData.shared.events` and `.reservations` into both modules. Do not call `fresh()` in application modules or copy the collections. Reuse these models, enums and the shared student/administrator lists. Member A's reservation creation validation must reject any event whose status is not Upcoming, and check live capacity. Changes to an existing event and reservation status are visible through the same shared object references. The student/admin selection menu is deferred to integration.

Limitations: console-only, single-process in-memory operation, no persistence or concurrency guarantees. Stored assessment passwords are seed values only. There are no arbitrary future-date, category-list or other scheduling restrictions. Full is derived availability, not an event status. Dates in the compulsory dataset remain exactly as supplied even when past.

### Verified execution results

Verified locally using the existing Gradle 9.6.0 wrapper and installed JDK 17:

- `gradlew.bat clean build --console=plain`: BUILD SUCCESSFUL (2m 5s).
- `gradlew.bat test installDist --console=plain`: BUILD SUCCESSFUL; final suite has **45 tests, 0 failures, 0 errors, 0 skipped**.
- `gradlew.bat run --console=plain` with scripted console input: BUILD SUCCESSFUL. Viewed all filters, created E007, rejected E002 capacity 3, increased it to 6 (2 remaining), declined E001 cancellation, then confirmed it (2 affected), verified updated filters, and exited normally.
- Exact initial event attributes, student attributes, administrator account, reservation IDs/links and statuses are checked by automated tests. E001 cancellation preserves R003 and all fourteen reservation records.
- `git diff --check` reported no whitespace errors. The existing staged starter files and pre-existing IDE changes were preserved. No Member A or Member C features were added.

The initial Java wrapper download timed out; the identical distribution was downloaded with curl and placed in the local Gradle wrapper cache. No wrapper configuration or JAR was replaced. The console transcript is available locally at `build/console-demo.txt` (ignored build output).
