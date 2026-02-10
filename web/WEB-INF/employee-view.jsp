<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="model.Employee" %>
<!DOCTYPE html>
<html>
<head>
    <title>Employee Details</title>
    <style>
        body { font-family: Arial, sans-serif; }
        table { border-collapse: collapse; width: 80%; margin: 20px auto; }
        th, td { border: 1px solid #ccc; padding: 8px 12px; text-align: left; }
        th { background-color: #f0f0f0; }
        .container { width: 80%; margin: 20px auto; }
        .field { margin: 6px 0; }
        .field-label { display: inline-block; width: 200px; font-weight: bold; }
        .success { color: green; margin-bottom: 15px; }
    </style>
</head>
<body>
<div class="container">
    <h1>Employee Details</h1>

    <%
        Employee e = (Employee) request.getAttribute("employee");
        String updatedParam = request.getParameter("updated");
        if ("true".equals(updatedParam)) {
    %>
    <p class="success">Employee updated successfully.</p>
    <% } %>

    <%
        if (e == null) {
    %>
    <p>No employee data.</p>
    <%
        } else {
    %>
    <div class="field">
        <span class="field-label">ID:</span>
        <span><%= e.getId() %></span>
    </div>
    <div class="field">
        <span class="field-label">Full name:</span>
        <span><%= e.getFullName() %></span>
    </div>
    <div class="field">
        <span class="field-label">Phone:</span>
        <span><%= e.getPhone() %></span>
    </div>
    <div class="field">
        <span class="field-label">Address:</span>
        <span><%= e.getAddress() %></span>
    </div>
    <div class="field">
        <span class="field-label">Bank:</span>
        <span><%= e.getBankName() %> / <%= e.getBankAccountNumber() %></span>
    </div>
    <div class="field">
        <span class="field-label">Marital status:</span>
        <span><%= e.getMaritalStatus() %></span>
    </div>
    <div class="field">
        <span class="field-label">Department:</span>
        <span><%= e.getDepartment() %></span>
    </div>
    <div class="field">
        <span class="field-label">Employment type:</span>
        <span><%= e.getEmploymentType() %></span>
    </div>
    <div class="field">
        <span class="field-label">Staff category:</span>
        <span><%= e.getStaffCategory() %></span>
    </div>
    <div class="field">
        <span class="field-label">Start date:</span>
        <span><%= e.getStartDate() %></span>
    </div>
    <div class="field">
        <span class="field-label">End date:</span>
        <span><%= e.getEndDate() %></span>
    </div>
    <div class="field">
        <span class="field-label">Active:</span>
        <span><%= e.isActive() ? "Yes" : "No" %></span>
    </div>
    <%
        if (e.isActive()) {
            Double monthlySalary = (Double) request.getAttribute("monthlySalary");
            if (monthlySalary != null && monthlySalary > 0) {
    %>
    <div class="field" style="margin-top: 15px; padding-top: 15px; border-top: 1px solid #ccc;">
        <span class="field-label">Monthly Salary:</span>
        <span><strong><%= String.format("%.2f", monthlySalary) %> EUR</strong></span>
    </div>
    <%
            }
        }
    %>
    <%
        }
    %>

    <p>
        <a href="<%= request.getContextPath() %>/employees">Back to Employees</a> |
        <a href="<%= request.getContextPath() %>/">Home</a>
    </p>

    <%
        if (e != null) {
    %>
    <p>
        <a href="<%= request.getContextPath() %>/employees/edit?id=<%= e.getId() %>">Edit Employee</a>
    </p>
    <%
        }
        if (e != null && e.isActive()) {
    %>
    <p>
        <a href="<%= request.getContextPath() %>/employees/terminate?id=<%= e.getId() %>">Fire employee</a>
    </p>
    <p>
        <a href="<%= request.getContextPath() %>/employees/pay?id=<%= e.getId() %>">View pay / salary details</a>
    </p>
    <%
        }
    %>

</div>
</body>
</html>
