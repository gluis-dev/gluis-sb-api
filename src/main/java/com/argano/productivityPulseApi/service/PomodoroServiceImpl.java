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
import com.argano.productivityPulseApi.model.Pomodoro;
import com.argano.productivityPulseApi.repository.PomodoroRepository;
import com.argano.productivityPulseApi.repository.TaskRepository;

@Service
public class PomodoroServiceImpl implements PomodoroService {

    private final PomodoroRepository pomodoroRepository;
    private final TaskRepository taskRepository;

    @Autowired
    public PomodoroServiceImpl(PomodoroRepository pomodoroRepository, TaskRepository taskRepository) {
        this.pomodoroRepository = pomodoroRepository;
        this.taskRepository = taskRepository;
    }

    /**
     * Creates a new Pomodoro.
     *
     * @param pomodoro The Pomodoro object to be created.
     * @return The created Pomodoro.
     * @throws BadRequestException       if the required fields (duration,
     *                                   breakDuration, or taskId) are missing.
     * @throws ResourceNotFoundException if the task with the specified ID does not
     *                                   exist.
     * @throws InternalServerException   if there is an internal server error while
     *                                   creating the Pomodoro.
     */
    public Pomodoro createPomodoro(Pomodoro pomodoro) {
        try {
            // Check if required fields are missing
            if (pomodoro.getDuration() == null || pomodoro.getBreakDuration() == null || pomodoro.getTask() == null) {
                throw new BadRequestException("Required fields are missing",
                        "Missing duration, breakDuration, or taskId");
            }

            // Get the task ID from the Pomodoro object
            Integer taskId = pomodoro.getTask().getId();

            // Check if the task ID is null or if the task with the specified ID does not
            // exist
            if (taskId == null || !taskRepository.existsById(taskId)) {
                throw new ResourceNotFoundException("Task not found",
                        "Task with ID " + taskId + " does not exist");
            }

            // Save the Pomodoro in the repository
            return pomodoroRepository.save(pomodoro);
        } catch (BadRequestException | ResourceNotFoundException e) {
            // Re-throw the BadRequestException or ResourceNotFoundException
            throw e;
        } catch (DataAccessException e) {
            // Throw an exception if there is an internal server error
            throw new InternalServerException("An internal error occurred",
                    "Unable to create pomodoro due to a server issue");
        }
    }

    /**
     * Retrieves a page of Pomodoros based on pagination and filtering parameters.
     *
     * @param page     The page number.
     * @param pageSize The number of Pomodoros to be included in a page.
     * @param taskId   The ID of the task to filter Pomodoros (optional).
     * @return A page of Pomodoros.
     * @throws BadRequestException     if the pagination parameters are invalid or
     *                                 if the task ID is invalid or the task does
     *                                 not exist.
     * @throws InternalServerException if there is an internal server error while
     *                                 retrieving Pomodoros.
     */
    public Page<Pomodoro> getAllPomodoros(Integer page, Integer pageSize, Integer taskId) {
        try {
            // Check if pagination parameters are invalid
            if (page != null && page < 0 || pageSize != null && pageSize <= 0) {
                throw new BadRequestException("Invalid parameters", "Invalid pagination parameters");
            }

            // Create a pageable object for pagination
            Pageable pageable = PageRequest.of(page, pageSize);

            if (taskId != null) {
                // Check if the task ID is invalid or if the task does not exist
                if (taskId <= 0 || !taskRepository.existsById(taskId)) {
                    throw new BadRequestException("Invalid parameters", "Invalid task ID or task does not exist");
                }

                // Retrieve Pomodoros by task ID and pageable
                return pomodoroRepository.findByTaskId(taskId, pageable);
            } else {
                // Retrieve all Pomodoros
                return pomodoroRepository.findAll(pageable);
            }
        } catch (BadRequestException e) {
            // Re-throw the BadRequestException
            throw e;
        } catch (DataAccessException e) {
            // Throw an exception if there is an internal server error
            throw new InternalServerException("An internal error occurred",
                    "Unable to retrieve pomodoros due to a server issue");
        }
    }

