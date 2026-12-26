import java.util.Map;
import java.util.Scanner;

/** Represents a library item. T stores information specific to the item type. */
class LibraryItem<T> {
    private final String title;
    private final String author;
    private final String itemID;
    private final T extraInfo;

    public LibraryItem(String title, String author, String itemID, T extraInfo) {
        if (title == null || title.trim().isEmpty() || author == null || author.trim().isEmpty()
                || itemID == null || itemID.trim().isEmpty()) {
            throw new IllegalArgumentException("Title, author, and item ID cannot be empty.");
        }
        this.title = title;
        this.author = author;
        this.itemID = itemID;
        this.extraInfo = extraInfo;
    }

    public String getTitle() { return title; }
    public String getAuthor() { return author; }
    public String getItemID() { return itemID; }
    public T getExtraInfo() { return extraInfo; }

    public String getItemType() { return "Library Item"; }

    @Override
    public String toString() {
        return getItemType() + " | ID: " + itemID + " | Title: " + title
                + " | Author: " + author + " | Details: " + extraInfo;
    }
}

/** Book stores its ISBN as extra information. */
class Book extends LibraryItem<String> {
    public Book(String title, String author, String itemID, String isbn) {
        super(title, author, itemID, isbn);
    }
    @Override public String getItemType() { return "Book"; }
}

/** DVD stores its running time in minutes as extra information. */
class DVD extends LibraryItem<Integer> {
    public DVD(String title, String author, String itemID, Integer runningTime) {
        super(title, author, itemID, runningTime);
    }
    @Override public String getItemType() { return "DVD"; }
}

/** Magazine stores its issue number as extra information. */
class Magazine extends LibraryItem<String> {
    public Magazine(String title, String author, String itemID, String issueNumber) {
        super(title, author, itemID, issueNumber);
    }
    @Override public String getItemType() { return "Magazine"; }
}

/** A reusable catalog that can manage any kind of LibraryItem. */
class Catalog<T extends LibraryItem<?>> {
    private final Map<String, T> items = new LinkedHashMap<>();

    public void addItem(T item) {
        if (item == null) throw new IllegalArgumentException("Cannot add an empty item.");
        if (items.containsKey(item.getItemID())) {
            throw new IllegalArgumentException("An item with ID " + item.getItemID() + " already exists.");
        }
        items.put(item.getItemID(), item);
    }

    public void removeItem(String itemID) {
        if (!items.containsKey(itemID)) {
            throw new IllegalArgumentException("No item was found with ID " + itemID + ".");
        }
        items.remove(itemID);
    }

    public T getItem(String itemID) {
        T item = items.get(itemID);
        if (item == null) throw new IllegalArgumentException("No item was found with ID " + itemID + ".");
        return item;
    }

    /** Generic method: retrieves an item only if it matches the requested class. */
    public <R extends T> R getItemAs(String itemID, Class<R> itemType) {
        T item = getItem(itemID);
        if (!itemType.isInstance(item)) {
            throw new IllegalArgumentException("Item " + itemID + " is not a " + itemType.getSimpleName() + ".");
        }
        return itemType.cast(item);
    }

    public void displayCatalog() {
        if (items.isEmpty()) {
            System.out.println("The catalog is currently empty.");
            return;
        }
        System.out.println("\n--- Current Library Catalog ---");
        for (T item : items.values()) System.out.println(item);
    }

    public int size() { return items.size(); }
}

public class Main {
    private static final Catalog<LibraryItem<?>> catalog = new Catalog<>();
    private static final Scanner input = new Scanner(System.in);

    public static void main(String[] args) {
        runTests();
        addSampleItems();
        System.out.println("\nWelcome to the Generic Library Catalog!");
        boolean running = true;
        while (running) {
            System.out.println("\n1. Add item\n2. Remove item\n3. View catalog\n4. Retrieve item details\n5. Exit");
            System.out.print("Choose an option: ");
            String choice = input.nextLine().trim();
            try {
                switch (choice) {
                    case "1": addItemFromUser(); break;
                    case "2":
                        System.out.print("Enter item ID to remove: ");
                        String removeID = input.nextLine().trim();
                        catalog.removeItem(removeID);
                        System.out.println("Item " + removeID + " was removed successfully.");
                        break;
                    case "3": catalog.displayCatalog(); break;
                    case "4":
                        System.out.print("Enter item ID to retrieve: ");
                        LibraryItem<?> found = catalog.getItem(input.nextLine().trim());
                        System.out.println("Item details: " + found);
                        break;
                    case "5": running = false; System.out.println("Thank you for using the library catalog."); break;
                    default: System.out.println("Invalid choice. Please select a number from 1 to 5.");
                }
            } catch (IllegalArgumentException ex) {
                System.out.println("Error: " + ex.getMessage());
            }
        }
        input.close();
    }

    private static void addItemFromUser() {
        System.out.println("Choose item type: 1. Book  2. DVD  3. Magazine");
        System.out.print("Item type: ");
        String type = input.nextLine().trim();
        System.out.print("Title: "); String title = input.nextLine().trim();
        System.out.print("Author/Creator: "); String author = input.nextLine().trim();
        System.out.print("Item ID: "); String id = input.nextLine().trim();
        LibraryItem<?> item;
        switch (type) {
            case "1":
                System.out.print("ISBN: ");
                item = new Book(title, author, id, input.nextLine().trim());
                break;
            case "2":
                System.out.print("Running time in minutes: ");
                int minutes = Integer.parseInt(input.nextLine().trim());
                if (minutes <= 0) throw new IllegalArgumentException("Running time must be greater than zero.");
                item = new DVD(title, author, id, minutes);
                break;
            case "3":
                System.out.print("Issue number: ");
                item = new Magazine(title, author, id, input.nextLine().trim());
                break;
            default: throw new IllegalArgumentException("Invalid item type.");
        }
        catalog.addItem(item);
        System.out.println("Item added successfully.");
    }

    private static void addSampleItems() {
        catalog.addItem(new Book("Things Fall Apart", "Chinua Achebe", "B101", "978-0385474542"));
        catalog.addItem(new DVD("Java Programming Basics", "John Smith", "D201", 95));
        catalog.addItem(new Magazine("Science Today", "Editorial Team", "M301", "Issue 12"));
    }

    /** Basic tests for adding, retrieving, removing, and handling errors across item types. */
    private static void runTests() {
        Catalog<LibraryItem<?>> testCatalog = new Catalog<>();
        testCatalog.addItem(new Book("Test Book", "A. Writer", "T1", "ISBN-001"));
        testCatalog.addItem(new DVD("Test DVD", "A. Director", "T2", 90));
        testCatalog.addItem(new Magazine("Test Magazine", "Editors", "T3", "Issue 1"));
        if (testCatalog.size() != 3) throw new AssertionError("Add test failed.");
        if (!(testCatalog.getItemAs("T1", Book.class) instanceof Book)) throw new AssertionError("Typed retrieval test failed.");
        testCatalog.removeItem("T2");
        if (testCatalog.size() != 2) throw new AssertionError("Remove test failed.");
        try {
            testCatalog.removeItem("MISSING");
            throw new AssertionError("Missing-item test failed.");
        } catch (IllegalArgumentException expected) { /* Expected error. */ }
        try {
            testCatalog.addItem(new Book("Duplicate", "A. Writer", "T1", "ISBN-002"));
            throw new AssertionError("Duplicate-ID test failed.");
        } catch (IllegalArgumentException expected) { /* Expected error. */ }
        System.out.println("All catalog tests passed (Book, DVD, Magazine, add, retrieve, remove, and error handling).");
    }
}
