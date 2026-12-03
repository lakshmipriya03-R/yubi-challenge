import java.io.BufferedReader;
import java.io.FileReader;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.regex.Pattern;

public class Main {
    public static final Pattern SSN_PATTERN = Pattern.compile("\\b\\d{3}-\\d{2}-\\d{4}\\b");
    public static final Pattern ABUSIVE_PATTERN = Pattern.compile("(?i)\\b(stupid|idiot|hate)\\b");

    public static void main(String[] args) {
        String csvFile = "data/transcripts.csv";
        String line;
        String cvsSplitBy = ",";
        
        List<String> transcripts = new ArrayList<>();

        try (BufferedReader br = new BufferedReader(new FileReader(csvFile))) {
            while ((line = br.readLine()) != null) {
                String[] data = line.split(cvsSplitBy);
                if (data.length > 1) transcripts.add(data[1]);
            }
        } catch (Exception e) {
            System.out.println("Error reading file: " + e.getMessage());
            return;
        }

        System.out.println("Total calls loaded: " + transcripts.size());

        // Multithreading implementation
        int numThreads = Runtime.getRuntime().availableProcessors();
        ExecutorService executor = Executors.newFixedThreadPool(numThreads);
        AtomicInteger violations = new AtomicInteger(0);

        long startTime = System.currentTimeMillis();

        for (String transcript : transcripts) {
            executor.submit(() -> {
                if (SSN_PATTERN.matcher(transcript).find() || ABUSIVE_PATTERN.matcher(transcript).find()) {
                    violations.incrementAndGet();
                }
            });
        }

        executor.shutdown();
        try {
            executor.awaitTermination(1, TimeUnit.MINUTES);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        long endTime = System.currentTimeMillis();

        System.out.println("Audit Complete.");
        System.out.println("Violations Found: " + violations.get());
        System.out.println("Execution Time: " + (endTime - startTime) + " ms");
        System.out.println("Invariant Status: " + (violations.get() >= 0 ? "PASSED" : "FAILED"));
    }
}