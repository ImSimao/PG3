package i2627.trab2.grupo3;

import i2627.trab2.grupo1.Book;
import i2627.trab2.grupo1.BookGenre;
import i2627.trab2.grupo1.LibraryException;
import i2627.trab2.grupo2.LibraryIO;

import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;

/** Main window, catalog actions, and results log for the library application. */
public final class LibraryFrame extends JFrame {
    private static final String WINDOW_TITLE = "Library App";
    private static final int WINDOW_WIDTH = 900;
    private static final int WINDOW_HEIGHT = 600;

    private final LibraryController controller = new LibraryController();
    private final JTextArea resultsArea = new JTextArea();

    public LibraryFrame() {
        super(WINDOW_TITLE);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setPreferredSize(new Dimension(WINDOW_WIDTH, WINDOW_HEIGHT));
        setLayout(new BorderLayout());

        configureResultsArea();
        setJMenuBar(createMenuBar());
        add(new JScrollPane(resultsArea), BorderLayout.CENTER);

        appendResult("Library App is ready.");
        pack();
        setLocationRelativeTo(null);
    }

    /** Adds a message to the results log. */
    public void appendResult(String message) {
        resultsArea.append(message);
        resultsArea.append(System.lineSeparator());
        resultsArea.setCaretPosition(resultsArea.getDocument().getLength());
    }

    private void configureResultsArea() {
        resultsArea.setEditable(false);
        resultsArea.setLineWrap(true);
        resultsArea.setWrapStyleWord(true);
        resultsArea.setName("resultsArea");
    }

    private JMenuBar createMenuBar() {
        JMenuBar menuBar = new JMenuBar();
        menuBar.add(createFileMenu());
        menuBar.add(createCatalogMenu());
        menuBar.add(createQuantitiesMenu());
        menuBar.add(createResultsMenu());
        return menuBar;
    }

    private JMenu createFileMenu() {
        JMenu fileMenu = new JMenu("File");
        addMenuItem(fileMenu, "New", this::newCatalog);
        fileMenu.addSeparator();
        addMenuItem(fileMenu, "Add Book...", this::showAddBookDialog);
        addMenuItem(fileMenu, "Remove Copy...", this::removeCopy);
        addMenuItem(fileMenu, "Delete Book...", this::deleteBook);
        fileMenu.addSeparator();
        addMenuItem(fileMenu, "Load...", this::loadCatalog);
        addMenuItem(fileMenu, "Save File...", this::saveCatalog);
        addMenuItem(fileMenu, "Save as CSV...", this::saveCatalogAsCsv);
        fileMenu.addSeparator();
        addMenuItem(fileMenu, "Exit", this::dispose);
        return fileMenu;
    }

    private JMenu createCatalogMenu() {
        JMenu catalogMenu = new JMenu("Catalog");
        addMenuItem(catalogMenu, "Export Titles by Genre...", this::exportTitlesByGenre);
        addMenuItem(catalogMenu, "Export Titles by Author...", this::exportTitlesByAuthor);
        catalogMenu.addSeparator();
        addMenuItem(catalogMenu, "All Books", () -> displayBooks("All Books", controller.listAllBooks()));
        addMenuItem(catalogMenu, "Find by ISBN...", this::findBookByIsbn);
        addMenuItem(catalogMenu, "List by Genre...", this::listBooksByGenre);
        addMenuItem(catalogMenu, "Search Title Keyword...", this::searchTitleKeyword);
        addMenuItem(catalogMenu, "List by Author...", this::listBooksByAuthor);
        addMenuItem(catalogMenu, "List by Title and Author...", this::listBooksByTitleAndAuthor);
        addMenuItem(catalogMenu, "List by Year...", this::listBooksByYear);
        catalogMenu.addSeparator();
        addMenuItem(catalogMenu, "Group by Author", this::groupBooksByAuthor);
        addMenuItem(catalogMenu, "Group by Genre", this::groupBooksByGenre);
        return catalogMenu;
    }

    private JMenu createQuantitiesMenu() {
        JMenu quantitiesMenu = new JMenu("Quantities");
        addMenuItem(quantitiesMenu, "Quantity by ISBN...", this::showQuantityByIsbn);
        addMenuItem(quantitiesMenu, "Quantity by Title and Author...", this::showQuantityByTitleAndAuthor);
        addMenuItem(quantitiesMenu, "Quantity by Year and Editor...", this::showQuantityByYearAndEditor);
        return quantitiesMenu;
    }
    private JMenu createResultsMenu() {
        JMenu resultsMenu = new JMenu("Results");
        addMenuItem(resultsMenu, "Save Results...", this::saveResults);
        addMenuItem(resultsMenu, "Clear Results", this::clearResults);
        return resultsMenu;
    }

