package com.argano.productivityPulseAPI.responses;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;

import com.argano.productivityPulseApi.model.ErrorResponse;

public class ErrorResponseTest {
    @Test
    public void testErrorResponse() {
        // Arrange
        LocalDateTime timestamp = LocalDateTime.now();
        String message = "Test message";
        String details = "Test details";

        // Act
        ErrorResponse errorResponse = new ErrorResponse(timestamp, message, details);

        // Assert
        assertEquals(timestamp, errorResponse.getTimestamp());
        assertEquals(message, errorResponse.getMessage());
        assertEquals(details, errorResponse.getDetails());

        // Arrange
        LocalDateTime newTimestamp = LocalDateTime.now();
        String newMessage = "New test message";
        String newDetails = "New test details";

        // Act
        errorResponse.setTimestamp(newTimestamp);
        errorResponse.setMessage(newMessage);
        errorResponse.setDetails(newDetails);

        // Assert
        assertEquals(newTimestamp, errorResponse.getTimestamp());
        assertEquals(newMessage, errorResponse.getMessage());
        assertEquals(newDetails, errorResponse.getDetails());
    }
}

