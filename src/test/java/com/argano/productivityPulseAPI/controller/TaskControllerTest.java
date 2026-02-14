package com.argano.productivityPulseAPI.controller;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import com.argano.productivityPulseApi.controller.TaskController;
import com.argano.productivityPulseApi.exception.BadRequestException;
import com.argano.productivityPulseApi.exception.GlobalExceptionHandler;
import com.argano.productivityPulseApi.exception.InternalServerException;
import com.argano.productivityPulseApi.exception.ResourceNotFoundException;
import com.argano.productivityPulseApi.model.Task;
import com.argano.productivityPulseApi.service.TaskServiceImpl;
import com.fasterxml.jackson.databind.ObjectMapper;

@ExtendWith(MockitoExtension.class)
public class TaskControllerTest {

        @Mock
        private TaskServiceImpl taskService;

        @InjectMocks
        private TaskController taskController;

        @InjectMocks
        private GlobalExceptionHandler globalExceptionHandler;

        @Autowired
        private MockMvc mockMvc;
        private ObjectMapper objectMapper;

        @BeforeEach
        void setUp() {
                objectMapper = new ObjectMapper();
                mockMvc = MockMvcBuilders.standaloneSetup(taskController)
                                .setControllerAdvice(globalExceptionHandler)
                                .build();
        }

