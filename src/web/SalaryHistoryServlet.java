package web;

import dao.EmployeeDAO;
import dao.PaymentDAO;
import dao.impl.EmployeeDAOImpl;
import dao.impl.PaymentDAOImpl;
import dao.impl.SalaryConfigDAOImpl;
import dao.impl.SalaryConfigDAOImpl.SalaryConfigHistoryEntry;
import enums.StaffCategory;
import model.Payment;
import service.ReportService;
import service.ReportService.SalaryStats;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@WebServlet(name = "SalaryHistoryServlet", urlPatterns = {"/salary/history"})
public class SalaryHistoryServlet extends HttpServlet {

    private ReportService reportService;
    private SalaryConfigDAOImpl salaryConfigDAO;
    private PaymentDAO paymentDAO;

    @Override
    public void init() throws ServletException {
        EmployeeDAO employeeDAO = new EmployeeDAOImpl();
        paymentDAO = new PaymentDAOImpl();
        reportService = new ReportService(employeeDAO, paymentDAO);
        salaryConfigDAO = new SalaryConfigDAOImpl();
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        try {
            // Get salary configuration history
            List<SalaryConfigHistoryEntry> configHistory = salaryConfigDAO.getConfigHistory();
            req.setAttribute("configHistory", configHistory);

            // Get available payment months for period selection
            List<LocalDate> availableMonths = getAvailablePaymentMonths();
            req.setAttribute("availableMonths", availableMonths);

            // Check if comparison is requested
            String fromDateStr = req.getParameter("fromDate");
            String toDateStr = req.getParameter("toDate");

            if (fromDateStr != null && toDateStr != null && !fromDateStr.isEmpty() && !toDateStr.isEmpty()) {
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
                LocalDate fromDate = LocalDate.parse(fromDateStr, formatter);
                LocalDate toDate = LocalDate.parse(toDateStr, formatter);

                // Calculate average salary increase
                double avgIncrease = reportService.getAverageSalaryIncrease(fromDate, toDate);
                req.setAttribute("avgIncrease", avgIncrease);

                // Get salary stats for both periods
                Map<StaffCategory, SalaryStats> fromStats = reportService.getSalaryStats(
                        fromDate.withDayOfMonth(1), fromDate);
                Map<StaffCategory, SalaryStats> toStats = reportService.getSalaryStats(
                        toDate.withDayOfMonth(1), toDate);

                req.setAttribute("fromStats", fromStats);
                req.setAttribute("toStats", toStats);
                req.setAttribute("fromDate", fromDate);
                req.setAttribute("toDate", toDate);

                // Calculate total payroll cost for both periods
                Map<StaffCategory, Double> fromCost = reportService.getTotalPayrollCost(
                        fromDate.withDayOfMonth(1), fromDate);
                Map<StaffCategory, Double> toCost = reportService.getTotalPayrollCost(
                        toDate.withDayOfMonth(1), toDate);

                req.setAttribute("fromCost", fromCost);
                req.setAttribute("toCost", toCost);
            }

            // Get monthly trend data (last 12 months if available)
            List<MonthlyTrendData> trendData = calculateMonthlyTrends();
            req.setAttribute("trendData", trendData);

            req.getRequestDispatcher("/WEB-INF/salary-history.jsp").forward(req, resp);

        } catch (DateTimeParseException e) {
            req.setAttribute("errorMessage", "Invalid date format. Please use the date picker.");
            try {
                req.setAttribute("configHistory", salaryConfigDAO.getConfigHistory());
                req.setAttribute("availableMonths", getAvailablePaymentMonths());
            } catch (Exception ex) {
                throw new ServletException("Error loading data", ex);
            }
            req.getRequestDispatcher("/WEB-INF/salary-history.jsp").forward(req, resp);
        } catch (Exception e) {
            throw new ServletException("Error loading salary history", e);
        }
    }

    /**
     * Get list of months that have payment data
     */
    private List<LocalDate> getAvailablePaymentMonths() throws Exception {
        List<LocalDate> months = new ArrayList<>();

        // Get payments from last 3 years
        LocalDate now = LocalDate.now();
        LocalDate threeYearsAgo = now.minusYears(3);

        List<Payment> payments = paymentDAO.findByPeriod(threeYearsAgo, now);

        for (Payment p : payments) {
            LocalDate month = p.getPaymentDate().withDayOfMonth(1);
            if (!months.contains(month)) {
                months.add(month);
            }
        }

        // Sort descending (most recent first)
        months.sort((a, b) -> b.compareTo(a));

        return months;
    }

    /**
     * Calculate monthly salary trends
     */
    private List<MonthlyTrendData> calculateMonthlyTrends() throws Exception {
        List<MonthlyTrendData> trends = new ArrayList<>();

        LocalDate now = LocalDate.now();
        LocalDate oneYearAgo = now.minusYears(1);

        List<Payment> payments = paymentDAO.findByPeriod(oneYearAgo, now);

        // Group by month
        Map<LocalDate, List<Payment>> byMonth = new java.util.TreeMap<>();
        for (Payment p : payments) {
            LocalDate month = p.getPaymentDate().withDayOfMonth(1);
            byMonth.computeIfAbsent(month, k -> new ArrayList<>()).add(p);
        }

        // Calculate stats for each month
        for (Map.Entry<LocalDate, List<Payment>> entry : byMonth.entrySet()) {
            MonthlyTrendData data = new MonthlyTrendData();
            data.month = entry.getKey();
            data.employeeCount = entry.getValue().size();
            data.totalPayroll = entry.getValue().stream()
                    .mapToDouble(Payment::getTotalAmount).sum();
            data.avgSalary = data.totalPayroll / data.employeeCount;

            trends.add(data);
        }

        return trends;
    }

    /**
     * Data class for monthly trend information
     */
    public static class MonthlyTrendData {
        public LocalDate month;
        public int employeeCount;
        public double totalPayroll;
        public double avgSalary;

        public LocalDate getMonth() { return month; }
        public int getEmployeeCount() { return employeeCount; }
        public double getTotalPayroll() { return totalPayroll; }
        public double getAvgSalary() { return avgSalary; }
    }
}
