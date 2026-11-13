package Lab10.Exercise6;

public class Book {
    private final int id;
    private final String title;
    private final String author;
    private final String content;

    public Book(int id, String title, String author, String content) {
        this.id = id;
        this.title = title;
        this.author = author;
        this.content = content;
    }

    public int getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getAuthor() {
        return author;
    }

    public String getContent() {
        return content;
    }

    @Override
    public String toString() {
        return "#" + id + " | " + title + " | " + author;
    }
}