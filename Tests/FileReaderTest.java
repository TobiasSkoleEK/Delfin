import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class FileReaderTest {

   @TempDir
    Path tempDir;

    @Test
    void testSaveSingleMembers() throws IOException {
        //Arrange
        FileReader fileReader = new FileReader(tempDir, new CSVMapper());
        List<Member> members = new ArrayList<>();
        members.add(new Member(
                "Test Testensen",
                1,
                LocalDate.of(2007, 7, 7),
                Membership.Passive)
        );

        //Act
        fileReader.saveMembers(members);
        List<String> result = Files.readAllLines(tempDir.resolve("members.csv.csv"));

        //Assert
        assertEquals(1, result.size());
        assertEquals("Test Testensen,1,2007-07-07,Passive", result.getFirst());
    }

    @Test
    void testLoadSingleMembers() throws IOException {
        //Arrange
        Files.writeString(tempDir.resolve("members.csv.csv"), "Test Testensen,1,2007-07-07,Passive");
        FileReader fileReader = new FileReader(tempDir, new CSVMapper());

        //Act
        List<Member> result = fileReader.loadMembers();

        //Assert
        assertEquals(1, result.size());
        assertEquals("Test Testensen", result.getFirst().getName());
        assertEquals(1, result.getFirst().getID());
        assertEquals(LocalDate.of(2007, 7, 7), result.getFirst().getBirthDate());
        assertEquals(Membership.Passive, result.getFirst().getMembership());
    }

    @Test
    void testSaveMultipleMembers() throws IOException {
        //Arrange
        FileReader fileReader = new FileReader(tempDir, new CSVMapper());
        List<Member> members = new ArrayList<>();
        members.add(new Member(
                "Test Testensen",
                1,
                LocalDate.of(2007, 7, 7),
                Membership.Passive));
        members.add(new Member(
                "Test Testensen2",
                2,
                LocalDate.of(2008, 8, 8),
                Membership.Exercise));

        //Act
        fileReader.saveMembers(members);
        List<String> result = Files.readAllLines(tempDir.resolve("members.csv.csv"));

        //Assert
        assertEquals(2, result.size());
        assertEquals("Test Testensen,1,2007-07-07,Passive", result.getFirst());
        assertEquals("Test Testensen2,2,2008-08-08,Exercise", result.get(1));
    }

    //test af results.csv
    @Test
    void testSaveSingleResults() throws IOException {
        //Arrange
        Member member = new Member("Test Testensen", 1, LocalDate.of(2007, 7, 7), Membership.Passive);
        FileReader fileReader = new FileReader(tempDir, new CSVMapper());
        List<Result> results = new ArrayList<>();
        results.add(new Result(
                "event",
                member,
                0.1,
                SwimDiscipline.Backcrawl,
                true,
                LocalDate.of(2007, 7, 7))
        );

        //Act
        fileReader.saveResults(results);
        List<String> result = Files.readAllLines(tempDir.resolve("results.csv.csv"));

        //Assert
        assertEquals(1, result.size());
        assertEquals("event,Test Testensen,0.1,Backcrawl,true,2007-07-07", result.getFirst());
    }

    @Test
    void testLoadSingleResults() throws IOException {
        //Arrange
        Files.writeString(tempDir.resolve("results.csv.csv"), "event,Test Testensen,0.1,Backcrawl,true,2007-07-07");
        Member member = new Member("Test Testensen", 1, LocalDate.of(2007, 7, 7), Membership.Passive);
        List<Member> members = new ArrayList<>();
        members.add(member);
        FileReader fileReader = new FileReader(tempDir, new CSVMapper());

        //Act
        List<Result> result = fileReader.loadResults(members);

        //Assert
        assertEquals(1, result.size());
        assertEquals("event", result.getFirst().getEventName());
        assertEquals(member, result.getFirst().getMember());
        assertEquals(0.1, result.getFirst().getSwimTimeInSeconds(), 1e-9);
        assertEquals(SwimDiscipline.Backcrawl, result.getFirst().getDiscipline());
        assertEquals(true, result.getFirst().isTournament());
        assertEquals(LocalDate.of(2007, 7, 7), result.getFirst().getDate());
    }

    @Test
    void testSaveMultipleResults() throws IOException {
        //Arrange
        Member member = new Member("Test Testensen", 1, LocalDate.of(2007, 7, 7), Membership.Passive);
        List<Member> members = new ArrayList<>();
        members.add(member);
        FileReader fileReader = new FileReader(tempDir, new CSVMapper());
        List<Result> results = new ArrayList<>();
        results.add(new Result("event", member, 0.1, SwimDiscipline.Backcrawl, true, LocalDate.of(2007, 7, 7)));
        results.add(new Result("event", member, 0.2, SwimDiscipline.Crawl, false, LocalDate.of(2007, 7, 8)));

        //Act
        fileReader.saveResults(results);
        List<String> result = Files.readAllLines(tempDir.resolve("results.csv.csv"));

        //Assert
        assertEquals(2, result.size());
        assertEquals("event,Test Testensen,0.1,Backcrawl,true,2007-07-07", result.getFirst());
        assertEquals("event,Test Testensen,0.2,Crawl,false,2007-07-08", result.get(1));
    }

    @Test
    void testLoadMultipleResults() throws IOException {
        //Arrange
        Files.writeString(tempDir.resolve("results.csv.csv"),
                "event,Test Testensen,0.1,Backcrawl,true,2007-07-07\n"
                        + "event,Test Testensen,0.2,Crawl,false,2007-07-08");
        Member member = new Member("Test Testensen", 1, LocalDate.of(2007, 7, 7), Membership.Passive);
        List<Member> members = new ArrayList<>();
        members.add(member);
        FileReader fileReader = new FileReader(tempDir, new CSVMapper());

        //Act
        List<Result> result = fileReader.loadResults(members);

        //Assert
        assertEquals(2, result.size());
        assertEquals(SwimDiscipline.Backcrawl, result.getFirst().getDiscipline());
        assertEquals(SwimDiscipline.Crawl, result.get(1).getDiscipline());
        assertEquals(true, result.getFirst().isTournament());
        assertEquals(false, result.get(1).isTournament());
    }

    @Test
    void testLoadMembershipFee() throws IOException{
        //Arrange
        Files.writeString(tempDir.resolve("membershipFees.csv.csv"), "1,true,2026-12-12\n" + "2,false,2026-12-12");
        Member member = new Member("Per Persen", 1, LocalDate.of(2007, 7, 7), Membership.Passive);
        Member member1 = new Member("Seb Sebsen", 2, LocalDate.of(2007, 7, 8), Membership.Exercise);
        List<Member> members = new ArrayList<>();
        members.add(member);
        members.add(member1);
        FileReader fileReader = new FileReader(tempDir, new CSVMapper());

        //Act
        List<MembershipFee> membershipFees = fileReader.loadMembershipFees(members);

        //Assert
        assertEquals(true, membershipFees.get(0).isPaid());
        assertEquals(false, membershipFees.get(1).isOverdue());
    }

    @Test
    void testSaveMembershipFee() throws IOException{
        //Arrange
        Member member = new Member("Test Testensen", 1, LocalDate.of(2007, 7, 7), Membership.Passive);
        Member member1 = new Member("Seb Sebsen", 2, LocalDate.of(2007, 7, 8), Membership.Exercise);
        List<Member> members = new ArrayList<>();
        members.add(member);
        FileReader fileReader = new FileReader(tempDir, new CSVMapper());
        List<MembershipFee> membershipFees = new ArrayList<>();
        membershipFees.add(new MembershipFee(member, true, LocalDate.of(2026, 12, 12)));
        membershipFees.add(new MembershipFee(member1, false, LocalDate.of(2026, 12, 13)));

        //Act
        fileReader.saveMembershipFees(membershipFees);
        List<String> result = Files.readAllLines(tempDir.resolve("membershipFees.csv.csv"));

        //Assert
        assertEquals(2, result.size());
        assertEquals("1,true,2026-12-12", result.getFirst());
        assertEquals("2,false,2026-12-13", result.get(1));
    }

    @Test
    void testLoadStaff() throws IOException{
        //Arrange
        Files.writeString(tempDir.resolve("staff.csv.csv"), "Test Testensen,1,password,Administrator");
        FileReader fileReader = new FileReader(tempDir, new CSVMapper());

        //Act
        List<Staff> result = fileReader.loadStaffs();

        //Assert
        assertEquals(1, result.size());
        assertEquals("Test Testensen", result.getFirst().getName());
        assertEquals(1, result.getFirst().getID());
        assertEquals("password", result.getFirst().getPassword());
        assertEquals(PrivilegeLevel.Administrator, result.getFirst().getPrivilegeLevel());
    }

    @Test
    void testSaveStaff() throws IOException{
        //Arrange
        FileReader fileReader = new FileReader(tempDir, new CSVMapper());
        Staff staff = new Staff("Paul paulsen", 1, "password", PrivilegeLevel.Administrator);
        List<Staff> staffList = List.of(staff);


        //Act
        fileReader.saveStaffs(staffList);
        List<String> result = Files.readAllLines(tempDir.resolve("staff.csv.csv"));

        //Assert
        assertEquals(1, result.size());
        assertEquals(("Paul paulsen,1,password," + PrivilegeLevel.Administrator), result.getFirst());
    }

    @Test
    void testLoadTeams() throws IOException {
        //Arrange
        Files.writeString(tempDir.resolve("teams.csv.csv"), "1,Junior,Crawl,1;2,1");
        FileReader fileReader = new FileReader(tempDir, new CSVMapper());
        Staff staff = new Staff("Paul paulsen", 1, "password", PrivilegeLevel.Administrator);
        Member member = new Member("Test Testensen", 1, LocalDate.of(2007, 7, 7), Membership.Passive);
        Member member1 = new Member("Seb Sebsen", 2, LocalDate.of(2007, 7, 8), Membership.Exercise);
        List<Staff> staffList = List.of(staff);
        List<Member> memberList = List.of(member, member1);

        //Act
        List<Team> result = fileReader.loadTeams(memberList, staffList);

        //Assert
        assertEquals(1, result.size());
        assertEquals(1, result.getFirst().getId());
        assertEquals(AgeGroup.Junior, result.getFirst().ageGroup);
        assertEquals(SwimDiscipline.Crawl, result.getFirst().swimDiscipline);
        assertEquals(2, result.getFirst().memberList.size());
        assertEquals(1, result.getFirst().staffList.size());
    }

    @Test
    void testSaveTeams() throws IOException{
        //Arrange
        FileReader fileReader = new FileReader(tempDir, new CSVMapper());
        Staff staff = new Staff("Paul paulsen", 1, "password", PrivilegeLevel.Administrator);
        Member member = new Member("Test Testensen", 1, LocalDate.of(2007, 7, 7), Membership.Passive);
        Member member1 = new Member("Seb Sebsen", 2, LocalDate.of(2007, 7, 8), Membership.Exercise);
        Team team = new Team(AgeGroup.Junior, SwimDiscipline.Crawl, 1);
        team.addStaff(staff);
        team.addMember(member);
        team.addMember(member1);

        //Act
        fileReader.saveTeams((List.of(team)));
        List<String> result = Files.readAllLines(tempDir.resolve("teams.csv.csv"));

        //Assert
        assertEquals(1, result.size());
        assertEquals("1," + AgeGroup.Junior + "," + SwimDiscipline.Crawl + ",1;2,1", result.getFirst());
    }
}