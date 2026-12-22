package model;

import java.util.ArrayList;
import java.util.List;

/**
 * Outcome of the eligibility check: ELIGIBLE, or NOT ELIGIBLE with every reason found.
 * The candidate is eligible only when there are no reasons.
 */
public class EligibilityResult {

    public static final String MEETS_ALL = "Meets all eligibility criteria";

    private final Candidate candidate;
    private final Job job;
    private final List<String> reasons = new ArrayList<>();
    private boolean alreadyApplied;

    public EligibilityResult(Candidate candidate, Job job) {
        this.candidate = candidate;
        this.job = job;
    }

    public void addReason(String reason) { reasons.add(reason); }

    public Candidate getCandidate() { return candidate; }
    public Job getJob() { return job; }
    public List<String> getReasons() { return reasons; }

    public boolean isEligible() { return reasons.isEmpty(); }

    public boolean isAlreadyApplied() { return alreadyApplied; }
    public void setAlreadyApplied(boolean alreadyApplied) { this.alreadyApplied = alreadyApplied; }

    /** "ELIGIBLE" or "NOT ELIGIBLE". */
    public String getResultText() { return isEligible() ? "ELIGIBLE" : "NOT ELIGIBLE"; }

    /** One line, used for the database and for exception messages. */
    public String getReasonText() {
        return isEligible() ? MEETS_ALL : String.join("; ", reasons);
    }
}
