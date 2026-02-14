package com.argano.productivityPulseApi.exception;

import java.time.LocalDateTime;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import com.argano.productivityPulseApi.model.ErrorResponse;

@ControllerAdvice
public class GlobalExceptionHandler {

    /**
     * Exception handler for handling the ResourceNotFoundException.
     * It converts the exception into an ErrorResponse object and returns it as a
     * response entity with the appropriate HTTP status.
     *
     * @param ex The ResourceNotFoundException to handle.
     * @return The response entity containing the error details and the HTTP status
     *         404 (Not Found).
     */
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleResourceNotFoundException(ResourceNotFoundException ex) {
        return buildErrorResponse(ex, HttpStatus.NOT_FOUND, ex.getDetails());
    }

    /**
     * Exception handler for handling the BadRequestException.
     * It converts the exception into an ErrorResponse object and returns it as a
     * response entity with the appropriate HTTP status.
     *
     * @param ex The BadRequestException to handle.
     * @return The response entity containing the error details and the HTTP status
     *         400 (Bad Request).
     */
    @ExceptionHandler(BadRequestException.class)
    public ResponseEntity<ErrorResponse> handleBadRequestException(BadRequestException ex) {
        return buildErrorResponse(ex, HttpStatus.BAD_REQUEST, ex.getDetails());
    }

    /**
     * Exception handler for handling the InternalServerException.
     * It converts the exception into an ErrorResponse object and returns it as a
     * response entity with the appropriate HTTP status.
     *
     * @param ex The InternalServerException to handle.
     * @return The response entity containing the error details and the HTTP status
     *         500 (Internal Server Error).
     */
    @ExceptionHandler(InternalServerException.class)
    public ResponseEntity<ErrorResponse> handleInternalServerException(InternalServerException ex) {
        return buildErrorResponse(ex, HttpStatus.INTERNAL_SERVER_ERROR, ex.getDetails());
    }

    /**
     * Exception handler for handling global exceptions.
     * It catches any unhandled exceptions and converts them into an ErrorResponse
     * object.
     * It returns the ErrorResponse as a response entity with the appropriate HTTP
     * status.
     *
     * @param ex The exception to handle.
     * @return The response entity containing the error details and the HTTP status
     *         500 (Internal Server Error).
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGlobalException(Exception ex) {
        return buildErrorResponse(ex, HttpStatus.INTERNAL_SERVER_ERROR, "An unexpected error occurred");
    }

    /**
     * A private helper method to construct the ErrorResponse and ResponseEntity objects.
     *
     * @param ex The exception to handle.
     * @param httpStatus The HTTP status to use for the ResponseEntity.
     * @param details The details to use for the ErrorResponse.
     * @return The response entity containing the error details and the HTTP status.
     */
    private ResponseEntity<ErrorResponse> buildErrorResponse(Exception ex, HttpStatus httpStatus, String details) {
        ErrorResponse errorDetails = new ErrorResponse(LocalDateTime.now(), ex.getMessage(), details);
        return new ResponseEntity<>(errorDetails, httpStatus);
    }
}
