package com.diyansh.taskmanagement.repository;

import com.diyansh.taskmanagement.domain.Task;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository abstraction for managing Task persistence.
 */
@Repository
public interface TaskRepository {

    /**
     * Saves a task.
     *
     * @param task the task to persist
     * @return the persisted task
     */
    Task save(Task task);

    /**
     * Finds a task by its identifier.
     *
     * @param id task identifier
     * @return optional containing the task if found
     */
    Optional<Task> findById(String id);

    /**
     * Returns all stored tasks.
     *
     * @return list of tasks
     */
    List<Task> findAll();

    /**
     * Deletes a task by identifier.
     *
     * @param id task identifier
     */
    void deleteById(String id);

    /**
     * Checks whether a task exists.
     *
     * @param id task identifier
     * @return true if present
     */
    boolean existsById(String id);
}