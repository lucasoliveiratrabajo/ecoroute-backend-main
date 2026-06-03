package ECORoutePES22.ECORoute.ExceptionHandler;

import ECORoutePES22.ECORoute.ExceptionHandler.exception.NotFoundException;
import ECORoutePES22.ECORoute.ExceptionHandler.exception.UnauthorisedException;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/*
to create a new error, make a new exception runtime on the exception package
then define handler here with @ExceptionHandler(exception.class)
return an ApiError with the status and URI
 */

@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(NotFoundException.class)
    public ResponseEntity<ApiError> handleNotFound(
            NotFoundException ex,
            HttpServletRequest request
    ) {
        ApiError error = new ApiError(
                ex.getMessage(),
                HttpStatus.NOT_FOUND,
                request.getRequestURI() //extracting url
        );
        return new ResponseEntity<>(error, HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(UnauthorisedException.class)
    public ResponseEntity<ApiError> handleUnauthorisedException(
            UnauthorisedException ex,
            HttpServletRequest request
    ) {
        ApiError error = new ApiError(
                ex.getMessage(),
                HttpStatus.UNAUTHORIZED,
                request.getRequestURI() //extracting url
        );
        return new ResponseEntity<>(error, HttpStatus.UNAUTHORIZED);
    }
}
