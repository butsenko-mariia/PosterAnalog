package BusinessLogicLayer.Exceptions;

// HTTP 401 (див. GlobalExceptionHandler)
public class UnauthorizedException extends RuntimeException {
    public UnauthorizedException(String message) {
        super(message);
    }
}
