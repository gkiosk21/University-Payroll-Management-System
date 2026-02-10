package dao.impl;

import dao.ChildDAO;
import database.DatabaseConnection;
import model.Child;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Ylopoiisi tou ChildDAO gia ti diaxeirisi paidion ypallilon.
 * Oi ypologismoi ilikias ginontai stin Java.
 * I vasi dedomenon xrisimopoieitai mono gia apothikeysi kai anaktisi.
 */
public class ChildDAOImpl implements ChildDAO {

    /**
     * Vriskei ola ta paidia enos ypallilou.
     * O ypologismos ilikias ginetai stin Java stin PayrollService.
     */
    @Override
    public List<Child> findByEmployee(int employeeId) throws Exception {
        String sql = "SELECT * FROM Child WHERE employee_id = ? ORDER BY birth_date";
        List<Child> children = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, employeeId);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    children.add(extractChildFromResultSet(rs));
                }
            }
        }

        return children;
    }

    /**
     * Eisagei neo paidi sti vasi.
     */
    @Override
    public void insert(Child child) throws Exception {
        // Epalitheusi oti i imerominia gennisis einai sto parelthon
        if (child.getBirthDate().isAfter(LocalDate.now())) {
            throw new IllegalArgumentException(
                    "I imerominia gennisis den mporei na einai sto mellon: " + child.getBirthDate()
            );
        }

        String sql = "INSERT INTO Child (employee_id, birth_date) VALUES (?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setInt(1, child.getEmployeeId());
            stmt.setDate(2, Date.valueOf(child.getBirthDate()));

            int affected = stmt.executeUpdate();

            if (affected > 0) {
                try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        child.setId(generatedKeys.getInt(1));
                    }
                }
            }
        }
    }

    /**
     * Enimeroni tin imerominia gennisis enos paidiou.
     */
    @Override
    public void update(Child child) throws Exception {
        // Epalitheusi oti i imerominia gennisis einai sto parelthon
        if (child.getBirthDate().isAfter(LocalDate.now())) {
            throw new IllegalArgumentException(
                    "I imerominia gennisis den mporei na einai sto mellon: " + child.getBirthDate()
            );
        }

        String sql = "UPDATE Child SET birth_date = ? WHERE child_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setDate(1, Date.valueOf(child.getBirthDate()));
            stmt.setInt(2, child.getId());

            stmt.executeUpdate();
        }
    }

    /**
     * Diagrafi paidiou.
     */
    @Override
    public void delete(int id) throws Exception {
        String sql = "DELETE FROM Child WHERE child_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            stmt.executeUpdate();
        }
    }

    /**
     * Exagei ena antikeimeno Child apo to ResultSet.
     */
    private Child extractChildFromResultSet(ResultSet rs) throws SQLException {
        Child child = new Child();

        child.setId(rs.getInt("child_id"));
        child.setEmployeeId(rs.getInt("employee_id"));

        Date birthDate = rs.getDate("birth_date");
        if (birthDate != null) {
            child.setBirthDate(birthDate.toLocalDate());
        }

        return child;
    }
}
