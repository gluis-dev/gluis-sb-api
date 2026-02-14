package com.argano.productivityPulseAPI.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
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
import com.argano.productivityPulseApi.model.Meditation;
import com.argano.productivityPulseApi.model.Pomodoro;
import com.argano.productivityPulseApi.repository.MeditationRepository;
import com.argano.productivityPulseApi.repository.PomodoroRepository;
import com.argano.productivityPulseApi.service.MeditationServiceImpl;

@ExtendWith(MockitoExtension.class)
public class MeditationServiceTest {

    @Mock
    private MeditationRepository meditationRepository;

    @Mock
    private PomodoroRepository pomodoroRepository;

    @InjectMocks
    private MeditationServiceImpl meditationService;

    @BeforeEach
    public void setUp() {
    }

    /**
     * Unit test for the createMeditation method in the MeditationServiceImpl class.
     * It verifies the behavior of creating a meditation with valid data.
     */
    @Test
    public void createMeditationTest() {
        // Creating a pomodoro with the specified ID
        Pomodoro pomodoro = new Pomodoro();
        pomodoro.setId(1);

        // Creating a meditation with the specified duration, type, and associated
        // pomodoro
        Meditation meditation = new Meditation();
        meditation.setDuration(50);
        meditation.setType("Type");
        meditation.setPomodoro(pomodoro);

        // Mocking the behavior of pomodoroRepository.existsById to return true
        when(pomodoroRepository.existsById(anyInt())).thenReturn(true);

        // Mocking the behavior of meditationRepository.save to return the meditation
        when(meditationRepository.save(any(Meditation.class))).thenReturn(meditation);

        // Call the createMeditation method and get the result
        Meditation result = meditationService.createMeditation(meditation);

        // Assert that the returned result matches the expected meditation
        assertEquals(meditation, result);

        // Verify that the meditation repository's save method is called exactly once
        // with any Meditation instance
        verify(meditationRepository, times(1)).save(any(Meditation.class));
    }

    /**
     * Unit test for the createMeditation method in the MeditationServiceImpl class.
     * It verifies the behavior of creating a meditation with missing fields.
     */
    @Test
    public void createMeditationMissingFieldsTest() {
        // Creating a meditation with missing fields
        Meditation meditation = new Meditation();

        // Asserting that an exception of type BadRequestException is thrown
        Exception exception = assertThrows(BadRequestException.class, () -> {
            meditationService.createMeditation(meditation);
        });

        // Verifying the exception message
        String expectedMessage = "Required fields are missing";
        String actualMessage = exception.getMessage();

        // Asserting that the actual exception message contains the expected message
        assertTrue(actualMessage.contains(expectedMessage));
    }

    /**
     * Unit test for the createMeditation method in the MeditationServiceImpl class.
     * It verifies the behavior of creating a meditation with a non-existent
     * pomodoro.
     */
    @Test
    public void createMeditationNotFoundExceptionTest() {
        // Creating a pomodoro
        Pomodoro pomodoro = new Pomodoro();
        pomodoro.setId(1);

        // Creating a meditation with a pomodoro
        Meditation meditation = new Meditation();
        meditation.setDuration(50);
        meditation.setType("Type");
        meditation.setPomodoro(pomodoro);

        // Mocking the pomodoroRepository to return false when checking the existence of
        // the pomodoro
        when(pomodoroRepository.existsById(anyInt())).thenReturn(false);

        // Asserting that an exception of type ResourceNotFoundException is thrown
        Exception exception = assertThrows(ResourceNotFoundException.class, () -> {
            meditationService.createMeditation(meditation);
        });

        // Verifying the exception message
        String expectedMessage = "Pomodoro not found";
        String actualMessage = exception.getMessage();

        // Asserting that the actual exception message contains the expected message
        assertTrue(actualMessage.contains(expectedMessage));
    }

