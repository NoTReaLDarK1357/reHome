package ir.aut.ce.ap.frontend.exception;


public class ApiException extends RuntimeException {
    public ApiException(String message) {
        super(message);
    }
}