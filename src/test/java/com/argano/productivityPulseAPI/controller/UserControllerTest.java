package com.argano.productivityPulseAPI.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;

import java.util.Arrays;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import com.argano.productivityPulseApi.controller.UserController;
import com.argano.productivityPulseApi.exception.BadRequestException;
import com.argano.productivityPulseApi.exception.GlobalExceptionHandler;
import com.argano.productivityPulseApi.exception.InternalServerException;
import com.argano.productivityPulseApi.exception.ResourceNotFoundException;
import com.argano.productivityPulseApi.model.User;
import com.argano.productivityPulseApi.service.UserServiceImpl;
import com.fasterxml.jackson.databind.ObjectMapper;

@ExtendWith(MockitoExtension.class)
public class UserControllerTest {

        @Mock
        private UserServiceImpl userService;

        @InjectMocks
        private UserController userController;

        @InjectMocks
        private GlobalExceptionHandler globalExceptionHandler;

        @Autowired
        private MockMvc mockMvc;
        private ObjectMapper objectMapper;

        @BeforeEach
        void setUp() {
                objectMapper = new ObjectMapper();
                mockMvc = MockMvcBuilders.standaloneSetup(userController)
                                .setControllerAdvice(globalExceptionHandler)
                                .build();
        }

        /**
         * Unit test for the createUser method in the UserController class.
         * It verifies the successful creation of a user.
         *
         * @throws Exception if an error occurs during the test
         */
        @Test
        void createUserTest() throws Exception {
                // Create a new instance of the User class and set the details
                User user = new User();
                user.setId(1);
                user.setName("John Doe");
                user.setEmail("john.doe@gmail.com");

                // Configure the behavior of the userService mock to return the user when
                // createUser is called with any User object
                when(userService.createUser(any(User.class))).thenReturn(user);

                // Perform a POST request to the "/users" endpoint with the user data
                mockMvc.perform(post("/users")
                                .content(objectMapper.writeValueAsString(user))
                                .contentType(MediaType.APPLICATION_JSON))
                                // Verify that the response status is "201 Created"
                                .andExpect(status().isCreated())
                                // Verify that the response body is empty
                                .andExpect(content().string(""));
        }

        /**
         * Unit test for the createUser method in the UserController class.
         * It verifies the behavior when creating a user with null fields.
         *
         * @throws Exception if an error occurs during the test
         */
        @Test
        void createUserNullFieldsTest() throws Exception {
                // Create a new instance of the User class with null fields
                User user = new User();

                // Configure the behavior of the userService mock to throw a BadRequestException
                // with the specified error message
                when(userService.createUser(any(User.class)))
                                .thenThrow(new BadRequestException("Required fields are missing",
                                                "Missing name or email"));

                // Perform a POST request to the "/users" endpoint with the user data
                mockMvc.perform(post("/users")
                                .content(objectMapper.writeValueAsString(user))
                                .contentType(MediaType.APPLICATION_JSON))
                                // Verify that the response status is "400 Bad Request"
                                .andExpect(status().isBadRequest());
        }

        /**
         * Unit test for the createUser method in the UserController class.
         * It verifies the behavior when creating a user with an invalid email format.
         *
         * @throws Exception if an error occurs during the test
         */
        @Test
        void createUserInvalidEmailTest() throws Exception {
                // Create a new instance of the User class with an invalid email format
                User user = new User();
                user.setName("John Doe");
                user.setEmail("invalid");

                // Configure the behavior of the userService mock to throw a BadRequestException
                // with the specified error message
                when(userService.createUser(any(User.class)))
                                .thenThrow(new BadRequestException("Invalid email format",
                                                "Provided email does not match the standard format"));

                // Perform a POST request to the "/users" endpoint with the user data
                mockMvc.perform(post("/users")
                                .content(objectMapper.writeValueAsString(user))
                                .contentType(MediaType.APPLICATION_JSON))
                                // Verify that the response status is "400 Bad Request"
                                .andExpect(status().isBadRequest());
        }

        /**
         * Unit test for the createUser method in the UserController class.
         * It verifies the behavior when an internal server error occurs during user
         * creation.
         *
         * @throws Exception if an error occurs during the test
         */
        @Test
        void createUserInternalServerErrorTest() throws Exception {
                // Create a new instance of the User class with valid details
                User user = new User();
                user.setName("John Doe");
                user.setEmail("john.doe@gmail.com");

                // Configure the behavior of the userService mock to throw an
                // InternalServerException with the specified error message
                when(userService.createUser(any(User.class)))
                                .thenThrow(new InternalServerException("An internal error occurred",
                                                "Unable to create user due to a server issue"));

                // Perform a POST request to the "/users" endpoint with the user data
                mockMvc.perform(post("/users")
                                .content(objectMapper.writeValueAsString(user))
                                .contentType(MediaType.APPLICATION_JSON))
                                // Verify that the response status is "500 Internal Server Error"
                                .andExpect(status().isInternalServerError());
        }

