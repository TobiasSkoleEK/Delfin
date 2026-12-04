import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

public class ConsoleUI {
    private Controller delfin;

    public ConsoleUI(Controller controller) {
        this.delfin = controller;
    }
    // Note: Menu methods in bottom
    // Program Start //

    boolean isRunning = true;

    public void run() {
        while (isRunning) {
            Staff staff = menuLogin();
            if (staff == null) {
                continue;
            }
            boolean loggedIn = true;
            while (loggedIn && isRunning) {
                switch (staff.getPrivilegeLevel()) {
                    case Administrator -> displayMain();
                    case Cashier -> displayFinance();
                    case Trainer -> displayCompetition();
                    default -> IO.println("Error");
                }
            }
        }
    }

    // Menu Methods //

    private Staff menuLogin() {
        IO.println("///Login///");
        String username = IO.readln("Input username: ").trim();
        Staff staff = delfin.findStaffByName(username);
        if (staff == null) {
            IO.println("No staff-member with name " + username + " found.\n");
            return null;
        }

        String password = IO.readln("Input password: ");
        if (!staff.getPassword().equals(password)) {
            IO.println("Incorrect password.\n");
            return null;
        }

        IO.println("Login successful \n" + "Welcome " + staff.getName() + "\n");
        return staff;
    }

    // Main Menu

    private void displayMain() {
        IO.println("///Delphin Admin System///");
        IO.println("1. Members");
        IO.println("2. Finance ");
        IO.println("3. Competition Management");
        IO.println("e. Exit");

        switch (input()) {
            case "1" -> displayMember();
            case "2" -> displayFinance();
            case "3" -> displayCompetition();
            case "e" -> exit();
        }

    }

    // Admin Menus //

    private void displayMember() {
        IO.println("///Members");
        IO.println("1. View members");
        IO.println("2. Add member");
        IO.println("3. Edit member");
        IO.println("4. Remove member");
        IO.println("b. Back");
        IO.println("e. Exit");

        switch (input()) {
            case "1" -> viewMembers();
            case "2" -> addMember();
            case "3" -> editMember();
            case "4" -> removeMember();
            case "e" -> exit();
        }
    }

    private void viewMembers() {
        List<Member> members = delfin.getMembers();

        if (members.isEmpty()) {
            IO.println("No current members");
            return;
        }

        IO.println("//Member List//");
        for (Member member : members) {
            IO.println(member);
        }
    }

    private void addMember() {
        String name;
        int id = delfin.getMembers().size() + 1;
        LocalDate birth;
        Membership membership = Membership.Passive;

        // Name
        name = IO.readln("Name: ");

        // Birthdate
        try {
            String input = IO.readln("Birthdate: ").trim();
            input = input.replaceAll("\\D+", "-");  // \d = digit, \D non-digit
            birth = LocalDate.parse(input);
        } catch (DateTimeParseException e) {
            IO.println("Invalid date — Use format yyyy-mm-dd");
            return;
        }

        // Membership
        try {
            String input = IO.readln("Membership (Passive - Exercise - Tournament): ");
            if (!input.isEmpty()) {
                for (Membership m : Membership.values()) {
                    if (m.name().equalsIgnoreCase(input)) {
                        membership = m;
                    }
                    ;
                }
            }
        } catch (IllegalArgumentException e) {
            IO.println("Invalid membership type.");
            return;
        }

        Member member = new Member(name, id, birth, membership);
        delfin.addMember(member);
    }

    private void editMember() {
        IO.println("///Edit Member Membership///");

        int id;
        try {
            id = Integer.parseInt(IO.readln("Member ID: "));
        } catch (NumberFormatException e) {
            IO.println("Invalid ID — must be a number.");
            return;
        }

        Member member = delfin.findMember(id);
        if (member == null) {
            IO.println("No member with ID " + id);
            return;
        }

        IO.println("Member: " + member.getName());
        IO.println("Current membership: " + member.getMembership());

        Membership membership;
        try {
            membership = Membership.valueOf(IO.readln("New membership (Passive - Exercise - Tournament): "));
        } catch (IllegalArgumentException e) {
            IO.println("Invalid membership type.");
            return;
        }

        delfin.setMembership(id, membership);
        IO.println("Membership updated to " + membership);
    }

