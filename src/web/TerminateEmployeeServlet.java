package web;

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

@WebServlet(name = "TerminateEmployeeServlet", urlPatterns = {"/employees/terminate"})
public class TerminateEmployeeServlet extends HttpServlet {

    private EmployeeService employeeService;

    @Override
    public void init() throws ServletException {
        employeeService = new EmployeeService();
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String idParam = req.getParameter("id");
        if (idParam == null) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Missing employee id");
            return;
        }

        try {
            int id = Integer.parseInt(idParam);
            Employee employee = employeeService.getEmployeeById(id);
            if (employee == null) {
                resp.sendError(HttpServletResponse.SC_NOT_FOUND, "Employee not found");
                return;
            }

            req.setAttribute("employee", employee);
            req.getRequestDispatcher("/WEB-INF/employee-terminate.jsp")
                    .forward(req, resp);
        } catch (NumberFormatException e) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid employee id");
        } catch (Exception e) {
            throw new ServletException("Error loading employee", e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String idParam = req.getParameter("id");
        String endDateStr = req.getParameter("endDate");

        if (idParam == null) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Missing employee id");
            return;
        }

        try {
            int id = Integer.parseInt(idParam);
            Employee employee = employeeService.getEmployeeById(id);
            if (employee == null) {
                resp.sendError(HttpServletResponse.SC_NOT_FOUND, "Employee not found");
                return;
            }

            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
            LocalDate endDate;
            try {
                endDate = LocalDate.parse(endDateStr, formatter);
            } catch (DateTimeParseException ex) {
                req.setAttribute("error", "Invalid end date format. Use DD/MM/YYYY");
                req.setAttribute("employee", employee);
                req.setAttribute("endDate", endDateStr);
                req.getRequestDispatcher("/WEB-INF/employee-terminate.jsp")
                        .forward(req, resp);
                return;
            }

            employeeService.terminate(employee, endDate);

            resp.sendRedirect(req.getContextPath() + "/employees/view?id=" + id);

        } catch (NumberFormatException e) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid employee id");
        } catch (Exception e) {
            throw new ServletException("Error terminating employee", e);
        }
    }
}
