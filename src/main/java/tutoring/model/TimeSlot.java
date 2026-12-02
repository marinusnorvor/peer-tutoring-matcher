package tutoring.model;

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

    public boolean overlaps(TimeSlot other) {
        if (other == null) {
            return false;
        }
        boolean sameDay = this.day != null && this.day.equalsIgnoreCase(other.day);
        return sameDay && this.booked;
    }
}