package com.argano.productivityPulseAPI.service;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.fail;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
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
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataAccessException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import com.argano.productivityPulseApi.exception.BadRequestException;
import com.argano.productivityPulseApi.exception.InternalServerException;
import com.argano.productivityPulseApi.exception.ResourceNotFoundException;
import com.argano.productivityPulseApi.model.Pomodoro;
import com.argano.productivityPulseApi.model.Task;
import com.argano.productivityPulseApi.repository.PomodoroRepository;
import com.argano.productivityPulseApi.repository.TaskRepository;
import com.argano.productivityPulseApi.service.PomodoroServiceImpl;

@ExtendWith(MockitoExtension.class)
public class PomodoroServiceTest {

    @Mock
    private PomodoroRepository pomodoroRepository;

    @Mock
    private TaskRepository taskRepository;

    @InjectMocks
    private PomodoroServiceImpl pomodoroService;

    private Pomodoro pomodoro;
    private Pomodoro updatedPomodoro;

    @BeforeEach
    public void setUp() {
        pomodoro = new Pomodoro();
        pomodoro.setId(1);
        pomodoro.setDuration(25);
        pomodoro.setBreakDuration(5);

        updatedPomodoro = new Pomodoro();
        updatedPomodoro.setId(1);
        updatedPomodoro.setDuration(30);
        updatedPomodoro.setBreakDuration(10);
    }

    /**
     * Unit test for the createPomodoro method in the PomodoroServiceImpl class.
     * It verifies the behavior when creating a new pomodoro.
     */
    @Test
    public void createPomodoroTest() {
        // Create a task for the pomodoro
        Task task = new Task();
        task.setId(1);

        // Create a pomodoro object
        Pomodoro pomodoro = new Pomodoro();
        pomodoro.setDuration(50);
        pomodoro.setBreakDuration(10);
        pomodoro.setTask(task);

        // Configure the taskRepository to return true when existsById is called
        when(taskRepository.existsById(any(Integer.class))).thenReturn(true);

        // Configure the pomodoroRepository to return the pomodoro object when save is
        // called
        when(pomodoroRepository.save(any(Pomodoro.class))).thenReturn(pomodoro);

        // Call the createPomodoro method with the pomodoro object
        Pomodoro result = pomodoroService.createPomodoro(pomodoro);

        // Assert that the returned result matches the original pomodoro object
        assertEquals(pomodoro, result);

        // Verify that the save method in pomodoroRepository was called once
        verify(pomodoroRepository, times(1)).save(any(Pomodoro.class));
    }

    /**
     * Unit test for the createPomodoro method in the PomodoroServiceImpl class.
     * It verifies the behavior when creating a new pomodoro with missing fields.
     */
    @Test
    public void createPomodoroMissingFieldsTest() {
        // Create a pomodoro object with missing fields
        Pomodoro pomodoro = new Pomodoro();
        pomodoro.setDuration(null);
        pomodoro.setBreakDuration(null);
        pomodoro.setTask(null);

        try {
            // Call the createPomodoro method with the pomodoro object
            pomodoroService.createPomodoro(pomodoro);
            // If the expected BadRequestException is not thrown, fail the test
            fail("Expected BadRequestException to be thrown");
        } catch (BadRequestException e) {
            // Assert that the exception message matches the expected message
            assertThat(e.getMessage(), is("Required fields are missing"));
        }

        // Verify that the save method in pomodoroRepository was never called
        verify(pomodoroRepository, never()).save(any(Pomodoro.class));
    }

    /**
     * Unit test for the createPomodoro method in the PomodoroServiceImpl class.
     * It verifies the behavior when creating a new pomodoro with a task that is not
     * found.
     */
    @Test
    public void createPomodoroTaskNotFoundTest() {
        // Create a task object with an ID
        Task task = new Task();
        task.setId(1);

        // Create a pomodoro object with the task and other required fields
        Pomodoro pomodoro = new Pomodoro();
        pomodoro.setDuration(50);
        pomodoro.setBreakDuration(10);
        pomodoro.setTask(task);

        // Mock the behavior of taskRepository.existsById to return false, indicating
        // the task is not found
        when(taskRepository.existsById(any(Integer.class))).thenReturn(false);

        try {
            // Call the createPomodoro method with the pomodoro object
            pomodoroService.createPomodoro(pomodoro);
            // If the expected ResourceNotFoundException is not thrown, fail the test
            fail("Expected ResourceNotFoundException to be thrown");
        } catch (ResourceNotFoundException e) {
            // Assert that the exception message matches the expected message
            assertThat(e.getMessage(), is("Task not found"));
        }

        // Verify that the save method in pomodoroRepository was never called
        verify(pomodoroRepository, never()).save(any(Pomodoro.class));
    }

