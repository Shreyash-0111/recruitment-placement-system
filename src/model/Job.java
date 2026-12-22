package model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** One job opening. Technology is stored as a list of skill names (job_skills table). */
public class Job {

    private int jobId;
    private String jobCode;
    private int companyId;
    private String companyCode;      // read from companies (join) or typed in by the user
    private String companyName;      // read from companies (join)
    private String jobTitle;
    private String employmentType = "FULL_TIME";
    private String location;
    private int openings;
    private double minPackageLpa;
    private double maxPackageLpa;
    private double minPercentage;
    private int minPassingYear;
    private int maxPassingYear;
    private int maxBacklogs;
    private String qualificationRule;
    private LocalDate postedDate;
    private LocalDate applicationDeadline;
    private String status = "OPEN";
    private int createdBy;
    private List<String> skills = new ArrayList<>();

    public Job() { }

    public int getJobId() { return jobId; }
    public void setJobId(int jobId) { this.jobId = jobId; }

    public String getJobCode() { return jobCode; }
    public void setJobCode(String jobCode) { this.jobCode = jobCode; }

    public int getCompanyId() { return companyId; }
    public void setCompanyId(int companyId) { this.companyId = companyId; }

    public String getCompanyCode() { return companyCode; }
    public void setCompanyCode(String companyCode) { this.companyCode = companyCode; }

    public String getCompanyName() { return companyName; }
    public void setCompanyName(String companyName) { this.companyName = companyName; }

    public String getJobTitle() { return jobTitle; }
    public void setJobTitle(String jobTitle) { this.jobTitle = jobTitle; }

    public String getEmploymentType() { return employmentType; }
    public void setEmploymentType(String employmentType) { this.employmentType = employmentType; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    public int getOpenings() { return openings; }
    public void setOpenings(int openings) { this.openings = openings; }

    public double getMinPackageLpa() { return minPackageLpa; }
    public void setMinPackageLpa(double minPackageLpa) { this.minPackageLpa = minPackageLpa; }

    public double getMaxPackageLpa() { return maxPackageLpa; }
    public void setMaxPackageLpa(double maxPackageLpa) { this.maxPackageLpa = maxPackageLpa; }

    public double getMinPercentage() { return minPercentage; }
    public void setMinPercentage(double minPercentage) { this.minPercentage = minPercentage; }

    public int getMinPassingYear() { return minPassingYear; }
    public void setMinPassingYear(int minPassingYear) { this.minPassingYear = minPassingYear; }

    public int getMaxPassingYear() { return maxPassingYear; }
    public void setMaxPassingYear(int maxPassingYear) { this.maxPassingYear = maxPassingYear; }

    public int getMaxBacklogs() { return maxBacklogs; }
    public void setMaxBacklogs(int maxBacklogs) { this.maxBacklogs = maxBacklogs; }

    public String getQualificationRule() { return qualificationRule; }
    public void setQualificationRule(String qualificationRule) { this.qualificationRule = qualificationRule; }

    public LocalDate getPostedDate() { return postedDate; }
    public void setPostedDate(LocalDate postedDate) { this.postedDate = postedDate; }

    public LocalDate getApplicationDeadline() { return applicationDeadline; }
    public void setApplicationDeadline(LocalDate applicationDeadline) { this.applicationDeadline = applicationDeadline; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public int getCreatedBy() { return createdBy; }
    public void setCreatedBy(int createdBy) { this.createdBy = createdBy; }

    public List<String> getSkills() { return skills; }
    public void setSkills(List<String> skills) { this.skills = skills; }

    @Override
    public String toString() {
        return jobCode + " | " + jobTitle + " | " + companyName + " | " + location
                + " | deadline " + applicationDeadline + " | " + status;
    }
}
