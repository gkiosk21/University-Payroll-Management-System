package web;

import enums.MaritalStatus;
import enums.StaffCategory;
import model.*;
import util.Constants;
import util.DateUtil;

import java.time.LocalDate;
import java.util.List;

/**
 * Ypologistis misthou.
 * Periexei ti logiki ypologismou miniaiou misthou gia olous tous typous ypallilon.
 */
public class SalaryCalculator {

    /**
     * Kentriki methodos ypologismou miniaiou misthou.
     * Xrisimopoieitai apo tin PayrollService.
     */
    public double calculateMonthlySalary(
            Employee employee,
            Contract activeContract,
            SalaryConfig config,
            List<Child> children,
            LocalDate payrollDate
    ) {
        // Vasikos misthos (apo rythmisi i symvasi)
        double base = calculateBaseSalary(employee, activeContract, config);

        // Epidoma proypiresies (mono gia monimous)
        double seniorityIncrease = calculateSeniorityIncrease(employee, base, payrollDate);

        // Oikogeneiako epidoma (syzygos kai paidia)
        double familyAllowance = calculateFamilyAllowance(employee, children, base);

        // Akadimaika epidomata (ereynas i vivliothikis)
        double academicExtras = calculateAcademicExtras(employee, config);

        return base + seniorityIncrease + familyAllowance + academicExtras;
    }

    /**
     * Ypologismos vasikou misthou.
     * Gia monimous: apo tin rythmisi misthou.
     * Gia symvasiuxous: apo ti symvasi.
     */
    private double calculateBaseSalary(Employee employee, Contract contract, SalaryConfig config) {

        if (employee.isPermanent()) {
            // Monimos Dioikitikos i Akadimaikos
            if (employee.getStaffCategory() == StaffCategory.ADMINISTRATIVE)
                return config.getAdminBaseSalary();
            else
                return config.getAcademicBaseSalary();
        }

        // Symvasiuxos ypallilos
        if (contract == null)
            throw new IllegalStateException("Den yparxei energi symvasi gia ton symvasiuxo ypallilo");

        return contract.getMonthlySalary();
    }

    /**
     * Ypologismos epidomatos proypiresies.
     * 15% gia kathe xrono meta ton proto.
     * Mono gia monimous ypallilous.
     */
    private double calculateSeniorityIncrease(Employee employee, double baseSalary, LocalDate date) {

        if (!employee.isPermanent())
            return 0.0;

        if (employee.getStartDate() == null)
            return 0.0;

        int years = DateUtil.fullYearsBetween(employee.getStartDate(), date);

        if (years <= 1)
            return 0.0;

        int extraYears = years - 1;

        return baseSalary * extraYears * Constants.SENIORITY_PERCENT;
    }

    /**
     * Ypologismos oikogeneiakoy epidomatos.
     * 5% gia syzigo kai 5% gia kathe aniliko paidi.
     */
    private double calculateFamilyAllowance(Employee employee, List<Child> children, double baseSalary) {

        double percentage = 0.0;

        // Egamos: +5%
        if (employee.getMaritalStatus() == MaritalStatus.MARRIED) {
            percentage += Constants.SPOUSE_ALLOWANCE_PERCENT;
        }

        // Paidia: +5% gia kathe aniliko
        if (children != null) {
            long minors = children.stream()
                    .filter(c -> DateUtil.isMinor(c.getBirthDate()))
                    .count();

            percentage += (minors * Constants.CHILD_ALLOWANCE_PERCENT);
        }

        return baseSalary * percentage;
    }

    /**
     * Ypologismos akadimaikou epidomatos.
     * Epidoma ereynas gia monimous kathigites.
     * Epidoma vivliothikis gia symvasiuxous kathigites.
     */
    private double calculateAcademicExtras(Employee employee, SalaryConfig config) {

        if (employee.getStaffCategory() != StaffCategory.FACULTY)
            return 0.0;

        if (employee.isPermanent()) {
            // Monimos kathigitis: epidoma ereynas
            return config.getResearchAllowance();
        } else {
            // Symvasiuxos kathigitis: epidoma vivliothikis
            return config.getLibraryAllowance();
        }
    }

    /**
     * Analytiki analysi misthou.
     * Epistrefei ola ta stoixeia xexorista gia tin eggrafei pliromis.
     */
    public static class SalaryBreakdown {
        private double baseAmount;
        private double yearsServiceBonus;
        private double familyAllowance;
        private double specialAllowance;

        public SalaryBreakdown() {}

        public double getBaseAmount() { return baseAmount; }
        public void setBaseAmount(double baseAmount) { this.baseAmount = baseAmount; }

        public double getYearsServiceBonus() { return yearsServiceBonus; }
        public void setYearsServiceBonus(double yearsServiceBonus) {
            this.yearsServiceBonus = yearsServiceBonus;
        }

        public double getFamilyAllowance() { return familyAllowance; }
        public void setFamilyAllowance(double familyAllowance) {
            this.familyAllowance = familyAllowance;
        }

        public double getSpecialAllowance() { return specialAllowance; }
        public void setSpecialAllowance(double specialAllowance) {
            this.specialAllowance = specialAllowance;
        }

        public double getTotalAmount() {
            return baseAmount + yearsServiceBonus + familyAllowance + specialAllowance;
        }
    }

    /**
     * Ypologismos miniaiou misthou me analytiki analysi.
     * Epistrefei ola ta stoixeia xexorista gia tin eggrafei pliromis.
     */
    public SalaryBreakdown calculateMonthlySalaryBreakdown(
            Employee employee,
            Contract activeContract,
            SalaryConfig config,
            List<Child> children,
            LocalDate payrollDate
    ) {
        SalaryBreakdown breakdown = new SalaryBreakdown();

        // Vasikos misthos
        double base = calculateBaseSalary(employee, activeContract, config);
        breakdown.setBaseAmount(base);

        // Epidoma proypiresies (mono gia monimous)
        double seniority = calculateSeniorityIncrease(employee, base, payrollDate);
        breakdown.setYearsServiceBonus(seniority);

        // Oikogeneiako epidoma
        double family = calculateFamilyAllowance(employee, children, base);
        breakdown.setFamilyAllowance(family);

        // Akadimaika epidomata
        double academic = calculateAcademicExtras(employee, config);
        breakdown.setSpecialAllowance(academic);

        return breakdown;
    }
}
