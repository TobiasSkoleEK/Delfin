import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class FileReader {
    private final CSVMapper mapper;
    private final Path memberPath;
    private final Path membershipFeePath;
    private final Path resultPath;
    private final Path staffPath;
    private final Path teamPath;
    private final Path tournamentPath;

    public FileReader(Path dataDir, CSVMapper mapper) {
        this.memberPath = dataDir.resolve("members.csv");
        this.membershipFeePath = dataDir.resolve("membershipFees.csv");
        this.resultPath = dataDir.resolve("results.csv");
        this.staffPath = dataDir.resolve("staff.csv");
        this.tournamentPath = dataDir.resolve("tournaments.csv");
        this.teamPath = dataDir.resolve("teams.csv");
        this.mapper = mapper;
    }

    // Members
    public void saveMembers(List<Member> memberList) throws IOException {
        try (BufferedWriter bufferedWriter = Files.newBufferedWriter(memberPath)) {
            for (Member member : memberList) {
                String line = mapper.memberToCsv(member);
                bufferedWriter.write(line);
                bufferedWriter.newLine();
            }
        }
    }

    public List<Member> loadMembers() throws IOException {
        List<Member> members = new ArrayList<>();
        if (!Files.exists(memberPath)) {
            return members;
        }
        try (BufferedReader bufferedReader = Files.newBufferedReader(memberPath)) {
            String line;
            while ((line = bufferedReader.readLine()) != null) {
                members.add(mapper.csvToMember(line));
            }
            return members;
        }
    }

    // MembershipFees
    public void saveMembershipFees(List<MembershipFee> membershipFeeList) throws IOException {
        try (BufferedWriter bufferedWriter = Files.newBufferedWriter(membershipFeePath)) {
            for (MembershipFee membershipFee : membershipFeeList) {
                String line = mapper.membershipFeeToCsv(membershipFee);
                bufferedWriter.write(line);
                bufferedWriter.newLine();
            }
        }
    }

    public List<MembershipFee> loadMembershipFees(List<Member> memberList) throws IOException {
        List<MembershipFee> membershipFees = new ArrayList<>();
        if (!Files.exists(membershipFeePath)) {
            return membershipFees;
        }
        try (BufferedReader bufferedReader = Files.newBufferedReader(membershipFeePath)) {
            String line;
            while ((line = bufferedReader.readLine()) != null) {
                membershipFees.add(mapper.csvToMembershipFee(line, memberList));
            }
            return membershipFees;
        }
    }

    // Results
    public void saveResults(List<Result> resultList) throws IOException {
        try (BufferedWriter bufferedWriter = Files.newBufferedWriter(resultPath)) {
            for (Result result : resultList) {
                String line = mapper.resultToCsv(result);
                bufferedWriter.write(line);
                bufferedWriter.newLine();
            }
        }
    }

    public List<Result> loadResults(List<Member> memberList) throws IOException {
        List<Result> results = new ArrayList<>();
        if (!Files.exists(resultPath)) {
            return results;
        }
        try (BufferedReader bufferedReader = Files.newBufferedReader(resultPath)) {
            String line;
            while ((line = bufferedReader.readLine()) != null) {
                results.add(mapper.csvToResult(line, memberList));
            }
            return results;
        }
    }

    // Staff
    public void saveStaffs(List<Staff> staffList) throws IOException {
        try (BufferedWriter bufferedWriter = Files.newBufferedWriter(staffPath)) {
            for (Staff staff : staffList) {
                String line = mapper.staffToCsv(staff);
                bufferedWriter.write(line);
                bufferedWriter.newLine();
            }
        }
    }

    public List<Staff> loadStaffs() throws IOException {
        List<Staff> staffs = new ArrayList<>();
        if (!Files.exists(staffPath)) {
            return staffs;
        }
        try (BufferedReader bufferedReader = Files.newBufferedReader(staffPath)) {
            String line;
            while ((line = bufferedReader.readLine()) != null) {
                staffs.add(mapper.csvToStaff(line));
            }
            return staffs;
        }
    }

    // Teams
    public void saveTeams(List<Team> teamList) throws IOException {
        try (BufferedWriter bufferedWriter = Files.newBufferedWriter(teamPath)) {
            for (Team team : teamList) {
                bufferedWriter.write(mapper.teamToCsv(team));
                bufferedWriter.newLine();
            }
        }
    }

    public List<Team> loadTeams(List<Member> memberList, List<Staff> staffList) throws IOException {
        List<Team> teams = new ArrayList<>();
        if (!Files.exists(teamPath)) {
            return teams;
        }
        try (BufferedReader bufferedReader = Files.newBufferedReader(teamPath)) {
            String line;
            while ((line = bufferedReader.readLine()) != null) {
                teams.add(mapper.csvToTeam(line, memberList, staffList));
            }
            return teams;
        }
    }

    // Tournaments
    public void saveTournaments(List<Tournament> tournamentList) throws IOException {
        try (BufferedWriter bufferedWriter = Files.newBufferedWriter(tournamentPath)) {
            for (Tournament tournament : tournamentList) {
                String line = mapper.tournamentToCsv(tournament);
                bufferedWriter.write(line);
                bufferedWriter.newLine();
            }
        }
    }

    public List<Tournament> loadTournaments() throws IOException {
        List<Tournament> tournaments = new ArrayList<>();
        if (!Files.exists(tournamentPath)) {
            return tournaments;
        }
        try (BufferedReader bufferedReader = Files.newBufferedReader(tournamentPath)) {
            String line;
            while ((line = bufferedReader.readLine()) != null) {
                tournaments.add(mapper.csvToTournament(line));
            }
            return tournaments;
        }
    }
}
