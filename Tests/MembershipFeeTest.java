import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

public class MembershipFeeTest {

    @Test
    void testToString (){
        //Arrange
        Member member = new Member("Per", 12, LocalDate.now(), Membership.Passive);
        MembershipFee fee1 = new MembershipFee(member, true, LocalDate.now().plusDays(10));
        //Act
        IO.println(fee1);
        //Assert
        assertEquals(fee1.getName(), "Per");
        assertEquals(fee1.getRate(), 500);
        assertEquals(fee1.isPaid(), true);
        assertEquals(fee1.isOverdue(), false);
    }

}
