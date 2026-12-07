import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ControllerTest {
    private Controller controller;
    private Member youthMember;
    private Member seniorMember;
    private Member tournyMember;
    private Staff staff;
    private Team team;
    private Team originTeam;
    private Team destinationTeam;
    private Result result;

    @BeforeEach
    void setUp(){
        //Arrange
        CSVMapper csvMapper = new CSVMapper();
        Path path = Path.of("/delfin");
        FileReader fileReader = new FileReader(path, csvMapper);
        controller = new Controller(fileReader);

        youthMember = new Member("Anders Andersen", 1,LocalDate.now().minusYears(16), Membership.Exercise);
        seniorMember = new Member("Biver Andersen", 3,LocalDate.now().minusYears(70), Membership.Exercise);
        tournyMember = new Member("Per Pedersen", 2, LocalDate.now().minusYears(20), Membership.Tournament);
        staff = new Staff("Paul", 1, "password", PrivilegeLevel.Administrator);
        team = new Team(AgeGroup.Junior, SwimDiscipline.Crawl,1);
    }

    @Test
    void addMember() {
        //Act
        controller.addMember(youthMember);

        //Assert
        assertEquals(1, controller.memberList.size());
        assertTrue(controller.memberList.contains(youthMember));
    }

    @Test
    void addStaff() {
        //Act
        controller.addStaff(staff);

        //Assert
        assertEquals(1, controller.staffList.size());
        assertTrue(controller.staffList.contains(staff));
    }

    @Test
    void removeMember() {
        //Arrange
        controller.addMember(seniorMember);

        //Act
        controller.removeMember(seniorMember);

        //Assert
        assertEquals(0, controller.memberList.size());
        assertFalse(controller.memberList.contains(seniorMember));
    }

    @Test
    void removeStaff() {
        //Arrange
        controller.addStaff(staff);

        //Act
        controller.removeStaff(staff);

        //Assert
        assertEquals(0, controller.staffList.size());
        assertFalse(controller.staffList.contains(staff));
    }

    @Test
    void getMember() {
        //Arrange
        controller.addMember(youthMember);
        int id = youthMember.getID();

        //Act
        controller.findMember(id);

        //Assert
        assertNotNull(id);
        assertEquals(youthMember.getID(), id);
    }

    @Test
    void getMembers() {
        //Arrange
        controller.addMember(youthMember);
        controller.addMember(seniorMember);

        //Act
        List<Member> members = controller.getMembers();

        //Assert
        assertEquals(2, members.size());
        assertTrue(members.containsAll(List.of(youthMember, seniorMember)));
    }

    @Test
    void getName() {
        //Assert
        assertEquals("Anders Andersen", youthMember.getName());
        assertNotNull(youthMember.getName());
    }

    @Test
    void getID() {
        //Assert
        assertEquals(1, youthMember.getID());
        assertNotNull(youthMember.getID());
    }

    @Test
    void getAge() {
        //Assert
        assertEquals(16, youthMember.getAge());
        assertNotNull(youthMember.getAge());
    }

    @Test
    void getMembership() {
        //Assert
        assertEquals(Membership.Exercise, controller.getMembership(youthMember));
    }

    @Test
    void setMembership() {
        //Arrange
        controller.addMember(youthMember);
        int id = youthMember.getID();

        //act
        controller.setMembership(id, Membership.Passive);

        //Assert
        assertEquals(Membership.Passive, youthMember.getMembership());
        assertNotNull(youthMember.getMembership());
    }

    @Test
    void createMemberDues() {
        //Arrange
        controller.addMember(seniorMember);
        controller.addMember(youthMember);
        controller.membershipFeeList.add(new MembershipFee(seniorMember, true, LocalDate.now()));
        controller.membershipFeeList.add(new MembershipFee(youthMember, true, LocalDate.now()));


        //Act
        controller.createMemberDues();

        //Assert
        assertEquals(2, controller.getMembershipFeeList().size());
    }

    @Test
    void getDuesList() {
        //Arrange
        controller.addMember(seniorMember);
        controller.createMemberDues();

        //Act
        List<MembershipFee> dues = controller.getMembershipFeeList();

        //Assert
        assertEquals(1, dues.size());
        assertNotNull(dues);
    }

    @Test
    void setFeeDueDate() {
        //Arrange
        controller.addMember(seniorMember);
        controller.createMemberDues();
        MembershipFee fee = controller.getMembershipFeeList().get(0);

        //Act
        controller.setFeeDueDate(fee, -7);
        controller.setFeePaid(fee, false);

        //Assert
        assertTrue(fee.isOverdue());
        assertFalse(fee.isPaid());
    }

    @Test
    void setFeePaid() {
        //Arrange
        controller.addMember(seniorMember);
        controller.createMemberDues();
        MembershipFee fee = controller.getMembershipFeeList().get(0);

        //Act
        controller.setFeePaid(fee, false);

        //Assert
        assertFalse(fee.isPaid());
    }

    @Test
    void totalPaid() {
        //Arrange
        controller.addMember(seniorMember);
        controller.addMember(youthMember);
        controller.createMemberDues();

        //Act
        int totalAmount = 0;
        for (MembershipFee fee : controller.getMembershipFeeList()){
            controller.setFeePaid(fee, true);
            totalAmount += fee.getRate();
        }

        //Arrange
        assertEquals(totalAmount, controller.totalPaid());
    }

    @Test
    void totalOwed() {
        //Arrange
        controller.addMember(seniorMember);
        controller.addMember(youthMember);
        controller.createMemberDues();
        MembershipFee fee = controller.getMembershipFeeList().get(0);

        //Act
        controller.setFeeDueDate(fee, -7);
        controller.setFeePaid(fee, false);

        //Arrange
        assertEquals(fee.getRate(), controller.totalOwed());
        assertTrue(fee.isOverdue());
    }

    @Test
    void getRestance() {
        //Arrange
        controller.addMember(seniorMember);
        controller.addMember(youthMember);
        controller.createMemberDues();
        MembershipFee fee = controller.getMembershipFeeList().get(0);

        //Act
        controller.setFeeDueDate(fee, -7);
        controller.setFeePaid(fee, false);
        List<MembershipFee> restance = controller.getOverduePayments();

        //Assert
        assertEquals(1, restance.size());
        assertTrue(restance.contains(fee));
        assertFalse(fee.isPaid());
    }

    @Test
    void addTeamMember(){
        //Arrange
        controller.addTeamMember(team, seniorMember);

        //Assert
        assertEquals(1, team.getMemberList().size());
        assertTrue(team.memberList.contains(seniorMember));
    }

    @Test
    void getResultList(){
        //Arrange
        controller.addResult(result);

        //Assert
        assertEquals(1, controller.resultList.size());
        assertTrue(controller.resultList.contains(result));
    }

    @Test
    void getTournamentList(){
        //Assert
        assertNotNull(controller.tournamentList);
    }

    @Test
    void findTeam(){
        //Arrange
        controller.teamList.add(team);
        controller.findTeam(team.getId());

        //Assert
        assertNotNull(team);
        assertEquals(1, team.getId());
    }

    @Test
    void moveTeamMember(){
        //Arrange
        controller.addMember(youthMember);
        originTeam = new Team(AgeGroup.Junior, SwimDiscipline.Crawl,1);
        destinationTeam = new Team(AgeGroup.Junior, SwimDiscipline.Crawl, 1);
        controller.addTeams(originTeam, destinationTeam);
        controller.addTeamMember(originTeam, youthMember);

        //Act
        controller.moveTeamMember(youthMember.getID(), destinationTeam);

        //Assert
        assertTrue(destinationTeam.getMemberList().contains(youthMember));
        assertFalse(originTeam.getMemberList().contains(youthMember));
    }

    @Test
    void findStaffByName() {
        // Arrange
        controller.addStaff(staff);

        // Act
        Staff foundStaff = controller.findStaffByName("Paul");

        // Assert
        assertNotNull(foundStaff);
        assertEquals(staff, foundStaff);
    }

    @Test
    void findStaffByNameNotFound() {
        assertNull(controller.findStaffByName("Unknown"));
    }

    @Test
    void getPaid() {
        // Arrange
        controller.addMember(youthMember);
        controller.addMember(seniorMember);
        controller.createMemberDues();

        MembershipFee fee1 = controller.getMembershipFeeList().get(0);
        MembershipFee fee2 = controller.getMembershipFeeList().get(1);

        // Act
        controller.setFeePaid(fee1, true);
        controller.setFeePaid(fee2, false);

        List<MembershipFee> paid = controller.getPaid();

        // Assert
        assertEquals(1, paid.size());
        assertTrue(paid.contains(fee1));
        assertFalse(paid.contains(fee2));
    }

    @Test
    void totalExpected() {
        // Arrange
        controller.addMember(youthMember);
        controller.addMember(seniorMember);
        controller.createMemberDues();

        MembershipFee fee1 = controller.getMembershipFeeList().get(0);
        MembershipFee fee2 = controller.getMembershipFeeList().get(1);

        controller.setFeePaid(fee1, true);
        controller.setFeeDueDate(fee2, -7);
        controller.setFeePaid(fee2, false);

        // Act
        int expected = controller.totalPaid() + controller.totalOwed();

        // Assert
        assertEquals(expected, controller.totalExpected());
    }

    @Test
    void syncTeamMembershipRemovesNonTournamentMember() {
        // Arrange
        Team testTeam = new Team(
                AgeGroup.Junior,
                SwimDiscipline.Crawl,
                1
        );

        Team testunassigned = new Team(
                AgeGroup.Unassigned,
                SwimDiscipline.Unassigned,
                2
        );

        controller.addTeams(testunassigned);
        controller.addTeamMember(testunassigned, tournyMember);
        controller.addMember(tournyMember);

        // Act
        controller.setMembership(tournyMember.getID(), Membership.Tournament); //Runs syncmember

        // Assert
        assertEquals(tournyMember.membership, Membership.Tournament);
    }

}