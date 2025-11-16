package example.micronaut.lesson11.client;

import example.micronaut.lesson11.model.Repository;
import example.micronaut.lesson11.model.User;
import io.micronaut.http.annotation.Get;
import io.micronaut.http.annotation.Header;
import io.micronaut.http.annotation.QueryValue;
import io.micronaut.http.client.annotation.Client;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

/**
 * Declarative HTTP client for the GitHub API.
 *
 * Key Features:
 * - @Client annotation with base URL
 * - Compile-time client generation (no reflection)
 * - Automatic JSON serialization/deserialization
 * - Support for both blocking and reactive operations
 * - Custom headers for API versioning
 *
 * Micronaut generates the implementation at compile time,
 * making HTTP calls type-safe and performant.
 */
@Client("https://api.github.com")
@Header(name = "User-Agent", value = "Micronaut-HTTP-Client")
@Header(name = "Accept", value = "application/vnd.github.v3+json")
public interface GitHubClient {

    /**
     * Get a GitHub user by username (blocking).
     *
     * @param username the GitHub username
     * @return the User object
     */
    @Get("/users/{username}")
    User getUser(String username);

    /**
     * Get a GitHub user by username (reactive).
     *
     * @param username the GitHub username
     * @return a Mono emitting the User
     */
    @Get("/users/{username}")
    Mono<User> getUserReactive(String username);

    /**
     * Get repositories for a user (blocking).
     *
     * @param username the GitHub username
     * @return list of repositories
     */
    @Get("/users/{username}/repos")
    List<Repository> getUserRepositories(String username);

    /**
     * Get repositories for a user (reactive).
     *
     * @param username the GitHub username
     * @return a Flux emitting repositories
     */
    @Get("/users/{username}/repos")
    Flux<Repository> getUserRepositoriesReactive(String username);

    /**
     * Search for repositories (blocking).
     *
     * @param query the search query
     * @param sort sort field (stars, forks, updated)
     * @param perPage number of results per page
     * @return SearchResult containing repositories
     */
    @Get("/search/repositories?q={query}&sort={sort}&per_page={perPage}")
    SearchResult searchRepositories(
            String query,
            @QueryValue(defaultValue = "stars") String sort,
            @QueryValue(defaultValue = "10") int perPage
    );

    /**
     * Get organization members (blocking).
     *
     * @param org the organization name
     * @return list of users
     */
    @Get("/orgs/{org}/members")
    List<User> getOrganizationMembers(String org);
}
