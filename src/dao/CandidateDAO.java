package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import model.Candidate;
import util.DBConnection;

/** Database operations for the candidates table. No business rules here. */
public class CandidateDAO {

    private static final String SELECT_COLUMNS =
            "SELECT candidate_id, candidate_code, full_name, email, mobile, qualification, "
          + "college, university, passing_year, percentage, backlog_count, primary_technology, "
          + "current_location, preferred_location, profile_status, placement_status "
          + "FROM candidates ";

    /** Inserts a candidate and returns the generated candidate_id. */
    public int insert(Candidate c) throws SQLException {
        String sql = "INSERT INTO candidates (candidate_code, full_name, email, mobile, qualification, "
                   + "college, university, passing_year, percentage, backlog_count, primary_technology, "
                   + "current_location, preferred_location, profile_status, placement_status) "
                   + "VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, c.getCandidateCode());
            ps.setString(2, c.getFullName());
            ps.setString(3, c.getEmail());
            ps.setString(4, c.getMobile());
            ps.setString(5, c.getQualification());
            ps.setString(6, c.getCollege());
            ps.setString(7, c.getUniversity());
            ps.setInt(8, c.getPassingYear());
            ps.setDouble(9, c.getPercentage());
            ps.setInt(10, c.getBacklogCount());
            ps.setString(11, c.getPrimaryTechnology());
            ps.setString(12, c.getCurrentLocation());
            ps.setString(13, c.getPreferredLocation());
            ps.setString(14, c.getProfileStatus());
            ps.setString(15, c.getPlacementStatus());
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        }
        return -1;
    }

    /** Updates the editable fields. Code, status and placement status are not changed here. */
    public boolean update(Candidate c) throws SQLException {
        String sql = "UPDATE candidates SET full_name=?, email=?, mobile=?, qualification=?, college=?, "
                   + "university=?, passing_year=?, percentage=?, backlog_count=?, primary_technology=?, "
                   + "current_location=?, preferred_location=? WHERE candidate_id=?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, c.getFullName());
            ps.setString(2, c.getEmail());
            ps.setString(3, c.getMobile());
            ps.setString(4, c.getQualification());
            ps.setString(5, c.getCollege());
            ps.setString(6, c.getUniversity());
            ps.setInt(7, c.getPassingYear());
            ps.setDouble(8, c.getPercentage());
            ps.setInt(9, c.getBacklogCount());
            ps.setString(10, c.getPrimaryTechnology());
            ps.setString(11, c.getCurrentLocation());
            ps.setString(12, c.getPreferredLocation());
            ps.setInt(13, c.getCandidateId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean updateProfileStatus(int candidateId, String status) throws SQLException {
        String sql = "UPDATE candidates SET profile_status=? WHERE candidate_id=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setInt(2, candidateId);
            return ps.executeUpdate() > 0;
        }
    }

    /** Returns the candidate, or null if not found. */
    public Candidate findById(int candidateId) throws SQLException {
        String sql = SELECT_COLUMNS + "WHERE candidate_id=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, candidateId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    /** Returns the candidate, or null if not found. */
    public Candidate findByCode(String code) throws SQLException {
        String sql = SELECT_COLUMNS + "WHERE candidate_code=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, code);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    public List<Candidate> findAll() throws SQLException {
        String sql = SELECT_COLUMNS + "ORDER BY candidate_id";
        List<Candidate> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    /** Searches name, code, email, mobile and technology. */
    public List<Candidate> search(String keyword) throws SQLException {
        String sql = SELECT_COLUMNS
                   + "WHERE full_name LIKE ? OR candidate_code LIKE ? OR email LIKE ? "
                   + "OR mobile LIKE ? OR primary_technology LIKE ? ORDER BY candidate_id";
        String pattern = "%" + keyword + "%";
        List<Candidate> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            for (int i = 1; i <= 5; i++) {
                ps.setString(i, pattern);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    /** excludeId lets an update ignore the candidate's own row. Use 0 when adding. */
    public boolean existsByEmail(String email, int excludeId) throws SQLException {
        return exists("SELECT COUNT(*) FROM candidates WHERE email=? AND candidate_id<>?", email, excludeId);
    }

    public boolean existsByMobile(String mobile, int excludeId) throws SQLException {
        return exists("SELECT COUNT(*) FROM candidates WHERE mobile=? AND candidate_id<>?", mobile, excludeId);
    }

    /** Next number for the candidate code (CAN-2026-NNNN). */
    public int getNextSequenceNumber() throws SQLException {
        String sql = "SELECT COALESCE(MAX(candidate_id), 0) + 1 FROM candidates";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 1;
        }
    }

    private boolean exists(String sql, String value, int excludeId) throws SQLException {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, value);
            ps.setInt(2, excludeId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    private Candidate mapRow(ResultSet rs) throws SQLException {
        Candidate c = new Candidate();
        c.setCandidateId(rs.getInt("candidate_id"));
        c.setCandidateCode(rs.getString("candidate_code"));
        c.setFullName(rs.getString("full_name"));
        c.setEmail(rs.getString("email"));
        c.setMobile(rs.getString("mobile"));
        c.setQualification(rs.getString("qualification"));
        c.setCollege(rs.getString("college"));
        c.setUniversity(rs.getString("university"));
        c.setPassingYear(rs.getInt("passing_year"));
        c.setPercentage(rs.getDouble("percentage"));
        c.setBacklogCount(rs.getInt("backlog_count"));
        c.setPrimaryTechnology(rs.getString("primary_technology"));
        c.setCurrentLocation(rs.getString("current_location"));
        c.setPreferredLocation(rs.getString("preferred_location"));
        c.setProfileStatus(rs.getString("profile_status"));
        c.setPlacementStatus(rs.getString("placement_status"));
        return c;
    }
}
