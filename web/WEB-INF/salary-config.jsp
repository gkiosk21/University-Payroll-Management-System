<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="model.SalaryConfig" %>
<%@ page import="java.text.DecimalFormat" %>
<!DOCTYPE html>
<html>
<head>
    <title>Salary Configuration</title>
    <style>
        body { font-family: Arial, sans-serif; }
        table { border-collapse: collapse; width: 80%; margin: 20px auto; }
        th, td { border: 1px solid #ccc; padding: 8px 12px; text-align: left; }
        th { background-color: #f0f0f0; }
        .container { width: 80%; margin: 20px auto; }
        .field { margin: 12px 0; }
        label { display: inline-block; width: 220px; }
        input[type="number"] { width: 150px; padding: 6px; }
        .error { color: red; margin-bottom: 15px; }
        .success { color: green; margin-bottom: 15px; }
        button { padding: 8px 20px; cursor: pointer; }
    </style>
</head>
<body>
<div class="container">
    <h1>Salary Configuration Management</h1>

    <%
        String errorMessage = (String) request.getAttribute("errorMessage");
        String successMessage = (String) request.getAttribute("successMessage");
        SalaryConfig salaryConfig = (SalaryConfig) request.getAttribute("currentConfig");
        DecimalFormat df = new DecimalFormat("#,##0.00");

        if (salaryConfig == null) {
            salaryConfig = new SalaryConfig();
        }
    %>

    <% if (errorMessage != null) { %>
    <p class="error"><%= errorMessage %></p>
    <% } %>

    <% if (successMessage != null) { %>
    <p class="success"><%= successMessage %></p>
    <% } %>

    <p><strong>Note:</strong> Salary decreases are not allowed per university policy.</p>

    <h2>Current Configuration</h2>
    <table>
        <thead>
            <tr>
                <th>Category</th>
                <th>Type</th>
                <th>Base Salary</th>
                <th>Special Allowance</th>
            </tr>
        </thead>
        <tbody>
            <tr>
                <td>Administrative</td>
                <td>Permanent</td>
                <td><%= df.format(salaryConfig.getAdminBaseSalary()) %> EUR</td>
                <td>-</td>
            </tr>
            <tr>
                <td>Faculty</td>
                <td>Permanent</td>
                <td><%= df.format(salaryConfig.getAcademicBaseSalary()) %> EUR</td>
                <td><%= df.format(salaryConfig.getResearchAllowance()) %> EUR (Research)</td>
            </tr>
            <tr>
                <td>Faculty</td>
                <td>Contract</td>
                <td>-</td>
                <td><%= df.format(salaryConfig.getLibraryAllowance()) %> EUR (Library)</td>
            </tr>
        </tbody>
    </table>

    <h2>Update Configuration</h2>
    <form method="post" action="<%= request.getContextPath() %>/salary/config">
        <h3>Base Salaries</h3>

        <div class="field">
            <label for="adminBaseSalary">Administrative Base Salary:</label>
            <input type="number"
                   id="adminBaseSalary"
                   name="adminBaseSalary"
                   step="0.01"
                   min="<%= salaryConfig.getAdminBaseSalary() %>"
                   value="<%= salaryConfig.getAdminBaseSalary() %>"
                   required>
            EUR (current: <%= df.format(salaryConfig.getAdminBaseSalary()) %> EUR)
        </div>

        <div class="field">
            <label for="academicBaseSalary">Faculty Base Salary:</label>
            <input type="number"
                   id="academicBaseSalary"
                   name="academicBaseSalary"
                   step="0.01"
                   min="<%= salaryConfig.getAcademicBaseSalary() %>"
                   value="<%= salaryConfig.getAcademicBaseSalary() %>"
                   required>
            EUR (current: <%= df.format(salaryConfig.getAcademicBaseSalary()) %> EUR)
        </div>

        <h3>Special Allowances</h3>

        <div class="field">
            <label for="researchAllowance">Research Allowance:</label>
            <input type="number"
                   id="researchAllowance"
                   name="researchAllowance"
                   step="0.01"
                   min="<%= salaryConfig.getResearchAllowance() %>"
                   value="<%= salaryConfig.getResearchAllowance() %>"
                   required>
            EUR (permanent faculty only)
        </div>

        <div class="field">
            <label for="libraryAllowance">Library Allowance:</label>
            <input type="number"
                   id="libraryAllowance"
                   name="libraryAllowance"
                   step="0.01"
                   min="<%= salaryConfig.getLibraryAllowance() %>"
                   value="<%= salaryConfig.getLibraryAllowance() %>"
                   required>
            EUR (contract faculty only)
        </div>

        <p>
            <button type="submit">Update Configuration</button>
        </p>
    </form>

    <p>
        <a href="<%= request.getContextPath() %>/salary/history">Salary History</a> |
        <a href="<%= request.getContextPath() %>/salaries/overview">Salary Overview</a> |
        <a href="<%= request.getContextPath() %>/employees">Employee List</a> |
        <a href="<%= request.getContextPath() %>/">Home</a>
    </p>
</div>
</body>
</html>
