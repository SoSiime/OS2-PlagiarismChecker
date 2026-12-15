
import java.util.*;

public class SimilarityCalculator {

    public double calculateSimilarity(Set<String> gramsA, Set<String> gramsB) {

        if (gramsA == null || gramsB == null) {
            throw new IllegalArgumentException("Sets cannot be null");
        }

        if (gramsA.isEmpty() && gramsB.isEmpty()) {
            return 100.0;
        }

        Set<String> intersection = new HashSet<>(gramsA);
        intersection.retainAll(gramsB);

        Set<String> union = new HashSet<>(gramsA);
        union.addAll(gramsB);

        return (double) intersection.size() / union.size() * 100;
    }
}
