import java.io.*;
import java.util.*;

public class NotesApp {
    // File to store notes
    private static final String FILE_NAME = "notes.txt";

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        int choice;

        // Main menu loop
        do {
            System.out.println("\n=== Notes App ===");
            System.out.println("1. Add Note");
            System.out.println("2. View Notes");
            System.out.println("3. Delete Note");   // Single-note deletion
            System.out.println("4. Edit Note");
            System.out.println("5. Search Notes");
            System.out.println("6. Sort Notes");
            System.out.println("7. Exit");
            System.out.print("Enter choice: ");
            choice = sc.nextInt();
            sc.nextLine(); // consume newline

            switch (choice) {
                case 1 -> addNote(sc);
                case 2 -> viewNotes();
                case 3 -> deleteNote(sc);  // Calls delete note function
                case 4 -> editNote(sc);
                case 5 -> searchNotes(sc);
                case 6 -> sortNotes(sc);
                case 7 -> System.out.println("Exiting... Goodbye!");
                default -> System.out.println("Invalid choice. Try again.");
            }

        } while (choice != 7);

        sc.close();
    }

    // ---------------- Add a new note ----------------
    private static void addNote(Scanner sc) {
        System.out.print("Enter your note: ");
        String note = sc.nextLine();

        try (FileWriter fw = new FileWriter(FILE_NAME, true)) { // Append mode
            fw.write(note + "\n");
            System.out.println("Note saved successfully!");
        } catch (IOException e) {
            System.out.println("Error writing to file: " + e.getMessage());
        }
    }

    // ---------------- View all notes ----------------
    private static void viewNotes() {
        System.out.println("\n--- Your Notes ---");
        try (BufferedReader br = new BufferedReader(new FileReader(FILE_NAME))) {
            String line;
            int count = 1;
            boolean hasNotes = false;

            while ((line = br.readLine()) != null) {
                System.out.println(count + ". " + line);
                count++;
                hasNotes = true;
            }

            if (!hasNotes) {
                System.out.println("No notes found.");
            }

        } catch (FileNotFoundException e) {
            System.out.println("No notes file found. Add a note first!");
        } catch (IOException e) {
            System.out.println("Error reading file: " + e.getMessage());
        }
    }

    // ---------------- Delete a single note ----------------
    private static void deleteNote(Scanner sc) {
        // Load notes into memory
        List<String> notes = loadNotes();
        if (notes == null || notes.isEmpty()) {
            System.out.println("No notes to delete.");
            return;
        }

        // Show notes with numbering
        showNotesList(notes);

        // Ask user which note to delete
        System.out.print("Enter note number to delete: ");
        int index = sc.nextInt();
        sc.nextLine(); // consume newline

        // Validate input
        if (index < 1 || index > notes.size()) {
            System.out.println("Invalid note number.");
            return;
        }

        // Remove the selected note
        String removedNote = notes.remove(index - 1);

        // Save updated notes back to file
        saveNotes(notes);

        System.out.println("Deleted note: " + removedNote);
    }

    // ---------------- Edit a note ----------------
    private static void editNote(Scanner sc) {
        List<String> notes = loadNotes();
        if (notes == null || notes.isEmpty()) {
            System.out.println("No notes to edit.");
            return;
        }

        showNotesList(notes);

        System.out.print("Enter note number to edit: ");
        int index = sc.nextInt();
        sc.nextLine();

        if (index < 1 || index > notes.size()) {
            System.out.println("Invalid note number.");
            return;
        }

        System.out.println("Current note: " + notes.get(index - 1));
        System.out.print("Enter new note text: ");
        String newNote = sc.nextLine();

        notes.set(index - 1, newNote);
        saveNotes(notes);
        System.out.println("Note updated successfully!");
    }

    // ---------------- Search notes by keyword ----------------
    private static void searchNotes(Scanner sc) {
        List<String> notes = loadNotes();
        if (notes == null || notes.isEmpty()) {
            System.out.println("No notes available to search.");
            return;
        }

        System.out.print("Enter keyword to search: ");
        String keyword = sc.nextLine().toLowerCase();

        boolean found = false;
        System.out.println("\n--- Search Results ---");
        for (int i = 0; i < notes.size(); i++) {
            if (notes.get(i).toLowerCase().contains(keyword)) {
                System.out.println((i + 1) + ". " + notes.get(i));
                found = true;
            }
        }

        if (!found) {
            System.out.println("No notes matched your search.");
        }
    }

    // ---------------- Sort notes ----------------
    private static void sortNotes(Scanner sc) {
        List<String> notes = loadNotes();
        if (notes == null || notes.isEmpty()) {
            System.out.println("No notes to sort.");
            return;
        }

        System.out.println("\nSort by:");
        System.out.println("1. Alphabetical Order");
        System.out.println("2. By Length");
        System.out.print("Enter choice: ");
        int option = sc.nextInt();
        sc.nextLine();

        switch (option) {
            case 1 -> notes.sort(String::compareToIgnoreCase);
            case 2 -> notes.sort(Comparator.comparingInt(String::length));
            default -> System.out.println("Invalid choice. Showing unsorted notes.");
        }

        showNotesList(notes);

        System.out.print("Do you want to save this sorted order? (y/n): ");
        String save = sc.nextLine();
        if (save.equalsIgnoreCase("y")) {
            saveNotes(notes);
            System.out.println("Sorted notes saved to file.");
        }
    }

    // ---------------- Utility: Load notes from file ----------------
    private static List<String> loadNotes() {
        List<String> notes = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(FILE_NAME))) {
            String line;
            while ((line = br.readLine()) != null) {
                notes.add(line);
            }
        } catch (FileNotFoundException e) {
            return null;
        } catch (IOException e) {
            System.out.println("Error reading file: " + e.getMessage());
            return null;
        }
        return notes;
    }

    // ---------------- Utility: Save notes to file ----------------
    private static void saveNotes(List<String> notes) {
        try (FileWriter fw = new FileWriter(FILE_NAME)) {
            for (String note : notes) {
                fw.write(note + "\n");
            }
        } catch (IOException e) {
            System.out.println("Error writing to file: " + e.getMessage());
        }
    }

    // ---------------- Utility: Show notes with numbering ----------------
    private static void showNotesList(List<String> notes) {
        System.out.println("\n--- Notes List ---");
        for (int i = 0; i < notes.size(); i++) {
            System.out.println((i + 1) + ". " + notes.get(i));
        }
    }
}
