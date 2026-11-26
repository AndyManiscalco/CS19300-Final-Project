public class Main {
    public static void main(String[] args) {
        IO.println("Tracker started.");
        IO.println("To see the commands type 'help'");

        boolean running = true;

        while (running) {
            String input = IO.readln("# ");

            if (input == null) {
                break;
            }
            String modInput = input.trim().toLowerCase();

            if (modInput.equals("help")) {
                helpCommand();
            } else if (modInput.equals("quit")) {
                running = false;
            } else if (modInput.isEmpty()) {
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
    }
}