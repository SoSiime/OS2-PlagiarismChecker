import java.util.*;

public class NGramGenerator {

    public static final int DEFAULT_N = 3;
    private static final String SEPARATOR = "\u0001";

    private final int n;

    public NGramGenerator() {
        this(DEFAULT_N);
    }

    public NGramGenerator(int n) {
        if (n <= 0) {
            throw new IllegalArgumentException("n must be positive, got: " + n);
        }
        this.n = n;
    }

    public int getN() {
        return n;
    }

    public Set<String> generate(List<String> tokens) {
        Set<String> nGrams = new HashSet<>();

        if (tokens == null || tokens.size() < n) {
            return nGrams;
        }

        for (int i = 0; i <= tokens.size() - n; i++) {
            nGrams.add(String.join(SEPARATOR, tokens.subList(i, i + n)));
        }

        return nGrams;
    }

    public static String toReadable(String nGram) {
        return nGram.replace(SEPARATOR, " ");
    }
}
