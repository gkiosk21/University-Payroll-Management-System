package web;

import dao.EmployeeDAO;
import dao.ContractDAO;
import dao.ChildDAO;
import dao.SalaryConfigDAO;
import dao.impl.EmployeeDAOImpl;
import dao.impl.ContractDAOImpl;
import dao.impl.ChildDAOImpl;
import dao.impl.SalaryConfigDAOImpl;
import enums.EmploymentType;
import model.Employee;
import model.Contract;
import model.Child;
import model.SalaryConfig;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@WebServlet(name = "ActiveEmployeesWithPayServlet", urlPatterns = {"/employees/active"})
public class ActiveEmployeesWithPayServlet extends HttpServlet {

    private EmployeeDAO employeeDAO;
    private ContractDAO contractDAO;
    private ChildDAO childDAO;
    private SalaryConfigDAO salaryConfigDAO;
    private SalaryCalculator salaryCalculator;

    private static final DateTimeFormatter FORMATTER =
            DateTimeFormatter.ofPattern("dd/MM/yyyy");

    @Override
    public void init() throws ServletException {
        employeeDAO = new EmployeeDAOImpl();
        contractDAO = new ContractDAOImpl();
        childDAO = new ChildDAOImpl();
        salaryConfigDAO = new SalaryConfigDAOImpl();
        salaryCalculator = new SalaryCalculator(); // service.SalaryCalculator is also in package web
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String dateStr = req.getParameter("date");
        LocalDate payrollDate;

        // Default: first day of current month
        if (dateStr == null || dateStr.isBlank()) {
            payrollDate = LocalDate.now().withDayOfMonth(1);
            dateStr = payrollDate.format(FORMATTER);
        } else {
            try {
                payrollDate = LocalDate.parse(dateStr, FORMATTER);
            } catch (DateTimeParseException e) {
                req.setAttribute("error", "Invalid date format. Use DD/MM/YYYY");
                payrollDate = LocalDate.now().withDayOfMonth(1);
                dateStr = payrollDate.format(FORMATTER);
            }
        }

        try {
            // only active employees on that date
            List<Employee> activeEmployees = employeeDAO.findActiveOn(payrollDate);

            SalaryConfig config = salaryConfigDAO.getCurrentConfig();

            Map<Integer, Double> salaryByEmployee = new HashMap<>();

            for (Employee emp : activeEmployees) {

                Contract activeContract = null;

                // Only contract employees need an active contract
                if (emp.getEmploymentType() == EmploymentType.CONTRACT) {
                    activeContract = contractDAO.findActiveContract(emp.getId(), payrollDate);

                    // No active contract → cannot calculate, mark as null and continue
                    if (activeContract == null) {
                        salaryByEmployee.put(emp.getId(), null);
                        continue;
                    }
                }

                List<Child> children = childDAO.findByEmployee(emp.getId());

                double amount = salaryCalculator.calculateMonthlySalary(
                        emp,
                        activeContract,
                        config,
                        children,
                        payrollDate
                );

                salaryByEmployee.put(emp.getId(), amount);
            }

            req.setAttribute("employees", activeEmployees);
            req.setAttribute("salaries", salaryByEmployee);
            req.setAttribute("payrollDate", dateStr);

            req.getRequestDispatcher("/WEB-INF/employee-active-with-pay.jsp")
                    .forward(req, resp);

        } catch (Exception e) {
            throw new ServletException("Error loading active employees with pay", e);
        }
    }
}
