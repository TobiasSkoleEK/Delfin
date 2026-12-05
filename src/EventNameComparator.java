import java.text.Collator;
import java.util.Comparator;
import java.util.Locale;

public class EventNameComparator implements Comparator<Result> {

    final Collator collator = Collator.getInstance(Locale.of("da", "DK"));

    @Override
    public int compare(Result result1, Result result2) {

        String event1 = result1.getEventName();
        String event2 = result2.getEventName();
        return collator.compare(event1, event2);
    }
}
