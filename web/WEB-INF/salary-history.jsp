<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List" %>
<%@ page import="java.util.Map" %>
<%@ page import="java.time.LocalDate" %>
<%@ page import="java.time.format.DateTimeFormatter" %>
<%@ page import="java.text.DecimalFormat" %>
<%@ page import="dao.impl.SalaryConfigDAOImpl.SalaryConfigHistoryEntry" %>
<%@ page import="enums.StaffCategory" %>
<%@ page import="service.ReportService.SalaryStats" %>
<%@ page import="web.SalaryHistoryServlet.MonthlyTrendData" %>
<!DOCTYPE html>
<html>
<head>
    <title>Salary History</title>
    <style>
        body { font-family: Arial, sans-serif; }
        table { border-collapse: collapse; width: 80%; margin: 20px auto; }
        th, td { border: 1px solid #ccc; padding: 8px 12px; text-align: left; }
        th { background-color: #f0f0f0; }
        .container { width: 80%; margin: 20px auto; }
        .field { margin: 12px 0; }
        label { display: inline-block; width: 100px; }
        input[type="date"] { padding: 6px; }
        .error { color: red; margin-bottom: 15px; }
        .success { color: green; }
        button { padding: 8px 20px; cursor: pointer; }
        .amount { text-align: right; }
    </style>
</head>
<body>
<div class="container">
    <h1>Salary History &amp; Trends Report</h1>

    <%
        String errorMessage = (String) request.getAttribute("errorMessage");
        DecimalFormat df = new DecimalFormat("#,##0.00");
        DecimalFormat pf = new DecimalFormat("+#,##0.00%;-#,##0.00%");
        DateTimeFormatter monthFormatter = DateTimeFormatter.ofPattern("MMM yyyy");
        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    %>

    <% if (errorMessage != null) { %>
    <p class="error"><%= errorMessage %></p>
    <% } %>

    <h2>Compare Time Periods</h2>
    <form method="get" action="<%= request.getContextPath() %>/salary/history">
        <div class="field">
            <label for="fromDate">From:</label>
            <input type="date" id="fromDate" name="fromDate"
                   value="<%= request.getParameter("fromDate") != null ? request.getParameter("fromDate") : "" %>">

            <label for="toDate" style="margin-left: 20px;">To:</label>
            <input type="date" id="toDate" name="toDate"
                   value="<%= request.getParameter("toDate") != null ? request.getParameter("toDate") : "" %>">

            <button type="submit" style="margin-left: 20px;">Compare</button>
        </div>
    </form>

    <%
        Double avgIncrease = (Double) request.getAttribute("avgIncrease");
        LocalDate fromDate = (LocalDate) request.getAttribute("fromDate");
        LocalDate toDate = (LocalDate) request.getAttribute("toDate");

        if (avgIncrease != null && fromDate != null && toDate != null) {
            Map<StaffCategory, SalaryStats> fromStats = (Map<StaffCategory, SalaryStats>) request.getAttribute("fromStats");
            Map<StaffCategory, SalaryStats> toStats = (Map<StaffCategory, SalaryStats>) request.getAttribute("toStats");
            Map<StaffCategory, Double> fromCost = (Map<StaffCategory, Double>) request.getAttribute("fromCost");
            Map<StaffCategory, Double> toCost = (Map<StaffCategory, Double>) request.getAttribute("toCost");
    %>

    <h2>Comparison Results</h2>
    <p>Comparing <strong><%= fromDate.format(monthFormatter) %></strong> to <strong><%= toDate.format(monthFormatter) %></strong></p>

    <p>
        <strong>Average Salary Change:</strong>
        <span class="<%= avgIncrease >= 0 ? "success" : "error" %>"><%= pf.format(avgIncrease) %></span>
    </p>

    <%
        double fromTotal = fromCost != null ? fromCost.values().stream().mapToDouble(d -> d).sum() : 0;
        double toTotal = toCost != null ? toCost.values().stream().mapToDouble(d -> d).sum() : 0;
        double costChange = fromTotal > 0 ? (toTotal - fromTotal) / fromTotal : 0;
    %>
    <p>
        <strong>Payroll Cost Change:</strong>
        <span class="<%= costChange >= 0 ? "success" : "error" %>"><%= pf.format(costChange) %></span>
        (<%= df.format(fromTotal) %> EUR -> <%= df.format(toTotal) %> EUR)
    </p>

    <h3><%= fromDate.format(monthFormatter) %> Stats</h3>
    <table>
        <thead>
            <tr>
                <th>Category</th>
                <th class="amount">Min</th>
                <th class="amount">Max</th>
                <th class="amount">Average</th>
            </tr>
        </thead>
        <tbody>
        <% if (fromStats != null) {
            for (Map.Entry<StaffCategory, SalaryStats> entry : fromStats.entrySet()) {
                SalaryStats stats = entry.getValue();
        %>
            <tr>
                <td><%= entry.getKey() %></td>
                <td class="amount"><%= df.format(stats.min) %> EUR</td>
                <td class="amount"><%= df.format(stats.max) %> EUR</td>
                <td class="amount"><%= df.format(stats.avg) %> EUR</td>
            </tr>
        <% } } %>
        </tbody>
    </table>

    <h3><%= toDate.format(monthFormatter) %> Stats</h3>
    <table>
        <thead>
            <tr>
                <th>Category</th>
                <th class="amount">Min</th>
                <th class="amount">Max</th>
                <th class="amount">Average</th>
            </tr>
        </thead>
        <tbody>
        <% if (toStats != null) {
            for (Map.Entry<StaffCategory, SalaryStats> entry : toStats.entrySet()) {
                SalaryStats stats = entry.getValue();
        %>
            <tr>
                <td><%= entry.getKey() %></td>
                <td class="amount"><%= df.format(stats.min) %> EUR</td>
                <td class="amount"><%= df.format(stats.max) %> EUR</td>
                <td class="amount"><%= df.format(stats.avg) %> EUR</td>
            </tr>
        <% } } %>
        </tbody>
    </table>

    <% } %>

    <h2>Monthly Payroll Trends</h2>
    <%
        List<MonthlyTrendData> trendData = (List<MonthlyTrendData>) request.getAttribute("trendData");
        if (trendData != null && !trendData.isEmpty()) {
    %>
    <table>
        <thead>
            <tr>
                <th>Month</th>
                <th class="amount">Employees Paid</th>
                <th class="amount">Total Payroll</th>
                <th class="amount">Average Salary</th>
            </tr>
        </thead>
        <tbody>
        <% for (MonthlyTrendData trend : trendData) { %>
            <tr>
                <td><%= trend.getMonth().format(monthFormatter) %></td>
                <td class="amount"><%= trend.getEmployeeCount() %></td>
                <td class="amount"><%= df.format(trend.getTotalPayroll()) %> EUR</td>
                <td class="amount"><%= df.format(trend.getAvgSalary()) %> EUR</td>
            </tr>
        <% } %>
        </tbody>
    </table>
    <% } else { %>
    <p>No payment data available. Run payroll to generate trend data.</p>
    <% } %>

    <h2>Salary Configuration History</h2>
    <%
        List<SalaryConfigHistoryEntry> configHistory = (List<SalaryConfigHistoryEntry>) request.getAttribute("configHistory");
        if (configHistory != null && !configHistory.isEmpty()) {
    %>
    <table>
        <thead>
            <tr>
                <th>Effective Date</th>
                <th>Staff Category</th>
                <th>Employment Type</th>
                <th class="amount">Base Salary</th>
                <th class="amount">Research Allowance</th>
                <th class="amount">Library Allowance</th>
                <th>Status</th>
            </tr>
        </thead>
        <tbody>
        <% for (SalaryConfigHistoryEntry entry : configHistory) { %>
            <tr>
                <td><%= entry.effectiveDate.format(dateFormatter) %></td>
                <td><%= entry.staffCategory %></td>
                <td><%= entry.employmentType %></td>
                <td class="amount"><%= df.format(entry.baseSalary) %> EUR</td>
                <td class="amount">
                    <%= entry.researchAllowance > 0 ? df.format(entry.researchAllowance) + " EUR" : "-" %>
                </td>
                <td class="amount">
                    <%= entry.libraryAllowance > 0 ? df.format(entry.libraryAllowance) + " EUR" : "-" %>
                </td>
                <td>
                    <% if (entry.isCurrent) { %>
                        <span class="success">CURRENT</span>
                    <% } else { %>
                        Historical
                    <% } %>
                </td>
            </tr>
        <% } %>
        </tbody>
    </table>
    <% } else { %>
    <p>No salary configuration history available.</p>
    <% } %>

    <p>
        <a href="<%= request.getContextPath() %>/salary/config">Salary Configuration</a> |
        <a href="<%= request.getContextPath() %>/salaries/overview">Salary Overview</a> |
        <a href="<%= request.getContextPath() %>/">Home</a>
    </p>
</div>
</body>
</html>
