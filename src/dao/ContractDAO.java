package dao;

import model.Contract;
import java.time.LocalDate;
import java.util.List;

public interface ContractDAO {

    Contract findById(int id) throws Exception;

    List<Contract> findByEmployee(int employeeId) throws Exception;

    Contract findActiveContract(int employeeId, LocalDate date) throws Exception;

    void insert(Contract contract) throws Exception;

    void update(Contract contract) throws Exception;

    void delete(int id) throws Exception;
}
