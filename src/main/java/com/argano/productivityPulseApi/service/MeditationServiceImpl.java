package com.argano.productivityPulseApi.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.argano.productivityPulseApi.exception.BadRequestException;
import com.argano.productivityPulseApi.exception.InternalServerException;
import com.argano.productivityPulseApi.exception.ResourceNotFoundException;
import com.argano.productivityPulseApi.model.Meditation;
import com.argano.productivityPulseApi.repository.MeditationRepository;
import com.argano.productivityPulseApi.repository.PomodoroRepository;

@Service
public class MeditationServiceImpl implements MeditationService {

    private final MeditationRepository meditationRepository;
    private final PomodoroRepository pomodoroRepository;

    @Autowired
    public MeditationServiceImpl(MeditationRepository meditationRepository, PomodoroRepository pomodoroRepository) {
        this.meditationRepository = meditationRepository;
        this.pomodoroRepository = pomodoroRepository;
    }

    /**
     * Creates a new Meditation.
     *
     * @param meditation The Meditation object to be created.
     * @return The created Meditation.
     * @throws BadRequestException       if the required fields (duration, type, or
     *                                   pomodoroId) are missing.
     * @throws ResourceNotFoundException if the Pomodoro with the specified ID does
     *                                   not exist.
     * @throws InternalServerException   if there is an internal server error while
     *                                   creating the Meditation.
     */
    public Meditation createMeditation(Meditation meditation) {
        try {
            // Check if required fields are missing
            if (meditation.getDuration() == null || meditation.getType() == null || meditation.getPomodoro() == null) {
                throw new BadRequestException("Required fields are missing",
                        "Missing duration, type, or pomodoroId");
            }

            // Get the pomodoro ID from the Meditation object
            Integer pomodoroId = meditation.getPomodoro().getId();

            // Check if the pomodoro ID is null or if the pomodoro with the specified ID
            // does not exist
            if (pomodoroId == null || !pomodoroRepository.existsById(pomodoroId)) {
                throw new ResourceNotFoundException("Pomodoro not found",
                        "Pomodoro with ID " + pomodoroId + " does not exist");
            }

            // Save the Meditation in the repository
            return meditationRepository.save(meditation);
        } catch (BadRequestException | ResourceNotFoundException e) {
            // Re-throw the BadRequestException or ResourceNotFoundException
            throw e;
        } catch (DataAccessException e) {
            // Throw an exception if there is an internal server error
            throw new InternalServerException("An internal error occurred",
                    "Unable to create meditation due to a server issue");
        }
    }

    /**
     * Retrieves a page of Meditations based on pagination and filtering parameters.
     *
     * @param page       The page number.
     * @param pageSize   The number of Meditations to be included in a page.
     * @param pomodoroId The ID of the Pomodoro to filter Meditations (optional).
     * @return A page of Meditations.
     * @throws BadRequestException     if the pagination parameters are invalid or
     *                                 if the Pomodoro ID is invalid or the Pomodoro
     *                                 does not exist.
     * @throws InternalServerException if there is an internal server error while
     *                                 retrieving Meditations.
     */
    public Page<Meditation> getAllMeditations(Integer page, Integer pageSize, Integer pomodoroId) {
        try {
            // Check if pagination parameters are invalid
            if (page != null && page < 0 || pageSize != null && pageSize <= 0) {
                throw new BadRequestException("Invalid parameters", "Invalid pagination parameters");
            }

            // Create a pageable object for pagination
            Pageable pageable = PageRequest.of(page, pageSize);

            if (pomodoroId != null) {
                // Check if the Pomodoro ID is invalid
                if (pomodoroId <= 0) {
                    throw new BadRequestException("Invalid parameters", "Pomodoro ID must be a positive integer");
                }

                // Check if the Pomodoro with the specified ID exists
                if (!pomodoroRepository.existsById(pomodoroId)) {
                    throw new ResourceNotFoundException("Pomodoro not found",
                            "Pomodoro with ID " + pomodoroId + " does not exist");
                }

                // Retrieve Meditations by Pomodoro ID and pageable
                return meditationRepository.findByPomodoroId(pomodoroId, pageable);
            } else {
                // Retrieve all Meditations
                return meditationRepository.findAll(pageable);
            }
        } catch (BadRequestException e) {
            // Re-throw the BadRequestException
            throw e;
        } catch (DataAccessException e) {
            // Throw an exception if there is an internal server error
            throw new InternalServerException("An internal error occurred",
                    "Unable to retrieve meditations due to a server issue");
        }
    }