    /**
     * Unit test for the createMeditation method in the MeditationServiceImpl class.
     * It verifies the behavior of creating a meditation when an internal server
     * error occurs.
     */
    @Test
    public void createMeditationInternalServerErrorTest() {
        // Creating a new meditation
        Meditation newMeditation = new Meditation();
        newMeditation.setDuration(10);
        newMeditation.setType("MINDFULNESS");

        // Creating a pomodoro
        Pomodoro pomodoro = new Pomodoro();
        pomodoro.setId(1);
        newMeditation.setPomodoro(pomodoro);

        // Mocking the pomodoroRepository to return true when checking the existence of
        // the pomodoro
        when(pomodoroRepository.existsById(any(Integer.class))).thenReturn(true);

        // Mocking the meditationRepository to throw a DataAccessException when saving
        // the meditation
        when(meditationRepository.save(any(Meditation.class))).thenThrow(new DataAccessException("") {
        });

        // Asserting that an exception of type InternalServerException is thrown
        assertThrows(InternalServerException.class, () -> meditationService.createMeditation(newMeditation));

        // Verifying the interactions with the repositories
        verify(pomodoroRepository, times(1)).existsById(any(Integer.class));
        verify(meditationRepository, times(1)).save(any(Meditation.class));
    }

    /**
     * Unit test for the getAllMeditations method in the MeditationServiceImpl
     * class.
     * It verifies the behavior of retrieving all meditations with the given
     * pagination parameters.
     */
    @Test
    public void getAllMeditationsTest() {
        // Creating a pomodoro
        Pomodoro pomodoro = new Pomodoro();
        pomodoro.setId(1);

        // Creating a meditation
        Meditation meditation = new Meditation();
        meditation.setId(1);
        meditation.setDuration(50);
        meditation.setType("Type");
        meditation.setPomodoro(pomodoro);

        // Creating a list of meditations and a page of meditations
        List<Meditation> meditationList = new ArrayList<>();
        meditationList.add(meditation);
        Page<Meditation> meditationPage = new PageImpl<>(meditationList);

        // Mocking the meditationRepository to return the meditationPage when findAll is
        // called with any Pageable
        when(meditationRepository.findAll(any(Pageable.class))).thenReturn(meditationPage);

        // Calling the getAllMeditations method of meditationService with the given
        // pagination parameters
        Page<Meditation> result = meditationService.getAllMeditations(0, 1, null);

        // Asserting that the returned result matches the expected meditationPage
        assertEquals(meditationPage, result);

        // Verifying the interaction with the meditationRepository
        verify(meditationRepository, times(1)).findAll(any(Pageable.class));
    }

    /**
     * Unit test for the getAllMeditations method in the MeditationServiceImpl
     * class.
     * It verifies that a BadRequestException is thrown when pomodoroId is less than
     * or equal to 0.
     */
    @Test
    public void getAllMeditationsInvalidPomodoroId() {
        // Define a pomodoroId that is less than or equal to 0
        Integer pomodoroId = 0;

        // Call the getAllMeditations method with the pomodoroId and expect a
        // BadRequestException
        Exception exception = assertThrows(BadRequestException.class, () -> {
            meditationService.getAllMeditations(1, 10, pomodoroId);
        });

        // Define the expected exception message
        String expectedMessage = "Invalid parameters";
        String expectedDetail = "Pomodoro ID must be a positive integer";

        // Assert that the exception message and detail match the expected message and
        // detail
        assertEquals(expectedMessage, exception.getMessage());
        assertTrue(exception instanceof BadRequestException);
        assertEquals(expectedDetail, ((BadRequestException) exception).getDetails());
    }

    /**
     * Unit test for the getAllMeditations method in the MeditationServiceImpl
     * class.
     * It verifies that findByPomodoroId method of the meditationRepository is
     * called when pomodoroId is valid.
     */
    @Test
    public void getAllMeditationsValidPomodoroIdCallsFindByPomodoroId() {
        // Define a valid pomodoroId
        Integer pomodoroId = 1;

        // Set up the pomodoroRepository mock to return true when existsById is called
        when(pomodoroRepository.existsById(pomodoroId)).thenReturn(true);

        // Set up the meditationRepository mock to return an empty page when
        // findByPomodoroId is called
        when(meditationRepository.findByPomodoroId(pomodoroId, PageRequest.of(0, 10)))
                .thenReturn(Page.empty());

        // Call the getAllMeditations method with the valid pomodoroId
        meditationService.getAllMeditations(0, 10, pomodoroId);

        // Verify that findByPomodoroId was called on the meditationRepository mock
        verify(meditationRepository, times(1)).findByPomodoroId(pomodoroId, PageRequest.of(0, 10));
    }

