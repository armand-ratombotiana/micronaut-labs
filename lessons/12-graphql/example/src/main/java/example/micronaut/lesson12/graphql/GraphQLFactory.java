package example.micronaut.lesson12.graphql;

import graphql.GraphQL;
import graphql.scalars.ExtendedScalars;
import graphql.schema.GraphQLSchema;
import graphql.schema.idl.RuntimeWiring;
import graphql.schema.idl.SchemaGenerator;
import graphql.schema.idl.SchemaParser;
import graphql.schema.idl.TypeDefinitionRegistry;
import io.micronaut.context.annotation.Bean;
import io.micronaut.context.annotation.Factory;
import io.micronaut.core.io.ResourceResolver;
import jakarta.inject.Inject;
import jakarta.inject.Singleton;
import lombok.extern.slf4j.Slf4j;

import java.io.BufferedReader;
import java.io.InputStreamReader;

/**
 * Factory class that creates and configures the GraphQL engine.
 *
 * This class:
 * 1. Loads the GraphQL schema from schema.graphqls
 * 2. Wires data fetchers to schema fields
 * 3. Creates the GraphQL execution engine
 *
 * The GraphQL object is the entry point for executing queries and mutations.
 */
@Slf4j
@Factory
public class GraphQLFactory {

    private final BookDataFetcher bookDataFetcher;
    private final AuthorDataFetcher authorDataFetcher;

    @Inject
    public GraphQLFactory(BookDataFetcher bookDataFetcher, AuthorDataFetcher authorDataFetcher) {
        this.bookDataFetcher = bookDataFetcher;
        this.authorDataFetcher = authorDataFetcher;
    }

    @Bean
    @Singleton
    public GraphQL graphQL(ResourceResolver resourceResolver) {
        log.info("Initializing GraphQL engine");

        // Step 1: Load schema from classpath
        TypeDefinitionRegistry typeRegistry = loadSchema(resourceResolver);

        // Step 2: Wire data fetchers to schema fields
        RuntimeWiring runtimeWiring = buildRuntimeWiring();

        // Step 3: Create GraphQL schema
        GraphQLSchema graphQLSchema = new SchemaGenerator()
                .makeExecutableSchema(typeRegistry, runtimeWiring);

        // Step 4: Create GraphQL execution engine
        GraphQL graphQL = GraphQL.newGraphQL(graphQLSchema).build();

        log.info("GraphQL engine initialized successfully");
        return graphQL;
    }

    /**
     * Load GraphQL schema from schema.graphqls file.
     */
    private TypeDefinitionRegistry loadSchema(ResourceResolver resourceResolver) {
        try {
            SchemaParser schemaParser = new SchemaParser();

            // Load schema.graphqls from classpath
            var resource = resourceResolver.getResourceAsStream("classpath:schema.graphqls")
                    .orElseThrow(() -> new RuntimeException("Schema file not found: schema.graphqls"));

            BufferedReader reader = new BufferedReader(new InputStreamReader(resource));
            TypeDefinitionRegistry registry = schemaParser.parse(reader);

            log.info("Loaded GraphQL schema from schema.graphqls");
            return registry;

        } catch (Exception e) {
            log.error("Failed to load GraphQL schema", e);
            throw new RuntimeException("Failed to load GraphQL schema", e);
        }
    }

    /**
     * Wire data fetchers to GraphQL schema fields.
     *
     * This method connects each field in the schema to a Java method
     * that knows how to fetch the data for that field.
     */
    private RuntimeWiring buildRuntimeWiring() {
        return RuntimeWiring.newRuntimeWiring()
                // Register custom scalars
                .scalar(ExtendedScalars.GraphQLBigDecimal)

                // Wire Query type
                .type("Query", typeWiring -> typeWiring
                        .dataFetcher("books", bookDataFetcher.books())
                        .dataFetcher("book", bookDataFetcher.book())
                        .dataFetcher("searchBooks", bookDataFetcher.searchBooks())
                        .dataFetcher("booksByGenre", bookDataFetcher.booksByGenre())
                        .dataFetcher("authors", authorDataFetcher.authors())
                        .dataFetcher("author", authorDataFetcher.author())
                        .dataFetcher("searchAuthors", authorDataFetcher.searchAuthors())
                )

                // Wire Mutation type
                .type("Mutation", typeWiring -> typeWiring
                        .dataFetcher("createBook", bookDataFetcher.createBook())
                        .dataFetcher("deleteBook", bookDataFetcher.deleteBook())
                        .dataFetcher("createAuthor", authorDataFetcher.createAuthor())
                        .dataFetcher("deleteAuthor", authorDataFetcher.deleteAuthor())
                )

                // Wire field resolvers
                .type("Book", typeWiring -> typeWiring
                        .dataFetcher("author", bookDataFetcher.bookAuthor())
                )
                .type("Author", typeWiring -> typeWiring
                        .dataFetcher("books", authorDataFetcher.authorBooks())
                )

                .build();
    }
}
