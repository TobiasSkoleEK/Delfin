import org.junit.jupiter.api.*;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class TournamentTest {
    Tournament tournament;
    Member member1;
    Member member2;
    Result result1;
    Result result2;

    @BeforeEach
    void setUp() {
        // arrange
        tournament = new Tournament("EventName", LocalDate.of(2007, 7, 7));
        member1 = new Member("Anders Andersen", 1,
                LocalDate.of(2001,01,01), Membership.Passive);
        member2 = new Member("Ole Andersen", 2,
                LocalDate.of(2002,02,02), Membership.Exercise);
        result1 = new Result("Event", member1, 40.0,
                SwimDisciplines.Crawl, true, LocalDate.of(2007, 7, 7));
        result2 = new Result("Event", member2, 120.0,
                SwimDisciplines.Backcrawl, true, LocalDate.of(2007, 7, 7));
    }

    @Test
    void testGetResultList() {
        // arrange
        tournament.addResult(result1);
        tournament.addResult(result2);
        // act
        List<Result> results = tournament.getResultList();
        // assert
        assertEquals(2, results.size());
        assertEquals(result1, results.get(0));
        assertEquals(result2, results.get(1));
    }

    @Test
    void testTournamentAttributes() {
        // act
        String name = tournament.getName();
        LocalDate date = tournament.getDate();
        // assert
        assertEquals("EventName", name);
        assertEquals(LocalDate.of(2007, 7, 7), date);
        assertEquals(0, tournament.getResultList().size());
    }

    @Test
    void testAddResult() {
        // act
        tournament.addResult(result1);
        // assert
        assertEquals(1, tournament.getResultList().size());
        assertEquals(result1, tournament.getResultList().getFirst());
    }

    @Test
    void testGetResult() {
        // arrange
        tournament.addResult(result1);
        tournament.addResult(result2);
        // act
        Result found = tournament.getResult(member2);
        // assert
        assertEquals(result2, found);
    }
}