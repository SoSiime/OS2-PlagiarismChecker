/**
 * One unit of work in Phase 2: a pair of submissions to compare.
 * Natural ordering = highest similarity first (used to sort the suspicious list).
 */
public class ComparisonPair implements Comparable<ComparisonPair> {
    public final Submission subA;
    public final Submission subB;
    public volatile double similarity;

    public ComparisonPair(Submission subA, Submission subB) {
        this.subA = subA;
        this.subB = subB;
    }

    @Override
    public int compareTo(ComparisonPair other) {
        int c = Double.compare(other.similarity, this.similarity); // descending
        if (c != 0) return c;
        c = Integer.compare(this.subA.getIndex(), other.subA.getIndex());
        if (c != 0) return c;
        return Integer.compare(this.subB.getIndex(), other.subB.getIndex());
    }
}
