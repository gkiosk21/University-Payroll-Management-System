package model;

import java.time.LocalDate;

/**
 * Payment - Represents a monthly payroll payment
 *
 * Stores detailed breakdown of salary components:
 * - Base salary/contract amount
 * - Years of service bonus (for permanent staff)
 * - Family allowance (spouse + children)
 * - Special allowance (research/library for faculty)
 */
public class Payment {

    private int id;
    private int employeeId;
    private LocalDate paymentDate;

    // Detailed salary breakdown
    private double baseAmount;
    private double yearsServiceBonus;
    private double familyAllowance;
    private double specialAllowance;

    public Payment() {}

    // ================= GETTERS / SETTERS =================

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getEmployeeId() { return employeeId; }
    public void setEmployeeId(int employeeId) { this.employeeId = employeeId; }

    public LocalDate getPaymentDate() { return paymentDate; }
    public void setPaymentDate(LocalDate paymentDate) { this.paymentDate = paymentDate; }

    public double getBaseAmount() { return baseAmount; }
    public void setBaseAmount(double baseAmount) { this.baseAmount = baseAmount; }

    public double getYearsServiceBonus() { return yearsServiceBonus; }
    public void setYearsServiceBonus(double yearsServiceBonus) {
        this.yearsServiceBonus = yearsServiceBonus;
    }

    public double getFamilyAllowance() { return familyAllowance; }
    public void setFamilyAllowance(double familyAllowance) {
        this.familyAllowance = familyAllowance;
    }

    public double getSpecialAllowance() { return specialAllowance; }
    public void setSpecialAllowance(double specialAllowance) {
        this.specialAllowance = specialAllowance;
    }

    /**
     * Calculate total from components (3NF - derived value not stored)
     */
    public double getTotalAmount() {
        return baseAmount + yearsServiceBonus + familyAllowance + specialAllowance;
    }

    @Override
    public String toString() {
        return String.format("Payment[id=%d, employee=%d, date=%s, total=%.2f]",
                id, employeeId, paymentDate, getTotalAmount());
    }
}