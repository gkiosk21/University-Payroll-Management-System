package model;

import java.time.LocalDate;
/* Σκοπός:
 * Να επιτρέπει τον υπολογισμό οικογενειακού επιδόματος
 * βάσει ανήλικων τέκνων.
 */
public class Child {

    private int id;
    private int employeeId;

    private LocalDate birthDate;

    public Child() {}

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getEmployeeId() { return employeeId; }
    public void setEmployeeId(int employeeId) { this.employeeId = employeeId; }

    public LocalDate getBirthDate() { return birthDate; }
    public void setBirthDate(LocalDate birthDate) { this.birthDate = birthDate; }
}
