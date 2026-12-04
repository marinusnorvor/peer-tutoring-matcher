# Peer Tutoring Matcher

Our CS 213 (Object-Oriented Programming) group project, built in Java with JavaFX.

At Ashesi, students often know a classmate who could help them with a course, but there
is no simple way to find out who teaches what and when they are free. This app fixes that.
Tutors list the subjects they teach and the times they are free. Tutees pick a subject,
choose a tutor and book one of their free times. Tutors can also run group and exam prep
sessions that several tutees can join.

**Group 8:** Marinus, Yacine, Yayra and Richmond

## Running the app

You need Java 17 or newer. JavaFX and JUnit are downloaded by Maven from `pom.xml`.

**In VS Code**, with the Extension Pack for Java installed:

1. Open the project folder and wait for VS Code to finish loading the project.
2. Open `src/main/java/tutoring/Launcher.java`.
3. Click **Run** above the `main` method.

Start the app from `Launcher`, not `Main`. `Main` extends JavaFX's `Application`, and
running it directly gives the error "JavaFX runtime components are missing".

**With Maven:**

```
mvn javafx:run
mvn test
```

### Running from the terminal with javac and java

You can also compile and run the app with just the JDK and a terminal, without an IDE or Maven.

**1. Check that the JDK is installed.** Both of these should print version 17 or newer:

```
java -version
javac -version
```

**2. Download the JavaFX SDK.** JavaFX is not part of the JDK, so download the
**JavaFX 21 SDK** for your system from https://gluonhq.com/products/javafx/ and unzip it
somewhere easy to find, for example `C:\javafx-sdk-21.0.5` on Windows or your home
folder on macOS and Linux. The folder you need is the `lib` folder inside it.

**3. Open a terminal in the project folder** (the folder with this README) and run the
commands for your system. Change the first line to wherever you unzipped the SDK.

**Windows (PowerShell):**

```powershell
$FX = "C:\javafx-sdk-21.0.5\lib"
javac --module-path $FX --add-modules javafx.controls -d out (Get-ChildItem -Recurse -Filter *.java src\main\java).FullName
java --module-path $FX --add-modules javafx.controls -cp out tutoring.Main
```

**macOS and Linux (Terminal):**

```bash
FX=~/javafx-sdk-21.0.5/lib
javac --module-path "$FX" --add-modules javafx.controls -d out $(find src/main/java -name "*.java")
java --module-path "$FX" --add-modules javafx.controls -cp out tutoring.Main
```

The `javac` line compiles every class into an `out` folder, and the `java` line starts
the app. After changing any code, run both lines again.

What the options mean:

- `--module-path` is where the JavaFX files are.
- `--add-modules javafx.controls` loads the JavaFX controls (buttons, lists and so on).
- `-d out` puts the compiled `.class` files in the `out` folder.
- `-cp out` tells Java where to find our compiled classes.

Run these commands from the project folder, because the app reads `sample-data/` and
saves to `data/` relative to the folder you start it from.

### Where the data is kept

The first time the app runs, it loads the example data in `sample-data/`. When you close
the window, everything is saved to a `data/` folder, and the app loads from there after
that. To start again from the example data, delete the `data/` folder.

## Sample accounts

Every sample account uses the password `pass123`.

| Name         | Email                    | Role  | Teaches          |
|--------------|--------------------------|-------|------------------|
| Kofi Mensah  | kofi.mensah@example.com  | Tutor | CS213, MATH141   |
| Esi Boateng  | esi.boateng@example.com  | Tutor | MATH141, ECON101 |
| Yaw Darko    | yaw.darko@example.com    | Tutor | CS213, CS222     |
| Ama Owusu    | ama.owusu@example.com    | Tutee |                  |
| Kwame Asante | kwame.asante@example.com | Tutee |                  |
| Abena Adjei  | abena.adjei@example.com  | Tutee |                  |

You can also register a new tutor or tutee from the login screen.

## Using the app

### As a tutee

1. Choose a subject from the drop-down. It only lists subjects that a tutor teaches,
   so you don't need to know the course code.
2. Pick one of the tutors for that subject.
3. Pick one of their free times and click **Book One-to-One Session**.
4. Or join one of the group or exam prep sessions listed for that subject.
5. Your sessions show under **My bookings**, where you can cancel a booking or leave a group.

### As a tutor

