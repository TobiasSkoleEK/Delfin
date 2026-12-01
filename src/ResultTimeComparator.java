import java.util.Comparator;

public class ResultTimeComparator implements Comparator<Result> {

    @Override
    public int compare(Result result1, Result result2) {

        int compareTime = Double.compare(result1.getSwimTimeInSeconds(), result2.getSwimTimeInSeconds());
        return compareTime;
    }
}
