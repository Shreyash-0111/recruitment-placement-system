package app;

import java.sql.SQLException;
import java.util.List;

import exception.CompanyNotFoundException;
import model.Company;
import service.CompanyService;
import util.InputUtil;

/** Console menu for the Company module. Talks only to CompanyService. */
public class CompanyMenu {

    private final CompanyService service = new CompanyService();

    public void run() {
        boolean back = false;
        while (!back) {
            System.out.println();
            System.out.println("------ COMPANIES ------");
            System.out.println("1. Add Company");
            System.out.println("2. Update Company");
            System.out.println("3. Search Company");
            System.out.println("4. View All Companies");
            System.out.println("5. Deactivate Company");
            System.out.println("6. Activate Company");
            System.out.println("7. Back");
            int choice = InputUtil.readInt("Enter choice: ");

            try {
                switch (choice) {
                    case 1: add(); break;
                    case 2: update(); break;
                    case 3: search(); break;
                    case 4: printTable(service.getAllCompanies()); break;
                    case 5: deactivate(); break;
                    case 6: activate(); break;
                    case 7: back = true; break;
                    default: System.out.println("Invalid choice. Enter 1-7.");
                }
            } catch (IllegalArgumentException | CompanyNotFoundException e) {
                System.out.println("Error: " + e.getMessage());
            } catch (SQLException e) {
                System.out.println("Database error: " + e.getMessage());
            }
        }
    }

    private void add() throws SQLException {
        Company c = new Company();
        c.setCompanyName(InputUtil.readString("Company name: "));
        c.setIndustry(InputUtil.readString("Industry (optional): "));
        c.setWebsite(InputUtil.readString("Website, e.g. https://example.com (optional): "));
        c.setLocation(InputUtil.readString("Location (optional): "));
        c.setCompanyType(InputUtil.readString("Type " + CompanyService.COMPANY_TYPES + " (optional): "));
        c.setHrName(InputUtil.readString("HR name (optional): "));
        c.setHrEmail(InputUtil.readString("HR email (optional): "));
        c.setHrMobile(InputUtil.readString("HR mobile, 10 digits (optional): "));

        Company saved = service.addCompany(c);
        System.out.println("Company created: " + saved.getCompanyCode());
    }

    private void update() throws SQLException, CompanyNotFoundException {
        String code = InputUtil.readString("Company code (example COM-001): ");
        Company c = service.getByCode(code);

        System.out.println("Press Enter to keep the current value.");
        c.setCompanyName(InputUtil.readStringKeep("Company name", c.getCompanyName()));
        c.setIndustry(InputUtil.readStringKeep("Industry", c.getIndustry()));
        c.setWebsite(InputUtil.readStringKeep("Website", c.getWebsite()));
        c.setLocation(InputUtil.readStringKeep("Location", c.getLocation()));
        c.setCompanyType(InputUtil.readStringKeep("Type", c.getCompanyType()));
        c.setHrName(InputUtil.readStringKeep("HR name", c.getHrName()));
        c.setHrEmail(InputUtil.readStringKeep("HR email", c.getHrEmail()));
        c.setHrMobile(InputUtil.readStringKeep("HR mobile", c.getHrMobile()));

        service.updateCompany(c);
        System.out.println("Company updated: " + c.getCompanyCode());
    }

    private void search() throws SQLException {
        String keyword = InputUtil.readString("Search (name, code, industry or location): ");
        printTable(service.searchCompanies(keyword));
    }

    private void deactivate() throws SQLException, CompanyNotFoundException {
        String code = InputUtil.readString("Company code to deactivate: ");
        Company c = service.getByCode(code);
        String confirm = InputUtil.readString("Deactivate " + c.getCompanyCode() + " - "
                + c.getCompanyName() + "? (yes/no): ");
        if (confirm.equalsIgnoreCase("yes")) {
            service.deactivateCompany(c.getCompanyId());
            System.out.println("Company deactivated.");
        } else {
            System.out.println("Cancelled.");
        }
    }

    private void activate() throws SQLException, CompanyNotFoundException {
        String code = InputUtil.readString("Company code to activate: ");
        Company c = service.getByCode(code);
        service.activateCompany(c.getCompanyId());
        System.out.println("Company activated: " + c.getCompanyCode());
    }

    private void printTable(List<Company> list) {
        if (list.isEmpty()) {
            System.out.println("No companies found.");
            return;
        }
        String line = "-".repeat(118);
        System.out.println(line);
        System.out.printf("%-8s %-24s %-18s %-12s %-12s %-16s %-11s %-8s%n",
                "CODE", "NAME", "INDUSTRY", "LOCATION", "TYPE", "HR NAME", "HR MOBILE", "STATUS");
        System.out.println(line);
        for (Company c : list) {
            System.out.printf("%-8s %-24s %-18s %-12s %-12s %-16s %-11s %-8s%n",
                    c.getCompanyCode(), cut(c.getCompanyName(), 24), cut(c.getIndustry(), 18),
                    cut(c.getLocation(), 12), cut(c.getCompanyType(), 12), cut(c.getHrName(), 16),
                    cut(c.getHrMobile(), 11), c.getStatus());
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
