package exceptions;

public class EmployeeNotFoundException extends Exception {
    public EmployeeNotFoundException(int id) {
        super("Employee with ID " + id + " not found.");
    }
}
