package service;

import java.sql.SQLException;
import java.util.Arrays;
import java.util.List;
import java.util.regex.Pattern;

import dao.CompanyDAO;
import exception.CompanyNotFoundException;
import model.Company;
import util.ActivityLogger;

/**
 * Business rules for companies.
 * Validation problems throw IllegalArgumentException with a clear message.
 */
public class CompanyService {

    /** Company types used in the sample data. Add more here if you need them. */
    public static final List<String> COMPANY_TYPES =
            Arrays.asList("MNC", "MID_SIZE", "STARTUP", "CONSULTANCY");

    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    private static final Pattern MOBILE_PATTERN = Pattern.compile("^[6-9][0-9]{9}$");

    private final CompanyDAO dao = new CompanyDAO();

    public Company addCompany(Company c) throws SQLException {
        normalize(c);
        validate(c);

        if (dao.existsByName(c.getCompanyName(), 0)) {
            throw new IllegalArgumentException("Duplicate company: \"" + c.getCompanyName() + "\" already exists.");
        }

        c.setCompanyCode(String.format("COM-%03d", dao.getNextSequenceNumber()));
        c.setStatus("ACTIVE");
        c.setCompanyId(dao.insert(c));

        ActivityLogger.log("Company Created: " + c.getCompanyCode());
        return c;
    }

    /** Updates the company whose companyId is set in c. */
    public Company updateCompany(Company c) throws SQLException, CompanyNotFoundException {
        Company existing = getById(c.getCompanyId());
        normalize(c);
        validate(c);

        if (dao.existsByName(c.getCompanyName(), c.getCompanyId())) {
            throw new IllegalArgumentException("Duplicate company: \"" + c.getCompanyName() + "\" already exists.");
        }

        dao.update(c);
        c.setCompanyCode(existing.getCompanyCode());
        ActivityLogger.log("Company Updated: " + existing.getCompanyCode());
        return c;
    }

    public Company getById(int companyId) throws SQLException, CompanyNotFoundException {
        Company c = dao.findById(companyId);
        if (c == null) {
            throw new CompanyNotFoundException("No company found with id " + companyId);
        }
        return c;
    }

    public Company getByCode(String code) throws SQLException, CompanyNotFoundException {
        Company c = (code == null) ? null : dao.findByCode(code.trim().toUpperCase());
        if (c == null) {
            throw new CompanyNotFoundException("No company found with code " + code);
        }
        return c;
    }

    public List<Company> getAllCompanies() throws SQLException {
        return dao.findAll();
    }

    public List<Company> searchCompanies(String keyword) throws SQLException {
        if (keyword == null || keyword.trim().isEmpty()) {
            throw new IllegalArgumentException("Search keyword cannot be empty.");
        }
        return dao.search(keyword.trim());
    }

    /** A company with OPEN jobs cannot be deactivated. */
    public void deactivateCompany(int companyId) throws SQLException, CompanyNotFoundException {
        Company c = getById(companyId);
        if ("INACTIVE".equals(c.getStatus())) {
            throw new IllegalArgumentException(c.getCompanyCode() + " is already inactive.");
        }
        int openJobs = dao.countOpenJobs(companyId);
        if (openJobs > 0) {
            throw new IllegalArgumentException("Cannot deactivate " + c.getCompanyCode() + ": it has "
                    + openJobs + " open job(s). Close them first.");
        }
        dao.updateStatus(companyId, "INACTIVE");
        ActivityLogger.log("Company Deactivated: " + c.getCompanyCode());
    }

    public void activateCompany(int companyId) throws SQLException, CompanyNotFoundException {
        Company c = getById(companyId);
        if ("ACTIVE".equals(c.getStatus())) {
            throw new IllegalArgumentException(c.getCompanyCode() + " is already active.");
        }
        dao.updateStatus(companyId, "ACTIVE");
        ActivityLogger.log("Company Activated: " + c.getCompanyCode());
    }

    // ---------- private helpers ----------

    private void normalize(Company c) {
        c.setCompanyName(clean(c.getCompanyName()));
        c.setIndustry(blankToNull(c.getIndustry()));
        c.setWebsite(blankToNull(c.getWebsite()));
        c.setLocation(blankToNull(c.getLocation()));
        String type = blankToNull(c.getCompanyType());
        c.setCompanyType(type == null ? null : type.toUpperCase().replace(' ', '_'));
        c.setHrName(blankToNull(c.getHrName()));
        String email = blankToNull(c.getHrEmail());
        c.setHrEmail(email == null ? null : email.toLowerCase());
        c.setHrMobile(blankToNull(c.getHrMobile()));
    }

    private void validate(Company c) {
        if (c.getCompanyName() == null || c.getCompanyName().isEmpty()) {
            throw new IllegalArgumentException("Company name is required.");
        }
        if (c.getCompanyName().length() > 180) {
            throw new IllegalArgumentException("Company name is too long (max 180 characters).");
        }
        if (c.getCompanyType() != null && !COMPANY_TYPES.contains(c.getCompanyType())) {
            throw new IllegalArgumentException("Company type must be one of " + COMPANY_TYPES + ".");
        }
        if (c.getHrEmail() != null && !EMAIL_PATTERN.matcher(c.getHrEmail()).matches()) {
            throw new IllegalArgumentException("Invalid HR email address.");
        }
        if (c.getHrMobile() != null && !MOBILE_PATTERN.matcher(c.getHrMobile()).matches()) {
            throw new IllegalArgumentException("HR mobile must be 10 digits and start with 6, 7, 8 or 9.");
        }
        if (c.getWebsite() != null && !c.getWebsite().startsWith("http://") && !c.getWebsite().startsWith("https://")) {
            throw new IllegalArgumentException("Website must start with http:// or https://");
        }
    }

    private String clean(String s) {
        return s == null ? null : s.trim();
    }

    private String blankToNull(String s) {
        return (s == null || s.trim().isEmpty()) ? null : s.trim();
    }
}
