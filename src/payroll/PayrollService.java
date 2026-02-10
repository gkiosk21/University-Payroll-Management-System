package payroll;

import exceptions.InvalidDateException;
import exceptions.PayrollProcessingException;
import model.*;
import util.ValidationUtil;
import dao.*;
import dao.impl.PaymentDAOImpl;
import web.SalaryCalculator;

import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.List;

/**
 * Ypiresia diaxeirisis misthodosias.
 * Periexei ti logiki gia ton ypologismo kai tin katavoli misthon.
 */
public class PayrollService {

    private final EmployeeDAO employeeDAO;
    private final PaymentDAO paymentDAO;
    private final ContractDAO contractDAO;
    private final ChildDAO childDAO;
    private final SalaryConfigDAO salaryConfigDAO;
    private final SalaryCalculator calculator;

    public PayrollService(
            EmployeeDAO employeeDAO,
            PaymentDAO paymentDAO,
            ContractDAO contractDAO,
            ChildDAO childDAO,
            SalaryConfigDAO salaryConfigDAO,
            SalaryCalculator calculator
    ) {
        this.employeeDAO = employeeDAO;
        this.paymentDAO = paymentDAO;
        this.contractDAO = contractDAO;
        this.childDAO = childDAO;
        this.salaryConfigDAO = salaryConfigDAO;
        this.calculator = calculator;
    }

    /**
     * Elegxei oti o neos misthos den einai mikroteros apo ton proigoumeno.
     * Xrisimopoiei tin imerominia gia na apofygei lathos eidopoiiseis
     * otan epanaypologizoume istorika dedomena.
     */
    private void enforceNoSalaryDecrease(int employeeId, double newSalary, LocalDate currentPayrollDate)
            throws PayrollProcessingException {

        try {
            // Vriskei tin teleutaia pliromei PRIN apo tin trexousa imerominia
            Payment lastPayment = ((PaymentDAOImpl) paymentDAO)
                    .findLastPaymentBeforeDate(employeeId, currentPayrollDate);

            if (lastPayment == null)
                return; // Proti pliromei, den xreiazetai elegxos

            // An o neos misthos einai mikroteros, petame exception
            if (newSalary < lastPayment.getTotalAmount()) {
                throw new PayrollProcessingException(
                        "Anixteutike meiosi misthou gia ton ypallilo " + employeeId +
                                ". Neos: " + newSalary + ", Palios: " + lastPayment.getTotalAmount()
                );
            }

        } catch (Exception e) {
            throw new PayrollProcessingException(
                    "Apotixia epalitheysis istorikou misthou gia ton ypallilo " + employeeId, e
            );
        }
    }

    /**
     * Epexergasia misthodosias gia evreos xronikon diastimaton.
     * Ypologizei ti misthodoseia gia kathe mina sto diasitma.
     */
    public List<PayrollReport> processPayrollBatch(LocalDate start, LocalDate end)
            throws InvalidDateException, PayrollProcessingException {

        List<PayrollReport> reports = new ArrayList<>();

        LocalDate current = start.with(TemporalAdjusters.lastDayOfMonth());
        LocalDate finalDate = end.with(TemporalAdjusters.lastDayOfMonth());

        if (current.isAfter(finalDate)) {
            throw new InvalidDateException("I imerominia enarxis prepei na einai prin tin imerominia lixis.");
        }

        while (!current.isAfter(finalDate)) {
            // Epexergasia tou mina kai prosthiki stin lista anaforon
            PayrollReport report = processMonthlyPayroll(current);
            reports.add(report);

            // Metavasi ston epomeno mina
            current = current.plusMonths(1).with(TemporalAdjusters.lastDayOfMonth());
        }

        return reports;
    }

    /**
     * Epexergasia miniaieas misthodosias.
     * Ypologizei kai apothikevei tis pliromes gia olous tous energous ypallilous.
     */
    public PayrollReport processMonthlyPayroll(LocalDate date)
            throws InvalidDateException, PayrollProcessingException {

        ValidationUtil.ensureLastOfMonth(date);

        try {
            // Vima 1: Lipsi ton energon ypallilon gia afti tin imerominia
            List<Employee> employees = employeeDAO.findActiveOn(date);
            SalaryConfig config = salaryConfigDAO.getCurrentConfig();

            paymentDAO.beginTransaction();

            PayrollReport report = new PayrollReport(date);

            for (Employee e : employees) {
                Contract contract = contractDAO.findActiveContract(e.getId(), date);

                // Gia symvasiuxous xoris energi symvasi, paraleipsi
                if (e.getEmploymentType() == enums.EmploymentType.CONTRACT && contract == null) {
                    continue;
                }

                List<Child> children = childDAO.findByEmployee(e.getId());

                // Ypologismos analytikis misthodosias
                SalaryCalculator.SalaryBreakdown breakdown =
                        calculator.calculateMonthlySalaryBreakdown(
                                e, contract, config, children, date
                        );

                double totalSalary = breakdown.getTotalAmount();

                // Vima 2: Epalitheusi oti den yparxei meiosi misthou
                enforceNoSalaryDecrease(e.getId(), totalSalary, date);

                // Vima 3: Apothikeysi tis pliromis
                Payment p = new Payment();
                p.setEmployeeId(e.getId());
                p.setPaymentDate(date);
                p.setBaseAmount(breakdown.getBaseAmount());
                p.setYearsServiceBonus(breakdown.getYearsServiceBonus());
                p.setFamilyAllowance(breakdown.getFamilyAllowance());
                p.setSpecialAllowance(breakdown.getSpecialAllowance());

                paymentDAO.insert(p);
                report.addPayment(e, p);
            }

            paymentDAO.commit();
            return report;

        } catch (Exception ex) {
            try {
                paymentDAO.rollback();
            } catch (Exception ignore) {}

            throw new PayrollProcessingException(
                    "I misthodoseia apetixe gia tin imerominia " + date + ": " + ex.getMessage(), ex
            );
        }
    }
}