        /**
         * Unit test for the getAllUsers method in the UserController class.
         * It verifies the successful retrieval of all users.
         *
         * @throws Exception if an error occurs during the test
         */
        @Test
        void getAllUsersTest() throws Exception {
                // Create a new instance of the User class and set the details
                User user = new User();
                user.setId(1);
                user.setName("John Doe");
                user.setEmail("john.doe@gmail.com");

                // Create a PageImpl object containing the user as the content
                PageImpl<User> userPage = new PageImpl<>(Arrays.asList(user));

                // Configure the behavior of the userService mock to return the userPage when
                // getAllUsers is called with the specified parameters
                when(userService.getAllUsers(any(Integer.class), any(Integer.class), any(String.class)))
                                .thenReturn(userPage);

                // Perform a GET request to the "/users" endpoint with the specified parameters
                mockMvc.perform(get("/users?page=0&pageSize=10&name=John")
                                .contentType(MediaType.APPLICATION_JSON))
                                // Verify that the response status is "200 OK"
                                .andExpect(status().isOk())
                                // Verify that the response body contains the expected user name and email
                                .andExpect(jsonPath("$.content[0].name").value("John Doe"))
                                .andExpect(jsonPath("$.content[0].email").value("john.doe@gmail.com"));
        }

        /**
         * Unit test for the getAllUsers method in the UserController class.
         * It verifies the behavior when invalid parameters are provided for retrieving users.
         *
         * @throws Exception if an error occurs during the test
         */
        @Test
        void getAllUsersBadRequestTest() throws Exception {
        // Configure the behavior of the userService mock to throw a BadRequestException with the specified error message
        when(userService.getAllUsers(anyInt(), anyInt(), any(String.class)))
                .thenThrow(new BadRequestException("Invalid parameters", "Invalid pagination parameters"));

        // Perform a GET request to the "/users" endpoint with the specified parameters
        mockMvc.perform(get("/users?page=0&pageSize=10&name=John")
                .contentType(MediaType.APPLICATION_JSON))
                // Verify that the response status is "400 Bad Request"
                .andExpect(status().isBadRequest());
        }

        /**
         * Unit test for the getAllUsers method in the UserController class.
         * It verifies the behavior when an internal server error occurs during user retrieval.
         *
         * @throws Exception if an error occurs during the test
         */
        @Test
        void getAllUsersInternalServerErrorTest() throws Exception {
        // Configure the behavior of the userService mock to throw an InternalServerException with the specified error message
        when(userService.getAllUsers(anyInt(), anyInt(), any(String.class)))
                .thenThrow(new InternalServerException("An internal error occurred", "Server issue"));

        // Perform a GET request to the "/users" endpoint with the specified parameters
        mockMvc.perform(get("/users?page=0&pageSize=10")
                .contentType(MediaType.APPLICATION_JSON))
                // Verify that the response status is "500 Internal Server Error"
                .andExpect(status().isInternalServerError());
        }

        /**
         * Unit test for the getUserById method in the UserController class.
         * It verifies the successful retrieval of a user by ID.
         *
         * @throws Exception if an error occurs during the test
         */
        @Test
        void getUserByIdTest() throws Exception {
                // Create a new instance of the User class and set the details
                User user = new User();
                user.setId(1);
                user.setName("John Doe");
                user.setEmail("john.doe@gmail.com");

                // Configure the behavior of the userService mock to return the user when
                // getUserById is called with the specified ID
                when(userService.getUserById(1)).thenReturn(user);

                // Perform a GET request to the "/users/{id}" endpoint with the specified ID
                mockMvc.perform(get("/users/1")
                                .contentType(MediaType.APPLICATION_JSON))
                                // Verify that the response status is "200 OK"
                                .andExpect(status().isOk())
                                // Verify that the response body contains the expected user name and email
                                .andExpect(jsonPath("$.name").value("John Doe"))
                                .andExpect(jsonPath("$.email").value("john.doe@gmail.com"));
        }

        /**
         * Unit test for the getUserById method in the UserController class.
         * It verifies the behavior when an invalid user ID is provided.
         *
         * @throws Exception if an error occurs during the test
         */
        @Test
        void getUserByIdBadRequestTest() throws Exception {
        // Configure the behavior of the userService mock to throw a BadRequestException with the specified error message
        when(userService.getUserById(anyInt())).thenThrow(new BadRequestException("Invalid user ID", "User ID must be a positive integer"));

        // Perform a GET request to the "/users/{id}" endpoint with the specified ID
        mockMvc.perform(get("/users/0")
                .contentType(MediaType.APPLICATION_JSON))
                // Verify that the response status is "400 Bad Request"
                .andExpect(status().isBadRequest());
        }