    /**
     * Unit test for the createPomodoro method in the PomodoroServiceImpl class.
     * It verifies the behavior when an internal server error occurs during pomodoro
     * creation.
     */
    @Test
    public void createPomodoroInternalServerErrorTest() {
        // Define the duration, break duration, and task ID for the pomodoro
        Integer duration = 25;
        Integer breakDuration = 5;
        Integer taskId = 1;

        // Create a task object with the specified task ID
        Task task = new Task();
        task.setId(taskId);

        // Create a pomodoro object with the duration, break duration, and task
        Pomodoro pomodoro = new Pomodoro();
        pomodoro.setDuration(duration);
        pomodoro.setBreakDuration(breakDuration);
        pomodoro.setTask(task);

        // Mock the behavior of taskRepository.existsById to return true, indicating the
        // task exists
        when(taskRepository.existsById(taskId)).thenReturn(true);
        // Mock the behavior of pomodoroRepository.save to throw a DataAccessException,
        // simulating an internal server error
        when(pomodoroRepository.save(any(Pomodoro.class))).thenThrow(new DataAccessException("") {
        });

        // Assert that an InternalServerException is thrown when attempting to create
        // the pomodoro
        assertThrows(InternalServerException.class, () -> pomodoroService.createPomodoro(pomodoro));

        // Verify that the existsById method in taskRepository was called once with the
        // specified task ID
        verify(taskRepository, times(1)).existsById(taskId);
        // Verify that the save method in pomodoroRepository was called once with any
        // pomodoro object
        verify(pomodoroRepository, times(1)).save(any(Pomodoro.class));
    }

    /**
     * Unit test for the getAllPomodoros method in the PomodoroServiceImpl class.
     * It verifies the behavior of retrieving all pomodoros without filtering by
     * task.
     */
    @Test
    public void getAllPomodorosTest() {
        // Define the page number, page size, and task ID for retrieving pomodoros
        int page = 0;
        int pageSize = 10;
        Integer taskId = null;

        // Create a pomodoro object with the specified ID, duration, and break duration
        Pomodoro pomodoro = new Pomodoro();
        pomodoro.setId(1);
        pomodoro.setDuration(50);
        pomodoro.setBreakDuration(10);

        // Create a list of pomodoros and add the previously created pomodoro
        List<Pomodoro> pomodoroList = new ArrayList<>();
        pomodoroList.add(pomodoro);

        // Create a page of pomodoros using the pomodoro list
        Page<Pomodoro> pomodoroPage = new PageImpl<>(pomodoroList);

        // Mock the behavior of pomodoroRepository.findAll to return the pomodoro page
        when(pomodoroRepository.findAll(any(Pageable.class))).thenReturn(pomodoroPage);

        // Call the getAllPomodoros method with the specified page, page size, and task
        // ID
        Page<Pomodoro> result = pomodoroService.getAllPomodoros(page, pageSize, taskId);

        // Assert that the returned page of pomodoros is equal to the expected pomodoro
        // page
        assertEquals(pomodoroPage, result);
        // Verify that the findAll method in pomodoroRepository was called once with any
        // Pageable object
        verify(pomodoroRepository, times(1)).findAll(any(Pageable.class));
    }

    /**
     * Unit test for the getAllPomodoros method in the PomodoroServiceImpl class.
     * It verifies that the correct repository method is called when a taskId is
     * provided.
     */
    @Test
    public void getAllPomodorosCallsFindByTaskId() {
        // Define a taskId to use for the test
        Integer taskId = 1;

        // Define pagination parameters
        Integer page = 0;
        Integer pageSize = 10;

        // Create a pageable object
        Pageable pageable = PageRequest.of(page, pageSize);

        // Create a list of Pomodoros
        List<Pomodoro> pomodoros = Arrays.asList(new Pomodoro(), new Pomodoro());

        // Create a page of Pomodoros
        Page<Pomodoro> pomodoroPage = new PageImpl<>(pomodoros, pageable, pomodoros.size());

        // Set up the taskRepository mock to return true when existsById is called
        when(taskRepository.existsById(taskId)).thenReturn(true);

        // Set up the pomodoroRepository mock to return the page when findByTaskId is
        // called
        when(pomodoroRepository.findByTaskId(taskId, pageable)).thenReturn(pomodoroPage);

        // Call the getAllPomodoros method with the taskId
        Page<Pomodoro> result = pomodoroService.getAllPomodoros(page, pageSize, taskId);

        // Assert that the returned page matches the expected page
        assertEquals(pomodoroPage, result);

        // Verify that findByTaskId was called on the pomodoroRepository mock
        verify(pomodoroRepository, times(1)).findByTaskId(taskId, pageable);
    }

