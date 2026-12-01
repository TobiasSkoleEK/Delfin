import java.text.Collator;
import java.util.Comparator;
import java.util.Locale;

public class eventComparator implements Comparator<Result> {

    final Collator collator = Collator.getInstance(Locale.of("da", "DK"));

    @Override
    public int compare(Result result1, Result result2) {

        String event1 = result1.getEvent();
        String event2 = result2.getEvent();
        return collator.compare(event1, event2);
    }
}
