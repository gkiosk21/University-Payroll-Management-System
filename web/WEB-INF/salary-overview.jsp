<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List" %>
<%@ page import="java.util.Map" %>
<!DOCTYPE html>
<html>
<head>
    <title>Salary Overview</title>
    <style>
        body { font-family: Arial, sans-serif; }
        table { border-collapse: collapse; width: 80%; margin: 20px auto; }
        th, td { border: 1px solid #ccc; padding: 8px 12px; text-align: left; }
        th { background-color: #f0f0f0; }
        .container { width: 80%; margin: 20px auto; }
        .stats-table { width: 60%; margin: 10px 0; }
        .stats-table td { font-weight: bold; }
    </style>
</head>
<body>
<div class="container">
    <h1>Salary Overview</h1>

    <%
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> employees = (List<Map<String, Object>>) request.getAttribute("employees");
        @SuppressWarnings("unchecked")
        Map<String, Object> statistics = (Map<String, Object>) request.getAttribute("statistics");

        if (employees == null || employees.isEmpty()) {
    %>
    <p>No active employees found.</p>
    <%
    } else {
        int totalEmployees = (Integer) statistics.get("totalEmployees");
        double avgBaseSalary = (Double) statistics.get("avgBaseSalary");
        double minBaseSalary = (Double) statistics.get("minBaseSalary");
        double maxBaseSalary = (Double) statistics.get("maxBaseSalary");
        int permanentCount = (Integer) statistics.get("permanentCount");
        int contractCount = (Integer) statistics.get("contractCount");
        int adminCount = (Integer) statistics.get("adminCount");
        int facultyCount = (Integer) statistics.get("facultyCount");
    %>

    <h2>Summary Statistics</h2>
    <table class="stats-table">
        <tr>
            <td>Total Active Employees:</td>
            <td><%= totalEmployees %></td>
        </tr>
        <tr>
            <td>Permanent:</td>
            <td><%= permanentCount %></td>
        </tr>
        <tr>
            <td>Contract:</td>
            <td><%= contractCount %></td>
        </tr>
        <tr>
            <td>Administrative:</td>
            <td><%= adminCount %></td>
        </tr>
        <tr>
            <td>Faculty:</td>
            <td><%= facultyCount %></td>
        </tr>
        <tr>
            <td>Average Base Salary:</td>
            <td>€<%= String.format("%.2f", avgBaseSalary) %></td>
        </tr>
        <tr>
            <td>Min Base Salary:</td>
            <td>€<%= String.format("%.2f", minBaseSalary) %></td>
        </tr>
        <tr>
            <td>Max Base Salary:</td>
            <td>€<%= String.format("%.2f", maxBaseSalary) %></td>
        </tr>
    </table>

    <h2>All Active Employees</h2>

    <table>
        <thead>
        <tr>
            <th>ID</th>
            <th>Full Name</th>
            <th>Employment Type</th>
            <th>Staff Category</th>
            <th>Marital Status</th>
            <th>Base Salary</th>
            <th>Special Allowance</th>
            <th>Actions</th>
        </tr>
        </thead>
        <tbody>
        <%
            for (Map<String, Object> emp : employees) {
                int employeeId = (Integer) emp.get("employeeId");
                String fullName = (String) emp.get("fullName");
                String employmentType = (String) emp.get("employmentType");
                String staffCategory = (String) emp.get("staffCategory");
                String maritalStatus = (String) emp.get("maritalStatus");
                double baseSalary = (Double) emp.get("baseSalary");
                double specialAllowance = (Double) emp.get("specialAllowance");
        %>
        <tr>
            <td><%= employeeId %></td>
            <td><%= fullName %></td>
            <td><%= employmentType %></td>
            <td><%= staffCategory %></td>
            <td><%= maritalStatus %></td>
            <td>€<%= String.format("%.2f", baseSalary) %></td>
            <td><%= specialAllowance > 0 ? "€" + String.format("%.2f", specialAllowance) : "—" %></td>
            <td>
                <a href="<%= request.getContextPath() %>/employees/view?id=<%= employeeId %>">View</a>
                |
                <a href="<%= request.getContextPath() %>/employees/pay?id=<%= employeeId %>">Pay Details</a>
            </td>
        </tr>
        <%
            }
        %>
        </tbody>
    </table>

    <%
        }
    %>

    <p><a href="<%= request.getContextPath() %>/">Back to Home</a></p>
</div>
</body>
</html>
