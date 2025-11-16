package example.micronaut.lesson12.graphql;

import example.micronaut.lesson12.model.Author;
import example.micronaut.lesson12.model.Book;
import example.micronaut.lesson12.model.CreateBookInput;
import example.micronaut.lesson12.repository.AuthorRepository;
import example.micronaut.lesson12.repository.BookRepository;
import graphql.schema.DataFetcher;
import graphql.schema.DataFetchingEnvironment;
import jakarta.inject.Inject;
import jakarta.inject.Singleton;
import lombok.extern.slf4j.Slf4j;

import java.util.List;
import java.util.Map;

/**
 * GraphQL Data Fetcher for Book operations.
 *
 * Data Fetchers are the heart of GraphQL - they define HOW to fetch data
 * for each field in your GraphQL schema.
 *
 * Key Concepts:
 * - Query fetchers retrieve data (GET operations)
 * - Mutation fetchers modify data (CREATE, UPDATE, DELETE)
 * - Field fetchers resolve nested fields (e.g., Book.author)
 *
 * This class demonstrates all three patterns.
 */
@Slf4j
@Singleton
public class BookDataFetcher {

    private final BookRepository bookRepository;
    private final AuthorRepository authorRepository;

    @Inject
    public BookDataFetcher(BookRepository bookRepository, AuthorRepository authorRepository) {
        this.bookRepository = bookRepository;
        this.authorRepository = authorRepository;
    }

    /**
     * Query: Get all books.
     *
     * GraphQL Query:
     * query {
     *   books {
     *     id
     *     title
     *     price
     *   }
     * }
     */
    public DataFetcher<List<Book>> books() {
        return env -> {
            log.info("Fetching all books");
            return bookRepository.findAll();
        };
    }

    /**
     * Query: Get a single book by ID.
     *
     * GraphQL Query:
     * query {
     *   book(id: 1) {
     *     id
     *     title
     *     author {
     *       name
     *     }
     *   }
     * }
     */
    public DataFetcher<Book> book() {
        return env -> {
            Long id = Long.parseLong(env.getArgument("id"));
            log.info("Fetching book with ID: {}", id);
            return bookRepository.findById(id).orElse(null);
        };
    }

    /**
     * Query: Search books by title keyword.
     *
     * GraphQL Query:
     * query {
     *   searchBooks(keyword: "Clean") {
     *     id
     *     title
     *   }
     * }
     */
    public DataFetcher<List<Book>> searchBooks() {
        return env -> {
            String keyword = env.getArgument("keyword");
            log.info("Searching books with keyword: {}", keyword);
            return bookRepository.searchByTitle(keyword);
        };
    }

    /**
     * Query: Get books by genre.
     *
     * GraphQL Query:
     * query {
     *   booksByGenre(genre: "Programming") {
     *     id
     *     title
     *     genre
     *   }
     * }
     */
    public DataFetcher<List<Book>> booksByGenre() {
        return env -> {
            String genre = env.getArgument("genre");
            log.info("Fetching books by genre: {}", genre);
            return bookRepository.findByGenre(genre);
        };
    }

    /**
     * Mutation: Create a new book.
     *
     * GraphQL Mutation:
     * mutation {
     *   createBook(input: {
     *     title: "New Book"
     *     authorId: 1
     *     isbn: "123-456"
     *     price: 29.99
     *     pages: 300
     *   }) {
     *     id
     *     title
     *   }
     * }
     */
    public DataFetcher<Book> createBook() {
        return env -> {
            Map<String, Object> input = env.getArgument("input");
            log.info("Creating new book with input: {}", input);

            CreateBookInput createInput = mapToCreateBookInput(input);

            Book book = new Book();
            book.setTitle(createInput.getTitle());
            book.setAuthorId(createInput.getAuthorId());
            book.setIsbn(createInput.getIsbn());
            book.setPrice(createInput.getPrice());
            book.setPages(createInput.getPages());
            book.setGenre(createInput.getGenre());
            book.setPublishedYear(createInput.getPublishedYear());

            return bookRepository.save(book);
        };
    }

    /**
     * Mutation: Delete a book by ID.
     *
     * GraphQL Mutation:
     * mutation {
     *   deleteBook(id: 1)
     * }
     */
    public DataFetcher<Boolean> deleteBook() {
        return env -> {
            Long id = Long.parseLong(env.getArgument("id"));
            log.info("Deleting book with ID: {}", id);
            return bookRepository.deleteById(id);
        };
    }

    /**
     * Field Resolver: Resolve the 'author' field of a Book.
     *
     * This is called when a GraphQL query requests the author field:
     * query {
     *   books {
     *     title
     *     author {
     *       name
     *     }
     *   }
     * }
     *
     * Without this, you'd need to pre-load authors with books (N+1 problem).
     */
    public DataFetcher<Author> bookAuthor() {
        return env -> {
            Book book = env.getSource();
            Long authorId = book.getAuthorId();
            log.debug("Resolving author for book: {} (authorId: {})", book.getTitle(), authorId);
            return authorRepository.findById(authorId).orElse(null);
        };
    }

    // Helper method to map input to CreateBookInput
    private CreateBookInput mapToCreateBookInput(Map<String, Object> input) {
        CreateBookInput createInput = new CreateBookInput();
        createInput.setTitle((String) input.get("title"));
        createInput.setAuthorId(Long.parseLong(input.get("authorId").toString()));
        createInput.setIsbn((String) input.get("isbn"));
        createInput.setPrice(new java.math.BigDecimal(input.get("price").toString()));
        createInput.setPages(Integer.parseInt(input.get("pages").toString()));
        createInput.setGenre((String) input.get("genre"));

        if (input.containsKey("publishedYear") && input.get("publishedYear") != null) {
            createInput.setPublishedYear(Integer.parseInt(input.get("publishedYear").toString()));
        }

        return createInput;
    }
}
