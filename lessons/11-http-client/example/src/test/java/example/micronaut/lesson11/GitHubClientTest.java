package example.micronaut.lesson11;

import example.micronaut.lesson11.client.GitHubClient;
import example.micronaut.lesson11.client.SearchResult;
import example.micronaut.lesson11.model.Repository;
import example.micronaut.lesson11.model.User;
import io.micronaut.test.extensions.junit5.annotation.MicronautTest;
import jakarta.inject.Inject;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.time.Duration;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration tests for GitHubClient.
 *
 * These tests make real HTTP calls to GitHub's public API.
 * They demonstrate:
 * - Declarative client usage
 * - Both blocking and reactive operations
 * - Query parameter handling
 * - JSON deserialization
 * - Reactive stream testing with StepVerifier
 *
 * Note: These tests depend on GitHub API availability and may be
 * rate-limited. For production, consider mocking external services.
 */
@Slf4j
@MicronautTest
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class GitHubClientTest {

    @Inject
    private GitHubClient gitHubClient;

    @Nested
    @DisplayName("User API Tests")
    class UserApiTests {

        @Test
        @DisplayName("Should fetch user with blocking client")
        void testGetUser() {
            // Given
            String username = "micronaut-projects";

            // When
            User user = gitHubClient.getUser(username);

            // Then
            assertThat(user).isNotNull();
            assertThat(user.getLogin()).isEqualTo(username);
            assertThat(user.getId()).isNotNull();
            assertThat(user.getHtmlUrl()).isEqualTo("https://github.com/" + username);
            assertThat(user.getPublicRepos()).isGreaterThan(0);

            log.info("Fetched user: {} (ID: {}, Repos: {})",
                    user.getLogin(), user.getId(), user.getPublicRepos());
        }

        @Test
        @DisplayName("Should fetch user with reactive client")
        void testGetUserReactive() {
            // Given
            String username = "micronaut-projects";

            // When
            Mono<User> userMono = gitHubClient.getUserReactive(username);

            // Then
            StepVerifier.create(userMono)
                    .assertNext(user -> {
                        assertThat(user).isNotNull();
                        assertThat(user.getLogin()).isEqualTo(username);
                        assertThat(user.getId()).isNotNull();
                        assertThat(user.getHtmlUrl()).contains(username);
                        log.info("Reactively fetched user: {}", user.getLogin());
                    })
                    .verifyComplete();
        }

        @Test
        @DisplayName("Should handle different users")
        void testMultipleUsers() {
            // Given
            String[] usernames = {"torvalds", "gvanrossum", "BrendanEich"};

            // When & Then
            for (String username : usernames) {
                User user = gitHubClient.getUser(username);
                assertThat(user).isNotNull();
                assertThat(user.getLogin()).isEqualToIgnoringCase(username);
                assertThat(user.getId()).isNotNull();
                log.info("User {}: {} followers, {} repos",
                        user.getLogin(), user.getFollowers(), user.getPublicRepos());
            }
        }
    }

    @Nested
    @DisplayName("Repository API Tests")
    class RepositoryApiTests {

        @Test
        @DisplayName("Should fetch user repositories with blocking client")
        void testGetUserRepositories() {
            // Given
            String username = "micronaut-projects";

            // When
            List<Repository> repos = gitHubClient.getUserRepositories(username);

            // Then
            assertThat(repos).isNotNull();
            assertThat(repos).isNotEmpty();
            assertThat(repos).hasSizeGreaterThan(5);

            Repository firstRepo = repos.get(0);
            assertThat(firstRepo.getId()).isNotNull();
            assertThat(firstRepo.getName()).isNotBlank();
            assertThat(firstRepo.getFullName()).contains(username);
            assertThat(firstRepo.getHtmlUrl()).startsWith("https://github.com/");

            log.info("Fetched {} repositories for user: {}", repos.size(), username);
            repos.stream().limit(3).forEach(repo ->
                    log.info("  - {} ({} stars)", repo.getName(), repo.getStargazersCount())
            );
        }

        @Test
        @DisplayName("Should stream user repositories reactively")
        void testGetUserRepositoriesReactive() {
            // Given
            String username = "micronaut-projects";

            // When
            Flux<Repository> reposFlux = gitHubClient.getUserRepositoriesReactive(username);

            // Then
            StepVerifier.create(reposFlux)
                    .expectNextMatches(repo -> {
                        assertThat(repo.getId()).isNotNull();
                        assertThat(repo.getName()).isNotBlank();
                        assertThat(repo.getFullName()).contains(username);
                        log.info("Streamed repo: {} ({} stars)",
                                repo.getName(), repo.getStargazersCount());
                        return true;
                    })
                    .expectNextCount(4) // Expect at least 5 more repos
                    .thenConsumeWhile(repo -> repo != null)
                    .verifyComplete();
        }

        @Test
        @DisplayName("Should verify repository properties")
        void testRepositoryProperties() {
            // Given
            String username = "micronaut-projects";

            // When
            List<Repository> repos = gitHubClient.getUserRepositories(username);

            // Then
            assertThat(repos).isNotEmpty();

            // Find micronaut-core repo
            Repository micronautCore = repos.stream()
                    .filter(r -> "micronaut-core".equalsIgnoreCase(r.getName()))
                    .findFirst()
                    .orElse(null);

            if (micronautCore != null) {
                assertThat(micronautCore.getFullName()).isEqualTo("micronaut-projects/micronaut-core");
                assertThat(micronautCore.getLanguage()).isNotBlank();
                assertThat(micronautCore.getStargazersCount()).isGreaterThan(100);
                assertThat(micronautCore.getForksCount()).isGreaterThan(10);
                assertThat(micronautCore.getOwner()).isNotNull();
                assertThat(micronautCore.getOwner().getLogin()).isEqualTo(username);

                log.info("micronaut-core stats: {} stars, {} forks, language: {}",
                        micronautCore.getStargazersCount(),
                        micronautCore.getForksCount(),
                        micronautCore.getLanguage());
            }
        }
    }

    @Nested
    @DisplayName("Search API Tests")
    class SearchApiTests {

        @Test
        @DisplayName("Should search repositories")
        void testSearchRepositories() {
            // Given
            String query = "micronaut";
            String sort = "stars";
            int perPage = 5;

            // When
            SearchResult result = gitHubClient.searchRepositories(query, sort, perPage);

            // Then
            assertThat(result).isNotNull();
            assertThat(result.getTotalCount()).isGreaterThan(0);
            assertThat(result.getItems()).isNotNull();
            assertThat(result.getItems()).hasSizeLessThanOrEqualTo(perPage);

            log.info("Search '{}' found {} total repositories, showing {}",
                    query, result.getTotalCount(), result.getItems().size());

            result.getItems().forEach(repo -> {
                assertThat(repo.getName()).isNotBlank();
                assertThat(repo.getStargazersCount()).isNotNull();
                log.info("  - {}: {} stars", repo.getFullName(), repo.getStargazersCount());
            });
        }

        @Test
        @DisplayName("Should search with different sort options")
        void testSearchWithDifferentSorts() {
            // Given
            String query = "java framework";
            String[] sortOptions = {"stars", "forks", "updated"};

            // When & Then
            for (String sort : sortOptions) {
                SearchResult result = gitHubClient.searchRepositories(query, sort, 3);
                assertThat(result).isNotNull();
                assertThat(result.getItems()).isNotEmpty();
                log.info("Search sorted by '{}': found {} results", sort, result.getItems().size());
            }
        }

        @Test
        @DisplayName("Should handle pagination")
        void testSearchPagination() {
            // Given
            String query = "micronaut";
            int[] pageSizes = {5, 10, 20};

            // When & Then
            for (int perPage : pageSizes) {
                SearchResult result = gitHubClient.searchRepositories(query, "stars", perPage);
                assertThat(result.getItems()).hasSizeLessThanOrEqualTo(perPage);
                log.info("Requested {} items, received {}", perPage, result.getItems().size());
            }
        }
    }

    @Nested
    @DisplayName("Organization API Tests")
    class OrganizationApiTests {

        @Test
        @DisplayName("Should fetch organization members")
        void testGetOrganizationMembers() {
            // Given
            String org = "micronaut-projects";

            // When
            List<User> members = gitHubClient.getOrganizationMembers(org);

            // Then
            assertThat(members).isNotNull();
            assertThat(members).isNotEmpty();

            log.info("Organization '{}' has {} members", org, members.size());

            members.stream().limit(5).forEach(member -> {
                assertThat(member.getLogin()).isNotBlank();
                assertThat(member.getId()).isNotNull();
                assertThat(member.getHtmlUrl()).startsWith("https://github.com/");
                log.info("  - Member: {}", member.getLogin());
            });
        }
    }

    @Nested
    @DisplayName("Reactive Stream Tests")
    class ReactiveStreamTests {

        @Test
        @DisplayName("Should handle reactive timeout")
        void testReactiveTimeout() {
            // Given
            String username = "micronaut-projects";

            // When
            Mono<User> userMono = gitHubClient.getUserReactive(username)
                    .timeout(Duration.ofSeconds(5));

            // Then
            StepVerifier.create(userMono)
                    .expectNextMatches(user -> user.getLogin().equals(username))
                    .verifyComplete();
        }

        @Test
        @DisplayName("Should transform reactive results")
        void testReactiveTransformation() {
            // Given
            String username = "micronaut-projects";

            // When
            Flux<String> repoNames = gitHubClient.getUserRepositoriesReactive(username)
                    .map(Repository::getName)
                    .take(5);

            // Then
            StepVerifier.create(repoNames)
                    .expectNextCount(5)
                    .verifyComplete();
        }

        @Test
        @DisplayName("Should filter reactive results")
        void testReactiveFiltering() {
            // Given
            String username = "micronaut-projects";

            // When
            Flux<Repository> popularRepos = gitHubClient.getUserRepositoriesReactive(username)
                    .filter(repo -> repo.getStargazersCount() != null && repo.getStargazersCount() > 100)
                    .take(3);

            // Then
            StepVerifier.create(popularRepos)
                    .expectNextMatches(repo -> repo.getStargazersCount() > 100)
                    .expectNextMatches(repo -> repo.getStargazersCount() > 100)
                    .expectNextMatches(repo -> repo.getStargazersCount() > 100)
                    .verifyComplete();
        }
    }
}
