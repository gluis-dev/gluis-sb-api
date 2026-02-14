package com.argano.productivityPulseAPI.controller;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.mockito.ArgumentMatchers.any;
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

import com.argano.productivityPulseApi.controller.PomodoroController;
import com.argano.productivityPulseApi.exception.BadRequestException;
import com.argano.productivityPulseApi.exception.GlobalExceptionHandler;
import com.argano.productivityPulseApi.exception.InternalServerException;
import com.argano.productivityPulseApi.exception.ResourceNotFoundException;
import com.argano.productivityPulseApi.model.Pomodoro;
import com.argano.productivityPulseApi.service.PomodoroServiceImpl;
import com.fasterxml.jackson.databind.ObjectMapper;

@ExtendWith(MockitoExtension.class)
class PomodoroControllerTest {

        @Autowired
        private Pomodoro testPomodoro;

        @Mock
        private PomodoroServiceImpl pomodoroService;

        @InjectMocks
        private PomodoroController pomodoroController;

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

        @BeforeEach
        public void setup() {
                testPomodoro = new Pomodoro();
                testPomodoro.setId(1);
                testPomodoro.setDuration(30);
                testPomodoro.setBreakDuration(5);
        }

        /**
         * Unit test for the createPomodoro method in the PomodoroController class.
         * It verifies the successful creation of a pomodoro.
         *
         * @throws Exception if an error occurs during the test
         */
        @Test
        void createPomodoroTest() throws Exception {
        // Configure the behavior of the pomodoroService mock to return the testPomodoro
        // when createPomodoro is called with any input
        when(pomodoroService.createPomodoro(any()))
                .thenReturn(testPomodoro);

        // Perform a POST request to the "/pomodoros" endpoint with the testPomodoro data
        mockMvc.perform(post("/pomodoros")
                .contentType("application/json")
                .content(objectMapper.writeValueAsString(testPomodoro)))
                // Verify that the response status is "201 Created"
                .andExpect(status().isCreated())
                // Verify that the response body is empty
                .andExpect(content().string(""));
        }

        /**
         * Unit test for the createPomodoro method in the PomodoroController class.
         * It verifies the behavior when a bad request occurs due to missing required fields.
         *
         * @throws Exception if an error occurs during the test
         */
        @Test
        void createPomodoroMissingRequiredFieldsTest() throws Exception {
        // Configure the behavior of the pomodoroService mock to throw a BadRequestException
        // with a specific message when createPomodoro is called with missing required fields
        when(pomodoroService.createPomodoro(any()))
                .thenThrow(new BadRequestException("Required fields are missing", "Missing duration, breakDuration, or taskId"));

        // Perform a POST request to the "/pomodoros" endpoint with the testPomodoro data
        mockMvc.perform(post("/pomodoros")
                .contentType("application/json")
                .content(objectMapper.writeValueAsString(testPomodoro)))
                // Verify that the response status is "400 Bad Request"
                .andExpect(status().isBadRequest());
        }

        /**
         * Unit test for the createPomodoro method in the PomodoroController class.
         * It verifies the behavior when a resource is not found for the provided task ID.
         *
         * @throws Exception if an error occurs during the test
         */
        @Test
        void createPomodoroTaskNotFoundTest() throws Exception {
        // Configure the behavior of the pomodoroService mock to throw a ResourceNotFoundException
        // with a specific message when createPomodoro is called with a non-existent task ID
        when(pomodoroService.createPomodoro(any()))
                .thenThrow(new ResourceNotFoundException("Task not found", "Task with ID 99 does not exist"));

        // Perform a POST request to the "/pomodoros" endpoint with the testPomodoro data
        mockMvc.perform(post("/pomodoros")
                .contentType("application/json")
                .content(objectMapper.writeValueAsString(testPomodoro)))
                // Verify that the response status is "404 Not Found"
                .andExpect(status().isNotFound());
        }

        /**
         * Unit test for the createPomodoro method in the PomodoroController class.
         * It verifies the behavior when an internal server error occurs during pomodoro creation.
         *
         * @throws Exception if an error occurs during the test
         */
        @Test
        void createPomodoroInternalServerErrorTest() throws Exception {
        // Configure the behavior of the pomodoroService mock to throw an InternalServerException
        // with a specific message when createPomodoro is called
        when(pomodoroService.createPomodoro(any()))
                .thenThrow(new InternalServerException("An internal error occurred", "Unable to create pomodoro due to a server issue"));

        // Perform a POST request to the "/pomodoros" endpoint with the testPomodoro data
        mockMvc.perform(post("/pomodoros")
                .contentType("application/json")
                .content(objectMapper.writeValueAsString(testPomodoro)))
                // Verify that the response status is "500 Internal Server Error"
                .andExpect(status().isInternalServerError());
        }

