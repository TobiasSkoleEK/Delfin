import java.time.LocalDate;

public class Result {

    final private String eventName;
    final private Member swimmer;
    final private double swimTimeInSeconds;
    final private SwimDiscipline discipline;
    final private boolean isTournament;
    final private LocalDate date;

    // for training results.csv set isTournament to FALSE.
    public Result (String event,
                   Member swimmer,
                   double time,
                   SwimDiscipline discipline,
                   boolean isTournament,
                   LocalDate date){
        this.eventName = event;
        this.swimmer = swimmer;
        this.swimTimeInSeconds = time;
        this.discipline = discipline;
        this.isTournament = isTournament;
        this.date = date;
    }

    // Getters


    public double getSwimTimeInSeconds() {
        return swimTimeInSeconds;
    }

    public Member getMember() {
        return swimmer;
    }

    public String getEventName() {
        return eventName;
    }

    public SwimDiscipline getDiscipline() {
        return discipline;
    }

    public boolean isTournament() {
        return isTournament;
    }

    public LocalDate getDate() {
        return date;
    }

    // To String - boolean not included in toString, if training event event name should be "Training"

    @Override
    public String toString() {
        return "\t Event: " + getEventName()
                + "\t Name: " + swimmer.getName()
                + "\t Time in Seconds: " + getSwimTimeInSeconds()
                + "\t Discipline: " + getDiscipline();

    }
}