    /**
     * Unit test for the getAllPomodoros method in the PomodoroServiceImpl class.
     * It verifies the behavior of retrieving all pomodoros with invalid parameters.
     */
    @Test
    public void getAllPomodorosInvalidParametersTest() {
        // Define the invalid page number, page size, and task ID for retrieving
        // pomodoros
        int page = -1;
        int pageSize = 10;
        Integer taskId = null;

        try {
            // Call the getAllPomodoros method with the invalid parameters and expect a
            // BadRequestException
            pomodoroService.getAllPomodoros(page, pageSize, taskId);
            fail("Expected BadRequestException to be thrown");
        } catch (BadRequestException e) {
            // Assert that the exception message is equal to the expected error message
            assertThat(e.getMessage(), is("Invalid parameters"));
        }

        // Verify that the findAll method in pomodoroRepository was never called with
        // any Pageable object
        verify(pomodoroRepository, never()).findAll(any(Pageable.class));
    }

    /**
     * Unit test for the getAllPomodoros method in the PomodoroServiceImpl class.
     * It verifies the behavior of retrieving all pomodoros with an invalid task ID.
     */
    @Test
    public void getAllPomodorosInvalidTaskIdTest() {
        // Define the page number, page size, and an invalid task ID for retrieving
        // pomodoros
        int page = 0;
        int pageSize = 10;
        Integer taskId = 999;

        // Mock that the task with the specified task ID does not exist
        when(taskRepository.existsById(any(Integer.class))).thenReturn(false);

        try {
            // Call the getAllPomodoros method with the invalid task ID and expect a
            // BadRequestException
            pomodoroService.getAllPomodoros(page, pageSize, taskId);
            fail("Expected BadRequestException to be thrown");
        } catch (BadRequestException e) {
            // Assert that the exception message is equal to the expected error message
            assertThat(e.getMessage(), is("Invalid parameters"));
        }

        // Verify that the findAll method in pomodoroRepository was never called with
        // any Pageable object
        verify(pomodoroRepository, never()).findAll(any(Pageable.class));
    }

    /**
     * Unit test for the getAllPomodoros method in the PomodoroServiceImpl class.
     * It verifies the behavior of retrieving all pomodoros with an internal server
     * error and without specifying a task ID.
     */
    @Test
    public void getAllPomodorosInternalServerErrorWithoutTaskIdTest() {
        // Define the page number, page size, and mock an internal server error when
        // retrieving all pomodoros
        Integer page = 0;
        Integer pageSize = 10;
        when(pomodoroRepository.findAll(any(Pageable.class))).thenThrow(new DataAccessException("") {
        });

        // Call the getAllPomodoros method without specifying a task ID and expect an
        // InternalServerException
        assertThrows(InternalServerException.class, () -> pomodoroService.getAllPomodoros(page, pageSize, null));

        // Verify that the findAll method in pomodoroRepository was called once with any
        // Pageable object
        verify(pomodoroRepository, times(1)).findAll(any(Pageable.class));
    }

    /**
     * Unit test for the getAllPomodoros method in the PomodoroServiceImpl class.
     * It verifies the behavior of retrieving all pomodoros with an internal server
     * error and a specified task ID.
     */
    @Test
    public void getAllPomodorosInternalServerErrorTest() {
        // Define the page number, page size, and task ID
        Integer page = 0;
        Integer pageSize = 10;
        Integer taskId = 1;

        // Mock the existence of the task ID and an internal server error when
        // retrieving pomodoros by task ID
        when(taskRepository.existsById(taskId)).thenReturn(true);
        when(pomodoroRepository.findByTaskId(eq(taskId), any(Pageable.class))).thenThrow(new DataAccessException("") {
        });

        // Call the getAllPomodoros method with the specified task ID and expect an
        // InternalServerException
        assertThrows(InternalServerException.class, () -> pomodoroService.getAllPomodoros(page, pageSize, taskId));

        // Verify that the existsById method in taskRepository was called once with the
        // specified task ID,
        // and the findByTaskId method in pomodoroRepository was called once with the
        // specified task ID and any Pageable object
        verify(taskRepository, times(1)).existsById(taskId);
        verify(pomodoroRepository, times(1)).findByTaskId(eq(taskId), any(Pageable.class));
    }

