package app;

import java.sql.SQLException;
import java.util.List;

import exception.CandidateNotFoundException;
import model.Candidate;
import service.CandidateService;
import util.InputUtil;

/** Console menu for the Candidate module. Talks only to CandidateService. */
public class CandidateMenu {

    private final CandidateService service = new CandidateService();

    public void run() {
        boolean back = false;
        while (!back) {
            System.out.println();
            System.out.println("------ CANDIDATES ------");
            System.out.println("1. Add Candidate");
            System.out.println("2. Update Candidate");
            System.out.println("3. Search Candidate");
            System.out.println("4. View All Candidates");
            System.out.println("5. Deactivate Candidate");
            System.out.println("6. Back");
            int choice = InputUtil.readInt("Enter choice: ");

            try {
                switch (choice) {
                    case 1: add(); break;
                    case 2: update(); break;
                    case 3: search(); break;
                    case 4: printTable(service.getAllCandidates()); break;
                    case 5: deactivate(); break;
                    case 6: back = true; break;
                    default: System.out.println("Invalid choice. Enter 1-6.");
                }
            } catch (IllegalArgumentException | CandidateNotFoundException e) {
                System.out.println("Error: " + e.getMessage());
            } catch (SQLException e) {
                System.out.println("Database error: " + e.getMessage());
            }
        }
    }

    private void add() throws SQLException {
        Candidate c = new Candidate();
        c.setFullName(InputUtil.readString("Full name: "));
        c.setEmail(InputUtil.readString("Email: "));
        c.setMobile(InputUtil.readString("Mobile (10 digits): "));
        c.setQualification(InputUtil.readString("Qualification (BE/BTech/MCA...): "));
        c.setCollege(InputUtil.readString("College (optional): "));
        c.setUniversity(InputUtil.readString("University (optional): "));
        c.setPassingYear(InputUtil.readInt("Passing year: "));
        c.setPercentage(InputUtil.readDouble("Percentage (0-100): "));
        c.setBacklogCount(InputUtil.readInt("Backlog count: "));
        c.setPrimaryTechnology(InputUtil.readString("Primary technology: "));
        c.setCurrentLocation(InputUtil.readString("Current location (optional): "));
        c.setPreferredLocation(InputUtil.readString("Preferred location (optional): "));

        Candidate saved = service.addCandidate(c);
        System.out.println("Candidate created: " + saved.getCandidateCode());
    }

    private void update() throws SQLException, CandidateNotFoundException {
        String code = InputUtil.readString("Candidate code (example CAN-2026-0001): ");
        Candidate c = service.getByCode(code);

        System.out.println("Press Enter to keep the current value.");
        c.setFullName(InputUtil.readStringKeep("Full name", c.getFullName()));
        c.setEmail(InputUtil.readStringKeep("Email", c.getEmail()));
        c.setMobile(InputUtil.readStringKeep("Mobile", c.getMobile()));
        c.setQualification(InputUtil.readStringKeep("Qualification", c.getQualification()));
        c.setCollege(InputUtil.readStringKeep("College", c.getCollege()));
        c.setUniversity(InputUtil.readStringKeep("University", c.getUniversity()));
        c.setPassingYear(InputUtil.readIntKeep("Passing year", c.getPassingYear()));
        c.setPercentage(InputUtil.readDoubleKeep("Percentage", c.getPercentage()));
        c.setBacklogCount(InputUtil.readIntKeep("Backlog count", c.getBacklogCount()));
        c.setPrimaryTechnology(InputUtil.readStringKeep("Primary technology", c.getPrimaryTechnology()));
        c.setCurrentLocation(InputUtil.readStringKeep("Current location", c.getCurrentLocation()));
        c.setPreferredLocation(InputUtil.readStringKeep("Preferred location", c.getPreferredLocation()));

        service.updateCandidate(c);
        System.out.println("Candidate updated: " + c.getCandidateCode());
    }

    private void search() throws SQLException {
        String keyword = InputUtil.readString("Search (name, code, email, mobile or technology): ");
        printTable(service.searchCandidates(keyword));
    }

    private void deactivate() throws SQLException, CandidateNotFoundException {
        String code = InputUtil.readString("Candidate code to deactivate: ");
        Candidate c = service.getByCode(code);
        String confirm = InputUtil.readString("Deactivate " + c.getCandidateCode() + " - "
                + c.getFullName() + "? (yes/no): ");
        if (confirm.equalsIgnoreCase("yes")) {
            service.deactivateCandidate(c.getCandidateId());
            System.out.println("Candidate deactivated.");
        } else {
            System.out.println("Cancelled.");
        }
    }

    private void printTable(List<Candidate> list) {
        if (list.isEmpty()) {
            System.out.println("No candidates found.");
            return;
        }
        String line = "-".repeat(105);
        System.out.println(line);
        System.out.printf("%-14s %-20s %-32s %-11s %-14s %6s %4s %-9s%n",
                "CODE", "NAME", "EMAIL", "MOBILE", "TECHNOLOGY", "PCT", "BKLG", "STATUS");
        System.out.println(line);
        for (Candidate c : list) {
            System.out.printf("%-14s %-20s %-32s %-11s %-14s %6.2f %4d %-9s%n",
                    c.getCandidateCode(), cut(c.getFullName(), 20), cut(c.getEmail(), 32), c.getMobile(),
                    cut(c.getPrimaryTechnology(), 14), c.getPercentage(), c.getBacklogCount(),
                    c.getProfileStatus());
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
