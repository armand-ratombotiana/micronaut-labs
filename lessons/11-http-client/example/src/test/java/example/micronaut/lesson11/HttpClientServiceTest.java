package example.micronaut.lesson11;

import example.micronaut.lesson11.model.User;
import example.micronaut.lesson11.service.HttpClientService;
import io.micronaut.test.extensions.junit5.annotation.MicronautTest;
import jakarta.inject.Inject;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.*;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests for HttpClientService demonstrating low-level HTTP client usage.
 */
@Slf4j
@MicronautTest
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class HttpClientServiceTest {

    @Inject
    private HttpClientService httpClientService;

    @Nested
    @DisplayName("Blocking Operations")
    class BlockingOperations {

        @Test
        @DisplayName("Should fetch user with low-level client")
        void testFetchUser() {
            // Given
            String username = "micronaut-projects";

            // When
            User user = httpClientService.fetchUser(username);

            // Then
            assertThat(user).isNotNull();
            assertThat(user.getLogin()).isEqualTo(username);
            assertThat(user.getId()).isNotNull();
            assertThat(user.getHtmlUrl()).isEqualTo("https://github.com/" + username);

            log.info("Fetched user with low-level client: {} (ID: {})",
                    user.getLogin(), user.getId());
        }

        @Test
        @DisplayName("Should check if user exists")
        void testUserExists() {
            // Given
            String existingUser = "micronaut-projects";
            String nonExistentUser = "this-user-does-not-exist-xyz-123";

            // When
            boolean exists = httpClientService.userExists(existingUser);
            boolean notExists = httpClientService.userExists(nonExistentUser);

            // Then
            assertThat(exists).isTrue();
            assertThat(notExists).isFalse();

            log.info("User '{}' exists: {}", existingUser, exists);
            log.info("User '{}' exists: {}", nonExistentUser, notExists);
        }

        @Test
        @DisplayName("Should fetch user with custom timeout")
        void testFetchUserWithTimeout() {
            // Given
            String username = "micronaut-projects";
            int timeoutSeconds = 10;

            // When
            User user = httpClientService.fetchUserWithTimeout(username, timeoutSeconds);

            // Then
            assertThat(user).isNotNull();
            assertThat(user.getLogin()).isEqualTo(username);

            log.info("Fetched user with {}s timeout: {}", timeoutSeconds, user.getLogin());
        }
    }

    @Nested
    @DisplayName("Reactive Operations")
    class ReactiveOperations {

        @Test
        @DisplayName("Should fetch user reactively with low-level client")
        void testFetchUserReactive() {
            // Given
            String username = "micronaut-projects";

            // When
            Mono<User> userMono = httpClientService.fetchUserReactive(username);

            // Then
            StepVerifier.create(userMono)
                    .assertNext(user -> {
                        assertThat(user).isNotNull();
                        assertThat(user.getLogin()).isEqualTo(username);
                        assertThat(user.getId()).isNotNull();
                        assertThat(user.getPublicRepos()).isGreaterThan(0);
                        log.info("Reactively fetched user: {} ({} repos)",
                                user.getLogin(), user.getPublicRepos());
                    })
                    .verifyComplete();
        }

        @Test
        @DisplayName("Should handle reactive transformations")
        void testReactiveTransformations() {
            // Given
            String username = "micronaut-projects";

            // When
            Mono<String> loginMono = httpClientService.fetchUserReactive(username)
                    .map(User::getLogin)
                    .map(String::toUpperCase);

            // Then
            StepVerifier.create(loginMono)
                    .expectNext(username.toUpperCase())
                    .verifyComplete();
        }

        @Test
        @DisplayName("Should handle reactive error scenarios")
        void testReactiveErrorHandling() {
            // Given
            String nonExistentUser = "this-user-does-not-exist-xyz-123";

            // When
            Mono<User> userMono = httpClientService.fetchUserReactive(nonExistentUser)
                    .onErrorResume(e -> {
                        log.warn("Error fetching user: {}", e.getMessage());
                        return Mono.empty();
                    });

            // Then
            StepVerifier.create(userMono)
                    .verifyComplete(); // Should complete empty due to error handling
        }
    }

    @Nested
    @DisplayName("Multiple Users")
    class MultipleUsers {

        @Test
        @DisplayName("Should fetch multiple users sequentially")
        void testMultipleUsersSequential() {
            // Given
            String[] usernames = {"torvalds", "gvanrossum", "BrendanEich"};

            // When & Then
            for (String username : usernames) {
                User user = httpClientService.fetchUser(username);
                assertThat(user).isNotNull();
                assertThat(user.getLogin()).isEqualToIgnoringCase(username);
                log.info("Fetched user: {} ({} followers)",
                        user.getLogin(), user.getFollowers());
            }
        }
    }
}
