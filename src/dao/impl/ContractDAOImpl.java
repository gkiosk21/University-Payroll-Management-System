package dao.impl;

import dao.ContractDAO;
import database.DatabaseConnection;
import model.Contract;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Ylopoiisi tou ContractDAO gia ti diaxeirisi symvaseon.
 * Oli i logiki imirominion ginetai stin Java.
 * I vasi dedomenon xrisimopoieitai mono gia apothikeysi kai anaktisi.
 */
public class ContractDAOImpl implements ContractDAO {

    /**
     * Vriskei mia symvasi me vasi to ID tis.
     */
    @Override
    public Contract findById(int id) throws Exception {
        String sql = "SELECT * FROM Contract WHERE contract_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return extractContractFromResultSet(rs);
                }
            }
        }

        return null;
    }

    /**
     * Vriskei oles tis symvaseis enos ypallilou.
     */
    @Override
    public List<Contract> findByEmployee(int employeeId) throws Exception {
        String sql = "SELECT * FROM Contract WHERE employee_id = ? " +
                "ORDER BY contract_start_date DESC";
        List<Contract> contracts = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, employeeId);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    contracts.add(extractContractFromResultSet(rs));
                }
            }
        }

        return contracts;
    }

    /**
     * Vriskei tin energi symvasi enos ypallilou gia sygkekrimeni imerominia.
     * O elegxos an einai energi ginetai stin Java.
     */
    @Override
    public Contract findActiveContract(int employeeId, LocalDate date) throws Exception {
        String sql = "SELECT * FROM Contract WHERE employee_id = ? AND is_active = TRUE";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, employeeId);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Contract contract = extractContractFromResultSet(rs);

                    // Elegxos stin Java an i symvasi einai energi afti tin imerominia
                    if (contract.isActiveOn(date)) {
                        return contract;
                    }
                }
            }
        }

        return null;
    }

    /**
     * Eisagei nea symvasi sti vasi.
     */
    @Override
    public void insert(Contract contract) throws Exception {
        // Epalitheusi oti i imerominia enarxis einai i 1i tou mina
        if (contract.getStartDate().getDayOfMonth() != 1) {
            throw new IllegalArgumentException(
                    "I imerominia enarxis symvasis prepei na einai i 1i mera tou mina: " +
                            contract.getStartDate()
            );
        }

        // Epalitheusi oti i imerominia lixis einai i teleutaia mera tou mina
        if (contract.getEndDate().getDayOfMonth() != contract.getEndDate().lengthOfMonth()) {
            throw new IllegalArgumentException(
                    "I imerominia lixis symvasis prepei na einai i teleutaia mera tou mina: " +
                            contract.getEndDate()
            );
        }

        // Epalitheusi oti i imerominia lixis einai meta tin enarxi
        if (!contract.getEndDate().isAfter(contract.getStartDate())) {
            throw new IllegalArgumentException(
                    "I imerominia lixis prepei na einai meta tin imerominia enarxis"
            );
        }

        // Epalitheusi oti o misthos einai thetikos
        if (contract.getMonthlySalary() <= 0) {
            throw new IllegalArgumentException(
                    "O misthos symvasis prepei na einai thetikos: " + contract.getMonthlySalary()
            );
        }

        String sql = "INSERT INTO Contract " +
                "(employee_id, contract_start_date, contract_end_date, " +
                "fixed_salary, is_active) " +
                "VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setInt(1, contract.getEmployeeId());
            stmt.setDate(2, Date.valueOf(contract.getStartDate()));
            stmt.setDate(3, Date.valueOf(contract.getEndDate()));
            stmt.setDouble(4, contract.getMonthlySalary());
            stmt.setBoolean(5, true);

            int affected = stmt.executeUpdate();

            if (affected > 0) {
                try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        contract.setId(generatedKeys.getInt(1));
                    }
                }
            }
        }
    }

    /**
     * Enimeroni mia yparxousa symvasi.
     */
    @Override
    public void update(Contract contract) throws Exception {
        // Idies epalitheusis me tin insert
        if (contract.getStartDate().getDayOfMonth() != 1) {
            throw new IllegalArgumentException(
                    "I imerominia enarxis symvasis prepei na einai i 1i mera tou mina"
            );
        }

        if (contract.getEndDate().getDayOfMonth() != contract.getEndDate().lengthOfMonth()) {
            throw new IllegalArgumentException(
                    "I imerominia lixis symvasis prepei na einai i teleutaia mera tou mina"
            );
        }

        if (!contract.getEndDate().isAfter(contract.getStartDate())) {
            throw new IllegalArgumentException(
                    "I imerominia lixis prepei na einai meta tin imerominia enarxis"
            );
        }

        if (contract.getMonthlySalary() <= 0) {
            throw new IllegalArgumentException(
                    "O misthos symvasis prepei na einai thetikos"
            );
        }

        String sql = "UPDATE Contract SET " +
                "employee_id = ?, contract_start_date = ?, contract_end_date = ?, " +
                "fixed_salary = ?, is_active = ? " +
                "WHERE contract_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, contract.getEmployeeId());
            stmt.setDate(2, Date.valueOf(contract.getStartDate()));
            stmt.setDate(3, Date.valueOf(contract.getEndDate()));
            stmt.setDouble(4, contract.getMonthlySalary());
            stmt.setBoolean(5, true);
            stmt.setInt(6, contract.getId());

            stmt.executeUpdate();
        }
    }

    /**
     * Diagrafi symvasis (soft delete, thetoume is_active se false).
     */
    @Override
    public void delete(int id) throws Exception {
        String sql = "UPDATE Contract SET is_active = FALSE WHERE contract_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            stmt.executeUpdate();
        }
    }

    /**
     * Exagei ena antikeimeno Contract apo to ResultSet.
     */
    private Contract extractContractFromResultSet(ResultSet rs) throws SQLException {
        Contract contract = new Contract();

        contract.setId(rs.getInt("contract_id"));
        contract.setEmployeeId(rs.getInt("employee_id"));

        Date startDate = rs.getDate("contract_start_date");
        if (startDate != null) {
            contract.setStartDate(startDate.toLocalDate());
        }

        Date endDate = rs.getDate("contract_end_date");
        if (endDate != null) {
            contract.setEndDate(endDate.toLocalDate());
        }

        contract.setMonthlySalary(rs.getDouble("fixed_salary"));

        return contract;
    }
}
