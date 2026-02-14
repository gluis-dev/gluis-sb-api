package com.argano.productivityPulseAPI.controller;

import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import com.argano.productivityPulseApi.controller.MeditationController;
import com.argano.productivityPulseApi.exception.BadRequestException;
import com.argano.productivityPulseApi.exception.GlobalExceptionHandler;
import com.argano.productivityPulseApi.exception.InternalServerException;
import com.argano.productivityPulseApi.exception.ResourceNotFoundException;
import com.argano.productivityPulseApi.model.Meditation;
import com.argano.productivityPulseApi.model.Pomodoro;
import com.argano.productivityPulseApi.service.MeditationServiceImpl;
import com.fasterxml.jackson.databind.ObjectMapper;

@ExtendWith(MockitoExtension.class)
public class MeditationControllerTest {

    @Mock
    private MeditationServiceImpl meditationService;

    @InjectMocks
    private MeditationController pomodoroController;

    @InjectMocks
    private GlobalExceptionHandler globalExceptionHandler;

    @Autowired
    private MockMvc mockMvc;
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper();
        mockMvc = MockMvcBuilders.standaloneSetup(pomodoroController)
                .setControllerAdvice(globalExceptionHandler)
                .build();
    }

    /**
     * Unit test for the createMeditation method in the MeditationController class.
     * It verifies the successful creation of a meditation.
     *
     * @throws Exception if an error occurs during the test
     */
    @Test
    public void createMeditationTest() throws Exception {
        // Create a new instance of the Meditation class and set the details
        Meditation meditation = new Meditation();
        meditation.setId(1);
        meditation.setType("type");
        meditation.setDuration(60);
        meditation.setPomodoro(new Pomodoro());

        // Configure the behavior of the meditationService mock to return the meditation
        // when createMeditation is called with any Meditation object
        when(meditationService.createMeditation(any(Meditation.class))).thenReturn(meditation);

        // Perform a POST request to the "/meditations" endpoint with the meditation
        // data
        mockMvc.perform(post("/meditations")
                .contentType(MediaType.APPLICATION_JSON)
                .content(asJsonString(meditation)))
                // Verify that the response status is "201 Created"
                .andExpect(status().isCreated())
                // Verify that the response body is empty
                .andExpect(content().string(""));
    }

    /**
     * Unit test for the createMeditation method in the MeditationController class.
     * It verifies the behavior when creating a meditation with missing required fields,
     * expecting a BadRequestException to be thrown.
     *
     * @throws Exception if an error occurs during the test
     */
    @Test
    public void createMeditationMissingRequiredFieldsTest() throws Exception {
        // Configure the behavior of the meditationService mock to throw a BadRequestException
        // with a specific message when createMeditation is called with any Meditation object
        when(meditationService.createMeditation(any(Meditation.class)))
                .thenThrow(new BadRequestException("Required fields are missing", "Missing duration, type, or pomodoroId"));

        // Perform a POST request to the "/meditations" endpoint with an empty JSON object as the content
        mockMvc.perform(post("/meditations")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{}"))
                // Verify that the response status is "400 Bad Request"
                .andExpect(status().isBadRequest());
    }

    /**
     * Unit test for the createMeditation method in the MeditationController class.
     * It verifies the behavior when creating a meditation with a non-existent
     * pomodoro,
     * expecting a ResourceNotFoundException to be thrown.
     *
     * @throws Exception if an error occurs during the test
     */
    @Test
    public void createMeditationNotFoundTest() throws Exception {
        // Create a new Meditation object with the necessary fields
        Meditation meditation = new Meditation();
        meditation.setType("type");
        meditation.setDuration(60);
        meditation.setPomodoro(new Pomodoro());

        // Configure the behavior of the meditationService mock to throw a
        // ResourceNotFoundException
        // with a specific message when createMeditation is called with any Meditation
        // object
        when(meditationService.createMeditation(any(Meditation.class)))
                .thenThrow(new ResourceNotFoundException("Pomodoro not found", "Pomodoro with ID 1 does not exist"));

        // Perform a POST request to the "/meditations" endpoint with the meditation
        // object as the content
        mockMvc.perform(post("/meditations")
                .contentType(MediaType.APPLICATION_JSON)
                .content(asJsonString(meditation)))
                // Verify that the response status is "404 Not Found"
                .andExpect(status().isNotFound());
    }

    /**
     * Unit test for the createMeditation method in the MeditationController class.
     * It verifies the behavior when an internal server error occurs during the
     * creation of a meditation,
     * expecting an InternalServerException to be thrown.
     *
     * @throws Exception if an error occurs during the test
     */
    @Test
    public void createMeditationInternalServerErrorTest() throws Exception {
        // Create a new Meditation object with the necessary fields
        Meditation meditation = new Meditation();
        meditation.setType("type");
        meditation.setDuration(60);
        meditation.setPomodoro(new Pomodoro());

        // Configure the behavior of the meditationService mock to throw an
        // InternalServerException
        // with a specific message when createMeditation is called with any Meditation
        // object
        when(meditationService.createMeditation(any(Meditation.class))).thenThrow(new InternalServerException(
                "An internal error occurred", "Unable to create meditation due to a server issue"));

        // Perform a POST request to the "/meditations" endpoint with the meditation
        // object as the content
        mockMvc.perform(post("/meditations")
                .contentType(MediaType.APPLICATION_JSON)
                .content(asJsonString(meditation)))
                // Verify that the response status is "500 Internal Server Error"
                .andExpect(status().isInternalServerError());
    }

    /**
     * Unit test for the getAllMeditations method in the MeditationController class.
     * It verifies the behavior when retrieving all meditations successfully,
     * expecting the meditations to be returned in a Page object.
     *
     * @throws Exception if an error occurs during the test
     */
    @Test
    public void getAllMeditationsTest() throws Exception {
        // Create a list of Meditations and populate it with a single Meditation object
        List<Meditation> meditations = new ArrayList<>();
        Meditation meditation = new Meditation();
        meditation.setId(1);
        meditation.setType("type");
        meditation.setDuration(60);
        meditation.setPomodoro(new Pomodoro());
        meditations.add(meditation);

        // Create a Page object containing the meditations list
        Page<Meditation> meditationPage = new PageImpl<>(meditations);

        // Configure the behavior of the meditationService mock to return the
        // meditationPage
        // when getAllMeditations is called with any page number, page size, and sorting
        // criteria
        when(meditationService.getAllMeditations(anyInt(), anyInt(), any())).thenReturn(meditationPage);

        // Perform a GET request to the "/meditations" endpoint with the page and page
        // size parameters
        mockMvc.perform(get("/meditations?page=0&pageSize=10"))
                // Verify that the response status is "200 OK"
                .andExpect(status().isOk())
                // Verify that the JSON response has a "content" field with size 1
                .andExpect(jsonPath("$.content", hasSize(1)))
                // Verify that the first item in the "content" array has the expected ID, type,
                // and duration
                .andExpect(jsonPath("$.content[0].id").value(1))
                .andExpect(jsonPath("$.content[0].type").value("type"))
                .andExpect(jsonPath("$.content[0].duration").value(60));
    }

    /**
     * Unit test for the getAllMeditations method in the MeditationController class.
     * It verifies the behavior when retrieving all meditations with invalid pagination parameters,
     * expecting a BadRequestException to be thrown.
     *
     * @throws Exception if an error occurs during the test
     */
    @Test
    public void getAllMeditationsInvalidParametersTest() throws Exception {
        // Configure the behavior of the meditationService mock to throw a BadRequestException
        // when getAllMeditations is called with any page number, page size, and sorting criteria
        when(meditationService.getAllMeditations(anyInt(), anyInt(), any()))
                .thenThrow(new BadRequestException("Invalid parameters", "Invalid pagination parameters"));

        // Perform a GET request to the "/meditations" endpoint with invalid page parameter (-1) and valid page size parameter (10)
        mockMvc.perform(get("/meditations?page=-1&pageSize=10"))
                // Verify that the response status is "400 Bad Request"
                .andExpect(status().isBadRequest());
    }

    /**
     * Unit test for the getAllMeditations method in the MeditationController class.
     * It verifies the behavior when retrieving all meditations with a non-existing pomodoro ID,
     * expecting a ResourceNotFoundException to be thrown.
     *
     * @throws Exception if an error occurs during the test
     */
    @Test
    public void getAllMeditationsNotFoundTest() throws Exception {
        // Configure the behavior of the meditationService mock to throw a ResourceNotFoundException
        // when getAllMeditations is called with any page number, page size, and a specific pomodoro ID (1)
        when(meditationService.getAllMeditations(anyInt(), anyInt(), any()))
                .thenThrow(new ResourceNotFoundException("Pomodoro not found", "Pomodoro with ID 1 does not exist"));

        // Perform a GET request to the "/meditations" endpoint with page parameter (0), page size parameter (10),
        // and a specific pomodoro ID parameter (1)
        mockMvc.perform(get("/meditations?page=0&pageSize=10&pomodoroId=1"))
                // Verify that the response status is "404 Not Found"
                .andExpect(status().isNotFound());
    }

    /**
     * Unit test for the getAllMeditations method in the MeditationController class.
     * It verifies the behavior when an internal server error occurs during the retrieval of meditations,
     * expecting an InternalServerException to be thrown.
     *
     * @throws Exception if an error occurs during the test
     */
    @Test
    public void getAllMeditationsInternalServerErrorTest() throws Exception {
        // Configure the behavior of the meditationService mock to throw an InternalServerException
        // when getAllMeditations is called with any page number, page size, and pomodoro ID
        when(meditationService.getAllMeditations(anyInt(), anyInt(), any()))
                .thenThrow(new InternalServerException("An internal error occurred", "Unable to retrieve meditations due to a server issue"));

        // Perform a GET request to the "/meditations" endpoint with page parameter (0) and page size parameter (10)
        mockMvc.perform(get("/meditations?page=0&pageSize=10"))
                // Verify that the response status is "500 Internal Server Error"
                .andExpect(status().isInternalServerError());
    }

    /**
     * Unit test for the getMeditationById method in the MeditationController class.
     * It verifies the behavior when a meditation with a valid ID exists,
     * expecting the meditation to be returned successfully.
     *
     * @throws Exception if an error occurs during the test
     */
    @Test
    public void getMeditationByIdTest() throws Exception {
        // Create a new Meditation object with test data
        Meditation meditation = new Meditation();
        meditation.setId(1);
        meditation.setType("type");
        meditation.setDuration(60);
        meditation.setPomodoro(new Pomodoro());

        // Configure the behavior of the meditationService mock to return the created
        // Meditation object
        // when getMeditationById is called with any integer ID
        when(meditationService.getMeditationById(anyInt())).thenReturn(meditation);

        // Perform a GET request to the "/meditations/1" endpoint
        mockMvc.perform(get("/meditations/1"))
                // Verify that the response status is "200 OK"
                .andExpect(status().isOk())
                // Verify that the response body contains the expected values for the meditation
                // properties
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.type").value("type"))
                .andExpect(jsonPath("$.duration").value(60));
    }

    /**
     * Unit test for the getMeditationById method in the MeditationController class.
     * It verifies the behavior when an invalid meditation ID is provided,
     * expecting a bad request status with an appropriate error message.
     *
     * @throws Exception if an error occurs during the test
     */
    @Test
    public void getMeditationByIdInvalidMeditationIdTest() throws Exception {
        // Configure the behavior of the meditationService mock to throw a BadRequestException
        // when getMeditationById is called with any integer ID
        when(meditationService.getMeditationById(anyInt()))
                .thenThrow(new BadRequestException("Invalid meditation ID", "Meditation ID must be a positive integer"));

        // Perform a GET request to the "/meditations/0" endpoint
        mockMvc.perform(get("/meditations/0"))
                // Verify that the response status is "400 Bad Request"
                .andExpect(status().isBadRequest());
    }

    /**
     * Unit test for the getMeditationById method in the MeditationController class.
     * It verifies the behavior when a meditation with the specified ID is not found,
     * expecting a not found status with an appropriate error message.
     *
     * @throws Exception if an error occurs during the test
     */
    @Test
    public void getMeditationByIdNotFoundTest() throws Exception {
        // Configure the behavior of the meditationService mock to throw a ResourceNotFoundException
        // when getMeditationById is called with any integer ID
        when(meditationService.getMeditationById(anyInt()))
                .thenThrow(new ResourceNotFoundException("Meditation not found", "Meditation with ID 1 does not exist"));

        // Perform a GET request to the "/meditations/1" endpoint
        mockMvc.perform(get("/meditations/1"))
                // Verify that the response status is "404 Not Found"
                .andExpect(status().isNotFound());
    }

    /**
     * Unit test for the getMeditationById method in the MeditationController class.
     * It verifies the behavior when an internal server error occurs during the retrieval of a meditation,
     * expecting an internal server error status.
     *
     * @throws Exception if an error occurs during the test
     */
    @Test
    public void getMeditationByIdInternalServerErrorTest() throws Exception {
        // Configure the behavior of the meditationService mock to throw an InternalServerException
        // when getMeditationById is called with any integer ID
        when(meditationService.getMeditationById(anyInt())).thenThrow(new InternalServerException(
                "An internal error occurred", "Unable to retrieve meditation due to a server issue"));

        // Perform a GET request to the "/meditations/1" endpoint
        mockMvc.perform(get("/meditations/1"))
                // Verify that the response status is "500 Internal Server Error"
                .andExpect(status().isInternalServerError());
    }

    /**
     * Unit test for the updateMeditation method in the MeditationController class.
     * It verifies the successful update of a meditation, expecting an OK status and
     * the updated meditation details in the response body.
     *
     * @throws Exception if an error occurs during the test
     */
    @Test
    public void updateMeditationTest() throws Exception {
        // Create a new Meditation object with sample data
        Meditation meditation = new Meditation();
        meditation.setId(1);
        meditation.setType("type");
        meditation.setDuration(60);
        meditation.setPomodoro(new Pomodoro());

        // Configure the behavior of the meditationService mock to return the meditation
        // object
        // when updateMeditation is called with any integer ID and any Meditation object
        when(meditationService.updateMeditation(anyInt(), any(Meditation.class))).thenReturn(meditation);

        // Perform a PATCH request to the "/meditations/1" endpoint with the meditation
        // object as the request body
        mockMvc.perform(patch("/meditations/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(meditation)))
                // Verify that the response status is "204 No Content"
                .andExpect(status().isNoContent())
                // Verify that the response body is empty
                .andExpect(content().string(""));
    }

    /**
     * Unit test for the updateMeditation method in the MeditationController class.
     * It verifies the behavior when attempting to update a meditation with an invalid duration,
     * expecting a BadRequestException to be thrown and a "400 Bad Request" status in the response.
     *
     * @throws Exception if an error occurs during the test
     */
    @Test
    public void updateMeditationInvalidDurationTest() throws Exception {
        // Configure the behavior of the meditationService mock to throw a BadRequestException
        // with a specific error message when updateMeditation is called with any integer ID and any Meditation object
        when(meditationService.updateMeditation(anyInt(), any(Meditation.class)))
                .thenThrow(new BadRequestException("Invalid field", "Duration must be a positive integer"));

        // Create a new Meditation object with an invalid duration (-1)
        Meditation meditation = new Meditation();
        meditation.setDuration(-1);

        // Perform a PATCH request to the "/meditations/1" endpoint with the meditation object as the request body
        mockMvc.perform(patch("/meditations/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(meditation)))
                // Verify that the response status is "400 Bad Request"
                .andExpect(status().isBadRequest());
    }

    /**
     * Unit test for the updateMeditation method in the MeditationController class.
     * It verifies the behavior when attempting to update a non-existent meditation,
     * expecting a ResourceNotFoundException to be thrown and a "404 Not Found" status in the response.
     *
     * @throws Exception if an error occurs during the test
     */
    @Test
    public void updateMeditationNotFoundTest() throws Exception {
        // Configure the behavior of the meditationService mock to throw a ResourceNotFoundException
        // with a specific error message when updateMeditation is called with any integer ID and any Meditation object
        when(meditationService.updateMeditation(anyInt(), any(Meditation.class)))
                .thenThrow(new ResourceNotFoundException("Meditation not found", "Meditation with ID 1 does not exist"));

        // Create a new Meditation object with a valid duration (60)
        Meditation meditation = new Meditation();
        meditation.setDuration(60);

        // Perform a PATCH request to the "/meditations/1" endpoint with the meditation object as the request body
        mockMvc.perform(patch("/meditations/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(meditation)))
                // Verify that the response status is "404 Not Found"
                .andExpect(status().isNotFound());
    }

    /**
     * Unit test for the updateMeditation method in the MeditationController class.
     * It verifies the behavior when an internal server error occurs during the update process,
     * expecting an InternalServerException to be thrown and a "500 Internal Server Error" status in the response.
     *
     * @throws Exception if an error occurs during the test
     */
    @Test
    public void updateMeditationInternalServerErrorTest() throws Exception {
        // Configure the behavior of the meditationService mock to throw an InternalServerException
        // with a specific error message when updateMeditation is called with any integer ID and any Meditation object
        when(meditationService.updateMeditation(anyInt(), any(Meditation.class)))
                .thenThrow(new InternalServerException("An internal error occurred", "Unable to update meditation due to a server issue"));

        // Create a new Meditation object with a valid duration (60)
        Meditation meditation = new Meditation();
        meditation.setDuration(60);

        // Perform a PATCH request to the "/meditations/1" endpoint with the meditation object as the request body
        mockMvc.perform(patch("/meditations/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(meditation)))
                // Verify that the response status is "500 Internal Server Error"
                .andExpect(status().isInternalServerError());
    }

    /**
     * Unit test for the deleteMeditation method in the MeditationController class.
     * It verifies the successful deletion of a meditation, expecting a "204 No
     * Content" status in the response.
     *
     * @throws Exception if an error occurs during the test
     */
    @Test
    public void deleteMeditationTest() throws Exception {
        // Configure the behavior of the meditationService mock to do nothing when
        // deleteMeditation is called with any integer ID
        doNothing().when(meditationService).deleteMeditation(anyInt());

        // Perform a DELETE request to the "/meditations/1" endpoint
        mockMvc.perform(delete("/meditations/1"))
                // Verify that the response status is "204 No Content"
                .andExpect(status().isNoContent());
    }

    /**
     * Unit test for the deleteMeditation method in the MeditationController class.
     * It verifies that a "400 Bad Request" status is returned when trying to delete
     * a meditation
     * with an invalid meditation ID (must be a positive integer).
     *
     * @throws Exception if an error occurs during the test
     */
    @Test
    public void deleteMeditationInvalidMeditationIdTest() throws Exception {
        // Configure the behavior of the meditationService mock to throw a
        // BadRequestException
        // with an appropriate error message when deleteMeditation is called with an
        // invalid meditation ID
        doThrow(new BadRequestException("Invalid meditation ID", "Meditation ID must be a positive integer"))
                .when(meditationService).deleteMeditation(anyInt());

        // Perform a DELETE request to the "/meditations/0" endpoint
        mockMvc.perform(delete("/meditations/0"))
                // Verify that the response status is "400 Bad Request"
                .andExpect(status().isBadRequest());
    }

    /**
     * Unit test for the deleteMeditation method in the MeditationController class.
     * It verifies that a "404 Not Found" status is returned when trying to delete a
     * meditation
     * that does not exist (based on the provided meditation ID).
     *
     * @throws Exception if an error occurs during the test
     */
    @Test
    public void deleteMeditationNotFoundTest() throws Exception {
        // Configure the behavior of the meditationService mock to throw a
        // ResourceNotFoundException
        // with an appropriate error message when deleteMeditation is called for a
        // non-existent meditation
        doThrow(new ResourceNotFoundException("Meditation not found", "Meditation with ID 1 does not exist"))
                .when(meditationService).deleteMeditation(anyInt());

        // Perform a DELETE request to the "/meditations/1" endpoint
        mockMvc.perform(delete("/meditations/1"))
                // Verify that the response status is "404 Not Found"
                .andExpect(status().isNotFound());
    }

    /**
     * Unit test for the deleteMeditation method in the MeditationController class.
     * It verifies that a "500 Internal Server Error" status is returned when an
     * internal server error
     * occurs during the deletion of a meditation.
     *
     * @throws Exception if an error occurs during the test
     */
    @Test
    public void deleteMeditationInternalServerErrorTest() throws Exception {
        // Configure the behavior of the meditationService mock to throw an
        // InternalServerException
        // with an appropriate error message when deleteMeditation is called, indicating
        // a server issue
        doThrow(new InternalServerException("An internal error occurred",
                "Unable to delete meditation due to a server issue"))
                .when(meditationService).deleteMeditation(anyInt());

        // Perform a DELETE request to the "/meditations/1" endpoint
        mockMvc.perform(delete("/meditations/1"))
                // Verify that the response status is "500 Internal Server Error"
                .andExpect(status().isInternalServerError());
    }

    /**
     * Utility method to convert an object to its JSON representation.
     * 
     * @param obj the object to be converted
     * @return the JSON representation of the object
     * @throws RuntimeException if an exception occurs during the conversion process
     */
    public static String asJsonString(final Object obj) {
        try {
            // Use the Jackson ObjectMapper to convert the object to JSON string
            return new ObjectMapper().writeValueAsString(obj);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

}
