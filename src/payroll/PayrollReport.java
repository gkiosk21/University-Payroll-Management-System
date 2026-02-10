package payroll;

import model.Employee;
import model.Payment;
import enums.*;

import java.time.LocalDate;
import java.util.*;
/* Σκοπός:
 * Να συγκεντρώνει τα αποτελέσματα της μισθοδοσίας
 * χωρίς να περιέχει business logic ή database access.
 */
public class PayrollReport {

    private final LocalDate payrollDate;
    private final List<Entry> entries = new ArrayList<>();

    public PayrollReport(LocalDate payrollDate) {
        this.payrollDate = payrollDate;
    }


    //Add entry (called by service.PayrollService)

    public void addPayment(Employee employee, Payment payment) {
        entries.add(new Entry(employee, payment));
    }

    public LocalDate getPayrollDate() {
        return payrollDate;
    }

    public List<Entry> getEntries() {
        return Collections.unmodifiableList(entries);
    }


    //Compute total payroll cost

    public double getTotalCost() {
        return entries.stream()
                .mapToDouble(e -> e.payment.getTotalAmount())
                .sum();
    }


    // Compute payroll cost per staff category

    public Map<StaffCategory, Double> getCostByCategory() {

        Map<StaffCategory, Double> totals = new HashMap<>();

        for (Entry e : entries) {
            StaffCategory category = e.employee.getStaffCategory();
            totals.put(
                    category,
                    totals.getOrDefault(category, 0.0) + e.payment.getTotalAmount()
            );
        }

        return totals;
    }


    // Compute number of employees per category (optional)

    public Map<StaffCategory, Integer> getEmployeeCountByCategory() {

        Map<StaffCategory, Integer> result = new HashMap<>();

        for (Entry e : entries) {
            StaffCategory category = e.employee.getStaffCategory();
            result.put(category, result.getOrDefault(category, 0) + 1);
        }

        return result;
    }


    /*
     * Εσωτερική κλάση που συνδυάζει:
     * - έναν υπάλληλο
     * - την αντίστοιχη πληρωμή του
     */
    public static class Entry {

        private final Employee employee;
        private final Payment payment;

        public Entry(Employee employee, Payment payment) {
            this.employee = employee;
            this.payment = payment;
        }

        public Employee getEmployee() {
            return employee;
        }

        public Payment getPayment() {
            return payment;
        }
    }
}
