import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

public class ConsoleUI {
    private Controller delfin;
    private ResultTimeComparator resultTimeComparator;
    private MemberNameComparator memberNameComparator;

    public ConsoleUI(Controller controller) {
        this.delfin = controller;
        this.resultTimeComparator = new ResultTimeComparator();
        this.memberNameComparator = new MemberNameComparator();
    }

    boolean isRunning = true;
    PrivilegeLevel privilegeLevel;

    public void run() {
        IO.println("///Login///");
        while (isRunning) {
            Staff staff = menuLogin();
            if (staff == null) {
                continue;
            }
            boolean loggedIn = true;
            while (loggedIn && isRunning) {
                switch (staff.getPrivilegeLevel()) {
                    case Administrator -> {
                        privilegeLevel = PrivilegeLevel.Administrator;
                        displayMain();
                    }
                    case Cashier -> {
                        privilegeLevel = PrivilegeLevel.Cashier;
                        displayFinance();
                    }
                    case Trainer -> {
                        privilegeLevel = PrivilegeLevel.Trainer;
                        displayCompetition();
                    }
                    default -> IO.println("\tError");
                }
            }
        }
    }

    // Menu Methods //
    private Staff menuLogin() {
        String username = IO.readln("Input username: ").trim();
        Staff staff = delfin.findStaffByName(username);
        if (staff == null) {
            IO.println("\tNo staff-member with name " + username + " found.");
            return null;
        }

        String password = IO.readln("Input password: ");
        if (!staff.getPassword().equals(password)) {
            IO.println("\tIncorrect password.");
            return null;
        }

        IO.println("Login successful \n" + "Welcome " + staff.getName());
        return staff;
    }

