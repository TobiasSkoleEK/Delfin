import java.util.ArrayList;
import java.util.List;

public class Team {
    AgeGroup ageGroup;
    SwimDiscipline swimDiscipline;
    int id;
    List<Member> memberList;
    List<Staff> staffList;
    List<Result> resultList;
    public Team(AgeGroup ageGroup, SwimDiscipline swimDiscipline, int id) {
        this.ageGroup = ageGroup;
        this.swimDiscipline = swimDiscipline;
        this.id = id;
        this.memberList = new ArrayList<>();
        this.staffList = new ArrayList<>();
        this.resultList = new ArrayList<>();
    }

    public Team(int id) {
        this.ageGroup = AgeGroup.Unassigned;
        this.swimDiscipline = SwimDiscipline.Unassigned;
        this.id = id;
        this.memberList = new ArrayList<>();
        this.staffList = new ArrayList<>();
        this.resultList = new ArrayList<>();
    }

    //Adders
    public void addMember(Member member) {
        memberList.add(member);
    }

    public void addStaff(Staff staff) {
        staffList.add(staff);
    }

    public void removeMember(Member member) {
        memberList.remove(member);
    }

    //Getters
    public String getName() {
        if (ageGroup == AgeGroup.Unassigned && swimDiscipline == SwimDiscipline.Unassigned) {
            return "Unassigned";
        }
        return ageGroup + " " + swimDiscipline;
    }

    public int getId() {
        return id;
    }

    public Member getMember(int id) {
        for (Member member : memberList) {
            if (member.getID() == id) {
                return member;
            }
        }
        return null;
    }

    public Staff getStaff(int id) {
        for (Staff staff : staffList) {
            if (staff.getID() == id) {
                return staff;
            }
        }
        return null;
    }

    public List<Member> getMemberList() {
        return memberList;
    }

    public List<Staff> getStaffList() {
        return staffList;
    }

    @Override
    public String toString() {
        return String.format("(%d) %s", id, getName());
    }
}
