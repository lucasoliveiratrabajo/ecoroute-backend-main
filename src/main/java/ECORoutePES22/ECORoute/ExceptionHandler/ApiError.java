package ECORoutePES22.ECORoute.ExceptionHandler;

import org.springframework.http.HttpStatus;

public class ApiError {
    private final String message;
    private final int status;
    private final String error;
    private final String path;

    public ApiError(String message, HttpStatus status, String path) {
        this.message = message;
        this.status = status.value();
        this.error = status.getReasonPhrase();
        this.path = path;
    }

    public String getMessage()
    {
        return message;
    }
    public String getError()
    {
        return error;
    }
    public int getStatus()
    {
        return status;
    }
    public String getPath()
    {
        return path;
    }
}
