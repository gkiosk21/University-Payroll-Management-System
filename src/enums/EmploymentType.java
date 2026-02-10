package enums;

/**
 * EmploymentType Enum
 * Represents the two types of employment at the University
 *
 * Values match the database ENUM: 'permanent', 'contract'
 */
public enum EmploymentType {
    PERMANENT("permanent"),
    CONTRACT("contract");

    private final String dbValue;

    EmploymentType(String dbValue) {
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
     * @param dbValue The value from database ('permanent' or 'contract')
     * @return Corresponding enum value
     * @throws IllegalArgumentException if invalid value
     */
    public static EmploymentType fromDbValue(String dbValue) {
        if (dbValue == null) {
            return null;
        }

        for (EmploymentType type : values()) {
            if (type.dbValue.equalsIgnoreCase(dbValue)) {
                return type;
            }
        }

        throw new IllegalArgumentException("Invalid employment type: " + dbValue);
    }

    /**
     * Check if this is permanent employment
     */
    public boolean isPermanent() {
        return this == PERMANENT;
    }

    /**
     * Check if this is contract employment
     */
    public boolean isContract() {
        return this == CONTRACT;
    }

    @Override
    public String toString() {
        return dbValue;
    }
}