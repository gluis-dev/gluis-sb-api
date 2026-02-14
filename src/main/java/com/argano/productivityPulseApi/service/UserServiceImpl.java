package com.argano.productivityPulseApi.service;

import java.util.regex.Pattern;

import org.springframework.dao.DataAccessException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.argano.productivityPulseApi.exception.BadRequestException;
import com.argano.productivityPulseApi.exception.InternalServerException;
import com.argano.productivityPulseApi.exception.ResourceNotFoundException;
import com.argano.productivityPulseApi.model.User;
import com.argano.productivityPulseApi.repository.UserRepository;

@Service
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;

    public UserServiceImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    /**
     * Creates a new user.
     *
     * @param user The user object to be created.
     * @return The created user.
     * @throws BadRequestException     if the required fields (name and email) are
     *                                 missing or if the email format is invalid.
     * @throws InternalServerException if there is an internal server error while
     *                                 saving the user.
     */
    @Override
    public User createUser(User user) {
        // Check if required fields are missing
        if (user.getName() == null || user.getEmail() == null) {
            throw new BadRequestException("Required fields are missing",
                    "Missing name or email");
        }

        // Check if the email format is valid
        if (!isValidEmail(user.getEmail())) {
            throw new BadRequestException("Invalid email format",
                    "Provided email does not match the standard format");
        }

        try {
            // Save the user in the repository
            return userRepository.save(user);
        } catch (DataAccessException e) {
            // Throw an exception if there is an internal server error
            throw new InternalServerException("An internal error occurred",
                    "Unable to create user due to a server issue");
        }
    }

    /**
     * Retrieves a page of users based on pagination and filtering parameters.
     *
     * @param page     The page number.
     * @param pageSize The number of users to be included in a page.
     * @param name     The name filter to search for users (optional).
     * @return A page of users.
     * @throws BadRequestException     if the pagination or filter parameters are
     *                                 invalid.
     * @throws InternalServerException if there is an internal server error while
     *                                 retrieving users.
     */
    @Override
    public Page<User> getAllUsers(Integer page, Integer pageSize, String name) {
        // Check if pagination or filter parameters are invalid
        if (page == null || pageSize == null || page < 0 || pageSize < 1 || (name != null && name.isEmpty())) {
            throw new BadRequestException("Invalid parameters",
                    "Invalid pagination parameters or filter parameters");
        }

        // Create a pageable object for pagination
        Pageable pageable = PageRequest.of(page, pageSize);

        try {
            if (name != null) {
                // Retrieve users based on name filter
                return userRepository.findByNameContaining(name, pageable);
            } else {
                // Retrieve all users
                return userRepository.findAll(pageable);
            }
        } catch (DataAccessException e) {
            // Throw an exception if there is an internal server error
            throw new InternalServerException("An internal error occurred",
                    "Unable to retrieve users due to a server issue");
        }
    }

    /**
     * Retrieves a user by their ID.
     *
     * @param id The ID of the user.
     * @return The user with the specified ID.
     * @throws BadRequestException       if the ID is invalid (null or
     *                                   non-positive).
     * @throws ResourceNotFoundException if the user with the specified ID does not
     *                                   exist.
     * @throws InternalServerException   if there is an internal server error while
     *                                   retrieving the user.
     */
    @Override
    public User getUserById(Integer id) {
        // Check if the ID is invalid
        if (id == null || id <= 0) {
            throw new BadRequestException("Invalid user ID", "User ID must be a positive integer");
        }

        try {
            // Retrieve the user by ID, or throw an exception if not found
            return userRepository.findById(id)
                    .orElseThrow(() -> new ResourceNotFoundException("User not found",
                            "User with ID " + id + " does not exist"));
        } catch (DataAccessException e) {
            // Throw an exception if there is an internal server error
            throw new InternalServerException("An internal error occurred",
                    "Unable to retrieve user due to a server issue");
        }
    }

    /**
     * Updates a user with the specified user updates.
     *
     * @param userUpdates The user object containing the updates.
     * @return The updated user.
     * @throws BadRequestException       if the user ID is invalid (null or
     *                                   non-positive) or if the request body is
     *                                   invalid.
     * @throws ResourceNotFoundException if the user with the specified ID does not
     *                                   exist.
     * @throws InternalServerException   if there is an internal server error while
     *                                   updating the user.
     */
    @Override
    public User updateUserById(User userUpdates) {

        // Check if the user ID is invalid
        if (userUpdates.getId() == null || userUpdates.getId() <= 0) {
            throw new BadRequestException("Invalid user ID.", "User ID must be a positive integer.");
        }

        // Check if the request body is invalid
        if (userUpdates.getName() == null && userUpdates.getEmail() == null) {
            throw new BadRequestException("Invalid request body.", "Missing name and email");
        }

        // Check if the email format is invalid
        if (userUpdates.getEmail() != null && !isValidEmail(userUpdates.getEmail())) {
            throw new BadRequestException("Invalid email format",
                    "Provided email does not match the standard format");
        }

        // Retrieve the existing user by ID, or throw an exception if not found
        User existingUser = userRepository.findById(userUpdates.getId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found",
                        "User with ID " + userUpdates.getId() + " not found"));

        try {
            // Update the user if the name is provided
            if (userUpdates.getName() != null) {
                existingUser.setName(userUpdates.getName());
            }

            // Update the user if the email is provided
            if (userUpdates.getEmail() != null) {
                existingUser.setEmail(userUpdates.getEmail());
            }

            // Save the updated user
            return userRepository.save(existingUser);
        } catch (DataAccessException e) {
            // Throw an exception if there is an internal server error
            throw new InternalServerException("An internal error occurred",
                    "Unable to update user due to a server issue");
        }
    }

    /**
     * Deletes a user with the specified user ID.
     *
     * @param userId The ID of the user to be deleted.
     * @throws BadRequestException       if the user ID is invalid (null or
     *                                   non-positive).
     * @throws ResourceNotFoundException if the user with the specified ID does not
     *                                   exist.
     * @throws InternalServerException   if there is an internal server error while
     *                                   deleting the user.
     */
    @Override
    public void deleteUser(Integer userId) {

        // Check if the user ID is invalid
        if (userId == null || userId <= 0) {
            throw new BadRequestException("Invalid user ID.", "User ID must be a positive integer.");
        }

        // Check if the user with the specified ID exists
        if (!userRepository.existsById(userId)) {
            throw new ResourceNotFoundException("User not found", "User with ID " + userId + " does not exist");
        }

        try {
            // Delete the user by ID
            userRepository.deleteById(userId);
        } catch (DataAccessException e) {
            // Throw an exception if there is an internal server error
            throw new InternalServerException("An internal error occurred",
                    "Unable to update user due to a server issue");
        }
    }

    /**
     * Validates an email address using a regular expression pattern.
     *
     * @param email The email address to be validated.
     * @return {@code true} if the email address is valid, {@code false} otherwise.
     */
    public boolean isValidEmail(String email) {
        // Regular expression pattern for email validation
        String emailRegex = "^[A-Za-z0-9+_.-]+@(.+)$";

        // Compile the pattern into a regular expression object
        Pattern pat = Pattern.compile(emailRegex);

        // Check if the email address is null
        if (email == null)
            return false;

        // Match the email address against the pattern
        return pat.matcher(email).matches();
    }

}
