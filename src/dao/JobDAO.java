package dao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import model.Job;
import util.DBConnection;

/**
 * Database operations for jobs and job_skills.
 * insert() and update() use a TRANSACTION so a job is never saved without its skills.
 */
public class JobDAO {

    private static final String SELECT_BASE =
            "SELECT j.job_id, j.job_code, j.company_id, c.company_code, c.company_name, j.job_title, "
          + "j.employment_type, j.location, j.openings, j.min_package_lpa, j.max_package_lpa, "
          + "j.min_percentage, j.min_passing_year, j.max_passing_year, j.max_backlogs, "
          + "j.qualification_rule, j.posted_date, j.application_deadline, j.status, j.created_by, "
          + "(SELECT GROUP_CONCAT(s.skill_name ORDER BY s.skill_name SEPARATOR ',') "
          + "   FROM job_skills js JOIN skills s ON s.skill_id = js.skill_id "
          + "  WHERE js.job_id = j.job_id) AS skill_list "
          + "FROM jobs j JOIN companies c ON c.company_id = j.company_id ";

    /** Saves the job and its skills together. Returns the new job_id. */
    public int insert(Job j, List<Integer> skillIds) throws SQLException {
        String sql = "INSERT INTO jobs (job_code, company_id, job_title, employment_type, location, openings, "
                   + "min_package_lpa, max_package_lpa, min_percentage, min_passing_year, max_passing_year, "
                   + "max_backlogs, qualification_rule, posted_date, application_deadline, status, created_by) "
                   + "VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)";

        try (Connection con = DBConnection.getConnection()) {
            con.setAutoCommit(false);
            try {
                int jobId;
                try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setString(1, j.getJobCode());
                    ps.setInt(2, j.getCompanyId());
                    ps.setString(3, j.getJobTitle());
                    ps.setString(4, j.getEmploymentType());
                    ps.setString(5, j.getLocation());
                    ps.setInt(6, j.getOpenings());
                    ps.setDouble(7, j.getMinPackageLpa());
                    ps.setDouble(8, j.getMaxPackageLpa());
                    ps.setDouble(9, j.getMinPercentage());
                    ps.setInt(10, j.getMinPassingYear());
                    ps.setInt(11, j.getMaxPassingYear());
                    ps.setInt(12, j.getMaxBacklogs());
                    ps.setString(13, j.getQualificationRule());
                    ps.setDate(14, Date.valueOf(j.getPostedDate()));
                    ps.setDate(15, Date.valueOf(j.getApplicationDeadline()));
                    ps.setString(16, j.getStatus());
                    ps.setInt(17, j.getCreatedBy());
                    ps.executeUpdate();

                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        if (!keys.next()) {
                            throw new SQLException("Job was not saved: no key returned.");
                        }
                        jobId = keys.getInt(1);
                    }
                }
                insertSkills(con, jobId, skillIds);
                con.commit();
                return jobId;
            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        }
    }

    /** Updates the editable fields and replaces the job's skills, in one transaction. */
    public boolean update(Job j, List<Integer> skillIds) throws SQLException {
        String sql = "UPDATE jobs SET job_title=?, employment_type=?, location=?, openings=?, "
                   + "min_package_lpa=?, max_package_lpa=?, min_percentage=?, min_passing_year=?, "
                   + "max_passing_year=?, max_backlogs=?, qualification_rule=?, application_deadline=? "
                   + "WHERE job_id=?";

        try (Connection con = DBConnection.getConnection()) {
            con.setAutoCommit(false);
            try {
                boolean updated;
                try (PreparedStatement ps = con.prepareStatement(sql)) {
                    ps.setString(1, j.getJobTitle());
                    ps.setString(2, j.getEmploymentType());
                    ps.setString(3, j.getLocation());
                    ps.setInt(4, j.getOpenings());
                    ps.setDouble(5, j.getMinPackageLpa());
                    ps.setDouble(6, j.getMaxPackageLpa());
                    ps.setDouble(7, j.getMinPercentage());
                    ps.setInt(8, j.getMinPassingYear());
                    ps.setInt(9, j.getMaxPassingYear());
                    ps.setInt(10, j.getMaxBacklogs());
                    ps.setString(11, j.getQualificationRule());
                    ps.setDate(12, Date.valueOf(j.getApplicationDeadline()));
                    ps.setInt(13, j.getJobId());
                    updated = ps.executeUpdate() > 0;
                }
                try (PreparedStatement del = con.prepareStatement("DELETE FROM job_skills WHERE job_id=?")) {
                    del.setInt(1, j.getJobId());
                    del.executeUpdate();
                }
                insertSkills(con, j.getJobId(), skillIds);
                con.commit();
                return updated;
            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        }
    }

    public boolean updateStatus(int jobId, String status) throws SQLException {
        String sql = "UPDATE jobs SET status=? WHERE job_id=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setInt(2, jobId);
            return ps.executeUpdate() > 0;
        }
    }

    /** Returns the job, or null if not found. */
    public Job findById(int jobId) throws SQLException {
        return findOne(SELECT_BASE + "WHERE j.job_id=?", String.valueOf(jobId), true);
    }

    /** Returns the job, or null if not found. */
    public Job findByCode(String code) throws SQLException {
        return findOne(SELECT_BASE + "WHERE j.job_code=?", code, false);
    }

    public List<Job> findAll() throws SQLException {
        return findList(SELECT_BASE + "ORDER BY j.job_id", null);
    }

    public List<Job> findByStatus(String status) throws SQLException {
        return findList(SELECT_BASE + "WHERE j.status=? ORDER BY j.job_id", status);
    }

    /** Searches title, code, location, company name and skill name. */
    public List<Job> search(String keyword) throws SQLException {
        String sql = SELECT_BASE
                   + "WHERE j.job_title LIKE ? OR j.job_code LIKE ? OR j.location LIKE ? "
                   + "OR c.company_name LIKE ? OR EXISTS ("
                   + "  SELECT 1 FROM job_skills js2 JOIN skills s2 ON s2.skill_id = js2.skill_id "
                   + "   WHERE js2.job_id = j.job_id AND s2.skill_name LIKE ?) "
                   + "ORDER BY j.job_id";
        String pattern = "%" + keyword + "%";
        List<Job> list = new ArrayList<>();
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

    /** All active skills: name -> skill_id, in alphabetical order. */
    public Map<String, Integer> findAllSkills() throws SQLException {
        String sql = "SELECT skill_id, skill_name FROM skills WHERE is_active=1 ORDER BY skill_name";
        Map<String, Integer> map = new LinkedHashMap<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                map.put(rs.getString("skill_name"), rs.getInt("skill_id"));
            }
        }
        return map;
    }

    /** Next number for the job code (JOB-YYYY-NNN). */
    public int getNextSequenceNumber() throws SQLException {
        String sql = "SELECT COALESCE(MAX(job_id), 0) + 1 FROM jobs";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 1;
        }
    }

    // ---------- private helpers ----------

    private void insertSkills(Connection con, int jobId, List<Integer> skillIds) throws SQLException {
        String sql = "INSERT INTO job_skills (job_id, skill_id, minimum_level, mandatory_flag) VALUES (?,?,NULL,1)";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            for (int skillId : skillIds) {
                ps.setInt(1, jobId);
                ps.setInt(2, skillId);
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    private Job findOne(String sql, String value, boolean numeric) throws SQLException {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            if (numeric) {
                ps.setInt(1, Integer.parseInt(value));
            } else {
                ps.setString(1, value);
            }
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    private List<Job> findList(String sql, String param) throws SQLException {
        List<Job> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            if (param != null) {
                ps.setString(1, param);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    private Job mapRow(ResultSet rs) throws SQLException {
        Job j = new Job();
        j.setJobId(rs.getInt("job_id"));
        j.setJobCode(rs.getString("job_code"));
        j.setCompanyId(rs.getInt("company_id"));
        j.setCompanyCode(rs.getString("company_code"));
        j.setCompanyName(rs.getString("company_name"));
        j.setJobTitle(rs.getString("job_title"));
        j.setEmploymentType(rs.getString("employment_type"));
        j.setLocation(rs.getString("location"));
        j.setOpenings(rs.getInt("openings"));
        j.setMinPackageLpa(rs.getDouble("min_package_lpa"));
        j.setMaxPackageLpa(rs.getDouble("max_package_lpa"));
        j.setMinPercentage(rs.getDouble("min_percentage"));
        j.setMinPassingYear(rs.getInt("min_passing_year"));
        j.setMaxPassingYear(rs.getInt("max_passing_year"));
        j.setMaxBacklogs(rs.getInt("max_backlogs"));
        j.setQualificationRule(rs.getString("qualification_rule"));
        j.setPostedDate(toLocalDate(rs.getDate("posted_date")));
        j.setApplicationDeadline(toLocalDate(rs.getDate("application_deadline")));
        j.setStatus(rs.getString("status"));
        j.setCreatedBy(rs.getInt("created_by"));

        String skillList = rs.getString("skill_list");
        j.setSkills(skillList == null || skillList.isEmpty()
                ? new ArrayList<>() : new ArrayList<>(Arrays.asList(skillList.split(","))));
        return j;
    }

    private LocalDate toLocalDate(Date d) {
        return d == null ? null : d.toLocalDate();
    }
}
