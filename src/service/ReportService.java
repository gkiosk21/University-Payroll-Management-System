package service;

import model.*;
import enums.*;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;
import dao.*;
/* Δεν τροποποιεί δεδομένα.
 * Κάνει ΜΟΝΟ αναγνώσεις (read-only).
 */
public class ReportService {

    private final EmployeeDAO employeeDAO;
    private final PaymentDAO paymentDAO;

    public ReportService(EmployeeDAO employeeDAO, PaymentDAO paymentDAO) {
        this.employeeDAO = employeeDAO;
        this.paymentDAO = paymentDAO;
    }



    //PAYROLL PER CATEGORY (LIST OF PAYMENTS)

    /**
     * Επιστρέφει όλες τις πληρωμές για έναν μήνα,
     * ταξινομημένες ανά κατηγορία προσωπικού.
     */
    public Map<StaffCategory, List<Payment>> getPayrollByCategory(LocalDate monthEnd) throws Exception {

        // Βρες όλες τις πληρωμές του μήνα
        List<Payment> payments = paymentDAO.findByMonth(monthEnd);

        // Φόρτωσε όλους τους υπαλλήλους (για mapping)
        Map<Integer, Employee> employees =
                employeeDAO.findAll().stream()
                        .collect(Collectors.toMap(Employee::getId, e -> e));

        // Ομαδοποίηση ανά StaffCategory
        Map<StaffCategory, List<Payment>> result = new HashMap<>();

        for (Payment p : payments) {
            Employee e = employees.get(p.getEmployeeId());
            StaffCategory cat = e.getStaffCategory();

            result.computeIfAbsent(cat, k -> new ArrayList<>()).add(p);
        }

        return result;
    }



    //MIN / MAX / AVG salary per category

    public Map<StaffCategory, SalaryStats> getSalaryStats(LocalDate from, LocalDate to) throws Exception {

        List<Payment> payments = paymentDAO.findByPeriod(from, to);
        Map<Integer, Employee> employees =
                employeeDAO.findAll().stream()
                        .collect(Collectors.toMap(Employee::getId, e -> e));

        Map<StaffCategory, List<Double>> grouped = new HashMap<>();

        //Ομαδοποίηση ποσών μισθών ανά κατηγορία
        for (Payment p : payments) {
            StaffCategory cat = employees.get(p.getEmployeeId()).getStaffCategory();
            grouped.computeIfAbsent(cat, k -> new ArrayList<>()).add(p.getTotalAmount());
        }

        Map<StaffCategory, SalaryStats> stats = new HashMap<>();

        for (Map.Entry<StaffCategory, List<Double>> entry : grouped.entrySet()) {
            List<Double> list = entry.getValue();
            SalaryStats s = new SalaryStats();

            s.min = list.stream().min(Double::compare).orElse(0.0);
            s.max = list.stream().max(Double::compare).orElse(0.0);
            s.avg = list.stream().mapToDouble(d -> d).average().orElse(0.0);

            stats.put(entry.getKey(), s);
        }

        return stats;
    }



    //AVERAGE SALARY INCREASE over a period

    public double getAverageSalaryIncrease(LocalDate from, LocalDate to) throws Exception {

        List<Payment> firstPayments = paymentDAO.findByMonth(from);
        List<Payment> lastPayments = paymentDAO.findByMonth(to);

        if (firstPayments.isEmpty() || lastPayments.isEmpty())
            return 0.0;

        // Map<employeeId, amount> - use merge function to handle duplicates (keep first)
        Map<Integer, Double> first = firstPayments.stream()
                .collect(Collectors.toMap(Payment::getEmployeeId, Payment::getTotalAmount, (a, b) -> a));

        Map<Integer, Double> last = lastPayments.stream()
                .collect(Collectors.toMap(Payment::getEmployeeId, Payment::getTotalAmount, (a, b) -> a));

        double totalIncreasePercent = 0;
        int count = 0;

        for (Integer id : first.keySet()) {
            if (!last.containsKey(id)) continue;

            double oldSalary = first.get(id);
            double newSalary = last.get(id);

            if (oldSalary > 0) {
                double percent = (newSalary - oldSalary) / oldSalary;
                totalIncreasePercent += percent;
                count++;
            }
        }

        if (count == 0) return 0.0;

        return totalIncreasePercent / count; // μέσο ποσοστό αύξησης
    }




    /**
     * Επιστρέφει πλήρες report υπαλλήλου:
     * - στοιχεία υπαλλήλου
     * - όλες τις πληρωμές της περιόδου
     */
    public EmployeePayrollInfo getEmployeePayrollInfo(int employeeId, LocalDate from, LocalDate to) throws Exception {

        Employee e = employeeDAO.findById(employeeId);
        if (e == null) throw new IllegalArgumentException("Employee not found");

        List<Payment> payments = paymentDAO.findByEmployeeAndPeriod(employeeId, from, to);

        return new EmployeePayrollInfo(e, payments);
    }



    //TOTAL PAYROLL COST PER CATEGORY

    public Map<StaffCategory, Double> getTotalPayrollCost(LocalDate from, LocalDate to) throws Exception {

        List<Payment> payments = paymentDAO.findByPeriod(from, to);

        Map<Integer, Employee> employees =
                employeeDAO.findAll().stream()
                        .collect(Collectors.toMap(Employee::getId, e -> e));

        Map<StaffCategory, Double> totals = new HashMap<>();

        for (Payment p : payments) {
            StaffCategory cat = employees.get(p.getEmployeeId()).getStaffCategory();

            totals.put(cat, totals.getOrDefault(cat, 0.0) + p.getTotalAmount());
        }

        return totals;
    }


    public static class SalaryStats {
        public double min;
        public double max;
        public double avg;
    }

    public static class EmployeePayrollInfo {
        public Employee employee;
        public List<Payment> payments;

        public EmployeePayrollInfo(Employee employee, List<Payment> payments) {
            this.employee = employee;
            this.payments = payments;
        }
    }
}
