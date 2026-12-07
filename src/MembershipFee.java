import java.time.LocalDate;

public class MembershipFee {
    private final int seniorRate = 1600;
    private final int youthRate = 1000;
    private final int passiveRate = 500;
    private final int seniorDiscount = 25;

    private final Member member;
    private boolean paid;
    private LocalDate dueDate;
    private int rate;

    public MembershipFee(Member member, boolean paid, LocalDate dueDate) {
        this.member = member;
        this.paid = paid;
        this.dueDate = dueDate;
        this.rate = calculateRate();
    }

    public int calculateRate() {
        int age = member.getAge();
        switch (member.getMembership()) {
            case Passive -> { return passiveRate; }
            default      -> {
                if (age < 18) { return youthRate;
                } else if (age < 60) { return seniorRate;
                } else { return seniorRate - (seniorRate * seniorDiscount / 100);}
            }
        }
    }

    // Getters
    public Member getMember() {
        return member;
    }

    public int getRate() {
        return rate;
    }

    public String getName() {
        return member.getName();
    }

    public boolean isPaid() {
        return paid;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    // Setters

    public void setPaid(Boolean trueFalse) {
        paid = trueFalse;
    }

    public void updateRate(){
        rate = calculateRate();
    }

    // dueDate

    // This function can also be used to test restance by giving a negative amount of days making it late.
    public void setDueDate (int CurrentDatePlusDays) {
        dueDate = LocalDate.now().plusDays(CurrentDatePlusDays);
    }

    public boolean isOverdue() {
        return (LocalDate.now().isAfter(dueDate) && !paid);
    }

    @Override
    public String toString() {
        return String.format(
                "%-30s Rate: %-10d Due Date: %-15s Paid: %-12b Overdue: %-12b",
                "Name: " + member.getName(), rate, dueDate, paid, isOverdue()
        );
    }
}