        /**
         * Unit test for the getAllPomodoros method in the PomodoroController class.
         * It verifies the successful retrieval of all pomodoros.
         *
         * @throws Exception if an error occurs during the test
         */
        @Test
        public void getAllPomodorosTest() throws Exception {
                // Create a list of Pomodoro objects and add a Pomodoro to it
                List<Pomodoro> pomodoroList = new ArrayList<>();
                Pomodoro pomodoro = new Pomodoro();
                pomodoro.setId(1);
                pomodoro.setDuration(25);
                pomodoro.setBreakDuration(5);
                pomodoroList.add(pomodoro);

                // Create a Page object with the pomodoroList
                Page<Pomodoro> pomodoroPage = new PageImpl<>(pomodoroList);

                // Configure the behavior of the pomodoroService mock to return the pomodoroPage
                // when getAllPomodoros is called with pagination parameters
                when(pomodoroService.getAllPomodoros(0, 10, null)).thenReturn(pomodoroPage);

                // Perform a GET request to the "/pomodoros" endpoint
                mockMvc.perform(get("/pomodoros"))
                                // Verify that the response status is "200 OK"
                                .andExpect(status().isOk())
                                // Verify that the response JSON has the expected number of pomodoros
                                .andExpect(jsonPath("$.content", hasSize(1)))
                                // Verify that the response JSON has the expected ID value of the first pomodoro
                                .andExpect(jsonPath("$.content[0].id", is(1)));
        }

        /**
         * Unit test for the getAllPomodoros method in the PomodoroController class.
         * It verifies the behavior when a bad request occurs due to invalid pagination parameters.
         *
         * @throws Exception if an error occurs during the test
         */
        @Test
        public void getAllPomodorosInvalidParamsTest() throws Exception {
        // Configure the behavior of the pomodoroService mock to throw a BadRequestException
        // with a specific message when getAllPomodoros is called with invalid pagination parameters
        when(pomodoroService.getAllPomodoros(-1, -1, 1))
                .thenThrow(new BadRequestException("Invalid parameters", "Invalid pagination parameters"));

        // Perform a GET request to the "/pomodoros" endpoint with invalid pagination parameters
        mockMvc.perform(get("/pomodoros?page=-1&pageSize=-1&taskId=1"))
                // Verify that the response status is "400 Bad Request"
                .andExpect(status().isBadRequest());
        }

        /**
         * Unit test for the getAllPomodoros method in the PomodoroController class.
         * It verifies the behavior when a bad request occurs due to an invalid task ID.
         *
         * @throws Exception if an error occurs during the test
         */
        @Test
        public void getAllPomodorosInvalidTaskIdTest() throws Exception {
        // Configure the behavior of the pomodoroService mock to throw a BadRequestException
        // with a specific message when getAllPomodoros is called with an invalid task ID
        when(pomodoroService.getAllPomodoros(0, 10, -1))
                .thenThrow(new BadRequestException("Invalid parameters", "Invalid task ID or task does not exist"));

        // Perform a GET request to the "/pomodoros" endpoint with an invalid task ID
        mockMvc.perform(get("/pomodoros?taskId=-1"))
                // Verify that the response status is "400 Bad Request"
                .andExpect(status().isBadRequest());
        }

        /**
         * Unit test for the getAllPomodoros method in the PomodoroController class.
         * It verifies the behavior when an internal server error occurs during retrieval of all pomodoros.
         *
         * @throws Exception if an error occurs during the test
         */
        @Test
        public void getAllPomodorosInternalServerErrorTest() throws Exception {
        // Configure the behavior of the pomodoroService mock to throw a RuntimeException
        // when getAllPomodoros is called
        when(pomodoroService.getAllPomodoros(0, 10, null)).thenThrow(new RuntimeException());

        // Perform a GET request to the "/pomodoros" endpoint
        mockMvc.perform(get("/pomodoros"))
                // Verify that the response status is "500 Internal Server Error"
                .andExpect(status().isInternalServerError());
        }