        /**
         * Unit test for the createTask method in the TaskController class.
         * It verifies the successful creation of a task.
         *
         * @throws Exception if an error occurs during the test
         */
        @Test
        void createTaskTest() throws Exception {
                // Create a new instance of the Task class and set the details
                Task task = new Task();
                task.setId(1);
                task.setTitle("Task title");
                task.setDuration(120);

                // Configure the behavior of the taskService mock to return the task when
                // createTask is called with any Task object
                when(taskService.createTask(any(Task.class))).thenReturn(task);

                // Perform a POST request to the "/tasks" endpoint with the task data
                mockMvc.perform(post("/tasks")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(task)))
                                // Verify that the response status is "201 Created"
                                .andExpect(status().isCreated())
                                // Verify that the response body is empty
                                .andExpect(content().string(""));
        }

        /**
         * Unit test for the createTask method in the TaskController class.
         * It verifies the behavior when a bad request is encountered during task
         * creation.
         *
         * @throws Exception if an error occurs during the test
         */
        @Test
        void createTaskBadRequestTest() throws Exception {
                // Create a new instance of the Task class and set the details
                Task task = new Task();
                task.setId(1);
                task.setTitle("Task title");
                task.setDuration(120);

                // Configure the behavior of the taskService mock to throw a BadRequestException
                // with a specific message when createTask is called with any Task object
                when(taskService.createTask(any(Task.class)))
                                .thenThrow(new BadRequestException("Required fields are missing",
                                                "Missing title or userId"));

                // Perform a POST request to the "/tasks" endpoint with the task data
                mockMvc.perform(post("/tasks")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(task)))
                                // Verify that the response status is "400 Bad Request"
                                .andExpect(status().isBadRequest());
        }

        /**
         * Unit test for the createTask method in the TaskController class.
         * It verifies the behavior when an internal server error occurs during task
         * creation.
         *
         * @throws Exception if an error occurs during the test
         */
        @Test
        void createTaskInternalServerErrorTest() throws Exception {
                // Create a new instance of the Task class and set the details
                Task task = new Task();
                task.setId(1);
                task.setTitle("Task title");
                task.setDuration(120);

                // Configure the behavior of the taskService mock to throw an
                // InternalServerException
                // with a specific message when createTask is called with any Task object
                when(taskService.createTask(any(Task.class))).thenThrow(new InternalServerException(
                                "An internal error occurred", "Unable to create task due to a server issue"));

                // Perform a POST request to the "/tasks" endpoint with the task data
                mockMvc.perform(post("/tasks")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(task)))
                                // Verify that the response status is "500 Internal Server Error"
                                .andExpect(status().isInternalServerError());
        }

        /**
         * Unit test for the getAllTasks method in the TaskController class.
         * It verifies the successful retrieval of all tasks.
         *
         * @throws Exception if an error occurs during the test
         */
        @Test
        void getAllTasksTest() throws Exception {
                // Create a list of tasks
                List<Task> tasks = Arrays.asList(new Task(), new Task());

                // Create a page of tasks
                Page<Task> taskPage = new PageImpl<>(tasks);

                // Configure the behavior of the taskService mock to return the taskPage when
                // getAllTasks is called with specified parameters
                when(taskService.getAllTasks(0, 10, null)).thenReturn(taskPage);

                // Perform a GET request to the "/tasks" endpoint
                mockMvc.perform(get("/tasks"))
                                // Verify that the response status is "200 OK"
                                .andExpect(status().isOk())
                                // Verify that the response content type is JSON
                                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                                // Verify that the response JSON has a content array with a size of 2
                                .andExpect(jsonPath("$.content", hasSize(2)));
        }

        /**
         * Unit test for the getAllTasks method in the TaskController class.
         * It verifies the behavior when a bad request with invalid parameters is encountered.
         *
         * @throws Exception if an error occurs during the test
         */
        @Test
        void getAllTasksInvalidParamsTest() throws Exception {
        // Configure the behavior of the taskService mock to throw a BadRequestException
        // with a specific message when getAllTasks is called with invalid pagination parameters
        when(taskService.getAllTasks(-1, -1, null)).thenThrow(new BadRequestException("Invalid parameters",
                "Invalid pagination parameters or filter parameters"));

        // Perform a GET request to the "/tasks" endpoint with invalid pagination parameters
        mockMvc.perform(get("/tasks?page=-1&pageSize=-1"))
                // Verify that the response status is "400 Bad Request"
                .andExpect(status().isBadRequest());
        }

        /**
         * Unit test for the getAllTasks method in the TaskController class.
         * It verifies the behavior when a bad request occurs due to user not found.
         *
         * @throws Exception if an error occurs during the test
         */
        @Test
        void getAllTasksUserNotFoundTest() throws Exception {
        // Configure the behavior of the taskService mock to throw a BadRequestException
        // with a specific message when getAllTasks is called with a non-existent user ID
        when(taskService.getAllTasks(0, 10, 999)).thenThrow(new BadRequestException("User not found",
                "User with ID 999 does not exist"));

        // Perform a GET request to the "/tasks" endpoint with a non-existent user ID
        mockMvc.perform(get("/tasks?userId=999"))
                // Verify that the response status is "400 Bad Request"
                .andExpect(status().isBadRequest());
        }

        /**
         * Unit test for the getTaskById method in the TaskController class.
         * It verifies the successful retrieval of a task by its ID.
         *
         * @throws Exception if an error occurs during the test
         */
        @Test
        void getTaskByIdTest() throws Exception {
                // Create a new instance of the Task class and set the ID
                Task task = new Task();
                task.setId(1);

                // Configure the behavior of the taskService mock to return the task when
                // getTaskById is called with the specified ID
                when(taskService.getTaskById(1)).thenReturn(task);

                // Perform a GET request to the "/tasks/1" endpoint
                mockMvc.perform(get("/tasks/1"))
                                // Verify that the response status is "200 OK"
                                .andExpect(status().isOk())
                                // Verify that the response content type is JSON
                                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                                // Verify that the response JSON has the expected ID value
                                .andExpect(jsonPath("$.id", is(1)));
        }

        /**
         * Unit test for the getTaskById method in the TaskController class.
         * It verifies the behavior when a bad request occurs due to an invalid task ID.
         *
         * @throws Exception if an error occurs during the test
         */
        @Test
        void getTaskByIdInvalidIdTest() throws Exception {
        // Configure the behavior of the taskService mock to throw a BadRequestException
        // with a specific message when getTaskById is called with an invalid task ID
        when(taskService.getTaskById(-1)).thenThrow(new BadRequestException("Invalid task ID",
                "Task ID must be a positive integer"));

        // Perform a GET request to the "/tasks/-1" endpoint with an invalid task ID
        mockMvc.perform(get("/tasks/-1"))
                // Verify that the response status is "400 Bad Request"
                .andExpect(status().isBadRequest());
        }

        /**
         * Unit test for the getTaskById method in the TaskController class.
         * It verifies the behavior when a resource is not found for the provided task ID.
         *
         * @throws Exception if an error occurs during the test
         */
        @Test
        void getTaskByIdNotFoundTest() throws Exception {
        // Configure the behavior of the taskService mock to throw a ResourceNotFoundException
        // with a specific message when getTaskById is called with a non-existent task ID
        when(taskService.getTaskById(999)).thenThrow(new ResourceNotFoundException("Task not found",
                "Task with ID 999 does not exist"));

        // Perform a GET request to the "/tasks/999" endpoint with a non-existent task ID
        mockMvc.perform(get("/tasks/999"))
                // Verify that the response status is "404 Not Found"
                .andExpect(status().isNotFound());
        }

        /**
         * Unit test for the getTaskById method in the TaskController class.
         * It verifies the behavior when an internal server error occurs during task retrieval.
         *
         * @throws Exception if an error occurs during the test
         */
        @Test
        void getTaskByIdInternalServerErrorTest() throws Exception {
        // Configure the behavior of the taskService mock to throw an InternalServerException
        // with a specific message when getTaskById is called with the specified task ID
        when(taskService.getTaskById(1)).thenThrow(new InternalServerException("An internal error occurred",
                "Unable to retrieve task due to a server issue"));

        // Perform a GET request to the "/tasks/1" endpoint
        mockMvc.perform(get("/tasks/1"))
                // Verify that the response status is "500 Internal Server Error"
                .andExpect(status().isInternalServerError());
        }

        /**
         * Unit test for the updateTaskById method in the TaskController class.
         * It verifies the successful update of a task by its ID.
         *
         * @throws Exception if an error occurs during the test
         */
        @Test
        void updateTaskByIdTest() throws Exception {
                // Create a new instance of the Task class and set the details
                Task task = new Task();
                task.setId(1);
                task.setTitle("Updated Title");
                task.setDuration(45);

                // Configure the behavior of the taskService mock to return the updated task
                // when updateTaskById is called with any Integer ID and any Task object
                when(taskService.updateTaskById(any(Integer.class), any(Task.class))).thenReturn(task);

                // Perform a PATCH request to the "/tasks/{id}" endpoint with the task data
                mockMvc.perform(patch("/tasks/{id}", 1)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(task)))
                                // Verify that the response status is "204 No Content"
                                .andExpect(status().isNoContent())
                                // Verify that the response body is empty
                                .andExpect(content().string(""));
        }

        /**
         * Unit test for the updateTaskById method in the TaskController class.
         * It verifies the behavior when a bad request occurs due to an invalid task ID.
         *
         * @throws Exception if an error occurs during the test
         */
        @Test
        void updateTaskByIdInvalidTaskIdTest() throws Exception {
                // Create a new instance of the Task class and set the details with an invalid
                // task ID
                Task task = new Task();
                task.setId(-1);
                task.setTitle("Updated Title");
                task.setDuration(45);

                // Configure the behavior of the taskService mock to throw a BadRequestException
                // with a specific message when updateTaskById is called with an invalid task ID
                // or request body contains invalid fields
                when(taskService.updateTaskById(any(Integer.class), any(Task.class)))
                                .thenThrow(new BadRequestException("Invalid task ID or request body",
                                                "Task ID must be a positive integer, or request body contains invalid fields"));

                // Perform a PATCH request to the "/tasks/{id}" endpoint with an invalid task ID
                mockMvc.perform(patch("/tasks/{id}", -1)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(task)))
                                // Verify that the response status is "400 Bad Request"
                                .andExpect(status().isBadRequest());
        }

        /**
         * Unit test for the updateTaskById method in the TaskController class.
         * It verifies the behavior when a resource is not found for the provided task
         * ID.
         *
         * @throws Exception if an error occurs during the test
         */
        @Test
        void updateTaskByIdNotFoundTest() throws Exception {
                // Create a new instance of the Task class and set the details with a
                // non-existent task ID
                Task task = new Task();
                task.setId(99);
                task.setTitle("Updated Title");
                task.setDuration(45);

                // Configure the behavior of the taskService mock to throw a
                // ResourceNotFoundException
                // with a specific message when updateTaskById is called with a non-existent
                // task ID
                when(taskService.updateTaskById(any(Integer.class), any(Task.class)))
                                .thenThrow(new ResourceNotFoundException("Task not found",
                                                "Task with ID 99 does not exist"));

                // Perform a PATCH request to the "/tasks/{id}" endpoint with a non-existent
                // task ID
                mockMvc.perform(patch("/tasks/{id}", 99)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(task)))
                                // Verify that the response status is "404 Not Found"
                                .andExpect(status().isNotFound());
        }

        /**
         * Unit test for the updateTaskById method in the TaskController class.
         * It verifies the behavior when an internal server error occurs during task
         * update.
         *
         * @throws Exception if an error occurs during the test
         */
        @Test
        void updateTaskByIdInternalServerErrorTest() throws Exception {
                // Create a new instance of the Task class and set the details with a specific
                // task ID
                Task task = new Task();
                task.setId(99);
                task.setTitle("Updated Title");
                task.setDuration(45);

                // Configure the behavior of the taskService mock to throw an
                // InternalServerException
                // with a specific message when updateTaskById is called with the specified task
                // ID
                when(taskService.updateTaskById(any(Integer.class), any(Task.class)))
                                .thenThrow(new InternalServerException("An internal error occurred",
                                                "Unable to update task due to a server issue"));

                // Perform a PATCH request to the "/tasks/{id}" endpoint with the task data and
                // the task ID
                mockMvc.perform(patch("/tasks/{id}", 99)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(task)))
                                // Verify that the response status is "500 Internal Server Error"
                                .andExpect(status().isInternalServerError());
        }

        /**
         * Unit test for the deleteTask method in the TaskController class.
         * It verifies the successful deletion of a task by its ID.
         *
         * @throws Exception if an error occurs during the test
         */
        @Test
        void deleteTaskTest() throws Exception {
                // Configure the taskService mock to do nothing when deleteTask is called with
                // the specified task ID
                doNothing().when(taskService).deleteTask(1);

                // Perform a DELETE request to the "/tasks/{id}" endpoint with the task ID
                mockMvc.perform(delete("/tasks/{id}", 1))
                                // Verify that the response status is "204 No Content"
                                .andExpect(status().isNoContent());
        }

        /**
         * Unit test for the deleteTask method in the TaskController class.
         * It verifies the behavior when a bad request occurs due to an invalid task ID.
         *
         * @throws Exception if an error occurs during the test
         */
        @Test
        void deleteTaskInvalidIdTest() throws Exception {
                // Configure the taskService mock to throw a BadRequestException with a specific
                // message
                // when deleteTask is called with an invalid task ID
                doThrow(new BadRequestException("Invalid task ID", "Task ID must be a positive integer"))
                                .when(taskService)
                                .deleteTask(0);

                // Perform a DELETE request to the "/tasks/{id}" endpoint with an invalid task
                // ID
                mockMvc.perform(delete("/tasks/{id}", 0))
                                // Verify that the response status is "400 Bad Request"
                                .andExpect(status().isBadRequest());
        }

        /**
         * Unit test for the deleteTask method in the TaskController class.
         * It verifies the behavior when a resource is not found for the provided task
         * ID.
         *
         * @throws Exception if an error occurs during the test
         */
        @Test
        void deleteTaskNotFoundTest() throws Exception {
                // Configure the taskService mock to throw a ResourceNotFoundException with a
                // specific message
                // when deleteTask is called with a non-existent task ID
                doThrow(new ResourceNotFoundException("Task not found", "Task with ID 99 does not exist"))
                                .when(taskService)
                                .deleteTask(99);

                // Perform a DELETE request to the "/tasks/{id}" endpoint with a non-existent
                // task ID
                mockMvc.perform(delete("/tasks/{id}", 99))
                                // Verify that the response status is "404 Not Found"
                                .andExpect(status().isNotFound());
        }

        /**
         * Unit test for the deleteTask method in the TaskController class.
         * It verifies the behavior when an internal server error occurs during task
         * deletion.
         *
         * @throws Exception if an error occurs during the test
         */
        @Test
        void deleteTaskInternalServerErrorTest() throws Exception {
                // Configure the taskService mock to throw an InternalServerException with a
                // specific message
                // when deleteTask is called with the specified task ID
                doThrow(new InternalServerException("An internal error occurred",
                                "Unable to delete task due to a server issue")).when(taskService).deleteTask(1);

                // Perform a DELETE request to the "/tasks/{id}" endpoint with the task ID
                mockMvc.perform(delete("/tasks/{id}", 1))
                                // Verify that the response status is "500 Internal Server Error"
                                .andExpect(status().isInternalServerError());
        }

}
