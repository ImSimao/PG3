package i2627.trab2.grupo2;

import i2627.trab2.grupo1.*;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.function.Supplier;

public class LibraryIO {
    /**
     * Exporta o catálogo da biblioteca library para um ficheiro de texto, codificado em UTF-8, com nome filename.
     * Uma entrada do catálogo é representada por uma linha no ficheiro, com o seguinte formato:
     * Book:{title: <title>, author: <author>, year: <year>, editor: <editor>, isbn: <isbn>, genre: <genre>},<quantity>
     * onde <title>, <author>, <year>, <editor>, <isbn> e <genre> são os valores correspondentes aos atributos do livro,
     * e <quantity> é a quantidade de cópias desse livro na biblioteca.
     * A implementação deste método utiliza um Consumer e o método forEachCatalogEntry da classe Library para produzir
     * a saída no ficheiro.
     * @param library A biblioteca cujo catálogo será exportado.
     * @param filename O nome do ficheiro onde o catálogo será exportado.
     * @throws IOException Se ocorrer um erro na criação do ficheiro.
     */
    public static void exportCatalogToFile(Library library, String filename) throws IOException {
        try (BufferedWriter writer = Files.newBufferedWriter(Path.of(filename), StandardCharsets.UTF_8)) {
            library.forEachCatalogEntry(entry ->
                    writeLine(writer, entry.getBook().toString() + "," + entry.getQuantity()));
        }
    }

    /**
     * Exporta o catálogo da biblioteca library para um ficheiro de texto com formato CSV (Comma-Separated Values), 
     * codificado em UTF-8 e com nome filename.
     * A primeira linha do ficheiro contém os nomes das colunas: title, author, year, editor, isbn, genre, quantity.
     * As restantes linhas contêm os valores correspondentes aos atributos do livro e a quantidade de cópias desse livro 
     * na biblioteca, separados por vírgulas.
     * A implementação deste método utiliza um Consumer e o método forEachCatalogEntry da classe Library para produzir
     * a saída no ficheiro.
     * @param library A biblioteca cujo catálogo será exportado.
     * @param filename O nome do ficheiro onde o catálogo será exportado.
     * @throws IOException Se ocorrer um erro na criação do ficheiro.
     */
    public static void exportCatalogToCSV(Library library, String filename) throws IOException {
        try (BufferedWriter writer = Files.newBufferedWriter(Path.of(filename), StandardCharsets.UTF_8)) {
            writeLine(writer, "title,author,year,editor,isbn,genre,quantity");
            library.forEachCatalogEntry(entry -> {
                Book book = entry.getBook();
                writeLine(writer, csvField(book.title()) + ","
                        + csvField(book.author()) + ","
                        + book.year() + ","
                        + csvField(book.editor()) + ","
                        + book.isbn() + ","
                        + book.genre() + ","
                        + entry.getQuantity());
            });
        }
    }

    private static String csvField(String value) {
        if (value.indexOf(',') >= 0) {
            return "\"" + value + "\"";
        }
        return value;
    }

