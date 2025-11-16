package example.micronaut.lesson11.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.micronaut.core.annotation.Introspected;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Model representing a GitHub user.
 *
 * This class demonstrates JSON deserialization with Micronaut's
 * declarative HTTP client. The @JsonProperty annotations map
 * JSON fields to Java properties.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Introspected
public class User {

    private Long id;

    private String login;

    private String name;

    @JsonProperty("avatar_url")
    private String avatarUrl;

    @JsonProperty("html_url")
    private String htmlUrl;

    private String bio;

    private String location;

    private String email;

    @JsonProperty("public_repos")
    private Integer publicRepos;

    private Integer followers;

    private Integer following;

    @JsonProperty("created_at")
    private String createdAt;
}
