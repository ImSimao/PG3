# Relatório do Grupo 3


A aplicação **Library App** disponibiliza uma interface Swing para o catálogo de livros dos Grupos 1 e 2 de Trab2. A janela tem menus para gerir ficheiros e o catálogo, consultar e agrupar livros, calcular quantidades e guardar resultados. As operações são delegadas às classes `Library` e `LibraryIO`, através de `LibraryController`.

`LibraryApp` inicia `LibraryFrame` na Event Dispatch Thread do Swing. O controlador mantém a instância ativa de `Library`. A opção **New** substitui-a por um catálogo vazio, pedindo confirmação quando o catálogo atual contém livros.

## Interface

```
LibraryFrame (JFrame)
└── gestor de layout: BorderLayout
    ├── barra de menus (JMenuBar)
    │   ├── File (JMenu)
    │   │   ├── New (JMenuItem)
    │   │   ├── Add Book, Remove Copy, Delete Book (JMenuItem)
    │   │   ├── Load, Save File, Save as CSV (JMenuItem)
    │   │   └── Exit (JMenuItem)
    │   ├── Catalog (JMenu)
    │   │   ├── Export Titles by Genre, Export Titles by Author (JMenuItem)
    │   │   ├── All Books, Find by ISBN (JMenuItem)
    │   │   ├── List by Genre, Search Title Keyword (JMenuItem)
    │   │   ├── List by Author, Title and Author, Year (JMenuItem)
    │   │   └── Group by Author, Group by Genre (JMenuItem)
    │   ├── Quantities (JMenu)
    │   │   └── Quantity by ISBN, Title and Author, Year and Editor (JMenuItem)
    │   └── Results (JMenu)
    │       └── Save Results, Clear Results (JMenuItem)
    └── região central (BorderLayout.CENTER)
        └── JScrollPane
            └── JTextArea (resultsArea, não editável)

Diálogos auxiliares
├── Add Book (JOptionPane)
│   └── JPanel — gestor GridLayout(0, 2, 8, 8)
│       ├── JTextField: title, author, year, editor, ISBN, quantity
│       └── JComboBox<BookGenre>: genre
├── diálogos de parâmetros (JOptionPane): ISBN, título, autor, palavra-chave,
│   ano, editor e seleção de género
├── seleção de ficheiros (JFileChooser)
└── mensagens de erro e confirmação (JOptionPane)
```

A janela usa `BorderLayout`. A barra superior contém quatro menus: **File**, **Catalog**, **Quantities** e **Results**. O menu **File** agrupa operações de criação, alteração, importação, exportação e saída. **Catalog** reúne exportações de títulos, listagens e agrupamentos. A área de resultados ocupa o centro, dentro de um `JScrollPane`, e não pode ser editada diretamente.

## Organização das classes

- **`LibraryApp`** contém `main` e inicia a interface no Event Dispatch Thread do Swing.
- **`LibraryFrame`** constrói a janela, os menus e a área de resultados. Recolhe parâmetros em diálogos, valida entradas simples, chama o controlador e apresenta resultados ou erros.
- **`LibraryController`** mantém a biblioteca ativa e encaminha pedidos para `Library` ou `LibraryIO`. Para listar livros de um autor, copia a fila de prioridade de `groupBooksByAuthor()` e usa `poll()`, preservando a ordem definida pelo modelo sem alterar a fila original.
- **`Library`** (Grupo 1) gere o catálogo em memória: adiciona livros, remove exemplares ou entradas, pesquisa ISBN, lista, agrupa e calcula quantidades.
- **`LibraryIO`** (Grupo 2) importa e exporta catálogos e exporta títulos agrupados por género ou autor.

## Operações e tratamento de situações

No menu **File**, Add Book valida campos obrigatórios, converte ano e quantidade para inteiros e acrescenta o livro. Remove Copy decrementa um exemplar; Delete Book remove a entrada inteira. Load acrescenta as entradas importadas ao catálogo atual e apresenta erros de linhas inválidas. Save File grava o formato textual, enquanto Save as CSV grava CSV. New pede confirmação quando o catálogo contém livros.

No menu **Catalog**, as opções Export Titles gravam títulos agrupados por género ou autor. As restantes opções permitem listar todos os livros, pesquisar por ISBN, género ou palavra-chave, filtrar por autor, título e autor ou ano, e agrupar por autor ou género. **Quantities** consulta exemplares por ISBN, título e autor, ou ano e editor.

Os resultados são acrescentados à área de texto. Save Results grava apenas o conteúdo dessa área; Clear Results limpa apenas o texto. Guardar resultados não exporta o catálogo. Cancelar um formulário ou seletor de ficheiro abandona a operação sem alterar o catálogo. Erros de validação, ISBN inexistentes e falhas de acesso a ficheiros são comunicados sem terminar a aplicação.

## Aspetos diferenciadores

- A separação entre `LibraryFrame` e `LibraryController` distingue a apresentação da lógica do catálogo.
- O menu **File** agrupa operações de ficheiro e alterações; **Catalog** concentra consultas, agrupamentos e exportações de títulos.
- A importação acumula quantidades para ISBN existentes e identifica as linhas inválidas.
- Os livros por autor são apresentados pela ordem da fila de prioridade; os géneros seguem a ordem de `BookGenre`.
- O cancelamento não altera o catálogo e New pede confirmação quando existem livros.