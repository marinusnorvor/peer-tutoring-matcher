# OOP Project – Division of Work (4 People)

## 1. People and Time Slots — Yatra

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
