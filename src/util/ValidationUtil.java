package util;

import exceptions.*;
import model.Employee;
import model.SalaryConfig;

import java.time.LocalDate;

/**
 * Voithitiki klasi gia epalitheusis dedomenon.
 * Periexei methodous elegxou imirominion kai dedomenon ypallilon.
 */
public class ValidationUtil {

    /**
     * Elegxei oti i imerominia einai i proti mera tou mina.
     */
    public static void ensureFirstOfMonth(LocalDate date) throws InvalidDateException {
        if (date.getDayOfMonth() != 1) {
            throw new InvalidDateException(
                    "I imerominia " + date + " einai mi egkyri: prepei na einai i PROTI mera tou mina."
            );
        }
    }

    /**
     * Elegxei oti i imerominia einai i teleutaia mera tou mina.
     */
    public static void ensureLastOfMonth(LocalDate date) throws InvalidDateException {
        int last = date.lengthOfMonth();
        if (date.getDayOfMonth() != last) {
            throw new InvalidDateException(
                    "I imerominia " + date + " einai mi egkyri: prepei na einai i TELEUTAIA mera tou mina."
            );
        }
    }

    /**
     * Elegxei oti i imerominia den einai sto parelthon.
     * Epitrepoume ton trexonta mina kai to mellon.
     */
    public static void ensureNotInPast(LocalDate date) throws InvalidDateException {
        LocalDate today = LocalDate.now();

        // An einai idio etos kai idios minas epitrepetai
        if (date.getYear() == today.getYear() &&
                date.getMonth() == today.getMonth()) {
            return;
        }

        // Epitrepoume kathe mellontiki imerominia
        if (!date.isBefore(today.withDayOfMonth(1))) {
            return;
        }

        throw new InvalidDateException("I imerominia den mporei na einai se proigoumeno mina");
    }

    /**
     * Epalitheusi dedomenon ypallilou.
     * Xrisimopoieitai prin tin proslipsi kai tin enimerosi stoixeion.
     */
    public static void validateEmployeeData(Employee e) throws InvalidEmployeeDataException {

        if (e == null) {
            throw new InvalidEmployeeDataException("To antikeimeno ypallilou den mporei na einai null.");
        }

        if (e.getFirstName() == null || e.getFirstName().trim().isEmpty()) {
            throw new InvalidEmployeeDataException("O ypallilos prepei na exei egkyro onoma.");
        }

        if (e.getStaffCategory() == null) {
            throw new InvalidEmployeeDataException("I katigoria ypallilou den mporei na einai null.");
        }

        if (e.getEmploymentType() == null) {
            throw new InvalidEmployeeDataException("O typos apasxolisis den mporei na einai null.");
        }

        if (e.getStartDate() == null) {
            throw new InvalidEmployeeDataException("I imerominia proslipsis den mporei na einai null.");
        }
    }

    /**
     * Elegxei oti i nea rythmisi misthou den meiwnei misthous i epidomata.
     */
    public static void ensureNoDecreaseInConfig(
            SalaryConfig oldCfg,
            SalaryConfig newCfg
    ) throws InvalidSalaryConfigException {

        if (oldCfg == null) return; // Proti rythmisi, den xreiazetai elegxos

        // Elegxos vasikou misthou dioikitikou
        if (newCfg.getAdminBaseSalary() < oldCfg.getAdminBaseSalary()) {
            throw new InvalidSalaryConfigException(
                    "O vasikos misthos dioikitikou den mporei na meiothi (" +
                            newCfg.getAdminBaseSalary() + " < " +
                            oldCfg.getAdminBaseSalary() + ")."
            );
        }

        // Elegxos vasikou misthou akadimakou
        if (newCfg.getAcademicBaseSalary() < oldCfg.getAcademicBaseSalary()) {
            throw new InvalidSalaryConfigException(
                    "O vasikos misthos akadimaikou den mporei na meiothi (" +
                            newCfg.getAcademicBaseSalary() + " < " +
                            oldCfg.getAcademicBaseSalary() + ")."
            );
        }

        // Elegxos epidomatos ereynas
        if (newCfg.getResearchAllowance() < oldCfg.getResearchAllowance()) {
            throw new InvalidSalaryConfigException(
                    "To epidoma ereynas den mporei na meiothi."
            );
        }

        // Elegxos epidomatos vivliothikis
        if (newCfg.getLibraryAllowance() < oldCfg.getLibraryAllowance()) {
            throw new InvalidSalaryConfigException(
                    "To epidoma vivliothikis den mporei na meiothi."
            );
        }
    }
}
