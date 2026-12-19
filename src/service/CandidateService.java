package service;

import java.sql.SQLException;
import java.time.Year;
import java.util.List;
import java.util.regex.Pattern;

import dao.CandidateDAO;
import exception.CandidateNotFoundException;
import model.Candidate;
import util.ActivityLogger;

/**
 * Business rules for candidates.
 * Validation problems throw IllegalArgumentException with a clear message.
 */
public class CandidateService {

    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    private static final Pattern MOBILE_PATTERN = Pattern.compile("^[6-9][0-9]{9}$");

    private final CandidateDAO dao = new CandidateDAO();

    public Candidate addCandidate(Candidate c) throws SQLException {
        normalize(c);
        validate(c);

        if (dao.existsByEmail(c.getEmail(), 0)) {
            throw new IllegalArgumentException("Duplicate email: " + c.getEmail() + " is already registered.");
        }
        if (dao.existsByMobile(c.getMobile(), 0)) {
            throw new IllegalArgumentException("Duplicate mobile: " + c.getMobile() + " is already registered.");
        }

        c.setCandidateCode(generateCode());
        c.setProfileStatus("ACTIVE");
        c.setPlacementStatus("NOT_PLACED");
        c.setCandidateId(dao.insert(c));

        ActivityLogger.log("Candidate Created: " + c.getCandidateCode());
        return c;
    }

    /** Updates the candidate whose candidateId is set in c. */
    public Candidate updateCandidate(Candidate c) throws SQLException, CandidateNotFoundException {
        Candidate existing = getById(c.getCandidateId());
        normalize(c);
        validate(c);

        if (dao.existsByEmail(c.getEmail(), c.getCandidateId())) {
            throw new IllegalArgumentException("Duplicate email: " + c.getEmail() + " belongs to another candidate.");
        }
        if (dao.existsByMobile(c.getMobile(), c.getCandidateId())) {
            throw new IllegalArgumentException("Duplicate mobile: " + c.getMobile() + " belongs to another candidate.");
        }

        dao.update(c);
        c.setCandidateCode(existing.getCandidateCode());
        ActivityLogger.log("Candidate Updated: " + existing.getCandidateCode());
        return c;
    }

    public Candidate getById(int candidateId) throws SQLException, CandidateNotFoundException {
        Candidate c = dao.findById(candidateId);
        if (c == null) {
            throw new CandidateNotFoundException("No candidate found with id " + candidateId);
        }
        return c;
    }

    public Candidate getByCode(String code) throws SQLException, CandidateNotFoundException {
        Candidate c = (code == null) ? null : dao.findByCode(code.trim().toUpperCase());
        if (c == null) {
            throw new CandidateNotFoundException("No candidate found with code " + code);
        }
        return c;
    }

    public List<Candidate> getAllCandidates() throws SQLException {
        return dao.findAll();
    }

    public List<Candidate> searchCandidates(String keyword) throws SQLException {
        if (keyword == null || keyword.trim().isEmpty()) {
            throw new IllegalArgumentException("Search keyword cannot be empty.");
        }
        return dao.search(keyword.trim());
    }

    /** Soft delete: the row stays, profile_status becomes INACTIVE. */
    public void deactivateCandidate(int candidateId) throws SQLException, CandidateNotFoundException {
        Candidate c = getById(candidateId);
        if ("INACTIVE".equals(c.getProfileStatus())) {
            throw new IllegalArgumentException(c.getCandidateCode() + " is already inactive.");
        }
        dao.updateProfileStatus(candidateId, "INACTIVE");
        ActivityLogger.log("Candidate Deactivated: " + c.getCandidateCode());
    }

    // ---------- private helpers ----------

    private String generateCode() throws SQLException {
        return String.format("CAN-%d-%04d", Year.now().getValue(), dao.getNextSequenceNumber());
    }

    private void normalize(Candidate c) {
        c.setFullName(clean(c.getFullName()));
        c.setEmail(c.getEmail() == null ? null : c.getEmail().trim().toLowerCase());
        c.setMobile(clean(c.getMobile()));
        c.setQualification(clean(c.getQualification()));
        c.setCollege(blankToNull(c.getCollege()));
        c.setUniversity(blankToNull(c.getUniversity()));
        c.setPrimaryTechnology(blankToNull(c.getPrimaryTechnology()));
        c.setCurrentLocation(blankToNull(c.getCurrentLocation()));
        c.setPreferredLocation(blankToNull(c.getPreferredLocation()));
    }

    private void validate(Candidate c) {
        if (c.getFullName() == null || c.getFullName().isEmpty()) {
            throw new IllegalArgumentException("Full name is required.");
        }
        if (c.getEmail() == null || !EMAIL_PATTERN.matcher(c.getEmail()).matches()) {
            throw new IllegalArgumentException("Invalid email address.");
        }
        if (c.getMobile() == null || !MOBILE_PATTERN.matcher(c.getMobile()).matches()) {
            throw new IllegalArgumentException("Mobile must be 10 digits and start with 6, 7, 8 or 9.");
        }
        if (c.getQualification() == null || c.getQualification().isEmpty()) {
            throw new IllegalArgumentException("Qualification is required.");
        }
        if (c.getPercentage() < 0 || c.getPercentage() > 100) {
            throw new IllegalArgumentException("Percentage must be between 0 and 100.");
        }
        if (c.getBacklogCount() < 0) {
            throw new IllegalArgumentException("Backlog count cannot be negative.");
        }
        int maxYear = Year.now().getValue() + 5;
        if (c.getPassingYear() < 1990 || c.getPassingYear() > maxYear) {
            throw new IllegalArgumentException("Passing year must be between 1990 and " + maxYear + ".");
        }
    }

    private String clean(String s) {
        return s == null ? null : s.trim();
    }

    private String blankToNull(String s) {
        return (s == null || s.trim().isEmpty()) ? null : s.trim();
    }
}
