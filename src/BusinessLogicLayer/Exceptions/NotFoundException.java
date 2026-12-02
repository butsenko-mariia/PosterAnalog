package BusinessLogicLayer.Exceptions;

// HTTP 404 (див. GlobalExceptionHandler)
public class NotFoundException extends RuntimeException {
    public NotFoundException(String message) {
        super(message);
    }
}
