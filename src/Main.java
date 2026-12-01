void main() {

    Controller delfin = new Controller();
    ConsoleUI UI = new ConsoleUI(delfin);

    delfin.addStaff(admin);

    // Quick Test Data
    Staff admin   = new Staff("Paul",  1, "password", PrivilegeLevel.Administrator);
    Staff cashier = new Staff("Peter", 2, "password", PrivilegeLevel.Cashier);
    Staff coach   = new Staff("Jesus", 3, "password", PrivilegeLevel.Trainer);

    delfin.addStaff(admin);
    delfin.addStaff(cashier);
    delfin.addStaff(coach);

    Member member1 = new Member("Anders Andersen", 1,LocalDate.now().minusYears(16), Membership.Exercise);
    Member member2 = new Member("Ole Andersen",    2,LocalDate.now().minusYears(19), Membership.Exercise);
    Member member3 = new Member("Biver Andersen",  3,LocalDate.now().minusYears(70), Membership.Exercise);

    delfin.addMember(member1);
    delfin.addMember(member2);
    delfin.addMember(member3);

    Result result1 = new Result("Crawl",     member1, 100, SwimDisciplines.Crawl,     true, LocalDate.of(2021,10,10));
    Result result2 = new Result("Backcrawl", member1, 120, SwimDisciplines.Backcrawl, true, LocalDate.of(2022,11,11));
    Result result3 = new Result("Butterfly", member2, 130, SwimDisciplines.Butterfly, true, LocalDate.of(2024,12,12));

    delfin.addResult(result1);
    delfin.addResult(result2);
    delfin.addResult(result3);

    delfin.createMemberDues();
    // Quick test data for finance
    MemberShipFee fee = delfin.getDuesList().get(0);
    delfin.setFeeDueDate(fee, -14);
    delfin.setFeePaid(fee, false);
    //-------------------------------------------------
    IO.println(delfin.getDuesList());

    // Program Start

    IO.println();
    UI.run();
}