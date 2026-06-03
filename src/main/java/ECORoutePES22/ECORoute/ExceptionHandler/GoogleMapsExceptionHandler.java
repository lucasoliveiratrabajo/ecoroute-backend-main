package ECORoutePES22.ECORoute.ExceptionHandler;

import com.google.maps.errors.ApiException;
import org.hibernate.PropertyValueException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;


import org.springframework.orm.jpa.JpaSystemException;
import org.hibernate.id.IdentifierGenerationException;
import org.springframework.web.context.request.ServletWebRequest;
import org.springframework.web.context.request.WebRequest;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

@RestControllerAdvice
public class GoogleMapsExceptionHandler {

    @ExceptionHandler(JpaSystemException.class)
    public ResponseEntity<Object> handleJpaSystemException(JpaSystemException ex) {
        String message;

        // Check for the specific root cause: IdentifierGenerationException
        if (ex.getRootCause() instanceof IdentifierGenerationException) {
            message = "Database Configuration Error: Route ID generation is misconfigured. " +
                    "Ensure @Id and @GeneratedValue(strategy = GenerationType.IDENTITY) are correctly set.";

            // Check for any other root cause
        } else if (ex.getRootCause() != null) {
            // ⭐ ACTION: Include the specific root cause message.
            message = "Database Operation Failed: " + ex.getRootCause().getMessage();
        } else {
            // Fallback generic message
            message = "A system error occurred during the database operation (no specific cause found).";
        }

        // You should also log the exception (ex.printStackTrace() or logger.error(message, ex)) here
        // for proper server-side debugging.

        // Return HTTP 500 Internal Server Error with the specific message
        return new ResponseEntity<>(createErrorBody(500, message), HttpStatus.INTERNAL_SERVER_ERROR);
    }

    @ExceptionHandler(org.springframework.beans.NotReadablePropertyException.class)
    public ResponseEntity<ApiError> handleNotReadablePropertyException(org.springframework.beans.NotReadablePropertyException ex, WebRequest request) {
        String path = ((ServletWebRequest)request).getRequest().getRequestURI();

        String message = "Configuration Error: Missing getter method for a required entity ID. Please ensure Subroute.java contains a public 'getRouteID()' method.";

        ApiError apiError = new ApiError(message, HttpStatus.BAD_REQUEST, path);
        return new ResponseEntity<>(apiError, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ApiError> handleDataIntegrityViolation(
            DataIntegrityViolationException ex, WebRequest request) {

        String path = ((ServletWebRequest)request).getRequest().getRequestURI();
        String specificMessage = "One or more required route fields (like distance) is missing or null. Please check the incoming DirectionsResult JSON payload for completeness.";

        // Use the original Hibernate root cause for detailed logging
        Throwable rootCause = ex.getRootCause();
        if (rootCause instanceof PropertyValueException) {
            PropertyValueException pve = (PropertyValueException) rootCause;
            specificMessage = "Missing required property: '" + pve.getPropertyName() +
                    "' must not be null. Check your request data.";
        }

        // NOTE: ApiError must be defined in your project for this to compile/work correctly.
        ApiError apiError = new ApiError(specificMessage, HttpStatus.BAD_REQUEST, path);
        return new ResponseEntity<>(apiError, HttpStatus.BAD_REQUEST);
    }

    // ⭐ CORRECTED: Only one IllegalArgumentException handler is kept.
    // This is the chosen, more detailed handler (returns ApiError, includes WebRequest).
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ApiError> handleIllegalArgumentException(
            IllegalArgumentException ex, WebRequest request) {

        String path = ((ServletWebRequest)request).getRequest().getRequestURI();
        // NOTE: ApiError must be defined in your project for this to compile/work correctly.
        ApiError apiError = new ApiError(ex.getMessage(), HttpStatus.BAD_REQUEST, path);
        return new ResponseEntity<>(apiError, HttpStatus.BAD_REQUEST);
    }

    // Fallback for all other exceptions
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError> handleGenericException(Exception ex, WebRequest request) {
        String path = ((ServletWebRequest)request).getRequest().getRequestURI();
        // NOTE: ApiError must be defined in your project for this to compile/work correctly.
        ApiError apiError = new ApiError("An unexpected system error occurred.", HttpStatus.INTERNAL_SERVER_ERROR, path);
        return new ResponseEntity<>(apiError, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    // Helper method to create a structured error body (used by JpaSystemException handler)
    private Map<String, Object> createErrorBody(int status, String message) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("timestamp", LocalDateTime.now());
        body.put("status", status);
        body.put("error", HttpStatus.valueOf(status).getReasonPhrase());
        body.put("message", message);
        return body;
    }

    @ExceptionHandler(ApiException.class)
    public ResponseEntity<String> handleApiException(ApiException ex) {
        return new ResponseEntity<>(ex.getMessage(), HttpStatus.BAD_REQUEST);
    }

    // The second, simpler @ExceptionHandler(IllegalArgumentException.class) has been REMOVED.
}