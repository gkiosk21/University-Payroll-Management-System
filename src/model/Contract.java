package model;

import java.time.LocalDate;
/* Χρησιμοποιείται για:
 * - συμβασιούχους υπαλλήλους
 * - υπολογισμό μισθοδοσίας*/
public class Contract {

    private int id;
    private int employeeId;

    private LocalDate startDate;//ΠΡΕΠΕΙ να είναι 1η του μήνα (έλεγχος στο ValidationUtil)
    private LocalDate endDate;// ΠΡΕΠΕΙ να είναι τελευταία ημέρα του μήνα

    private double monthlySalary;

    public Contract() {}

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getEmployeeId() { return employeeId; }
    public void setEmployeeId(int employeeId) { this.employeeId = employeeId; }

    public LocalDate getStartDate() { return startDate; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }

    public LocalDate getEndDate() { return endDate; }
    public void setEndDate(LocalDate endDate) { this.endDate = endDate; }

    public double getMonthlySalary() { return monthlySalary; }
    public void setMonthlySalary(double monthlySalary) { this.monthlySalary = monthlySalary; }

    public boolean isActiveOn(LocalDate date) {
        return (startDate != null && !startDate.isAfter(date)) &&
                (endDate == null || !endDate.isBefore(date));
    }
}
