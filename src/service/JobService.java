package service;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.Year;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import dao.JobDAO;
import exception.CompanyNotFoundException;
import exception.JobNotFoundException;
import model.Company;
import model.Job;
import util.ActivityLogger;
import util.AppConstants;

/**
 * Business rules for jobs.
 * Validation problems throw IllegalArgumentException with a clear message.
 */
public class JobService {

    /** Employment types used in the sample data. Add more here if you need them. */
    public static final List<String> EMPLOYMENT_TYPES =
            Arrays.asList("FULL_TIME", "INTERNSHIP", "PART_TIME", "CONTRACT");

    private final JobDAO dao = new JobDAO();
    private final CompanyService companyService = new CompanyService();

    /** Creates an OPEN job. j.companyCode and j.skills must be filled in. */
    public Job createJob(Job j) throws SQLException, CompanyNotFoundException {
        Company company = companyService.getByCode(j.getCompanyCode());
        if (!"ACTIVE".equals(company.getStatus())) {
            throw new IllegalArgumentException("Company " + company.getCompanyCode()
                    + " is inactive. Activate it before posting jobs.");
        }

        normalize(j);
        validate(j);
        if (j.getApplicationDeadline().isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("Deadline cannot be in the past.");
        }
        List<Integer> skillIds = resolveSkills(j);

        j.setCompanyId(company.getCompanyId());
        j.setCompanyCode(company.getCompanyCode());
        j.setCompanyName(company.getCompanyName());
        j.setJobCode(String.format("JOB-%d-%03d", Year.now().getValue(), dao.getNextSequenceNumber()));
        j.setPostedDate(LocalDate.now());
        j.setStatus("OPEN");
        j.setCreatedBy(AppConstants.CURRENT_USER_ID);

        j.setJobId(dao.insert(j, skillIds));
        ActivityLogger.log("Job Created: " + j.getJobCode());
        return j;
    }

    /** Updates the job whose jobId is set in j. Company, code, posted date and status never change here. */
    public Job updateJob(Job j) throws SQLException, JobNotFoundException {
        Job existing = getById(j.getJobId());
        if (!"OPEN".equals(existing.getStatus())) {
            throw new IllegalArgumentException(existing.getJobCode() + " is " + existing.getStatus()
                    + ". Only OPEN jobs can be edited.");
        }

        normalize(j);
        validate(j);
        if (j.getApplicationDeadline().isBefore(existing.getPostedDate())) {
            throw new IllegalArgumentException("Deadline cannot be before the posted date ("
                    + existing.getPostedDate() + ").");
        }
        if (j.getApplicationDeadline().isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("Deadline cannot be in the past for an open job. "
                    + "Extend the deadline, or close the job.");
        }
        List<Integer> skillIds = resolveSkills(j);

        dao.update(j, skillIds);
        j.setJobCode(existing.getJobCode());
        ActivityLogger.log("Job Updated: " + existing.getJobCode());
        return j;
    }

    public Job getById(int jobId) throws SQLException, JobNotFoundException {
        Job j = dao.findById(jobId);
        if (j == null) {
            throw new JobNotFoundException("No job found with id " + jobId);
        }
        return j;
    }

    public Job getByCode(String code) throws SQLException, JobNotFoundException {
        Job j = (code == null) ? null : dao.findByCode(code.trim().toUpperCase());
        if (j == null) {
            throw new JobNotFoundException("No job found with code " + code);
        }
        return j;
    }

    public List<Job> getAllJobs() throws SQLException {
        return dao.findAll();
    }

    public List<Job> getOpenJobs() throws SQLException {
        return dao.findByStatus("OPEN");
    }

    public List<Job> searchJobs(String keyword) throws SQLException {
        if (keyword == null || keyword.trim().isEmpty()) {
            throw new IllegalArgumentException("Search keyword cannot be empty.");
        }
        return dao.search(keyword.trim());
    }

    public void closeJob(int jobId) throws SQLException, JobNotFoundException {
        Job j = getById(jobId);
        if (!"OPEN".equals(j.getStatus())) {
            throw new IllegalArgumentException(j.getJobCode() + " is already " + j.getStatus() + ".");
        }
        dao.updateStatus(jobId, "CLOSED");
        ActivityLogger.log("Job Closed: " + j.getJobCode());
    }

    public List<String> getAvailableSkills() throws SQLException {
        return new ArrayList<>(dao.findAllSkills().keySet());
    }

