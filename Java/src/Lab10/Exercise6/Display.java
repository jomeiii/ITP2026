package Lab10.Exercise6;

public class Display {
    private User activeUser;
    private Book activeBook;

    public boolean login(User user) {
        if (activeUser != null) {
            System.out.println("Another user is already active");
            return false;
        }

        activeUser = user;
        System.out.println("Welcome, " + user.getName());
        return true;
    }

    public void logout() {
        if (activeUser == null) {
            System.out.println("No active user");
            return;
        }

        closeBook();
        System.out.println("Goodbye, " + activeUser.getName());
        activeUser = null;
    }

    public boolean openBook(Book book) {
        if (activeUser == null) {
            System.out.println("Please login first");
            return false;
        }

        if (!activeUser.hasActiveMembership()) {
            System.out.println("Your membership has expired");
            return false;
        }

        if (activeBook != null) {
            System.out.println("You already have an active book");
            return false;
        }

        activeBook = book;

        System.out.println("\nNow reading:");
        System.out.println(book.getTitle() + " by " + book.getAuthor());
        System.out.println("\n" + book.getContent());

        return true;
    }

    public void closeBook() {
        if (activeBook == null) {
            return;
        }

        System.out.println("Closed book: " + activeBook.getTitle());
        activeBook = null;
    }

    public User getActiveUser() {
        return activeUser;
    }

    public Book getActiveBook() {
        return activeBook;
    }
}