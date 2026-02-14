package com.argano.productivityPulseAPI.service;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataAccessException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import com.argano.productivityPulseApi.exception.BadRequestException;
import com.argano.productivityPulseApi.exception.InternalServerException;
import com.argano.productivityPulseApi.exception.ResourceNotFoundException;
import com.argano.productivityPulseApi.model.Task;
import com.argano.productivityPulseApi.model.User;
import com.argano.productivityPulseApi.repository.TaskRepository;
import com.argano.productivityPulseApi.repository.UserRepository;
import com.argano.productivityPulseApi.service.TaskServiceImpl;

@ExtendWith(MockitoExtension.class)
public class TaskServiceTest {

    @Mock
    private TaskRepository taskRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private TaskServiceImpl taskService;

    @BeforeEach
    public void init() {
        MockitoAnnotations.openMocks(this);
        this.taskService = new TaskServiceImpl(taskRepository, userRepository);
    }

    /**
     * Unit test for the createTask method in the TaskServiceImpl class.
     * It verifies that a task is created successfully when all required fields are
     * provided.
     */
    @Test
    public void createTaskTest() {
        // Create a User object
        User user = new User();
        user.setId(1);
        user.setName("Test User");
        user.setEmail("test@user.com");

        // Create a Task object
        Task task = new Task();
        task.setId(1);
        task.setTitle("Test Task");
        task.setUser(user);

        // Mock the UserRepository to return the User object when findById is called
        when(userRepository.findById(1)).thenReturn(Optional.of(user));

        // Mock the TaskRepository to return the Task object when save is called
        when(taskRepository.save(task)).thenReturn(task);

        // Call the createTask method
        Task result = taskService.createTask(task);

        // Assert that the returned task is the same as the input task
        assertEquals(result, task);

        // Verify that the UserRepository's findById method is called once with the
        // correct ID
        verify(userRepository, times(1)).findById(1);

        // Verify that the TaskRepository's save method is called once with the correct
        // task
        verify(taskRepository, times(1)).save(task);
    }

    /**
     * Unit test for the createTask method in the TaskServiceImpl class.
     * It verifies that a BadRequestException is thrown when creating a task with
     * missing fields.
     */
    @Test
    public void createTaskMissingFieldsTest() {
        // Create a Task object with missing fields
        Task task = new Task();
        task.setId(1);

        // Assert that a BadRequestException is thrown when createTask is called with a
        // task that has missing fields
        assertThrows(BadRequestException.class, () -> taskService.createTask(task));
    }

    /**
     * Unit test for the createTask method in the TaskServiceImpl class.
     * It verifies that a ResourceNotFoundException is thrown when trying to create
     * a task with a non-existing user.
     */
    @Test
    public void createTaskUserNotFoundTest() {
        // Create a User object with an ID
        User user = new User();
        user.setId(1);

        // Create a Task object associated with the User
        Task task = new Task();
        task.setId(1);
        task.setTitle("Test Task");
        task.setUser(user);

        // Mock the UserRepository to return an empty Optional when findById is called
        // with the user's ID
        when(userRepository.findById(user.getId())).thenReturn(Optional.empty());

        // Assert that a ResourceNotFoundException is thrown when createTask is called
        // with the task
        assertThrows(ResourceNotFoundException.class, () -> taskService.createTask(task));
    }

    /**
     * Unit test for the createTask method in the TaskServiceImpl class.
     * It verifies that an InternalServerException is thrown when there is an error
     * saving the task.
     */
    @Test
    public void createTaskInternalServerErrorTest() {
        // Create a User object
        User user = new User();
        user.setId(1);
        user.setName("Test User");
        user.setEmail("test@user.com");

        // Create a Task object associated with the User
        Task task = new Task();
        task.setId(1);
        task.setTitle("Test Task");
        task.setUser(user);

        // Mock the UserRepository to return the User when findById is called with the
        // user's ID
        when(userRepository.findById(1)).thenReturn(Optional.of(user));

        // Mock the TaskRepository to throw a DataAccessException when save is called
        // with the task
        when(taskRepository.save(task)).thenThrow(new DataAccessException("") {
        });

        // Assert that an InternalServerException is thrown when createTask is called
        // with the task
        assertThrows(InternalServerException.class, () -> taskService.createTask(task));
    }

