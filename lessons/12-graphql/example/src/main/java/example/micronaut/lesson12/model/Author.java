package example.micronaut.lesson12.model;

import io.micronaut.core.annotation.Introspected;
import io.micronaut.core.annotation.NonNull;
import io.micronaut.core.annotation.Nullable;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import java.util.ArrayList;
import java.util.List;

/**
 * Author entity for GraphQL operations.
 *
 * Demonstrates GraphQL relationships - an Author has many Books.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Introspected
public class Author {

    @Nullable
    private Long id;

    @NonNull
    @NotBlank
    private String name;

    @Nullable
    @Email
    private String email;

    @Nullable
    private String bio;

    @Nullable
    private String country;

    @Nullable
    private List<Book> books = new ArrayList<>();

    public Author(Long id, String name, String email, String bio, String country) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.bio = bio;
        this.country = country;
    }
}
