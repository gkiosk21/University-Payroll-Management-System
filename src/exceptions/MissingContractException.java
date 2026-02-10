package exceptions;

public class MissingContractException extends Exception {
    public MissingContractException(int employeeId) {
        super("No active contract found for employee ID: " + employeeId);
    }
}
