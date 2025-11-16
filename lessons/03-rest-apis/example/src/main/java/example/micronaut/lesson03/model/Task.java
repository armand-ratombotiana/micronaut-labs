package example.micronaut.lesson03.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

/**
 * Task entity representing a todo item.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Task {
    private Long id;
    private String title;
    private String description;
    private Boolean done;
    private Instant createdAt;
    private Instant updatedAt;

    /**
     * Creates a new task from a create request.
     */
    public static Task from(CreateTaskRequest request) {
        Task task = new Task();
        task.setTitle(request.getTitle());
        task.setDescription(request.getDescription());
        task.setDone(false);
        task.setCreatedAt(Instant.now());
        task.setUpdatedAt(Instant.now());
        return task;
    }

    /**
     * Updates this task from an update request.
     */
    public void updateFrom(UpdateTaskRequest request) {
        if (request.getTitle() != null) {
            this.title = request.getTitle();
        }
        if (request.getDescription() != null) {
            this.description = request.getDescription();
        }
        if (request.getDone() != null) {
            this.done = request.getDone();
        }
        this.updatedAt = Instant.now();
    }
}