        /**
         * Unit test for the getUserById method in the UserController class.
         * It verifies the behavior when the user with the provided ID is not found.
         *
         * @throws Exception if an error occurs during the test
         */
        @Test
        void getUserByIdNotFoundTest() throws Exception {
        // Configure the behavior of the userService mock to throw a ResourceNotFoundException with the specified error message
        when(userService.getUserById(1))
                .thenThrow(new ResourceNotFoundException("User not found", "There is no user with the provided ID in the system"));

        // Perform a GET request to the "/users/{id}" endpoint with the specified ID
        mockMvc.perform(get("/users/1")
                .contentType(MediaType.APPLICATION_JSON))
                // Verify that the response status is "404 Not Found"
                .andExpect(status().isNotFound());
        }

        /**
         * Unit test for the getUserById method in the UserController class.
         * It verifies the behavior when an internal server error occurs during user retrieval.
         *
         * @throws Exception if an error occurs during the test
         */
        @Test
        void getUserByIdInternalServerErrorTest() throws Exception {
        // Configure the behavior of the userService mock to throw an InternalServerException with the specified error message
        when(userService.getUserById(anyInt())).thenThrow(new InternalServerException("An internal error occurred", "Server issue"));

        // Perform a GET request to the "/users/{id}" endpoint with the specified ID
        mockMvc.perform(get("/users/1")
                .contentType(MediaType.APPLICATION_JSON))
                // Verify that the response status is "500 Internal Server Error"
                .andExpect(status().isInternalServerError());
        }

        /**
         * Unit test for the updateUserById method in the UserController class.
         * It verifies the successful update of a user by ID.
         *
         * @throws Exception if an error occurs during the test
         */
        @Test
        void updateUserByIdTest() throws Exception {
                // Create a new instance of the User class and set the updated details
                User user = new User();
                user.setId(1);
                user.setName("John Doe Updated");
                user.setEmail("john.doe.updated@gmail.com");

                // Configure the behavior of the userService mock to return the updated user
                // when updateUserById is called with the specified user
                when(userService.updateUserById(any(User.class))).thenReturn(user);

                // Perform a PATCH request to the "/users/{id}" endpoint with the specified ID
                // and user data
                mockMvc.perform(patch("/users/1")
                                .content(objectMapper.writeValueAsString(user))
                                .contentType(MediaType.APPLICATION_JSON))
                                // Verify that the response status is "204 No Content"
                                .andExpect(status().isNoContent())
                                // Verify that the response body is empty
                                .andExpect(content().string(""));
        }

        /**
         * Unit test for the updateUserById method in the UserController class.
         * It verifies the behavior when an invalid user ID is provided for updating a
         * user.
         *
         * @throws Exception if an error occurs during the test
         */
        @Test
        void updateUserByIdBadRequestTest() throws Exception {
                // Create a new instance of the User class and set the details
                User user = new User();
                user.setId(1);
                user.setName("John Doe");
                user.setEmail("john.doe@gmail.com");

                // Configure the behavior of the userService mock to throw a BadRequestException
                // with the specified error message
                when(userService.updateUserById(any(User.class)))
                                .thenThrow(new BadRequestException("Invalid user ID.",
                                                "User ID must be a positive integer."));

                // Perform a PATCH request to the "/users/{id}" endpoint with the specified ID
                // and user data
                mockMvc.perform(patch("/users/0")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(asJsonString(user)))
                                // Verify that the response status is "400 Bad Request"
                                .andExpect(status().isBadRequest());
        }

        /**
         * Unit test for the updateUserById method in the UserController class.
         * It verifies the behavior when the user with the provided ID is not found for
         * updating.
         *
         * @throws Exception if an error occurs during the test
         */
        @Test
        void updateUserByIdNotFoundTest() throws Exception {
                // Create a new instance of the User class and set the updated details
                User user = new User();
                user.setId(1);
                user.setName("John Doe Updated");
                user.setEmail("john.doe.updated@gmail.com");

                // Configure the behavior of the userService mock to throw a
                // ResourceNotFoundException with the specified error message
                when(userService.updateUserById(any(User.class)))
                                .thenThrow(new ResourceNotFoundException("User not found",
                                                "There is no user with the provided ID in the system"));

                // Perform a PATCH request to the "/users/{id}" endpoint with the specified ID
                // and user data
                mockMvc.perform(patch("/users/1")
                                .content(objectMapper.writeValueAsString(user))
                                .contentType(MediaType.APPLICATION_JSON))
                                // Verify that the response status is "404 Not Found"
                                .andExpect(status().isNotFound());
        }

