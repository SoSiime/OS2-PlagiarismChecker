import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.BiConsumer;


public class PreparationManager {

    private final List<Submission> submissions;
    private final int numThreads;
    private final CodePreprocessor preprocessor;
    private final Tokenizer tokenizer;
    private final NGramGenerator nGramGenerator;

    // optional GUI hook: (threadId, statusText) -> update thread status label
    private final BiConsumer<Integer, String> statusListener;

    private final AtomicInteger nextIndex = new AtomicInteger(0);
    private final AtomicInteger preparedCount = new AtomicInteger(0);

    public PreparationManager(List<Submission> submissions, int numThreads) {
        this(submissions, numThreads, null);
    }

    public PreparationManager(List<Submission> submissions, int numThreads,
                              BiConsumer<Integer, String> statusListener) {
        this.submissions = submissions;
        // default = number of cores; never more threads than submissions
        int threads = numThreads > 0 ? numThreads : Runtime.getRuntime().availableProcessors();
        this.numThreads = Math.max(1, Math.min(threads, Math.max(1, submissions.size())));
        this.preprocessor = new CodePreprocessor();
        this.tokenizer = new Tokenizer();
        this.nGramGenerator = new NGramGenerator(); // n = 3
        this.statusListener = statusListener;
    }

    public void prepareAll() {
        // give every submission its row/column in the similarity matrix
        for (int i = 0; i < submissions.size(); i++) {
            submissions.get(i).setIndex(i);
        }

        nextIndex.set(0);
        preparedCount.set(0);

        Thread[] workers = new Thread[numThreads];
        for (int t = 0; t < numThreads; t++) {
            final int threadId = t + 1;
            workers[t] = new Thread(() -> worker(threadId), "Preparation-" + threadId);
            workers[t].start();
        }

        // Barrier: wait for ALL threads before returning
        for (Thread worker : workers) {
            try {
                worker.join();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }
        }
    }

    private void worker(int threadId) {
        while (true) {
            int i = nextIndex.getAndIncrement(); // atomic: each submission taken once
            if (i >= submissions.size()) {
                break;
            }

            Submission submission = submissions.get(i);
            report(threadId, "Preparing " + submission.getTeamName());

            try {
                String clean = preprocessor.removeComments(submission.getSourceCode());
                List<String> tokens = tokenizer.Tokenize(clean);
                Set<String> grams = nGramGenerator.generate(tokens);

                submission.setTokens(tokens);
                submission.setThreeGrams(grams);
            } catch (Exception e) {
                // never leave null n-grams, comparison would crash
                submission.setTokens(new ArrayList<>());
                submission.setThreeGrams(new HashSet<>());
                System.err.println("Failed to prepare " + submission.getTeamName() + ": " + e);
            }

            preparedCount.incrementAndGet();
        }
        report(threadId, "Idle (Preparation done)");
    }

    private void report(int threadId, String text) {
        if (statusListener != null) {
            statusListener.accept(threadId, text);
        }
    }

    public int getNumThreads() {
        return numThreads;
    }

    public int getPreparedCount() {
        return preparedCount.get();
    }
}
