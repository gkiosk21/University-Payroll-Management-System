package dao;

import model.Payment;
import java.time.LocalDate;
import java.util.List;

public interface PaymentDAO {

    void beginTransaction() throws Exception;

    void commit() throws Exception;

    void rollback() throws Exception;

    void insert(Payment payment) throws Exception;

    Payment findLastPayment(int employeeId) throws Exception;

    Payment findLastPaymentForEmployee(int employeeId) throws Exception;

    List<Payment> findByMonth(LocalDate date) throws Exception;

    List<Payment> findByPeriod(LocalDate from, LocalDate to) throws Exception;

    List<Payment> findByEmployeeAndPeriod(int employeeId, LocalDate from, LocalDate to) throws Exception;
}
