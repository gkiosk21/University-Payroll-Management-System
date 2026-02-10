package enums;

public enum StaffCategory {
    ADMINISTRATIVE("administrative"),
    FACULTY("faculty");

    private final String dbValue;

    StaffCategory(String dbValue) {
        this.dbValue = dbValue;
    }

    /**
     * Get the database string value
     */
    public String getDbValue() {
        return dbValue;
    }

    /**
     * Convert database string to enum
     *
     * @param dbValue The value from database ('administrative' or 'faculty')
     * @return Corresponding enum value
     * @throws IllegalArgumentException if invalid value
     */
    public static StaffCategory fromDbValue(String dbValue) {
        if (dbValue == null) {
            return null;
        }

        for (StaffCategory category : values()) {
            if (category.dbValue.equalsIgnoreCase(dbValue)) {
                return category;
            }
        }

        throw new IllegalArgumentException("Invalid staff category: " + dbValue);
    }

    /**
     * Check if this is administrative staff
     */
    public boolean isAdministrative() {
        return this == ADMINISTRATIVE;
    }

    /**
     * Check if this is faculty staff
     */
    public boolean isFaculty() {
        return this == FACULTY;
    }

    @Override
    public String toString() {
        return dbValue;
    }
}
