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
        staff = new Staff("Paul", 1, "password", PrivilegeLevel.Administrator);
        team = new Team(1);
        originTeam = new Team(2);
        destinationTeam = new Team(3);
        result = new Result("Crawl", youthMember, 130, SwimDisciplines.Crawl, true, LocalDate.of(2021,10,10));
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
        controller.duesList.add(new MemberShipFee(seniorMember, true, 0));
        controller.duesList.add(new MemberShipFee(youthMember, true, 0));


        //Act
        controller.createMemberDues();

        //Assert
        assertEquals(2, controller.getDuesList().size());
    }

    @Test
    void getDuesList() {
        //Arrange
        controller.addMember(seniorMember);
        controller.createMemberDues();

        //Act
        List<MemberShipFee> dues = controller.getDuesList();

        //Assert
        assertEquals(1, dues.size());
        assertNotNull(dues);
    }

    @Test
    void setFeeDueDate() {
        //Arrange
        controller.addMember(seniorMember);
        controller.createMemberDues();
        MemberShipFee fee = controller.getDuesList().get(0);

        //Act
        controller.setFeeDueDate(fee, -7);
        controller.setFeePaid(fee, false);

        //Assert
        assertTrue(fee.isOverDue());
        assertFalse(fee.isPaid());
    }

    @Test
    void setFeePaid() {
        //Arrange
        controller.addMember(seniorMember);
        controller.createMemberDues();
        MemberShipFee fee = controller.getDuesList().get(0);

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
        for (MemberShipFee fee : controller.getDuesList()){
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
        MemberShipFee fee = controller.getDuesList().get(0);

        //Act
        controller.setFeeDueDate(fee, -7);
        controller.setFeePaid(fee, false);

        //Arrange
        assertEquals(fee.getRate(), controller.totalOwed());
        assertTrue(fee.isOverDue());
    }

    @Test
    void getRestance() {
        //Arrange
        controller.addMember(seniorMember);
        controller.addMember(youthMember);
        controller.createMemberDues();
        MemberShipFee fee = controller.getDuesList().get(0);

        //Act
        controller.setFeeDueDate(fee, -7);
        controller.setFeePaid(fee, false);
        List<MemberShipFee> restance = controller.getOverduePayments();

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
        controller.teamList.add(originTeam);
        controller.teamList.add(destinationTeam);
        controller.addTeamMember(originTeam, youthMember);

        //Act
        controller.moveTeamMember(youthMember.getID(), destinationTeam);

        //Assert
        assertTrue(destinationTeam.getMemberList().contains(youthMember));
        assertFalse(originTeam.getMemberList().contains(youthMember));

    }

    @Test
    void getDisciplineComparator(){
        //Assert
        assertNotNull(controller.getDisciplineComparator());
    }

    @Test
    void getMemberComparator(){
        //Assert
        assertNotNull(controller.getMemberNameComparator());
    }

    @Test
    void getResultTimeComparator(){
        //Assert
        assertNotNull(controller.getResultTimeComparator());
    }

    @Test
    void getEventComparator(){
        //Assert
        assertNotNull(controller.getEventComparator());
    }

    @Test
    void getResultDateComparator(){
        //Assert
        assertNotNull(controller.getEventComparator());
    }

}