    /**
     * Unit test for the getAllMeditations method in the MeditationServiceImpl
     * class.
     * It verifies the behavior when invalid pagination parameters are provided.
     */
    @Test
    public void getAllMeditationsInvalidParamsTest() {
        // Asserting that an exception of type BadRequestException is thrown when
        // invalid pagination parameters are provided
        Exception exception = assertThrows(BadRequestException.class, () -> {
            meditationService.getAllMeditations(-1, 1, null);
        });

        // Asserting that the exception message contains the expected error message
        String expectedMessage = "Invalid parameters";
        String actualMessage = exception.getMessage();
        assertTrue(actualMessage.contains(expectedMessage));
    }

    /**
     * Unit test for the getAllMeditations method in the MeditationServiceImpl class.
     * It verifies the behavior when a Pomodoro is not found.
     */
    @Test
    public void getAllMeditationsNotFoundExceptionTest() {
        // Mocking that the Pomodoro with the given ID does not exist
        when(pomodoroRepository.existsById(anyInt())).thenReturn(false);

        // Asserting that an exception of type ResourceNotFoundException is thrown when the method is called
        Exception exception = assertThrows(ResourceNotFoundException.class, () -> {
            meditationService.getAllMeditations(0, 1, 1);
        });

        // Asserting that the exception message contains the expected error message
        String expectedMessage = "Pomodoro not found";
        String actualMessage = exception.getMessage();
        assertTrue(actualMessage.contains(expectedMessage));
    }

    /**
     * Unit test for the getAllMeditations method in the MeditationServiceImpl
     * class.
     * It verifies the behavior when an internal server error occurs without
     * specifying a Pomodoro ID.
     */
    @Test
    public void getAllMeditationsWithoutPomodoroIdTest() {
        // Setting up the test parameters
        Integer page = 0;
        Integer pageSize = 10;

        // Mocking that a data access exception occurs when the findAll method is called
        when(meditationRepository.findAll(any(Pageable.class))).thenThrow(new DataAccessException("") {
        });

        // Asserting that an exception of type InternalServerException is thrown when
        // the method is called
        assertThrows(InternalServerException.class, () -> meditationService.getAllMeditations(page, pageSize, null));

        // Verifying that the findAll method was called on the meditationRepository
        verify(meditationRepository, times(1)).findAll(any(Pageable.class));
    }

    /**
     * Unit test for the getAllMeditations method in the MeditationServiceImpl
     * class.
     * It verifies the behavior when an internal server error occurs with a
     * specified Pomodoro ID.
     */
    @Test
    public void getAllMeditationsInternalServerErrorTest() {
        // Setting up the test parameters
        Integer page = 0;
        Integer pageSize = 10;
        Integer pomodoroId = 1;

        // Mocking that the Pomodoro with the given ID exists
        when(pomodoroRepository.existsById(eq(pomodoroId))).thenReturn(true);

        // Mocking that a data access exception occurs when the findByPomodoroId method
        // is called
        when(meditationRepository.findByPomodoroId(eq(pomodoroId), any(Pageable.class)))
                .thenThrow(new DataAccessException("") {
                });

        // Asserting that an exception of type InternalServerException is thrown when
        // the method is called
        assertThrows(InternalServerException.class,
                () -> meditationService.getAllMeditations(page, pageSize, pomodoroId));

        // Verifying that the existsById method was called on the pomodoroRepository
        // with the specified Pomodoro ID
        verify(pomodoroRepository, times(1)).existsById(eq(pomodoroId));

        // Verifying that the findByPomodoroId method was called on the
        // meditationRepository with the specified Pomodoro ID and any Pageable
        verify(meditationRepository, times(1)).findByPomodoroId(eq(pomodoroId), any(Pageable.class));
    }

