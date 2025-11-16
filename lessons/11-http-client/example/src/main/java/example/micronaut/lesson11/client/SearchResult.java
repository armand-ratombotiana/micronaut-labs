package example.micronaut.lesson11.client;

import com.fasterxml.jackson.annotation.JsonProperty;
import example.micronaut.lesson11.model.Repository;
import io.micronaut.core.annotation.Introspected;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Model representing GitHub API search results.
 *
 * GitHub's search API returns a wrapper object containing
 * metadata and the actual results array.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Introspected
public class SearchResult {

    @JsonProperty("total_count")
    private Integer totalCount;

    @JsonProperty("incomplete_results")
    private Boolean incompleteResults;

    private List<Repository> items;
}
