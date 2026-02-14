package com.argano.productivityPulseApi.service;

import org.springframework.dao.DataAccessException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import com.argano.productivityPulseApi.exception.BadRequestException;
import com.argano.productivityPulseApi.exception.InternalServerException;
import com.argano.productivityPulseApi.exception.ResourceNotFoundException;
import com.argano.productivityPulseApi.model.Task;
import com.argano.productivityPulseApi.model.User;
import com.argano.productivityPulseApi.repository.TaskRepository;
import com.argano.productivityPulseApi.repository.UserRepository;

@Service
public class TaskServiceImpl implements TaskService {

    private final UserRepository userRepository;
    private final TaskRepository taskRepository;

    public TaskServiceImpl(TaskRepository taskRepository, UserRepository userRepository) {
        this.taskRepository = taskRepository;
        this.userRepository = userRepository;
    }

    /**
     * Creates a new task.
     *
     * @param task The task object to be created.
     * @return The created task.
     * @throws BadRequestException       if the required fields (title and userId)
     *                                   are missing.
     * @throws ResourceNotFoundException if the user with the specified ID does not
     *                                   exist.
     * @throws InternalServerException   if there is an internal server error while
     *                                   creating the task.
     */
    @Override
    public Task createTask(Task task) {
        // Check if required fields are missing
        if (task.getTitle() == null || task.getUser() == null) {
            throw new BadRequestException("Required fields are missing", "Missing title or userId");
        }

        // Retrieve the user by ID, or throw an exception if not found
        User user = userRepository.findById(task.getUser().getId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found",
                        "User with ID " + task.getUser().getId() + " does not exist"));

