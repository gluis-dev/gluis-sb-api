package com.argano.productivityPulseApi.controller;

import java.net.URI;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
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

import com.argano.productivityPulseApi.model.User;
import com.argano.productivityPulseApi.service.UserService;

@RestController
@RequestMapping("/users")
public class UserController {

    @Autowired
    private UserService userService;

    @Autowired
    public UserController(UserService userService) {
        this.userService = userService;
    }

    /**
     * Creates a new user.
     *
     * @param user The user object to be created.
     * @return The response entity containing the HTTP status 201 (Created) and
     *         the location header
     */
    @PostMapping
    public ResponseEntity<Void> createUser(@RequestBody User user) {
        // Invoke the createUser method of the userService to create the user
        User createdUser = userService.createUser(user);

        // Create the URI for the newly created user
        URI location = URI.create("/users/" + createdUser.getId());

        // Return the response entity with HTTP status 201 (Created) and the location
        // header
        return ResponseEntity.created(location).build();
    }

    /**
     * Retrieves a paginated list of users based on the provided parameters.
     *
     * @param page     Optional parameter for the page number.
     * @param pageSize Optional parameter for the page size.
     * @param name     Optional parameter for filtering users by name.
     * @return The response entity containing the paginated list of users and the
     *         HTTP status 200 (OK).
     */
    @PreAuthorize("hasRole('admin')")
    @GetMapping
    public ResponseEntity<Page<User>> getAllUsers(
            @RequestParam Optional<Integer> page,
            @RequestParam Optional<Integer> pageSize,
            @RequestParam Optional<String> name) {

        // Retrieve the paginated list of users based on the provided parameters
        Page<User> userPage = userService.getAllUsers(page.orElse(0), pageSize.orElse(10), name.orElse(null));

        // Return the response entity with the paginated list of users and HTTP status
        // 200 (OK)
        return new ResponseEntity<>(userPage, HttpStatus.OK);
    }

    /**
     * Retrieves a user by their ID.
     *
     * @param id The ID of the user to retrieve.
     * @return The response entity containing the user and the HTTP status 200 (OK).
     */
    @PreAuthorize("hasRole('user')")
    @GetMapping("/{id}")
    public ResponseEntity<User> getUserById(@PathVariable Integer id) {
        // Retrieve the user by their ID using the userService
        User user = userService.getUserById(id);

        // Return the response entity with the user and HTTP status 200 (OK)
        return ResponseEntity.ok(user);
    }

    /**
     * Updates a user by their ID with the provided user updates.
     *
     * @param id          The ID of the user to update.
     * @param userUpdates The user object containing the updates.
     * @return The response entity with the HTTP status 204 (No Content).
     */
    @PreAuthorize("hasRole('user')")
    @PatchMapping("/{id}")
    public ResponseEntity<User> updateUserById(@PathVariable("id") Integer id, @RequestBody User userUpdates) {
        // Set the ID of the userUpdates object to match the path variable ID
        userUpdates.setId(id);

        // Update the user by their ID using the userService
        userService.updateUserById(userUpdates);

        // Return the response entity with the updated user and HTTP status 204 (No
        // Content)
        return ResponseEntity.noContent().build();
    }

    /**
     * Deletes a user by their ID.
     *
     * @param id The ID of the user to delete.
     * @return The response entity with no content and the HTTP status 204 (No
     *         Content).
     */
    @PreAuthorize("hasRole('user')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable("id") Integer id) {
        // Delete the user by their ID using the userService
        userService.deleteUser(id);

        // Return the response entity with no content and HTTP status 204 (No Content)
        return ResponseEntity.noContent().build();
    }

}