    private void addMenuItem(JMenu menu, String label, Runnable action) {
        JMenuItem item = new JMenuItem(label);
        item.addActionListener(event -> action.run());
        menu.add(item);
    }

    private void findBookByIsbn() {
        String isbn = requestRequiredText("Find by ISBN", "Enter the ISBN:");
        if (isbn == null) {
            return;
        }
        try {
            Book book = controller.findBookByIsbn(isbn);
            appendResult("Book found:");
            appendResult(book.toString());
        } catch (LibraryException exception) {
            showError("Catalog Error", exception.getMessage());
        }
    }

    private void listBooksByGenre() {
        BookGenre genre = (BookGenre) JOptionPane.showInputDialog(
                this,
                "Select a genre:",
                "List by Genre",
                JOptionPane.QUESTION_MESSAGE,
                null,
                BookGenre.values(),
                BookGenre.values()[0]
        );
        if (genre != null) {
            displayBooks("Books in genre " + genre, controller.listBooksByGenre(genre));
        }
    }

    private void searchTitleKeyword() {
        String keyword = requestRequiredText("Search Title Keyword", "Enter a title keyword:");
        if (keyword != null) {
            displayBooks("Books with title keyword: " + keyword,
                    controller.listBooksByTitleKeyword(keyword));
        }
    }

    private void listBooksByAuthor() {
        String author = requestRequiredText("List by Author", "Enter the author:");
        if (author != null) {
            displayBooks("Books by " + author, controller.listBooksByAuthor(author));
        }
    }

    private void listBooksByTitleAndAuthor() {
        String title = requestRequiredText("List by Title and Author", "Enter the title:");
        if (title == null) {
            return;
        }
        String author = requestRequiredText("List by Title and Author", "Enter the author:");
        if (author != null) {
            displayBooks("Books titled " + title + " by " + author,
                    controller.listBooksByTitleAndAuthor(title, author));
        }
    }

    private void listBooksByYear() {
        Integer year = requestInteger("List by Year", "Enter the publication year:");
        if (year != null) {
            displayBooks("Books published in " + year, controller.listBooksByYear(year));
        }
    }

    private void groupBooksByAuthor() {
        Map<String, PriorityQueue<Book>> groups = controller.groupBooksByAuthor();
        if (groups.isEmpty()) {
            appendResult("No books are available to group by author.");
            return;
        }

        appendResult("Books grouped by author:");
        for (Map.Entry<String, PriorityQueue<Book>> group : groups.entrySet()) {
            appendResult(group.getKey() + ":");
            PriorityQueue<Book> orderedBooks = new PriorityQueue<>(group.getValue());
            while (!orderedBooks.isEmpty()) {
                appendResult("  " + orderedBooks.poll());
            }
        }
    }

    private void groupBooksByGenre() {
        Map<BookGenre, List<Book>> groups = controller.groupBooksByGenre();
        if (groups.isEmpty()) {
            appendResult("No books are available to group by genre.");
            return;
        }

        appendResult("Books grouped by genre:");
        for (BookGenre genre : BookGenre.values()) {
            List<Book> books = groups.get(genre);
            if (books != null && !books.isEmpty()) {
                appendResult(genre + ":");
                for (Book book : books) {
                    appendResult("  " + book);
                }
            }
        }
    }

    private void showQuantityByIsbn() {
        String isbn = requestRequiredText("Quantity by ISBN", "Enter the ISBN:");
        if (isbn != null) {
            appendResult("Copies for ISBN " + isbn + ": " + controller.getBookQuantity(isbn));
        }
    }

    private void showQuantityByTitleAndAuthor() {
        String title = requestRequiredText("Quantity by Title and Author", "Enter the title:");
        if (title == null) {
            return;
        }
        String author = requestRequiredText("Quantity by Title and Author", "Enter the author:");
        if (author != null) {
            int quantity = controller.getBooksQuantity(title, author);
            appendResult("Copies for " + title + " by " + author + ": " + quantity);
        }
    }

    private void showQuantityByYearAndEditor() {
        Integer year = requestInteger("Quantity by Year and Editor", "Enter the publication year:");
        if (year == null) {
            return;
        }
        String editor = requestRequiredText("Quantity by Year and Editor", "Enter the editor:");
        if (editor != null) {
            int quantity = controller.getBooksQuantity(year, editor);
            appendResult("Copies published in " + year + " by " + editor + ": " + quantity);
        }
    }

