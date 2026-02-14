package com.argano.productivityPulseApi.controller;

import java.net.URI;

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

import com.argano.productivityPulseApi.model.Pomodoro;
import com.argano.productivityPulseApi.service.PomodoroService;

@RestController
@RequestMapping("/pomodoros")
public class PomodoroController {

    @Autowired
    private PomodoroService pomodoroService;

    @Autowired
    public PomodoroController(PomodoroService pomodoroService) {
        this.pomodoroService = pomodoroService;
    }

    /**
     * Creates a new pomodoro.
     *
     * @param pomodoro The pomodoro object to be created.
     * @return The response entity containing the HTTP status 201 (Created) and
     *         the location header
     */
    @PreAuthorize("hasRole('user')")
    @PostMapping
    public ResponseEntity<Pomodoro> createPomodoro(@RequestBody Pomodoro pomodoro) {
        // Invoke the createPomodoro method of the pomodoroService to create the
        // pomodoro
        Pomodoro createdPomodoro = pomodoroService.createPomodoro(pomodoro);

        // Create the URI for the newly created pomodoro
        URI location = URI.create("/pomodoros/" + createdPomodoro.getId());

        // Return the response entity with HTTP status 201 (Created) and the location
        // header
        return ResponseEntity.created(location).build();
    }

    /**
     * Retrieves a paginated list of all pomodoros.
     *
     * @param page     Optional parameter for the page number.
     * @param pageSize Optional parameter for the page size.
     * @param taskId   Optional parameter for filtering pomodoros by task ID.
     * @return The response entity containing the paginated list of pomodoros and
     *         the HTTP status 200 (OK).
     */
    @PreAuthorize("hasRole('user')")
    @GetMapping
    public ResponseEntity<Page<Pomodoro>> getAllPomodoros(
            @RequestParam(required = false, defaultValue = "0") Integer page,
            @RequestParam(required = false, defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Integer taskId) {

        // Retrieve the paginated list of pomodoros based on the provided parameters
        Page<Pomodoro> pomodoros = pomodoroService.getAllPomodoros(page, pageSize, taskId);

        // Return the response entity with the paginated list of pomodoros and HTTP
        // status 200 (OK)
        return ResponseEntity.ok(pomodoros);
    }

    /**
     * Retrieves a pomodoro by its ID.
     *
     * @param id The ID of the pomodoro to retrieve.
     * @return The response entity containing the retrieved pomodoro and the HTTP
     *         status 200 (OK).
     */
    @PreAuthorize("hasRole('user')")
    @GetMapping("/{id}")
    public ResponseEntity<Pomodoro> getPomodoroById(@PathVariable Integer id) {
        // Retrieve the pomodoro by its ID using the pomodoroService
        Pomodoro pomodoro = pomodoroService.getPomodoroById(id);

        // Return the response entity with the retrieved pomodoro and HTTP status 200
        // (OK)
        return new ResponseEntity<>(pomodoro, HttpStatus.OK);
    }

    /**
     * Updates a pomodoro by its ID.
     *
     * @param id              The ID of the pomodoro to update.
     * @param pomodoroDetails The updated pomodoro details.
     * @return The response entity with the HTTP status 204 (No Content).
     */
    @PreAuthorize("hasRole('user')")
    @PatchMapping("/{id}")
    public ResponseEntity<Pomodoro> updatePomodoro(@PathVariable Integer id, @RequestBody Pomodoro pomodoroDetails) {
        // Invoke the updatePomodoro method of the pomodoroService to update the
        // pomodoro
        pomodoroService.updatePomodoro(id, pomodoroDetails);

        // Return the response entity with the updated user and HTTP status 204 (No
        // Content)
        return ResponseEntity.noContent().build();
    }

    /**
     * Deletes a pomodoro by its ID.
     *
     * @param id The ID of the pomodoro to delete.
     * @return The response entity with no content and the HTTP status 204 (No
     *         Content).
     */
    @PreAuthorize("hasRole('user')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePomodoro(@PathVariable Integer id) {
        // Invoke the deletePomodoro method of the pomodoroService to delete the
        // pomodoro
        pomodoroService.deletePomodoro(id);

        // Return the response entity with no content and HTTP status 204 (No Content)
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

}
