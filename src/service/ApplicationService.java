package service;

import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.time.LocalDate;
import java.time.Year;
import java.util.List;

import dao.ApplicationDAO;
import exception.CandidateNotEligibleException;
import exception.CandidateNotFoundException;
import exception.DuplicateApplicationException;
import exception.JobNotFoundException;
import model.Application;
import model.Candidate;
import model.EligibilityResult;
import model.Job;
import util.ActivityLogger;
import util.AppConstants;

/**
 * Business rules for job applications: the eligibility check and creating an application.
 * An application is saved ONLY when the candidate is eligible.
 */
public class ApplicationService {

    private final ApplicationDAO dao = new ApplicationDAO();
    private final CandidateService candidateService = new CandidateService();
    private final JobService jobService = new JobService();

    /** Runs the 7 checks and returns ELIGIBLE / NOT ELIGIBLE with reasons. Saves nothing. */
    public EligibilityResult checkEligibility(String candidateCode, String jobCode)
            throws SQLException, CandidateNotFoundException, JobNotFoundException {
        Candidate candidate = candidateService.getByCode(candidateCode);
        Job job = jobService.getByCode(jobCode);
        return evaluate(candidate, job);
    }

    /** Creates an application (status APPLIED) if the candidate is eligible. */
    public Application applyForJob(String candidateCode, String jobCode)
            throws SQLException, CandidateNotFoundException, JobNotFoundException,
                   DuplicateApplicationException, CandidateNotEligibleException {

        Candidate candidate = candidateService.getByCode(candidateCode);
        Job job = jobService.getByCode(jobCode);
        EligibilityResult result = evaluate(candidate, job);

        if (result.isAlreadyApplied()) {
            throw new DuplicateApplicationException(candidate.getCandidateCode()
                    + " has already applied for " + job.getJobCode() + ".");
        }
        if (!result.isEligible()) {
            throw new CandidateNotEligibleException(result.getReasonText());
        }

        Application a = new Application();
        a.setApplicationCode(String.format("APP-%d-%04d", Year.now().getValue(), dao.getNextSequenceNumber()));
        a.setCandidateId(candidate.getCandidateId());
        a.setCandidateCode(candidate.getCandidateCode());
        a.setCandidateName(candidate.getFullName());
        a.setJobId(job.getJobId());
        a.setJobCode(job.getJobCode());
        a.setJobTitle(job.getJobTitle());
        a.setCompanyName(job.getCompanyName());
        a.setEligibilityStatus("ELIGIBLE");
        a.setEligibilityReason(result.getReasonText());
        a.setApplicationStatus("APPLIED");
        a.setSource("Console");

        try {
            a.setApplicationId(dao.insert(a, AppConstants.CURRENT_USER_ID));
        } catch (SQLIntegrityConstraintViolationException e) {
            // Safety net: the UNIQUE(candidate_id, job_id) rule in the database caught a duplicate
            throw new DuplicateApplicationException(candidate.getCandidateCode()
                    + " has already applied for " + job.getJobCode() + ".");
        }

        ActivityLogger.log("Application Created: " + a.getApplicationCode()
                + " (" + a.getCandidateCode() + " -> " + a.getJobCode() + ")");
        return a;
    }

    public List<Application> getAllApplications() throws SQLException {
        return dao.findAll();
    }

    public List<Application> getApplicationsByCandidate(String candidateCode)
            throws SQLException, CandidateNotFoundException {
        Candidate candidate = candidateService.getByCode(candidateCode);
        return dao.findByCandidate(candidate.getCandidateId());
    }

    public List<Application> getApplicationsByJob(String jobCode) throws SQLException, JobNotFoundException {
        Job job = jobService.getByCode(jobCode);
        return dao.findByJob(job.getJobId());
    }

    // ---------- the 7 eligibility checks, in the order of the specification ----------

    private EligibilityResult evaluate(Candidate c, Job j) throws SQLException {
        EligibilityResult r = new EligibilityResult(c, j);

        // 1. Candidate is active
        if (!"ACTIVE".equals(c.getProfileStatus())) {
            r.addReason("Candidate is " + c.getProfileStatus() + " (must be ACTIVE)");
        }
        // 2. Job is open
        if (!"OPEN".equals(j.getStatus())) {
            r.addReason("Job is " + j.getStatus() + " (must be OPEN)");
        }
        // 3. Application deadline is valid (today is still allowed)
        if (j.getApplicationDeadline() == null || j.getApplicationDeadline().isBefore(LocalDate.now())) {
            r.addReason("Application deadline " + j.getApplicationDeadline() + " has passed");
        }
        // 4. Candidate has not already applied
        if (dao.exists(c.getCandidateId(), j.getJobId())) {
            r.addReason("Candidate has already applied for this job");
            r.setAlreadyApplied(true);
        }
        // 5. Percentage criteria
        if (c.getPercentage() < j.getMinPercentage()) {
            r.addReason(String.format("Percentage %.1f is below the required minimum %.1f",
                    c.getPercentage(), j.getMinPercentage()));
        }
        // 6. Passing year criteria
        if (c.getPassingYear() < j.getMinPassingYear() || c.getPassingYear() > j.getMaxPassingYear()) {
            r.addReason("Passing year " + c.getPassingYear() + " is outside the allowed range "
                    + j.getMinPassingYear() + "-" + j.getMaxPassingYear());
        }
        // 7. Backlog criteria
        if (c.getBacklogCount() > j.getMaxBacklogs()) {
            r.addReason("Backlogs " + c.getBacklogCount() + " exceed the maximum allowed " + j.getMaxBacklogs());
        }
        return r;
    }
}
