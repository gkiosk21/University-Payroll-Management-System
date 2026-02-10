package model;

import enums.EmploymentType;
import enums.MaritalStatus;
import enums.StaffCategory;

import java.time.LocalDate;

public class Employee {

    private int id;
    private String firstName;
    private String lastName;
    private String phone;
    private String address;
    private String bankAccountNumber;
    private String bankName;

    private MaritalStatus maritalStatus;

    private double monthlySalary; // NEW

    public double getMonthlySalary() { return monthlySalary; }
    public void setMonthlySalary(double monthlySalary) { this.monthlySalary = monthlySalary; }


    private LocalDate startDate;
    private LocalDate endDate;

    private String department;

    private EmploymentType employmentType;
    private StaffCategory staffCategory;

    private boolean isActive;

    public Employee() {}

    // ================= GETTERS / SETTERS =================

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }

    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public String getBankAccountNumber() { return bankAccountNumber; }
    public void setBankAccountNumber(String bankAccountNumber) {
        this.bankAccountNumber = bankAccountNumber;
    }

    public String getBankName() { return bankName; }
    public void setBankName(String bankName) { this.bankName = bankName; }

    public MaritalStatus getMaritalStatus() { return maritalStatus; }
    public void setMaritalStatus(MaritalStatus maritalStatus) {
        this.maritalStatus = maritalStatus;
    }

    public LocalDate getStartDate() { return startDate; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }

    public LocalDate getEndDate() { return endDate; }
    public void setEndDate(LocalDate endDate) { this.endDate = endDate; }

    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }

    public EmploymentType getEmploymentType() { return employmentType; }
    public void setEmploymentType(EmploymentType employmentType) {
        this.employmentType = employmentType;
    }

    public StaffCategory getStaffCategory() { return staffCategory; }
    public void setStaffCategory(StaffCategory staffCategory) {
        this.staffCategory = staffCategory;
    }

    public boolean isActive() { return isActive; }
    public void setActive(boolean active) { isActive = active; }

    // ================= UTILITY =================

    public boolean isPermanent() {
        return employmentType == EmploymentType.PERMANENT;
    }

    public boolean isContract() {
        return employmentType == EmploymentType.CONTRACT;
    }

    public boolean isMarried() {
        return maritalStatus == MaritalStatus.MARRIED;
    }

    public String getFullName() {
        return firstName + " " + lastName;
    }

    // ================= VALIDATION METHODS =================

    /**
     * Check if start date is valid (1st of month)
     * Uses DateUtil for consistency
     */
    public boolean isValidStartDate() {
        if (startDate == null) return false;
        return util.DateUtil.isFirstOfMonth(startDate);
    }

    /**
     * Check if end date is valid (last day of month, or null)
     * Uses DateUtil for consistency
     */
    public boolean isValidEndDate() {
        if (endDate == null) return true; // null is valid (no end date)
        return util.DateUtil.isLastOfMonth(endDate);
    }

    /**
     * Check if employee is active on a specific date
     *
     * Active means:
     * - Started on or before the given date
     * - AND (no end date OR ended on or after the given date)
     *
     * @param date The date to check activity for
     * @return true if employee is active on that date
     */
    public boolean isActiveOn(LocalDate date) {
        if (date == null) return false;

        // Must have started by this date
        if (startDate == null || startDate.isAfter(date)) {
            return false;
        }

        // If no end date, still active
        if (endDate == null) {
            return true;
        }

        // If has end date, check it's not before the given date
        return !endDate.isBefore(date);
    }
}
