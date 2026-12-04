package tutoring.model;

import java.util.Objects;

// A time slot is a period of time when a session can take place,
// e.g. Monday 10:00-11:00. Times are written as "HH:mm".
public class TimeSlot {
    private String day;
    private String startTime;
    private String endTime;
    private boolean booked;

    public TimeSlot(String day, String startTime, String endTime) {
        this.day = day;
        this.startTime = startTime;
        this.endTime = endTime;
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

    public void book() {
        this.booked = true;
    }

    public void release() {
        this.booked = false;
    }

    // True if both slots are on the same day and their times cross.
    // 10:00-11:00 and 10:30-11:30 overlap; 10:00-11:00 and 11:00-12:00 do not.
    public boolean overlaps(TimeSlot other) {
        if (other == null || day == null || !day.equalsIgnoreCase(other.day)) {
            return false;
        }
        return toMinutes(startTime) < toMinutes(other.endTime)
                && toMinutes(other.startTime) < toMinutes(endTime);
    }

    // Turns "9:30" or "09:30" into minutes after midnight (570).
    private static int toMinutes(String time) {
        String[] parts = time.trim().split(":");
        return Integer.parseInt(parts[0]) * 60 + Integer.parseInt(parts[1]);
    }

    // Two slots are equal if they have the same day, start and end (booked does not count).
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof TimeSlot)) {
            return false;
        }
        TimeSlot other = (TimeSlot) o;
        return day.equalsIgnoreCase(other.day)
                && startTime.equals(other.startTime)
                && endTime.equals(other.endTime);
    }

    @Override
    public int hashCode() {
        return Objects.hash(day.toLowerCase(), startTime, endTime);
    }

    @Override
    public String toString() {
        return day + " " + startTime + "-" + endTime;
    }
}
