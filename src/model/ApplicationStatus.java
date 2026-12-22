package model;

import java.util.Arrays;

/** All statuses allowed by the application_status column. */
public enum ApplicationStatus {
    APPLIED,
    ELIGIBILITY_VERIFIED,
    SHORTLISTED,
    INTERVIEW_SCHEDULED,
    INTERVIEWED,
    SELECTED,
    OFFERED,
    JOINED,
    REJECTED,
    WITHDRAWN;

    /** Reads the exact value stored in the database. */
    public static ApplicationStatus fromDb(String value) {
        return valueOf(value);
    }

    /**
     * Reads user text such as "shortlisted" or "interview scheduled".
     * Throws IllegalArgumentException with the list of valid names if it is unknown.
     */
    public static ApplicationStatus parse(String text) {
        if (text != null) {
            String cleaned = text.trim().toUpperCase().replace(' ', '_');
            for (ApplicationStatus s : values()) {
                if (s.name().equals(cleaned)) {
                    return s;
                }
            }
        }
        throw new IllegalArgumentException("Unknown status \"" + text + "\". Valid statuses: "
                + Arrays.toString(values()));
    }
}
