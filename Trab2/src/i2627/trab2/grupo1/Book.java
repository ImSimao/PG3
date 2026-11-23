package i2627.trab2.grupo1;

import java.util.Objects;

public record Book(String title, String author, int year, String editor, String isbn, BookGenre genre) {
    /**
     * Verifica a igualdade entre este Book e o objeto recebido no parâmetro obj.
     * @param obj   referência do objeto a comparar.
     * @return true se os dois objetos tiverem o mesmo ISBN; false, caso contrário
     */
    @Override
    public boolean equals(Object obj) {
        return obj instanceof Book other && Objects.equals(isbn, other.isbn);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(isbn);
    }

    /**
     * Retorna uma ‘string’ com o formato: "Book:{title: <title>, author: <author>, year: <year>, editor: <editor>,
     * isbn: <isbn>, genre: <genre>}", onde os 'tokens' envolvidos entre os caracteres '<' e '>', incluídos, correspondem
     * aos atributos do livro.
     * Versão base: considere que os atributos de book não incluem o caractere separador (ou seja, não incluem o caractere vírgula).
     * Versão valorizada: se os atributos title, author ou editor incluírem caracteres vírgula, os mesmos devem ficar envolvidos entre
     * caracteres aspas na 'string' retornada.
     * @return Uma 'string' com a representação do estado deste objeto.
     */
    @Override
    public String toString() {

        return "Book:{title: " +quoteNeeded(title)
                + ", author: " +quoteNeeded(author)
                + ", year: " + year
                + ", editor: " +quoteNeeded(editor)
                + ", isbn: " + isbn
                + ", genre: " + genre + "}";
    }
    private static String quoteNeeded(String value) {   //aux method to add quotes for Title, author and editor (If needed)
        if (value.indexOf(',') >= 0) {
            return "\"" + value + "\"";
        }
        return value;
    }
    /**
     * Recebe no parâmetro line uma 'string' com o formato: "Book:{title: <title>, author: <author>, year: <year>,
     * editor: <editor>, isbn: <isbn>, genre: <genre>}", e retorna um novo Book iniciado com os valores definidos
     * pelos 'tokens' envolvidos entre os caracteres '<' e '>', inclusíve. Produz a exceção IllegalArgumentException
     * com a mensagem "Invalid book format" se a 'string' recebida no parâmetro line não cumprir, escrupulosamente,
     * o formato definido.
     * Versão base: considere que os atributos de book não incluem o caractere separador (ou seja, não incluem o caractere vírgula).
     * Versão valorizada: suporta que o valor esteja envolvido entre aspas. Um valor está envolvido entre aspas quando
     * @param line String com os valores que definem os atributos de um Book.
     * @return Um Book iniciado com os valores definidos em line.
     */
    public static Book parse(String line) {
        if (line == null || !line.startsWith("Book:{") || !line.endsWith("}")) {
            throw new IllegalArgumentException("Invalid book format");
        }
        int[] pos = {"Book:{".length()};

        String title = readField(line, pos, "title");
        expect(line, pos, ", ");
        String author = readField(line, pos, "author");
        expect(line, pos, ", ");
        String yearText = readField(line, pos, "year");
        expect(line, pos, ", ");
        String editor = readField(line, pos, "editor");
        expect(line, pos, ", ");
        String isbn = readField(line, pos, "isbn");
        expect(line, pos, ", ");
        String genreText = readField(line, pos, "genre");
        expect(line, pos, "}");

        if (pos[0] != line.length()) {
            throw new IllegalArgumentException("Invalid book format");
        }
        try {
            int year = Integer.parseInt(yearText);
            BookGenre genre = BookGenre.valueOf(genreText);
            return new Book(title, author, year, editor, isbn, genre);
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException("Invalid book format");
        }
    }

    private static String readField(String line, int[] pos, String key) {
        String prefix = key + ": ";
        if (!line.startsWith(prefix, pos[0])) {
            throw new IllegalArgumentException("Invalid book format");
        }
        pos[0] += prefix.length();
        return readValue(line, pos);
    }

    private static String readValue(String line, int[] pos) {
        if (pos[0] >= line.length()) {
            throw new IllegalArgumentException("Invalid book format");
        }
        String value;
        if (line.charAt(pos[0]) == '"') {
            int end = line.indexOf('"', pos[0] + 1);
            if (end < 0) {
                throw new IllegalArgumentException("Invalid book format");
            }
            value = line.substring(pos[0] + 1, end);
            pos[0] = end + 1;
        } else {
            int end = line.length();
            int comma = line.indexOf(',', pos[0]);
            int brace = line.indexOf('}', pos[0]);
            if (comma >= 0 && comma < end) {
                end = comma;
            }
            if (brace >= 0 && brace < end) {
                end = brace;
            }
            value = line.substring(pos[0], end);
            pos[0] = end;
        }
        if (value.isEmpty()) {
            throw new IllegalArgumentException("Invalid book format");
        }
        return value;
    }

    private static void expect(String line, int[] pos, String text) {
        if (!line.startsWith(text, pos[0])) {
            throw new IllegalArgumentException("Invalid book format");
        }
        pos[0] += text.length();
    }

}
