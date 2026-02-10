package web;

import database.DatabaseConnection;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.Map;

@WebServlet(name = "EmployeePayServlet", urlPatterns = {"/employees/pay"})
public class EmployeePayServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String idParam = req.getParameter("id");
        if (idParam == null) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Missing employee id");
            return;
        }

        try {
            int id = Integer.parseInt(idParam);

            // Fetch employee salary data from the view
            Map<String, Object> salaryData = fetchSalaryBreakdownFromView(id);

            if (salaryData == null) {
                resp.sendError(HttpServletResponse.SC_NOT_FOUND, "Employee not found or inactive");
                return;
            }

            // Fetch payment history from employee_payment_summary view
            Map<String, Object> paymentHistory = fetchPaymentHistoryFromView(id);

            // Pass all data to JSP
            for (Map.Entry<String, Object> entry : salaryData.entrySet()) {
                req.setAttribute(entry.getKey(), entry.getValue());
            }

            if (paymentHistory != null) {
                for (Map.Entry<String, Object> entry : paymentHistory.entrySet()) {
                    req.setAttribute(entry.getKey(), entry.getValue());
                }
            }

            req.getRequestDispatcher("/WEB-INF/employee-pay.jsp").forward(req, resp);

        } catch (NumberFormatException e) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid employee id");
        } catch (Exception e) {
            throw new ServletException("Error loading employee pay details", e);
        }
    }

    /**
     * Fetch salary breakdown from employee_basic_details view and calculate components
     */
    private Map<String, Object> fetchSalaryBreakdownFromView(int employeeId) throws Exception {
        String sql = "SELECT * FROM employee_basic_details WHERE employee_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, employeeId);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    Map<String, Object> data = new HashMap<>();

                    // Employee basic info
                    data.put("employeeId", rs.getInt("employee_id"));
                    data.put("fullName", rs.getString("full_name"));
                    data.put("employmentType", rs.getString("employment_type"));
                    data.put("staffCategory", rs.getString("staff_category"));
                    data.put("maritalStatus", rs.getString("marital_status"));
                    data.put("department", rs.getString("department"));

                    java.sql.Date startDateSql = rs.getDate("start_date");
                    LocalDate startDate = startDateSql != null ? startDateSql.toLocalDate() : null;
                    data.put("startDate", startDate);

                    String employmentType = rs.getString("employment_type");
                    String staffCategory = rs.getString("staff_category");
                    String maritalStatus = rs.getString("marital_status");
                    int minorChildren = rs.getInt("minor_children_count");

                    // Calculate base salary
                    double baseSalary = 0.0;
                    if ("permanent".equals(employmentType)) {
                        if ("administrative".equals(staffCategory)) {
                            baseSalary = rs.getDouble("admin_base_salary");
                        } else if ("faculty".equals(staffCategory)) {
                            baseSalary = rs.getDouble("academic_base_salary");
                        }
                    } else if ("contract".equals(employmentType)) {
                        baseSalary = rs.getDouble("contract_monthly_salary");
                        if (rs.wasNull()) {
                            baseSalary = 0.0;
                        }
                    }
                    data.put("baseSalary", baseSalary);

                    // Calculate years of service
                    int yearsOfService = 0;
                    if (startDate != null) {
                        yearsOfService = (int) ChronoUnit.YEARS.between(startDate, LocalDate.now());
                    }
                    data.put("yearsOfService", yearsOfService);

                    // Calculate seniority increase (15% per year after first, permanent only)
                    double seniorityIncrease = 0.0;
                    if ("permanent".equals(employmentType) && yearsOfService > 1) {
                        seniorityIncrease = baseSalary * 0.15 * (yearsOfService - 1);
                    }
                    data.put("seniorityIncrease", seniorityIncrease);

                    // Calculate spouse allowance (5% if married)
                    double spouseAllowance = 0.0;
                    if ("married".equals(maritalStatus)) {
                        spouseAllowance = baseSalary * 0.05;
                    }
                    data.put("spouseAllowance", spouseAllowance);

                    // Minor children count
                    data.put("minorChildrenCount", minorChildren);

                    // Calculate child allowance (5% per minor child)
                    double childAllowance = 0.0;
                    if (minorChildren > 0) {
                        childAllowance = baseSalary * 0.05 * minorChildren;
                    }
                    data.put("childAllowance", childAllowance);

                    // Total family allowance
                    double familyAllowance = spouseAllowance + childAllowance;
                    data.put("familyAllowance", familyAllowance);

                    // Special allowance (research or library)
                    double specialAllowance = 0.0;
                    String specialAllowanceType = "None";

                    if ("permanent".equals(employmentType) && "faculty".equals(staffCategory)) {
                        specialAllowance = rs.getDouble("research_allowance");
                        if (!rs.wasNull() && specialAllowance > 0) {
                            specialAllowanceType = "Research Allowance";
                        }
                    } else if ("contract".equals(employmentType) && "faculty".equals(staffCategory)) {
                        specialAllowance = rs.getDouble("library_allowance");
                        if (!rs.wasNull() && specialAllowance > 0) {
                            specialAllowanceType = "Library Allowance";
                        }
                    }
                    data.put("specialAllowance", specialAllowance);
                    data.put("specialAllowanceType", specialAllowanceType);

                    // Calculate total monthly salary
                    double totalSalary = baseSalary + seniorityIncrease + familyAllowance + specialAllowance;
                    data.put("totalMonthlySalary", totalSalary);

                    return data;
                }
            }
        }

        return null;
    }

    /**
     * Fetch payment history from employee_payment_summary view
     */
    private Map<String, Object> fetchPaymentHistoryFromView(int employeeId) throws Exception {
        String sql = "SELECT * FROM employee_payment_summary WHERE employee_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, employeeId);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    Map<String, Object> history = new HashMap<>();

                    int totalPayments = rs.getInt("total_payments");
                    history.put("totalPayments", totalPayments);

                    if (totalPayments > 0) {
                        history.put("minPayment", rs.getDouble("min_payment"));
                        history.put("maxPayment", rs.getDouble("max_payment"));
                        history.put("avgPayment", rs.getDouble("avg_payment"));
                        history.put("totalPaid", rs.getDouble("total_paid"));

                        java.sql.Date lastPaymentDate = rs.getDate("last_payment_date");
                        if (lastPaymentDate != null) {
                            history.put("lastPaymentDate", lastPaymentDate.toLocalDate());
                        }
                    } else {
                        // No payment history
                        history.put("minPayment", 0.0);
                        history.put("maxPayment", 0.0);
                        history.put("avgPayment", 0.0);
                        history.put("totalPaid", 0.0);
                        history.put("lastPaymentDate", null);
                    }

                    return history;
                }
            }
        }

        return null;
    }
}
