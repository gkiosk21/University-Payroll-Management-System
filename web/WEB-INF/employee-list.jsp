<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List" %>
<%@ page import="model.Employee" %>
<!DOCTYPE html>
<html>
<head>
  <title>Employees</title>
  <style>
    body { font-family: Arial, sans-serif; }
    table { border-collapse: collapse; width: 80%; margin: 20px auto; }
    th, td { border: 1px solid #ccc; padding: 8px 12px; text-align: left; }
    th { background-color: #f0f0f0; }
    .container { width: 80%; margin: 20px auto; }
  </style>
</head>
<body>
<div class="container">
  <h1>Employees</h1>

  <%
    List<Employee> employees = (List<Employee>) request.getAttribute("employees");
  %>

  <p>
    <a href="<%= request.getContextPath() %>/employees/hire">
      Hire permanent employee
    </a>
    |
    <a href="<%= request.getContextPath() %>/employees/hire-contract">
      Hire contract employee
    </a>

  </p>
  <p>
    <a href="<%= request.getContextPath() %>/employees/active">
      View active employees with monthly pay
    </a>
  </p>


  <table>
    <thead>
    <tr>
      <th>ID</th>
      <th>Full name</th>
      <th>Employment type</th>
      <th>Staff category</th>
      <th>Department</th>
      <th>Active</th>
      <th>Actions</th>
    </tr>
    </thead>
    <tbody>
    <%
      if (employees != null) {
        for (Employee e : employees) {
    %>
    <tr>
      <td><%= e.getId() %></td>
      <td><%= e.getFullName() %></td>
      <td><%= e.getEmploymentType() %></td>
      <td><%= e.getStaffCategory() %></td>
      <td><%= e.getDepartment() %></td>
      <td><%= e.isActive() ? "Yes" : "No" %></td>
      <td>
        <a href="<%= request.getContextPath() %>/employees/view?id=<%= e.getId() %>">View</a>
        | <a href="<%= request.getContextPath() %>/employees/terminate?id=<%= e.getId() %>">
        Fire
      </a>
      </td>
    </tr>
    <%
        }
      }
    %>
    </tbody>
  </table>

  <p><a href="<%= request.getContextPath() %>/">Back to Home</a></p>
</div>
</body>
</html>
