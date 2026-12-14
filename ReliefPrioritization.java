import java.util.Arrays;
import java.util.Scanner;

// ===================== DESIGN HELPER =====================
// Color rules:
//   RED    = severe        YELLOW = moderate        GREEN = less
//   Menu and general screens use only RED and WHITE (or plain white text).
class Style {
    // Set to false if your console shows strange symbols (e.g. Eclipse console, old Windows cmd)
    static final boolean USE_COLOR = false;

    static final String RESET  = "\u001B[0m";
    static final String BOLD   = "\u001B[1m";
    static final String RED    = "\u001B[31m";
    static final String GREEN  = "\u001B[32m";
    static final String YELLOW = "\u001B[33m";
    static final String WHITE  = "\u001B[97m";

    static final int WIDTH = 56;

    // Width of your console window in characters. Change this number to
    // shift the title left (smaller) or right (larger) until it looks centered.
    static final int SCREEN_WIDTH = 120;

    // Spaces needed to push the title box to the middle of the screen
    static String margin() {
        return " ".repeat(Math.max(0, (SCREEN_WIDTH - (WIDTH + 2)) / 2));
    }

    // Wraps text in a color (or returns plain text when colors are off)
    static String paint(String color, String text) {
        return USE_COLOR ? color + text + RESET : text;
    }

    // Left-aligns text to a fixed width. Always pad BEFORE painting so columns line up.
    static String pad(String text, int width) {
        return String.format("%-" + width + "s", text);
    }

    static String center(String text, int width) {
        int total = Math.max(0, width - text.length());
        int left = total / 2;
        return " ".repeat(left) + text + " ".repeat(total - left);
    }

    // Red and white boxed title for the main menu
    static void banner(String title, String subtitle) {
        String edge = "+" + "=".repeat(WIDTH) + "+";
        System.out.println();
        String m = margin();
        System.out.println(m + paint(BOLD + RED, edge));
        System.out.println(m + paint(BOLD + RED, "|") + paint(BOLD + WHITE, center(title, WIDTH)) + paint(BOLD + RED, "|"));
        System.out.println(m + paint(BOLD + RED, "|") + paint(WHITE, center(subtitle, WIDTH)) + paint(BOLD + RED, "|"));
        System.out.println(m + paint(BOLD + RED, edge));
    }

    // Section title with a line under it
    static void header(String title) {
        System.out.println();
        System.out.println(paint(BOLD + WHITE, ">> " + title));
        System.out.println(paint(WHITE, "-".repeat(WIDTH)));
    }

    // Menu option: red number, white text
    static void menuItem(String number, String text) {
        System.out.println("  " + paint(BOLD + RED, "[" + number + "]") + " " + paint(WHITE, text));
    }

    static void prompt(String text) {
        System.out.print(paint(BOLD + WHITE, text));
    }

    static void success(String text) {
        System.out.println(paint(BOLD + WHITE, "[ OK ] " + text));
    }

    static void error(String text) {
        System.out.println(paint(BOLD + WHITE, "[ !! ] " + text));
    }

    static void info(String text) {
        System.out.println(paint(WHITE, "[ i  ] " + text));
    }

    // Severity color: 3 = severe (red), 2 = moderate (yellow), 1 = less (green)
    static String levelColor(int level) {
        if (level == 3) return BOLD + RED;
        if (level == 2) return BOLD + YELLOW;
        return BOLD + GREEN;
    }
}

// Each relief request is stored as one Request object
class Request {
    String name;        // household / requester
    String barangay;
    String notes;       // exact Location/landmark, floor level, access hazards (shown, not scored)
    int urgency;        // 3 = Life-Threatening, 2 = High/Urgent, 1 = Moderate
    int members;        // actual number of family members
    boolean vulnerable; // has a bedridden or PWD member
    int damage;         // 3 = greatly affected, 2 = fairly affected, 1 = less affected
    int score;          // computed priority score

    Request(String name, String barangay, String notes, int urgency,
            int members, boolean vulnerable, int damage) {
        this.name = name;
        this.barangay = barangay;
        this.notes = notes;
        this.urgency = urgency;
        this.members = members;
        this.vulnerable = vulnerable;
        this.damage = damage;
        this.score = calculateScore();
    }

    // Converts the real number of members into the 1-3 scale
    int familyScore() {
        if (members >= 7) return 3;
        if (members >= 4) return 2;
        return 1;
    }

    // Urgency is multiplied by 10 so it always outweighs the other factors
    // (the other factors add at most 3 + 3 + 2 = 8 points)
    int calculateScore() {
        int score = urgency * 10 + familyScore() + damage;
        if (vulnerable) {
            score += 2;
        }
        return score;
    }

