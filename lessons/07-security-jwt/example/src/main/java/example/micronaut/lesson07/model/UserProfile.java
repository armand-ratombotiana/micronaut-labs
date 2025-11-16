package example.micronaut.lesson07.model;

import io.micronaut.core.annotation.Introspected;
import java.util.Set;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * User profile DTO (excludes sensitive information).
 *
 * @author Micronaut Mastery Labs
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Introspected
public class UserProfile {

  private String username;
  private String email;
  private Set<String> roles;
}
