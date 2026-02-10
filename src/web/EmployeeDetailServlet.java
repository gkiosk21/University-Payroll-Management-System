package web;

import dao.ChildDAO;
import dao.ContractDAO;
import dao.SalaryConfigDAO;
import dao.impl.ChildDAOImpl;
import dao.impl.ContractDAOImpl;
import dao.impl.SalaryConfigDAOImpl;
import model.Child;
import model.Contract;
import model.Employee;
import model.SalaryConfig;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.LocalDate;
import java.util.List;

@WebServlet(name = "EmployeeDetailServlet", urlPatterns = {"/employees/view"})
public class EmployeeDetailServlet extends HttpServlet {

    private EmployeeService employeeService;
    private ChildDAO childDAO;
    private ContractDAO contractDAO;
    private SalaryConfigDAO salaryConfigDAO;
    private SalaryCalculator salaryCalculator;

    @Override
    public void init() throws ServletException {
        employeeService = new EmployeeService();
        childDAO = new ChildDAOImpl();
        contractDAO = new ContractDAOImpl();
        salaryConfigDAO = new SalaryConfigDAOImpl();
        salaryCalculator = new SalaryCalculator();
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

            // Calculate current monthly salary using the formula from PDF
            double monthlySalary = 0.0;
            if (employee.isActive()) {
                try {
                    // Get all required data for salary calculation
                    Contract activeContract = contractDAO.findActiveContract(id, LocalDate.now());
                    List<Child> children = childDAO.findByEmployee(id);
                    SalaryConfig config = salaryConfigDAO.getCurrentConfig();

                    // Calculate using existing service.SalaryCalculator (implements PDF formula)
                    monthlySalary = salaryCalculator.calculateMonthlySalary(
                            employee,
                            activeContract,
                            config,
                            children,
                            LocalDate.now()
                    );
                } catch (Exception e) {
                    // Log error but don't fail the page
                    System.err.println("Error calculating salary for employee " + id + ": " + e.getMessage());
                }
            }

            req.setAttribute("employee", employee);
            req.setAttribute("monthlySalary", monthlySalary);
            req.getRequestDispatcher("/WEB-INF/employee-view.jsp")
                    .forward(req, resp);

        } catch (NumberFormatException e) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid employee id");
        } catch (Exception e) {
            throw new ServletException("Error loading employee details", e);
        }
    }
}
