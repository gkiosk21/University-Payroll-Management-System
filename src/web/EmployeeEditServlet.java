package web;

import dao.ChildDAO;
import dao.EmployeeDAO;
import dao.impl.ChildDAOImpl;
import dao.impl.EmployeeDAOImpl;
import enums.EmploymentType;
import enums.MaritalStatus;
import enums.StaffCategory;
import model.Child;
import model.Employee;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

@WebServlet(name = "EmployeeEditServlet", urlPatterns = {"/employees/edit"})
public class EmployeeEditServlet extends HttpServlet {

    private EmployeeDAO employeeDAO;
    private ChildDAO childDAO;

    @Override
    public void init() throws ServletException {
        employeeDAO = new EmployeeDAOImpl();
        childDAO = new ChildDAOImpl();
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String idParam = req.getParameter("id");
        if (idParam == null || idParam.isEmpty()) {
            resp.sendRedirect(req.getContextPath() + "/employees");
            return;
        }

        try {
            int id = Integer.parseInt(idParam);
            Employee employee = employeeDAO.findById(id);

            if (employee == null) {
                req.setAttribute("errorMessage", "Employee not found.");
                req.getRequestDispatcher("/WEB-INF/employee-edit.jsp").forward(req, resp);
                return;
            }

            List<Child> children = childDAO.findByEmployee(id);

            req.setAttribute("employee", employee);
            req.setAttribute("children", children);
            req.setAttribute("maritalStatuses", MaritalStatus.values());
            req.setAttribute("employmentTypes", EmploymentType.values());
            req.setAttribute("staffCategories", StaffCategory.values());

            req.getRequestDispatcher("/WEB-INF/employee-edit.jsp").forward(req, resp);

        } catch (NumberFormatException e) {
            resp.sendRedirect(req.getContextPath() + "/employees");
        } catch (Exception e) {
            throw new ServletException("Error loading employee for edit", e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        req.setCharacterEncoding("UTF-8");

        String idParam = req.getParameter("id");
        if (idParam == null || idParam.isEmpty()) {
            resp.sendRedirect(req.getContextPath() + "/employees");
            return;
        }

        try {
            int id = Integer.parseInt(idParam);
            Employee employee = employeeDAO.findById(id);

            if (employee == null) {
                req.setAttribute("errorMessage", "Employee not found.");
                req.getRequestDispatcher("/WEB-INF/employee-edit.jsp").forward(req, resp);
                return;
            }

            // Update employee fields from form
            employee.setFirstName(req.getParameter("firstName"));
            employee.setLastName(req.getParameter("lastName"));
            employee.setPhone(req.getParameter("phone"));
            employee.setAddress(req.getParameter("address"));
            employee.setBankName(req.getParameter("bankName"));
            employee.setBankAccountNumber(req.getParameter("bankAccountNumber"));
            employee.setDepartment(req.getParameter("department"));

            // Parse marital status
            String maritalStatusParam = req.getParameter("maritalStatus");
            if (maritalStatusParam != null && !maritalStatusParam.isEmpty()) {
                employee.setMaritalStatus(MaritalStatus.valueOf(maritalStatusParam));
            }

            // Parse employment type
            String employmentTypeParam = req.getParameter("employmentType");
            if (employmentTypeParam != null && !employmentTypeParam.isEmpty()) {
                employee.setEmploymentType(EmploymentType.valueOf(employmentTypeParam));
            }

            // Parse staff category
            String staffCategoryParam = req.getParameter("staffCategory");
            if (staffCategoryParam != null && !staffCategoryParam.isEmpty()) {
                employee.setStaffCategory(StaffCategory.valueOf(staffCategoryParam));
            }

            // Parse dates
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

            String startDateParam = req.getParameter("startDate");
            if (startDateParam != null && !startDateParam.isEmpty()) {
                LocalDate startDate = LocalDate.parse(startDateParam, formatter);
                // Validate: start date must be 1st of month
                if (startDate.getDayOfMonth() != 1) {
                    req.setAttribute("errorMessage", "Start date must be the 1st of a month.");
                    reloadFormData(req, employee, id);
                    req.getRequestDispatcher("/WEB-INF/employee-edit.jsp").forward(req, resp);
                    return;
                }
                employee.setStartDate(startDate);
            }

            String endDateParam = req.getParameter("endDate");
            if (endDateParam != null && !endDateParam.isEmpty()) {
                LocalDate endDate = LocalDate.parse(endDateParam, formatter);
                // Validate: end date must be last day of month
                if (endDate.getDayOfMonth() != endDate.lengthOfMonth()) {
                    req.setAttribute("errorMessage", "End date must be the last day of a month.");
                    reloadFormData(req, employee, id);
                    req.getRequestDispatcher("/WEB-INF/employee-edit.jsp").forward(req, resp);
                    return;
                }
                employee.setEndDate(endDate);
            } else {
                employee.setEndDate(null);
            }

            // Save employee updates
            employeeDAO.update(employee);

            // Handle children updates
            updateChildren(req, id);

            // Redirect to employee view page with success message
            resp.sendRedirect(req.getContextPath() + "/employees/view?id=" + id + "&updated=true");

        } catch (DateTimeParseException e) {
            req.setAttribute("errorMessage", "Invalid date format. Please use the date picker.");
            try {
                int id = Integer.parseInt(idParam);
                Employee employee = employeeDAO.findById(id);
                reloadFormData(req, employee, id);
            } catch (Exception ex) {
                throw new ServletException("Error reloading form data", ex);
            }
            req.getRequestDispatcher("/WEB-INF/employee-edit.jsp").forward(req, resp);
        } catch (IllegalArgumentException e) {
            req.setAttribute("errorMessage", e.getMessage());
            try {
                int id = Integer.parseInt(idParam);
                Employee employee = employeeDAO.findById(id);
                reloadFormData(req, employee, id);
            } catch (Exception ex) {
                throw new ServletException("Error reloading form data", ex);
            }
            req.getRequestDispatcher("/WEB-INF/employee-edit.jsp").forward(req, resp);
        } catch (Exception e) {
            throw new ServletException("Error updating employee", e);
        }
    }

    private void reloadFormData(HttpServletRequest req, Employee employee, int employeeId) throws Exception {
        req.setAttribute("employee", employee);
        req.setAttribute("children", childDAO.findByEmployee(employeeId));
        req.setAttribute("maritalStatuses", MaritalStatus.values());
        req.setAttribute("employmentTypes", EmploymentType.values());
        req.setAttribute("staffCategories", StaffCategory.values());
    }

    private void updateChildren(HttpServletRequest req, int employeeId) throws Exception {
        // Get existing children
        List<Child> existingChildren = childDAO.findByEmployee(employeeId);

        // Get new children birth dates from form
        String[] childBirthDates = req.getParameterValues("childBirthDate");
        String[] childIds = req.getParameterValues("childId");

        // Track which existing children should be kept
        List<Integer> keepChildIds = new ArrayList<>();

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

        if (childBirthDates != null && childIds != null) {
            for (int i = 0; i < childBirthDates.length; i++) {
                String birthDateStr = childBirthDates[i];
                String childIdStr = (i < childIds.length) ? childIds[i] : "";

                if (birthDateStr == null || birthDateStr.isEmpty()) {
                    continue;
                }

                LocalDate birthDate = LocalDate.parse(birthDateStr, formatter);

                if (childIdStr != null && !childIdStr.isEmpty() && !childIdStr.equals("new")) {
                    // Update existing child
                    int childId = Integer.parseInt(childIdStr);
                    keepChildIds.add(childId);

                    // Find and update child
                    for (Child c : existingChildren) {
                        if (c.getId() == childId) {
                            c.setBirthDate(birthDate);
                            childDAO.update(c);
                            break;
                        }
                    }
                } else {
                    // Insert new child
                    Child newChild = new Child();
                    newChild.setEmployeeId(employeeId);
                    newChild.setBirthDate(birthDate);
                    childDAO.insert(newChild);
                }
            }
        }

        // Delete children that were removed
        for (Child c : existingChildren) {
            if (!keepChildIds.contains(c.getId())) {
                childDAO.delete(c.getId());
            }
        }
    }
}
