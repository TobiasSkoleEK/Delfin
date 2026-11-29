import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class CSVMapperTest {
    CSVMapper mapper = new CSVMapper();

    //Test af members
    @Test
    void testCsvToMember() {
        // Arrange
        String line = "Test Testensen,1,2007-07-07,Passive";

        //Act
        Member member = mapper.csvToMember(line);

        //Assert
        assertEquals("Test Testensen", member.getName());
        assertEquals(1, member.getID());
        assertEquals(LocalDate.of(2007, 07, 07), member.getBirthDate());
        assertEquals(Membership.Passive, member.getMembership());
    }

    @Test
    void testMemberToCSV() {
        // Arrange
        Member member = new Member(
                "Test Testensen",
                1,
                LocalDate.of(2007, 07, 07),
                Membership.Passive
        );

        //Act
        String line = mapper.memberToCsv(member);

        //Assert
        assertEquals("Test Testensen", member.getName());
        assertEquals(1, member.getID());
        assertEquals(LocalDate.of(2007, 07, 07), member.getBirthDate());
        assertEquals(Membership.Passive, member.getMembership());
    }

    //Test af results
    @Test
    void testCsvToResult() {
        //Arrange
        Member member = new Member(
                "Test Testensen",
                1,
                LocalDate.of(2007, 07, 07),
                Membership.Passive
        );
        List<Member> members = new ArrayList<>();
        members.add(member);
        String line = "event,Test Testensen,0.1,Backcrawl,true,2007-07-07";

        //Act
        Result result = mapper.csvToResult(line, members);

        //Assert
        assertEquals("event", result.getEvent());
        assertEquals(member, result.getMember());
        assertEquals(0.1, result.getSwimTimeInSeconds());
        assertEquals(SwimDisciplines.Backcrawl, result.getDiscipline());
        assertEquals(true, result.isTournament());
        assertEquals(LocalDate.of(2007, 07, 07), result.getDate());
    }

    @Test
    void testResultToCsv() {
        // Arrange
        Member member = new Member(
                "Test Testensen",
                1,
                LocalDate.of(2007, 07, 07),
                Membership.Passive
        );
        Result result = new Result(
                "event",
                member,
                0.1,
                SwimDisciplines.Backcrawl,
                true,
                LocalDate.of(2007, 07, 07));

        //Act
        String line = mapper.resultToCsv(result);

        //Assert
        assertEquals("event", result.getEvent());
        assertEquals(member, result.getMember());
        assertEquals(0.1, result.getSwimTimeInSeconds());
        assertEquals(SwimDisciplines.Backcrawl, result.getDiscipline());
        assertEquals(true, result.isTournament());
        assertEquals(LocalDate.of(2007, 07, 07), result.getDate());
    }
}