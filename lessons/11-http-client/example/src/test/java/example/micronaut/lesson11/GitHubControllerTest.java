package example.micronaut.lesson11;

import example.micronaut.lesson11.client.SearchResult;
import example.micronaut.lesson11.model.Repository;
import example.micronaut.lesson11.model.User;
import io.micronaut.http.HttpRequest;
import io.micronaut.http.HttpStatus;
import io.micronaut.http.client.HttpClient;
import io.micronaut.http.client.annotation.Client;
import io.micronaut.test.extensions.junit5.annotation.MicronautTest;
import jakarta.inject.Inject;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.*;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration tests for GitHubController.
 *
 * These tests verify the controller endpoints work correctly
 * by making HTTP calls to the running application, which in turn
 * calls the GitHub API.
 *
 * Tests cover:
 * - Blocking endpoints
 * - Reactive endpoints
 * - Query parameter handling
 * - Both declarative and low-level client usage
 */
@Slf4j
@MicronautTest
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class GitHubControllerTest {

    @Inject
    @Client("/")
    private HttpClient client;

    @Nested
    @DisplayName("User Endpoint Tests")
    class UserEndpointTests {

        @Test
        @DisplayName("Should get user via blocking endpoint")
        void testGetUser() {
            // Given
            String username = "micronaut-projects";
            HttpRequest<?> request = HttpRequest.GET("/api/github/users/" + username);

            // When
            User user = client.toBlocking().retrieve(request, User.class);

            // Then
            assertThat(user).isNotNull();
            assertThat(user.getLogin()).isEqualTo(username);
            assertThat(user.getId()).isNotNull();
            log.info("Retrieved user via controller: {}", user.getLogin());
        }

        @Test
        @DisplayName("Should get user via reactive endpoint")
        void testGetUserReactive() {
            // Given
            String username = "micronaut-projects";
            HttpRequest<?> request = HttpRequest.GET("/api/github/users/" + username + "/reactive");

            // When
            User user = client.toBlocking().retrieve(request, User.class);

            // Then
            assertThat(user).isNotNull();
            assertThat(user.getLogin()).isEqualTo(username);
            assertThat(user.getPublicRepos()).isGreaterThan(0);
            log.info("Retrieved user reactively: {} ({} repos)",
                    user.getLogin(), user.getPublicRepos());
        }

        @Test
        @DisplayName("Should get user via low-level client endpoint")
        void testGetUserLowLevel() {
            // Given
            String username = "micronaut-projects";
            HttpRequest<?> request = HttpRequest.GET("/api/github/users/" + username + "/low-level");

            // When
            User user = client.toBlocking().retrieve(request, User.class);

            // Then
            assertThat(user).isNotNull();
            assertThat(user.getLogin()).isEqualTo(username);
            log.info("Retrieved user via low-level client: {}", user.getLogin());
        }

        @Test
        @DisplayName("Should check if user exists")
        void testUserExists() {
            // Given
            String username = "micronaut-projects";
            HttpRequest<?> request = HttpRequest.GET("/api/github/users/" + username + "/exists");

            // When
            Boolean exists = client.toBlocking().retrieve(request, Boolean.class);

            // Then
            assertThat(exists).isTrue();
            log.info("User {} exists: {}", username, exists);
        }

        @Test
        @DisplayName("Should return false for non-existent user")
        void testUserNotExists() {
            // Given
            String username = "this-user-definitely-does-not-exist-12345";
            HttpRequest<?> request = HttpRequest.GET("/api/github/users/" + username + "/exists");

            // When
            Boolean exists = client.toBlocking().retrieve(request, Boolean.class);

            // Then
            assertThat(exists).isFalse();
            log.info("User {} exists: {}", username, exists);
        }
    }

    @Nested
    @DisplayName("Repository Endpoint Tests")
    class RepositoryEndpointTests {

        @Test
        @DisplayName("Should get user repositories")
        void testGetUserRepositories() {
            // Given
            String username = "micronaut-projects";
            HttpRequest<?> request = HttpRequest.GET("/api/github/users/" + username + "/repos");

            // When
            Repository[] repos = client.toBlocking().retrieve(request, Repository[].class);

            // Then
            assertThat(repos).isNotNull();
            assertThat(repos).isNotEmpty();
            assertThat(repos.length).isGreaterThan(5);

            Repository firstRepo = repos[0];
            assertThat(firstRepo.getName()).isNotBlank();
            assertThat(firstRepo.getFullName()).contains(username);

            log.info("Retrieved {} repositories for user {}", repos.length, username);
        }

        @Test
        @DisplayName("Should stream user repositories")
        void testGetUserRepositoriesStream() {
            // Given
            String username = "micronaut-projects";
            HttpRequest<?> request = HttpRequest.GET("/api/github/users/" + username + "/repos/stream");

            // When
            Repository[] repos = client.toBlocking().retrieve(request, Repository[].class);

            // Then
            assertThat(repos).isNotNull();
            assertThat(repos).isNotEmpty();
            log.info("Streamed {} repositories for user {}", repos.length, username);
        }
    }

    @Nested
    @DisplayName("Search Endpoint Tests")
    class SearchEndpointTests {

        @Test
        @DisplayName("Should search repositories with default parameters")
        void testSearchRepositoriesDefault() {
            // Given
            HttpRequest<?> request = HttpRequest.GET("/api/github/search?q=micronaut");

            // When
            SearchResult result = client.toBlocking().retrieve(request, SearchResult.class);

            // Then
            assertThat(result).isNotNull();
            assertThat(result.getTotalCount()).isGreaterThan(0);
            assertThat(result.getItems()).isNotNull();
            assertThat(result.getItems().size()).isLessThanOrEqualTo(10); // Default perPage

            log.info("Search found {} total results, showing {}",
                    result.getTotalCount(), result.getItems().size());
        }

        @Test
        @DisplayName("Should search repositories with custom parameters")
        void testSearchRepositoriesCustom() {
            // Given
            HttpRequest<?> request = HttpRequest.GET(
                    "/api/github/search?q=java+framework&sort=stars&perPage=5");

            // When
            SearchResult result = client.toBlocking().retrieve(request, SearchResult.class);

            // Then
            assertThat(result).isNotNull();
            assertThat(result.getItems()).isNotNull();
            assertThat(result.getItems().size()).isLessThanOrEqualTo(5);

            log.info("Custom search found {} results", result.getItems().size());
        }

        @Test
        @DisplayName("Should verify search results are sorted")
        void testSearchResultsSorted() {
            // Given
            HttpRequest<?> request = HttpRequest.GET(
                    "/api/github/search?q=micronaut&sort=stars&perPage=10");

            // When
            SearchResult result = client.toBlocking().retrieve(request, SearchResult.class);

            // Then
            assertThat(result.getItems()).isNotEmpty();

            List<Repository> items = result.getItems();
            for (int i = 0; i < items.size() - 1; i++) {
                Integer currentStars = items.get(i).getStargazersCount();
                Integer nextStars = items.get(i + 1).getStargazersCount();

                if (currentStars != null && nextStars != null) {
                    assertThat(currentStars).isGreaterThanOrEqualTo(nextStars);
                }
            }

            log.info("Verified search results are sorted by stars");
        }
    }

    @Nested
    @DisplayName("Organization Endpoint Tests")
    class OrganizationEndpointTests {

        @Test
        @DisplayName("Should get organization members")
        void testGetOrganizationMembers() {
            // Given
            String org = "micronaut-projects";
            HttpRequest<?> request = HttpRequest.GET("/api/github/orgs/" + org + "/members");

            // When
            User[] members = client.toBlocking().retrieve(request, User[].class);

            // Then
            assertThat(members).isNotNull();
            assertThat(members).isNotEmpty();

            User firstMember = members[0];
            assertThat(firstMember.getLogin()).isNotBlank();
            assertThat(firstMember.getId()).isNotNull();

            log.info("Retrieved {} members for organization {}", members.length, org);
        }
    }

    @Nested
    @DisplayName("HTTP Status Tests")
    class HttpStatusTests {

        @Test
        @DisplayName("Should return 200 OK for valid requests")
        void testSuccessfulRequest() {
            // Given
            String username = "micronaut-projects";
            HttpRequest<?> request = HttpRequest.GET("/api/github/users/" + username);

            // When
            var response = client.toBlocking().exchange(request, User.class);

            // Then
            assertThat(response.getStatus()).isEqualTo(HttpStatus.OK);
            assertThat(response.body()).isNotNull();
            log.info("Request returned status: {}", response.getStatus());
        }
    }
}
