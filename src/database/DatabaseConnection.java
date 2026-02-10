package database;

import dao.*;
import dao.impl.*;
import enums.EmploymentType;
import model.*;
import web.SalaryCalculator;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.sql.*;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.List;
import java.util.Properties;
import java.util.stream.Collectors;

/**
 * Klasi gia ti syndesi me ti vasi dedomenon.
 * Xrisimopoiei to Singleton pattern gia na exoume mia monadiki syndesi.
 */
public class DatabaseConnection {

    private static final String DATABASE_NAME = "hy360_payroll";
    private static String DB_URL;
    private static String DB_USER;
    private static String DB_PASSWORD;
    private static String DB_DRIVER;
    private static DatabaseConnection instance;
    private static boolean isInitialized = false;

    private DatabaseConnection() { loadConfiguration(); }

    public static synchronized DatabaseConnection getInstance() {
        if (instance == null) instance = new DatabaseConnection();
        return instance;
    }

    /**
     * Fortoni tis rythmiseis apo to arxeio db.properties.
     * An den vrethei to arxeio, xrisimopoiei tis default times.
     */
    private void loadConfiguration() {
        if (isInitialized) return;
        Properties props = new Properties();
        try (InputStream input = getClass().getClassLoader().getResourceAsStream("database/db.properties")) {
            if (input == null) {
                // Prosthiki default timon an den yparxei to arxeio
                DB_URL = "jdbc:mysql://localhost:3306/hy360_payroll?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true";
                DB_USER = "root"; DB_PASSWORD = ""; DB_DRIVER = "com.mysql.cj.jdbc.Driver";
            } else {
                props.load(input);
                DB_URL = props.getProperty("db.url");
                DB_USER = props.getProperty("db.user");
                DB_PASSWORD = props.getProperty("db.password");
                DB_DRIVER = props.getProperty("db.driver", "com.mysql.cj.jdbc.Driver");
            }
            Class.forName(DB_DRIVER);
            isInitialized = true;
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Elegxei kai arxikopoiei ti vasi dedomenon.
     * Dimiourgei ti vasi an den yparxei kai ektelei to schema.sql.
     */
    public void checkAndInitializeDatabase() {
        if (!isInitialized) loadConfiguration();

        // URL xoris to onoma tis vasis gia ti dimiourgia
        String serverUrl = DB_URL.substring(0, DB_URL.lastIndexOf("/") + 1) + "?useSSL=false&allowPublicKeyRetrieval=true";

        try {
            // Vima 1: Dimiourgia tis vasis an den yparxei
            try (Connection conn = DriverManager.getConnection(serverUrl, DB_USER, DB_PASSWORD);
                 Statement stmt = conn.createStatement()) {
                stmt.executeUpdate("CREATE DATABASE IF NOT EXISTS " + DATABASE_NAME + " CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci");
            }

            // Vima 2: Syndesi kai arxikopoiisi tis vasis
            try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD)) {
                System.out.println("Sygxronismos sximatos kai opseon tis vasis dedomenon...");
                runSqlScript(conn, "database/schema.sql");
                System.out.println("I arxikopoiisi tis vasis dedomenon oloklirotike.");
            }

            // Vima 3: Ypologismos istorikon misthodotion gia olous tous ypallilous
            System.out.println("Ypologismos istorikon misthodotion...");
            computeHistoricalPayrolls();
            System.out.println("O ypologismos ton istorikon misthodotion oloklirotike.");

        } catch (SQLException e) {
            System.err.println("Apotixia arxikopoiisis vasis: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Ypologizei tis misthodosies gia olous tous ypallilous apo tin imerominia
     * enarxis tous mexri tin trexousa imerominia. Paraleipei tous mines pou
     * exoun idi pliromei gia na apofygei dipla eggrafa.
     */
    private void computeHistoricalPayrolls() {
        try {
            EmployeeDAO employeeDAO = new EmployeeDAOImpl();
            PaymentDAO paymentDAO = new PaymentDAOImpl();
            ContractDAO contractDAO = new ContractDAOImpl();
            ChildDAO childDAO = new ChildDAOImpl();
            SalaryConfigDAO salaryConfigDAO = new SalaryConfigDAOImpl();
            SalaryCalculator calculator = new SalaryCalculator();

            List<Employee> allEmployees = employeeDAO.findAll();
            SalaryConfig config = salaryConfigDAO.getCurrentConfig();

            if (config == null) {
                System.out.println("Den vrethike rythmisi misthou. Paraleipsi ypologismou misthodosias.");
                return;
            }

            LocalDate today = LocalDate.now();
            LocalDate currentMonthEnd = today.with(TemporalAdjusters.lastDayOfMonth());

            int totalPaymentsCreated = 0;

            for (Employee employee : allEmployees) {
                if (employee.getStartDate() == null) {
                    continue;
                }

                // Xekiname apo tin teleutaia mera tou mina enarxis tou ypallilou
                LocalDate payrollDate = employee.getStartDate().with(TemporalAdjusters.lastDayOfMonth());

                // Kathorismos tis teleytaias imerominieas misthodosias
                LocalDate endDate = currentMonthEnd;
                if (employee.getEndDate() != null && employee.getEndDate().isBefore(currentMonthEnd)) {
                    endDate = employee.getEndDate().with(TemporalAdjusters.lastDayOfMonth());
                }

                while (!payrollDate.isAfter(endDate)) {
                    // Elegxos an o ypallilos itan energos afti tin imerominia
                    if (!employee.isActiveOn(payrollDate)) {
                        payrollDate = payrollDate.plusMonths(1).with(TemporalAdjusters.lastDayOfMonth());
                        continue;
                    }

                    // Elegxos an yparxei idi pliromei gia afton ton mina
                    List<Payment> existingPayments = paymentDAO.findByEmployeeAndPeriod(
                            employee.getId(),
                            payrollDate.withDayOfMonth(1),
                            payrollDate
                    );

                    if (!existingPayments.isEmpty()) {
                        // I pliromei yparxei idi, paraleipsi
                        payrollDate = payrollDate.plusMonths(1).with(TemporalAdjusters.lastDayOfMonth());
                        continue;
                    }

                    // Lipsi symvasis gia symvasiuxous ypallilous
                    Contract contract = contractDAO.findActiveContract(employee.getId(), payrollDate);

                    // Paraleipsi symvasiuxon xoris energi symvasi
                    if (employee.getEmploymentType() == EmploymentType.CONTRACT && contract == null) {
                        payrollDate = payrollDate.plusMonths(1).with(TemporalAdjusters.lastDayOfMonth());
                        continue;
                    }

                    // Lipsi paidion gia ypologismo oikogeneiakoy epidomatos
                    List<Child> children = childDAO.findByEmployee(employee.getId());

                    // Ypologismos analytikis misthodosias
                    SalaryCalculator.SalaryBreakdown breakdown = calculator.calculateMonthlySalaryBreakdown(
                            employee, contract, config, children, payrollDate
                    );

                    // Dimiourgia kai eisagogi pliromis
                    Payment payment = new Payment();
                    payment.setEmployeeId(employee.getId());
                    payment.setPaymentDate(payrollDate);
                    payment.setBaseAmount(breakdown.getBaseAmount());
                    payment.setYearsServiceBonus(breakdown.getYearsServiceBonus());
                    payment.setFamilyAllowance(breakdown.getFamilyAllowance());
                    payment.setSpecialAllowance(breakdown.getSpecialAllowance());

                    paymentDAO.insert(payment);
                    totalPaymentsCreated++;

                    // Metavasi ston epomeno mina
                    payrollDate = payrollDate.plusMonths(1).with(TemporalAdjusters.lastDayOfMonth());
                }
            }

            System.out.println("Dimiourgithikan " + totalPaymentsCreated + " istorikes eggrafes pliromon.");

        } catch (Exception e) {
            System.err.println("Apotixia ypologismou istorikon misthodotion: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Ektelei ena SQL script apo arxeio.
     * Xorizoume tis entoles me to ; kai tis ekteloume mia mia.
     */
    private void runSqlScript(Connection conn, String fileName) {
        try (InputStream is = getClass().getClassLoader().getResourceAsStream(fileName);
             Statement stmt = conn.createStatement()) {

            if (is == null) {
                System.err.println("Sfalma: To arxeio " + fileName + " den vrethike!");
                return;
            }

            BufferedReader reader = new BufferedReader(new InputStreamReader(is, "UTF-8"));
            String script = reader.lines().collect(Collectors.joining("\n"));

            // Xorismos entolon me to ;
            String[] commands = script.split(";");
            for (String command : commands) {
                if (command.trim().length() > 0) {
                    try {
                        stmt.execute(command);
                    } catch (SQLException e) {
                        // Agnoisi proeidopoiiseon gia yparxonta antikeimena
                        if (!e.getMessage().contains("already exists")) {
                            System.out.println("SQL pliroforisi: " + e.getMessage());
                        }
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Epistrefei mia nea syndesi me ti vasi dedomenon.
     */
    public static Connection getConnection() throws SQLException {
        if (instance == null) getInstance();
        return DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
    }

    /**
     * Methodos gia xeirokinioti dokimi tis arxikopoiisis.
     */
    public static void main(String[] args) {
        System.out.println("Enarxi xeirokiniitis arxikopoiisis...");
        DatabaseConnection.getInstance().checkAndInitializeDatabase();
        System.out.println("Telos xeirokiniitis arxikopoiisis.");
    }
}
