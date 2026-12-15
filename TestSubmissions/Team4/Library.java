import java.util.ArrayList;

public class Library {
    static class Book {
        String title;
        String author;
        boolean borrowed;

        Book(String title, String author) {
            this.title = title;
            this.author = author;
        }
    }

    private final ArrayList<Book> books = new ArrayList<>();

    void addBook(String title, String author) {
        books.add(new Book(title, author));
    }

    Book find(String title) {
        for (Book b : books) {
            if (b.title.equalsIgnoreCase(title)) {
                return b;
            }
        }
        return null;
    }

    boolean borrow(String title) {
        Book b = find(title);
        if (b == null || b.borrowed) {
            return false;
        }
        b.borrowed = true;
        return true;
    }

    public static void main(String[] args) {
        Library lib = new Library();
        lib.addBook("Operating Systems", "Silberschatz");
        lib.addBook("Clean Code", "Martin");
        System.out.println(lib.borrow("clean code"));
        System.out.println(lib.borrow("Clean Code"));
        System.out.println(lib.borrow("Unknown"));
    }
}
