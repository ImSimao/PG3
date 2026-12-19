package i2627.trab2.grupo3;

import i2627.trab2.grupo1.Book;
import i2627.trab2.grupo1.BookGenre;
import i2627.trab2.grupo1.Library;
import i2627.trab2.grupo2.LibraryIO;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;

/** Coordinates catalog operations for the Swing interface. */
public final class LibraryController {
    private Library library = new Library();

    public boolean isCatalogEmpty() {
        return library.listAllBooks().isEmpty();
    }

    public void newCatalog() {
        library = new Library();
    }

    public void addBook(Book book, int quantity) {
        library.addBook(book, quantity);
    }

    public Book removeCopy(String isbn) {
        return library.removeBook(isbn);
    }

    public int getQuantity(String isbn) {
        return library.getBookQuantity(isbn);
    }

    public Book findBookByIsbn(String isbn) {
        return library.getBookByISBN(isbn);
    }

    public Book deleteBook(String isbn) {
        Book book = library.getBookByISBN(isbn);
        library.deleteBook(isbn);
        return book;
    }

    public List<Book> listAllBooks() {
        return library.listAllBooks();
    }

    public List<Book> listBooksByGenre(BookGenre genre) {
        return library.listBooksByGenre(genre);
    }

    public List<Book> listBooksByTitleKeyword(String keyword) {
        return library.listBooksByTitleKeyword(keyword);
    }

    public List<Book> listBooksByAuthor(String author) {
        PriorityQueue<Book> authorBooks = library.groupBooksByAuthor().get(author);
        if (authorBooks == null) {
            return List.of();
        }

        PriorityQueue<Book> orderedBooks = new PriorityQueue<>(authorBooks);
        List<Book> result = new ArrayList<>();
        while (!orderedBooks.isEmpty()) {
            result.add(orderedBooks.poll());
        }
        return result;
    }

    public List<Book> listBooksByTitleAndAuthor(String title, String author) {
        return library.listBooksByTitleAndAuthor(title, author);
    }

    public List<Book> listBooksByYear(int year) {
        return library.listBooksByYear(year);
    }

    public Map<BookGenre, List<Book>> groupBooksByGenre() {
        return library.groupBooksByGenre();
    }

    public Map<String, PriorityQueue<Book>> groupBooksByAuthor() {
        return library.groupBooksByAuthor();
    }

    public int getBookQuantity(String isbn) {
        return library.getBookQuantity(isbn);
    }

    public int getBooksQuantity(String title, String author) {
        return library.getBooksQuantity(title, author);
    }

    public int getBooksQuantity(int year, String editor) {
        return library.getBooksQuantity(year, editor);
    }

    public LibraryIO.ImportResult loadCatalog(String filename) throws IOException {
        return LibraryIO.importCatalogFromFile(library, filename);
    }

    public void saveCatalog(String filename) throws IOException {
        LibraryIO.exportCatalogToFile(library, filename);
    }

    public void saveCatalogAsCsv(String filename) throws IOException {
        LibraryIO.exportCatalogToCSV(library, filename);
    }

    public void exportTitlesByGenre(String filename) throws IOException {
        LibraryIO.exportTitlesByGenre(library, filename);
    }

    public void exportTitlesByAuthor(String filename) throws IOException {
        LibraryIO.exportTitlesByAuthor(library, filename);
    }}