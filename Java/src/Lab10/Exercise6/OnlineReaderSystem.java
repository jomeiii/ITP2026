package Lab10.Exercise6;

import java.util.List;
import java.util.Scanner;

public class OnlineReaderSystem {
    private final Library library;
    private final UserManager userManager;
    private final Display display;
    private final Scanner scanner;

    public OnlineReaderSystem() {
        library = new Library();
        userManager = new UserManager();
        display = new Display();
        scanner = new Scanner(System.in);

        initializeBooks();
    }

    private void initializeBooks() {
        library.addBook(new Book(1, "1984", "George Orwell",
                "War is peace.\nFreedom is slavery.\nIgnorance is strength."));

        library.addBook(new Book(2, "The Hobbit", "J.R.R. Tolkien",
                "In a hole in the ground there lived a hobbit."));

        library.addBook(new Book(3, "The Great Gatsby", "F. Scott Fitzgerald",
                "In my younger and more vulnerable years..."));
    }

    private void registerUser() {
        System.out.println("Enter user ID:");
        int id = Integer.parseInt(scanner.nextLine());

        System.out.println("Enter user name:");
        String name = scanner.nextLine();

        User user = new User(id, name);

        if (userManager.addUser(user)) {
            user.createMembership();
            System.out.println("User successfully registered");
            System.out.println("Membership expires: " + user.getMembershipExpiration());
        } else {
            System.out.println("User already exists");
        }
    }

    private void login() {
        if (display.getActiveUser() != null) {
            System.out.println("Another user is already active");
            return;
        }

        System.out.println("Enter user ID:");
        int id = Integer.parseInt(scanner.nextLine());

        User user = userManager.findUserById(id);

        if (user == null) {
            System.out.println("User not found");
            return;
        }

        display.login(user);
    }

    private void extendMembership() {
        System.out.println("Enter user ID:");
        int id = Integer.parseInt(scanner.nextLine());

        User user = userManager.findUserById(id);

        if (user == null) {
            System.out.println("User not found");
            return;
        }

        user.extendMembership();
        System.out.println("Membership successfully extended");
        System.out.println("New expiration date: " + user.getMembershipExpiration());
    }

    private void searchBooks() {
        System.out.println("Enter book title or author:");
        String query = scanner.nextLine();

        List<Book> results = library.searchBooks(query);

        if (results.isEmpty()) {
            System.out.println("No books found");
            return;
        }

        System.out.println("\nSearch results:");

        for (Book book : results) {
            System.out.println(book);
        }
    }

    private void readBook() {
        if (display.getActiveUser() == null) {
            System.out.println("Please login first");
            return;
        }

        library.displayBooks();

        System.out.println("\nEnter book ID:");
        int id = Integer.parseInt(scanner.nextLine());

        Book book = library.findBookById(id);

        if (book == null) {
            System.out.println("Book not found");
            return;
        }

        display.openBook(book);
    }

    public void run() {
        boolean running = true;

        while (running) {
            System.out.println("""

                    ===== ONLINE BOOK READER =====
                    1. Register user
                    2. Login
                    3. Logout
                    4. Extend membership
                    5. Display users
                    6. Display books
                    7. Search books
                    8. Read a book
                    9. Close current book
                    0. Exit
                    """);

            System.out.println("Choose an option:");

            switch (scanner.nextLine()) {
                case "1" -> registerUser();
                case "2" -> login();
                case "3" -> display.logout();
                case "4" -> extendMembership();
                case "5" -> userManager.displayUsers();
                case "6" -> library.displayBooks();
                case "7" -> searchBooks();
                case "8" -> readBook();
                case "9" -> display.closeBook();
                case "0" -> {
                    if (display.getActiveUser() != null) {
                        display.logout();
                    }

                    running = false;
                    System.out.println("Program closed");
                }
                default -> System.out.println("Invalid option");
            }
        }

        scanner.close();
    }

    public static void main(String[] args) {
        OnlineReaderSystem system = new OnlineReaderSystem();
        system.run();
    }
}
