<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List" %>
<%@ page import="java.util.Map" %>
<%@ page import="java.text.DecimalFormat" %>
<%@ page import="model.Employee" %>
<!DOCTYPE html>
<html>
<head>
    <title>Active Employees – Monthly Pay</title>
    <style>
        body { font-family: Arial, sans-serif; }
        table { border-collapse: collapse; width: 90%; margin: 20px auto; }
        th, td { border: 1px solid #ccc; padding: 8px 12px; text-align: left; }
        th { background-color: #f0f0f0; }
        .container { width: 90%; margin: 20px auto; }
        .error { color: red; margin-bottom: 10px; }
    </style>
</head>
<body>
<div class="container">
    <h1>Active Employees – Monthly Pay</h1>

    <%
        String error = (String) request.getAttribute("error");
        if (error != null) {
    %>
    <div class="error"><%= error %></div>
    <%
        }

        List<Employee> employees = (List<Employee>) request.getAttribute("employees");
        Map<Integer, Double> salaries =
                (Map<Integer, Double>) request.getAttribute("salaries");
        String payrollDate = (String) request.getAttribute("payrollDate");

        DecimalFormat df = new DecimalFormat("#,##0.00");
    %>

    <form method="get" action="<%= request.getContextPath() %>/employees/active">
        <label for="date">Payroll date:</label>
        <input type="text"
               id="date"
               name="date"
               placeholder="DD/MM/YYYY"
               pattern="^[0-3][0-9]/[0-1][0-9]/[0-9]{4}$"
               value="<%= payrollDate != null ? payrollDate : "" %>">
        <button type="submit">Show</button>
    </form>

    <table>
        <thead>
        <tr>
            <th>ID</th>
            <th>Full name</th>
            <th>Employment type</th>
            <th>Staff category</th>
            <th>Department</th>
            <th>Active?</th>
            <th>Monthly pay</th>
            <th>Actions</th>
        </tr>
        </thead>
        <tbody>
        <%
            if (employees != null) {
                for (Employee e : employees) {
                    Double sal = (salaries != null) ? salaries.get(e.getId()) : null;
        %>
        <tr>
            <td><%= e.getId() %></td>
            <td><%= e.getFullName() %></td>
            <td><%= e.getEmploymentType() %></td>
            <td><%= e.getStaffCategory() %></td>
            <td><%= e.getDepartment() %></td>
            <td><%= e.isActive() ? "Yes" : "No" %></td>
            <td>
                <%= (sal != null) ? df.format(sal) + " €" : "-" %>
            </td>
            <td>
                <a href="<%= request.getContextPath() %>/employees/view?id=<%= e.getId() %>">View</a>
                | <a href="<%= request.getContextPath() %>/employees/terminate?id=<%= e.getId() %>">Fire</a>
            </td>
        </tr>
        <%
                }
            }
        %>
        </tbody>
    </table>

    <p>
        <a href="<%= request.getContextPath() %>/employees">Back to all employees</a> |
        <a href="<%= request.getContextPath() %>/">Home</a>
    </p>
</div>
</body>
</html>
