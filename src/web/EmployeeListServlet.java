package web;

import model.Employee;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

@WebServlet(name = "EmployeeListServlet", urlPatterns = {"/employees"})
public class EmployeeListServlet extends HttpServlet {

    private EmployeeService employeeService;

    @Override
    public void init() throws ServletException {
        // uses the no-arg constructor that creates DAOs
        employeeService = new EmployeeService();
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        try {
            List<Employee> employees = employeeService.getAllEmployees();
            req.setAttribute("employees", employees);

            req.getRequestDispatcher("/WEB-INF/employee-list.jsp")
                    .forward(req, resp);
        } catch (Exception e) {
            throw new ServletException("Failed to load employees", e);
        }
    }
}
