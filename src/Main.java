import java.time.LocalDate;
import java.util.ArrayList;
import java.io.File;
import java.io.FileWriter;
import java.time.format.DateTimeParseException;
import java.io.IOException;
import java.io.BufferedReader;
import java.io.FileReader;

public class Main {
    public static void main(String[] args) {
        IO.println("Tracker started.");
        IO.println("To see the commands type 'help'");

        ArrayList<Entry> entryList = loadEntriesCSV();

        boolean running = true;

        while (running) {
            String input = IO.readln("# ");

            if (input == null) {
                break;
            }

            String modInput = input.trim().toLowerCase();

            if (modInput.equals("help")) {
                helpCommand();
            } else if (modInput.equals("log")) {
                logEntry(entryList);
            } else if (modInput.equals("quit")) {
                running = false;
            } else if (modInput.equals("stats")) {
                stats(entryList);
            } else if (modInput.isEmpty()) {
                //in case user just presses enter
                continue;
            } else {
                IO.println("Invalid command: " + modInput);
                IO.println("To see the commands type 'help'");
            }
        }

        IO.println("Tracker ended.");
    }

    public static void helpCommand() {
        IO.println("Command list:");
        IO.println("help: displays a list of commands");
        IO.println("quit: exits the program");
        IO.println("log: adds a study or workout entry");
        IO.println("stats: displays weeks study/workout hours");
    }

    public static boolean isValidActivity(String activity) {
        return activity.equals("workout") || activity.equals("study");
    }

    public static boolean isValidHours(double hours) {
        return hours > 0 && hours <= 24;
    }

    public static void logEntry(ArrayList<Entry> entryList) {
        String activity = IO.readln("Enter the activity type (workout or study): ");
        
        if (activity == null) {
            return;
        }
        
        activity = activity.trim().toLowerCase();

        if (!isValidActivity(activity)) {
            IO.println("Activity must be 'workout' or 'study'. Did not save entry.");
            return;
        }

        String strHours = IO.readln("Enter the number of hours the activity lasted: ");
        if (strHours == null) {
            return;
        }
        double hours; 
        
        try {
            hours = Double.parseDouble(strHours);
        } catch (NumberFormatException e) {
            IO.println("The hours needs to be a valid number like 2.8");
            return;
        }

        if (!isValidHours(hours)) {
            IO.println("Hours must be over 0 and less than or equal to 24. Did not save entry.");
            return;
        }

        String note = IO.readln("Enter a note for the activity: ");
        if (note == null) {
            return;
        }

        note = note.trim();

        Entry entry = new Entry (LocalDate.now(), activity, hours, note);
        entryList.add(entry);
        saveEntry(entry);

        IO.println("\nLogged new entry: " + entry);

        IO.println("\nEntries stored:");
        for (Entry e : entryList) {
            IO.println(" " + e);
        }
    }

    public static void saveEntry(Entry entry) {
        new File("data").mkdirs();

        try (FileWriter fw = new FileWriter("data/entries.csv", true)) {
            fw.write(entry.toCSV() + "\n");
        } catch (IOException e) {
            IO.println("Entry was not saved: " + e.getMessage());
        }
    }

    public static ArrayList<Entry> loadEntriesCSV() {
        ArrayList<Entry> entryList = new ArrayList<>();

        File file = new File("data/entries.csv");
        if (!file.exists()) {
            return entryList;
        }

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            while (true) {
                String line = br.readLine();
                if (line == null) {
                    break;
                }
                if (line.isBlank()) {
                    continue;
                }
                
                String[] parts = line.split(",", 4);
                if (parts.length != 4) {
                    IO.println("Line is broken: " + line);
                    continue;
                }

                try {
                    LocalDate date = LocalDate.parse(parts[0]);
                    String activity = parts[1];
                    double hours = Double.parseDouble(parts[2]);
                    String note = parts[3];

                    entryList.add(new Entry(date, activity, hours, note));

                } catch (DateTimeParseException | NumberFormatException e) {
                    IO.println("Line is broken: " + line);
                }

            }
        } catch (IOException e) {
            IO.println("Could not read the saved entries " + e.getMessage());
        }
        return entryList;
    }

    public static void stats(ArrayList<Entry> entryList) {
        LocalDate today = LocalDate.now();

        LocalDate monday = today.minusDays(today.getDayOfWeek().getValue() - 1);
        LocalDate sunday = monday.plusDays(6);

        double[] workoutHours = new double[7];
        double[] studyHours = new double[7];
        double totalWorkoutHours = 0;
        double totalStudyHours = 0;

        for (Entry e : entryList) {
            LocalDate date = e.getDate();

            if (date.isBefore(monday) || date.isAfter(sunday)) {
                continue;
            }

            int dayIndex = date.getDayOfWeek().getValue() - 1;

            if (e.getActivity().equals("workout")) {
                workoutHours[dayIndex] += e.getHours();
                totalWorkoutHours += e.getHours();
            } else if (e.getActivity().equals("study")) {
                studyHours[dayIndex] += e.getHours();
                totalStudyHours += e.getHours();
            }
        }

        String[] days = {"Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun"};

        IO.println("\nThis week (" + monday + " to " + sunday + "):");
        IO.println(String.format("Workout Total: %.1f hours", totalWorkoutHours));
        IO.println(String.format("Study Total: %.1f hours", totalStudyHours));

        IO.println("\nDay | Workout Hours | Study Hours | Chart");
        for (int i = 0; i < 7; i++) {
            String chart = makeChart(workoutHours[i], 'W') + makeChart(studyHours[i], 'S');
            IO.println(String.format("%s | %.1f | %.1f | %s", days[i], workoutHours[i], studyHours[i], chart));
        }
        IO.println("\nKey: Workout = 'W', Study = 'S' (half hour segments)");
    }

    public static String makeChart(double hours, char symbol) {
        int length = (int) Math.round(hours * 2);
        return String.valueOf(symbol).repeat(length);
    }
}