package com.argano.productivityPulseAPI.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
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
import com.argano.productivityPulseApi.model.User;
import com.argano.productivityPulseApi.repository.UserRepository;
import com.argano.productivityPulseApi.service.UserServiceImpl;

@ExtendWith(MockitoExtension.class)
public class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserServiceImpl userService;

    @BeforeEach
    public void init() {
        MockitoAnnotations.openMocks(this);
        this.userService = new UserServiceImpl(userRepository);
    }

    /**
     * Unit test for the createUser method in the UserServiceImpl class.
     * It verifies that a user is created successfully and the returned user object
     * contains the expected name and email.
     */
    @Test
    public void createUserTest() {
        // Create a new User object with test data
        User user = new User();
        user.setName("Test User");
        user.setEmail("test@example.com");

        // Mock the save method of the userRepository to return the user object
        when(userRepository.save(any(User.class))).thenReturn(user);

        // Call the createUser method of the userService
        User result = userService.createUser(user);

        // Assert that the returned user object has the expected name and email
        assertEquals("Test User", result.getName());
        assertEquals("test@example.com", result.getEmail());
    }

    /**
     * Unit test for the createUser method in the UserServiceImpl class when null
     * fields are provided.
     * It verifies that a BadRequestException is thrown when null values are
     * provided for name and email.
     */
    @Test
    public void createUserNullFieldsTest() {
        // Create a new User object with null values for name and email
        User user = new User();
        user.setName(null);
        user.setEmail(null);

        // Assert that a BadRequestException is thrown when createUser method is called
        // with the user object
        assertThrows(BadRequestException.class, () -> userService.createUser(user));
    }

    /**
     * Unit test for the createUser method in the UserServiceImpl class when an
     * invalid email is provided.
     * It verifies that a BadRequestException is thrown when an invalid email format
     * is provided.
     */
    @Test
    public void createUserInvalidEmailTest() {
        // Create a new User object with an invalid email format
        User user = new User();
        user.setName("Test User");
        user.setEmail("invalidemail");

        // Assert that a BadRequestException is thrown when createUser method is called
        // with the user object
        assertThrows(BadRequestException.class, () -> userService.createUser(user));
    }

    /**
     * Unit test for the createUser method in the UserServiceImpl class when an
     * internal server error occurs.
     * It verifies that an InternalServerException is thrown when an internal server
     * error occurs during user creation.
     */
    @Test
    public void createUserInternalServerErrorTest() {
        // Create a new User object
        User user = new User();
        user.setName("Test User");
        user.setEmail("test@example.com");

        // Mock the userRepository.save() method to throw a DataAccessException,
        // simulating an internal server error
        when(userRepository.save(any(User.class))).thenThrow(new DataAccessException("error") {
        });

        // Assert that an InternalServerException is thrown when createUser method is
        // called with the user object
        assertThrows(InternalServerException.class, () -> userService.createUser(user));
    }

    /**
     * Unit test for the getAllUsers method in the UserServiceImpl class.
     * It verifies that the method returns the expected Page of users.
     */
    @Test
    public void getAllUsersTest() {
        // Set up the test data
        int pageNumber = 0;
        int pageSize = 5;
        Pageable pageable = PageRequest.of(pageNumber, pageSize);
        List<User> userList = new ArrayList<>();
        for (int i = 0; i < pageSize; i++) {
            User user = new User();
            user.setId(i);
            user.setName("Test User " + i);
            user.setEmail("test" + i + "@example.com");
            userList.add(user);
        }
        Page<User> userPage = new PageImpl<>(userList, pageable, userList.size());

        // Mock the userRepository.findAll() method to return the userPage
        when(userRepository.findAll(pageable)).thenReturn(userPage);

        // Call the getAllUsers method with the specified page number, page size, and
        // null name
        Page<User> result = userService.getAllUsers(pageNumber, pageSize, null);

        // Assert that the returned Page matches the expected userPage
        assertEquals(userPage, result);
    }

    /**
     * Unit test for the getAllUsers method in the UserServiceImpl class.
     * It verifies that the correct repository method is called when a name is
     * provided.
     */
    @Test
    public void getAllUsers_withName_callsFindByNameContaining() {
        // Define a name to use for the test
        String name = "Test";

        // Define pagination parameters
        Integer page = 0;
        Integer pageSize = 10;

        // Create a pageable object
        Pageable pageable = PageRequest.of(page, pageSize);

        // Create a list of Users
        List<User> users = Arrays.asList(new User(), new User());

        // Create a page of Users
        Page<User> userPage = new PageImpl<>(users, pageable, users.size());

        // Set up the userRepository mock to return the page when findByNameContaining
        // is called
        when(userRepository.findByNameContaining(name, pageable)).thenReturn(userPage);

        // Call the getAllUsers method with the name
        Page<User> result = userService.getAllUsers(page, pageSize, name);

        // Assert that the returned page matches the expected page
        assertEquals(userPage, result);

        // Verify that findByNameContaining was called on the userRepository mock
        verify(userRepository, times(1)).findByNameContaining(name, pageable);
    }

    /**
     * Unit test for the getAllUsers method in the UserServiceImpl class.
     * It verifies that a BadRequestException is thrown when invalid pagination
     * parameters are provided.
     */
    @Test
    public void getAllUsersBadRequestTest() {
        // Assert that a BadRequestException is thrown when calling the getAllUsers
        // method
        assertThrows(BadRequestException.class, () -> userService.getAllUsers(-1, 0, null));
    }

    /**
     * Unit test for the getAllUsers method in the UserServiceImpl class.
     * It verifies that an InternalServerException is thrown when a server error
     * occurs during retrieval.
     */
    @Test
    public void getAllUsersInternalServerErrorTest() {
        // Define the pagination parameters
        int pageNumber = 0;
        int pageSize = 5;

        // Set up the UserRepository mock to throw a DataAccessException
        when(userRepository.findAll(any(Pageable.class))).thenThrow(new DataAccessException("error") {
        });

        // Assert that an InternalServerException is thrown when calling the getAllUsers
        // method
        assertThrows(InternalServerException.class, () -> userService.getAllUsers(pageNumber, pageSize, null));
    }

    /**
     * Unit test for the getUserById method in the UserServiceImpl class.
     * It verifies that the correct user is returned when providing a valid user ID.
     */
    @Test
    public void getUserByIdTest() {
        // Create a user with the specified details
        User user = new User();
        user.setId(1);
        user.setName("Test User");
        user.setEmail("test@example.com");

        // Set up the UserRepository mock to return the user when findById is called
        when(userRepository.findById(1)).thenReturn(Optional.of(user));

        // Call the getUserById method with the user ID
        User result = userService.getUserById(1);

        // Assert that the returned user matches the expected details
        assertEquals("Test User", result.getName());
        assertEquals("test@example.com", result.getEmail());
    }

    /**
     * Unit test for the getUserById method in the UserServiceImpl class.
     * It verifies that a BadRequestException is thrown when providing an invalid
     * user ID.
     */
    @Test
    public void getUserByIdBadRequestTest() {
        // Assert that a BadRequestException is thrown when calling getUserById with an
        // invalid user ID
        assertThrows(BadRequestException.class, () -> userService.getUserById(-1));
    }

    /**
    * Unit test for the getUserById method in the UserServiceImpl class.
    * It verifies that a ResourceNotFoundException is thrown when the user with the specified ID is not found.
    */
    @Test
    public void getUserByIdNotFoundTest() {
        // Mock the userRepository to return an empty optional when findById is called
        when(userRepository.findById(anyInt())).thenReturn(Optional.empty());
        
        // Assert that a ResourceNotFoundException is thrown when calling getUserById with a non-existing user ID
        assertThrows(ResourceNotFoundException.class, () -> userService.getUserById(1));
    }

    /**
    * Unit test for the getUserById method in the UserServiceImpl class.
    * It verifies that an InternalServerException is thrown when an internal error occurs while retrieving the user.
    */
    @Test
    public void getUserByIdInternalServerErrorTest() {
        // Mock the userRepository to throw a DataAccessException when findById is called
        when(userRepository.findById(anyInt())).thenThrow(new DataAccessException("error") {}); // Simulate a database error
        
        // Assert that an InternalServerException is thrown when calling getUserById
        assertThrows(InternalServerException.class, () -> userService.getUserById(1));
    }

    /**
     * Unit test for the updateUserById method in the UserServiceImpl class.
     * It verifies that the user is successfully updated and the updated user is
     * returned.
     */
    @Test
    public void updateUserByIdTest() {
        // Create an existing user with known data
        User existingUser = new User();
        existingUser.setId(1);
        existingUser.setName("Test User");
        existingUser.setEmail("test@example.com");

        // Create a new user with updated data
        User newUser = new User();
        newUser.setId(1);
        newUser.setName("Updated User");
        newUser.setEmail("updated@example.com");

        // Mock the userRepository to return the existing user when findById is called
        when(userRepository.findById(1)).thenReturn(Optional.of(existingUser));

        // Mock the userRepository to return the new user when save is called
        when(userRepository.save(any(User.class))).thenReturn(newUser);

        // Call the updateUserById method
        User result = userService.updateUserById(newUser);

        // Assert that the user has been successfully updated
        assertEquals("Updated User", result.getName());
        assertEquals("updated@example.com", result.getEmail());
    }

    /**
     * Unit test for the updateUserById method in the UserServiceImpl class.
     * It verifies that a BadRequestException is thrown when invalid user data is
     * provided.
     */
    @Test
    public void updateUserByIdBadRequestTest() {
        // Create a user with invalid data (negative id, null name, null email)
        User user = new User();
        user.setId(-1);
        user.setName(null);
        user.setEmail(null);

        // Assert that a BadRequestException is thrown when updateUserById is called
        // with the invalid user
        assertThrows(BadRequestException.class, () -> userService.updateUserById(user));
    }

    /**
     * Unit test for the updateUserById method in the UserServiceImpl class.
     * It verifies that a BadRequestException is thrown when the request body is
     * missing both the name and email.
     */
    @Test
    public void updateUserByIdInvalidRequestBody() {
        // Create a user object with only an ID, leaving the name and email as null
        User user = new User();
        user.setId(1);

        // Call the updateUserById method and capture the exception
        Exception exception = assertThrows(BadRequestException.class, () -> {
            userService.updateUserById(user);
        });

        // Define the expected exception message
        String expectedMessage = "Invalid request body.";
        // Get the actual exception message
        String actualMessage = exception.getMessage();

        // Assert that the exception message matches the expected message
        assertTrue(actualMessage.contains(expectedMessage));
    }

    /**
     * Unit test for the updateUserById method in the UserServiceImpl class.
     * It verifies that a BadRequestException is thrown when the email format is
     * invalid.
     */
    @Test
    public void updateUserByIdInvalidEmailFormat() {
        // Create a user object with an ID, name, and an invalid email
        User user = new User();
        user.setId(1);
        user.setName("Test User");
        user.setEmail("invalidEmailFormat"); // Invalid email format

        // Call the updateUserById method and capture the exception
        Exception exception = assertThrows(BadRequestException.class, () -> {
            userService.updateUserById(user);
        });

        // Define the expected exception message
        String expectedMessage = "Invalid email format";
        // Get the actual exception message
        String actualMessage = exception.getMessage();

        // Assert that the exception message matches the expected message
        assertTrue(actualMessage.contains(expectedMessage));
    }

    /**
     * Unit test for the updateUserById method in the UserServiceImpl class.
     * It verifies that a ResourceNotFoundException is thrown when the user to
     * update is not found.
     */
    @Test
    public void updateUserByIdResourceNotFoundTest() {
        // Create a user to update
        User user = new User();
        user.setId(1);
        user.setName("Test User");
        user.setEmail("test@example.com");

        // Mock the UserRepository to return an empty optional when findById is called
        when(userRepository.findById(anyInt())).thenReturn(Optional.empty());

        // Assert that a ResourceNotFoundException is thrown when updateUserById is
        // called with the user
        assertThrows(ResourceNotFoundException.class, () -> userService.updateUserById(user));
    }

    /**
     * Unit test for the updateUserById method in the UserServiceImpl class.
     * It verifies that an InternalServerException is thrown when an error occurs
     * during user update.
     */
    @Test
    public void updateUserByIdInternalServerErrorTest() {
        // Prepare the test data
        Integer userId = 1;
        String userName = "Test User";
        String userEmail = "testuser@test.com";

        User userUpdates = new User();
        userUpdates.setId(userId);
        userUpdates.setName(userName);
        userUpdates.setEmail(userEmail);

        User existingUser = new User();
        existingUser.setId(userId);
        existingUser.setName("Old Name");
        existingUser.setEmail("oldemail@test.com");

        // Mock the UserRepository to return the existing user when findById is called
        when(userRepository.findById(userId)).thenReturn(Optional.of(existingUser));

        // Mock the UserRepository to throw a DataAccessException when save is called
        when(userRepository.save(existingUser)).thenThrow(new DataAccessException("") {
        });

        // Assert that an InternalServerException is thrown when updateUserById is
        // called with the user updates
        assertThrows(InternalServerException.class, () -> userService.updateUserById(userUpdates));

        // Verify that the UserRepository methods were called as expected
        verify(userRepository, times(1)).findById(userId);
        verify(userRepository, times(1)).save(any(User.class));
    }

    /**
     * Unit test for the deleteUser method in the UserServiceImpl class.
     * It verifies that the deleteUser method successfully deletes a user.
     */
    @Test
    public void deleteUserTest() {
        // Mock the UserRepository to return true when existsById is called
        when(userRepository.existsById(anyInt())).thenReturn(true);

        // Mock the UserRepository to do nothing when deleteById is called
        doNothing().when(userRepository).deleteById(anyInt());

        // Call the deleteUser method
        userService.deleteUser(1);

        // Verify that deleteById was called once with the expected user ID
        verify(userRepository, times(1)).deleteById(anyInt());
    }

    /**
     * Unit test for the deleteUser method in the UserServiceImpl class.
     * It verifies that a BadRequestException is thrown when deleting a user with an
     * invalid ID.
     */
    @Test
    public void deleteUserBadRequestTest() {
        // Assert that a BadRequestException is thrown when deleteUser is called with an
        // invalid ID
        assertThrows(BadRequestException.class, () -> userService.deleteUser(-1));
    }

    /**
     * Unit test for the deleteUser method in the UserServiceImpl class.
     * It verifies that a ResourceNotFoundException is thrown when deleting a non-existing user.
     */
    @Test
    public void deleteUserNotFoundTest() {
        // Mock the UserRepository to return false when existsById is called
        when(userRepository.existsById(anyInt())).thenReturn(false);

        // Assert that a ResourceNotFoundException is thrown when deleteUser is called with a non-existing user ID
        assertThrows(ResourceNotFoundException.class, () -> userService.deleteUser(1));
    }

    /**
     * Unit test for the deleteUser method in the UserServiceImpl class.
     * It verifies that an InternalServerException is thrown when an internal server error occurs while deleting a user.
     */
    @Test
    public void deleteUserInternalServerErrorTest() {
        // Mock the UserRepository to return true when existsById is called
        when(userRepository.existsById(anyInt())).thenReturn(true);

        // Mock the UserRepository to throw a DataAccessException when deleteById is called
        doThrow(new DataAccessException("error") {}).when(userRepository).deleteById(1);

        // Assert that an InternalServerException is thrown when deleteUser is called and an internal server error occurs
        assertThrows(InternalServerException.class, () -> userService.deleteUser(1));
    }

    @Test
    public void isValidEmail_NullEmail_ReturnsFalse() {
        // Call the isValidEmail method with null
        boolean isValid = userService.isValidEmail(null);

        // Assert that isValid is false
        assertFalse(isValid);
    }

}