        /**
         * Unit test for the getPomodoroById method in the PomodoroController class.
         * It verifies the successful retrieval of a pomodoro by ID.
         *
         * @throws Exception if an error occurs during the test
         */
        @Test
        public void getPomodoroByIdTest() throws Exception {
                // Create a Pomodoro object and set its properties
                Pomodoro pomodoro = new Pomodoro();
                pomodoro.setId(1);
                pomodoro.setDuration(25);
                pomodoro.setBreakDuration(5);

                // Configure the behavior of the pomodoroService mock to return the pomodoro
                // when getPomodoroById is called with the specific ID
                when(pomodoroService.getPomodoroById(1)).thenReturn(pomodoro);

                // Perform a GET request to the "/pomodoros/1" endpoint
                mockMvc.perform(get("/pomodoros/1"))
                                // Verify that the response status is "200 OK"
                                .andExpect(status().isOk())
                                // Verify that the response JSON has the expected ID value
                                .andExpect(jsonPath("$.id", is(1)));
        }

        /**
         * Unit test for the getPomodoroById method in the PomodoroController class.
         * It verifies the behavior when a bad request occurs due to an invalid pomodoro ID.
         *
         * @throws Exception if an error occurs during the test
         */
        @Test
        public void getPomodoroByIdInvalidPomodoroIdTest() throws Exception {
        // Configure the behavior of the pomodoroService mock to throw a BadRequestException
        // with a specific message when getPomodoroById is called with an invalid pomodoro ID
        when(pomodoroService.getPomodoroById(-1))
                .thenThrow(new BadRequestException("Invalid pomodoro ID", "Pomodoro ID must be a positive integer"));

        // Perform a GET request to the "/pomodoros/-1" endpoint with an invalid pomodoro ID
        mockMvc.perform(get("/pomodoros/-1"))
                // Verify that the response status is "400 Bad Request"
                .andExpect(status().isBadRequest());
        }

        /**
         * Unit test for the getPomodoroById method in the PomodoroController class.
         * It verifies the behavior when a pomodoro is not found for the provided ID.
         *
         * @throws Exception if an error occurs during the test
         */
        @Test
        public void getPomodoroByIdNotFoundTest() throws Exception {
        // Configure the behavior of the pomodoroService mock to throw a ResourceNotFoundException
        // with a specific message when getPomodoroById is called with a non-existent pomodoro ID
        when(pomodoroService.getPomodoroById(100))
                .thenThrow(new ResourceNotFoundException("Pomodoro not found", "Pomodoro with ID 100 does not exist"));

        // Perform a GET request to the "/pomodoros/100" endpoint with a non-existent pomodoro ID
        mockMvc.perform(get("/pomodoros/100"))
                // Verify that the response status is "404 Not Found"
                .andExpect(status().isNotFound());
        }

        /**
         * Unit test for the getPomodoroById method in the PomodoroController class.
         * It verifies the behavior when an internal server error occurs during retrieval of a pomodoro by ID.
         *
         * @throws Exception if an error occurs during the test
         */
        @Test
        public void getPomodoroByIdInternalServerErrorTest() throws Exception {
        // Configure the behavior of the pomodoroService mock to throw a RuntimeException
        // when getPomodoroById is called
        when(pomodoroService.getPomodoroById(1)).thenThrow(new RuntimeException());

        // Perform a GET request to the "/pomodoros/1" endpoint
        mockMvc.perform(get("/pomodoros/1"))
                // Verify that the response status is "500 Internal Server Error"
                .andExpect(status().isInternalServerError());
        }