    /**
     * Unit test for the getMeditationById method in the MeditationServiceImpl
     * class.
     * It verifies the behavior when retrieving a meditation by its ID.
     */
    @Test
    public void getMeditationByIdTest() {
        // Setting up the test data
        Pomodoro pomodoro = new Pomodoro();
        pomodoro.setId(1);

        Meditation meditation = new Meditation();
        meditation.setId(1);
        meditation.setDuration(50);
        meditation.setType("Type");
        meditation.setPomodoro(pomodoro);

        // Mocking that the meditation with the given ID is found in the repository
        when(meditationRepository.findById(anyInt())).thenReturn(Optional.of(meditation));

        // Calling the method under test
        Meditation result = meditationService.getMeditationById(1);

        // Asserting that the returned meditation matches the expected meditation
        assertEquals(meditation, result);

        // Verifying that the findById method was called on the meditationRepository
        // with the specified ID
        verify(meditationRepository, times(1)).findById(anyInt());
    }

    /**
     * Unit test for the getMeditationById method in the MeditationServiceImpl
     * class.
     * It verifies the behavior when providing an invalid meditation ID.
     */
    @Test
    public void getMeditationByIdInvalidIdTest() {
        // Calling the getMeditationById method with an invalid ID and expecting a
        // BadRequestException
        Exception exception = assertThrows(BadRequestException.class, () -> {
            meditationService.getMeditationById(-1);
        });

        // Asserting that the exception message contains the expected error message
        String expectedMessage = "Invalid meditation ID";
        String actualMessage = exception.getMessage();
        assertTrue(actualMessage.contains(expectedMessage));
    }

    /**
     * Unit test for the getMeditationById method in the MeditationServiceImpl class.
     * It verifies the behavior when the requested meditation is not found.
     */
    @Test
    public void getMeditationByIdNotFoundExceptionTest() {
        // Setting up the mock behavior of the meditationRepository to return an empty Optional
        when(meditationRepository.findById(anyInt())).thenReturn(Optional.empty());

        // Calling the getMeditationById method with a non-existent meditation ID and expecting a ResourceNotFoundException
        Exception exception = assertThrows(ResourceNotFoundException.class, () -> {
            meditationService.getMeditationById(1);
        });

        // Asserting that the exception message contains the expected error message
        String expectedMessage = "Meditation not found";
        String actualMessage = exception.getMessage();
        assertTrue(actualMessage.contains(expectedMessage));
    }

    /**
     * Unit test for the getMeditationById method in the MeditationServiceImpl
     * class.
     * It verifies the behavior when an internal server error occurs.
     */
    @Test
    public void getMeditationByIdInternalServerErrorTest() {
        // Setting up the mock behavior of the meditationRepository to throw a
        // DataAccessException
        Integer id = 1;
        when(meditationRepository.findById(eq(id))).thenThrow(new DataAccessException("") {
        });

        // Calling the getMeditationById method with the meditation ID and expecting an
        // InternalServerException
        assertThrows(InternalServerException.class, () -> meditationService.getMeditationById(id));

        // Verifying that the findById method was called on the meditationRepository
        verify(meditationRepository, times(1)).findById(eq(id));
    }

    /**
     * Unit test for the updateMeditation method in the MeditationServiceImpl class.
     * It verifies the behavior of updating a meditation with new details.
     */
    @Test
    public void updateMeditationTest() {
        // Setting up the initial data for the test
        Pomodoro pomodoro = new Pomodoro();
        pomodoro.setId(1);

        // Creating the old meditation with its initial details
        Meditation oldMeditation = new Meditation();
        oldMeditation.setId(1);
        oldMeditation.setDuration(50);
        oldMeditation.setType("OldType");
        oldMeditation.setPomodoro(pomodoro);

        // Creating the new meditation details to be updated
        Meditation newMeditationDetails = new Meditation();
        newMeditationDetails.setDuration(60);
        newMeditationDetails.setType("NewType");

        // Creating the updated meditation with the new details
        Meditation updatedMeditation = new Meditation();
        updatedMeditation.setId(1);
        updatedMeditation.setDuration(60);
        updatedMeditation.setType("NewType");
        updatedMeditation.setPomodoro(pomodoro);

        // Setting up the mock behavior of the meditationRepository
        when(meditationRepository.findById(anyInt())).thenReturn(Optional.of(oldMeditation));
        when(meditationRepository.save(any(Meditation.class))).thenReturn(updatedMeditation);

        // Calling the updateMeditation method with the meditation ID and the new
        // details
        Meditation result = meditationService.updateMeditation(1, newMeditationDetails);

        // Verifying the updated meditation matches the expected result
        assertEquals(updatedMeditation, result);

        // Verifying that the findById method was called on the meditationRepository
        verify(meditationRepository, times(1)).findById(anyInt());

        // Verifying that the save method was called on the meditationRepository with
        // the updated meditation
        verify(meditationRepository, times(1)).save(any(Meditation.class));
    }

