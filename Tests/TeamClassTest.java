import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

public class TeamClassTest {
    Team team;
    Member member1;
    Member member2;
    Staff staff;

    @BeforeEach
    void setUp() {
        // Arrange
        team = new Team(8);
        member1 = new Member("Test Testensen", 1, LocalDate.of(2007, 7, 7), Membership.Passive);
        member2 = new Member("Donald Duck", 2, LocalDate.of(2000, 1, 1), Membership.Exercise);
        staff = new Staff("Jesus", 3, "password", PrivilegeLevel.Trainer);
    }

    @Test
    void testAddMember() {
        //act
        team.addMember(member1);
        team.addMember(member2);

        //Assert
        assertEquals(2, team.getMemberList().size());
        assertTrue(team.getMemberList().contains(member1));
        assertTrue(team.getMemberList().contains(member2));
    }

    @Test
    void testGetMember() {
        //Arrange
        team.addMember(member1);
        team.addMember(member2);

        //Act
        Member foundMember = team.getMember(1);
        Member notFoundMember = team.getMember(99);

        assertEquals(member1, foundMember);
        assertNull(notFoundMember);
    }

    @Test
    void testRemoveMember() {
        //Arrange
        team.addMember(member1);
        team.addMember(member2);

        //Act
        team.removeMember(member1);

        //Assert
        assertEquals(1, team.getMemberList().size());
        assertFalse(team.getMemberList().contains(member1));
        assertTrue(team.getMemberList().contains(member2));
    }
    @Test
    void testAddStaff() {
        //Act
        team.addStaff(staff);

        //Assert
        assertEquals(1, team.getStaffList().size());
        assertTrue(team.getStaffList().contains(staff));
    }

    @Test
    void testGetStaff() {
        //Arrange
        team.addStaff(staff);

        //Act
        Staff foundStaff = team.getStaff(3);
        Staff notFoundStaff = team.getStaff(100);

        //Assert
        assertEquals(staff, foundStaff);
        assertNull(notFoundStaff);
    }
}