    /** Turns "java, SQL ,java" into [java, SQL] (trimmed, no duplicates, original order). */
    public static List<String> parseSkills(String csv) {
        List<String> result = new ArrayList<>();
        if (csv == null) {
            return result;
        }
        for (String part : csv.split(",")) {
            String name = part.trim();
            boolean duplicate = false;
            for (String existing : result) {
                if (existing.equalsIgnoreCase(name)) {
                    duplicate = true;
                }
            }
            if (!name.isEmpty() && !duplicate) {
                result.add(name);
            }
        }
        return result;
    }

    // ---------- private helpers ----------

    /** Checks every skill name exists, rewrites j.skills to the official spelling, returns the skill ids. */
    private List<Integer> resolveSkills(Job j) throws SQLException {
        Map<String, Integer> all = dao.findAllSkills();
        Map<String, String> lowerToOfficial = new LinkedHashMap<>();
        for (String name : all.keySet()) {
            lowerToOfficial.put(name.toLowerCase(), name);
        }

        List<String> official = new ArrayList<>();
        List<Integer> ids = new ArrayList<>();
        List<String> unknown = new ArrayList<>();
        for (String name : j.getSkills()) {
            String match = lowerToOfficial.get(name.toLowerCase());
            if (match == null) {
                unknown.add(name);
            } else {
                official.add(match);
                ids.add(all.get(match));
            }
        }
        if (!unknown.isEmpty()) {
            throw new IllegalArgumentException("Unknown skill(s): " + unknown
                    + ". Available skills: " + all.keySet());
        }
        j.setSkills(official);
        return ids;
    }

    private void normalize(Job j) {
        j.setJobTitle(clean(j.getJobTitle()));
        String type = clean(j.getEmploymentType());
        j.setEmploymentType(type == null ? null : type.toUpperCase().replace(' ', '_'));
        j.setLocation(clean(j.getLocation()));
        String rule = clean(j.getQualificationRule());
        j.setQualificationRule(rule == null || rule.isEmpty() ? null : rule);
    }

    private void validate(Job j) {
        if (j.getJobTitle() == null || j.getJobTitle().isEmpty()) {
            throw new IllegalArgumentException("Job title is required.");
        }
        if (j.getJobTitle().length() > 150) {
            throw new IllegalArgumentException("Job title is too long (max 150 characters).");
        }
        if (j.getEmploymentType() == null || !EMPLOYMENT_TYPES.contains(j.getEmploymentType())) {
            throw new IllegalArgumentException("Employment type must be one of " + EMPLOYMENT_TYPES + ".");
        }
        if (j.getLocation() == null || j.getLocation().isEmpty()) {
            throw new IllegalArgumentException("Location is required.");
        }
        if (j.getOpenings() <= 0) {
            throw new IllegalArgumentException("Openings must be greater than 0.");
        }
        if (j.getMinPackageLpa() < 0 || j.getMaxPackageLpa() < 0) {
            throw new IllegalArgumentException("Package cannot be negative.");
        }
        if (j.getMinPackageLpa() > j.getMaxPackageLpa()) {
            throw new IllegalArgumentException("Minimum package cannot be more than maximum package.");
        }
        if (j.getMinPercentage() < 0 || j.getMinPercentage() > 100) {
            throw new IllegalArgumentException("Minimum percentage must be between 0 and 100.");
        }
        int maxYear = Year.now().getValue() + 5;
        if (j.getMinPassingYear() < 1990 || j.getMaxPassingYear() > maxYear) {
            throw new IllegalArgumentException("Passing years must be between 1990 and " + maxYear + ".");
        }
        if (j.getMinPassingYear() > j.getMaxPassingYear()) {
            throw new IllegalArgumentException("Minimum passing year cannot be after maximum passing year.");
        }
        if (j.getMaxBacklogs() < 0) {
            throw new IllegalArgumentException("Maximum backlogs cannot be negative.");
        }
        if (j.getQualificationRule() != null && j.getQualificationRule().length() > 255) {
            throw new IllegalArgumentException("Qualification rule is too long (max 255 characters).");
        }
        if (j.getApplicationDeadline() == null) {
            throw new IllegalArgumentException("Application deadline is required.");
        }
        if (j.getSkills() == null || j.getSkills().isEmpty()) {
            throw new IllegalArgumentException("At least one skill (technology) is required.");
        }
    }

    private String clean(String s) {
        return s == null ? null : s.trim();
    }
}
