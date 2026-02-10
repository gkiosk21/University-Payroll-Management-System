package exceptions;

public class PayrollProcessingException extends Exception {
    public PayrollProcessingException(String message) {
        super(message);
    }

    public PayrollProcessingException(String message, Throwable cause) {
        super(message, cause);
    }
}
