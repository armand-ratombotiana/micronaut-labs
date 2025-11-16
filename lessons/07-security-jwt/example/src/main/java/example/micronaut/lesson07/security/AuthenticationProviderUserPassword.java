package example.micronaut.lesson07.security;

import example.micronaut.lesson07.model.User;
import io.micronaut.core.annotation.Nullable;
import io.micronaut.http.HttpRequest;
import io.micronaut.security.authentication.*;
import jakarta.inject.Singleton;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.reactivestreams.Publisher;
import reactor.core.publisher.Mono;

/**
 * Custom authentication provider for username/password authentication.
 *
 * @author Micronaut Mastery Labs
 */
@Slf4j
@Singleton
@RequiredArgsConstructor
public class AuthenticationProviderUserPassword<T> implements AuthenticationProvider<T> {

  private final InMemoryUserStore userStore;

  @Override
  public Publisher<AuthenticationResponse> authenticate(
      @Nullable T requestContext, AuthenticationRequest<?, ?> authRequest) {

    String username = authRequest.getIdentity().toString();
    String password = authRequest.getSecret().toString();

    log.debug("Authentication attempt for user: {}", username);

    return Mono.create(
        emitter -> {
          if (userStore.validateCredentials(username, password)) {
            User user =
                userStore
                    .findByUsername(username)
                    .orElseThrow(() -> new RuntimeException("User not found"));

            log.info("User authenticated successfully: {}", username);
            emitter.success(
                AuthenticationResponse.success(username, user.getRoles()));
          } else {
            log.warn("Authentication failed for user: {}", username);
            emitter.error(AuthenticationResponse.exception());
          }
        });
  }
}
