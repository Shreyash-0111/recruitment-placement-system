package app;

import util.InputUtil;

/** Main console menu. Modules are connected here stage by stage. */
public class RecruitmentApp {

    public static void main(String[] args) {
        CandidateMenu candidateMenu = new CandidateMenu();
        CompanyMenu companyMenu = new CompanyMenu();
        JobMenu jobMenu = new JobMenu();
        ApplicationMenu applicationMenu = new ApplicationMenu();
        boolean running = true;

        while (running) {
            System.out.println();
            System.out.println("==================================");
            System.out.println("RECRUITMENT & PLACEMENT SYSTEM");
            System.out.println("==================================");
            System.out.println("1. Candidates");
            System.out.println("2. Companies");
            System.out.println("3. Jobs");
            System.out.println("4. Applications");
            System.out.println("5. Interviews");
            System.out.println("6. Offers");
            System.out.println("7. Placements");
            System.out.println("8. Reports");
            System.out.println("9. Exit");
            int choice = InputUtil.readInt("Enter choice: ");

            switch (choice) {
                case 1:
                    candidateMenu.run();
                    break;
                case 2:
                    companyMenu.run();
                    break;
                case 3:
                    jobMenu.run();
                    break;
                case 4:
                    applicationMenu.run();
                    break;
                case 5: case 6: case 7: case 8:
                    System.out.println("This module will be added in a later stage.");
                    break;
                case 9:
                    System.out.println("Goodbye!");
                    running = false;
                    break;
                default:
                    System.out.println("Invalid choice. Enter 1-9.");
            }
        }
    }
}
