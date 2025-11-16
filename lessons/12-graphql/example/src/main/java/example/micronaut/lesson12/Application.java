package example.micronaut.lesson12;

import io.micronaut.runtime.Micronaut;

/**
 * Main application class for Lesson 12: GraphQL.
 *
 * This lesson demonstrates how to create and consume GraphQL APIs with Micronaut.
 *
 * GraphQL Features Covered:
 * - Query operations (fetching data)
 * - Mutation operations (modifying data)
 * - GraphQL schema definition
 * - Data fetchers and resolvers
 * - GraphQL subscriptions (real-time updates)
 * - GraphQL testing
 *
 * To run:
 * ./mvnw mn:run
 *
 * GraphQL Playground available at:
 * http://localhost:8080/graphql
 *
 * GraphQL IDE available at:
 * http://localhost:8080/graphiql
 */
public class Application {

    public static void main(String[] args) {
        Micronaut.run(Application.class, args);
    }
}