    /**
     * Unit test for the updateMeditation method in the MeditationServiceImpl class.
     * It verifies the behavior when an invalid meditation ID is provided.
     */
    @Test
    public void updateMeditationInvalidMeditationIdTest() {
        // Setting up the invalid meditation ID and empty meditation details
        Integer id = -1;
        Meditation meditationDetails = new Meditation();

        // Verifying that a BadRequestException is thrown when updating with an invalid
        // meditation ID
        assertThrows(BadRequestException.class,
                () -> meditationService.updateMeditation(id, meditationDetails));

        // Verifying that the save method was not called on the meditationRepository
        verify(meditationRepository, times(0)).save(any(Meditation.class));
    }

    /**
     * Unit test for the updateMeditation method in the MeditationServiceImpl class.
     * It verifies the behavior when an invalid duration is provided.
     */
    @Test
    public void updateMeditationInvalidDurationTest() {
        // Creating new meditation details with an invalid duration
        Meditation newMeditationDetails = new Meditation();
        newMeditationDetails.setDuration(-1);

        // Verifying that a BadRequestException is thrown when updating with an invalid
        // duration
        Exception exception = assertThrows(BadRequestException.class, () -> {
            meditationService.updateMeditation(1, newMeditationDetails);
        });

        // Verifying that the exception message contains the expected error message
        String expectedMessage = "Invalid field";
        String actualMessage = exception.getMessage();
        assertTrue(actualMessage.contains(expectedMessage));
    }

    /**
     * Unit test for the updateMeditation method in the MeditationService class.
     * It verifies the behavior when updating a non-existent meditation.
     */
    @Test
    public void updateMeditationNotFoundExceptionTest() {
        // Create a new instance of the Meditation class with the desired details
        Meditation newMeditationDetails = new Meditation();
        newMeditationDetails.setDuration(60);

        // Configure the behavior of the meditationRepository mock to return an empty
        // optional
        when(meditationRepository.findById(anyInt())).thenReturn(Optional.empty());

        // Use assertThrows to verify that a ResourceNotFoundException is thrown when
        // calling the updateMeditation method with the given arguments
        Exception exception = assertThrows(ResourceNotFoundException.class, () -> {
            meditationService.updateMeditation(1, newMeditationDetails);
        });

        // Define the expected and actual error messages
        String expectedMessage = "Meditation not found";
        String actualMessage = exception.getMessage();

        // Assert that the actual error message contains the expected error message
        assertTrue(actualMessage.contains(expectedMessage));
    }

    /**
     * Unit test for the updateMeditation method in the MeditationService class.
     * It verifies the behavior when an internal server error occurs during the
     * update process.
     */
    @Test
    public void updateMeditationInternalServerErrorTest() {
        // Set the ID for the meditation
        Integer id = 1;

        // Create a new instance of the Meditation class with the desired details
        Meditation meditationDetails = new Meditation();
        meditationDetails.setDuration(1);
        meditationDetails.setType("test");

        // Create an existing meditation with the same ID and different details
        Meditation existingMeditation = new Meditation();
        existingMeditation.setId(id);
        existingMeditation.setDuration(1);
        existingMeditation.setType("existing");

        // Configure the behavior of the meditationRepository mock:
        // Return the existingMeditation when findById is called with the specified ID
        when(meditationRepository.findById(eq(id))).thenReturn(Optional.of(existingMeditation));

        // Throw a DataAccessException when the save method of meditationRepository is
        // called
        when(meditationRepository.save(any(Meditation.class))).thenThrow(new DataAccessException("") {
        });

        // Assert that an InternalServerException is thrown when calling
        // updateMeditation method
        assertThrows(InternalServerException.class,
                () -> meditationService.updateMeditation(id, meditationDetails));

        // Verify that the findById method of meditationRepository is called exactly
        // once with the specified ID
        verify(meditationRepository, times(1)).findById(eq(id));

        // Verify that the save method of meditationRepository is called exactly once
        // with any Meditation object
        verify(meditationRepository, times(1)).save(any(Meditation.class));
    }

