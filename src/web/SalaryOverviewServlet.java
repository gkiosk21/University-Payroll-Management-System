package web;

import database.DatabaseConnection;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@WebServlet(name = "SalaryOverviewServlet", urlPatterns = {"/salaries/overview"})
public class SalaryOverviewServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        try {
            // Fetch all active employees with salaries from the view
            List<Map<String, Object>> employees = fetchActiveEmployeeSalaries();

            // Calculate summary statistics
            Map<String, Object> statistics = calculateStatistics(employees);

            req.setAttribute("employees", employees);
            req.setAttribute("statistics", statistics);

            req.getRequestDispatcher("/WEB-INF/salary-overview.jsp").forward(req, resp);

        } catch (Exception e) {
            throw new ServletException("Error loading salary overview", e);
        }
    }

    /**
     * Fetch all employees from active_employee_salaries view
     */
    private List<Map<String, Object>> fetchActiveEmployeeSalaries() throws Exception {
        String sql = "SELECT * FROM active_employee_salaries ORDER BY staff_category, employment_type, full_name";
        List<Map<String, Object>> employees = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Map<String, Object> employee = new HashMap<>();
                employee.put("employeeId", rs.getInt("employee_id"));
                employee.put("fullName", rs.getString("full_name"));
                employee.put("employmentType", rs.getString("employment_type"));
                employee.put("staffCategory", rs.getString("staff_category"));
                employee.put("maritalStatus", rs.getString("marital_status"));
                employee.put("baseSalary", rs.getDouble("base_salary"));
                employee.put("specialAllowance", rs.getDouble("special_allowance"));

                employees.add(employee);
            }
        }

        return employees;
    }

    /**
     * Calculate summary statistics from employee data
     */
    private Map<String, Object> calculateStatistics(List<Map<String, Object>> employees) {
        Map<String, Object> stats = new HashMap<>();

        if (employees.isEmpty()) {
            stats.put("totalEmployees", 0);
            stats.put("avgBaseSalary", 0.0);
            stats.put("minBaseSalary", 0.0);
            stats.put("maxBaseSalary", 0.0);
            return stats;
        }

        int totalEmployees = employees.size();
        double totalBaseSalary = 0.0;
        double minBaseSalary = Double.MAX_VALUE;
        double maxBaseSalary = Double.MIN_VALUE;

        // Count by employment type and staff category
        int permanentCount = 0;
        int contractCount = 0;
        int adminCount = 0;
        int facultyCount = 0;

        for (Map<String, Object> emp : employees) {
            double baseSalary = (Double) emp.get("baseSalary");
            totalBaseSalary += baseSalary;

            if (baseSalary < minBaseSalary) minBaseSalary = baseSalary;
            if (baseSalary > maxBaseSalary) maxBaseSalary = baseSalary;

            String employmentType = (String) emp.get("employmentType");
            String staffCategory = (String) emp.get("staffCategory");

            if ("permanent".equals(employmentType)) permanentCount++;
            if ("contract".equals(employmentType)) contractCount++;
            if ("administrative".equals(staffCategory)) adminCount++;
            if ("faculty".equals(staffCategory)) facultyCount++;
        }

        stats.put("totalEmployees", totalEmployees);
        stats.put("avgBaseSalary", totalBaseSalary / totalEmployees);
        stats.put("minBaseSalary", minBaseSalary);
        stats.put("maxBaseSalary", maxBaseSalary);
        stats.put("permanentCount", permanentCount);
        stats.put("contractCount", contractCount);
        stats.put("adminCount", adminCount);
        stats.put("facultyCount", facultyCount);

        return stats;
    }
}
