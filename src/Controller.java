import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Controller {
    List<Member> memberList = new ArrayList<Member>();
    List<MembershipFee> membershipFeeList = new ArrayList<MembershipFee>();
    List<Staff> staffList = new ArrayList<Staff>();
    List<MembershipFee> duesList = new ArrayList<MembershipFee>();
    List<Team> teamList = new ArrayList<Team>();
    List<Result> resultList = new ArrayList<Result>();
    List<Tournament> tournamentList = new ArrayList<Tournament>();
    FileReader fileReader;

    public Controller(FileReader fileReader){
        this.fileReader = fileReader;
    }

    // --- Login ---
    public Staff findStaffByName(String name) {
        for (Staff staff : staffList) {
            if (staff.getName().equalsIgnoreCase(name)) {
                return staff;
            }
        }
        return null;
    }

    // --- Admin ---
    // Adders
    void addMember(Member member) {
        memberList.add(member);
        syncTeamMembership(member);
    }

    void addStaff(Staff staff) {
        staffList.add(staff);
    }

    void addResult (Result result) {
        resultList.add(result);
    }

    public void addTeams(Team... teams) {
        teamList.addAll(List.of(teams));
    }

    void addTournament(Tournament tournament) {
        tournamentList.add(tournament);
    }

    // Removers
    void removeMember(Member member) {
        if (member == null) {
            return;
        }
        for (Team team : teamList) {
            team.removeMember(member);
        }
        memberList.remove(member);
    }

    void removeStaff(Staff staff) {
        staffList.remove(staff);
    }

    void removeTournament(Tournament tournament){
        tournamentList.remove(tournament);
    }

    void removeResult(Result result){
        resultList.remove(result);
    }

    // Getters
    public List<Member> getMembers() {
        return memberList;
    }

    public String getName(Member member) {
        return member.getName();
    }

    public int getID(Member member) {
        return member.getID();
    }

    public LocalDate getBirthDate(Member member) {
        return member.getBirthDate();
    }

    public int getAge(Member member) {
        return member.getAge();
    }

    public Membership getMembership(Member member) {
        return member.getMembership();
    }

    // Setters
    public boolean setMembership(int id, Membership membership) {
        Member member = findMember(id);
        if (member == null) {
            return false;
        }
        member.setMembership(membership);
        syncTeamMembership(member);

        MembershipFee fee = findFeeByMemberId(id);
        if (fee != null) { fee.updateRate(); }

        return true;
    }

    // Finders
    public Member findMember(int ID) {
        for (Member member : memberList) {
            if (member.getID() == ID) {
                return member;
            }
        }
        throw new IllegalArgumentException("Member ID not found: " + ID);
    }

    public Tournament findTournament(String name){
        for (Tournament tournament : tournamentList){
            if (tournament.getName().equalsIgnoreCase(name.trim())){
                return tournament;
            }
        }
        throw new IllegalArgumentException("Tournament name not found: " + name);
    }

    public Result findResult(Member member, double time, LocalDate date, SwimDiscipline swimDiscipline){
        for (Result result : resultList){
            if ((result.getMember().getID() == member.getID()) && (Math.abs(result.getSwimTimeInSeconds() - time) < 0.001) && (result.getDate().equals(date)) && (result.getDiscipline() == swimDiscipline)){
                return result;
            }
        }
        throw new IllegalArgumentException("Result was not found");
    }

    // --- Cashier Commands ---

    // Adders
    //Clears dueList and recreates it based on member list, currently everything is paid and overdue is false
    public void createMemberDues() {
        duesList.clear();
        for (Member member : memberList) {
            duesList.add(new MembershipFee(member, false, LocalDate.now().plusDays(14)));
        }
    }

    // Getters
    //Returns the list of dues
    public List<MembershipFee> getDuesList() {
        return duesList;
    }

    //This functions creates a new list based on the duesList condition isOveDue, then returns only those
    //where it is true giving a list of those who are late.
    public List<MembershipFee> getOverduePayments() {
        return duesList.stream().filter(MembershipFee::isOverdue).toList();
    }

    //This functions creates a new list based on the duesList condition isPaid, then returns only those
    //where it is true giving a list of those who have not paid.
    public List<MembershipFee> getPaid() {
        return duesList.stream().filter(MembershipFee::isPaid).toList();
    }

    // Setters
    //Cashier can extend dueDates or shorten them for testing
    public void setFeeDueDate(MembershipFee member, int Days) {
        member.setDueDate(Days);
    }

    //Cashier can change a members.csv status to paid once paid.
    public void setFeePaid(MembershipFee member, boolean trueFalse) {
        member.setPaid(trueFalse);
    }

    // Functions
    //Function to show total amount of expected dues
    public int totalPaid() {
        int total = 0;
        for (MembershipFee fee : getPaid()) {
            total += fee.getRate();
        }
        return total;
    }

    //Function to show total amount unpaid dues
    public int totalOwed() {
        int total = 0;
        for (MembershipFee fee : getOverduePayments()) {
            total += fee.getRate();
        }
        return total;
    }

    //Function to show totalOwed + totalPaid
    public int totalExpected() {
        return totalPaid() + totalOwed();
    }

    // --- Trainer ---
    // Adders
    public void addTeamMember(Team team, Member member) {
        team.addMember(member);
    }

    // Getters
    public List<Team> getTeamList() {
        return teamList;

    }

    public List<Result> getResultList() {
        return resultList;
    }

    public List<Tournament> getTournamentList() {
        return tournamentList;
    }

    public Result getResult(int input){
        return resultList.get(input);
    }

    public List<Staff> getStaffList() {
        return staffList;
    }

    // Finders
    public MembershipFee findFeeByMemberId(int id) {
        for (MembershipFee fee : duesList) {
            if (fee.getMember().getID() == id) {
                return fee;
            }
        }
        return null;
    }

    public Team findTeam(int id) {
        for (Team team : teamList) {
            if (team.getId() == id) {
                return team;
            }
        }
        throw new IllegalArgumentException("Team not found: " + id);
    }

    private Team findUnassignedTeam() {
        for (Team team : teamList) {
            if (team.ageGroup == AgeGroup.Unassigned
                    && team.swimDiscipline == SwimDiscipline.Unassigned) {
                return team;
            }
        }
        return null;
    }

    public int findMemberId(String name) {
        for (Member member : memberList) {
            if (member.getName().equals(name)) {
                return member.getID();
            }
        }
        throw new IllegalArgumentException("Member not found: " + name);
    }

    // Functions
    public void moveTeamMember(int memberID, Team destinationTeam) {
        Member memberToMove = findMember(memberID);
        for (Team team : teamList){
            if (team.getMemberList().contains(memberToMove)){
                team.removeMember(memberToMove);
            }
        }
        destinationTeam.addMember(memberToMove);
    }

    public void syncTeamMembership(Member member) {
        if (member == null) {
            return;
        }

        if (member.getMembership() == Membership.Tournament) {
            if (!isOnAnyTeam(member)) {
                Team unassigned = findUnassignedTeam();
                if (unassigned != null) {
                    unassigned.addMember(member);
                }
            }
        } else {
            for (Team team : teamList) {
                team.removeMember(member);
            }
        }
    }

    private boolean isOnAnyTeam(Member member) {
        for (Team team : teamList) {
            if (team.getMemberList().contains(member)) {
                return true;
            }
        }
        return false;
    }

    //CSV
    public void loadDataFromCsv() {
        try {
            memberList = fileReader.loadMembers();
            membershipFeeList = fileReader.loadMembershipFees(memberList);
            resultList = fileReader.loadResults(memberList);
            staffList = fileReader.loadStaffs();
            tournamentList = fileReader.loadTournaments();
            teamList = fileReader.loadTeams(memberList, staffList);
        } catch(IOException e){
            IO.println("Whoops.... something went wrong");
        }
    }

    public void saveDataToCsv() {
        try {
            fileReader.saveMembers(memberList);
            fileReader.saveMembershipFees(membershipFeeList);
            fileReader.saveResults(resultList);
            fileReader.saveStaffs(staffList);
            fileReader.saveTournaments(tournamentList);
            fileReader.saveTeams(teamList);
        } catch (IOException | RuntimeException e) {
            IO.println("Failed to read data: " + e.getMessage());
        }
    }
}