        /**
         * Unit test for the updatePomodoro method in the PomodoroController class.
         * It verifies the successful update of a pomodoro.
         *
         * @throws Exception if an error occurs during the test
         */
        @Test
        public void updatePomodoroTest() throws Exception {
                // Create a Pomodoro object and set its properties
                Pomodoro pomodoro = new Pomodoro();
                pomodoro.setId(1);
                pomodoro.setDuration(25);
                pomodoro.setBreakDuration(5);

                // Configure the behavior of the pomodoroService mock to return the updated
                // pomodoro
                // when updatePomodoro is called with any Integer and Pomodoro object
                when(pomodoroService.updatePomodoro(any(Integer.class), any(Pomodoro.class))).thenReturn(pomodoro);

                // Perform a PATCH request to the "/pomodoros/1" endpoint with the updated
                // pomodoro data
                mockMvc.perform(patch("/pomodoros/1")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(pomodoro)))
                                // Verify that the response status is "204 No Content"
                                .andExpect(status().isNoContent())
                                // Verify that the response body is empty
                                .andExpect(content().string(""));
        }

        /**
         * Unit test for the updatePomodoro method in the PomodoroController class.
         * It verifies the behavior when a bad request occurs due to an invalid pomodoro
         * ID.
         *
         * @throws Exception if an error occurs during the test
         */
        @Test
        public void updatePomodoroInvalidPomodoroIdTest() throws Exception {
                // Create a Pomodoro object and set its properties, including an invalid ID
                Pomodoro pomodoro = new Pomodoro();
                pomodoro.setId(-1);
                pomodoro.setDuration(25);
                pomodoro.setBreakDuration(5);

                // Configure the behavior of the pomodoroService mock to throw a
                // BadRequestException
                // with a specific message when updatePomodoro is called with an invalid
                // pomodoro ID
                when(pomodoroService.updatePomodoro(any(Integer.class), any(Pomodoro.class)))
                                .thenThrow(new BadRequestException("Invalid pomodoro ID",
                                                "Pomodoro ID must be a positive integer"));

                // Perform a PATCH request to the "/pomodoros/-1" endpoint with the pomodoro
                // data containing an invalid ID
                mockMvc.perform(patch("/pomodoros/-1")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(pomodoro)))
                                // Verify that the response status is "400 Bad Request"
                                .andExpect(status().isBadRequest());
        }

        /**
         * Unit test for the updatePomodoro method in the PomodoroController class.
         * It verifies the behavior when a bad request occurs due to an invalid duration
         * value.
         *
         * @throws Exception if an error occurs during the test
         */
        @Test
        public void updatePomodoroInvalidDurationTest() throws Exception {
                // Create a Pomodoro object and set its properties, including an invalid
                // duration value
                Pomodoro pomodoro = new Pomodoro();
                pomodoro.setId(1);
                pomodoro.setDuration(-25);
                pomodoro.setBreakDuration(5);

                // Configure the behavior of the pomodoroService mock to throw a
                // BadRequestException
                // with a specific message when updatePomodoro is called with an invalid
                // duration value
                when(pomodoroService.updatePomodoro(any(Integer.class), any(Pomodoro.class)))
                                .thenThrow(new BadRequestException("Invalid duration",
                                                "Duration must be a positive integer"));

                // Perform a PATCH request to the "/pomodoros/1" endpoint with the pomodoro data
                // containing an invalid duration value
                mockMvc.perform(patch("/pomodoros/1")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(pomodoro)))
                                // Verify that the response status is "400 Bad Request"
                                .andExpect(status().isBadRequest());
        }

        /**
         * Unit test for the updatePomodoro method in the PomodoroController class.
         * It verifies the behavior when a bad request occurs due to an invalid break
         * duration value.
         *
         * @throws Exception if an error occurs during the test
         */
        @Test
        public void updatePomodoroInvalidBreakDurationTest() throws Exception {
                // Create a Pomodoro object and set its properties, including an invalid break
                // duration value
                Pomodoro pomodoro = new Pomodoro();
                pomodoro.setDuration(25);
                pomodoro.setBreakDuration(-5);

                // Configure the behavior of the pomodoroService mock to throw a
                // BadRequestException
                // with a specific message when updatePomodoro is called with an invalid break
                // duration value
                when(pomodoroService.updatePomodoro(any(Integer.class), any(Pomodoro.class))).thenThrow(
                                new BadRequestException("Invalid break duration",
                                                "Break duration must be a positive integer"));

                // Perform a PATCH request to the "/pomodoros/1" endpoint with the pomodoro data
                // containing an invalid break duration value
                mockMvc.perform(patch("/pomodoros/1")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(pomodoro)))
                                // Verify that the response status is "400 Bad Request"
                                .andExpect(status().isBadRequest());
        }

        /**
         * Unit test for the updatePomodoro method in the PomodoroController class.
         * It verifies the behavior when a resource is not found for the given pomodoro
         * ID.
         *
         * @throws Exception if an error occurs during the test
         */
        @Test
        public void updatePomodoroNotFoundTest() throws Exception {
                // Create a Pomodoro object and set its properties, including a non-existent ID
                Pomodoro pomodoro = new Pomodoro();
                pomodoro.setId(100);
                pomodoro.setDuration(25);
                pomodoro.setBreakDuration(5);

                // Configure the behavior of the pomodoroService mock to throw a
                // ResourceNotFoundException
                // with a specific message when updatePomodoro is called with a non-existent
                // pomodoro ID
                when(pomodoroService.updatePomodoro(any(Integer.class), any(Pomodoro.class)))
                                .thenThrow(new ResourceNotFoundException("Pomodoro not found",
                                                "Pomodoro with ID 100 does not exist"));

                // Perform a PATCH request to the "/pomodoros/100" endpoint with the pomodoro
                // data
                mockMvc.perform(patch("/pomodoros/100")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(pomodoro)))
                                // Verify that the response status is "404 Not Found"
                                .andExpect(status().isNotFound());
        }

        /**
         * Unit test for the updatePomodoro method in the PomodoroController class.
         * It verifies the behavior when an internal server error occurs during the
         * update process.
         *
         * @throws Exception if an error occurs during the test
         */
        @Test
        public void updatePomodoroInternalServerErrorTest() throws Exception {
                // Create a Pomodoro object and set its properties
                Pomodoro pomodoro = new Pomodoro();
                pomodoro.setId(1);
                pomodoro.setDuration(25);
                pomodoro.setBreakDuration(5);

                // Configure the behavior of the pomodoroService mock to throw a
                // RuntimeException
                // when updatePomodoro is called, simulating an internal server error
                when(pomodoroService.updatePomodoro(any(Integer.class), any(Pomodoro.class)))
                                .thenThrow(new RuntimeException());

                // Perform a PATCH request to the "/pomodoros/1" endpoint with the pomodoro data
                mockMvc.perform(patch("/pomodoros/1")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(pomodoro)))
                                // Verify that the response status is "500 Internal Server Error"
                                .andExpect(status().isInternalServerError());
        }

        /**
         * Unit test for the deletePomodoro method in the PomodoroController class.
         * It verifies the successful deletion of a pomodoro.
         *
         * @throws Exception if an error occurs during the test
         */
        @Test
        public void deletePomodoroTest() throws Exception {
                // Configure the pomodoroService mock to do nothing when deletePomodoro is
                // called with ID 1
                doNothing().when(pomodoroService).deletePomodoro(1);

                // Perform a DELETE request to the "/pomodoros/1" endpoint
                mockMvc.perform(delete("/pomodoros/1"))
                                // Verify that the response status is "204 No Content"
                                .andExpect(status().isNoContent());
        }

        /**
         * Unit test for the deletePomodoro method in the PomodoroController class.
         * It verifies the behavior when an invalid pomodoro ID is provided, resulting
         * in a bad request.
         *
         * @throws Exception if an error occurs during the test
         */
        @Test
        public void deletePomodoroInvalidPomodoroIdTest() throws Exception {
                // Configure the pomodoroService mock to throw a BadRequestException
                // when deletePomodoro is called with an invalid pomodoro ID (-1)
                doThrow(new BadRequestException("Invalid pomodoro ID", "Pomodoro ID must be a positive integer"))
                                .when(pomodoroService).deletePomodoro(-1);

                // Perform a DELETE request to the "/pomodoros/-1" endpoint
                mockMvc.perform(delete("/pomodoros/-1"))
                                // Verify that the response status is "400 Bad Request"
                                .andExpect(status().isBadRequest());
        }

        /**
         * Unit test for the deletePomodoro method in the PomodoroController class.
         * It verifies the behavior when attempting to delete a non-existing pomodoro,
         * resulting in a not found response.
         *
         * @throws Exception if an error occurs during the test
         */
        @Test
        public void deletePomodoroNotFoundTest() throws Exception {
                // Configure the pomodoroService mock to throw a ResourceNotFoundException
                // when deletePomodoro is called with a non-existing pomodoro ID (100)
                doThrow(new ResourceNotFoundException("Pomodoro not found", "Pomodoro with ID 100 does not exist"))
                                .when(pomodoroService).deletePomodoro(100);

                // Perform a DELETE request to the "/pomodoros/100" endpoint
                mockMvc.perform(delete("/pomodoros/100"))
                                // Verify that the response status is "404 Not Found"
                                .andExpect(status().isNotFound());
        }

        /**
         * Unit test for the deletePomodoro method in the PomodoroController class.
         * It verifies the behavior when an internal server error occurs during the
         * deletion process.
         *
         * @throws Exception if an error occurs during the test
         */
        @Test
        public void deletePomodoroInternalServerErrorTest() throws Exception {
                // Configure the pomodoroService mock to throw a RuntimeException
                // when deletePomodoro is called with a pomodoro ID (1)
                doThrow(new RuntimeException()).when(pomodoroService).deletePomodoro(1);

                // Perform a DELETE request to the "/pomodoros/1" endpoint
                mockMvc.perform(delete("/pomodoros/1"))
                                // Verify that the response status is "500 Internal Server Error"
                                .andExpect(status().isInternalServerError());
        }

}