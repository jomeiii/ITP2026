package Lab07;
public class Exercise2 {

    public static void main(String[] args) {

        Author author1 = new Author("John", "john@mail.com", 'm');
        Author author2 = new Author("Anna", "anna@mail.com", 'f');

        Book book1 = new Book("Java Basics", author1, 30.0);
        Book book2 = new Book("Advanced Java", author2, 45.0, 10);

        Library library = new Library(5);

        library.addBook(book1);
        library.addBook(book2);

        library.updateBook(0, 35.0, 5);

        library.displayBooks();
    }
}

class Author {

    private String name;
    private String email;
    private char gender;

    public Author(String name, String email, char gender) {
        this.name = name;
        this.email = email;
        this.gender = gender;
    }

    @Override
    public String toString() {
        return "Author[name=" + name
                + ", email=" + email
                + ", gender=" + gender + "]";
    }
}

class Book {

    private String name;
    private Author author;
    private double price;
    private int qty = 0;

    public Book(String name, Author author, double price) {
        this.name = name;
        this.author = author;
        this.price = price;
    }

    public Book(String name, Author author, double price, int qty) {
        this.name = name;
        this.author = author;
        this.price = price;
        this.qty = qty;
    }

    public String getName() {
        return name;
    }

    public Author getAuthor() {
        return author;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public int getQty() {
        return qty;
    }

    public void setQty(int qty) {
        this.qty = qty;
    }

    @Override
    public String toString() {
        return "Book[name=" + name
                + ", " + author.toString()
                + ", price=" + price
                + ", qty=" + qty + "]";
    }
}

class Library {

    private Book[] books;
    private int count;

    public Library(int capacity) {
        books = new Book[capacity];
        count = 0;
    }

    public void addBook(Book book) {
        if (count < books.length) {
            books[count] = book;
            count++;
        }
    }

    public void updateBook(int index, double price, int qty) {
        if (index >= 0 && index < count) {
            books[index].setPrice(price);
            books[index].setQty(qty);
        }
    }

    public void displayBooks() {
        for (int i = 0; i < count; i++) {
            System.out.println(books[i]);
        }
    }
}
