package example.micronaut.lesson12.repository;

import example.micronaut.lesson12.model.Book;
import jakarta.inject.Singleton;
import lombok.extern.slf4j.Slf4j;

import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

/**
 * In-memory repository for Book entities.
 *
 * In a real application, this would be backed by a database.
 * For GraphQL demos, an in-memory store is sufficient.
 */
@Slf4j
@Singleton
public class BookRepository {

    private final Map<Long, Book> books = new ConcurrentHashMap<>();
    private final AtomicLong idGenerator = new AtomicLong(1);

    public BookRepository() {
        // Initialize with sample data
        initSampleData();
    }

    private void initSampleData() {
        save(new Book(null, "The Pragmatic Programmer", 1L, "978-0135957059",
                new BigDecimal("49.99"), 352, "Programming", 2019));
        save(new Book(null, "Clean Code", 2L, "978-0132350884",
                new BigDecimal("42.99"), 464, "Programming", 2008));
        save(new Book(null, "Design Patterns", 3L, "978-0201633612",
                new BigDecimal("54.99"), 395, "Programming", 1994));
        save(new Book(null, "Effective Java", 4L, "978-0134685991",
                new BigDecimal("47.99"), 416, "Programming", 2017));
        save(new Book(null, "Refactoring", 2L, "978-0134757599",
                new BigDecimal("51.99"), 448, "Programming", 2018));

        log.info("Initialized BookRepository with {} sample books", books.size());
    }

    public Book save(Book book) {
        if (book.getId() == null) {
            book.setId(idGenerator.getAndIncrement());
            log.info("Creating new book: {} (ID: {})", book.getTitle(), book.getId());
        } else {
            log.info("Updating book: {} (ID: {})", book.getTitle(), book.getId());
        }
        books.put(book.getId(), book);
        return book;
    }

    public Optional<Book> findById(Long id) {
        return Optional.ofNullable(books.get(id));
    }

    public List<Book> findAll() {
        return new ArrayList<>(books.values());
    }

    public List<Book> findByAuthorId(Long authorId) {
        return books.values().stream()
                .filter(book -> book.getAuthorId().equals(authorId))
                .collect(Collectors.toList());
    }

    public List<Book> findByGenre(String genre) {
        return books.values().stream()
                .filter(book -> genre.equalsIgnoreCase(book.getGenre()))
                .collect(Collectors.toList());
    }

    public List<Book> searchByTitle(String keyword) {
        return books.values().stream()
                .filter(book -> book.getTitle().toLowerCase().contains(keyword.toLowerCase()))
                .collect(Collectors.toList());
    }

    public boolean deleteById(Long id) {
        Book removed = books.remove(id);
        if (removed != null) {
            log.info("Deleted book: {} (ID: {})", removed.getTitle(), id);
            return true;
        }
        log.warn("Book not found for deletion: ID {}", id);
        return false;
    }

    public long count() {
        return books.size();
    }

    public void deleteAll() {
        books.clear();
        log.info("Deleted all books");
    }
}