    /**
     * Unit test for the getPomodoroById method in the PomodoroServiceImpl class.
     * It verifies the behavior of retrieving a pomodoro by ID.
     */
    @Test
    public void getPomodoroByIdTest() {
        // Mock the retrieval of a pomodoro by ID
        when(pomodoroRepository.findById(anyInt())).thenReturn(Optional.of(pomodoro));

        // Call the getPomodoroById method with a specific ID
        Pomodoro result = pomodoroService.getPomodoroById(1);

        // Assert that the returned pomodoro has the expected duration and break duration
        assertEquals(pomodoro.getDuration(), result.getDuration());
        assertEquals(pomodoro.getBreakDuration(), result.getBreakDuration());
    }

    /**
     * Unit test for the getPomodoroById method in the PomodoroServiceImpl class.
     * It verifies the behavior when providing an invalid pomodoro ID.
     */
    @Test
    public void getPomodoroByIdInvalidIdTest() {
        // Set an invalid pomodoro ID
        int id = -1;

        try {
            // Call the getPomodoroById method with an invalid ID
            pomodoroService.getPomodoroById(id);
            fail("Expected BadRequestException to be thrown");
        } catch (BadRequestException e) {
            // Assert that a BadRequestException is thrown with the expected error message
            assertThat(e.getMessage(), is("Invalid pomodoro ID"));
        }

        // Assert that the pomodoro repository is never called to find a pomodoro by ID
        verify(pomodoroRepository, never()).findById(anyInt());
    }

    /**
     * Unit test for the getPomodoroById method in the PomodoroServiceImpl class.
     * It verifies the behavior when the requested pomodoro is not found.
     */
    @Test
    public void getPomodoroByIdNotFoundExceptionTest() {
        // Set a non-existent pomodoro ID
        int id = 999;

        // Mock the pomodoro repository to return an empty optional when finding by ID
        when(pomodoroRepository.findById(anyInt())).thenReturn(Optional.empty());

        try {
            // Call the getPomodoroById method with the non-existent ID
            pomodoroService.getPomodoroById(id);
            fail("Expected ResourceNotFoundException to be thrown");
        } catch (ResourceNotFoundException e) {
            // Assert that a ResourceNotFoundException is thrown with the expected error
            // message
            assertThat(e.getMessage(), is("Pomodoro not found"));
        }

        // Assert that the pomodoro repository is called once to find a pomodoro by ID
        verify(pomodoroRepository, times(1)).findById(anyInt());
    }

    /**
     * Unit test for the getPomodoroById method in the PomodoroServiceImpl class.
     * It verifies the behavior when an internal server error occurs.
     */
    @Test
    public void getPomodoroByIdInternalServerErrorTest() {
        // Set an existing pomodoro ID
        Integer pomodoroId = 1;

        // Mock the pomodoro repository to throw a DataAccessException when finding by
        // ID
        when(pomodoroRepository.findById(pomodoroId)).thenThrow(new DataAccessException("") {
        });

        assertThrows(InternalServerException.class, () -> {
            // Call the getPomodoroById method and expect an InternalServerException to be
            // thrown
            pomodoroService.getPomodoroById(pomodoroId);
        });

        // Assert that the pomodoro repository is called once to find a pomodoro by ID
        verify(pomodoroRepository, times(1)).findById(pomodoroId);
    }

    /**
     * Unit test for the updatePomodoro method in the PomodoroServiceImpl class.
     * It verifies the behavior of updating a pomodoro.
     */
    @Test
    public void updatePomodoroTest() {
        // Mock the pomodoro repository to return an existing pomodoro and the updated pomodoro
        when(pomodoroRepository.findById(anyInt())).thenReturn(Optional.of(pomodoro));
        when(pomodoroRepository.save(any(Pomodoro.class))).thenReturn(updatedPomodoro);

        // Call the updatePomodoro method with the pomodoro ID and the updated pomodoro
        Pomodoro result = pomodoroService.updatePomodoro(1, updatedPomodoro);

        // Assert that the returned pomodoro matches the updated pomodoro in duration and break duration
        assertEquals(updatedPomodoro.getDuration(), result.getDuration());
        assertEquals(updatedPomodoro.getBreakDuration(), result.getBreakDuration());
    }

