package kfa.service;

import kfa.exception.BookNotAvailableException;
import kfa.exception.ItemOverdueException;
import kfa.model.LibraryItem;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;

public class LibrarySystem {

    // Dynamic Catalogue list replacing fixed arrays (Section C1)
    private ArrayList<LibraryItem> catalogue = new ArrayList<>();

    // History list to maintain removed items for undo functionality (Section C3)
    private ArrayList<LibraryItem> removalHistory = new ArrayList<>();

    // --- Section C1: Catalogue Management ---
    public void addItem(LibraryItem item) {
        catalogue.add(item);
        System.out.println("Added to catalogue: " + item.getTitle());
    }

    public boolean removeItem(String isbn) {
        for (int i = 0; i < catalogue.size(); i++) {
            if (catalogue.get(i).getIsbn().equals(isbn)) {
                LibraryItem removedItem = catalogue.remove(i);
                removalHistory.add(removedItem); // Save to history for undo
                System.out.println("Removed: " + removedItem.getTitle());
                return true;
            }
        }
        return false;
    }

    public ArrayList<LibraryItem> searchByTitle(String keyword) {
        ArrayList<LibraryItem> results = new ArrayList<>();
        String query = (keyword == null) ? "" : keyword.toLowerCase().trim();
        for (LibraryItem item : catalogue) {
            if (item.getTitle().toLowerCase().contains(query)) {
                results.add(item);
            }
        }
        return results;
    }

    // --- Section C2: Sorting with Comparator ---
    public void sortByPriceAscending() {
        Collections.sort(catalogue, new Comparator<LibraryItem>() {
            @Override
            public int compare(LibraryItem o1, LibraryItem o2) {
                return Double.compare(o1.getPrice(), o2.getPrice());
            }
        });
    }

    public void sortByTitleAlphabetical() {
        // Lambda implementation of Comparator
        Collections.sort(catalogue, (o1, o2) -> o1.getTitle().compareToIgnoreCase(o2.getTitle()));
    }

    // --- Section C3: Undo Last Removal ---
    public void undoRemove() {
        if (removalHistory.isEmpty()) {
            System.out.println("Nothing to undo! Removal history is empty.");
        } else {
            // Pop the most recently removed item off removalHistory and re-add it
            LibraryItem restoredItem = removalHistory.remove(removalHistory.size() - 1);
            catalogue.add(restoredItem);
            System.out.println("Undo Successful: Restored '" + restoredItem.getTitle() + "' to catalogue.");
        }
    }

    public ArrayList<LibraryItem> getCatalogue() {
        return catalogue;
    }

    // --- Section C: Standard Borrow/Return Logic ---
    public void borrowItem(LibraryItem item) throws BookNotAvailableException {
        if (!item.isAvailable()) {
            throw new BookNotAvailableException("Resource '" + item.getTitle() + "' is already borrowed by another student.");
        }
        item.setAvailable(false);
        System.out.println("Successfully issued: " + item.getTitle());
    }

    public void returnItem(LibraryItem item, int daysLate) throws ItemOverdueException {
        if (daysLate > 0) {
            item.setAvailable(true);
            throw new ItemOverdueException(daysLate, "Late return! '" + item.getTitle() + "' is " + daysLate + " day(s) overdue.");
        }
        item.setAvailable(true);
        System.out.println("Successfully returned: " + item.getTitle());
    }
}