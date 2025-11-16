package example.micronaut.lesson03.repository;

import example.micronaut.lesson03.model.Task;
import jakarta.inject.Singleton;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * In-memory repository for tasks.
 * In production, this would be replaced with a database.
 */
@Singleton
public class TaskRepository {

    private final Map<Long, Task> tasks = new ConcurrentHashMap<>();
    private final AtomicLong idGenerator = new AtomicLong(1);

    /**
     * Finds all tasks.
     */
    public List<Task> findAll() {
        return new ArrayList<>(tasks.values());
    }

    /**
     * Finds a task by ID.
     */
    public Optional<Task> findById(Long id) {
        return Optional.ofNullable(tasks.get(id));
    }

    /**
     * Saves a new task.
     */
    public Task save(Task task) {
        if (task.getId() == null) {
            task.setId(idGenerator.getAndIncrement());
        }
        tasks.put(task.getId(), task);
        return task;
    }

    /**
     * Updates an existing task.
     */
    public Optional<Task> update(Long id, Task task) {
        if (!tasks.containsKey(id)) {
            return Optional.empty();
        }
        task.setId(id);
        tasks.put(id, task);
        return Optional.of(task);
    }

    /**
     * Deletes a task by ID.
     * @return true if deleted, false if not found
     */
    public boolean deleteById(Long id) {
        return tasks.remove(id) != null;
    }

    /**
     * Counts all tasks.
     */
    public long count() {
        return tasks.size();
    }
}
