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

import com.argano.productivityPulseApi.model.Meditation;
import com.argano.productivityPulseApi.service.MeditationService;

@RestController
@RequestMapping("/meditations")
public class MeditationController {

    @Autowired
    private MeditationService meditationService;

    @Autowired
    public MeditationController(MeditationService meditationService) {
        this.meditationService = meditationService;
    }

    /**
     * Creates a new meditation.
     *
     * @param meditation The meditation to create.
     * @return The response entity containing the HTTP status 201 (Created) and
     *         the location header
     */
    @PreAuthorize("hasRole('user')")
    @PostMapping
    public ResponseEntity<Meditation> createMeditation(@RequestBody Meditation meditation) {
        // Invoke the createMeditation method of the meditationService to create the
        // meditation
        Meditation createdMeditation = meditationService.createMeditation(meditation);

        // Create the URI for the newly created meditation
        URI location = URI.create("/meditations/" + createdMeditation.getId());

        // Return the response entity with HTTP status 201 (Created) and the location
        // header
        return ResponseEntity.created(location).build();
    }

    /**
     * Retrieves all meditations.
     *
     * @param page       The page number for pagination (optional, default value:
     *                   0).
     * @param pageSize   The page size for pagination (optional, default value: 10).
     * @param pomodoroId The ID of the pomodoro for filtering meditations
     *                   (optional).
     * @return The response entity containing the list of meditations and the HTTP
     *         status 200 (OK).
     */
    @PreAuthorize("hasRole('user')")
    @GetMapping
    public ResponseEntity<Page<Meditation>> getAllMeditations(
            @RequestParam(required = false, defaultValue = "0") Integer page,
            @RequestParam(required = false, defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Integer pomodoroId) {
        // Invoke the getAllMeditations method of the meditationService to retrieve all
        // meditations
        Page<Meditation> meditations = meditationService.getAllMeditations(page, pageSize, pomodoroId);

        // Return the response entity with the list of meditations and HTTP status 200
        // (OK)
        return ResponseEntity.ok(meditations);
    }

    /**
     * Retrieves a meditation by ID.
     *
     * @param id The ID of the meditation to retrieve.
     * @return The response entity containing the retrieved meditation and the HTTP
     *         status 200 (OK).
     */
    @PreAuthorize("hasRole('user')")
    @GetMapping("/{id}")
    public ResponseEntity<Meditation> getMeditationById(@PathVariable Integer id) {
        // Invoke the getMeditationById method of the meditationService to retrieve the
        // meditation
        Meditation meditation = meditationService.getMeditationById(id);

        // Return the response entity with the retrieved meditation and HTTP status 200
        // (OK)
        return new ResponseEntity<>(meditation, HttpStatus.OK);
    }

    /**
     * Updates a meditation by ID.
     *
     * @param id                The ID of the meditation to update.
     * @param meditationDetails The updated meditation details.
     * @return The response entity with the HTTP status 204 (No Content).
     */
    @PreAuthorize("hasRole('user')")
    @PatchMapping("/{id}")
    public ResponseEntity<Meditation> updateMeditation(@PathVariable Integer id,
            @RequestBody Meditation meditationDetails) {
        // Invoke the updateMeditation method of the meditationService to update the
        // meditation
        meditationService.updateMeditation(id, meditationDetails);

        // Return the response entity with the updated user and HTTP status 204 (No
        // Content)
        return ResponseEntity.noContent().build();
    }

    /**
     * Deletes a meditation by ID.
     *
     * @param id The ID of the meditation to delete.
     * @return The response entity with no content and the HTTP status 204 (No
     *         Content).
     */
    @PreAuthorize("hasRole('user')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteMeditation(@PathVariable Integer id) {
        // Invoke the deleteMeditation method of the meditationService to delete the
        // meditation
        meditationService.deleteMeditation(id);

        // Return the response entity with no content and HTTP status 204 (No Content)
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

}
