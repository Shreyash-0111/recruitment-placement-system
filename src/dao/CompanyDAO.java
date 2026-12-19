package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import model.Company;
import util.DBConnection;

/** Database operations for the companies table. No business rules here. */
public class CompanyDAO {

    private static final String SELECT_COLUMNS =
            "SELECT company_id, company_code, company_name, industry, website, location, "
          + "company_type, hr_name, hr_email, hr_mobile, status FROM companies ";

    /** Inserts a company and returns the generated company_id. */
    public int insert(Company c) throws SQLException {
        String sql = "INSERT INTO companies (company_code, company_name, industry, website, location, "
                   + "company_type, hr_name, hr_email, hr_mobile, status) VALUES (?,?,?,?,?,?,?,?,?,?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, c.getCompanyCode());
            ps.setString(2, c.getCompanyName());
            ps.setString(3, c.getIndustry());
            ps.setString(4, c.getWebsite());
            ps.setString(5, c.getLocation());
            ps.setString(6, c.getCompanyType());
            ps.setString(7, c.getHrName());
            ps.setString(8, c.getHrEmail());
            ps.setString(9, c.getHrMobile());
            ps.setString(10, c.getStatus());
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        }
        return -1;
    }

    /** Updates the editable fields. Code and status are not changed here. */
    public boolean update(Company c) throws SQLException {
        String sql = "UPDATE companies SET company_name=?, industry=?, website=?, location=?, "
                   + "company_type=?, hr_name=?, hr_email=?, hr_mobile=? WHERE company_id=?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, c.getCompanyName());
            ps.setString(2, c.getIndustry());
            ps.setString(3, c.getWebsite());
            ps.setString(4, c.getLocation());
            ps.setString(5, c.getCompanyType());
            ps.setString(6, c.getHrName());
            ps.setString(7, c.getHrEmail());
            ps.setString(8, c.getHrMobile());
            ps.setInt(9, c.getCompanyId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean updateStatus(int companyId, String status) throws SQLException {
        String sql = "UPDATE companies SET status=? WHERE company_id=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setInt(2, companyId);
            return ps.executeUpdate() > 0;
        }
    }

    /** Returns the company, or null if not found. */
    public Company findById(int companyId) throws SQLException {
        String sql = SELECT_COLUMNS + "WHERE company_id=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, companyId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    /** Returns the company, or null if not found. */
    public Company findByCode(String code) throws SQLException {
        String sql = SELECT_COLUMNS + "WHERE company_code=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, code);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    public List<Company> findAll() throws SQLException {
        String sql = SELECT_COLUMNS + "ORDER BY company_id";
        List<Company> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    /** Searches name, code, industry and location. */
    public List<Company> search(String keyword) throws SQLException {
        String sql = SELECT_COLUMNS
                   + "WHERE company_name LIKE ? OR company_code LIKE ? OR industry LIKE ? "
                   + "OR location LIKE ? ORDER BY company_id";
        String pattern = "%" + keyword + "%";
        List<Company> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            for (int i = 1; i <= 4; i++) {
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

    /** Case-insensitive name check. excludeId lets an update ignore its own row (use 0 when adding). */
    public boolean existsByName(String name, int excludeId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM companies WHERE LOWER(company_name)=LOWER(?) AND company_id<>?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, name);
            ps.setInt(2, excludeId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    public int countOpenJobs(int companyId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM jobs WHERE company_id=? AND status='OPEN'";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, companyId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    /** Next number for the company code (COM-NNN). */
    public int getNextSequenceNumber() throws SQLException {
        String sql = "SELECT COALESCE(MAX(company_id), 0) + 1 FROM companies";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 1;
        }
    }

    private Company mapRow(ResultSet rs) throws SQLException {
        Company c = new Company();
        c.setCompanyId(rs.getInt("company_id"));
        c.setCompanyCode(rs.getString("company_code"));
        c.setCompanyName(rs.getString("company_name"));
        c.setIndustry(rs.getString("industry"));
        c.setWebsite(rs.getString("website"));
        c.setLocation(rs.getString("location"));
        c.setCompanyType(rs.getString("company_type"));
        c.setHrName(rs.getString("hr_name"));
        c.setHrEmail(rs.getString("hr_email"));
        c.setHrMobile(rs.getString("hr_mobile"));
        c.setStatus(rs.getString("status"));
        return c;
    }
}
