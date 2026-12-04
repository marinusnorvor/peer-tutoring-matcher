# Collection Rationale

The `Matcher` class keeps the program's data in three collections: a **Map**, a **List** and a **Set**. Each one was picked because of how that data is used.

## Map — `Map<Subject, List<Tutor>> tutorsBySubject`

The most common question the program answers is "which tutors teach this subject?". A `Map` stores each `Subject` as a key, and its value is the list of tutors who teach it. This gives us the answer straight away with `get(subject)`, without looping through every tutor and checking their subjects one by one.

For this to work, `Subject` overrides `equals()` and `hashCode()`, so that two `Subject` objects with the same course code are treated as the same key.

## List — `List<Session> sessions`

Sessions are kept in a `List` because:

- the order matters: sessions stay in the order they were booked, which is also the order they are saved to and loaded from the file;
- we mostly go through all of them, for example to show a tutee their bookings or to save them;
- two sessions can look alike (same subject, same day), so we should not block duplicates.

## Set — `Set<TimeSlot> bookedSlots`

A time slot can only be booked once, and a `Set` does not allow duplicates. Before a new booking is made, `Matcher` checks `bookedSlots.contains(slot)`. If the slot is already in the set, it is taken and a `BookingConflictException` is thrown. When a session is cancelled, its slot is removed from the set so it can be booked again.

Each tutor has their own `TimeSlot` objects, so `TimeSlot` does not override `equals()`. This means the set holds each tutor's actual slot objects: Kofi's Monday 10:00 and Esi's Monday 10:00 are two different entries, and booking one does not block the other.

## Also used in `DataStore`

When loading, `DataStore` uses a `Map<Integer, User>` from user ID to user. Sessions are saved with only the IDs of their tutor and tutees, so this map lets each session find the right `User` objects quickly when the file is read back.
