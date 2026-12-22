package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

import model.Application;
import util.DBConnection;

/**
 * Database operations for applications and application_history.
 * insert() uses a TRANSACTION: the application and its first history row are saved together.
 */
public class ApplicationDAO {

    private static final String SELECT_BASE =
            "SELECT a.application_id, a.application_code, a.candidate_id, c.candidate_code, c.full_name, "
          + "a.job_id, j.job_code, j.job_title, co.company_name, a.applied_at, a.eligibility_status, "
          + "a.eligibility_reason, a.application_status, a.source "
          + "FROM applications a "
          + "JOIN candidates c ON c.candidate_id = a.candidate_id "
          + "JOIN jobs j ON j.job_id = a.job_id "
          + "JOIN companies co ON co.company_id = j.company_id ";

    /**
     * Saves the application and its first history row. Returns the new application_id.
     * Throws SQLIntegrityConstraintViolationException if the candidate already applied for the job.
     */
    public int insert(Application a, int changedBy) throws SQLException {
        String sql = "INSERT INTO applications (application_code, candidate_id, job_id, eligibility_status, "
                   + "eligibility_reason, application_status, source) VALUES (?,?,?,?,?,?,?)";
        String historySql = "INSERT INTO application_history (application_id, old_status, new_status, remarks, "
                          + "changed_by) VALUES (?, NULL, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection()) {
            con.setAutoCommit(false);
            try {
                int applicationId;
                try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setString(1, a.getApplicationCode());
                    ps.setInt(2, a.getCandidateId());
                    ps.setInt(3, a.getJobId());
                    ps.setString(4, a.getEligibilityStatus());
                    ps.setString(5, a.getEligibilityReason());
                    ps.setString(6, a.getApplicationStatus());
                    ps.setString(7, a.getSource());
                    ps.executeUpdate();

                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        if (!keys.next()) {
                            throw new SQLException("Application was not saved: no key returned.");
                        }
                        applicationId = keys.getInt(1);
                    }
                }
                try (PreparedStatement ps = con.prepareStatement(historySql)) {
                    ps.setInt(1, applicationId);
                    ps.setString(2, a.getApplicationStatus());
                    ps.setString(3, "Application created");
                    ps.setInt(4, changedBy);
                    ps.executeUpdate();
                }
                con.commit();
                return applicationId;
            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        }
    }

    /** True if this candidate has already applied for this job. */
    public boolean exists(int candidateId, int jobId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM applications WHERE candidate_id=? AND job_id=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, candidateId);
            ps.setInt(2, jobId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    /** Returns the application, or null if not found. */
    public Application findByCode(String code) throws SQLException {
        String sql = SELECT_BASE + "WHERE a.application_code=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, code);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    public List<Application> findAll() throws SQLException {
        return findList(SELECT_BASE + "ORDER BY a.application_id", -1);
    }

    public List<Application> findByCandidate(int candidateId) throws SQLException {
        return findList(SELECT_BASE + "WHERE a.candidate_id=? ORDER BY a.application_id", candidateId);
    }

    public List<Application> findByJob(int jobId) throws SQLException {
        return findList(SELECT_BASE + "WHERE a.job_id=? ORDER BY a.application_id", jobId);
    }

    /** Next number for the application code (APP-YYYY-NNNN). */
    public int getNextSequenceNumber() throws SQLException {
        String sql = "SELECT COALESCE(MAX(application_id), 0) + 1 FROM applications";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 1;
        }
    }

    // ---------- private helpers ----------

    /** param = -1 means the SQL has no parameter. */
    private List<Application> findList(String sql, int param) throws SQLException {
        List<Application> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            if (param >= 0) {
                ps.setInt(1, param);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    private Application mapRow(ResultSet rs) throws SQLException {
        Application a = new Application();
        a.setApplicationId(rs.getInt("application_id"));
        a.setApplicationCode(rs.getString("application_code"));
        a.setCandidateId(rs.getInt("candidate_id"));
        a.setCandidateCode(rs.getString("candidate_code"));
        a.setCandidateName(rs.getString("full_name"));
        a.setJobId(rs.getInt("job_id"));
        a.setJobCode(rs.getString("job_code"));
        a.setJobTitle(rs.getString("job_title"));
        a.setCompanyName(rs.getString("company_name"));
        Timestamp ts = rs.getTimestamp("applied_at");
        a.setAppliedAt(ts == null ? null : ts.toLocalDateTime());
        a.setEligibilityStatus(rs.getString("eligibility_status"));
        a.setEligibilityReason(rs.getString("eligibility_reason"));
        a.setApplicationStatus(rs.getString("application_status"));
        a.setSource(rs.getString("source"));
        return a;
    }
}
