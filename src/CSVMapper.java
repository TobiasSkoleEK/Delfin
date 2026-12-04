import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

public class CSVMapper {

    private String delimiter = ",";

    // Members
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

    // Results
    public Result csvToResult(String line, List<Member> memberList) {
        String[] tokens = line.split(delimiter, -1);
        String event = tokens[0];
        Member member = findMember(tokens[1], memberList);
        double swimtime = Double.parseDouble(tokens[2]);

        SwimDisciplines discipline = switch(tokens[3]) {
            case "Backcrawl" -> SwimDisciplines.Backcrawl;
            case "Crawl" -> SwimDisciplines.Crawl;
            case "Breaststroke" -> SwimDisciplines.Breaststroke;
            case "Butterfly" -> SwimDisciplines.Butterfly;
            default -> throw new IllegalArgumentException(
                    "Unknown membership: " + tokens[3]);};

        boolean isTournament = Boolean.parseBoolean(tokens[4]);
        LocalDate date = LocalDate.parse(tokens[5]);

        return new Result(event, member, swimtime, discipline, isTournament, date);
    }

    public String resultToCsv(Result result) {
        return result.getEvent()
                + delimiter + result.getMember().getName()
                + delimiter + result.getSwimTimeInSeconds()
                + delimiter + result.getDiscipline()
                + delimiter + result.isTournament()
                + delimiter + result.getDate();
    }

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

    public Tournament csvToTournament(String line){
        String[] tokens = line.split(delimiter, -1);
        String tournamentName = tokens[0];
        LocalDate tournamentDate = LocalDate.parse(tokens[1]);
        return new Tournament(tournamentName, tournamentDate);
    }

    public String tournamentToCsv(Tournament tournament){
        return tournament.getName() + delimiter + tournament.getDate().toString();
    }

    private Member findMember(String name, List<Member> memberList) {
        for (Member member : memberList) {
            if (Objects.equals(member.getName(), name)) {
                return member;
            }
        }
        return null;
    }
}
