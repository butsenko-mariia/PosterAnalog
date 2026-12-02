package BusinessLogicLayer.Exceptions;

// HTTP 400 (див. GlobalExceptionHandler)
public class BadRequestException extends RuntimeException {
    public BadRequestException(String message) {
        super(message);
    }
}
