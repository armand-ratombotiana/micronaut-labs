package example.micronaut.lesson03.controller;

import example.micronaut.lesson03.exception.TaskNotFoundException;
import example.micronaut.lesson03.model.CreateTaskRequest;
import example.micronaut.lesson03.model.Task;
import example.micronaut.lesson03.model.UpdateTaskRequest;
import example.micronaut.lesson03.repository.TaskRepository;
import io.micronaut.http.HttpResponse;
import io.micronaut.http.annotation.*;
import lombok.extern.slf4j.Slf4j;

import jakarta.validation.Valid;
import java.util.List;

/**
 * REST controller for Task CRUD operations.
 *
 * Demonstrates:
 * - Full CRUD implementation
 * - Proper HTTP status codes
 * - Request validation
 * - Error handling
 */
@Slf4j
@Controller("/api/tasks")
public class TaskController {

    private final TaskRepository taskRepository;

    public TaskController(TaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }

    /**
     * GET /api/tasks - List all tasks
     */
    @Get
    public List<Task> listTasks() {
        log.info("Listing all tasks");
        return taskRepository.findAll();
    }

    /**
     * GET /api/tasks/{id} - Get task by ID
     */
    @Get("/{id}")
    public Task getTask(@PathVariable Long id) {
        log.info("Getting task with id: {}", id);
        return taskRepository.findById(id)
            .orElseThrow(() -> new TaskNotFoundException(id));
    }

    /**
     * POST /api/tasks - Create new task
     */
    @Post
    public HttpResponse<Task> createTask(@Valid @Body CreateTaskRequest request) {
        log.info("Creating task: {}", request.getTitle());

        Task task = Task.from(request);
        Task saved = taskRepository.save(task);

        log.info("Task created with id: {}", saved.getId());

        return HttpResponse.created(saved)
            .header("Location", "/api/tasks/" + saved.getId());
    }

    /**
     * PUT /api/tasks/{id} - Update existing task
     */
    @Put("/{id}")
    public Task updateTask(@PathVariable Long id, @Valid @Body UpdateTaskRequest request) {
        log.info("Updating task with id: {}", id);

        Task task = taskRepository.findById(id)
            .orElseThrow(() -> new TaskNotFoundException(id));

        task.updateFrom(request);
        taskRepository.save(task);

        log.info("Task updated: {}", id);

        return task;
    }

    /**
     * DELETE /api/tasks/{id} - Delete task
     */
    @Delete("/{id}")
    public HttpResponse<Void> deleteTask(@PathVariable Long id) {
        log.info("Deleting task with id: {}", id);

        boolean deleted = taskRepository.deleteById(id);
        if (!deleted) {
            throw new TaskNotFoundException(id);
        }

        log.info("Task deleted: {}", id);

        return HttpResponse.noContent();
    }

    /**
     * GET /api/tasks/count - Count all tasks
     */
    @Get("/count")
    public long countTasks() {
        long count = taskRepository.count();
        log.info("Task count: {}", count);
        return count;
    }
}
