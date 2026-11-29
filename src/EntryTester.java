import java.time.LocalDate;

public class EntryTester {

    public static void main(String[] args) {
        Entry study1 = new Entry(LocalDate.of(2026, 11, 28), "study", 4.5, 
            "completed my CS19300 project third step");
        Entry workout1 = new Entry(LocalDate.of(2026, 11, 27), "workout", 2.3, 
            "early morning arm day");

        IO.println(study1);
        IO.println(workout1);

        IO.println("Date: " + study1.getDate());
        IO.println("Activity: " + study1.getActivity());
        IO.println("Hours: " + study1.getHours());
        IO.println("Note: " + study1.getNote());
    }
}