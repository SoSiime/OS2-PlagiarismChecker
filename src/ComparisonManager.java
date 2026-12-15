import java.util.*;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicInteger;

public class ComparisonManager {
    private final List<Submission> submissions;
    private final int numThreads;
    private final double threshold;
    private final SimilarityCalculator similarityCalculator;
    private final PlagiarismCheckerGUI gui;

    private final Queue<ComparisonPair> sharedQueue = new LinkedList<>();
    private final double[][] similarityMatrix;
    private final List<ComparisonPair> suspiciousPairs = new ArrayList<>();
    private final AtomicInteger completedPairs = new AtomicInteger(0);

    public ComparisonManager(List<Submission> submissions, int numThreads, double threshold,
                             SimilarityCalculator similarityCalculator, PlagiarismCheckerGUI gui) {
        this.submissions = submissions;
        this.numThreads = numThreads;
        this.threshold = threshold;
        this.similarityCalculator = similarityCalculator;
        this.gui = gui;

        int n = submissions.size();
        this.similarityMatrix = new double[n][n];
        for (int i = 0; i < n; i++) {
            similarityMatrix[i][i] = 100.0;
        }
    }

    public void compareAll() {
        int n = submissions.size();

        synchronized (sharedQueue) {
            for (int i = 0; i < n; i++) {
                for (int j = i + 1; j < n; j++) {
                    sharedQueue.add(new ComparisonPair(submissions.get(i), submissions.get(j)));
                }
            }
        }

        int totalPairs = sharedQueue.size();
        gui.initProgressBar(totalPairs);

        CountDownLatch latch = new CountDownLatch(numThreads);

        for (int t = 0; t < numThreads; t++) {
            final int threadId = t + 1;
            new Thread(() -> {
                while (true) {
                    ComparisonPair pair;
                    synchronized (sharedQueue) {
                        pair = sharedQueue.poll();
                    }
                    if (pair == null) break;

                    gui.updateThreadStatus(threadId, "Comparing " + pair.subA.getTeamName() + " vs " + pair.subB.getTeamName());

                    double sim = similarityCalculator.calculateSimilarity(
                            pair.subA.getThreeGrams(),
                            pair.subB.getThreeGrams()
                    );
                    pair.similarity = sim;

                    List<ComparisonPair> snapshot;
                    synchronized (this) {
                        similarityMatrix[pair.subA.getIndex()][pair.subB.getIndex()] = sim;
                        similarityMatrix[pair.subB.getIndex()][pair.subA.getIndex()] = sim;

                        if (sim >= threshold) {
                            suspiciousPairs.add(pair);
                            Collections.sort(suspiciousPairs);
                        }
                        snapshot = new ArrayList<>(suspiciousPairs);
                    }

                    int done = completedPairs.incrementAndGet();
                    gui.onPairCompared(pair.subA.getIndex(), pair.subB.getIndex(), sim, done, snapshot);

                    try {
                        Thread.sleep(40);
                    } catch (InterruptedException ignored) {
                    }
                }
                gui.updateThreadStatus(threadId, "Idle (Done)");
                latch.countDown();
            }).start();
        }

        try {
            latch.await();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    public double[][] getSimilarityMatrix() {
        return similarityMatrix;
    }
}