    /**
     * Unit test for the deleteMeditation method in the MeditationService class.
     * It verifies the behavior of deleting a meditation.
     */
    @Test
    public void deleteMeditationTest() {
        // Create a new instance of the Pomodoro class and set the ID
        Pomodoro pomodoro = new Pomodoro();
        pomodoro.setId(1);

        // Create a new instance of the Meditation class and set the details
        Meditation meditation = new Meditation();
        meditation.setId(1);
        meditation.setDuration(60);
        meditation.setType("Type");
        meditation.setPomodoro(pomodoro);

        // Configure the behavior of the meditationRepository mock to return the
        // meditation when findById is called with any ID
        when(meditationRepository.findById(anyInt())).thenReturn(Optional.of(meditation));

        // Call the deleteMeditation method
        meditationService.deleteMeditation(1);

        // Verify that the delete method of meditationRepository is called with the
        // meditation object
        verify(meditationRepository, times(1)).delete(meditation);
    }

    /**
     * Unit test for the deleteMeditation method in the MeditationService class.
     * It verifies the behavior when an invalid ID is provided for deletion.
     */
    @Test
    public void deleteMeditationInvalidIdTest() {
        // Set an invalid ID for deletion
        Integer id = -1;

        // Assert that a BadRequestException is thrown when deleting with an invalid ID
        assertThrows(BadRequestException.class, () -> {
            meditationService.deleteMeditation(id);
        });

        // Verify that the delete method of meditationRepository is never called
        verify(meditationRepository, never()).delete(any(Meditation.class));
    }

    /**
     * Unit test for the deleteMeditation method in the MeditationService class.
     * It verifies the behavior when attempting to delete a non-existent meditation.
     */
    @Test
    public void deleteMeditationNotFoundExceptionTest() {
        // Set the ID for a non-existent meditation
        Integer id = 1;

        // Configure the behavior of the meditationRepository mock to return an empty
        // optional when findById is called with the specified ID
        when(meditationRepository.findById(id)).thenReturn(Optional.empty());

        // Assert that a ResourceNotFoundException is thrown when attempting to delete a
        // non-existent meditation
        assertThrows(ResourceNotFoundException.class, () -> {
            meditationService.deleteMeditation(id);
        });

        // Verify that the delete method of meditationRepository is never called
        verify(meditationRepository, never()).delete(any(Meditation.class));
    }

    /**
     * Unit test for the deleteMeditation method in the MeditationService class.
     * It verifies the behavior when an internal server error occurs during the
     * deletion process.
     */
    @Test
    public void deleteMeditationInternalServerErrorTest() {
        // Set the ID for an existing meditation
        Integer id = 1;

        // Create an existing Meditation object with the specified ID and details
        Meditation existingMeditation = new Meditation();
        existingMeditation.setId(id);
        existingMeditation.setDuration(1);
        existingMeditation.setType("existing");

        // Configure the behavior of the meditationRepository mock:
        // - Return the existingMeditation when findById is called with the specified ID
        // - Throw a DataAccessException when the delete method is called with any
        // Meditation object
        when(meditationRepository.findById(eq(id))).thenReturn(Optional.of(existingMeditation));
        doThrow(new DataAccessException("") {
        }).when(meditationRepository).delete(any(Meditation.class));

        // Assert that an InternalServerException is thrown when attempting to delete
        // the meditation
        assertThrows(InternalServerException.class, () -> meditationService.deleteMeditation(id));

        // Verify that the findById method of meditationRepository is called exactly
        // once with the specified ID
        verify(meditationRepository, times(1)).findById(eq(id));

        // Verify that the delete method of meditationRepository is called exactly once
        // with any Meditation object
        verify(meditationRepository, times(1)).delete(any(Meditation.class));
    }

}
