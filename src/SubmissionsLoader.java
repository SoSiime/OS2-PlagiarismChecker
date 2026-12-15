import java.io.IOException;
import java.nio.file.*;
import java.util.*;

public class SubmissionsLoader {

    public List<Submission> loadSubmissions(String directory)
            throws IOException {

        List<Submission> submissions = new ArrayList<>();
        Path root = Paths.get(directory);

        // Check whether the directory exists
        if (!Files.isDirectory(root)) {
            throw new IllegalArgumentException(
                    "Invalid directory: " + directory);
        }

        // Get all team directories (sorted naturally: Team2 before Team10)
        List<Path> teamDirs = new ArrayList<>();
        try (DirectoryStream<Path> teams = Files.newDirectoryStream(root)) {
            for (Path p : teams) {
                if (Files.isDirectory(p)) {
                    teamDirs.add(p);
                }
            }
        }
        teamDirs.sort((a, b) -> naturalCompare(a.getFileName().toString(), b.getFileName().toString()));

        {
            for (Path teamDir : teamDirs) {

                if (!Files.isDirectory(teamDir)) {
                    continue;
                }

                String teamName = teamDir.getFileName().toString();

                StringBuilder combinedCode = new StringBuilder();

                // Find all Java files belonging to this team
                List<Path> files = new ArrayList<>();
                try (DirectoryStream<Path> javaFiles = Files.newDirectoryStream(teamDir, "*.java")) {
                    for (Path javaFile : javaFiles) {
                        files.add(javaFile);
                    }
                }
                Collections.sort(files);
                for (Path javaFile : files) {
                    String code = Files.readString(javaFile);
                    combinedCode.append(code);
                    combinedCode.append("\n");
                }
                if (combinedCode.length() == 0) {
                    continue;
                }

                // Create one submission for the entire team
                Submission submission = new Submission(
                        teamName,
                        combinedCode.toString());

                submissions.add(submission);
            }
        }

        return submissions;
    }

    /** Compares strings so that "Team2" < "Team10" (digit runs compared numerically). */
    static int naturalCompare(String a, String b) {
        int i = 0, j = 0;
        while (i < a.length() && j < b.length()) {
            char ca = a.charAt(i), cb = b.charAt(j);
            if (Character.isDigit(ca) && Character.isDigit(cb)) {
                int si = i, sj = j;
                while (i < a.length() && Character.isDigit(a.charAt(i))) i++;
                while (j < b.length() && Character.isDigit(b.charAt(j))) j++;
                java.math.BigInteger na = new java.math.BigInteger(a.substring(si, i));
                java.math.BigInteger nb = new java.math.BigInteger(b.substring(sj, j));
                int c = na.compareTo(nb);
                if (c != 0) return c;
            } else {
                int c = Character.compare(Character.toLowerCase(ca), Character.toLowerCase(cb));
                if (c != 0) return c;
                i++;
                j++;
            }
        }
        return Integer.compare(a.length() - i, b.length() - j);
    }
}
