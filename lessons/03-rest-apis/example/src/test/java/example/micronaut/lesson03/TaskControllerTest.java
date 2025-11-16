package example.micronaut.lesson03;

import example.micronaut.lesson03.model.CreateTaskRequest;
import example.micronaut.lesson03.model.Task;
import example.micronaut.lesson03.model.UpdateTaskRequest;
import io.micronaut.http.HttpRequest;
import io.micronaut.http.HttpResponse;
import io.micronaut.http.HttpStatus;
import io.micronaut.http.client.HttpClient;
import io.micronaut.http.client.annotation.Client;
import io.micronaut.http.client.exceptions.HttpClientResponseException;
import io.micronaut.test.extensions.junit5.annotation.MicronautTest;
import jakarta.inject.Inject;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Integration tests for TaskController.
 */
@MicronautTest
class TaskControllerTest {

    @Inject
    @Client("/")
    HttpClient client;

    @Test
    void testCreateTask() {
        // Given
        CreateTaskRequest request = new CreateTaskRequest(
            "Learn Micronaut",
            "Complete lesson 03"
        );

        // When
        HttpResponse<Task> response = client.toBlocking()
            .exchange(HttpRequest.POST("/api/tasks", request), Task.class);

        // Then
        assertThat(response.getStatus()).isEqualTo(HttpStatus.CREATED);
        assertThat(response.header("Location")).contains("/api/tasks/");

        Task task = response.body();
        assertThat(task).isNotNull();
        assertThat(task.getId()).isNotNull();
        assertThat(task.getTitle()).isEqualTo("Learn Micronaut");
        assertThat(task.getDescription()).isEqualTo("Complete lesson 03");
        assertThat(task.getDone()).isFalse();
        assertThat(task.getCreatedAt()).isNotNull();
        assertThat(task.getUpdatedAt()).isNotNull();
    }

    @Test
    void testCreateTaskWithValidationError() {
        // Given - title too short
        CreateTaskRequest request = new CreateTaskRequest("AB", null);

        // When & Then
        assertThatThrownBy(() ->
            client.toBlocking().exchange(HttpRequest.POST("/api/tasks", request), Task.class)
        ).isInstanceOf(HttpClientResponseException.class)
         .satisfies(e -> {
             HttpClientResponseException ex = (HttpClientResponseException) e;
             assertThat(ex.getStatus()).isEqualTo(HttpStatus.BAD_REQUEST);
         });
    }

    @Test
    void testGetTask() {
        // Given - create a task first
        CreateTaskRequest createRequest = new CreateTaskRequest("Test Task", "Description");
        HttpResponse<Task> createResponse = client.toBlocking()
            .exchange(HttpRequest.POST("/api/tasks", createRequest), Task.class);
        Long taskId = createResponse.body().getId();

        // When
        Task task = client.toBlocking()
            .retrieve(HttpRequest.GET("/api/tasks/" + taskId), Task.class);

        // Then
        assertThat(task).isNotNull();
        assertThat(task.getId()).isEqualTo(taskId);
        assertThat(task.getTitle()).isEqualTo("Test Task");
    }

    @Test
    void testGetTaskNotFound() {
        // When & Then
        assertThatThrownBy(() ->
            client.toBlocking().retrieve(HttpRequest.GET("/api/tasks/999"), Task.class)
        ).isInstanceOf(HttpClientResponseException.class)
         .satisfies(e -> {
             HttpClientResponseException ex = (HttpClientResponseException) e;
             assertThat(ex.getStatus()).isEqualTo(HttpStatus.NOT_FOUND);
         });
    }

    @Test
    void testListTasks() {
        // Given - create some tasks
        client.toBlocking().exchange(
            HttpRequest.POST("/api/tasks", new CreateTaskRequest("Task 1", null)),
            Task.class
        );
        client.toBlocking().exchange(
            HttpRequest.POST("/api/tasks", new CreateTaskRequest("Task 2", null)),
            Task.class
        );

        // When
        List<Task> tasks = client.toBlocking()
            .retrieve(HttpRequest.GET("/api/tasks"), io.micronaut.core.type.Argument.listOf(Task.class));

        // Then
        assertThat(tasks).hasSizeGreaterThanOrEqualTo(2);
    }

    @Test
    void testUpdateTask() {
        // Given - create a task
        CreateTaskRequest createRequest = new CreateTaskRequest("Original Title", "Original Description");
        HttpResponse<Task> createResponse = client.toBlocking()
            .exchange(HttpRequest.POST("/api/tasks", createRequest), Task.class);
        Long taskId = createResponse.body().getId();

        // When - update the task
        UpdateTaskRequest updateRequest = new UpdateTaskRequest("Updated Title", null, true);
        Task updatedTask = client.toBlocking()
            .retrieve(HttpRequest.PUT("/api/tasks/" + taskId, updateRequest), Task.class);

        // Then
        assertThat(updatedTask.getId()).isEqualTo(taskId);
        assertThat(updatedTask.getTitle()).isEqualTo("Updated Title");
        assertThat(updatedTask.getDescription()).isEqualTo("Original Description"); // Not updated
        assertThat(updatedTask.getDone()).isTrue();
    }

    @Test
    void testUpdateTaskNotFound() {
        // Given
        UpdateTaskRequest updateRequest = new UpdateTaskRequest("Updated", null, true);

        // When & Then
        assertThatThrownBy(() ->
            client.toBlocking().retrieve(HttpRequest.PUT("/api/tasks/999", updateRequest), Task.class)
        ).isInstanceOf(HttpClientResponseException.class)
         .satisfies(e -> {
             HttpClientResponseException ex = (HttpClientResponseException) e;
             assertThat(ex.getStatus()).isEqualTo(HttpStatus.NOT_FOUND);
         });
    }

    @Test
    void testDeleteTask() {
        // Given - create a task
        CreateTaskRequest createRequest = new CreateTaskRequest("To Delete", null);
        HttpResponse<Task> createResponse = client.toBlocking()
            .exchange(HttpRequest.POST("/api/tasks", createRequest), Task.class);
        Long taskId = createResponse.body().getId();

        // When
        HttpResponse<Void> deleteResponse = client.toBlocking()
            .exchange(HttpRequest.DELETE("/api/tasks/" + taskId), Void.class);

        // Then
        assertThat(deleteResponse.getStatus()).isEqualTo(HttpStatus.NO_CONTENT);

        // Verify task is gone
        assertThatThrownBy(() ->
            client.toBlocking().retrieve(HttpRequest.GET("/api/tasks/" + taskId), Task.class)
        ).isInstanceOf(HttpClientResponseException.class);
    }

    @Test
    void testDeleteTaskNotFound() {
        // When & Then
        assertThatThrownBy(() ->
            client.toBlocking().exchange(HttpRequest.DELETE("/api/tasks/999"), Void.class)
        ).isInstanceOf(HttpClientResponseException.class)
         .satisfies(e -> {
             HttpClientResponseException ex = (HttpClientResponseException) e;
             assertThat(ex.getStatus()).isEqualTo(HttpStatus.NOT_FOUND);
         });
    }

    @Test
    void testCountTasks() {
        // When
        Long count = client.toBlocking()
            .retrieve(HttpRequest.GET("/api/tasks/count"), Long.class);

        // Then
        assertThat(count).isNotNull();
        assertThat(count).isGreaterThanOrEqualTo(0);
    }
}