    private void removeMember() {
        IO.println("///Remove Member///");
        int id;

        // ID
        try {
            id = Integer.parseInt(IO.readln("ID: "));
        } catch (NumberFormatException e) {
            IO.println("Invalid ID — must be a number.");
            return;
        }

        Member member = delfin.findMember(id);
        delfin.removeMember(member);
    }

    // Cashier Menus //

    private void displayFinance() {
        boolean inDisplayFinance = true;
        while (inDisplayFinance && isRunning) {
            IO.println("///Finance Menu///");
            IO.println("1. Accounts");
            IO.println("2. Restance List");
            IO.println("3. Reports");
            IO.println("4. Projections");
            IO.println("b. Back");
            IO.println("e. Exit");

            switch (input()) {
                case "1" -> displayAccount();
                case "2" -> displayOverduePayments();
                case "3" -> displayReports();
                case "4" -> displayProjections();
                case "b" -> inDisplayFinance = false;
                case "e" -> isRunning = false;
            }
        }
    }

    private void displayAccount() {
        IO.println("///Accounts///");
        if (delfin.getDuesList().isEmpty()) {
            IO.println("List is empty");
        }
        for (MemberShipFee fee : delfin.getDuesList()) {
            IO.println(fee);
        }
    }

    private void displayOverduePayments() {
        IO.println("///Overdue Payments///");
        if (delfin.getOverduePayments().isEmpty()) {
            IO.println("List is empty");
        }
        for (MemberShipFee overduePayment : delfin.getOverduePayments()) {
            IO.println(overduePayment);
        }
    }

    private void displayReports() {
        IO.println("///Reports///");
        IO.println("Total dues paid: " + delfin.totalPaid() + " kr.");
        IO.println("Total dues owed: " + delfin.totalOwed() + " kr.");
    }

    private void displayProjections() {
        IO.println("///Projections///");
        IO.println("Total dues expected: " + delfin.totalExpected() + " kr.");
    }

    // Trainer Menus //

    private void displayCompetition() {
        IO.println("///Competition///");
        IO.println("1. Competitive Teams");
        IO.println("2. View Training Results");
        IO.println("3. View tournaments");
        IO.println("4. Create Tournament");
        IO.println("e. Exit");
        String input = IO.readln("Input: ");
        switch (input) {
            case "1" -> displayCompetitiveTeams();
            case "2" -> displayTrainingResults();
            case "3" -> viewTournaments();
            case "4" -> createTournament();
            case "5" -> removeTournament();
            case "e" -> exit();
            default -> {
                IO.println("Invalid Command");
                displayCompetition();
            }
        }
    }

    private void displayCompetitiveTeams() {
        IO.println("/// Team Management ///");
        IO.println("1. Move Member to a Team");
        IO.println("2. View members");
        IO.println("3. View teams");
        IO.println("4. View training results");
        IO.println("0. Go back");
        // Du behøver ikke at bruge IF sætninger her, da det er en menu, istedet for IF kan vi lave en nu menu.
        String input = IO.readln("Input: ");    // denne line læser et input og opretter en variable der hedder input
        // Her læser switch metoden vores input,
        int memberID = 0;
        switch (input) {                        // Det her svarer til if(input().equals("1")) men det er meget nemmere ikke?
            case "1" -> moveMember();
            case "2" -> viewMembers();
            case "3" -> viewTeams();
            case "4" -> viewResults();
            case "0" -> displayCompetition(); // Back
            default -> {
                IO.println("Invalid command");
                displayCompetitiveTeams();
            }


        }
    }