    String urgencyLabel() {
        if (urgency == 3) return "Life-Threatening";
        if (urgency == 2) return "High / Urgent";
        return "Moderate";
    }

    String damageLabel() {
        if (damage == 3) return "Great";
        if (damage == 2) return "Fair";
        return "Less";
    }
}

public class ReliefPrioritization {

    static final int MAX = 100;
    static Request[] requests = new Request[MAX];
    static int count = 0;

    public static void main(String[] args) {
        Scanner input = new Scanner(System.in);
        boolean running = true;

        // Sample data so the list is not empty (deliberately NOT in priority order)
        requests[count++] = new Request("Santos", "Brgy. Tacas", "Near the chapel, 2nd floor", 1, 3, false, 1);
        requests[count++] = new Request("Reyes", "Brgy. Jaro", "Blue house, ground floor, road blocked", 3, 5, true, 3);
        requests[count++] = new Request("Cruz", "Brgy. Mandurriao", "Beside the school, roof", 2, 8, false, 2);
        requests[count++] = new Request("Garcia", "Brgy. Tacas", "Yellow gate, 2nd floor", 1, 9, true, 3);
        requests[count++] = new Request("Lopez", "Brgy. Molo", "Near the plaza, ground floor", 3, 2, false, 2);

        while (running) {
            Style.banner("TYPHOON RELIEF REQUEST PRIORITIZATION", "Help the people who need it the most, first");
            System.out.println();
            Style.menuItem("1", "Show Requests (unsorted)");
            Style.menuItem("2", "Add New Data/Request");
            Style.menuItem("3", "Sort Requests");
            Style.menuItem("4", "Exit");
            System.out.println();
            Style.prompt("Choose: ");
            String choice = input.nextLine().trim();
            System.out.println();

            switch (choice) {
                case "1":
                    Style.header("REQUESTS IN THE ORDER THEY WERE RECEIVED");
                    display(requests, count);
                    break;

                case "2":
                    addRequest(input);
                    break;

                case "3":
                    // copy so the original list stays in the order received
                    Request[] sorted = Arrays.copyOf(requests, count);
                    insertionSort(sorted, count);
                    Style.header("INSERTION SORT (HIGHEST TO LOWEST PRIORITY)");
                    display(sorted, count);
                    if (count > 0) {
                        System.out.println();
                        System.out.println(Style.paint(Style.BOLD + Style.WHITE, ">>> SERVE FIRST: " + sorted[0].name
                                + " (" + sorted[0].barangay + ")"));
                    }
                    break;

                case "4":
                    Style.success("Stay safe. Prioritize those who need help the most.");
                    running = false;
                    break;

                default:
                    Style.error("Invalid choice. Please try again.");
            }
        }
    }

    // Asks the user for the details of one request and adds it to the list
    static void addRequest(Scanner input) {
        if (count >= MAX) {
            Style.error("The list is full.");
            return;
        }

        Style.header("ADD NEW REQUEST");

        Style.prompt("Name of household/requester: ");
        String name = input.nextLine().trim();
        Style.prompt("Barangay: ");
        String barangay = input.nextLine().trim();
        Style.prompt("Exact Location/Landmark / Floor level / Access hazards: ");
        String notes = input.nextLine().trim();

        Style.header("URGENCY");
        System.out.println("  " + Style.paint(Style.levelColor(3), "3 - Life-Threatening")
                + Style.paint(Style.WHITE, " (trapped by rising flood, collapse, landslide, medical emergency)"));
        System.out.println("  " + Style.paint(Style.levelColor(2), "2 - High/Urgent")
                + Style.paint(Style.WHITE, " (stranded with rising water, no shelter in strong wind)"));
        System.out.println("  " + Style.paint(Style.levelColor(1), "1 - Moderate")
                + Style.paint(Style.WHITE, " (food, water, clothing, charging; no immediate danger)"));
        int urgency = readInt(input, "Urgency (1-3): ", 1, 3);

        System.out.println();
        int members = readInt(input, "Number of family members: ", 1, 50);

        Style.prompt("Is there a bedridden or PWD member? (y/n): ");
        boolean vulnerable = input.nextLine().trim().equalsIgnoreCase("y");

        Style.header("DAMAGE LEVEL OF THE AREA");
        System.out.println("  " + Style.paint(Style.levelColor(3), "3 - Greatly affected") + "   "
                + Style.paint(Style.levelColor(2), "2 - Fairly affected") + "   "
                + Style.paint(Style.levelColor(1), "1 - Less affected"));
        int damage = readInt(input, "Damage level (1-3): ", 1, 3);

        requests[count] = new Request(name, barangay, notes, urgency, members, vulnerable, damage);
        count++;
        System.out.println();
        Style.success("Request added.");
    }

