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
    void testSaveMembers() throws IOException {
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
        List<String> result = Files.readAllLines(tempDir.resolve("members.csv"));

        //Assert
        assertEquals(1, result.size());
        assertEquals("Test Testensen,1,2007-07-07,Passive", result.getFirst());
    }

    @Test
    void testLoadMembers() throws IOException {
        //Arrange
        Files.writeString(tempDir.resolve("members.csv"), "Test Testensen,1,2007-07-07,Passive");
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
        List<String> result = Files.readAllLines(tempDir.resolve("members.csv"));

        //Assert
        assertEquals(2, result.size());
        assertEquals("Test Testensen,1,2007-07-07,Passive", result.getFirst());
        assertEquals("Test Testensen2,2,2008-08-08,Exercise", result.get(1));
    }

    //test af results
    @Test
    void testSaveResults() throws IOException {
        //Arrange
        Member member = new Member("Test Testensen", 1, LocalDate.of(2007, 7, 7), Membership.Passive);
        //List<Member> members = new ArrayList<>(); // there might be some unnecessary code, ask the teacher.
        //members.add(member);
        FileReader fileReader = new FileReader(tempDir, new CSVMapper());
        List<Result> results = new ArrayList<>();
        results.add(new Result(
                "event",
                member,
                0.1,
                SwimDisciplines.Backcrawl,
                true,
                LocalDate.of(2007, 7, 7))
        );

        //Act
        fileReader.saveResults(results);
        List<String> result = Files.readAllLines(tempDir.resolve("results.csv"));

        //Assert
        assertEquals(1, result.size());
        assertEquals("event,Test Testensen,0.1,Backcrawl,true,2007-07-07", result.getFirst());
    }

    @Test
    void testLoadResults() throws IOException {
        //Arrange
        Files.writeString(tempDir.resolve("results.csv"), "event,Test Testensen,0.1,Backcrawl,true,2007-07-07");
        Member member = new Member("Test Testensen", 1, LocalDate.of(2007, 7, 7), Membership.Passive);
        List<Member> members = new ArrayList<>();
        members.add(member);
        FileReader fileReader = new FileReader(tempDir, new CSVMapper());

        //Act
        List<Result> result = fileReader.loadResults(members);

        //Assert
        assertEquals(1, result.size());
        assertEquals("event", result.getFirst().getEvent());
        assertEquals(member, result.getFirst().getMember());
        assertEquals(0.1, result.getFirst().getSwimTimeInSeconds(), 1e-9);
        assertEquals(SwimDisciplines.Backcrawl, result.getFirst().getDiscipline());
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
        results.add(new Result("event", member, 0.1, SwimDisciplines.Backcrawl, true, LocalDate.of(2007, 7, 7)));
        results.add(new Result("event", member, 0.2, SwimDisciplines.Crawl, false, LocalDate.of(2007, 7, 8)));

        //Act
        fileReader.saveResults(results);
        List<String> result = Files.readAllLines(tempDir.resolve("results.csv"));

        //Assert
        assertEquals(2, result.size());
        assertEquals("event,Test Testensen,0.1,Backcrawl,true,2007-07-07", result.getFirst());
        assertEquals("event,Test Testensen,0.2,Crawl,false,2007-07-08", result.get(1));
    }

    @Test
    void testLoadMultipleResults() throws IOException {
        //Arrange
        Files.writeString(tempDir.resolve("results.csv"),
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
        assertEquals(SwimDisciplines.Backcrawl, result.getFirst().getDiscipline());
        assertEquals(SwimDisciplines.Crawl, result.get(1).getDiscipline());
        assertEquals(true, result.getFirst().isTournament());
        assertEquals(false, result.get(1).isTournament());
    }
}