    private void displayBooks(String heading, List<Book> books) {
        appendResult(heading + ":");
        if (books.isEmpty()) {
            appendResult("No books found.");
            return;
        }
        for (Book book : books) {
            appendResult(book.toString());
        }
    }

    private String requestRequiredText(String title, String prompt) {
        String value = JOptionPane.showInputDialog(this, prompt, title, JOptionPane.QUESTION_MESSAGE);
        if (value == null) {
            return null;
        }
        String trimmedValue = value.trim();
        if (trimmedValue.isEmpty()) {
            showError("Invalid Input", "This field cannot be empty.");
            return null;
        }
        return trimmedValue;
    }

    private Integer requestInteger(String title, String prompt) {
        String value = requestRequiredText(title, prompt);
        if (value == null) {
            return null;
        }
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException exception) {
            showError("Invalid Input", "Enter a whole number.");
            return null;
        }
    }
    private void newCatalog() {
        if (!controller.isCatalogEmpty()) {
            int choice = JOptionPane.showConfirmDialog(
                    this,
                    "Create a new catalog and discard the current in-memory catalog?",
                    "New Catalog",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.WARNING_MESSAGE
            );
            if (choice != JOptionPane.YES_OPTION) {
                return;
            }
        }

        controller.newCatalog();
        appendResult("A new empty catalog was created.");
    }

    private void showAddBookDialog() {
        JTextField titleField = new JTextField(22);
        JTextField authorField = new JTextField(22);
        JTextField yearField = new JTextField(22);
        JTextField editorField = new JTextField(22);
        JTextField isbnField = new JTextField(22);
        JComboBox<BookGenre> genreBox = new JComboBox<>(BookGenre.values());
        JTextField quantityField = new JTextField("1", 22);

        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.add(new javax.swing.JLabel("Title:"));
        form.add(titleField);
        form.add(new javax.swing.JLabel("Author:"));
        form.add(authorField);
        form.add(new javax.swing.JLabel("Year:"));
        form.add(yearField);
        form.add(new javax.swing.JLabel("Editor:"));
        form.add(editorField);
        form.add(new javax.swing.JLabel("ISBN:"));
        form.add(isbnField);
        form.add(new javax.swing.JLabel("Genre:"));
        form.add(genreBox);
        form.add(new javax.swing.JLabel("Quantity:"));
        form.add(quantityField);

        int choice = JOptionPane.showConfirmDialog(
                this,
                form,
                "Add Book",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );
        if (choice != JOptionPane.OK_OPTION) {
            return;
        }

        String title = titleField.getText().trim();
        String author = authorField.getText().trim();
        String yearText = yearField.getText().trim();
        String editor = editorField.getText().trim();
        String isbn = isbnField.getText().trim();
        String quantityText = quantityField.getText().trim();

        if (title.isEmpty() || author.isEmpty() || yearText.isEmpty()
                || editor.isEmpty() || isbn.isEmpty() || quantityText.isEmpty()) {
            showError("Invalid Book", "All fields are required.");
            return;
        }

        try {
            int year = Integer.parseInt(yearText);
            int quantity = Integer.parseInt(quantityText);
            BookGenre genre = (BookGenre) genreBox.getSelectedItem();
            if (genre == null) {
                showError("Invalid Book", "Select a genre.");
                return;
            }

            Book book = new Book(title, author, year, editor, isbn, genre);
            controller.addBook(book, quantity);
            appendResult("Added " + quantity + " copy/copies: " + book);
        } catch (NumberFormatException exception) {
            showError("Invalid Book", "Year and quantity must be whole numbers.");
        } catch (LibraryException exception) {
            showError("Catalog Error", exception.getMessage());
        }
    }

    private void removeCopy() {
        String isbn = requestIsbn("Remove Copy", "Enter the ISBN of the book:");
        if (isbn == null) {
            return;
        }

        try {
            Book removedBook = controller.removeCopy(isbn);
            appendResult("Removed one copy of " + removedBook
                    + ". Remaining copies: " + controller.getQuantity(isbn) + ".");
        } catch (LibraryException exception) {
            showError("Catalog Error", exception.getMessage());
        }
    }

    private void deleteBook() {
        String isbn = requestIsbn("Delete Book", "Enter the ISBN of the book to delete:");
        if (isbn == null) {
            return;
        }

        try {
            Book deletedBook = controller.deleteBook(isbn);
            appendResult("Deleted book from the catalog: " + deletedBook);
        } catch (LibraryException exception) {
            showError("Catalog Error", exception.getMessage());
        }
    }

    private String requestIsbn(String title, String message) {
        String value = JOptionPane.showInputDialog(this, message, title, JOptionPane.QUESTION_MESSAGE);
        if (value == null) {
            return null;
        }
        String isbn = value.trim();
        if (isbn.isEmpty()) {
            showError("Invalid ISBN", "ISBN cannot be empty.");
            return null;
        }
        return isbn;
    }

    private void exportTitlesByGenre() {
        Path path = chooseSavePath("Export Titles by Genre", "Text files (*.txt)", "txt");
        if (path == null) {
            return;
        }
        try {
            controller.exportTitlesByGenre(path.toString());
            appendResult("Titles grouped by genre exported to " + path.getFileName() + ".");
        } catch (IOException | UncheckedIOException exception) {
            showError("File Error", "Could not export titles by genre: " + exception.getMessage());
        }
    }

    private void exportTitlesByAuthor() {
        Path path = chooseSavePath("Export Titles by Author", "CSV files (*.csv)", "csv");
        if (path == null) {
            return;
        }
        try {
            controller.exportTitlesByAuthor(path.toString());
            appendResult("Titles grouped by author exported to " + path.getFileName() + ".");
        } catch (IOException | UncheckedIOException exception) {
            showError("File Error", "Could not export titles by author: " + exception.getMessage());
        }
    }
    private void loadCatalog() {
        Path path = chooseOpenPath("Load Catalog", "Text files (*.txt)", "txt");
        if (path == null) {
            return;
        }

        try {
            LibraryIO.ImportResult result = controller.loadCatalog(path.toString());
            appendResult("Loaded " + result.importedEntries() + " catalog entry/entries and "
                    + result.importedCopies() + " copy/copies from " + path.getFileName() + ".");
            for (LibraryIO.ImportError error : result.errors()) {
                appendResult("Line " + error.lineNumber() + ": " + error.errorMessage()
                        + " [" + error.lineContent() + "]");
            }
        } catch (IOException exception) {
            showError("File Error", "Could not load catalog: " + exception.getMessage());
        }
    }

    private void saveCatalog() {
        Path path = chooseSavePath("Save Catalog", "Text files (*.txt)", "txt");
        if (path == null) {
            return;
        }

        try {
            controller.saveCatalog(path.toString());
            appendResult("Catalog saved to " + path.getFileName() + ".");
        } catch (IOException | UncheckedIOException exception) {
            showError("File Error", "Could not save catalog: " + exception.getMessage());
        }
    }

    private void saveCatalogAsCsv() {
        Path path = chooseSavePath("Save Catalog as CSV", "CSV files (*.csv)", "csv");
        if (path == null) {
            return;
        }

        try {
            controller.saveCatalogAsCsv(path.toString());
            appendResult("Catalog saved as CSV to " + path.getFileName() + ".");
        } catch (IOException | UncheckedIOException exception) {
            showError("File Error", "Could not save catalog as CSV: " + exception.getMessage());
        }
    }

    private Path chooseOpenPath(String title, String filterDescription, String extension) {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle(title);
        chooser.setFileFilter(new FileNameExtensionFilter(filterDescription, extension));
        if (chooser.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) {
            return null;
        }
        return chooser.getSelectedFile().toPath();
    }

    private Path chooseSavePath(String title, String filterDescription, String extension) {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle(title);
        chooser.setFileFilter(new FileNameExtensionFilter(filterDescription, extension));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return null;
        }

        Path path = chooser.getSelectedFile().toPath();
        String filename = path.getFileName().toString();
        if (!filename.toLowerCase(Locale.ROOT).endsWith("." + extension)) {
            path = path.resolveSibling(filename + "." + extension);
        }
        return path;
    }

    private void showError(String title, String message) {
        appendResult("Error: " + message);
        JOptionPane.showMessageDialog(this, message, title, JOptionPane.ERROR_MESSAGE);
    }

    private void clearResults() {
        resultsArea.setText("");
    }

    private void saveResults() {
        Path path = chooseSavePath("Save Results", "Text files (*.txt)", "txt");
        if (path == null) {
            return;
        }

        try {
            Files.writeString(path, resultsArea.getText(), StandardCharsets.UTF_8);
            JOptionPane.showMessageDialog(
                    this,
                    "Results saved successfully.",
                    "Save Results",
                    JOptionPane.INFORMATION_MESSAGE
            );
        } catch (IOException exception) {
            showError("File Error", "Could not save results: " + exception.getMessage());
        }
    }
}