    /**
     * Unit test for the getAllTasks method in the TaskServiceImpl class.
     * It verifies that the correct Page<Task> object is returned when querying
     * tasks by user ID and pagination parameters.
     */
    @Test
    public void getAllTasksTest() {
        // Create a User object
        User user = new User();
        user.setId(1);
        user.setName("Test User");
        user.setEmail("test@user.com");

        // Create two Task objects associated with the User
        Task task1 = new Task();
        task1.setId(1);
        task1.setTitle("Test Task 1");
        task1.setUser(user);

        Task task2 = new Task();
        task2.setId(2);
        task2.setTitle("Test Task 2");
        task2.setUser(user);

        // Set up the pagination parameters
        int pageNumber = 0;
        int pageSize = 2;
        Pageable pageable = PageRequest.of(pageNumber, pageSize);

        // Create a Page<Task> object with the two tasks
        Page<Task> taskPage = new PageImpl<>(Arrays.asList(task1, task2));

        // Mock the UserRepository to return the User when findById is called with the
        // user's ID
        when(userRepository.findById(1)).thenReturn(Optional.of(user));

        // Mock the TaskRepository to return the taskPage when findByUserId is called
        // with the user and pageable
        when(taskRepository.findByUserId(user, pageable)).thenReturn(taskPage);

        // Call the getAllTasks method with the pagination parameters and user ID
        Page<Task> result = taskService.getAllTasks(pageNumber, pageSize, 1);

        // Assert that the result matches the expected taskPage
        assertEquals(result, taskPage);

        // Verify that the UserRepository was called once with the user's ID
        verify(userRepository, times(1)).findById(1);

        // Verify that the TaskRepository was called once with the user and pageable
        verify(taskRepository, times(1)).findByUserId(user, pageable);
    }

    /**
     * Unit test for the getAllTasks method in the TaskServiceImpl class.
     * It verifies that the correct repository method is called when userId is null.
     */
    @Test
    public void getAllTasksWithNullUserIdCallsFindAll() {
        // Define pagination parameters
        Integer page = 0;
        Integer pageSize = 10;

        // Create a pageable object
        Pageable pageable = PageRequest.of(page, pageSize);

        // Create a list of Tasks
        List<Task> tasks = Arrays.asList(new Task(), new Task());

        // Create a page of Tasks
        Page<Task> taskPage = new PageImpl<>(tasks, pageable, tasks.size());

        // Set up the taskRepository mock to return the page when findAll is called
        when(taskRepository.findAll(pageable)).thenReturn(taskPage);

        // Call the getAllTasks method with null userId
        Page<Task> result = taskService.getAllTasks(page, pageSize, null);

        // Assert that the returned page matches the expected page
        assertEquals(taskPage, result);

        // Verify that findAll was called on the taskRepository mock
        verify(taskRepository, times(1)).findAll(pageable);
    }

    /**
     * Unit test for the getAllTasks method in the TaskServiceImpl class.
     * It verifies that a BadRequestException is thrown when invalid pagination
     * parameters are provided.
     */
    @Test
    public void getAllTasksInvalidParamsTest() {
        // Assert that a BadRequestException is thrown when negative page number is
        // provided
        assertThrows(BadRequestException.class, () -> taskService.getAllTasks(-1, 2, 1));
    }

    /**
     * Unit test for the getAllTasks method in the TaskServiceImpl class.
     * It verifies that a BadRequestException is thrown when the user with the provided ID is not found.
     */
    @Test
    public void getAllTasksUserNotFoundTest() {
        // Set up the mock behavior of userRepository.findById to return Optional.empty()
        when(userRepository.findById(1)).thenReturn(Optional.empty());

        // Assert that a BadRequestException is thrown when the user with the provided ID is not found
        assertThrows(BadRequestException.class, () -> taskService.getAllTasks(0, 2, 1));
    }