1. Add the subjects you teach.
2. Add your free times, for example Monday 10:00 to 12:00. The app splits this into
   30-minute slots (10:00-10:30, 10:30-11:00, and so on), and each one can be booked
   separately.
3. Open a group session (2 to 5 tutees) or an exam prep session (up to 10 tutees) in one
   of your free slots.
4. See who has booked each slot or joined each session, and cancel a session if needed.

### A quick test

1. Log in as Kofi and add a free time, for example Tuesday 09:00 to 10:00. Log out.
2. Log in as Ama, choose CS213, pick Kofi, pick one of the new times and book it.
3. The booking shows under **My bookings**. Log in as Kwame and the time is gone.
4. Log in as Kofi again and the slot shows who booked it.

## Booking rules

All the rules are in the `Matcher` class, so the screens only call its methods.

- Every session is 30 minutes long.
- A tutee can only book a tutor for a subject they teach, at one of their free times.
- Once a slot is booked or used for a group, nobody else can book it.
- A tutee can't have two sessions at the same time.
- A full group or exam prep session can't be joined.
- Cancelling a one-to-one session frees the slot again. Leaving a group only removes
  that tutee, and the group carries on for the others.

When a rule is broken, the screen shows a red message explaining why.

## How the code is organised

```
src/main/java/tutoring/
  Launcher.java, Main.java   start the app, load the data and save it when the window closes
  model/       User, Tutor, Tutee, Subject, TimeSlot, Session and the three session types
  service/     Matcher, which holds the booking rules
  storage/     the Savable interface and DataStore, for saving and loading
  exception/   BookingConflictException, SessionFullException, InvalidLoginException
  gui/         LoginView, TutorView and TuteeView
src/test/java/tutoring/      JUnit 5 tests
sample-data/                 example users and sessions
docs/                        class diagram, use case diagram, collection rationale, team division
```

## OOP concepts used

- **Abstraction and inheritance:** `User` is abstract, with `Tutor` and `Tutee` as
  subclasses. `Session` is abstract, with `OneToOneSession`, `GroupSession` and
  `ExamPrepSession`.
- **Polymorphism:** each session type has its own `maxParticipants()`, `validate()`,
  `durationMinutes()` and `getTypeName()`. `Matcher` calls these without needing to know
  which type of session it has.
- **Interface:** `User` and `Session` both implement `Savable`, so each class writes itself
  to a line of text and reads itself back. `DataStore` doesn't need to know any class's fields.
- **Encapsulation:** fields are private, and `Session.getTutees()` returns a read-only
  list, so tutees can only be added through `addTutee()`, which checks for space.
- **Exceptions:** `BookingConflictException` and `InvalidLoginException` are checked
  exceptions. `SessionFullException` is unchecked.
- **Collections:** `Matcher` uses a `Map` to find the tutors for a subject, a `List` for
  all sessions and a `Set` for the booked slots. The reasons are in
  `docs/collection-rationale.md`.

## Tests

There are 35 JUnit 5 tests across three classes:

- `SessionTest`: session sizes and rules, time checks, and splitting free time into 30-minute slots
- `MatcherTest`: finding tutors, booking, double booking, groups and cancelling
- `DataStoreTest`: saving and loading users and sessions, and skipping broken lines

## Changes since the Milestone 1 design

- Every session is 30 minutes. `Tutor.addFreeTime()` splits a block of free time into
  30-minute slots.
- Tutees choose a subject from a drop-down instead of typing the course code.
  `Matcher.getSubjects()` gives the list.
- `TimeSlot` doesn't override `equals()`. Each tutor owns their own slots (composition),
  so Kofi's Monday 10:00 and Esi's Monday 10:00 have to count as two different slots
  in the `bookedSlots` set. `sameTime()` compares just the times.
- `Matcher` has a few extra methods: `createGroupSession`, `createExamPrepSession`,
  `joinSession`, `cancelBooking`, `findOpenSessions`, `getSubjects`, `findSessionAt`,
  `updateTutor`, `removeFreeSlot` and `addSession`.
- `ExamPrepSession.examDate` is a `LocalDate` instead of a `String`.
- `Tutee.requestSession`, `joinSession` and `cancelBooking` take the `Matcher`, so all
  the rules stay in one place.
- Session types have a `getTypeName()` method for showing the type on screen.
