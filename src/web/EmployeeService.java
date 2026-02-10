package web;

import dao.EmployeeDAO;
import dao.ContractDAO;
import dao.impl.EmployeeDAOImpl;
import dao.impl.ContractDAOImpl;

import enums.EmploymentType;
import exceptions.InvalidDateException;
import exceptions.InvalidEmployeeDataException;
import model.Contract;
import model.Employee;
import util.ValidationUtil;

import java.time.LocalDate;
import java.util.List;

public class EmployeeService {

    private final EmployeeDAO employeeDAO;
    private final ContractDAO contractDAO;

    // ----------------------------------------------------------
    // Default constructor for web layer (servlets)
    // ----------------------------------------------------------
    public EmployeeService() {
        this.employeeDAO = new EmployeeDAOImpl();
        this.contractDAO = new ContractDAOImpl();
    }

    // Constructor with explicit DAOs (for tests / console apps)
    public EmployeeService(EmployeeDAO employeeDAO, ContractDAO contractDAO) {
        this.employeeDAO = employeeDAO;
        this.contractDAO = contractDAO;
    }

    // ==========================================================
    // 0. LIST ALL EMPLOYEES (for GUI)
    // ==========================================================
    public List<Employee> getAllEmployees() throws Exception {
        return employeeDAO.findAll();
    }

    // ==========================================================
    // 1. HIRE PERMANENT EMPLOYEE
    // ==========================================================
    /**
     * Πρόσληψη μόνιμου υπαλλήλου.
     * Κανόνες HY360:
     * - ΠΡΕΠΕΙ να ξεκινάει την 1η του μήνα
     * - ΟΧΙ στο παρελθόν
     * - ΟΧΙ αναδρομικά
     */

    public void hireContractEmployee(Employee employee,
                                     LocalDate startDate,
                                     LocalDate endDate)
            throws InvalidDateException, InvalidEmployeeDataException, Exception  {

        employee.setEmploymentType(EmploymentType.CONTRACT);
        employee.setStartDate(startDate);
        employee.setEndDate(endDate);

        // active now? (true if today is within [startDate, endDate])
        employee.setActive(employee.isActiveOn(LocalDate.now()));

        ValidationUtil.ensureFirstOfMonth(startDate);
        ValidationUtil.ensureNotInPast(startDate);

        if (endDate != null) {
            if (endDate.isBefore(startDate)) {
                throw new InvalidDateException("End date cannot be before start date");
            }
            // if you also require last day of month:
            // ValidationUtil.ensureLastOfMonth(endDate);
        }

        ValidationUtil.validateEmployeeData(employee);

        employeeDAO.insert(employee);
    }




    public void hirePermanent(Employee employee, LocalDate startDate)
            throws InvalidDateException, InvalidEmployeeDataException, Exception  {

        // set type + dates first
        employee.setEmploymentType(EmploymentType.PERMANENT);
        employee.setStartDate(startDate);

        // set active based on "today" vs start/end
        employee.setActive(employee.isActiveOn(LocalDate.now()));

        // validations
        ValidationUtil.ensureFirstOfMonth(startDate);
        ValidationUtil.ensureNotInPast(startDate);
        ValidationUtil.validateEmployeeData(employee);

        employeeDAO.insert(employee);
    }


    // ==========================================================
    // 2. CREATE CONTRACT FOR CONTRACT EMPLOYEE
    // ==========================================================
    /**
     * Δημιουργία νέας σύμβασης.
     *
     * Κανόνες:
     * - Contract.startDate = 1η του μήνα
     * - ΟΧΙ στο παρελθόν
     * - Δεν ξεκινάει αναδρομικά
     * - Πρέπει να συνδέεται σε υπάλληλο τύπου CONTRACT
     */
    public void createContract(Contract contract) throws Exception {

        ValidationUtil.ensureFirstOfMonth(contract.getStartDate());
        ValidationUtil.ensureNotInPast(contract.getStartDate());

        // Ο εργαζόμενος ΠΡΕΠΕΙ να υπάρχει
        Employee employee = employeeDAO.findById(contract.getEmployeeId());
        if (employee == null)
            throw new IllegalArgumentException("Employee not found");

        if (employee.getEmploymentType() != EmploymentType.CONTRACT)
            throw new IllegalArgumentException("Cannot create contract for permanent employee");

        contractDAO.insert(contract);
    }

    // ==========================================================
    // 3. UPDATE EMPLOYEE INFORMATION
    // ==========================================================
    /**
     * Ενημέρωση στοιχείων υπαλλήλου:
     * - όνομα
     * - οικογενειακή κατάσταση
     * - κατηγορία προσωπικού
     */
    public void updateEmployee(Employee updated) throws Exception {

        ValidationUtil.validateEmployeeData(updated);

        Employee existing = employeeDAO.findById(updated.getId());
        if (existing == null)
            throw new IllegalArgumentException("Employee not found");

        employeeDAO.update(updated);
    }

    // ==========================================================
    // 4. TERMINATE PERMANENT EMPLOYEE (fire/retire)
    // ==========================================================
    /**
     * Απόλυση / συνταξιοδότηση μόνιμου υπαλλήλου.
     *
     * Κανόνες HY360:
     * - terminationDate = τελευταία μέρα του μήνα
     * - Ο υπάλληλος πρέπει να πληρωθεί κανονικά μέχρι το τέλος
     */
    public void terminate(Employee employee, LocalDate endDate) throws Exception {

        ValidationUtil.ensureLastOfMonth(endDate);

        Employee existing = employeeDAO.findById(employee.getId());
        if (existing == null)
            throw new IllegalArgumentException("Employee not found");

        existing.setEndDate(endDate);

        employeeDAO.update(existing);
    }

    // ==========================================================
    // Get single employee by id (for GUI)
    // ==========================================================
    public Employee getEmployeeById(int id) throws Exception {
        return employeeDAO.findById(id);
    }

}
