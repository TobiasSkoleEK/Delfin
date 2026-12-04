import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class ResultDateComparatorTest {
    @Test
    void testSortByDate() {
        //Arrange
        Member member = new Member("Test Testensen", 1, LocalDate.of(2000, 1, 1), Membership.Passive);
        Result result1 = new Result("Event", member, 30.5, SwimDisciplines.Backcrawl, true, LocalDate.of(2025, 5, 5));
        Result result2 = new Result("Event", member, 20.5, SwimDisciplines.Backcrawl, true, LocalDate.of(2025, 5, 10));

        List<Result> results = new ArrayList<>(List.of(result1, result2));

        //Act
        results.sort(new ResultDateComparator());
        IO.println(results);

        //Assert

        assertEquals(result2, results.get(1));
    }
}