    // Keeps asking until the user types a whole number between min and max
    static int readInt(Scanner input, String prompt, int min, int max) {
        while (true) {
            Style.prompt(prompt);
            try {
                int value = Integer.parseInt(input.nextLine().trim());
                if (value >= min && value <= max) {
                    return value;
                }
            } catch (NumberFormatException e) {
                // not a number, fall through to the message below
            }
            Style.error("Invalid. Enter a number from " + min + " to " + max + ".");
        }
    }

    // Insertion sort: highest score first.
    // If two scores are equal, the household with more members goes first.
    static void insertionSort(Request[] list, int n) {
        for (int i = 1; i < n; i++) {
            Request key = list[i];
            int j = i - 1;

            while (j >= 0 && comesAfter(list[j], key)) {
                list[j + 1] = list[j];
                j--;
            }
            list[j + 1] = key;
        }
    }

    // true if a should be placed after b in the sorted list
    static boolean comesAfter(Request a, Request b) {
        if (a.score != b.score) {
            return a.score < b.score;
        }
        return a.members < b.members;
    }

    // Prints the requests as a table. Text is padded BEFORE it is colored,
    // so the borders still line up. Only urgency, damage and score use
    // red / yellow / green; everything else is white.
    static void display(Request[] list, int n) {
        if (n == 0) {
            Style.info("No requests yet.");
            return;
        }

        // find the width each text column needs
        int nameW = "Name".length();
        int barangayW = "Barangay".length();
        int notesW = "Location & Status".length();
        for (int i = 0; i < n; i++) {
            nameW = Math.max(nameW, list[i].name.length());
            barangayW = Math.max(barangayW, list[i].barangay.length());
            notesW = Math.max(notesW, list[i].notes.length());
        }

        String W = Style.WHITE;
        String HB = Style.BOLD + Style.WHITE;

        // the horizontal border line
        String line = Style.paint(W,
                "+" + "-".repeat(5) + "+" + "-".repeat(nameW + 2) + "+" + "-".repeat(barangayW + 2)
                + "+" + "-".repeat(18) + "+" + "-".repeat(9) + "+" + "-".repeat(15)
                + "+" + "-".repeat(8) + "+" + "-".repeat(7) + "+" + "-".repeat(notesW + 2) + "+");
        String bar = Style.paint(W, "|");

        // header row
        System.out.println(line);
        System.out.println(bar + Style.paint(HB, " " + Style.pad("No.", 3) + " ") + bar
                + Style.paint(HB, " " + Style.pad("Name", nameW) + " ") + bar
                + Style.paint(HB, " " + Style.pad("Barangay", barangayW) + " ") + bar
                + Style.paint(HB, " " + Style.pad("Urgency", 16) + " ") + bar
                + Style.paint(HB, " " + Style.pad("Members", 7) + " ") + bar
                + Style.paint(HB, " " + Style.pad("Bedridden/PWD", 13) + " ") + bar
                + Style.paint(HB, " " + Style.pad("Damage", 6) + " ") + bar
                + Style.paint(HB, " " + Style.pad("Score", 5) + " ") + bar
                + Style.paint(HB, " " + Style.pad("Location & Status", notesW) + " ") + bar);
        System.out.println(line);

        // data rows
        for (int i = 0; i < n; i++) {
            Request r = list[i];
            String vulnText = r.vulnerable ? "Yes" : "No";

            System.out.println(bar + Style.paint(W, " " + Style.pad(String.valueOf(i + 1), 3) + " ") + bar
                    + Style.paint(HB, " " + Style.pad(r.name, nameW) + " ") + bar
                    + Style.paint(W, " " + Style.pad(r.barangay, barangayW) + " ") + bar
                    + Style.paint(Style.levelColor(r.urgency), " " + Style.pad(r.urgencyLabel(), 16) + " ") + bar
                    + Style.paint(W, " " + Style.pad(String.valueOf(r.members), 7) + " ") + bar
                    + Style.paint(W, " " + Style.pad(vulnText, 13) + " ") + bar
                    + Style.paint(Style.levelColor(r.damage), " " + Style.pad(r.damageLabel(), 6) + " ") + bar
                    + Style.paint(Style.levelColor(r.urgency), " " + Style.pad(String.valueOf(r.score), 5) + " ") + bar
                    + Style.paint(W, " " + Style.pad(r.notes, notesW) + " ") + bar);
        }
        System.out.println(line);

        // legend
        System.out.println(Style.paint(Style.WHITE, "Legend: ")
                + Style.paint(Style.levelColor(3), "Red = severe  ")
                + Style.paint(Style.levelColor(2), "Yellow = moderate  ")
                + Style.paint(Style.levelColor(1), "Green = less"));
    }
}