    /**
     * Unit test for the updatePomodoro method in the PomodoroServiceImpl class.
     * It verifies the behavior when an invalid pomodoro ID is provided.
     */
    @Test
    public void updatePomodoroInvalidIdTest() {
        int id = -1;

        // Call the updatePomodoro method with an invalid pomodoro ID and the updated
        // pomodoro
        try {
            pomodoroService.updatePomodoro(id, updatedPomodoro);
            fail("Expected BadRequestException to be thrown");
        } catch (BadRequestException e) {
            assertThat(e.getMessage(), is("Invalid pomodoro ID"));
        }

        // Assert that the pomodoro repository's findById method is never called
        verify(pomodoroRepository, never()).findById(anyInt());
    }

    /**
     * Unit test for the updatePomodoro method in the PomodoroServiceImpl class.
     * It verifies the behavior when an invalid duration is provided.
     */
    @Test
    public void updatePomodoroInvalidDurationTest() {
        updatedPomodoro.setDuration(-1);

        // Call the updatePomodoro method with an invalid duration in the updated
        // pomodoro
        try {
            pomodoroService.updatePomodoro(1, updatedPomodoro);
            fail("Expected BadRequestException to be thrown");
        } catch (BadRequestException e) {
            assertThat(e.getMessage(), is("Invalid duration"));
        }

        // Assert that the pomodoro repository's save method is never called
        verify(pomodoroRepository, never()).save(any(Pomodoro.class));
    }

    /**
     * Unit test for the updatePomodoro method in the PomodoroServiceImpl class.
     * It verifies the behavior when an invalid break duration is provided.
     */
    @Test
    public void updatePomodoroInvalidBreakDurationTest() {
        updatedPomodoro.setBreakDuration(-1);

        // Call the updatePomodoro method with an invalid break duration in the updated
        // pomodoro
        try {
            pomodoroService.updatePomodoro(1, updatedPomodoro);
            fail("Expected BadRequestException to be thrown");
        } catch (BadRequestException e) {
            assertThat(e.getMessage(), is("Invalid break duration"));
        }

        // Assert that the pomodoro repository's save method is never called
        verify(pomodoroRepository, never()).save(any(Pomodoro.class));
    }

    /**
     * Unit test for the updatePomodoro method in the PomodoroServiceImpl class.
     * It verifies the behavior when the pomodoro to be updated is not found.
     */
    @Test
    public void updatePomodoroNotFoundExceptionTest() {
        int id = 999;

        // Mock the pomodoro repository to return an empty optional when findById is
        // called with any integer
        when(pomodoroRepository.findById(anyInt())).thenReturn(Optional.empty());

        // Call the updatePomodoro method with a non-existent pomodoro ID and the
        // updated pomodoro
        try {
            pomodoroService.updatePomodoro(id, updatedPomodoro);
            fail("Expected ResourceNotFoundException to be thrown");
        } catch (ResourceNotFoundException e) {
            assertThat(e.getMessage(), is("Pomodoro not found"));
        }

        // Verify that the pomodoro repository's findById method is called once with any
        // integer parameter
        verify(pomodoroRepository, times(1)).findById(anyInt());
    }

    /**
     * Unit test for the updatePomodoro method in the PomodoroServiceImpl class.
     * It verifies the behavior when an internal server error occurs during the
     * update operation.
     */
    @Test
    public void updatePomodoroInternalServerErrorTest() {
        Integer pomodoroId = 1;

        // Create an existing pomodoro with its details
        Pomodoro existingPomodoro = new Pomodoro();
        existingPomodoro.setId(pomodoroId);
        existingPomodoro.setDuration(25);
        existingPomodoro.setBreakDuration(5);

        // Create new details for the pomodoro to be updated
        Pomodoro newPomodoroDetails = new Pomodoro();
        newPomodoroDetails.setId(pomodoroId);
        newPomodoroDetails.setDuration(30);
        newPomodoroDetails.setBreakDuration(10);

        // Mock the pomodoro repository to return the existing pomodoro when findById is
        // called with the pomodoro ID
        when(pomodoroRepository.findById(pomodoroId)).thenReturn(Optional.of(existingPomodoro));

        // Mock the pomodoro repository's save method to throw a DataAccessException to
        // simulate an internal server error
        when(pomodoroRepository.save(any(Pomodoro.class))).thenThrow(new DataAccessException("") {
        });

        // Call the updatePomodoro method with the pomodoro ID and the new pomodoro
        // details
        assertThrows(InternalServerException.class,
                () -> pomodoroService.updatePomodoro(pomodoroId, newPomodoroDetails));

        // Verify that the pomodoro repository's findById method is called once with the
        // pomodoro ID
        verify(pomodoroRepository, times(1)).findById(pomodoroId);
        // Verify that the pomodoro repository's save method is called once with any
        // Pomodoro object as a parameter
        verify(pomodoroRepository, times(1)).save(any(Pomodoro.class));
    }

