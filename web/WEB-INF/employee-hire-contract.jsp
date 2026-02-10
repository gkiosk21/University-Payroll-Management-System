<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="model.Employee" %>
<%@ page import="enums.MaritalStatus" %>
<%@ page import="enums.StaffCategory" %>
<!DOCTYPE html>
<html>
<head>
  <title>Hire Contract Employee</title>
  <style>
    body { font-family: Arial, sans-serif; }
    .container { width: 60%; margin: 20px auto; }
    .field { margin: 8px 0; }
    label { display: inline-block; width: 180px; }
    input, select { width: 250px; padding: 4px; }
    .error { color: red; margin-bottom: 10px; }
    .actions { margin-top: 15px; }
  </style>
</head>
<body>
<div class="container">
  <h1>Hire Contract Employee</h1>

  <%
    String error = (String) request.getAttribute("error");
    if (error != null) {
  %>
  <div class="error"><%= error %></div>
  <%
    }

    Employee e = (Employee) request.getAttribute("employee");
    String startDate = (String) request.getAttribute("startDate");
    String endDate   = (String) request.getAttribute("endDate");
    String baseSalary = (String) request.getAttribute("baseSalary");
    if (e == null) e = new Employee();
    if (startDate == null) startDate = "";
    if (endDate == null) endDate = "";
    if (baseSalary == null) baseSalary = "";

    String childBirthDate1 = (String) request.getAttribute("childBirthDate1");
    String childBirthDate2 = (String) request.getAttribute("childBirthDate2");
    String childBirthDate3 = (String) request.getAttribute("childBirthDate3");
    if (childBirthDate1 == null) childBirthDate1 = "";
    if (childBirthDate2 == null) childBirthDate2 = "";
    if (childBirthDate3 == null) childBirthDate3 = "";

    MaritalStatus[] maritalStatuses = (MaritalStatus[]) request.getAttribute("maritalStatuses");
    StaffCategory[] staffCategories = (StaffCategory[]) request.getAttribute("staffCategories");
  %>

  <form method="post" action="<%= request.getContextPath() %>/employees/hire-contract">
    <div class="field">
      <label for="firstName">First name:</label>
      <input type="text" id="firstName" name="firstName"
             value="<%= e.getFirstName() != null ? e.getFirstName() : "" %>" required>
    </div>

    <div class="field">
      <label for="lastName">Last name:</label>
      <input type="text" id="lastName" name="lastName"
             value="<%= e.getLastName() != null ? e.getLastName() : "" %>" required>
    </div>

    <div class="field">
      <label for="phone">Phone:</label>
      <input type="text" id="phone" name="phone"
             value="<%= e.getPhone() != null ? e.getPhone() : "" %>">
    </div>

    <div class="field">
      <label for="address">Address:</label>
      <input type="text" id="address" name="address"
             value="<%= e.getAddress() != null ? e.getAddress() : "" %>">
    </div>

    <div class="field">
      <label for="department">Department:</label>
      <input type="text" id="department" name="department"
             value="<%= e.getDepartment() != null ? e.getDepartment() : "" %>">
    </div>

    <div class="field">
      <label for="maritalStatus">Marital status:</label>
      <select id="maritalStatus" name="maritalStatus">
        <option value="">-- select --</option>
        <%
          if (maritalStatuses != null) {
            for (MaritalStatus ms : maritalStatuses) {
              boolean selected = e.getMaritalStatus() == ms;
        %>
        <option value="<%= ms.name() %>" <%= selected ? "selected" : "" %>>
          <%= ms.name() %>
        </option>
        <%
            }
          }
        %>
      </select>
    </div>

    <div class="field">
      <label for="staffCategory">Staff category:</label>
      <select id="staffCategory" name="staffCategory">
        <option value="">-- select --</option>
        <%
          if (staffCategories != null) {
            for (StaffCategory sc : staffCategories) {
              boolean selected = e.getStaffCategory() == sc;
        %>
        <option value="<%= sc.name() %>" <%= selected ? "selected" : "" %>>
          <%= sc.name() %>
        </option>
        <%
            }
          }
        %>
      </select>
    </div>

    <div class="field">
      <label for="bankName">Bank name:</label>
      <input type="text" id="bankName" name="bankName"
             value="<%= e.getBankName() != null ? e.getBankName() : "" %>">
    </div>

    <div class="field">
      <label for="bankAccountNumber">Bank account:</label>
      <input type="text" id="bankAccountNumber" name="bankAccountNumber"
             value="<%= e.getBankAccountNumber() != null ? e.getBankAccountNumber() : "" %>">
    </div>

    <div class="field">
      <label for="startDate">Start date:</label>
      <input type="text"
             id="startDate"
             name="startDate"
             placeholder="DD/MM/YYYY"
             pattern="^[0-3][0-9]/[0-1][0-9]/[0-9]{4}$"
             value="<%= startDate %>"
             required>
      <small>Format: DD/MM/YYYY (must be 1st of month and not in the past)</small>
    </div>

    <div class="field">
      <label for="endDate">End date (optional):</label>
      <input type="text"
             id="endDate"
             name="endDate"
             placeholder="DD/MM/YYYY"
             pattern="^[0-3][0-9]/[0-1][0-9]/[0-9]{4}$"
             value="<%= endDate %>">
      <small>Format: DD/MM/YYYY (can be empty)</small>
    </div>

    <div class="field">
      <label for="baseSalary">Base salary (€):</label>
      <input type="text"
             id="baseSalary"
             name="baseSalary"
             placeholder="e.g. 1500"
             pattern="^[0-9]+(\\.[0-9]{1,2})?$"
             value="<%= baseSalary %>"
             required>
    </div>

    <h3>Children (optional)</h3>

    <div class="field">
      <label for="childBirthDate1">Child 1 birth date:</label>
      <input type="text"
             id="childBirthDate1"
             name="childBirthDate1"
             placeholder="DD/MM/YYYY"
             pattern="^[0-3][0-9]/[0-1][0-9]/[0-9]{4}$"
             value="<%= childBirthDate1 %>">
    </div>

    <div class="field">
      <label for="childBirthDate2">Child 2 birth date:</label>
      <input type="text"
             id="childBirthDate2"
             name="childBirthDate2"
             placeholder="DD/MM/YYYY"
             pattern="^[0-3][0-9]/[0-1][0-9]/[0-9]{4}$"
             value="<%= childBirthDate2 %>">
    </div>

    <div class="field">
      <label for="childBirthDate3">Child 3 birth date:</label>
      <input type="text"
             id="childBirthDate3"
             name="childBirthDate3"
             placeholder="DD/MM/YYYY"
             pattern="^[0-3][0-9]/[0-1][0-9]/[0-9]{4}$"
             value="<%= childBirthDate3 %>">
    </div>

    <div class="actions">
      <button type="submit">Hire</button>
      <a href="<%= request.getContextPath() %>/employees">Cancel</a>
    </div>
  </form>
</div>
</body>
</html>
