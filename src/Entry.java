import java.time.LocalDate;

public class Entry {

    private LocalDate date;
    private String activity;
    private double hours;
    private String note;

    public Entry(LocalDate date, String activity, double hours, String note) {
        this.date = date;
        this.activity = activity;
        this.hours = hours;
        this.note = note;
    }

    public LocalDate getDate() {
        return date;
    }
    public String getActivity() {
        return activity;
    }
    public double getHours() {
        return hours;
    }
    public String getNote() {
        return note;
    }

    @Override
    public String toString() {
        return String.format("%s | %s | %.1f hours | %s", date, activity, hours, note);
    }

    public String toCSV() {
        return date + "," + activity + "," + hours + "," + note;
    }
}