<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html>
<head>
    <title>HY360 Payroll – Home</title>
    <style>
        body { font-family: Arial, sans-serif; }
        .container { width: 80%; margin: 20px auto; }
        a { text-decoration: none; color: #0066cc; }
        a:hover { text-decoration: underline; }
    </style>
</head>
<body>
<div class="container">
    <h1>HY360 Payroll – Home Page</h1>

    <h2>Employee Management</h2>
    <p>
        <a href="<%= request.getContextPath() %>/employees">
            View All Employees
        </a>
    </p>

    <h2>Salary Management</h2>
    <p>
        <a href="<%= request.getContextPath() %>/salaries/overview">
            Salary Overview (All Active Employees)
        </a>
    </p>
    <p>
        <a href="<%= request.getContextPath() %>/salary/config">
            Salary Configuration (Base Salaries &amp; Allowances)
        </a>
    </p>
    <p>
        <a href="<%= request.getContextPath() %>/salary/history">
            Salary History &amp; Trends Report
        </a>
    </p>

</div>
</body>
</html>
