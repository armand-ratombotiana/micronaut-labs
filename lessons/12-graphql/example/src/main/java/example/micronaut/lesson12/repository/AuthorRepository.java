package example.micronaut.lesson12.repository;

import example.micronaut.lesson12.model.Author;
import jakarta.inject.Singleton;
import lombok.extern.slf4j.Slf4j;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

/**
 * In-memory repository for Author entities.
 */
@Slf4j
@Singleton
public class AuthorRepository {

    private final Map<Long, Author> authors = new ConcurrentHashMap<>();
    private final AtomicLong idGenerator = new AtomicLong(1);

    public AuthorRepository() {
        // Initialize with sample data
        initSampleData();
    }

    private void initSampleData() {
        save(new Author(null, "Andrew Hunt", "andrew@pragprog.com",
                "Co-author of The Pragmatic Programmer", "USA"));
        save(new Author(null, "Robert C. Martin", "uncle.bob@cleancoder.com",
                "Author of Clean Code and Clean Architecture", "USA"));
        save(new Author(null, "Gang of Four", "gof@designpatterns.com",
                "Authors of Design Patterns", "USA"));
        save(new Author(null, "Joshua Bloch", "josh@effective.java",
                "Author of Effective Java", "USA"));

        log.info("Initialized AuthorRepository with {} sample authors", authors.size());
    }

    public Author save(Author author) {
        if (author.getId() == null) {
            author.setId(idGenerator.getAndIncrement());
            log.info("Creating new author: {} (ID: {})", author.getName(), author.getId());
        } else {
            log.info("Updating author: {} (ID: {})", author.getName(), author.getId());
        }
        authors.put(author.getId(), author);
        return author;
    }

    public Optional<Author> findById(Long id) {
        return Optional.ofNullable(authors.get(id));
    }

    public List<Author> findAll() {
        return new ArrayList<>(authors.values());
    }

    public List<Author> findByCountry(String country) {
        return authors.values().stream()
                .filter(author -> country.equalsIgnoreCase(author.getCountry()))
                .collect(Collectors.toList());
    }

    public List<Author> searchByName(String keyword) {
        return authors.values().stream()
                .filter(author -> author.getName().toLowerCase().contains(keyword.toLowerCase()))
                .collect(Collectors.toList());
    }

    public boolean deleteById(Long id) {
        Author removed = authors.remove(id);
        if (removed != null) {
            log.info("Deleted author: {} (ID: {})", removed.getName(), id);
            return true;
        }
        log.warn("Author not found for deletion: ID {}", id);
        return false;
    }

    public long count() {
        return authors.size();
    }

    public void deleteAll() {
        authors.clear();
        log.info("Deleted all authors");
    }
}