    private void displayTrainingResults() {
        IO.println("/// View training results///");
        IO.println("1. View all training results");
        IO.println("2. View Top 5 results");
        IO.println("0.Go back");
        String input = IO.readln("input: ");
        int teamID = 0;
        switch (input) {
            case "1" -> viewResults();
            case "2" -> viewTopResults();
            case "0" -> displayCompetition(); // Back
        }

    }

    private void viewResults() {
        List<Result> results = delfin.getResultList();

        if (results.isEmpty()) {
            IO.println("No results on record");
            displayCompetition();
        }

        IO.println("//Member List//");
        for (Result result : results) {
            IO.println(result);
        }
    }

    private void viewTopResults() {
        List<Result> results = delfin.getResultList();
        results.sort(delfin.resultTimeComparator);

        if (results.isEmpty()) {
            IO.println("No results on record");
            displayCompetition();
        } else {
            try {
                for (int i = 0; i < 5; i++) {
                    IO.println("Position " + (i + 1) + ". " + results.get(i));
                }
            } catch (Exception e) {
                IO.println("There is less than 5 training results");
            }
        }
//            IO.println("//Top Club Results//");
//            IO.println("Position 1. " + delfin.getResultTimeComparator());
//            IO.println("Position 2. " + delfin.getResultTimeComparator());
//            IO.println("Position 3. " + delfin.getResultTimeComparator());
//            IO.println("Position 4. " + delfin.getResult(3));
//            IO.println("Position 5. " + delfin.getResult(4));
//            displayTrainingResults();
    }


    private void viewTournaments() {
        List<Tournament> tournaments = delfin.getTournamentList();

        if (tournaments.isEmpty()) {
            IO.println("No current tournament");
            return;
        }

        IO.println("//Tournament List//");
        for (Tournament tournament : tournaments) {
            IO.println(tournament);
        }
    }


    private void moveMember() {

        int memberID = Integer.parseInt(IO.readln("Input Member ID : "));
        int teamID = Integer.parseInt(IO.readln("Input ID of team member will be moved to : "));
        delfin.moveTeamMember(memberID, delfin.findTeam(teamID));
    }

    private void viewTeams() { // This method finds teams then allows to view members on a team chosen.
        // This method requires a IO print to display the names of each team.

        IO.println("/// Teams ///");

        for (Team team : delfin.getTeamList())
            IO.println(team);

        String input = IO.readln(" View Team? y/n").trim().toLowerCase();
        switch (input) {
            default -> viewTeams();
            case "y" -> {
                int input2 = Integer.parseInt(IO.readln("Input Team ID: ").trim());
                IO.println("Team " + input2);
                for (Member member : delfin.findTeam(input2).memberList) {
                    IO.println(member);
                }
                viewTeams();
            }
            case "n" -> displayCompetitiveTeams();

        }
    }


    private void createTournament() {
        String name;
        LocalDate date;

        name = IO.readln("Tournament name: ");

        // Birthdate
        try {
            String input = IO.readln("Tournament date: ").trim();
            input = input.replaceAll("\\D+", "-");  // \d = digit, \D non-digit
            date = LocalDate.parse(input);
        } catch (DateTimeParseException e) {
            IO.println("Invalid date — Use format yyyy-mm-dd");
            return;
        }
       Tournament tournament = new Tournament(name, date);
        delfin.addTournament(tournament);
    }

    private void removeTournament(){
            IO.println("///Remove Tournament///");
            String name;

            // Name
            try {
                 name = IO.readln("Name: ");
            } catch (NumberFormatException e) {
                IO.println("Invalid ID — must be a number.");
                return;
            }

            Tournament tournament = delfin.findTournament(name);
            delfin.removeTournament(tournament);
        }



    private String input() {
        return IO.readln("Input: ").toLowerCase().trim();
    }

    private void exit() {
        IO.println("Terminating Program");
        isRunning = false;
    }
}
