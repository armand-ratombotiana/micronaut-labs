package example.micronaut.lesson12.graphql;

import example.micronaut.lesson12.model.Author;
import example.micronaut.lesson12.model.Book;
import example.micronaut.lesson12.model.CreateAuthorInput;
import example.micronaut.lesson12.repository.AuthorRepository;
import example.micronaut.lesson12.repository.BookRepository;
import graphql.schema.DataFetcher;
import jakarta.inject.Inject;
import jakarta.inject.Singleton;
import lombok.extern.slf4j.Slf4j;

import java.util.List;
import java.util.Map;

/**
 * GraphQL Data Fetcher for Author operations.
 */
@Slf4j
@Singleton
public class AuthorDataFetcher {

    private final AuthorRepository authorRepository;
    private final BookRepository bookRepository;

    @Inject
    public AuthorDataFetcher(AuthorRepository authorRepository, BookRepository bookRepository) {
        this.authorRepository = authorRepository;
        this.bookRepository = bookRepository;
    }

    /**
     * Query: Get all authors.
     *
     * GraphQL Query:
     * query {
     *   authors {
     *     id
     *     name
     *     email
     *   }
     * }
     */
    public DataFetcher<List<Author>> authors() {
        return env -> {
            log.info("Fetching all authors");
            return authorRepository.findAll();
        };
    }

    /**
     * Query: Get a single author by ID.
     *
     * GraphQL Query:
     * query {
     *   author(id: 1) {
     *     id
     *     name
     *     books {
     *       title
     *     }
     *   }
     * }
     */
    public DataFetcher<Author> author() {
        return env -> {
            Long id = Long.parseLong(env.getArgument("id"));
            log.info("Fetching author with ID: {}", id);
            return authorRepository.findById(id).orElse(null);
        };
    }

    /**
     * Query: Search authors by name keyword.
     *
     * GraphQL Query:
     * query {
     *   searchAuthors(keyword: "Martin") {
     *     id
     *     name
     *   }
     * }
     */
    public DataFetcher<List<Author>> searchAuthors() {
        return env -> {
            String keyword = env.getArgument("keyword");
            log.info("Searching authors with keyword: {}", keyword);
            return authorRepository.searchByName(keyword);
        };
    }

    /**
     * Mutation: Create a new author.
     *
     * GraphQL Mutation:
     * mutation {
     *   createAuthor(input: {
     *     name: "New Author"
     *     email: "author@example.com"
     *     bio: "A talented writer"
     *     country: "USA"
     *   }) {
     *     id
     *     name
     *   }
     * }
     */
    public DataFetcher<Author> createAuthor() {
        return env -> {
            Map<String, Object> input = env.getArgument("input");
            log.info("Creating new author with input: {}", input);

            CreateAuthorInput createInput = mapToCreateAuthorInput(input);

            Author author = new Author();
            author.setName(createInput.getName());
            author.setEmail(createInput.getEmail());
            author.setBio(createInput.getBio());
            author.setCountry(createInput.getCountry());

            return authorRepository.save(author);
        };
    }

    /**
     * Mutation: Delete an author by ID.
     *
     * GraphQL Mutation:
     * mutation {
     *   deleteAuthor(id: 1)
     * }
     */
    public DataFetcher<Boolean> deleteAuthor() {
        return env -> {
            Long id = Long.parseLong(env.getArgument("id"));
            log.info("Deleting author with ID: {}", id);
            return authorRepository.deleteById(id);
        };
    }

    /**
     * Field Resolver: Resolve the 'books' field of an Author.
     *
     * This is called when a GraphQL query requests the books field:
     * query {
     *   authors {
     *     name
     *     books {
     *       title
     *     }
     *   }
     * }
     */
    public DataFetcher<List<Book>> authorBooks() {
        return env -> {
            Author author = env.getSource();
            Long authorId = author.getId();
            log.debug("Resolving books for author: {} (ID: {})", author.getName(), authorId);
            return bookRepository.findByAuthorId(authorId);
        };
    }

    // Helper method to map input to CreateAuthorInput
    private CreateAuthorInput mapToCreateAuthorInput(Map<String, Object> input) {
        CreateAuthorInput createInput = new CreateAuthorInput();
        createInput.setName((String) input.get("name"));
        createInput.setEmail((String) input.get("email"));
        createInput.setBio((String) input.get("bio"));
        createInput.setCountry((String) input.get("country"));
        return createInput;
    }
}
