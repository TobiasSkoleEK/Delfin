import java.text.Collator;
import java.util.Comparator;
import java.util.Locale;

public class memberNameComparator implements Comparator<Result> {
    @Override
    public int compare(Result result1, Result result2) {

        final Collator collator = Collator.getInstance(Locale.of("da", "DK"));

        String name1 = result1.getMember().getName();
        String name2 = result2.getMember().getName();
        int compareName = collator.compare(name1, name2);
        return compareName;
    }
}
