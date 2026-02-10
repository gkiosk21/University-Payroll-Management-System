package web;

import dao.SalaryConfigDAO;
import dao.impl.SalaryConfigDAOImpl;
import model.SalaryConfig;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet(name = "SalaryConfigServlet", urlPatterns = {"/salary/config"})
public class SalaryConfigServlet extends HttpServlet {

    private SalaryConfigDAO salaryConfigDAO;

    @Override
    public void init() throws ServletException {
        salaryConfigDAO = new SalaryConfigDAOImpl();
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        try {
            // Get current salary configuration
            SalaryConfig currentConfig = salaryConfigDAO.getCurrentConfig();

            req.setAttribute("currentConfig", currentConfig);
            req.getRequestDispatcher("/WEB-INF/salary-config.jsp").forward(req, resp);

        } catch (Exception e) {
            throw new ServletException("Error loading salary configuration", e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        try {
            // Get current config for validation
            SalaryConfig currentConfig = salaryConfigDAO.getCurrentConfig();

            // Parse new values from form
            double newAdminBaseSalary = Double.parseDouble(req.getParameter("adminBaseSalary"));
            double newAcademicBaseSalary = Double.parseDouble(req.getParameter("academicBaseSalary"));
            double newResearchAllowance = Double.parseDouble(req.getParameter("researchAllowance"));
            double newLibraryAllowance = Double.parseDouble(req.getParameter("libraryAllowance"));

            // Validate: No decreases allowed (PDF requirement)
            StringBuilder errors = new StringBuilder();

            if (newAdminBaseSalary < currentConfig.getAdminBaseSalary()) {
                errors.append("Administrative base salary cannot be decreased. ");
            }
            if (newAcademicBaseSalary < currentConfig.getAcademicBaseSalary()) {
                errors.append("Academic base salary cannot be decreased. ");
            }
            if (newResearchAllowance < currentConfig.getResearchAllowance()) {
                errors.append("Research allowance cannot be decreased. ");
            }
            if (newLibraryAllowance < currentConfig.getLibraryAllowance()) {
                errors.append("Library allowance cannot be decreased. ");
            }

            // Check for negative values
            if (newAdminBaseSalary <= 0 || newAcademicBaseSalary <= 0 ||
                newResearchAllowance < 0 || newLibraryAllowance < 0) {
                errors.append("Salaries must be positive values. ");
            }

            if (errors.length() > 0) {
                // Validation failed - return to form with error message
                req.setAttribute("errorMessage", errors.toString());
                req.setAttribute("currentConfig", currentConfig);
                req.getRequestDispatcher("/WEB-INF/salary-config.jsp").forward(req, resp);
                return;
            }

            // Create new config
            SalaryConfig newConfig = new SalaryConfig();
            newConfig.setAdminBaseSalary(newAdminBaseSalary);
            newConfig.setAcademicBaseSalary(newAcademicBaseSalary);
            newConfig.setResearchAllowance(newResearchAllowance);
            newConfig.setLibraryAllowance(newLibraryAllowance);

            // Save new configuration
            salaryConfigDAO.insertNewConfig(newConfig);

            // Success - redirect to confirmation
            req.setAttribute("successMessage", "Salary configuration updated successfully!");
            req.setAttribute("currentConfig", newConfig);
            req.getRequestDispatcher("/WEB-INF/salary-config.jsp").forward(req, resp);

        } catch (NumberFormatException e) {
            req.setAttribute("errorMessage", "Invalid number format. Please enter valid numbers.");
            try {
                req.setAttribute("currentConfig", salaryConfigDAO.getCurrentConfig());
            } catch (Exception ex) {
                throw new ServletException("Error loading configuration", ex);
            }
            req.getRequestDispatcher("/WEB-INF/salary-config.jsp").forward(req, resp);

        } catch (Exception e) {
            throw new ServletException("Error updating salary configuration", e);
        }
    }
}
