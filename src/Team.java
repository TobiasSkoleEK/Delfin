import java.util.ArrayList;
import java.util.List;

public class Team {
    AgeGroup ageGroup;
    SwimDisciplines swimDisciplines;
    int id;
    List<Member> memberList;
    List<Staff> staffList; // Has a staffList because you can have 1 or more coaches on a team
    List<Result> resultList; // removable
    public Team(AgeGroup ageGroup, SwimDisciplines swimDisciplines, int id) {
        this.ageGroup = ageGroup;
        this.swimDisciplines = swimDisciplines;
        this.id = id;
        this.memberList = new ArrayList<>();
        this.staffList = new ArrayList<>();
        this.resultList = new ArrayList<>();
    }

    public Team(int id) {
        this.ageGroup = AgeGroup.Unassigned;
        this.swimDisciplines = SwimDisciplines.Unassigned;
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

//    public void addResult(Result result) {
//        resultList.add(result);
    //}

    //Getters
    public String getName() {
        if (ageGroup == AgeGroup.Unassigned && swimDisciplines == SwimDisciplines.Unassigned) {
            return "Unassigned";
        }
        return ageGroup + " " + swimDisciplines;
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

    public List<Result> getResultList() {
        return resultList;
    }

    @Override
    public String toString() {
        return String.format("(%d) %s", id, getName());
    }
}