    // Main Menu
    private void displayMain() {
        IO.println("\n///Delphin Admin System///");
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
    //region
    private void displayMember() {
        IO.println("\n///Members");
        IO.println("1. View members");
        IO.println("2. Add member");
        IO.println("3. Edit membership");
        IO.println("4. Remove member");
        IO.println("b. Back");
        IO.println("e. Exit");

        switch (input()) {
            case "1" -> viewMembers();
            case "2" -> addMember();
            case "3" -> editMembership();
            case "4" -> removeMember();
            case "b" -> {
                switch (privilegeLevel) {
                    case Administrator -> displayMain();
                    case Cashier       -> displayFinance();
                    case Trainer       -> displayCompetition();
                }
            }
            case "e" -> exit();
        }
    }

    private void viewMembers() {
        IO.println("\n//Member List//");
        List<Member> members = delfin.getMembers();
        members.sort(memberNameComparator);

        if (members.isEmpty()) {
            IO.println("\tNo current members");
            return;
        }

        for (Member member : members) {
            IO.println(member);
        }
    }

    private void addMember() {
        IO.println("\n//Add Member//");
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
            IO.println("\tInvalid date — Use format yyyy-mm-dd");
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
                }
            }
        } catch (IllegalArgumentException e) {
            IO.println("\tInvalid membership type.");
            return;
        }

        Member member = new Member(name, id, birth, membership);
        delfin.addMember(member);
        delfin.membershipFeeList.add(new MembershipFee(member, false, LocalDate.now().plusDays(14)));
        IO.println("Member added successfully");
    }

    private void editMembership() {
        IO.println("\n///Edit Member Membership///");

        int id;
        try {
            id = Integer.parseInt(IO.readln("Member ID: ").trim());
        } catch (NumberFormatException e) {
            IO.println("\tInvalid ID — must be a number.");
            return;
        }

        Member member = delfin.findMember(id);
        if (member == null) {
            IO.println("No member with ID " + id);
            return;
        }

        IO.println("Member: " + member.getName());
        IO.println("Current membership: " + member.getMembership());

        Membership membership = member.getMembership();
        try {
            String input = IO.readln("Membership (Passive - Exercise - Tournament): ");
            if (!input.isEmpty()) {
                for (Membership m : Membership.values()) {
                    if (m.name().equalsIgnoreCase(input)) {
                        membership = m;
                    }
                }
            }
        } catch (IllegalArgumentException e) {
            IO.println("\tInvalid membership type.");
            return;
        }

        delfin.setMembership(id, membership);
        IO.println("Membership updated to " + membership);
    }

    private void removeMember() {
        IO.println("\n///Remove Member///");
        int id;

        // ID
        try {
            id = Integer.parseInt(IO.readln("ID: "));
        } catch (NumberFormatException e) {
            IO.println("\tInvalid ID — must be a number.");
            return;
        }

        Member member = delfin.findMember(id);
        delfin.removeMember(member);
    } //endregion

    // Cashier Menus //
    //region
    private void displayFinance() {
        boolean inDisplayFinance = true;
        while (inDisplayFinance && isRunning) {
            IO.println("\n///Finance Menu///");
            IO.println("1. Accounts");
            IO.println("2. Overdue payments");
            IO.println("3. Reports");
            IO.println("4. Projections");
            IO.println("5. Payment");
            if (privilegeLevel == PrivilegeLevel.Administrator) {
                IO.println("b. Back");
            }
            IO.println("e. Exit");

            switch (input()) {
                case "1" -> viewAccounts();
                case "2" -> viewOverduePayments();
                case "3" -> viewReports();
                case "4" -> viewProjections();
                case "5" -> resolvePayment();
                case "b" -> {
                    if (privilegeLevel == PrivilegeLevel.Administrator) {
                        inDisplayFinance = false;
                    } else {
                        IO.println("\tInvalid command");
                    }
                }
                case "e" -> isRunning = false;
            }
        }
    }

    private void viewAccounts() {
        IO.println("\n///Accounts///");
        if (delfin.getMembershipFeeList().isEmpty()) {
            IO.println("\tList is empty");
        }
        for (MembershipFee fee : delfin.getMembershipFeeList()) {
            IO.println(fee);
        }
    }

    private void viewOverduePayments() {
        IO.println("\n///Overdue Payments///");
        if (delfin.getOverduePayments().isEmpty()) {
            IO.println("\tList is empty");
        }
        for (MembershipFee overduePayment : delfin.getOverduePayments()) {
            IO.println(overduePayment);
        }
    }

    private void viewReports() {
        IO.println("\n///Reports///");
        IO.println("Total dues paid: " + delfin.totalPaid() + " kr.");
        IO.println("Total dues owed: " + delfin.totalOwed() + " kr.");
    }

    private void viewProjections() {
        IO.println("\n///Projections///");
        IO.println("Total dues expected: " + delfin.totalExpected() + " kr.");
    }

    private void resolvePayment() {
        IO.println("\n///Mark Payment as Paid///");

        if (delfin.getMembershipFeeList().isEmpty()) {
            IO.println("\tNo fees on record");
            return;
        }
        for (MembershipFee fee : delfin.getMembershipFeeList()) {
            IO.println(fee);
        }

        int id;
        try {
            id = Integer.parseInt(IO.readln("Member ID: ").trim());
        } catch (NumberFormatException e) {
            IO.println("\tInvalid ID — must be a number.");
            return;
        }

        MembershipFee fee = delfin.findFeeByMemberId(id);
        if (fee == null) {
            IO.println("\tNo fee found for member " + id);
            return;
        }

        if (fee.isPaid()) {
            IO.println("\tFee for " + fee.getName() + " is already paid.");
            return;
        }

        delfin.setFeePaid(fee, true);
        IO.println("Payment for " + fee.getName() + " (" + fee.getRate() + " kr.) marked as paid.");
    } //endregion

    // Trainer Menus //
    //region
    private void displayCompetition() {
        boolean inDisplayCompetition = true;
        while (inDisplayCompetition && isRunning) {
            IO.println("\n/// Team Management ///");
            IO.println("1. Move Member to new Team");
            IO.println("2. View members");
            IO.println("3. View teams");
            IO.println("4. View team from list");
            IO.println("5. View results");
            IO.println("6. Register result");
            IO.println("7. Unregister result");
            IO.println("8. View tournaments");
            IO.println("9. Register tournament");
            IO.println("10. Unregister tournament");
            if (privilegeLevel == PrivilegeLevel.Administrator) {
                IO.println("b. Back");
            }
            IO.println("e. Exit");

            switch (input()) {
                case "1" -> moveMember();
                case "2" -> viewCompetitiveMembers();
                case "3" -> viewTeams(0);
                case "4" -> viewTeams(1);
                case "5" -> viewResults();
                case "6" -> addResult();
                case "7" -> removeResult();
                case "8" -> viewTournaments();
                case "9" -> createTournament();
                case "10" -> removeTournament();
                case "b" -> {
                    if (privilegeLevel == PrivilegeLevel.Administrator) {
                        inDisplayCompetition = false;
                    } else {
                        IO.println("\tInvalid command");
                    }
                }
                case "e" -> isRunning = false;
                default -> IO.println("\tInvalid command");
            }
        }
    }

    private void moveMember() {
        IO.println("\n/// Move Member ///");

        int memberID;
        try {
            memberID = Integer.parseInt(IO.readln("Input Member ID: "));
        } catch (NumberFormatException e) {
            IO.println("\tInvalid member ID — must be a number.");
            return;
        }

        for (Team team : delfin.getTeamList()) {
            IO.println("\t" + team);
        }

        int teamID;
        try {
            teamID = Integer.parseInt(IO.readln("Input ID of target team: "));
        } catch (NumberFormatException e) {
            IO.println("\tInvalid team ID — must be a number.");
            return;
        }

        try {
            Team destination = delfin.findTeam(teamID);
            delfin.moveTeamMember(memberID, destination);
            IO.println("Member " + delfin.findMember(memberID).getName() + " successfully moved to " + destination.getName() + ".");
        } catch (IllegalArgumentException e) {
            IO.println("\t" + e.getMessage());
        }
    }

    private void viewCompetitiveMembers() {
        IO.println("\n/// Members ///");

        boolean anyMembers = false;
        for (Team team : delfin.getTeamList()) {
            for (Member member : team.getMemberList()) {
                anyMembers = true;
                IO.println(member + "\tTeam: " + team.getName());
            }
        }

        if (!anyMembers) {
            IO.println("\tNo members are currently assigned to a team.");
        }
    }

    private void viewTeams(int choice) {
        IO.println("\n/// Teams ///");

        for (Team team : delfin.getTeamList()) {
            IO.println(team);
        }

        if (choice == 1) {
            Team team = delfin.findTeam(Integer.parseInt(IO.readln("Input Team ID: ").trim()));
            IO.println(team + ":");

            if (team.getMemberList().isEmpty()) {
                IO.println("\tNo current members");
                return;
            }

            for (Member member : team.getMemberList()) {
                IO.println(member);
            }
        }
    }

    private void viewResults() {
        IO.println("\n//Top 5 Results//");
        List<Result> results = delfin.getResultList();
        List<Result> topResults = results;

        if (results.isEmpty()) {
            IO.println("\tNo results on record");
            return;
        }

        topResults.sort(resultTimeComparator);

        for (int i = 0; i < 5; i++) {
            IO.println("Position " + (i + 1) + ". \t" + (i < results.size()
                    ? results.get(i)
                    : "--:--"));
        }

        IO.println("\n//Results//");
        for (Result result : results) {
            IO.println(result);
        }
    }

    private void addResult(){
        IO.println("//Add Result//");

        String eventName = IO.readln("Event name: ");
        int memberId = Integer.parseInt(IO.readln("Member id: "));
        Member member = delfin.findMember(memberId);
        double swimTime = Double.parseDouble(IO.readln("Swim time: "));
        String swimDiscipline = IO.readln("Swim discipline: ");

        SwimDiscipline discipline;
        try {
           discipline = SwimDiscipline.valueOf(swimDiscipline);
        } catch (IllegalArgumentException e){
            IO.println("Error: Invalid swim discipline");
            return;
        }

        String input = IO.readln("Is this a tournament? (y/n): ").trim().toLowerCase();
        boolean isTournament = input.equals("y") || input.equals("yes");

        LocalDate date;

        try {
            String dateInput = IO.readln("Date: ").trim();
            dateInput = dateInput.replaceAll("\\D+", "-");  // \d = digit, \D non-digit
            date = LocalDate.parse(dateInput);
        } catch (DateTimeParseException e) {
            IO.println("\tInvalid date — Use format yyyy-mm-dd");
            return;
        }

        Result result = new Result(eventName, member, swimTime, discipline, isTournament, date);
        delfin.addResult(result);
        IO.println("You successfully added:" + result);
    }

    private void removeResult(){
        IO.println("\n///Remove Result///");
        int memberId = Integer.parseInt(IO.readln("Member id: "));
        Member member = delfin.findMember(memberId);

        double swimTime = Double.parseDouble(IO.readln("Swim time: "));

        LocalDate date;
        try {
            String dateInput = IO.readln("Date: ").trim();
            dateInput = dateInput.replaceAll("\\D+", "-");  // \d = digit, \D non-digit
            date = LocalDate.parse(dateInput);
        } catch (DateTimeParseException e) {
            IO.println("\tInvalid date — Use format yyyy-mm-dd");
            return;
        }

        String swimDiscipline = IO.readln("Swim discipline: ");

        SwimDiscipline discipline;
        try {
            discipline = SwimDiscipline.valueOf(swimDiscipline);
        } catch (IllegalArgumentException e){
            IO.println("Error: Invalid swim discipline");
            return;
        }

        Result result = delfin.findResult(member, swimTime, date, discipline);
        delfin.removeResult(result);
        IO.println("You successfully removed:" + result);
    }

    private void viewTournaments() {
        List<Tournament> tournaments = delfin.getTournamentList();

        if (tournaments.isEmpty()) {
            IO.println("\tNo current tournament");
            return;
        }

        IO.println("\n//Tournament List//");
        for (Tournament tournament : tournaments) {
            IO.println(tournament);
        }
    }

    private void createTournament() {
        IO.println("\n//Register Tournament//");
        String name;
        LocalDate date;

        name = IO.readln("Tournament name: ");

        try {
            String input = IO.readln("Tournament date: ").trim();
            input = input.replaceAll("\\D+", "-");  // \d = digit, \D non-digit
            date = LocalDate.parse(input);
        } catch (DateTimeParseException e) {
            IO.println("\tInvalid date — Use format yyyy-mm-dd");
            return;
        }
       Tournament tournament = new Tournament(name, date);
        delfin.addTournament(tournament);
    }

    private void removeTournament(){
        IO.println("\n///Remove Tournament///");
        String name;

        // Name
        try {
            name = IO.readln("Name: ");
        } catch (NumberFormatException e) {
            IO.println("\tInvalid ID — must be a number.");
            return;
        }

        Tournament tournament = delfin.findTournament(name);
        delfin.removeTournament(tournament);
    } //endregion

    private String input() {
        return IO.readln("Input: ").toLowerCase().trim();
    }

    private void exit() {
        IO.println("Terminating Program");
        isRunning = false;
    }
}
