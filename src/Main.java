void main() {
    CSVMapper csvMapper = new CSVMapper();
    Path path = Path.of("delfin");
    FileReader fileReader = new FileReader(path, csvMapper);

    Controller delfin = new Controller(fileReader);
    ConsoleUI UI = new ConsoleUI(delfin);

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

    Result result1 = new Result("Crawl",     member1, 130, SwimDisciplines.Crawl,     true, LocalDate.of(2021,10,10));
    Result result2 = new Result("Backcrawl", member1, 110, SwimDisciplines.Backcrawl, true, LocalDate.of(2022,11,11));
    Result result3 = new Result("Butterfly", member2, 120, SwimDisciplines.Butterfly, true, LocalDate.of(2024,12,12));

    delfin.addResult(result1);
    delfin.addResult(result2);
    delfin.addResult(result3);

    Team unassigned         = new Team(0);
    Team juniorCrawl        = new Team(AgeGroup.Junior, SwimDisciplines.Crawl, 1);
    Team juniorBackcrawl    = new Team(AgeGroup.Junior,SwimDisciplines.Backcrawl,2);
    Team juniorButterfly    = new Team(AgeGroup.Junior,SwimDisciplines.Butterfly, 3);
    Team juniorBreaststroke = new Team(AgeGroup.Junior,SwimDisciplines.Breaststroke, 4);
    Team seniorCrawl        = new Team(AgeGroup.Senior,SwimDisciplines.Crawl, 5);
    Team seniorBackcrawl    = new Team(AgeGroup.Senior,SwimDisciplines.Backcrawl, 6);
    Team seniorButterfly    = new Team(AgeGroup.Senior,SwimDisciplines.Butterfly, 7);
    Team seniorBreaststroke = new Team(AgeGroup.Senior,SwimDisciplines.Breaststroke, 8);

    delfin.addTeams(unassigned,
            juniorCrawl, juniorBackcrawl, juniorButterfly, juniorBreaststroke,
            seniorCrawl, seniorBackcrawl, seniorButterfly, seniorBreaststroke);

    delfin.createMemberDues();
    // Quick test data for finance
    MemberShipFee fee = delfin.getDuesList().get(0);
    delfin.setFeeDueDate(fee, -14);
    delfin.setFeePaid(fee, false);
    //-------------------------------------------------
    IO.println(delfin.getDuesList());
    delfin.loadDataFromCsv();

    // Program Start

    IO.println();
    UI.run();


    delfin.saveDataToCsv();
}