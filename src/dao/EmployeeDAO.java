package dao;

import model.Employee;
import java.time.LocalDate;
import java.util.List;

public interface EmployeeDAO {

    Employee findById(int id) throws Exception;

    List<Employee> findAll() throws Exception;

    List<Employee> findActiveOn(LocalDate date) throws Exception;

    void insert(Employee employee) throws Exception;

    void update(Employee employee) throws Exception;

    void delete(int id) throws Exception;
}
