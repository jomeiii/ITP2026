package Lab10.Exercise6;

import java.util.ArrayList;
import java.util.List;

public class Library {
    private final List<Book> books;

    public Library() {
        books = new ArrayList<>();
    }

    public boolean addBook(Book book) {
        if (findBookById(book.getId()) != null) {
            return false;
        }

        books.add(book);
        return true;
    }

    public Book findBookById(int id) {
        for (Book book : books) {
            if (book.getId() == id) {
                return book;
            }
        }

        return null;
    }

    public List<Book> searchBooks(String query) {
        List<Book> result = new ArrayList<>();

        for (Book book : books) {
            if (book.getTitle().toLowerCase().contains(query.toLowerCase()) ||
                    book.getAuthor().toLowerCase().contains(query.toLowerCase())) {
                result.add(book);
            }
        }

        return result;
    }

    public void displayBooks() {
        System.out.println("\nAvailable books:");

        if (books.isEmpty()) {
            System.out.println("No books available");
            return;
        }

        for (Book book : books) {
            System.out.println(book);
        }
    }
}