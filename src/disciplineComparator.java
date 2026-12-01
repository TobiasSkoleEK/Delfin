import java.text.Collator;
import java.util.Comparator;
import java.util.Locale;

public class disciplineComparator implements Comparator<Result> {

    final Collator collator = Collator.getInstance(Locale.of("da", "DK"));

    @Override
    public int compare(Result result1, Result result2) {

        String discipline1 = result1.getDiscipline().toString();
        String discipline2 = result2.getDiscipline().toString();
        int compareDiscipline = collator.compare(discipline1, discipline2);
        return compareDiscipline;

    }
}