        /**
         * Unit test for the updateUserById method in the UserController class.
         * It verifies the behavior when an internal server error occurs during user
         * update.
         *
         * @throws Exception if an error occurs during the test
         */
        @Test
        void updateUserByIdInternalServerErrorTest() throws Exception {
                // Create a new instance of the User class and set the updated details
                User user = new User();
                user.setId(1);
                user.setName("John Doe Updated");
                user.setEmail("john.doe.updated@gmail.com");

                // Configure the behavior of the userService mock to throw an
                // InternalServerException with the specified error message
                when(userService.updateUserById(any(User.class)))
                                .thenThrow(new InternalServerException("An internal error occurred", "Server issue"));

                // Perform a PATCH request to the "/users/{id}" endpoint with the specified ID
                // and user data
                mockMvc.perform(patch("/users/1")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(user)))
                                // Verify that the response status is "500 Internal Server Error"
                                .andExpect(status().isInternalServerError());
        }

        /**
         * Unit test for the deleteUser method in the UserController class.
         * It verifies the successful deletion of a user by ID.
         *
         * @throws Exception if an error occurs during the test
         */
        @Test
        void deleteUserTest() throws Exception {
                // Configure the behavior of the userService mock to do nothing when deleteUser
                // is called with any Integer value
                doNothing().when(userService).deleteUser(any(Integer.class));

                // Perform a DELETE request to the "/users/{id}" endpoint with the specified ID
                mockMvc.perform(delete("/users/1")
                                .contentType(MediaType.APPLICATION_JSON))
                                // Verify that the response status is "204 No Content"
                                .andExpect(status().isNoContent());
        }

        /**
         * Unit test for the deleteUser method in the UserController class.
         * It verifies the behavior when an invalid user ID is provided for deleting a
         * user.
         *
         * @throws Exception if an error occurs during the test
         */
        @Test
        void deleteUserBadRequestTest() throws Exception {
                // Configure the behavior of the userService mock to throw a BadRequestException
                // with the specified error message when deleteUser is called with any Integer
                // value
                doThrow(new BadRequestException("Invalid user ID.", "User ID must be a positive integer."))
                                .when(userService).deleteUser(anyInt());

                // Perform a DELETE request to the "/users/{id}" endpoint with the specified ID
                mockMvc.perform(delete("/users/0")
                                .contentType(MediaType.APPLICATION_JSON))
                                // Verify that the response status is "400 Bad Request"
                                .andExpect(status().isBadRequest());
        }

        /**
         * Unit test for the deleteUser method in the UserController class.
         * It verifies the behavior when the user with the provided ID is not found for
         * deletion.
         *
         * @throws Exception if an error occurs during the test
         */
        @Test
        void deleteUserNotFoundTest() throws Exception {
                // Configure the behavior of the userService mock to throw a
                // ResourceNotFoundException with the specified error message when deleteUser is
                // called with any Integer value
                doThrow(new ResourceNotFoundException("User not found", "User with ID 1 does not exist"))
                                .when(userService).deleteUser(any(Integer.class));

                // Perform a DELETE request to the "/users/{id}" endpoint with the specified ID
                mockMvc.perform(delete("/users/1")
                                .contentType(MediaType.APPLICATION_JSON))
                                // Verify that the response status is "404 Not Found"
                                .andExpect(status().isNotFound());
        }

        /**
         * Unit test for the deleteUser method in the UserController class.
         * It verifies the behavior when an internal server error occurs during user
         * deletion.
         *
         * @throws Exception if an error occurs during the test
         */
        @Test
        void deleteUserInternalServerErrorTest() throws Exception {
                // Configure the behavior of the userService mock to throw an
                // InternalServerException with the specified error message when deleteUser is
                // called with any Integer value
                doThrow(new InternalServerException("An internal error occurred", "Server issue"))
                                .when(userService).deleteUser(anyInt());

                // Perform a DELETE request to the "/users/{id}" endpoint with the specified ID
                mockMvc.perform(delete("/users/1")
                                .contentType(MediaType.APPLICATION_JSON))
                                // Verify that the response status is "500 Internal Server Error"
                                .andExpect(status().isInternalServerError());
        }

        public static String asJsonString(final Object obj) {
                try {
                        return new ObjectMapper().writeValueAsString(obj);
                } catch (Exception e) {
                        throw new RuntimeException(e);
                }
        }

}
