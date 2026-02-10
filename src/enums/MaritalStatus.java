package enums;

public enum MaritalStatus {
    SINGLE("single"),
    MARRIED("married");

    private final String dbValue;

    MaritalStatus(String dbValue) {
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
     * @param dbValue The value from database ('single' or 'married')
     * @return Corresponding enum value
     * @throws IllegalArgumentException if invalid value
     */
    public static MaritalStatus fromDbValue(String dbValue) {
        if (dbValue == null) {
            return null;
        }

        for (MaritalStatus status : values()) {
            if (status.dbValue.equalsIgnoreCase(dbValue)) {
                return status;
            }
        }

        throw new IllegalArgumentException("Invalid marital status: " + dbValue);
    }

    /**
     * Check if married
     */
    public boolean isMarried() {
        return this == MARRIED;
    }

    /**
     * Check if single
     */
    public boolean isSingle() {
        return this == SINGLE;
    }

    @Override
    public String toString() {
        return dbValue;
    }
}