    private static void writeLine(BufferedWriter writer, String line) {
        try {
            writer.write(line);
            writer.newLine();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    public record ImportError(int lineNumber, String lineContent, String errorMessage) {};
    public record ImportResult(int importedEntries, int importedCopies, List<ImportError> errors) {};

    /**
     * Importa o catálogo de livros de um ficheiro de texto, codificado em UTF-8, com nome filename para a biblioteca library.
     * Cada linha do ficheiro deve ter o seguinte formato:
     * Book:{title: <title>, author: <author>, year: <year>, editor: <editor>, isbn: <isbn>, genre: <genre>},<quantity>
     * onde <title>, <author>, <year>, <editor>, <isbn> e <genre> são os valores correspondentes aos atributos do livro,
     * e <quantity> é a quantidade de cópias desse livro na biblioteca.
     * Sugere-se a utilização do método split da classe String para dividir cada linha do ficheiro de texto em duas componentes:
     * 1. Atributos que caracterizam um livro;
     * 2. Quantidade de cópias desse livro.
     * Uma expressão regular que permite concretizar este objetivo é: ",(?=\\d+$)". Procure esclarecer o significado desta
     * expressão regular na documentação da classe Pattern.
     *
     * , é a vírgula que separa o livro da quantidade.
     * (?=...) é uma verificação à frente. Confirma o que vem a seguir, mas não o retira da linha. Por isso o split parte nessa vírgula e os dígitos ficam na segunda parte.
     * \d+ significa um ou mais dígitos.
     * $ significa o fim da linha. Depois desses dígitos não pode vir mais nada.
     *
     *
     * A implementação deste método deve utilizar o método parse da classe Book para criar um objeto Book a partir
     * da primeira componente da linha do ficheiro de texto.
     * Uma linha inválida é registada e o processamento continua. A adição de livros com códigos ISBN já existentes
     * acumula quantidades.
     * O método retorna um objeto ImportResult que contém o número de entradas importadas com sucesso, o número total
     * de cópias importadas e uma lista de erros encontrados durante a importação.
     * Cada erro é representado por um objeto ImportError que contém o número da linha, o conteúdo da linha e uma
     * mensagem de erro. As mensagens de erro são obtidas por análise dos testes unitários da classe BookTest e
     * da classe LibraryIOTest.
     * @param library A biblioteca para a qual o catálogo será importado.
     * @param filename O nome do ficheiro do qual o catálogo será importado.
     * @return Um objeto ImportResult que contém o número de entradas importadas com sucesso, o número total de cópias
     * importadas e uma lista de erros encontrados durante a importação.
     * @throws IOException Se ocorrer um erro durante o processo de abertura e leitura do ficheiro.
     */
    public static ImportResult importCatalogFromFile(Library library, String filename) throws IOException {
        List<ImportError> errors = new ArrayList<>();
        int importedEntries = 0;
        int importedCopies = 0;
        int lineNumber = 0;
        try (BufferedReader reader = Files.newBufferedReader(Path.of(filename), StandardCharsets.UTF_8)) {
            String line;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                String[] parts = line.split(",(?=\\d+$)", -1);
                if (parts.length != 2) {
                    errors.add(new ImportError(lineNumber, line, "Invalid catalog entry format"));
                    continue;
                }
                int quantity;
                try {
                    quantity = Integer.parseInt(parts[1]);
                } catch (NumberFormatException e) {
                    errors.add(new ImportError(lineNumber, line, "Invalid catalog entry format"));
                    continue;
                }
                if (quantity <= 0) {
                    errors.add(new ImportError(lineNumber, line, "Invalid catalog entry format"));
                    continue;
                }
                Book book;
                try {
                    book = Book.parse(parts[0]);
                } catch (IllegalArgumentException e) {
                    errors.add(new ImportError(lineNumber, line, e.getMessage()));
                    continue;
                }
                library.addBook(book, quantity);
                importedEntries++;
                importedCopies += quantity;
            }
        }
        return new ImportResult(importedEntries, importedCopies, errors);
    }

    /**
     * Método genérico que recebe uma coleção de livros agrupados por uma chave K, uma função que mapeia cada livro
     * para um objeto de tipo R, um supplier que fornece uma coleção nova e vazia de objetos de tipo R, e um consumer 
     * que consome cada objeto de tipo R e a chave K correspondente.
     * Para cada entrada do mapa, o método adiciona à coleção obtida através do supplier o resultado da aplicação da função
     * de mapeamento. Para cada entrada na nova coleção aplica o consumer, passando o objeto de tipo R e a chave K correspondente.
     * @param booksMap Coleção de livros agrupados por uma chave K.
     * @param supplier Fornecedor de uma coleção nova e vazia de objetos de tipo R.
     * @param mapper Função que mapeia cada livro para um objeto de tipo R.
     * @param consumer Consumidor que consome cada objeto de tipo R e a chave K correspondente.
     * @param <K> Tipo da chave que agrupa os livros.
     * @param <V> Tipo da coleção de livros.
     * @param <R> Tipo do objeto resultante da aplicação da função de mapeamento.
     */
    public static <K, V extends Collection<Book>, R> void exportGroup(
            Map<K,V> booksMap, Supplier<? extends Collection<R>> supplier, Function<Book, R> mapper, BiConsumer<R, K> consumer) {
        for (Map.Entry<K, V> entry : booksMap.entrySet()) {
            Collection<R> group = supplier.get();
            for (Book book : entry.getValue()) {
                group.add(mapper.apply(book));
            }
            for (R value : group) {
                consumer.accept(value, entry.getKey());
            }
        }
    }

    /**
     * Exporta os títulos dos livros da biblioteca library agrupados por género para um ficheiro de texto, codificado
     * em UTF-8, com nome filename.
     * Cada linha do ficheiro contém o género e o título do livro, separados por uma vírgula.
     * Não devem existir títulos de livros repetidos dentro de cada grupo e devem estar ordenados alfabeticamente,
     * sem distinguir maiúsculas de minúsculas.
     * A implementação deste método deve recorrer ao método groupBooksByGenre da classe Library para agrupar os livros 
     * por género e passa o resultado ao método exportGroup. O supplier, mapper e consumer são definidos de forma a 
     * produzir a saída desejada no ficheiro.
     * @param library A biblioteca cujos títulos dos livros serão exportados.
     * @param filename O nome do ficheiro onde os títulos dos livros serão exportados.
     * @throws IOException Se ocorrer um erro na criação do ficheiro.
     */
    public static void exportTitlesByGenre(Library library, String filename) throws IOException {
        try (BufferedWriter writer = Files.newBufferedWriter(Path.of(filename), StandardCharsets.UTF_8)) {
            exportGroup(
                    library.groupBooksByGenre(),
                    () -> new TreeSet<>(String.CASE_INSENSITIVE_ORDER),
                    Book::title,
                    (title, genre) -> writeLine(writer, genre + "," + title)
            );
        }
    }

    /**
     * Exporta os títulos dos livros da biblioteca library agrupados por autor para um ficheiro de texto com formato CSV
     * (Comma-Separated Values), codificado em UTF-8, com nome filename.
     * A primeira linha do ficheiro contém os nomes das colunas (author e title) e as restantes linhas contêm pares autor,
     * título. Os autores são exportados por ordem alfabética. Não devem existir títulos de livros repetidos dentro de 
     * cada grupo e devem estar ordenados alfabeticamente, sem distinguir maiúsculas de minúsculas.
     * A implementação deste método deve recorrer ao método groupBooksByAuthor da classe Library para agrupar os livros
     * por autor e passa o resultado ao método exportGroup. O supplier, mapper e consumer são definidos de forma a
     * produzir a saída desejada no ficheiro.
     * @param library A biblioteca cujos títulos dos livros serão exportados.
     * @param filename O nome do ficheiro onde os títulos dos livros serão exportados.
     * @throws IOException Se ocorrer um erro na criação do ficheiro.
     */
    public static void exportTitlesByAuthor(Library library, String filename) throws IOException {
        try (BufferedWriter writer = Files.newBufferedWriter(Path.of(filename), StandardCharsets.UTF_8)) {
            writeLine(writer, "author,title");
            exportGroup(
                    library.groupBooksByAuthor(),
                    () -> new TreeSet<>(String.CASE_INSENSITIVE_ORDER),
                    Book::title,
                    (title, author) -> writeLine(writer, csvField(author) + "," + title)
            );
        }
    }
}
