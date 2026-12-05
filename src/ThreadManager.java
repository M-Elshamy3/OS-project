import java.util.*;
import java.util.concurrent.*;

public class ThreadManager {

    public interface ProgressListener {
        void onSubmissionPrepared(int index, String teamName);
        void onComparisonDone(int indexA, int indexB, double similarity);
        void onThreadStatus(int threadId, String status);
        void onPhaseComplete(int phase);
        void onAllComplete(long executionTimeMs);
    }

    private final List<Submission> submissions;
    private final int numThreads;
    private final double threshold;
    private final double[][] similarityMatrix;
    private final List<String[]> suspiciousPairs = new ArrayList<>();
    private final ProgressListener listener;
    private final CodePreprocessor preprocessor = new CodePreprocessor();
    private final SimilarityCalculator calculator = new SimilarityCalculator();
    private final SubmissionManager submissionManager = new SubmissionManager();
    private final ConcurrentLinkedQueue<int[]> pairQueue = new ConcurrentLinkedQueue<>();
    private final Object matrixLock = new Object();
    private final Object suspiciousLock = new Object();

    public ThreadManager(List<Submission> submissions, int numThreads, double threshold, ProgressListener listener) {
        this.submissions = submissions;
        this.numThreads = numThreads;
        this.threshold = threshold;
        this.listener = listener;
        int n = submissions.size();
        this.similarityMatrix = new double[n][n];
        for (int i = 0; i < n; i++) similarityMatrix[i][i] = 100.0;
    }

    public void start() {
        new Thread(this::run, "PlagiarismChecker-Main").start();
    }

    public double[][] getSimilarityMatrix() {
        return similarityMatrix;
    }

    public List<String[]> getSuspiciousPairs() {
        synchronized (suspiciousLock) {
            return new ArrayList<>(suspiciousPairs);
        }
    }

    private void run() {
        long startTime = System.currentTimeMillis();
        try {
            executePhase1();
            executePhase2();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        listener.onAllComplete(System.currentTimeMillis() - startTime);
    }

    private void executePhase1() throws InterruptedException {
        int n = submissions.size();
        CountDownLatch latch = new CountDownLatch(n);
        ExecutorService pool = Executors.newFixedThreadPool(numThreads);

        for (int i = 0; i < n; i++) {
            final int index = i;
            pool.submit(() -> {
                int threadId = getThreadId();
                String teamName = submissions.get(index).getTeamName();
                listener.onThreadStatus(threadId, "Preparing " + teamName);

                Submission sub = submissions.get(index);
                List<String> tokens = preprocessor.preprocess(sub.getRawCode());
                Set<String> ngrams = calculator.generateNGrams(tokens);
                sub.setTokens(tokens);
                sub.setNgrams(ngrams);
                sub.setPrepared(true);

                listener.onSubmissionPrepared(index, teamName);
                listener.onThreadStatus(threadId, "Idle");
                latch.countDown();
            });
        }

        latch.await();
        pool.shutdown();
        listener.onPhaseComplete(1);
    }

    private void executePhase2() throws InterruptedException {
        List<int[]> allPairs = submissionManager.generateAllPairs(submissions.size());
        pairQueue.addAll(allPairs);

        CountDownLatch latch = new CountDownLatch(allPairs.size());
        ExecutorService pool = Executors.newFixedThreadPool(numThreads);

        for (int t = 0; t < numThreads; t++) {
            final int threadId = t + 1;
            pool.submit(() -> {
                int processed = 0;
                int[] pair;
                while ((pair = pairQueue.poll()) != null) {
                    int a = pair[0], b = pair[1];
                    String nameA = submissions.get(a).getTeamName();
                    String nameB = submissions.get(b).getTeamName();
                    listener.onThreadStatus(threadId, "Comparing " + nameA + " vs " + nameB);

                    double sim = calculator.calculateSimilarity(
                            submissions.get(a).getNgrams(), submissions.get(b).getNgrams());

                    try { Thread.sleep(20); } catch (InterruptedException ignored) {}

                    synchronized (matrixLock) {
                        similarityMatrix[a][b] = sim;
                        similarityMatrix[b][a] = sim;
                    }

                    if (sim >= threshold) {
                        synchronized (suspiciousLock) {
                            suspiciousPairs.add(new String[]{nameA, nameB, String.format("%.2f", sim)});
                        }
                    }

                    processed++;
                    listener.onComparisonDone(a, b, sim);
                    latch.countDown();
                }
                listener.onThreadStatus(threadId, "Done (" + processed + " pairs)");
            });
        }

        latch.await();
        pool.shutdown();
        listener.onPhaseComplete(2);
    }

    private int getThreadId() {
        String name = Thread.currentThread().getName();
        int lastDash = name.lastIndexOf('-');
        if (lastDash >= 0) {
            try { return Integer.parseInt(name.substring(lastDash + 1)); }
            catch (NumberFormatException ignored) {}
        }
        return (int) (Thread.currentThread().getId() % 100);
    }
}
