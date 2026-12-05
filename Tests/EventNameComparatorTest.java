import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class EventNameComparatorTest {
    @Test
    void testSortByEvent() {
        //Arrange
        Member member = new Member("Test Testensen", 1, LocalDate.of(2000, 1, 1), Membership.Passive);
        Result result1 = new Result("Århus open", member, 30.5, SwimDisciplines.Backcrawl, true, LocalDate.of(2025, 5, 5));
        Result result2 = new Result("Aalborg cup", member, 20.5, SwimDisciplines.Backcrawl, true, LocalDate.of(2025, 5, 10));

        List<Result> results = new ArrayList<>(List.of(result1, result2));

        //Act

        results.sort(new EventNameComparator());
        IO.println(results);

        assertEquals(result1, results.get(1));
    }
}
