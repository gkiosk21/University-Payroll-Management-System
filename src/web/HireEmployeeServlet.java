package web;

import dao.ChildDAO;
import dao.impl.ChildDAOImpl;
import enums.MaritalStatus;
import enums.StaffCategory;
import exceptions.InvalidDateException;
import exceptions.InvalidEmployeeDataException;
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

@WebServlet(name = "HireEmployeeServlet", urlPatterns = {"/employees/hire"})
public class HireEmployeeServlet extends HttpServlet {

    private EmployeeService employeeService;

    @Override
    public void init() throws ServletException {
        employeeService = new EmployeeService();
    }

    private void prepareFormData(HttpServletRequest req) {
        // send enum values to JSP
        req.setAttribute("maritalStatuses", MaritalStatus.values());
        req.setAttribute("staffCategories", StaffCategory.values());
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        prepareFormData(req);
        req.getRequestDispatcher("/WEB-INF/employee-hire.jsp")
                .forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String firstName = req.getParameter("firstName");
        String lastName = req.getParameter("lastName");
        String phone = req.getParameter("phone");
        String address = req.getParameter("address");
        String department = req.getParameter("department");
        String bankName = req.getParameter("bankName");
        String bankAccountNumber = req.getParameter("bankAccountNumber");
        String maritalStatusStr = req.getParameter("maritalStatus");
        String staffCategoryStr = req.getParameter("staffCategory");
        String startDateStr = req.getParameter("startDate");

        // children (up to 3 for now – you can add more fields easily)
        String childBirthDate1 = req.getParameter("childBirthDate1");
        String childBirthDate2 = req.getParameter("childBirthDate2");
        String childBirthDate3 = req.getParameter("childBirthDate3");

        Employee employee = new Employee();
        employee.setFirstName(firstName);
        employee.setLastName(lastName);
        employee.setPhone(phone);
        employee.setAddress(address);
        employee.setDepartment(department);
        employee.setBankName(bankName);
        employee.setBankAccountNumber(bankAccountNumber);

        try {
            if (maritalStatusStr != null && !maritalStatusStr.isBlank()) {
                employee.setMaritalStatus(MaritalStatus.valueOf(maritalStatusStr));
            }

            if (staffCategoryStr != null && !staffCategoryStr.isBlank()) {
                employee.setStaffCategory(StaffCategory.valueOf(staffCategoryStr));
            }

            if (startDateStr == null || startDateStr.isBlank()) {
                throw new InvalidDateException("Start date is required");
            }

            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");

            LocalDate startDate;
            try {
                startDate = LocalDate.parse(startDateStr, formatter);
            } catch (DateTimeParseException ex) {
                req.setAttribute("error", "Invalid start date format. Use DD/MM/YYYY");
                prepareFormAndReturn(req, resp, employee, startDateStr,
                        childBirthDate1, childBirthDate2, childBirthDate3);
                return;
            }

            // Parse children birth dates (optional)
            List<LocalDate> childBirthDates = new ArrayList<>();
            try {
                if (childBirthDate1 != null && !childBirthDate1.isBlank()) {
                    childBirthDates.add(LocalDate.parse(childBirthDate1, formatter));
                }
                if (childBirthDate2 != null && !childBirthDate2.isBlank()) {
                    childBirthDates.add(LocalDate.parse(childBirthDate2, formatter));
                }
                if (childBirthDate3 != null && !childBirthDate3.isBlank()) {
                    childBirthDates.add(LocalDate.parse(childBirthDate3, formatter));
                }
            } catch (DateTimeParseException ex) {
                req.setAttribute("error", "Invalid child birth date format. Use DD/MM/YYYY");
                prepareFormAndReturn(req, resp, employee, startDateStr,
                        childBirthDate1, childBirthDate2, childBirthDate3);
                return;
            }

            // Hire permanent employee (sets employmentType, validates rules, inserts Employee)
            employeeService.hirePermanent(employee, startDate);

            // At this point, EmployeeDAOImpl has set the ID on the employee object
            if (!childBirthDates.isEmpty()) {
                ChildDAO childDAO = new ChildDAOImpl();
                for (LocalDate birthDate : childBirthDates) {
                    Child child = new Child();
                    child.setEmployeeId(employee.getId());
                    child.setBirthDate(birthDate);
                    childDAO.insert(child);
                }
            }

            // On success redirect to list
            resp.sendRedirect(req.getContextPath() + "/employees");

        } catch (InvalidDateException | InvalidEmployeeDataException e) {
            req.setAttribute("error", e.getMessage());
            prepareFormAndReturn(req, resp, employee, startDateStr,
                    childBirthDate1, childBirthDate2, childBirthDate3);
        } catch (IllegalArgumentException e) {
            // from enums or other illegal arguments
            req.setAttribute("error", "Invalid data: " + e.getMessage());
            prepareFormAndReturn(req, resp, employee, startDateStr,
                    childBirthDate1, childBirthDate2, childBirthDate3);
        } catch (Exception e) {
            throw new ServletException("Error hiring employee", e);
        }
    }

    /**
     * Helper method to repopulate form on error
     */
    private void prepareFormAndReturn(HttpServletRequest req, HttpServletResponse resp,
                                      Employee employee,
                                      String startDateStr,
                                      String childBirthDate1,
                                      String childBirthDate2,
                                      String childBirthDate3)
            throws ServletException, IOException {

        prepareFormData(req);
        req.setAttribute("employee", employee);
        req.setAttribute("startDate", startDateStr);
        req.setAttribute("childBirthDate1", childBirthDate1);
        req.setAttribute("childBirthDate2", childBirthDate2);
        req.setAttribute("childBirthDate3", childBirthDate3);
        req.getRequestDispatcher("/WEB-INF/employee-hire.jsp")
                .forward(req, resp);
    }
}
