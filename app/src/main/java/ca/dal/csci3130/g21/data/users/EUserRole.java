package ca.dal.csci3130.g21.data.users;

import androidx.annotation.NonNull;

public enum EUserRole {
    EMPLOYER("Employer"),
    EMPLOYEE("Employee");

    private final String displayText;

    EUserRole(String text) {
        this.displayText = text;
    }

    /**
     * Gets a EUserRole value from a string
     * @param value one of "Employer" or "Employee"
     * @return the EUserRole value corresponding to the input
     * @throws IllegalArgumentException if the input is not "Employer" or "Employee"
     */
    public static EUserRole fromString(String value) {
        if (value.equalsIgnoreCase("Employer")) {
            return EMPLOYER;
        } else if (value.equalsIgnoreCase("Employee")) {
            return EMPLOYEE;
        } else {
            throw new IllegalArgumentException("Malformed user role enum: " + value);
        }
    }

    @NonNull
    @Override
    public String toString() {
        return displayText;
    }
}
