package BusinessLogicLayer.Exceptions;

// HTTP 403 (див. GlobalExceptionHandler)
public class ForbiddenException extends RuntimeException {
    public ForbiddenException(String message) {
        super(message);
    }
}