    /**
     * Unit test for the getAllTasks method in the TaskServiceImpl class.
     * It verifies that an InternalServerException is thrown when an internal server
     * error occurs during task retrieval.
     */
    @Test
    public void getAllTasksByUserIdInternalServerErrorTest() {
        // Set up test data
        Integer page = 0;
        Integer pageSize = 10;
        Integer userId = 1;

        Pageable pageable = PageRequest.of(page, pageSize);
        User user = new User();
        user.setId(userId);

        // Set up the mock behavior of userRepository.findById to return the user
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));

        // Set up the mock behavior of taskRepository.findByUserId to throw a
        // DataAccessException
        when(taskRepository.findByUserId(user, pageable)).thenThrow(new DataAccessException("") {
        });

        // Assert that an InternalServerException is thrown when an internal server
        // error occurs during task retrieval
        assertThrows(InternalServerException.class, () -> taskService.getAllTasks(page, pageSize, userId));

        // Verify that the userRepository.findById and taskRepository.findByUserId
        // methods were called
        verify(userRepository, times(1)).findById(userId);
        verify(taskRepository, times(1)).findByUserId(user, pageable);
    }

    /**
     * Unit test for the getAllTasks method in the TaskServiceImpl class.
     * It verifies that an InternalServerException is thrown when an internal server
     * error occurs during task retrieval.
     */
    @Test
    public void getAllTasksInternalServerErrorTest() {
        // Set up test data
        Integer page = 0;
        Integer pageSize = 10;

        Pageable pageable = PageRequest.of(page, pageSize);

        // Set up the mock behavior of taskRepository.findAll to throw a
        // DataAccessException
        when(taskRepository.findAll(pageable)).thenThrow(new DataAccessException("") {
        });

        // Assert that an InternalServerException is thrown when an internal server
        // error occurs during task retrieval
        assertThrows(InternalServerException.class, () -> taskService.getAllTasks(page, pageSize, null));

        // Verify that the taskRepository.findAll method was called with the expected
        // arguments
        verify(taskRepository, times(1)).findAll(pageable);
    }

    /**
     * Unit test for the getTaskById method in the TaskServiceImpl class.
     * It verifies that the correct task is returned when searching for a task by
     * its ID.
     */
    @Test
    public void getTaskByIdTest() {
        // Set up test data
        User user = new User();
        user.setId(1);
        user.setName("Test User");
        user.setEmail("test@user.com");

        Task task = new Task();
        task.setId(1);
        task.setTitle("Test Task");
        task.setUser(user);

        // Set up the mock behavior of taskRepository.findById to return the task
        when(taskRepository.findById(1)).thenReturn(Optional.of(task));

        // Call the getTaskById method with the provided ID
        Task result = taskService.getTaskById(1);

        // Assert that the returned task matches the expected task
        assertEquals(result, task);

        // Verify that the taskRepository.findById method was called with the provided
        // ID
        verify(taskRepository, times(1)).findById(1);
    }

    /**
     * Unit test for the getTaskById method in the TaskServiceImpl class.
     * It verifies the behavior when providing an invalid ID.
     * Expects a BadRequestException to be thrown.
     */
    @Test
    public void getTaskByIdInvalidIdTest() {
        assertThrows(BadRequestException.class, () -> taskService.getTaskById(-1));
    }

    /**
     * Unit test for the getTaskById method in the TaskServiceImpl class.
     * It verifies the behavior when the task with the provided ID is not found.
     * Expects a ResourceNotFoundException to be thrown.
     */
    @Test
    public void getTaskByIdResourceNotFoundTest() {
        // Set up the mock behavior of taskRepository.findById to return an empty Optional
        when(taskRepository.findById(1)).thenReturn(Optional.empty());

        // Call the getTaskById method with the provided ID and expect a ResourceNotFoundException
        assertThrows(ResourceNotFoundException.class, () -> taskService.getTaskById(1));
    }

    /**
     * Unit test for the getTaskById method in the TaskServiceImpl class.
     * It verifies the behavior when an internal server error occurs during the operation.
     * Expects an InternalServerException to be thrown.
     */
    @Test
    public void getTaskByIdInternalServerErrorTest() {
        // Set up the mock behavior of taskRepository.findById to throw a DataAccessException
        when(taskRepository.findById(1)).thenThrow(new DataAccessException("") {});

        // Call the getTaskById method with the provided ID and expect an InternalServerException
        assertThrows(InternalServerException.class, () -> taskService.getTaskById(1));
    }

    /**
     * Unit test for the updateTaskById method in the TaskServiceImpl class.
     * It verifies the behavior when updating a task with a valid ID.
     * The original task is retrieved from the task repository and the updated task
     * is saved.
     * Expects the updated task to be returned with the updated values.
     */
    @Test
    public void updateTaskByIdTest() {
        // Create a user for the task
        User user = new User();
        user.setId(1);
        user.setName("Test User");
        user.setEmail("test@user.com");

        // Create the original task with its initial values
        Task originalTask = new Task();
        originalTask.setId(1);
        originalTask.setTitle("Test Task");
        originalTask.setUser(user);

        // Create the updated task with the new values
        Task updatedTask = new Task();
        updatedTask.setId(1);
        updatedTask.setTitle("Updated Test Task");
        updatedTask.setUser(user);

        // Set up the mock behavior of taskRepository.findById to return the original
        // task
        when(taskRepository.findById(1)).thenReturn(Optional.of(originalTask));
        // Set up the mock behavior of taskRepository.save to return the updated task
        when(taskRepository.save(any(Task.class))).thenReturn(updatedTask);

        // Call the updateTaskById method with the ID and updated task
        Task result = taskService.updateTaskById(1, updatedTask);

        // Assert that the updated task has the updated values
        assertEquals(updatedTask.getTitle(), result.getTitle());
        assertEquals(updatedTask.getUser().getId(), result.getUser().getId());

        // Verify that taskRepository.findById and taskRepository.save were called
        verify(taskRepository, times(1)).findById(1);
        verify(taskRepository, times(1)).save(any(Task.class));
    }

    /**
     * Unit test for the updateTaskById method in the TaskServiceImpl class.
     * It verifies that the task duration is updated correctly when provided.
     */
    @Test
    public void updateTaskById_withDuration_updatesDuration() {
        // Create a task with a certain id
        Task existingTask = new Task();
        existingTask.setId(1);
        existingTask.setTitle("Existing Task");
        existingTask.setDuration(30);

        // Define task updates with a new duration
        Task taskUpdates = new Task();
        taskUpdates.setDuration(45);

        // Set up the taskRepository mock to return the existing task when findById is
        // called
        when(taskRepository.findById(existingTask.getId())).thenReturn(Optional.of(existingTask));

        // Set up the taskRepository mock to return the updated task when save is called
        when(taskRepository.save(any(Task.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Call the updateTaskById method with the task id and the updates
        Task updatedTask = taskService.updateTaskById(existingTask.getId(), taskUpdates);

        // Assert that the returned task has the updated duration
        assertEquals(taskUpdates.getDuration(), updatedTask.getDuration());

        // Verify that save was called on the taskRepository mock
        verify(taskRepository, times(1)).save(any(Task.class));
    }

    /**
     * Unit test for the updateTaskById method in the TaskServiceImpl class.
     * It verifies the behavior when updating a task with an invalid ID.
     * Expects a BadRequestException to be thrown.
     */
    @Test
    public void updateTaskByIdInvalidIdTest() {
        // Create the updated task with the new values
        Task updatedTask = new Task();
        updatedTask.setId(1);
        updatedTask.setTitle("Updated Test Task");

        // Call the updateTaskById method with an invalid ID and the updated task
        assertThrows(BadRequestException.class, () -> taskService.updateTaskById(-1, updatedTask));
    }

    /**
     * Unit test for the updateTaskById method in the TaskServiceImpl class.
     * It verifies the behavior when updating a task that is not found.
     * Expects a ResourceNotFoundException to be thrown.
     */
    @Test
    public void updateTaskByIdResourceNotFoundTest() {
        // Create the updated task with the new values
        Task updatedTask = new Task();
        updatedTask.setId(1);
        updatedTask.setTitle("Updated Test Task");

        // Configure the taskRepository to return an empty Optional when findById is
        // called
        when(taskRepository.findById(1)).thenReturn(Optional.empty());

        // Call the updateTaskById method with the task ID and the updated task
        assertThrows(ResourceNotFoundException.class, () -> taskService.updateTaskById(1, updatedTask));
    }

    /**
     * Unit test for the updateTaskById method in the TaskServiceImpl class.
     * It verifies the behavior when an internal server error occurs during the
     * update.
     * Expects an InternalServerException to be thrown.
     */
    @Test
    public void updateTaskByIdInternalServerErrorTest() {
        // Create the updated task with the new values
        Task updatedTask = new Task();
        updatedTask.setId(1);
        updatedTask.setTitle("Updated Test Task");

        // Configure the taskRepository to throw a DataAccessException when findById is
        // called
        when(taskRepository.findById(1)).thenThrow(new DataAccessException("") {
        });

        // Call the updateTaskById method with the task ID and the updated task
        assertThrows(InternalServerException.class, () -> taskService.updateTaskById(1, updatedTask));
    }

    /**
     * Unit test for the deleteTask method in the TaskServiceImpl class.
     * It verifies the behavior when deleting a task that exists.
     * Expects no exception to be thrown and the task to be deleted.
     */
    @Test
    public void deleteTaskTest() {
        // Create a user for the task
        User user = new User();
        user.setId(1);
        user.setName("Test User");
        user.setEmail("test@user.com");

        // Create the task to be deleted
        Task task = new Task();
        task.setId(1);
        task.setTitle("Test Task");
        task.setUser(user);

        // Configure the taskRepository to return true when existsById is called
        when(taskRepository.existsById(1)).thenReturn(true);

        // Call the deleteTask method with the task ID
        assertDoesNotThrow(() -> taskService.deleteTask(1));

        // Verify that the taskRepository's existsById and deleteById methods are called
        verify(taskRepository, times(1)).existsById(1);
        verify(taskRepository, times(1)).deleteById(1);
    }

    /**
     * Unit test for the deleteTask method in the TaskServiceImpl class.
     * It verifies the behavior when deleting a task with an invalid ID.
     * Expects a BadRequestException to be thrown.
     */
    @Test
    public void deleteTaskInvalidIdTest() {
        // Call the deleteTask method with an invalid ID
        assertThrows(BadRequestException.class, () -> taskService.deleteTask(-1));
    }

    /**
     * Unit test for the deleteTask method in the TaskServiceImpl class.
     * It verifies the behavior when deleting a task that doesn't exist.
     * Expects a ResourceNotFoundException to be thrown.
     */
    @Test
    public void deleteTaskResourceNotFoundTest() {
        // Configure the taskRepository to return false when existsById is called
        when(taskRepository.existsById(1)).thenReturn(false);

        // Call the deleteTask method with a non-existing task ID
        assertThrows(ResourceNotFoundException.class, () -> taskService.deleteTask(1));
    }

    /**
     * Unit test for the deleteTask method in the TaskServiceImpl class.
     * It verifies the behavior when an internal server error occurs while deleting a task.
     * Expects an InternalServerException to be thrown.
     */
    @Test
    public void deleteTaskInternalServerErrorTest() {
        // Configure the taskRepository to return true when existsById is called
        when(taskRepository.existsById(1)).thenReturn(true);

        // Configure the taskRepository to throw a DataAccessException when deleteById is called
        doThrow(new DataAccessException("") {}).when(taskRepository).deleteById(1);

        // Call the deleteTask method with an existing task ID
        assertThrows(InternalServerException.class, () -> taskService.deleteTask(1));
    }

}