    /**
     * Retrieves a Pomodoro by its ID.
     *
     * @param id The ID of the Pomodoro.
     * @return The Pomodoro with the specified ID.
     * @throws BadRequestException       if the ID is invalid (non-positive).
     * @throws ResourceNotFoundException if the Pomodoro with the specified ID does
     *                                   not exist.
     * @throws InternalServerException   if there is an internal server error while
     *                                   retrieving the Pomodoro.
     */
    public Pomodoro getPomodoroById(Integer id) {
        try {
            // Check if the ID is invalid
            if (id <= 0) {
                throw new BadRequestException("Invalid pomodoro ID", "Pomodoro ID must be a positive integer");
            }

            // Retrieve the Pomodoro by ID, or throw an exception if not found
            return pomodoroRepository.findById(id)
                    .orElseThrow(() -> new ResourceNotFoundException("Pomodoro not found",
                            "Pomodoro with ID " + id + " does not exist"));
        } catch (BadRequestException | ResourceNotFoundException e) {
            // Re-throw the BadRequestException or ResourceNotFoundException
            throw e;
        } catch (DataAccessException e) {
            // Throw an exception if there is an internal server error
            throw new InternalServerException("An internal error occurred",
                    "Unable to retrieve pomodoro due to a server issue");
        }
    }

    /**
     * Updates a Pomodoro with the specified ID and Pomodoro details.
     *
     * @param id              The ID of the Pomodoro to be updated.
     * @param pomodoroDetails The Pomodoro object containing the updates.
     * @return The updated Pomodoro.
     * @throws BadRequestException       if the Pomodoro ID or duration/break
     *                                   duration is invalid.
     * @throws ResourceNotFoundException if the Pomodoro with the specified ID does
     *                                   not exist.
     * @throws InternalServerException   if there is an internal server error while
     *                                   updating the Pomodoro.
     */
    public Pomodoro updatePomodoro(Integer id, Pomodoro pomodoroDetails) {
        try {
            // Check if the Pomodoro ID is invalid
            if (id <= 0) {
                throw new BadRequestException("Invalid pomodoro ID", "Pomodoro ID must be a positive integer");
            }

            // Check if the duration is invalid
            if (pomodoroDetails.getDuration() != null && pomodoroDetails.getDuration() <= 0) {
                throw new BadRequestException("Invalid duration", "Duration must be a positive integer");
            }

            // Check if the break duration is invalid
            if (pomodoroDetails.getBreakDuration() != null && pomodoroDetails.getBreakDuration() <= 0) {
                throw new BadRequestException("Invalid break duration", "Break duration must be a positive integer");
            }

            // Retrieve the existing Pomodoro by ID, or throw an exception if not found
            Pomodoro pomodoro = getPomodoroById(id);

            // Update the Pomodoro if the duration is provided
            if (pomodoroDetails.getDuration() != null) {
                pomodoro.setDuration(pomodoroDetails.getDuration());
            }

            // Update the Pomodoro if the break duration is provided
            if (pomodoroDetails.getBreakDuration() != null) {
                pomodoro.setBreakDuration(pomodoroDetails.getBreakDuration());
            }

            // Save the updated Pomodoro
            return pomodoroRepository.save(pomodoro);
        } catch (BadRequestException | ResourceNotFoundException e) {
            // Re-throw the BadRequestException or ResourceNotFoundException
            throw e;
        } catch (DataAccessException e) {
            // Throw an exception if there is an internal server error
            throw new InternalServerException("An internal error occurred",
                    "Unable to update pomodoro due to a server issue");
        }
    }

    /**
     * Deletes a Pomodoro with the specified ID.
     *
     * @param id The ID of the Pomodoro to be deleted.
     * @throws BadRequestException       if the Pomodoro ID is invalid
     *                                   (non-positive).
     * @throws ResourceNotFoundException if the Pomodoro with the specified ID does
     *                                   not exist.
     * @throws InternalServerException   if there is an internal server error while
     *                                   deleting the Pomodoro.
     */
    public void deletePomodoro(Integer id) {
        try {
            // Check if the Pomodoro ID is invalid
            if (id <= 0) {
                throw new BadRequestException("Invalid pomodoro ID", "Pomodoro ID must be a positive integer");
            }

            // Retrieve the Pomodoro by ID, or throw an exception if not found
            Pomodoro pomodoro = getPomodoroById(id);

            // Delete the Pomodoro from the repository
            pomodoroRepository.delete(pomodoro);
        } catch (BadRequestException | ResourceNotFoundException e) {
            // Re-throw the BadRequestException or ResourceNotFoundException
            throw e;
        } catch (DataAccessException e) {
            // Throw an exception if there is an internal server error
            throw new InternalServerException("An internal error occurred",
                    "Unable to delete pomodoro due to a server issue");
        }
    }

}
