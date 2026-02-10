<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="model.Employee" %>
<%@ page import="model.Child" %>
<%@ page import="enums.MaritalStatus" %>
<%@ page import="enums.EmploymentType" %>
<%@ page import="enums.StaffCategory" %>
<%@ page import="java.util.List" %>
<%@ page import="java.time.format.DateTimeFormatter" %>
<!DOCTYPE html>
<html>
<head>
    <title>Edit Employee</title>
    <style>
        body { font-family: Arial, sans-serif; }
        table { border-collapse: collapse; width: 80%; margin: 20px auto; }
        th, td { border: 1px solid #ccc; padding: 8px 12px; text-align: left; }
        th { background-color: #f0f0f0; }
        .container { width: 80%; margin: 20px auto; }
        .field { margin: 12px 0; }
        label { display: inline-block; width: 180px; }
        input[type="text"], input[type="date"], select { padding: 6px; width: 200px; }
        .error { color: red; margin-bottom: 15px; }
        button { padding: 8px 20px; cursor: pointer; margin-right: 10px; }
        .child-row { margin: 8px 0; }
        .remove-btn { padding: 4px 10px; }
    </style>
</head>
<body>
<div class="container">
    <h1>Edit Employee</h1>

    <%
        String errorMessage = (String) request.getAttribute("errorMessage");
        Employee emp = (Employee) request.getAttribute("employee");
        List<Child> children = (List<Child>) request.getAttribute("children");
        MaritalStatus[] maritalStatuses = (MaritalStatus[]) request.getAttribute("maritalStatuses");
        EmploymentType[] employmentTypes = (EmploymentType[]) request.getAttribute("employmentTypes");
        StaffCategory[] staffCategories = (StaffCategory[]) request.getAttribute("staffCategories");
        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    %>

    <% if (errorMessage != null) { %>
    <p class="error"><%= errorMessage %></p>
    <% } %>

    <% if (emp == null) { %>
    <p>No employee data to edit.</p>
    <p><a href="<%= request.getContextPath() %>/employees">Back to Employees</a></p>
    <% } else { %>

    <p><strong>Note:</strong> Start date must be 1st of month. End date must be last day of month.</p>

    <form method="post" action="<%= request.getContextPath() %>/employees/edit">
        <input type="hidden" name="id" value="<%= emp.getId() %>">

        <h2>Personal Information</h2>

        <div class="field">
            <label for="firstName">First Name:</label>
            <input type="text" id="firstName" name="firstName" value="<%= emp.getFirstName() != null ? emp.getFirstName() : "" %>" required>
        </div>

        <div class="field">
            <label for="lastName">Last Name:</label>
            <input type="text" id="lastName" name="lastName" value="<%= emp.getLastName() != null ? emp.getLastName() : "" %>" required>
        </div>

        <div class="field">
            <label for="phone">Phone:</label>
            <input type="text" id="phone" name="phone" value="<%= emp.getPhone() != null ? emp.getPhone() : "" %>" required>
        </div>

        <div class="field">
            <label for="address">Address:</label>
            <input type="text" id="address" name="address" value="<%= emp.getAddress() != null ? emp.getAddress() : "" %>" required>
        </div>

        <div class="field">
            <label for="maritalStatus">Marital Status:</label>
            <select id="maritalStatus" name="maritalStatus" required>
                <% for (MaritalStatus ms : maritalStatuses) { %>
                <option value="<%= ms.name() %>" <%= emp.getMaritalStatus() == ms ? "selected" : "" %>><%= ms.name() %></option>
                <% } %>
            </select>
        </div>

        <h2>Banking Information</h2>

        <div class="field">
            <label for="bankName">Bank Name:</label>
            <input type="text" id="bankName" name="bankName" value="<%= emp.getBankName() != null ? emp.getBankName() : "" %>" required>
        </div>

        <div class="field">
            <label for="bankAccountNumber">Account Number:</label>
            <input type="text" id="bankAccountNumber" name="bankAccountNumber" value="<%= emp.getBankAccountNumber() != null ? emp.getBankAccountNumber() : "" %>" required>
        </div>

        <h2>Employment Details</h2>

        <div class="field">
            <label for="department">Department:</label>
            <input type="text" id="department" name="department" value="<%= emp.getDepartment() != null ? emp.getDepartment() : "" %>" required>
        </div>

        <div class="field">
            <label for="staffCategory">Staff Category:</label>
            <select id="staffCategory" name="staffCategory" required>
                <% for (StaffCategory sc : staffCategories) { %>
                <option value="<%= sc.name() %>" <%= emp.getStaffCategory() == sc ? "selected" : "" %>><%= sc.name() %></option>
                <% } %>
            </select>
        </div>

        <div class="field">
            <label for="employmentType">Employment Type:</label>
            <select id="employmentType" name="employmentType" required>
                <% for (EmploymentType et : employmentTypes) { %>
                <option value="<%= et.name() %>" <%= emp.getEmploymentType() == et ? "selected" : "" %>><%= et.name() %></option>
                <% } %>
            </select>
        </div>

        <div class="field">
            <label for="startDate">Start Date:</label>
            <input type="date" id="startDate" name="startDate"
                   value="<%= emp.getStartDate() != null ? emp.getStartDate().format(dateFormatter) : "" %>" required>
            (must be 1st of month)
        </div>

        <div class="field">
            <label for="endDate">End Date:</label>
            <input type="date" id="endDate" name="endDate"
                   value="<%= emp.getEndDate() != null ? emp.getEndDate().format(dateFormatter) : "" %>">
            (leave empty if active)
        </div>

        <h2>Children</h2>
        <p>Children under 18 qualify for family allowance (5% per child).</p>

        <div id="children-container">
            <% if (children != null && !children.isEmpty()) {
                for (Child child : children) { %>
            <div class="child-row">
                <input type="hidden" name="childId" value="<%= child.getId() %>">
                <label>Birth Date:</label>
                <input type="date" name="childBirthDate" value="<%= child.getBirthDate() != null ? child.getBirthDate().format(dateFormatter) : "" %>">
                <button type="button" class="remove-btn">Remove</button>
            </div>
            <% }
            } %>
        </div>

        <p><button type="button" onclick="addChildRow()">+ Add Child</button></p>

        <p>
            <button type="submit">Save Changes</button>
            <a href="<%= request.getContextPath() %>/employees/view?id=<%= emp.getId() %>">Cancel</a>
        </p>
    </form>

    <% } %>

    <p>
        <a href="<%= request.getContextPath() %>/employees">Back to Employees</a> |
        <a href="<%= request.getContextPath() %>/">Home</a>
    </p>
</div>

<script>
    function addChildRow() {
        var container = document.getElementById('children-container');
        var div = document.createElement('div');
        div.className = 'child-row';

        var hiddenInput = document.createElement('input');
        hiddenInput.type = 'hidden';
        hiddenInput.name = 'childId';
        hiddenInput.value = 'new';

        var label = document.createElement('label');
        label.textContent = 'Birth Date:';

        var dateInput = document.createElement('input');
        dateInput.type = 'date';
        dateInput.name = 'childBirthDate';

        var removeBtn = document.createElement('button');
        removeBtn.type = 'button';
        removeBtn.className = 'remove-btn';
        removeBtn.textContent = 'Remove';
        removeBtn.addEventListener('click', function() {
            div.remove();
        });

        div.appendChild(hiddenInput);
        div.appendChild(label);
        div.appendChild(dateInput);
        div.appendChild(removeBtn);
        container.appendChild(div);
    }

    document.addEventListener('DOMContentLoaded', function() {
        var removeButtons = document.querySelectorAll('.remove-btn');
        removeButtons.forEach(function(btn) {
            btn.addEventListener('click', function() {
                this.parentElement.remove();
            });
        });
    });
</script>
</body>
</html>