    /**
     * Unit test for the deletePomodoro method in the PomodoroServiceImpl class.
     * It verifies the behavior when deleting a pomodoro without any exceptions.
     */
    @Test
    public void deletePomodoroTest() {
        // Mock the pomodoro repository to return the pomodoro when findById is called with any pomodoro ID
        when(pomodoroRepository.findById(anyInt())).thenReturn(Optional.of(pomodoro));
        // Mock the pomodoro repository's delete method to do nothing when called with any Pomodoro object
        doNothing().when(pomodoroRepository).delete(any(Pomodoro.class));

        // Call the deletePomodoro method with a pomodoro ID and expect no exceptions to be thrown
        assertDoesNotThrow(() -> pomodoroService.deletePomodoro(1));
    }

    /**
     * Unit test for the deletePomodoro method in the PomodoroServiceImpl class.
     * It verifies the behavior when deleting a pomodoro with an invalid ID.
     */
    @Test
    public void deletePomodoroInvalidIdTest() {
        int id = -1;

        // Expect a BadRequestException to be thrown when calling deletePomodoro with an
        // invalid ID
        try {
            pomodoroService.deletePomodoro(id);
            fail("Expected BadRequestException to be thrown");
        } catch (BadRequestException e) {
            assertThat(e.getMessage(), is("Invalid pomodoro ID"));
        }

        // Verify that the pomodoro repository's delete method is never called
        verify(pomodoroRepository, never()).delete(any(Pomodoro.class));
    }

    /**
     * Unit test for the deletePomodoro method in the PomodoroServiceImpl class.
     * It verifies the behavior when deleting a pomodoro that does not exist.
     */
    @Test
    public void deletePomodoroNotFoundExceptionTest() {
        int id = 999;

        // Mocking the behavior of pomodoroRepository.findById to return
        // Optional.empty()
        when(pomodoroRepository.findById(anyInt())).thenReturn(Optional.empty());

        // Expect a ResourceNotFoundException to be thrown when calling deletePomodoro
        // with a non-existent pomodoro ID
        try {
            pomodoroService.deletePomodoro(id);
            fail("Expected ResourceNotFoundException to be thrown");
        } catch (ResourceNotFoundException e) {
            assertThat(e.getMessage(), is("Pomodoro not found"));
        }

        // Verify that the pomodoro repository's findById method is called exactly once
        // with any ID
        verify(pomodoroRepository, times(1)).findById(anyInt());
        // Verify that the pomodoro repository's delete method is never called
        verify(pomodoroRepository, never()).delete(any(Pomodoro.class));
    }

    /**
     * Unit test for the deletePomodoro method in the PomodoroServiceImpl class.
     * It verifies the behavior when an internal server error occurs during the
     * deletion process.
     */
    @Test
    public void deletePomodoroInternalServerErrorTest() {
        Integer pomodoroId = 1;

        // Creating an existing pomodoro with the specified ID, duration, and break
        // duration
        Pomodoro existingPomodoro = new Pomodoro();
        existingPomodoro.setId(pomodoroId);
        existingPomodoro.setDuration(25);
        existingPomodoro.setBreakDuration(5);

        // Mocking the behavior of pomodoroRepository.findById to return the existing
        // pomodoro
        when(pomodoroRepository.findById(pomodoroId)).thenReturn(Optional.of(existingPomodoro));

        // Mocking the behavior of pomodoroRepository.delete to throw a
        // DataAccessException
        doThrow(new DataAccessException("") {
        }).when(pomodoroRepository).delete(any(Pomodoro.class));

        // Expect an InternalServerException to be thrown when calling deletePomodoro
        assertThrows(InternalServerException.class, () -> pomodoroService.deletePomodoro(pomodoroId));

        // Verify that the pomodoro repository's findById method is called exactly once
        // with the specified ID
        verify(pomodoroRepository, times(1)).findById(pomodoroId);
        // Verify that the pomodoro repository's delete method is called exactly once
        // with any Pomodoro instance
        verify(pomodoroRepository, times(1)).delete(any(Pomodoro.class));
    }

}
