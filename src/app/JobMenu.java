package app;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

import exception.CompanyNotFoundException;
import exception.JobNotFoundException;
import model.Job;
import service.JobService;
import util.InputUtil;

/** Console menu for the Job module. Talks only to JobService. */
public class JobMenu {

    private final JobService service = new JobService();

    public void run() {
        boolean back = false;
        while (!back) {
            System.out.println();
            System.out.println("------ JOBS ------");
            System.out.println("1. Create Job");
            System.out.println("2. Update Job");
            System.out.println("3. View Open Jobs");
            System.out.println("4. Close Job");
            System.out.println("5. Search Job");
            System.out.println("6. View All Jobs");
            System.out.println("7. Back");
            int choice = InputUtil.readInt("Enter choice: ");

            try {
                switch (choice) {
                    case 1: create(); break;
                    case 2: update(); break;
                    case 3: printJobs(service.getOpenJobs()); break;
                    case 4: close(); break;
                    case 5: search(); break;
                    case 6: printJobs(service.getAllJobs()); break;
                    case 7: back = true; break;
                    default: System.out.println("Invalid choice. Enter 1-7.");
                }
            } catch (IllegalArgumentException | CompanyNotFoundException | JobNotFoundException e) {
                System.out.println("Error: " + e.getMessage());
            } catch (SQLException e) {
                System.out.println("Database error: " + e.getMessage());
            }
        }
    }

    private void create() throws SQLException, CompanyNotFoundException {
        Job j = new Job();
        j.setCompanyCode(InputUtil.readString("Company code (example COM-001): "));
        j.setJobTitle(InputUtil.readString("Job title: "));
        j.setEmploymentType(InputUtil.readString("Employment type " + JobService.EMPLOYMENT_TYPES + ": "));
        j.setLocation(InputUtil.readString("Location: "));
        j.setOpenings(InputUtil.readInt("Openings: "));
        j.setMinPackageLpa(InputUtil.readDouble("Minimum package (LPA): "));
        j.setMaxPackageLpa(InputUtil.readDouble("Maximum package (LPA): "));
        j.setMinPercentage(InputUtil.readDouble("Minimum percentage required: "));
        j.setMinPassingYear(InputUtil.readInt("Earliest passing year allowed: "));
        j.setMaxPassingYear(InputUtil.readInt("Latest passing year allowed: "));
        j.setMaxBacklogs(InputUtil.readInt("Maximum backlogs allowed: "));
        j.setQualificationRule(InputUtil.readString("Qualification rule, e.g. BE/BTech/MCA (optional): "));
        j.setApplicationDeadline(InputUtil.readDate("Application deadline (yyyy-MM-dd): "));
        System.out.println("Available skills: " + service.getAvailableSkills());
        j.setSkills(JobService.parseSkills(InputUtil.readString("Technologies / skills (comma separated): ")));

        Job saved = service.createJob(j);
        System.out.println("Job created: " + saved.getJobCode() + " (" + saved.getCompanyName() + ")");
    }

    private void update() throws SQLException, JobNotFoundException {
        String code = InputUtil.readString("Job code (example JOB-2026-001): ");
        Job j = service.getByCode(code);

        System.out.println("Press Enter to keep the current value.");
        j.setJobTitle(InputUtil.readStringKeep("Job title", j.getJobTitle()));
        j.setEmploymentType(InputUtil.readStringKeep("Employment type", j.getEmploymentType()));
        j.setLocation(InputUtil.readStringKeep("Location", j.getLocation()));
        j.setOpenings(InputUtil.readIntKeep("Openings", j.getOpenings()));
        j.setMinPackageLpa(InputUtil.readDoubleKeep("Minimum package (LPA)", j.getMinPackageLpa()));
        j.setMaxPackageLpa(InputUtil.readDoubleKeep("Maximum package (LPA)", j.getMaxPackageLpa()));
        j.setMinPercentage(InputUtil.readDoubleKeep("Minimum percentage", j.getMinPercentage()));
        j.setMinPassingYear(InputUtil.readIntKeep("Earliest passing year", j.getMinPassingYear()));
        j.setMaxPassingYear(InputUtil.readIntKeep("Latest passing year", j.getMaxPassingYear()));
        j.setMaxBacklogs(InputUtil.readIntKeep("Maximum backlogs", j.getMaxBacklogs()));
        j.setQualificationRule(InputUtil.readStringKeep("Qualification rule", j.getQualificationRule()));
        j.setApplicationDeadline(InputUtil.readDateKeep("Application deadline", j.getApplicationDeadline()));
        String skills = InputUtil.readStringKeep("Skills (comma separated)", String.join(", ", j.getSkills()));
        j.setSkills(JobService.parseSkills(skills));

        service.updateJob(j);
        System.out.println("Job updated: " + j.getJobCode());
    }

    private void search() throws SQLException {
        String keyword = InputUtil.readString("Search (title, code, company, location or skill): ");
        printJobs(service.searchJobs(keyword));
    }

    private void close() throws SQLException, JobNotFoundException {
        String code = InputUtil.readString("Job code to close: ");
        Job j = service.getByCode(code);
        String confirm = InputUtil.readString("Close " + j.getJobCode() + " - " + j.getJobTitle()
                + "? (yes/no): ");
        if (confirm.equalsIgnoreCase("yes")) {
            service.closeJob(j.getJobId());
            System.out.println("Job closed.");
        } else {
            System.out.println("Cancelled.");
        }
    }

    /** Two lines per job: basic details, then skills and eligibility rules. */
    private void printJobs(List<Job> list) {
        if (list.isEmpty()) {
            System.out.println("No jobs found.");
            return;
        }
        String line = "-".repeat(113);
        System.out.println(line);
        System.out.printf("%-13s %-24s %-18s %-11s %4s %-12s %-10s %-14s%n",
                "CODE", "TITLE", "COMPANY", "LOCATION", "OPEN", "PACKAGE LPA", "DEADLINE", "STATUS");
        System.out.println(line);
        for (Job j : list) {
            System.out.printf("%-13s %-24s %-18s %-11s %4d %-12s %-10s %-14s%n",
                    j.getJobCode(), cut(j.getJobTitle(), 24), cut(j.getCompanyName(), 18),
                    cut(j.getLocation(), 11), j.getOpenings(),
                    String.format("%.1f-%.1f", j.getMinPackageLpa(), j.getMaxPackageLpa()),
                    j.getApplicationDeadline(), statusText(j));
            System.out.printf("              Skills: %s | Min %%: %.1f | Passing: %d-%d | Max backlogs: %d%n",
                    String.join(", ", j.getSkills()), j.getMinPercentage(),
                    j.getMinPassingYear(), j.getMaxPassingYear(), j.getMaxBacklogs());
        }
        System.out.println(line);
        System.out.println(list.size() + " record(s).");
    }

    /** An OPEN job whose deadline has passed is flagged so it is easy to spot. */
    private String statusText(Job j) {
        boolean expired = "OPEN".equals(j.getStatus()) && j.getApplicationDeadline() != null
                && j.getApplicationDeadline().isBefore(LocalDate.now());
        return expired ? "OPEN (expired)" : j.getStatus();
    }

    private String cut(String s, int max) {
        if (s == null) {
            return "";
        }
        return s.length() <= max ? s : s.substring(0, max - 1) + "~";
    }
}
