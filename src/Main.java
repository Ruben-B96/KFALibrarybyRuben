import kfa.model.*;
import kfa.exception.*;
import kfa.service.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;

public class Main {

    // =======================================================
    // SECTION A1: TITLE SANITIZATION (No Regex)
    // =======================================================
    public static String sanitizeTitle(String raw) {
        if (raw == null || raw.trim().isEmpty()) {
            return "";
        }

        String cleanRaw = raw.trim();
        // Split by space to collapse runs of spaces
        String[] words = cleanRaw.split(" ");
        StringBuilder titleCaseBuilder = new StringBuilder();

        for (String word : words) {
            if (!word.isEmpty()) {
                String formattedWord = word.substring(0, 1).toUpperCase() + word.substring(1).toLowerCase();
                titleCaseBuilder.append(formattedWord).append(" ");
            }
        }
        return titleCaseBuilder.toString().trim();
    }

    // =======================================================
    // SECTION A2: RECEIPT GENERATOR & STRING COMPARISON DEMO
    // =======================================================
    public static String generateReceiptText(String memberName, LibraryItem item) {
        StringBuilder sb = new StringBuilder();
        sb.append("--------------------------------------------------\n");
        sb.append("               KFA LIBRARY BORROW RECEIPT         \n");
        sb.append("--------------------------------------------------\n");
        sb.append(" Member Name : ").append(memberName).append("\n");
        sb.append(" Item Title  : ").append(item.getTitle()).append("\n");
        sb.append(" Return Window: ").append(item.getLendingPeriodDays()).append(" Days\n");
        sb.append(" Due Date    : [Placeholder: +").append(item.getLendingPeriodDays()).append(" Days from Today]\n");
        sb.append("--------------------------------------------------\n");
        return sb.toString();
    }

    public static void demonstrateEqualsTrap() {
        // Constructing one string explicitly using new String() forces separate heap memory creation
        String isbn1 = "9780070617131";
        String isbn2 = new String("9780070617131");

        System.out.println("String Comparison Test:");
        System.out.println("  isbn1 == isbn2      : " + (isbn1 == isbn2) + " (Fails: compares memory addresses)");
        System.out.println("  isbn1.equals(isbn2) : " + (isbn1.equals(isbn2)) + " (Passes: compares character contents)");
    }

    // =======================================================
    // SECTION B1: 2D SHELF GRID MANAGEMENT (5x10 Grid)
    // =======================================================
    public static String placeOnShelf(String[][] shelves, String isbn) {
        for (int row = 0; row < shelves.length; row++) {
            for (int col = 0; col < shelves[row].length; col++) {
                if (shelves[row][col] == null || shelves[row][col].isEmpty()) {
                    shelves[row][col] = isbn;
                    return "Shelf Row " + (row + 1) + ", Slot " + (col + 1);
                }
            }
        }
        return "-1,-1"; // Grid full fallback
    }

    public static void printShelves(String[][] shelves) {
        System.out.println("\n--- PHYSICAL SHELF GRID LAYOUT (5 x 10) ---");
        for (int r = 0; r < shelves.length; r++) {
            System.out.print("Shelf " + (r + 1) + ": [ ");
            for (int c = 0; c < shelves[r].length; c++) {
                String val = (shelves[r][c] == null || shelves[r][c].isEmpty()) ? "---EMPTY---" : shelves[r][c];
                System.out.print(val + " ");
            }
            System.out.println("]");
        }
    }

    // =======================================================
    // SECTION B2: ARRAY SCANS & IN-PLACE REVERSAL
    // =======================================================
    public static Book findMostExpensive(Book[] books) {
        if (books == null || books.length == 0) return null;
        Book priciest = books[0];
        for (int i = 1; i < books.length; i++) {
            if (books[i].getPrice() > priciest.getPrice()) {
                priciest = books[i];
            }
        }
        return priciest;
    }

    public static void reverseInPlace(Book[] books) {
        if (books == null) return;
        int left = 0;
        int right = books.length - 1;
        while (left < right) {
            Book temp = books[left];
            books[left] = books[right];
            books[right] = temp;
            left++;
            right--;
        }
    }

    // =======================================================
    // SECTION D1: HASHSET BORROW TRACKER
    // =======================================================
    private static HashSet<String> currentlyBorrowed = new HashSet<>();

    public static boolean borrowIsbn(String isbn) {
        if (currentlyBorrowed.contains(isbn)) {
            return false; // Prevents double borrowing
        }
        currentlyBorrowed.add(isbn);
        return true;
    }

    public static void returnIsbn(String isbn) {
        currentlyBorrowed.remove(isbn);
    }

    // =======================================================
    // SECTION D2 & D3: HASHMAP LOOKUP & FREQUENCY REPORT
    // =======================================================
    public static Book findByIsbn(HashMap<String, Book> isbnIndex, String isbn) {
        return isbnIndex.get(isbn); // Instant O(1) lookup
    }

