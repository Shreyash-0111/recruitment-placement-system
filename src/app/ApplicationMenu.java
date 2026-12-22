package app;

import java.sql.SQLException;
import java.util.List;

import exception.CandidateNotEligibleException;
import exception.CandidateNotFoundException;
import exception.DuplicateApplicationException;
import exception.JobNotFoundException;
import model.Application;
import model.Candidate;
import model.EligibilityResult;
import model.Job;
import service.ApplicationService;
import util.InputUtil;

/** Console menu for the Application module. Talks only to ApplicationService. */
public class ApplicationMenu {

    private final ApplicationService service = new ApplicationService();

    public void run() {
        boolean back = false;
        while (!back) {
            System.out.println();
            System.out.println("------ APPLICATIONS ------");
            System.out.println("1. Check Eligibility (nothing is saved)");
            System.out.println("2. Apply for Job");
            System.out.println("3. View All Applications");
            System.out.println("4. View Applications of a Candidate");
            System.out.println("5. View Applications for a Job");
            System.out.println("6. Back");
            int choice = InputUtil.readInt("Enter choice: ");

            try {
                switch (choice) {
                    case 1: checkEligibility(); break;
                    case 2: apply(); break;
                    case 3: printTable(service.getAllApplications()); break;
                    case 4: byCandidate(); break;
                    case 5: byJob(); break;
                    case 6: back = true; break;
                    default: System.out.println("Invalid choice. Enter 1-6.");
                }
            } catch (DuplicateApplicationException e) {
                System.out.println("Blocked (duplicate): " + e.getMessage());
            } catch (CandidateNotEligibleException e) {
                System.out.println("Application NOT created - " + e.getMessage());
            } catch (IllegalArgumentException | CandidateNotFoundException | JobNotFoundException e) {
                System.out.println("Error: " + e.getMessage());
            } catch (SQLException e) {
                System.out.println("Database error: " + e.getMessage());
            }
        }
    }

    private void checkEligibility() throws SQLException, CandidateNotFoundException, JobNotFoundException {
        String candidateCode = InputUtil.readString("Candidate code (example CAN-2026-0001): ");
        String jobCode = InputUtil.readString("Job code (example JOB-2026-001): ");

        EligibilityResult r = service.checkEligibility(candidateCode, jobCode);
        Candidate c = r.getCandidate();
        Job j = r.getJob();

        System.out.println();
        System.out.printf("Candidate : %s - %s (%.1f%%, passing %d, backlogs %d)%n", c.getCandidateCode(),
                c.getFullName(), c.getPercentage(), c.getPassingYear(), c.getBacklogCount());
        System.out.printf("Job       : %s - %s @ %s (min %.1f%%, passing %d-%d, max backlogs %d)%n",
                j.getJobCode(), j.getJobTitle(), j.getCompanyName(), j.getMinPercentage(),
                j.getMinPassingYear(), j.getMaxPassingYear(), j.getMaxBacklogs());
        System.out.println("Result    : " + r.getResultText());
        if (r.isEligible()) {
            System.out.println("Reason    : " + EligibilityResult.MEETS_ALL);
        } else {
            System.out.println("Reasons   :");
            for (String reason : r.getReasons()) {
                System.out.println("  - " + reason);
            }
        }
    }

    private void apply() throws SQLException, CandidateNotFoundException, JobNotFoundException,
            DuplicateApplicationException, CandidateNotEligibleException {
        String candidateCode = InputUtil.readString("Candidate code (example CAN-2026-0001): ");
        String jobCode = InputUtil.readString("Job code (example JOB-2026-001): ");

        Application a = service.applyForJob(candidateCode, jobCode);
        System.out.println("Application created: " + a.getApplicationCode());
        System.out.println("  " + a.getCandidateCode() + " - " + a.getCandidateName() + "  ->  "
                + a.getJobCode() + " - " + a.getJobTitle() + " @ " + a.getCompanyName());
        System.out.println("  Eligibility: " + a.getEligibilityStatus() + " | Status: " + a.getApplicationStatus());
    }

    private void byCandidate() throws SQLException, CandidateNotFoundException {
        String code = InputUtil.readString("Candidate code: ");
        printTable(service.getApplicationsByCandidate(code));
    }

    private void byJob() throws SQLException, JobNotFoundException {
        String code = InputUtil.readString("Job code: ");
        printTable(service.getApplicationsByJob(code));
    }

    private void printTable(List<Application> list) {
        if (list.isEmpty()) {
            System.out.println("No applications found.");
            return;
        }
        String line = "-".repeat(118);
        System.out.println(line);
        System.out.printf("%-13s %-13s %-16s %-12s %-16s %-10s %-12s %-19s%n",
                "APP CODE", "CANDIDATE", "NAME", "JOB", "COMPANY", "APPLIED", "ELIGIBILITY", "STATUS");
        System.out.println(line);
        for (Application a : list) {
            System.out.printf("%-13s %-13s %-16s %-12s %-16s %-10s %-12s %-19s%n",
                    a.getApplicationCode(), a.getCandidateCode(), cut(a.getCandidateName(), 16),
                    a.getJobCode(), cut(a.getCompanyName(), 16),
                    a.getAppliedAt() == null ? "" : a.getAppliedAt().toLocalDate().toString(),
                    a.getEligibilityStatus(), a.getApplicationStatus());
        }
        System.out.println(line);
        System.out.println(list.size() + " record(s).");
    }

    private String cut(String s, int max) {
        if (s == null) {
            return "";
        }
        return s.length() <= max ? s : s.substring(0, max - 1) + "~";
    }
}
