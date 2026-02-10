package dao.impl;

import dao.SalaryConfigDAO;
import database.DatabaseConnection;
import model.SalaryConfig;

import java.sql.*;

/**
 * Ylopoiisi tou SalaryConfigDAO gia ti diaxeirisi rythmiseon misthou.
 * Diaxeirizetai ti diafora metaxy tis domis tis vasis (4 xexorisres grammes)
 * kai tou Java model (ena antikeimeno me oles tis times).
 */
public class SalaryConfigDAOImpl implements SalaryConfigDAO {

    /**
     * Lipsi tis trexousas rythmisis misthou.
     * Fernei kai tis 4 trexouses rythmiseis apo ti vasi kai tis synduazei
     * se ena monadiko antikeimeno SalaryConfig.
     */
    @Override
    public SalaryConfig getCurrentConfig() throws Exception {
        String sql = "SELECT * FROM Salary_Config WHERE is_current = TRUE";

        SalaryConfig config = new SalaryConfig();

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                String staffCategory = rs.getString("staff_category");
                String employmentType = rs.getString("employment_type");
                double baseSalary = rs.getDouble("base_salary");

                // Antistoixisi grammon tis vasis se pedia tou SalaryConfig
                if ("administrative".equalsIgnoreCase(staffCategory)) {
                    if ("permanent".equalsIgnoreCase(employmentType)) {
                        config.setAdminBaseSalary(baseSalary);
                    }
                } else if ("faculty".equalsIgnoreCase(staffCategory)) {
                    if ("permanent".equalsIgnoreCase(employmentType)) {
                        config.setAcademicBaseSalary(baseSalary);

                        // Lipsi epidomatos ereynas (mono gia monimous kathigites)
                        double researchAllowance = rs.getDouble("research_allowance");
                        if (!rs.wasNull()) {
                            config.setResearchAllowance(researchAllowance);
                        }

                    } else if ("contract".equalsIgnoreCase(employmentType)) {
                        // Lipsi epidomatos vivliothikis (mono gia symvasiuxous kathigites)
                        double libraryAllowance = rs.getDouble("library_allowance");
                        if (!rs.wasNull()) {
                            config.setLibraryAllowance(libraryAllowance);
                        }
                    }
                }
            }
        }

        return config;
    }

    /**
     * Eisagogi neas rythmisis misthou.
     * Thetei is_current = TRUE gia ti nea rythmisi
     * kai is_current = FALSE gia tis palies.
     */
    @Override
    public void insertNewConfig(SalaryConfig config) throws Exception {
        Connection conn = null;

        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false);

            // Vima 1: Apenergopoiisi olon ton trexouson rythmiseon
            String updateSql = "UPDATE Salary_Config SET is_current = FALSE WHERE is_current = TRUE";
            try (Statement stmt = conn.createStatement()) {
                stmt.executeUpdate(updateSql);
            }

            // Vima 2: Eisagogi neon rythmiseon (4 grammes)
            String insertSql = "INSERT INTO Salary_Config " +
                    "(staff_category, employment_type, base_salary, " +
                    "research_allowance, library_allowance, effective_date, is_current) " +
                    "VALUES (?, ?, ?, ?, ?, CURDATE(), TRUE)";

            try (PreparedStatement stmt = conn.prepareStatement(insertSql)) {

                // Grammi 1: Monimos Dioikitikos
                stmt.setString(1, "administrative");
                stmt.setString(2, "permanent");
                stmt.setDouble(3, config.getAdminBaseSalary());
                stmt.setNull(4, Types.DECIMAL);
                stmt.setNull(5, Types.DECIMAL);
                stmt.executeUpdate();

                // Grammi 2: Symvasiuxos Dioikitikos
                stmt.setString(1, "administrative");
                stmt.setString(2, "contract");
                stmt.setDouble(3, config.getAdminBaseSalary() * 0.85);
                stmt.setNull(4, Types.DECIMAL);
                stmt.setNull(5, Types.DECIMAL);
                stmt.executeUpdate();

                // Grammi 3: Monimos Kathigitis
                stmt.setString(1, "faculty");
                stmt.setString(2, "permanent");
                stmt.setDouble(3, config.getAcademicBaseSalary());
                stmt.setDouble(4, config.getResearchAllowance());
                stmt.setNull(5, Types.DECIMAL);
                stmt.executeUpdate();

                // Grammi 4: Symvasiuxos Kathigitis
                stmt.setString(1, "faculty");
                stmt.setString(2, "contract");
                stmt.setDouble(3, config.getAcademicBaseSalary() * 0.85);
                stmt.setNull(4, Types.DECIMAL);
                stmt.setDouble(5, config.getLibraryAllowance());
                stmt.executeUpdate();
            }

            conn.commit();
            System.out.println("I nea rythmisi misthou apothikeftike");

        } catch (Exception e) {
            if (conn != null) {
                conn.rollback();
                System.err.println("Apotixia apothikefsis rythmisis misthou");
            }
            throw e;
        } finally {
            if (conn != null) {
                conn.setAutoCommit(true);
                conn.close();
            }
        }
    }

    /**
     * Lipsi istorikou rythmiseon misthou.
     * Xrisimo gia anafores pou deixnoun tis allages misthon.
     */
    public java.util.List<SalaryConfigHistoryEntry> getConfigHistory() throws Exception {
        String sql = "SELECT * FROM Salary_Config ORDER BY effective_date DESC, staff_category, employment_type";
        java.util.List<SalaryConfigHistoryEntry> history = new java.util.ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                SalaryConfigHistoryEntry entry = new SalaryConfigHistoryEntry();
                entry.configId = rs.getInt("config_id");
                entry.staffCategory = rs.getString("staff_category");
                entry.employmentType = rs.getString("employment_type");
                entry.baseSalary = rs.getDouble("base_salary");
                entry.researchAllowance = rs.getDouble("research_allowance");
                entry.libraryAllowance = rs.getDouble("library_allowance");
                entry.effectiveDate = rs.getDate("effective_date").toLocalDate();
                entry.isCurrent = rs.getBoolean("is_current");

                history.add(entry);
            }
        }

        return history;
    }

    /**
     * Voithitiki klasi gia to istoriko rythmiseon misthou.
     */
    public static class SalaryConfigHistoryEntry {
        public int configId;
        public String staffCategory;
        public String employmentType;
        public double baseSalary;
        public double researchAllowance;
        public double libraryAllowance;
        public java.time.LocalDate effectiveDate;
        public boolean isCurrent;

        @Override
        public String toString() {
            return String.format("%s %s: %.2f euro (apo: %s, trexousa: %s)",
                    staffCategory, employmentType, baseSalary, effectiveDate, isCurrent);
        }
    }
}
