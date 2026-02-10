<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="model.Employee" %>
<!DOCTYPE html>
<html>
<head>
    <title>Terminate Employee</title>
    <style>
        body { font-family: Arial, sans-serif; }
        .container { width: 60%; margin: 20px auto; }
        .field { margin: 8px 0; }
        label { display: inline-block; width: 200px; }
        input { width: 200px; padding: 4px; }
        .error { color: red; margin-bottom: 10px; }
    </style>
</head>
<body>
<div class="container">
    <%
        Employee e = (Employee) request.getAttribute("employee");
        String error = (String) request.getAttribute("error");
        String endDate = (String) request.getAttribute("endDate");
        if (endDate == null) endDate = "";
    %>

    <h1>Terminate Employee</h1>

    <p>Employee: <strong><%= e.getFullName() %></strong> (ID: <%= e.getId() %>)</p>

    <% if (error != null) { %>
    <div class="error"><%= error %></div>
    <% } %>

    <form method="post" action="<%= request.getContextPath() %>/employees/terminate">
        <input type="hidden" name="id" value="<%= e.getId() %>">

        <div class="field">
            <label for="endDate">Termination date:</label>
            <input type="text"
                   id="endDate"
                   name="endDate"
                   placeholder="DD/MM/YYYY"
                   pattern="^[0-3][0-9]/[0-1][0-9]/[0-9]{4}$"
                   value="<%= endDate %>" required>
            <small>(must be last day of month and not before start date – HY360 rules)</small>
        </div>

        <div class="field">
            <button type="submit">Confirm Termination</button>
            <a href="<%= request.getContextPath() %>/employees/view?id=<%= e.getId() %>">Cancel</a>
        </div>
    </form>
</div>
</body>
</html>
