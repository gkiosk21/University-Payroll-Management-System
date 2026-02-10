package exceptions;

public class SalaryDecreaseException extends Exception {
    public SalaryDecreaseException(double previous, double current) {
        super("Salary decrease detected: old=" + previous + ", new=" + current);
    }
}
