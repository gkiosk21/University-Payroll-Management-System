package dao;

import model.Child;
import java.util.List;

public interface ChildDAO {

    List<Child> findByEmployee(int employeeId) throws Exception;

    void insert(Child child) throws Exception;

    void update(Child child) throws Exception;

    void delete(int id) throws Exception;

}
