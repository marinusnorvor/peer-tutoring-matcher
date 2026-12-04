# Peer Tutoring Matcher

A JavaFX application that helps Ashesi students find a peer tutor and book a session.
Tutors register, choose the subjects they teach and add their free times. Tutees search
by subject, pick a tutor and a free time, and book. Tutors can also open group and exam
prep sessions that tutees join. The system prevents double booking and saves all data to files.

CS 213 Object-Oriented Programming, Group 8: Marinus, Yacine, Yayra, Richmond.

## How to run

You need **Java 17 or newer**.

**In VS Code** (with the "Extension Pack for Java"): open this folder, wait for the
project to load (it reads `pom.xml` and downloads JavaFX and JUnit), then open
`src/main/java/tutoring/Launcher.java` and click **Run**.

**With Maven:**

```
mvn javafx:run     # start the app
mvn test           # run the tests
```

The first time, the app loads the example data in `sample-data/`. When you close the window,
everything is saved to `data/`, and from then on the app loads from there.
Delete the `data/` folder to start again from the sample data.

## Sample logins

All sample accounts use the password `pass123`.

| Name         | Email                    | Role  | Teaches                |
|--------------|--------------------------|-------|------------------------|
| Kofi Mensah  | kofi.mensah@example.com  | Tutor | CS213, MATH141         |
| Esi Boateng  | esi.boateng@example.com  | Tutor | MATH141, ECON101       |
| Yaw Darko    | yaw.darko@example.com    | Tutor | CS213, CS222           |
| Ama Owusu    | ama.owusu@example.com    | Tutee |                        |
| Kwame Asante | kwame.asante@example.com | Tutee |                        |
| Abena Adjei  | abena.adjei@example.com  | Tutee |                        |

**Try the main journey:** log in as Kofi and add a free time → log out → log in as Ama,
search `CS213`, pick Kofi, pick that time and book it → the booking appears under "My bookings".

## What it does

- Register and log in as a tutor or a tutee.
- Tutors add and remove subjects and free times, open group (2-5 students) or exam prep
  sessions, and cancel sessions.
- Tutees find tutors by subject, book a one-to-one session in a tutor's free time,
  join group or exam prep sessions, and cancel bookings.
- Every booking is checked: the tutor must teach the subject and be free, nobody can be
  booked twice at the same time, and full sessions cannot be joined. Errors are shown on screen.
- All users, free times and sessions are saved to text files.

## Project structure

```
src/main/java/tutoring/
  Main.java, Launcher.java   start the app, load data at start and save it on exit
  model/      User, Tutor, Tutee, Subject, TimeSlot, Session and the three session types
  service/    Matcher - all the booking rules
  storage/    Savable interface and DataStore
  exception/  BookingConflictException, SessionFullException, InvalidLoginException
  gui/        LoginView, TutorView, TuteeView (JavaFX)
src/test/java/tutoring/      JUnit 5 tests for sessions, booking rules and saving/loading
sample-data/                 example users and sessions
docs/                        class diagram, use case diagram, collection rationale, team division
```

## Changes since the Milestone 1 design

- `TimeSlot` does not override `equals()`. Each tutor has their own slot objects
  (composition), so Kofi's Monday 10:00 and Esi's Monday 10:00 must count as two different
  slots in the `bookedSlots` set. `sameTime()` compares two slots' times instead.
- `Matcher` has a few extra methods: `createGroupSession`, `createExamPrepSession`,
  `joinSession`, `cancelBooking`, `findOpenSessions`, `updateTutor`, `removeFreeSlot`
  and `addSession` (used when loading).
- `ExamPrepSession.examDate` is a `LocalDate` instead of a `String`.
- `Tutee.requestSession`, `joinSession` and `cancelBooking` take the `Matcher`, so the
  booking rules stay in one place.
