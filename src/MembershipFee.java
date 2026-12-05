import java.time.LocalDate;

public class MembershipFee {
    private final Member member;
    private final int seniorRate = 1600;
    private final int youthRate = 1000;
    private final int passiveRate = 500;
    private final int rate;
    private final int seniorDiscount = 25;
    private boolean paid;
    private boolean isOverDue;
    private LocalDate dueDate;

    public MembershipFee(Member member, boolean paid, int dueDateDays) {
        this.member = member;
        this.rate = calculateRate();
        this.paid = paid;
        // When making an object you can set the due date based on current date +- days, can also test lateness.
        setDueDate(dueDateDays);
        // Calculates if duedate is after current date ONLY if also NOT paid.
        this.isOverDue = isOverDue();
    }

    public int calculateRate() {
        int age = member.getAge();
        switch (member.getMembership()) {
            case Passive -> { return passiveRate; }
            case Exercise -> {
                if (age < 18) { return youthRate;}
                else if (age < 60) { return seniorRate;}
                else {
                    int discount = seniorRate * seniorDiscount / 100;
                    return seniorRate - discount;
                }
            }
        }
        return 0;
    }

    // David: I would argue that this class doesnt need most getters, as this information should be provided by member
    // Getters
    public int getRate() {
        return rate;
    }

    public String getName() {
        return member.getName();
    }

    public boolean isPaid() {
        return paid;
    }

    public boolean getRestance() {
        return isOverDue;
    }

    // Setters

    public void setPaid(Boolean trueFalse) {
        paid = trueFalse;
    }

    // dueDate

    // This function can also be used to test restance by giving a negative amount of days making it late.
    public void setDueDate (int CurrentDatePlusDays) {
        dueDate = LocalDate.now().plusDays(CurrentDatePlusDays);
    }

    public boolean isOverDue() {
        return (LocalDate.now().isAfter(dueDate) && !paid);
    }

    @Override
    public String toString() {
        return String.format(
                "%-30s Rate: %-10d Due Date: %-15s Paid: %-12b Overdue: %-12b",
                "Name: " + member.getName(), rate, dueDate, paid, isOverDue
        );
    }
}
