package dao;

import model.SalaryConfig;

public interface SalaryConfigDAO {

    SalaryConfig getCurrentConfig() throws Exception;

    void insertNewConfig(SalaryConfig config) throws Exception;
}
