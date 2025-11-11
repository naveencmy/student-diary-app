
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Scanner;

public class StudentDiaryApp {

    // === Config ===
    private static final Path DATA_DIR = Paths.get("data");
    private static final Path DIARY_FILE = DATA_DIR.resolve("student_diary.txt");
    private static final Path BACKUP_FILE = DATA_DIR.resolve("student_diary_backup.txt");
    private static final DateTimeFormatter TS = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public static void main(String[] args) {
        ensureDataFolder();

        Scanner sc = new Scanner(System.in);
        while (true) {
            printMenu();
            System.out.print("Choose an option (1-5): ");
            String choice = sc.nextLine().trim();

            switch (choice) {
                case "1":
                    consoleGreeting(sc);            // (1) console I/O demo
                    break;
                case "2":
                    addDiaryEntry(sc);             // (2) write to file
                    break;
                case "3":
                    readDiary();                   // (3) read from file
                    break;
                case "4":
                    backupDiary();                 // (4) copy file
                    break;
                case "5":
                    System.out.println("Exiting. Goodbye!");
                    return;
                default:
                    System.out.println("Invalid option. Try again.");
            }
            System.out.println(); // spacer
        }
    }

    private static void printMenu() {
        System.out.println("===== Student Diary App =====");
        System.out.println("1) Console I/O: Quick Greeting");
        System.out.println("2) Add a diary entry (append)");
        System.out.println("3) Read diary entries");
        System.out.println("4) Backup diary file");
        System.out.println("5) Exit");
    }

    /** (1) Getting I/O through the console */
    private static void consoleGreeting(Scanner sc) {
        System.out.print("Enter your name: ");
        String name = sc.nextLine();

        // Defensive read for age: keep it student-friendly
        Integer age = null;
        while (age == null) {
            System.out.print("Enter your age: ");
            String input = sc.nextLine();
            try {
                age = Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            }
        }

        System.out.println("Hello " + name + "! You are " + age + " years old.");
    }

    /** (2) Writing data to a file (append mode, UTF-8) */
    private static void addDiaryEntry(Scanner sc) {
        try {
            System.out.print("Your name: ");
            String name = sc.nextLine().trim();

            System.out.println("Write your diary note (single line).");
            System.out.print("> ");
            String note = sc.nextLine();

            String timestamp = LocalDateTime.now().format(TS);
            String entry = String.format("[%s] %s: %s%n", timestamp, name, note);

            // Ensure file exists; create if not
            if (Files.notExists(DIARY_FILE)) {
                Files.createFile(DIARY_FILE);
            }

            // Use OutputStreamWriter with UTF-8 and try-with-resources
            try (BufferedWriter bw = new BufferedWriter(
                    new OutputStreamWriter(
                            new FileOutputStream(DIARY_FILE.toFile(), true), // append=true
                            StandardCharsets.UTF_8))) {
                bw.write(entry);
            }

            System.out.println("✅ Entry saved to " + DIARY_FILE.toString());
        } catch (IOException e) {
            System.out.println("❌ Failed to write entry.");
            e.printStackTrace();
        }
    }

    /** (3) Reading data from a file (line by line, UTF-8) */
    private static void readDiary() {
        if (Files.notExists(DIARY_FILE)) {
            System.out.println("No diary found yet. Add an entry first.");
            return;
        }
        System.out.println("===== Diary Contents =====");
        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(
                        new FileInputStream(DIARY_FILE.toFile()),
                        StandardCharsets.UTF_8))) {

            String line;
            int lineNo = 1;
            while ((line = br.readLine()) != null) {
                System.out.printf("%02d | %s%n", lineNo++, line);
            }
        } catch (IOException e) {
            System.out.println("❌ Failed to read diary.");
            e.printStackTrace();
        }
    }

    /** (4) Copying the contents of one file to another (safe overwrite) */
    private static void backupDiary() {
        if (Files.notExists(DIARY_FILE)) {
            System.out.println("Nothing to back up. Add an entry first.");
            return;
        }
        try {
            // NIO copy is efficient and shows file-to-file operations clearly
            Files.copy(DIARY_FILE, BACKUP_FILE, StandardCopyOption.REPLACE_EXISTING);
            System.out.println("✅ Backup created at " + BACKUP_FILE.toString());
        } catch (IOException e) {
            System.out.println("❌ Failed to back up diary.");
            e.printStackTrace();
        }
    }

    private static void ensureDataFolder() {
        try {
            if (Files.notExists(DATA_DIR)) {
                Files.createDirectories(DATA_DIR);
            }
        } catch (IOException e) {
            System.out.println("❌ Could not create data folder.");
            e.printStackTrace();
        }
    }
}
