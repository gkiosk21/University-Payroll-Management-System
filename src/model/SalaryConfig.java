package model;

public class SalaryConfig {

    private int id;

    private double adminBaseSalary;
    private double academicBaseSalary;

    private double researchAllowance;     // permanent academics
    private double libraryAllowance;      // contract academics

    public SalaryConfig(){}

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public double getAdminBaseSalary() { return adminBaseSalary; }
    public void setAdminBaseSalary(double adminBaseSalary) { this.adminBaseSalary = adminBaseSalary; }

    public double getAcademicBaseSalary() { return academicBaseSalary; }
    public void setAcademicBaseSalary(double academicBaseSalary) { this.academicBaseSalary = academicBaseSalary; }

    public double getResearchAllowance() { return researchAllowance; }
    public void setResearchAllowance(double researchAllowance) { this.researchAllowance = researchAllowance; }

    public double getLibraryAllowance() { return libraryAllowance; }
    public void setLibraryAllowance(double libraryAllowance) { this.libraryAllowance = libraryAllowance; }
}
