import java.util.*;

public class Submission {
    private final String teamName;
    private final String sourceCode;

    private int index;                       // position in the similarity matrix
    private volatile List<String> tokens;    // filled in Phase 1
    private volatile Set<String> threeGrams; // filled in Phase 1

    public Submission(String teamName, String sourceCode) {
        this.teamName = teamName;
        this.sourceCode = sourceCode;
    }

    public String getTeamName() {
        return teamName;
    }

    public String getSourceCode() {
        return sourceCode;
    }

    public int getIndex() {
        return index;
    }

    public void setIndex(int index) {
        this.index = index;
    }

    public List<String> getTokens() {
        return tokens;
    }

    public void setTokens(List<String> tokens) {
        this.tokens = tokens;
    }

    public Set<String> getThreeGrams() {
        return threeGrams;
    }

    public void setThreeGrams(Set<String> threeGrams) {
        this.threeGrams = threeGrams;
    }
}