    /**
     * Retrieves a Meditation by its ID.
     *
     * @param id The ID of the Meditation.
     * @return The Meditation with the specified ID.
     * @throws BadRequestException       if the ID is invalid (non-positive).
     * @throws ResourceNotFoundException if the Meditation with the specified ID
     *                                   does not exist.
     * @throws InternalServerException   if there is an internal server error while
     *                                   retrieving the Meditation.
     */
    public Meditation getMeditationById(Integer id) {
        try {
            // Check if the ID is invalid
            if (id <= 0) {
                throw new BadRequestException("Invalid meditation ID", "Meditation ID must be a positive integer");
            }

            // Retrieve the Meditation by ID, or throw an exception if not found
            return meditationRepository.findById(id)
                    .orElseThrow(() -> new ResourceNotFoundException("Meditation not found",
                            "Meditation with ID " + id + " does does not exist"));
        } catch (BadRequestException | ResourceNotFoundException e) {
            // Re-throw the BadRequestException or ResourceNotFoundException
            throw e;
        } catch (DataAccessException e) {
            // Throw an exception if there is an internal server error
            throw new InternalServerException("An internal error occurred",
                    "Unable to retrieve meditation due to a server issue");
        }
    }

    /**
     * Updates a Meditation with the specified ID and Meditation details.
     *
     * @param id                The ID of the Meditation to be updated.
     * @param meditationDetails The Meditation object containing the updates.
     * @return The updated Meditation.
     * @throws BadRequestException       if the Meditation ID or duration is
     *                                   invalid.
     * @throws ResourceNotFoundException if the Meditation with the specified ID
     *                                   does not exist.
     * @throws InternalServerException   if there is an internal server error while
     *                                   updating the Meditation.
     */
    public Meditation updateMeditation(Integer id, Meditation meditationDetails) {
        try {
            // Check if the Meditation ID is invalid
            if (id <= 0) {
                throw new BadRequestException("Invalid meditation ID", "Meditation ID must be a positive integer");
            }

            // Check if the duration is invalid
            if (meditationDetails.getDuration() != null && meditationDetails.getDuration() <= 0) {
                throw new BadRequestException("Invalid field", "Duration must be a positive integer");
            }

            // Retrieve the existing Meditation by ID, or throw an exception if not found
            Meditation meditation = getMeditationById(id);

            // Update the Meditation if the duration is provided
            if (meditationDetails.getDuration() != null) {
                meditation.setDuration(meditationDetails.getDuration());
            }

            // Update the Meditation if the type is provided
            if (meditationDetails.getType() != null) {
                meditation.setType(meditationDetails.getType());
            }

            // Save the updated Meditation
            return meditationRepository.save(meditation);
        } catch (BadRequestException | ResourceNotFoundException e) {
            // Re-throw the BadRequestException or ResourceNotFoundException
            throw e;
        } catch (DataAccessException e) {
            // Throw an exception if there is an internal server error
            throw new InternalServerException("An internal error occurred",
                    "Unable to update meditation due to a server issue");
        }
    }

    /**
     * Deletes a Meditation with the specified ID.
     *
     * @param id The ID of the Meditation to be deleted.
     * @throws BadRequestException       if the Meditation ID is invalid
     *                                   (non-positive).
     * @throws ResourceNotFoundException if the Meditation with the specified ID
     *                                   does not exist.
     * @throws InternalServerException   if there is an internal server error while
     *                                   deleting the Meditation.
     */
    public void deleteMeditation(Integer id) {
        try {
            // Check if the Meditation ID is invalid
            if (id <= 0) {
                throw new BadRequestException("Invalid meditation ID", "Meditation ID must be a positive integer");
            }

            // Retrieve the Meditation by ID, or throw an exception if not found
            Meditation meditation = getMeditationById(id);

            // Delete the Meditation from the repository
            meditationRepository.delete(meditation);
        } catch (BadRequestException | ResourceNotFoundException e) {
            // Re-throw the BadRequestException or ResourceNotFoundException
            throw e;
        } catch (DataAccessException e) {
            // Throw an exception if there is an internal server error
            throw new InternalServerException("An internal error occurred",
                    "Unable to delete meditation due to a server issue");
        }
    }

}