    public static void processMostBorrowedReport(String[] borrowLog) {
        HashMap<String, Integer> borrowFrequency = new HashMap<>();

        for (String title : borrowLog) {
            borrowFrequency.put(title, borrowFrequency.getOrDefault(title, 0) + 1);
        }

        String mostPopular = null;
        int maxCount = 0;

        for (Map.Entry<String, Integer> entry : borrowFrequency.entrySet()) {
            if (entry.getValue() > maxCount) {
                maxCount = entry.getValue();
                mostPopular = entry.getKey();
            }
        }

        System.out.println("Most Borrowed Resource: '" + mostPopular + "' with " + maxCount + " borrow transactions.");
    }

    // =======================================================
    // MAIN RUNNER
    // =======================================================
    public static void main(String[] args) {
        System.out.println("=========================================================");
        System.out.println("   KFA COLLEGE LIBRARY AUTOMATION SYSTEM - LEVEL 2       ");
        System.out.println("=========================================================\n");

        // --- SECTION A ---
        System.out.println("--- SECTION A: DATA CLEANING & STRING UTILITIES ---");
        System.out.println("Sanitized Title 1: " + sanitizeTitle("  the GREAT   gatsby "));
        System.out.println("Sanitized Title 2: " + sanitizeTitle("  object   oriented   PROGRAMMING  "));
        System.out.println();

        demonstrateEqualsTrap();
        System.out.println();

        Book sampleBook = new Book("Data Communication & Networking", "Forouzan", "9780072967753", 1150.0);
        System.out.println(generateReceiptText("Rabin Shrestha", sampleBook));

        // --- SECTION B ---
        System.out.println("--- SECTION B: 2D GRID SHELVES & ARRAY UTILITIES ---");
        String[][] shelves = new String[5][10]; // 5 shelves, 10 slots each
        for (int r = 0; r < 5; r++) {
            for (int c = 0; c < 10; c++) {
                shelves[r][c] = "";
            }
        }

        System.out.println("Placing ISBN '9780070617131' -> Position: " + placeOnShelf(shelves, "9780070617131"));
        System.out.println("Placing ISBN '9780072967753' -> Position: " + placeOnShelf(shelves, "9780072967753"));
        printShelves(shelves);

        Book b1 = new Book("Java Programming", "Balagurusamy", "9780070617131", 750.00);
        Book b2 = new Book("Data Communication", "Forouzan", "9780072967753", 1150.00);
        Book b3 = new Book("Computer Architecture", "Stallings", "9780132936330", 980.00);
        Book b4 = new Book("Ethical Hacking", "Karki", "9780128021194", 890.00);
        Book b5 = new Book("Operating Systems", "Silberschatz", "9781118063330", 1300.00);

        Book[] bookArr = new Book[] { b1, b2, b3, b4, b5 };
        System.out.println("\nPriciest Book: " + findMostExpensive(bookArr).getTitle());

        System.out.println("\nReversing Array In-Place...");
        reverseInPlace(bookArr);
        System.out.println("First item after reverse: " + bookArr[0].getTitle());

        // --- SECTION C ---
        System.out.println("\n--- SECTION C: ARRAYLIST MIGRATION, COMPARATORS & UNDO ---");
        LibrarySystem library = new LibrarySystem();
        library.addItem(b1);
        library.addItem(b2);
        library.addItem(b3);
        library.addItem(b4);
        library.addItem(b5);

        System.out.println("\nSorting Catalogue by Price (Ascending):");
        library.sortByPriceAscending();
        for (LibraryItem item : library.getCatalogue()) {
            System.out.println("  " + item.getTitle() + " - Rs " + item.getPrice());
        }

        System.out.println("\nSorting Catalogue Alphabetically by Title:");
        library.sortByTitleAlphabetical();
        for (LibraryItem item : library.getCatalogue()) {
            System.out.println("  " + item.getTitle());
        }

        System.out.println("\nTesting Remove and Undo:");
        library.removeItem("9780072967753"); // Removes Data Communication
        System.out.println("Catalogue count after removal: " + library.getCatalogue().size());
        library.undoRemove(); // Restores item back
        System.out.println("Catalogue count after undo: " + library.getCatalogue().size());

        // --- SECTION D ---
        System.out.println("\n--- SECTION D: HASHSET & HASHMAP OPTIMIZATIONS ---");
        System.out.println("Borrowing '9780070617131': " + borrowIsbn("9780070617131"));
        System.out.println("Borrowing '9780070617131' again (Double Borrow Check): " + borrowIsbn("9780070617131"));
        returnIsbn("9780070617131");
        System.out.println("Returned '9780070617131'. Borrowing again: " + borrowIsbn("9780070617131"));

        HashMap<String, Book> isbnIndex = new HashMap<>();
        isbnIndex.put(b1.getIsbn(), b1);
        isbnIndex.put(b2.getIsbn(), b2);

        Book fetched = findByIsbn(isbnIndex, "9780070617131");
        System.out.println("\nInstant HashMap Lookup for '9780070617131': " + fetched.getTitle());

        String[] borrowLog = {
                "Java Programming", "Data Communication", "Java Programming",
                "Ethical Hacking", "Java Programming", "Data Communication"
        };
        System.out.println();
        processMostBorrowedReport(borrowLog);
    }
}