        try {
            // Set the user for the task
            task.setUser(user);

            // Save the task in the repository
            return taskRepository.save(task);
        } catch (DataAccessException e) {
            // Throw an exception if there is an internal server error
            throw new InternalServerException("An internal error occurred",
                    "Unable to create task due to a server issue");
        }
    }

    /**
     * Retrieves a page of tasks based on pagination and filtering parameters.
     *
     * @param page     The page number.
     * @param pageSize The number of tasks to be included in a page.
     * @param userId   The ID of the user to filter tasks (optional).
     * @return A page of tasks.
     * @throws BadRequestException     if the pagination or filter parameters are
     *                                 invalid or if the user with the specified ID
     *                                 does not exist.
     * @throws InternalServerException if there is an internal server error while
     *                                 retrieving tasks.
     */
    @Override
    public Page<Task> getAllTasks(Integer page, Integer pageSize, Integer userId) {
        try {
            // Check if pagination or filter parameters are invalid
            if (page == null || page < 0 || pageSize == null || pageSize <= 0) {
                throw new BadRequestException("Invalid parameters",
                        "Invalid pagination parameters or filter parameters");
            }

            // Create a pageable object for pagination
            Pageable pageable = PageRequest.of(page, pageSize);

            if (userId != null) {
                // Retrieve the user by ID, or throw an exception if not found
                User user = userRepository.findById(userId)
                        .orElseThrow(() -> new BadRequestException("User not found",
                                "User with ID " + userId + " does not exist"));

                // Retrieve tasks by user and pageable
                return taskRepository.findByUserId(user, pageable);
            } else {
                // Retrieve all tasks
                return taskRepository.findAll(pageable);
            }
        } catch (BadRequestException e) {
            // Re-throw the BadRequestException
            throw e;
        } catch (DataAccessException e) {
            // Throw an exception if there is an internal server error
            throw new InternalServerException("An internal error occurred",
                    "Unable to retrieve tasks due to a server issue");
        }
    }

    /**
     * Retrieves a task by its ID.
     *
     * @param id The ID of the task.
     * @return The task with the specified ID.
     * @throws BadRequestException       if the ID is invalid (null or
     *                                   non-positive).
     * @throws ResourceNotFoundException if the task with the specified ID does not
     *                                   exist.
     * @throws InternalServerException   if there is an internal server error while
     *                                   retrieving the task.
     */
    @Override
    public Task getTaskById(Integer id) {
        try {
            // Check if the ID is invalid
            if (id == null || id <= 0) {
                throw new BadRequestException("Invalid task ID", "Task ID must be a positive integer");
            }

            // Retrieve the task by ID, or throw an exception if not found
            return taskRepository.findById(id)
                    .orElseThrow(() -> new ResourceNotFoundException("Task not found",
                            "Task with ID " + id + " does not exist"));
        } catch (BadRequestException | ResourceNotFoundException e) {
            // Re-throw the BadRequestException or ResourceNotFoundException
            throw e;
        } catch (DataAccessException e) {
            // Throw an exception if there is an internal server error
            throw new InternalServerException("An internal error occurred",
                    "Unable to retrieve task due to a server issue");
        }
    }

    /**
     * Updates a task with the specified task updates.
     *
     * @param id          The ID of the task to be updated.
     * @param taskUpdates The task object containing the updates.
     * @return The updated task.
     * @throws BadRequestException       if the task ID or request body is invalid.
     * @throws ResourceNotFoundException if the task with the specified ID does not
     *                                   exist.
     * @throws InternalServerException   if there is an internal server error while
     *                                   updating the task.
     */
    @Override
    public Task updateTaskById(Integer id, Task taskUpdates) {
        try {
            // Check if the task ID or request body is invalid
            if (id == null || id <= 0 || taskUpdates == null
                    || (taskUpdates.getTitle() == null && taskUpdates.getDuration() == null)) {
                throw new BadRequestException("Invalid task ID or request body",
                        "Task ID must be a positive integer, or request body contains invalid fields");
            }

            // Retrieve the task by ID, or throw an exception if not found
            Task task = taskRepository.findById(id)
                    .orElseThrow(() -> new ResourceNotFoundException("Task not found",
                            "Task with ID " + id + " does not exist"));

            // Update the task if the title is provided
            if (taskUpdates.getTitle() != null) {
                task.setTitle(taskUpdates.getTitle());
            }

            // Update the task if the duration is provided
            if (taskUpdates.getDuration() != null) {
                task.setDuration(taskUpdates.getDuration());
            }

            // Save the updated task
            return taskRepository.save(task);
        } catch (BadRequestException | ResourceNotFoundException e) {
            // Re-throw the BadRequestException or ResourceNotFoundException
            throw e;
        } catch (DataAccessException e) {
            // Throw an exception if there is an internal server error
            throw new InternalServerException("An internal error occurred",
                    "Unable to update task due to a server issue");
        }
    }

    /**
     * Deletes a task with the specified task ID.
     *
     * @param id The ID of the task to be deleted.
     * @throws BadRequestException       if the task ID is invalid (null or
     *                                   non-positive).
     * @throws ResourceNotFoundException if the task with the specified ID does not
     *                                   exist.
     * @throws InternalServerException   if there is an internal server error while
     *                                   deleting the task.
     */
    @Override
    public void deleteTask(Integer id) {
        try {
            // Check if the task ID is invalid
            if (id == null || id <= 0) {
                throw new BadRequestException("Invalid task ID", "Task ID must be a positive integer");
            }

            // Check if the task with the specified ID exists
            if (!taskRepository.existsById(id)) {
                throw new ResourceNotFoundException("Task not found", "Task with ID " + id + " does not exist");
            }

            // Delete the task by ID
            taskRepository.deleteById(id);
        } catch (BadRequestException | ResourceNotFoundException e) {
            // Re-throw the BadRequestException or ResourceNotFoundException
            throw e;
        } catch (DataAccessException e) {
            // Throw an exception if there is an internal server error
            throw new InternalServerException("An internal error occurred",
                    "Unable to delete task due to a server issue");
        }
    }

}
