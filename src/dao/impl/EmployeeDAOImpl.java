package dao.impl;

import dao.EmployeeDAO;
import database.DatabaseConnection;
import enums.EmploymentType;
import enums.MaritalStatus;
import enums.StaffCategory;
import model.Employee;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Ylopoiisi tou EmployeeDAO gia ti diaxeirisi ypallilon.
 * Oloi oi ypologismoi ginontai stin Java.
 * I vasi dedomenon xrisimopoieitai mono gia apothikeysi kai anaktisi.
 */
public class EmployeeDAOImpl implements EmployeeDAO {

    /**
     * Vriskei enan ypallilo me vasi to ID tou.
     */
    @Override
    public Employee findById(int id) throws Exception {
        String sql = "SELECT * FROM Employee WHERE employee_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return extractEmployeeFromResultSet(rs);
                }
            }
        }

        return null;
    }

    /**
     * Vriskei olous tous ypallilous.
     */
    @Override
    public List<Employee> findAll() throws Exception {
        String sql = "SELECT * FROM Employee ORDER BY last_name, first_name";
        List<Employee> employees = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                employees.add(extractEmployeeFromResultSet(rs));
            }
        }

        return employees;
    }

    /**
     * Vriskei tous energous ypallilous se mia sygkekrimeni imerominia.
     * Epilegei olous tous ypallilous kai elegxei stin Java an itan energoi.
     */
    @Override
    public List<Employee> findActiveOn(LocalDate date) throws Exception {
        // Epilogi olon ton ypallilon gia na ypostirixoume istorikes misthodosies
        String sql = "SELECT * FROM Employee";

        List<Employee> activeEmployees = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Employee employee = extractEmployeeFromResultSet(rs);

                // Elegxos stin Java an o ypallilos itan energos afti tin imerominia
                if (employee.isActiveOn(date)) {
                    activeEmployees.add(employee);
                }
            }
        }

        return activeEmployees;
    }

    /**
     * Eisagei neon ypallilo sti vasi.
     */
    @Override
    public void insert(Employee employee) throws Exception {
        // Epalitheusi oti i imerominia enarxis einai 1i tou mina
        if (!employee.isValidStartDate()) {
            throw new IllegalArgumentException(
                    "I imerominia enarxis prepei na einai i 1i mera tou mina: " + employee.getStartDate()
            );
        }

        // Epalitheusi oti i imerominia lixis einai i teleutaia mera tou mina
        if (!employee.isValidEndDate()) {
            throw new IllegalArgumentException(
                    "I imerominia lixis prepei na einai i teleutaia mera tou mina: " + employee.getEndDate()
            );
        }

        String sql = "INSERT INTO Employee " +
                "(first_name, last_name, phone, address, bank_account_number, " +
                "bank_name, marital_status, start_date, end_date, department, " +
                "employment_type, staff_category, is_active) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, employee.getFirstName());
            stmt.setString(2, employee.getLastName());
            stmt.setString(3, employee.getPhone());
            stmt.setString(4, employee.getAddress());
            stmt.setString(5, employee.getBankAccountNumber());
            stmt.setString(6, employee.getBankName());
            stmt.setString(7, employee.getMaritalStatus().getDbValue());
            stmt.setDate(8, Date.valueOf(employee.getStartDate()));
            stmt.setDate(9, employee.getEndDate() != null ?
                    Date.valueOf(employee.getEndDate()) : null);
            stmt.setString(10, employee.getDepartment());
            stmt.setString(11, employee.getEmploymentType().getDbValue());
            stmt.setString(12, employee.getStaffCategory().getDbValue());
            stmt.setBoolean(13, employee.isActive());

            int affected = stmt.executeUpdate();

            if (affected > 0) {
                try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        employee.setId(generatedKeys.getInt(1));
                    }
                }
            }
        }
    }

    /**
     * Enimeroni ta stoixeia enos yparxontos ypallilou.
     */
    @Override
    public void update(Employee employee) throws Exception {
        // Epalitheusi imirominion
        if (!employee.isValidStartDate()) {
            throw new IllegalArgumentException(
                    "I imerominia enarxis prepei na einai i 1i mera tou mina: " + employee.getStartDate()
            );
        }

        if (!employee.isValidEndDate()) {
            throw new IllegalArgumentException(
                    "I imerominia lixis prepei na einai i teleutaia mera tou mina: " + employee.getEndDate()
            );
        }

        String sql = "UPDATE Employee SET " +
                "first_name = ?, last_name = ?, phone = ?, address = ?, " +
                "bank_account_number = ?, bank_name = ?, marital_status = ?, " +
                "start_date = ?, end_date = ?, department = ?, " +
                "employment_type = ?, staff_category = ?, is_active = ? " +
                "WHERE employee_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, employee.getFirstName());
            stmt.setString(2, employee.getLastName());
            stmt.setString(3, employee.getPhone());
            stmt.setString(4, employee.getAddress());
            stmt.setString(5, employee.getBankAccountNumber());
            stmt.setString(6, employee.getBankName());
            stmt.setString(7, employee.getMaritalStatus().getDbValue());
            stmt.setDate(8, Date.valueOf(employee.getStartDate()));
            stmt.setDate(9, employee.getEndDate() != null ?
                    Date.valueOf(employee.getEndDate()) : null);
            stmt.setString(10, employee.getDepartment());
            stmt.setString(11, employee.getEmploymentType().getDbValue());
            stmt.setString(12, employee.getStaffCategory().getDbValue());
            stmt.setBoolean(13, employee.isActive());
            stmt.setInt(14, employee.getId());

            stmt.executeUpdate();
        }
    }

    /**
     * Diagrafi ypallilou (soft delete, thetoume is_active se false).
     */
    @Override
    public void delete(int id) throws Exception {
        String sql = "UPDATE Employee SET is_active = FALSE WHERE employee_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            stmt.executeUpdate();
        }
    }

    /**
     * Exagei ena antikeimeno Employee apo to ResultSet.
     * Metatrepei tis times tis vasis se Java enums.
     */
    private Employee extractEmployeeFromResultSet(ResultSet rs) throws SQLException {
        Employee employee = new Employee();

        employee.setId(rs.getInt("employee_id"));
        employee.setFirstName(rs.getString("first_name"));
        employee.setLastName(rs.getString("last_name"));
        employee.setPhone(rs.getString("phone"));
        employee.setAddress(rs.getString("address"));
        employee.setBankAccountNumber(rs.getString("bank_account_number"));
        employee.setBankName(rs.getString("bank_name"));

        // Metatropi string tis vasis se Enum
        employee.setMaritalStatus(
                MaritalStatus.fromDbValue(rs.getString("marital_status"))
        );

        // Metatropi SQL Date se LocalDate
        Date startDate = rs.getDate("start_date");
        if (startDate != null) {
            employee.setStartDate(startDate.toLocalDate());
        }

        Date endDate = rs.getDate("end_date");
        if (endDate != null) {
            employee.setEndDate(endDate.toLocalDate());
        }

        employee.setDepartment(rs.getString("department"));

        // Metatropi strings tis vasis se Enums
        employee.setEmploymentType(
                EmploymentType.fromDbValue(rs.getString("employment_type"))
        );
        employee.setStaffCategory(
                StaffCategory.fromDbValue(rs.getString("staff_category"))
        );

        employee.setActive(rs.getBoolean("is_active"));

        return employee;
    }
}
