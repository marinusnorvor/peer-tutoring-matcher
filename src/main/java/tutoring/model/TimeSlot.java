package tutoring.model;

/**
 * A time when a tutor is free, like Monday 10:00-10:30. Times use the 24-hour clock.
 *
 * Each slot belongs to one tutor (composition in our class diagram), so two tutors
 * free at the same time have two separate TimeSlot objects. We don't override
 * equals(), because booking Kofi's slot shouldn't block Esi's slot at the same time.
 * sameTime() compares just the times.
 */
public class TimeSlot {
    /** Every session is 30 minutes, so free time is cut into slots this long. */
    public static final int SESSION_MINUTES = 30;

    private String day;
    private String startTime;
    private String endTime;
    private boolean booked;

    /**
     * @param day       like Monday
     * @param startTime like 10:00
     * @param endTime   like 10:30
     * @throws IllegalArgumentException if a time is in the wrong format or the end isn't after the start
     */
    public TimeSlot(String day, String startTime, String endTime) {
        if (day == null || day.trim().isEmpty()) {
            throw new IllegalArgumentException("Please give a day.");
        }
        if (toMinutes(endTime) <= toMinutes(startTime)) {
            throw new IllegalArgumentException("The end time must be after the start time.");
        }
        this.day = day.trim();
        this.startTime = startTime.trim();
        this.endTime = endTime.trim();
        this.booked = false;
    }

    public String getDay() {
        return day;
    }

    public String getStartTime() {
        return startTime;
    }

    public String getEndTime() {
        return endTime;
    }

    public boolean isBooked() {
        return booked;
    }

    /** Marks the slot as taken when a session uses it. */
    public void book() {
        this.booked = true;
    }

    /** Frees the slot again, e.g. when its session is cancelled. */
    public void release() {
        this.booked = false;
    }

    /**
     * True if the slots are on the same day and their times cross.
     * 10:00-11:00 and 10:30-11:30 overlap, but 10:00-11:00 and 11:00-12:00 don't.
     */
    public boolean overlaps(TimeSlot other) {
        if (other == null || !day.equalsIgnoreCase(other.day)) {
            return false;
        }
        return toMinutes(startTime) < toMinutes(other.endTime)
                && toMinutes(other.startTime) < toMinutes(endTime);
    }

    /** True if both slots have the same day, start and end. */
    public boolean sameTime(TimeSlot other) {
        return other != null
                && day.equalsIgnoreCase(other.day)
                && toMinutes(startTime) == toMinutes(other.startTime)
                && toMinutes(endTime) == toMinutes(other.endTime);
    }

    /** Length in minutes, so 10:00-11:00 gives 60. */
    public int lengthMinutes() {
        return toMinutes(endTime) - toMinutes(startTime);
    }

    /**
     * Turns "9:30" or "09:30" into minutes after midnight (570).
     * Throws IllegalArgumentException if the time is in the wrong format.
     */
    public static int toMinutes(String time) {
        if (time == null || !time.trim().matches("\\d{1,2}:\\d{2}")) {
            throw new IllegalArgumentException("Write times like 09:30 (got \"" + time + "\").");
        }
        String[] parts = time.trim().split(":");
        int hours = Integer.parseInt(parts[0]);
        int minutes = Integer.parseInt(parts[1]);
        if (hours > 23 || minutes > 59) {
            throw new IllegalArgumentException(time + " is not a real time.");
        }
        return hours * 60 + minutes;
    }

    /** Opposite of toMinutes(): 570 becomes "09:30". */
    public static String toTime(int minutes) {
        return String.format("%02d:%02d", minutes / 60, minutes % 60);
    }

    @Override
    public String toString() {
        return day + " " + startTime + "-" + endTime;
    }
}
