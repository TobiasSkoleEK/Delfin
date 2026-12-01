import java.util.Comparator;

public class resultDateComparator implements Comparator<Result> {

    @Override
    public int compare(Result result1, Result result2) {
        int compareDate = result1.getDate().compareTo(result2.getDate());
        return compareDate;
    }
}
