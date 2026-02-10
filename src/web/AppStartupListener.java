package web;

import dao.EmployeeDAO;
import dao.impl.EmployeeDAOImpl;
import database.DatabaseConnection;
import model.Employee;

import javax.servlet.ServletContextEvent;
import javax.servlet.ServletContextListener;
import javax.servlet.annotation.WebListener;
import java.time.LocalDate;
import java.util.List;

/**
 * Akroatis enarxis efarmogis.
 * Ekteleitai otan xekinaei o Tomcat kai arxikopoiei ti vasi dedomenon.
 */
@WebListener
public class AppStartupListener implements ServletContextListener {

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        // Arxikopoiisi vasis dedomenon kai ypologismos istorikon misthodotion
        sce.getServletContext().log("Arxikopoiisi vasis dedomenon kai ypologismos istorikon misthodotion...");
        DatabaseConnection.getInstance().checkAndInitializeDatabase();
        sce.getServletContext().log("I arxikopoiisi tis vasis dedomenon oloklirotike.");

        EmployeeDAO employeeDAO = new EmployeeDAOImpl();
        LocalDate today = LocalDate.now();

        try {
            List<Employee> employees = employeeDAO.findAll();

            for (Employee e : employees) {
                // Elegxos an o ypallilos einai energos simera
                boolean shouldBeActive = e.isActiveOn(today);
                if (e.isActive() != shouldBeActive) {
                    e.setActive(shouldBeActive);
                    employeeDAO.update(e);
                }
            }

            sce.getServletContext().log("Enimerosi katastasis ypallilon gia " + today);

        } catch (Exception ex) {
            sce.getServletContext().log("Apotixia enimerosis katastasis ypallilon", ex);
        }
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        // Den xreiazetai kati kata to kleisimo
    }
}
