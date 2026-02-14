package com.argano.productivityPulseApi.controller;

import java.net.URI;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.argano.productivityPulseApi.model.Task;
import com.argano.productivityPulseApi.service.TaskService;

@RestController
@RequestMapping("/tasks")
public class TaskController {

    @Autowired
    private TaskService taskService;

    @Autowired
    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    /**
     * Creates a new task.
     *
     * @param task The task object to be created.
     * @return The response entity containing the HTTP status 201 (Created) and
     *         the location header
     */
    @PreAuthorize("hasRole('user')")
    @PostMapping
    public ResponseEntity<Task> createTask(@RequestBody Task task) {
        // Invoke the createTask method of the taskService to create the task
        Task createdTask = taskService.createTask(task);

        // Create the URI for the newly created task
        URI location = URI.create("/tasks/" + createdTask.getId());

        // Return the response entity with HTTP status 201 (Created) and the location
        // header
        return ResponseEntity.created(location).build();
    }

    /**
     * Retrieves a paginated list of tasks based on the provided parameters.
     *
     * @param page     Optional parameter for the page number.
     * @param pageSize Optional parameter for the page size.
     * @param userId   Optional parameter for filtering tasks by user ID.
     * @return The response entity containing the paginated list of tasks and the
     *         HTTP status 200 (OK).
     */
    @PreAuthorize("hasRole('user')")
    @GetMapping
    public ResponseEntity<Page<Task>> getAllTasks(
            @RequestParam(required = false, defaultValue = "0") Integer page,
            @RequestParam(required = false, defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Integer userId) {

        // Retrieve the paginated list of tasks based on the provided parameters
        Page<Task> tasks = taskService.getAllTasks(page, pageSize, userId);

        // Return the response entity with the paginated list of tasks and HTTP status
        // 200 (OK)
        return ResponseEntity.ok(tasks);
    }

    /**
     * Retrieves a task by its ID.
     *
     * @param id The ID of the task to retrieve.
     * @return The response entity containing the task and the HTTP status 200 (OK).
     */
    @PreAuthorize("hasRole('user')")
    @GetMapping("/{id}")
    public ResponseEntity<Task> getTaskById(@PathVariable Integer id) {
        // Retrieve the task by its ID using the taskService
        Task task = taskService.getTaskById(id);

        // Return the response entity with the task and HTTP status 200 (OK)
        return ResponseEntity.ok(task);
    }

    /**
     * Updates a task by its ID with the provided task updates.
     *
     * @param id          The ID of the task to update.
     * @param taskUpdates The task object containing the updates.
     * @return The response entity with the HTTP status 204 (No Content).
     */
    @PreAuthorize("hasRole('user')")
    @PatchMapping("/{id}")
    public ResponseEntity<Task> updateTaskById(@PathVariable Integer id, @RequestBody Task taskUpdates) {

        // Update the task by its ID using the taskService
        taskService.updateTaskById(id, taskUpdates);

        // Return the response entity with the updated user and HTTP status 204 (No
        // Content)
        return ResponseEntity.noContent().build();
    }

    /**
     * Deletes a task by its ID.
     *
     * @param id The ID of the task to delete.
     * @return The response entity with no content and the HTTP status 204 (No
     *         Content).
     */
    @PreAuthorize("hasRole('user')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTask(@PathVariable Integer id) {
        // Delete the task by its ID using the taskService
        taskService.deleteTask(id);

        // Return the response entity with no content and HTTP status 204 (No Content)
        return ResponseEntity.noContent().build();
    }

}
