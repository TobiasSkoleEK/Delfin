import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Objects;

public class CSVMapper {

    private String delimiter = ",";

    // Member
    public Member csvToMember(String line) {
        String[] tokens = line.split(delimiter, -1);
        String name = tokens[0];
        int id = Integer.parseInt(tokens[1]);
        LocalDate birthdate = LocalDate.parse(tokens[2]);
        Membership membership = switch(tokens[3]) {
            case "Exercise" -> Membership.Exercise;
            case "Passive" -> Membership.Passive;
            case "Tournament" -> Membership.Tournament;
            default -> throw new IllegalArgumentException(
                    "Unknown membership: " + tokens[3]);
        };

        return new Member(name, id, birthdate, membership);
    }

    public String memberToCsv(Member member) {
        return member.getName()
                + delimiter + member.getID()
                + delimiter + member.getBirthDate()
                + delimiter + member.getMembership();
    }

    // MembershipFee
    public MembershipFee csvToMembershipFee(String line, List<Member> memberList) {
        String[] tokens = line.split(delimiter, -1);

        if (tokens.length < 3) {
            throw new IllegalArgumentException("Malformed membership fee row: " + line);
        }

        int memberId;
        try {
            memberId = Integer.parseInt(tokens[0].trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid member ID in fee row: " + line, e);
        }

        Member member = findMemberById(memberId, memberList);
        if (member == null) {
            throw new IllegalArgumentException(
                    "No member with ID " + memberId + " for fee row: " + line);
        }

        boolean isPaid = Boolean.parseBoolean(tokens[1].trim());
        LocalDate dueDate;
        try {
            dueDate = LocalDate.parse(tokens[2].trim());
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Invalid due date in fee row: " + line, e);
        }

        return new MembershipFee(member, isPaid, dueDate);
    }

    public String membershipFeeToCsv(MembershipFee membershipFee) {
        return membershipFee.getMember().getID() + delimiter + membershipFee.isPaid() + delimiter + membershipFee.getDueDate();
    }

    // Result
    public Result csvToResult(String line, List<Member> memberList) {
        String[] tokens = line.split(delimiter, -1);
        String event = tokens[0];
        Member member = findMember(tokens[1], memberList);
        double swimtime = Double.parseDouble(tokens[2]);

        SwimDiscipline discipline = switch(tokens[3]) {
            case "Backcrawl" -> SwimDiscipline.Backcrawl;
            case "Crawl" -> SwimDiscipline.Crawl;
            case "Breaststroke" -> SwimDiscipline.Breaststroke;
            case "Butterfly" -> SwimDiscipline.Butterfly;
            default -> throw new IllegalArgumentException(
                    "Unknown membership: " + tokens[3]);
        };

        boolean isTournament = Boolean.parseBoolean(tokens[4]);
        LocalDate date = LocalDate.parse(tokens[5]);

        return new Result(event, member, swimtime, discipline, isTournament, date);
    }

    public String resultToCsv(Result result) {
        return result.getEventName()
                + delimiter + result.getMember().getName()
                + delimiter + result.getSwimTimeInSeconds()
                + delimiter + result.getDiscipline()
                + delimiter + result.isTournament()
                + delimiter + result.getDate();
    }

    // Staff
    public Staff csvToStaff(String line) {
        String[] tokens = line.split(delimiter, -1);
        String name = tokens[0];
        int id = Integer.parseInt(tokens[1]);
        String password = tokens[2];
        PrivilegeLevel privilege = switch(tokens[3]) {
            case "Administrator" -> PrivilegeLevel.Administrator;
            case "Cashier"       -> PrivilegeLevel.Cashier;
            case "Trainer"       -> PrivilegeLevel.Trainer;
            default -> throw new IllegalArgumentException(
                    "Unknown privilege: " + tokens[3]);
        };

        return new Staff(name, id, password, privilege);
    }

    public String staffToCsv(Staff staff) {
        return staff.getName()
                + delimiter + staff.getID()
                + delimiter + staff.getPassword()
                + delimiter + staff.getPrivilegeLevel();
    }

    // Team
    public Team csvToTeam(String line, List<Member> memberList, List<Staff> staffList) {
        String[] tokens = line.split(delimiter, -1);
        int id = Integer.parseInt(tokens[0]);

        AgeGroup ageGroup = switch (tokens[1]) {
            case "Junior"     -> AgeGroup.Junior;
            case "Senior"     -> AgeGroup.Senior;
            case "Unassigned" -> AgeGroup.Unassigned;
            default -> throw new IllegalArgumentException(
                    "Unknown age group: " + tokens[1]);
        };

        SwimDiscipline discipline = switch (tokens[2]) {
            case "Butterfly"    -> SwimDiscipline.Butterfly;
            case "Crawl"        -> SwimDiscipline.Crawl;
            case "Backcrawl"    -> SwimDiscipline.Backcrawl;
            case "Breaststroke" -> SwimDiscipline.Breaststroke;
            case "Unassigned"   -> SwimDiscipline.Unassigned;
            default -> throw new IllegalArgumentException(
                    "Unknown discipline: " + tokens[2]);
        };

        Team team = new Team(ageGroup, discipline, id); // f.ex: Junior,Crawl,2,,

        //members.csv
        if (tokens.length > 3 && !tokens[3].isBlank()) {
            for (String memberID : tokens[3].split(";")) {
                Member member = findMemberById(Integer.parseInt(memberID.trim()), memberList);
                if (member != null) {
                    team.addMember(member);
                }
            }
        }
        //staff.csv
        if (tokens.length > 4 && !tokens[4].isBlank()) {
            for (String staffID : tokens[4].split(";")) {
                Staff staff = findStaffById(Integer.parseInt(staffID.trim()), staffList);
                if (staff != null) {
                    team.addStaff(staff);
                }
            }
        }
        return team;
    }

    public String teamToCsv(Team team) {
        String memberIDs = "";
        for (Member member : team.getMemberList()) {
            if (!memberIDs.isEmpty()) {     // to avoid an extra ";" at the beginning
                memberIDs += ";";
            }
            memberIDs += member.getID();
        }

        String staffIDs = "";
        for (Staff staff : team.getStaffList()) {
            if (!staffIDs.isEmpty()) {
                staffIDs += ";";
            }
            staffIDs += staff.getID();
        }

        return team.getId()
                + delimiter + team.ageGroup
                + delimiter + team.swimDiscipline
                + delimiter + memberIDs
                + delimiter + staffIDs;
    }

    // Tournament
    public Tournament csvToTournament(String line){
        String[] tokens = line.split(delimiter, -1);
        String tournamentName = tokens[0];
        LocalDate tournamentDate = LocalDate.parse(tokens[1]);
        return new Tournament(tournamentName, tournamentDate);
    }

    public String tournamentToCsv(Tournament tournament){
        return tournament.getName() + delimiter + tournament.getDate().toString();
    }

    // Finders
    private Member findMember(String name, List<Member> memberList) {
        for (Member member : memberList) {
            if (Objects.equals(member.getName(), name)) {
                return member;
            }
        }
        return null;
    }

    private Member findMemberById(int id, List<Member> memberList) {
        for (Member member : memberList) {
            if (member.getID() == id) return member;
        }
        return null;
    }

    private Staff findStaffById(int id, List<Staff> staffList) {
        for (Staff staff : staffList) {
            if (staff.getID() == id) return staff;
        }
        return null;
    }
}
