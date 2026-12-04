# OOP Project – Division of Work (4 People)

## 1. People and Time Slots — Yayra

- **User** (abstract class)
- **Tutor**
- **Tutee**: `requestSession(...)`, `cancelBooking(s)`, `viewBookings()`
- **TimeSlot**: `overlaps(other)`, `book()`, `release()`
- **InvalidLoginException**
- **LoginView**

## 2. Sessions — Yacine

- **Session** (abstract class): `addTutee(t)`, `cancel()`
- **OneToOneSession**
- **GroupSession**
- **ExamPrepSession**
- Each session subclass implements `maxParticipants()`, `validate()` and `durationMinutes()`.
- **SessionFullException**
- Session tests
- **TutorView**

## 3. Matcher — Richmond

- **Subject**: `equals()`, `hashCode()`
- **Matcher**:
  - `registerTutor(t)`
  - `findTutors(subject)`
  - `bookSession(...)`
  - `cancelSession(s)`
- **BookingConflictException**
- Booking functionality tests and the main booking journey

## 4. Saving and Loading — Marinus

- **Savable**: `toFileString()`, `fromFileString(line)`
- **DataStore**: `saveAll(users, sessions)`, `loadAll()`
- Create the sample data file
- Write the initial collection rationale (Map, List and Set)
- **TuteeView**
- **Main**: launch the JavaFX app, load data at startup and save it on exit
- Saving and loading tests

## Notes

- Keep the class names and method names from the existing class diagram.
- JavaFX views can be completed after the main classes and Matcher are ready.
- The collection rationale is a short written part, not a Java class.

## Integration notes (before submission)

At integration time some parts were still empty on `main`, so Marinus completed them to get the project compiling and running:

- **Session classes** (Yacine's PR #6) were merged as written, then changed to use `Tutor`, `Subject` and `TimeSlot` objects as in the class diagram, so they work with saving and loading.
- **Subject, TimeSlot, BookingConflictException** come from Yacine's commit on the `session-classes` branch. `equals()`/`hashCode()` for Subject, the time checks and `release()` for TimeSlot were added.
- **Matcher, the Tutor/Tutee methods, LoginView, TutorView and InvalidLoginException** were still empty and were written during integration, together with the booking rules (check availability, validate booking, joining groups) and registration.
- **Savable** is now implemented by User, Tutor, Tutee and the three session types, and DataStore saves and loads through it.
- Added `pom.xml` (JavaFX + JUnit 5), `Launcher`, the README, and Session and Matcher tests.
