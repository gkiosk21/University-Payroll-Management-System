package dao.impl;

import dao.PaymentDAO;
import database.DatabaseConnection;
import model.Payment;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Ylopoiisi tou PaymentDAO gia ti diaxeirisi pliromon.
 * Perilamvanei diaxeirisi synalagon gia tin epexergasia misthodosias.
 * Oloi oi ypologismoi ginotnai stin Java, afti i klasi apla apothikevei ta apotelesmata.
 */
public class PaymentDAOImpl implements PaymentDAO {

    // Syndesi gia diaxeirisi synalagon
    private Connection transactionConnection;

    /**
     * Xekinaei mia nea synalagi.
     * Apenergopoiei to auto commit gia omadiki epexergasia.
     */
    @Override
    public void beginTransaction() throws Exception {
        if (transactionConnection != null && !transactionConnection.isClosed()) {
            throw new IllegalStateException("Yparxei idi synalagi se exelixi");
        }

        transactionConnection = DatabaseConnection.getConnection();
        transactionConnection.setAutoCommit(false);

        System.out.println("I synalagi xekinise");
    }

    /**
     * Epikyroni ti synalagi.
     * Apothikevei oles tis allages kai kleinei ti syndesi.
     */
    @Override
    public void commit() throws Exception {
        if (transactionConnection == null) {
            throw new IllegalStateException("Den yparxei synalagi se exelixi");
        }

        try {
            transactionConnection.commit();
            System.out.println("I synalagi epikyrothike");
        } finally {
            transactionConnection.setAutoCommit(true);
            transactionConnection.close();
            transactionConnection = null;
        }
    }

    /**
     * Akyronei ti synalagi.
     * Akyronei oles tis allages kai kleinei ti syndesi.
     */
    @Override
    public void rollback() throws Exception {
        if (transactionConnection == null) {
            throw new IllegalStateException("Den yparxei synalagi se exelixi");
        }

        try {
            transactionConnection.rollback();
            System.out.println("I synalagi akyrotike");
        } finally {
            transactionConnection.setAutoCommit(true);
            transactionConnection.close();
            transactionConnection = null;
        }
    }

    /**
     * Eisagei nea pliromei sti vasi.
     * Xrisimopoiei ti syndesi synallagis an yparxei, alliws dimiourgi nea.
     */
    @Override
    public void insert(Payment payment) throws Exception {
        String sql = "INSERT INTO Payment " +
                "(employee_id, payment_date, base_amount, years_service_bonus, " +
                "family_allowance, special_allowance) " +
                "VALUES (?, ?, ?, ?, ?, ?)";

        Connection conn = (transactionConnection != null) ?
                transactionConnection : DatabaseConnection.getConnection();
        boolean closeConnection = (transactionConnection == null);

        try (PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setInt(1, payment.getEmployeeId());
            stmt.setDate(2, Date.valueOf(payment.getPaymentDate()));
            stmt.setDouble(3, payment.getBaseAmount());
            stmt.setDouble(4, payment.getYearsServiceBonus());
            stmt.setDouble(5, payment.getFamilyAllowance());
            stmt.setDouble(6, payment.getSpecialAllowance());

            int affected = stmt.executeUpdate();

            if (affected > 0) {
                try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        payment.setId(generatedKeys.getInt(1));
                    }
                }
            }

        } finally {
            if (closeConnection && conn != null) {
                conn.close();
            }
        }
    }

    /**
     * Vriskei tin teleutaia pliromei gia enan ypallilo.
     */
    @Override
    public Payment findLastPayment(int employeeId) throws Exception {
        return findLastPaymentForEmployee(employeeId);
    }

    /**
     * Vriskei tin teleutaia pliromei gia enan ypallilo.
     * Xrisimo gia to istoriko pliromon.
     */
    @Override
    public Payment findLastPaymentForEmployee(int employeeId) throws Exception {
        String sql = "SELECT * FROM Payment WHERE employee_id = ? " +
                "ORDER BY payment_date DESC LIMIT 1";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, employeeId);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return extractPaymentFromResultSet(rs);
                }
            }
        }

        return null;
    }

    /**
     * Vriskei oles tis pliromes gia enan sygkekrimeno mina.
     */
    @Override
    public List<Payment> findByMonth(LocalDate date) throws Exception {
        // Lipsi protis kai teleutaias meras tou mina
        LocalDate firstDay = date.withDayOfMonth(1);
        LocalDate lastDay = date.withDayOfMonth(date.lengthOfMonth());

        return findByPeriod(firstDay, lastDay);
    }

    /**
     * Vriskei oles tis pliromes mesa se ena xroniko diastima.
     */
    @Override
    public List<Payment> findByPeriod(LocalDate from, LocalDate to) throws Exception {
        String sql = "SELECT * FROM Payment " +
                "WHERE payment_date >= ? AND payment_date <= ? " +
                "ORDER BY payment_date, employee_id";
        List<Payment> payments = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setDate(1, Date.valueOf(from));
            stmt.setDate(2, Date.valueOf(to));

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    payments.add(extractPaymentFromResultSet(rs));
                }
            }
        }

        return payments;
    }

    /**
     * Vriskei tis pliromes enos ypallilou mesa se ena xroniko diastima.
     */
    @Override
    public List<Payment> findByEmployeeAndPeriod(int employeeId, LocalDate from, LocalDate to) throws Exception {
        String sql = "SELECT * FROM Payment " +
                "WHERE employee_id = ? AND payment_date >= ? AND payment_date <= ? " +
                "ORDER BY payment_date DESC";
        List<Payment> payments = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, employeeId);
            stmt.setDate(2, Date.valueOf(from));
            stmt.setDate(3, Date.valueOf(to));

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    payments.add(extractPaymentFromResultSet(rs));
                }
            }
        }

        return payments;
    }

    /**
     * Exagei ena antikeimeno Payment apo to ResultSet.
     * To synoliko poso ypologizetai apo ta epimerous stoixeia (3NF).
     */
    private Payment extractPaymentFromResultSet(ResultSet rs) throws SQLException {
        Payment payment = new Payment();

        payment.setId(rs.getInt("payment_id"));
        payment.setEmployeeId(rs.getInt("employee_id"));

        Date paymentDate = rs.getDate("payment_date");
        if (paymentDate != null) {
            payment.setPaymentDate(paymentDate.toLocalDate());
        }

        payment.setBaseAmount(rs.getDouble("base_amount"));
        payment.setYearsServiceBonus(rs.getDouble("years_service_bonus"));
        payment.setFamilyAllowance(rs.getDouble("family_allowance"));
        payment.setSpecialAllowance(rs.getDouble("special_allowance"));

        return payment;
    }

    /**
     * Vriskei tin teleutaia pliromei PRIN apo mia sygkekrimeni imerominia.
     * Simantiko gia anadromikes ektelseis misthodosias.
     */
    public Payment findLastPaymentBeforeDate(int employeeId, LocalDate date) throws Exception {
        // Filtro gia pliromes afstira PRIN apo tin trexousa imerominia
        String sql = "SELECT * FROM Payment " +
                "WHERE employee_id = ? AND payment_date < ? " +
                "ORDER BY payment_date DESC LIMIT 1";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, employeeId);
            stmt.setDate(2, Date.valueOf(date));

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return extractPaymentFromResultSet(rs);
                }
            }
        }
        return null;
    }
}
