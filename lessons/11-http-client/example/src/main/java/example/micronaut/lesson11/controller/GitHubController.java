package example.micronaut.lesson11.controller;

import example.micronaut.lesson11.client.GitHubClient;
import example.micronaut.lesson11.client.SearchResult;
import example.micronaut.lesson11.model.Repository;
import example.micronaut.lesson11.model.User;
import example.micronaut.lesson11.service.HttpClientService;
import io.micronaut.http.MediaType;
import io.micronaut.http.annotation.Controller;
import io.micronaut.http.annotation.Get;
import io.micronaut.http.annotation.QueryValue;
import jakarta.inject.Inject;
import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

/**
 * Controller demonstrating HTTP client usage.
 *
 * This controller acts as a proxy to the GitHub API,
 * showcasing both declarative and low-level HTTP clients.
 *
 * Endpoints:
 * - GET /api/github/users/{username} - Get user (declarative)
 * - GET /api/github/users/{username}/reactive - Get user (reactive)
 * - GET /api/github/users/{username}/repos - Get user repos
 * - GET /api/github/users/{username}/low-level - Get user (low-level)
 * - GET /api/github/search - Search repositories
 * - GET /api/github/orgs/{org}/members - Get org members
 */
@Slf4j
@Controller("/api/github")
public class GitHubController {

    private final GitHubClient gitHubClient;
    private final HttpClientService httpClientService;

    @Inject
    public GitHubController(GitHubClient gitHubClient, HttpClientService httpClientService) {
        this.gitHubClient = gitHubClient;
        this.httpClientService = httpClientService;
    }

    /**
     * Get GitHub user using declarative client (blocking).
     *
     * Example: GET /api/github/users/micronaut-projects
     *
     * @param username the GitHub username
     * @return User object
     */
    @Get("/users/{username}")
    public User getUser(String username) {
        log.info("Fetching user via declarative client: {}", username);
        return gitHubClient.getUser(username);
    }

    /**
     * Get GitHub user using declarative client (reactive).
     *
     * Example: GET /api/github/users/micronaut-projects/reactive
     *
     * @param username the GitHub username
     * @return Mono<User>
     */
    @Get(value = "/users/{username}/reactive", produces = MediaType.APPLICATION_JSON)
    public Mono<User> getUserReactive(String username) {
        log.info("Fetching user reactively via declarative client: {}", username);
        return gitHubClient.getUserReactive(username);
    }

    /**
     * Get user repositories (blocking).
     *
     * Example: GET /api/github/users/micronaut-projects/repos
     *
     * @param username the GitHub username
     * @return List of repositories
     */
    @Get("/users/{username}/repos")
    public List<Repository> getUserRepositories(String username) {
        log.info("Fetching repositories for user: {}", username);
        return gitHubClient.getUserRepositories(username);
    }

    /**
     * Get user repositories (reactive, streaming).
     *
     * Example: GET /api/github/users/micronaut-projects/repos/stream
     *
     * @param username the GitHub username
     * @return Flux<Repository>
     */
    @Get(value = "/users/{username}/repos/stream", produces = MediaType.APPLICATION_JSON_STREAM)
    public Flux<Repository> getUserRepositoriesStream(String username) {
        log.info("Streaming repositories for user: {}", username);
        return gitHubClient.getUserRepositoriesReactive(username);
    }

    /**
     * Get user using low-level HTTP client.
     *
     * Example: GET /api/github/users/micronaut-projects/low-level
     *
     * @param username the GitHub username
     * @return User object
     */
    @Get("/users/{username}/low-level")
    public User getUserLowLevel(String username) {
        log.info("Fetching user via low-level client: {}", username);
        return httpClientService.fetchUser(username);
    }

    /**
     * Get user using low-level HTTP client (reactive).
     *
     * Example: GET /api/github/users/micronaut-projects/low-level/reactive
     *
     * @param username the GitHub username
     * @return Mono<User>
     */
    @Get(value = "/users/{username}/low-level/reactive", produces = MediaType.APPLICATION_JSON)
    public Mono<User> getUserLowLevelReactive(String username) {
        log.info("Fetching user reactively via low-level client: {}", username);
        return httpClientService.fetchUserReactive(username);
    }

    /**
     * Check if user exists.
     *
     * Example: GET /api/github/users/micronaut-projects/exists
     *
     * @param username the GitHub username
     * @return true if user exists
     */
    @Get("/users/{username}/exists")
    public boolean userExists(String username) {
        log.info("Checking if user exists: {}", username);
        return httpClientService.userExists(username);
    }

    /**
     * Search GitHub repositories.
     *
     * Example: GET /api/github/search?q=micronaut&sort=stars&perPage=5
     *
     * @param query search query
     * @param sort sort field (stars, forks, updated)
     * @param perPage results per page
     * @return SearchResult with repositories
     */
    @Get("/search")
    public SearchResult searchRepositories(
            @QueryValue String query,
            @QueryValue(defaultValue = "stars") String sort,
            @QueryValue(defaultValue = "10") int perPage) {
        log.info("Searching repositories: query={}, sort={}, perPage={}", query, sort, perPage);
        return gitHubClient.searchRepositories(query, sort, perPage);
    }

    /**
     * Get organization members.
     *
     * Example: GET /api/github/orgs/micronaut-projects/members
     *
     * @param org organization name
     * @return List of users
     */
    @Get("/orgs/{org}/members")
    public List<User> getOrganizationMembers(String org) {
        log.info("Fetching members for organization: {}", org);
        return gitHubClient.getOrganizationMembers(org);
    }
}
