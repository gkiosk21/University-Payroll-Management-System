<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html>
<head>
    <title>Employee Salary Breakdown</title>
    <style>
        body { font-family: Arial, sans-serif; }
        table { border-collapse: collapse; width: 80%; margin: 20px auto; }
        th, td { border: 1px solid #ccc; padding: 8px 12px; text-align: left; }
        th { background-color: #f0f0f0; }
        .container { width: 80%; margin: 20px auto; }
        .info-label { font-weight: bold; display: inline-block; width: 180px; }
        .total-row { background-color: #f0f0f0; font-weight: bold; }
    </style>
</head>
<body>
<div class="container">
    <%
        String fullName = (String) request.getAttribute("fullName");
        Integer employeeId = (Integer) request.getAttribute("employeeId");
        String employmentType = (String) request.getAttribute("employmentType");
        String staffCategory = (String) request.getAttribute("staffCategory");
        String maritalStatus = (String) request.getAttribute("maritalStatus");
        String department = (String) request.getAttribute("department");
        Integer yearsOfService = (Integer) request.getAttribute("yearsOfService");
        Integer minorChildren = (Integer) request.getAttribute("minorChildrenCount");

        Double baseSalary = (Double) request.getAttribute("baseSalary");
        Double seniorityIncrease = (Double) request.getAttribute("seniorityIncrease");
        Double spouseAllowance = (Double) request.getAttribute("spouseAllowance");
        Double childAllowance = (Double) request.getAttribute("childAllowance");
        Double familyAllowance = (Double) request.getAttribute("familyAllowance");
        Double specialAllowance = (Double) request.getAttribute("specialAllowance");
        String specialAllowanceType = (String) request.getAttribute("specialAllowanceType");
        Double totalSalary = (Double) request.getAttribute("totalMonthlySalary");

        if (fullName == null) {
    %>
    <p>No salary data available.</p>
    <%
    } else {
    %>

    <h1>Salary Breakdown</h1>

    <h2>Employee Information</h2>
    <p>
        <span class="info-label">Employee:</span> <%= fullName %> (ID: <%= employeeId %>)<br>
        <span class="info-label">Department:</span> <%= department %><br>
        <span class="info-label">Employment Type:</span> <%= employmentType %><br>
        <span class="info-label">Staff Category:</span> <%= staffCategory %><br>
        <span class="info-label">Years of Service:</span> <%= yearsOfService %> year<%= yearsOfService != 1 ? "s" : "" %><br>
        <span class="info-label">Marital Status:</span> <%= maritalStatus %><br>
        <span class="info-label">Minor Children:</span> <%= minorChildren %>
    </p>

    <h2>Monthly Salary Components</h2>

    <table>
            <thead>
            <tr>
                <th>Component</th>
                <th>Details</th>
                <th>Amount (€)</th>
            </tr>
            </thead>
            <tbody>
            <tr>
                <td>Base Salary</td>
                <td><% if ("permanent".equals(employmentType)) { %>Base salary for <%= staffCategory %> staff<% } else { %>Contract fixed salary<% } %></td>
                <td>€<%= String.format("%.2f", baseSalary) %></td>
            </tr>
            <tr>
                <td>Seniority Increase</td>
                <td><% if (seniorityIncrease > 0) { %>15% × <%= yearsOfService - 1 %> years<% } else { %>Not applicable<% } %></td>
                <td>€<%= String.format("%.2f", seniorityIncrease) %></td>
            </tr>
            <tr>
                <td>Spouse Allowance</td>
                <td><% if (spouseAllowance > 0) { %>5% (married)<% } else { %>Not applicable<% } %></td>
                <td>€<%= String.format("%.2f", spouseAllowance) %></td>
            </tr>
            <tr>
                <td>Child Allowance</td>
                <td><% if (childAllowance > 0) { %>5% × <%= minorChildren %> child<%= minorChildren > 1 ? "ren" : "" %><% } else { %>No minor children<% } %></td>
                <td>€<%= String.format("%.2f", childAllowance) %></td>
            </tr>
            <tr>
                <td>Special Allowance</td>
                <td><% if (specialAllowance > 0) { %><%= specialAllowanceType %><% } else { %>Not applicable<% } %></td>
                <td>€<%= String.format("%.2f", specialAllowance) %></td>
            </tr>
            <tr class="total-row">
                <td colspan="2"><strong>TOTAL MONTHLY SALARY</strong></td>
                <td><strong>€<%= String.format("%.2f", totalSalary) %></strong></td>
            </tr>
            </tbody>
        </table>

    <%
        Integer totalPayments = (Integer) request.getAttribute("totalPayments");
        if (totalPayments != null && totalPayments > 0) {
            Double minPayment = (Double) request.getAttribute("minPayment");
            Double maxPayment = (Double) request.getAttribute("maxPayment");
            Double avgPayment = (Double) request.getAttribute("avgPayment");
            Double totalPaid = (Double) request.getAttribute("totalPaid");
            java.time.LocalDate lastPaymentDate = (java.time.LocalDate) request.getAttribute("lastPaymentDate");
    %>
    <h2>Payment History Summary</h2>

    <table>
        <tbody>
        <tr>
            <td>Total Payments Received</td>
            <td><%= totalPayments %> payment<%= totalPayments > 1 ? "s" : "" %></td>
        </tr>
        <tr>
            <td>Last Payment Date</td>
            <td><%= lastPaymentDate != null ? lastPaymentDate : "N/A" %></td>
        </tr>
        <tr>
            <td>Minimum Payment</td>
            <td>€<%= String.format("%.2f", minPayment) %></td>
        </tr>
        <tr>
            <td>Maximum Payment</td>
            <td>€<%= String.format("%.2f", maxPayment) %></td>
        </tr>
        <tr>
            <td>Average Payment</td>
            <td>€<%= String.format("%.2f", avgPayment) %></td>
        </tr>
        <tr class="total-row">
            <td><strong>Total Amount Paid (Lifetime)</strong></td>
            <td><strong>€<%= String.format("%.2f", totalPaid) %></strong></td>
        </tr>
        </tbody>
    </table>
    <%
        } else if (totalPayments != null) {
    %>
    <h2>Payment History Summary</h2>
    <p>No payment history found. This employee has not received any payments yet.</p>
    <% } %>

    <p>
        <a href="<%= request.getContextPath() %>/employees/view?id=<%= employeeId %>">Back to Employee Details</a>
    </p>

    <%
        }
    %>
</div>
</body>
</html>
