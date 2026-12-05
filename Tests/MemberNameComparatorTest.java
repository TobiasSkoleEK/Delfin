import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class MemberNameComparatorTest {
    @Test
    void testSortByName() {
        //Arrange
        Member member1 = new Member(
                "Søren Sørensen", 1,
                LocalDate.of(2000, 1, 1), Membership.Passive);
        Member member2 = new Member("Anders Andersen", 2,
                LocalDate.of(2000, 1, 1), Membership.Passive);
        Result result1 = new Result("Event", member1, 30.5, SwimDisciplines.Backcrawl,
                true, LocalDate.of(2025, 5, 5));
        Result result2 = new Result("Event", member2, 20.5, SwimDisciplines.Backcrawl,
                true, LocalDate.of(2025, 5, 10));

        List<Result> results = new ArrayList<>(List.of(result1, result2));

        //Act
        results.sort(new MemberNameComparator());
        IO.println(results);

        //Assert
        assertEquals(result2, results.get(0));
        assertEquals(result1, results.get(1));
    }
}