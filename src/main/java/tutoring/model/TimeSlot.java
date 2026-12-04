package tutoring.model;

/**
 * A time slot is a period of time when a tutor is free, e.g. Monday 10:00-11:00.
 * Times are written as "HH:mm" (24-hour clock).
 *
 * Each slot belongs to one tutor (composition in the class diagram), so two tutors
 * who are both free on Monday 10:00-11:00 have two separate TimeSlot objects.
 * That is why TimeSlot does NOT override equals(): booking Kofi's slot must not
 * block Esi's slot at the same time. Use sameTime() to compare the times only.
 */
public class TimeSlot {
    /** Every session is 30 minutes, so a tutor's free time is cut into slots of this length. */
    public static final int SESSION_MINUTES = 30;

    private String day;
    private String startTime;
    private String endTime;
    private boolean booked;

    /**
     * @param day       e.g. Monday
     * @param startTime e.g. 10:00
     * @param endTime   e.g. 11:00
     * @throws IllegalArgumentException if a time is badly written or the end is not after the start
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

    /** Marks the slot as taken. Matcher does this when a session uses it. */
    public void book() {
        this.booked = true;
    }

    /** Makes the slot free again, e.g. when its session is cancelled. */
    public void release() {
        this.booked = false;
    }

    /**
     * True if both slots are on the same day and their times cross.
     * 10:00-11:00 and 10:30-11:30 overlap; 10:00-11:00 and 11:00-12:00 do not.
     */
    public boolean overlaps(TimeSlot other) {
        if (other == null || !day.equalsIgnoreCase(other.day)) {
            return false;
        }
        return toMinutes(startTime) < toMinutes(other.endTime)
                && toMinutes(other.startTime) < toMinutes(endTime);
    }

    /** True if both slots have the same day, start and end time. */
    public boolean sameTime(TimeSlot other) {
        return other != null
                && day.equalsIgnoreCase(other.day)
                && toMinutes(startTime) == toMinutes(other.startTime)
                && toMinutes(endTime) == toMinutes(other.endTime);
    }

    /** How long the slot is, in minutes. 10:00-11:00 gives 60. */
    public int lengthMinutes() {
        return toMinutes(endTime) - toMinutes(startTime);
    }

    /**
     * Turns "9:30" or "09:30" into minutes after midnight (570).
     * Throws an error with a clear message if the time is not written correctly.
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

    /** The opposite of toMinutes(): 570 becomes "09:30". */
    public static String toTime(int minutes) {
        return String.format("%02d:%02d", minutes / 60, minutes % 60);
    }

    @Override
    public String toString() {
        return day + " " + startTime + "-" + endTime;
    }
}
