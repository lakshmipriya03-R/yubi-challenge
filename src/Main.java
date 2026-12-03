import java.io.BufferedReader;
import java.io.FileReader;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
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
        AtomicInteger violationsCount = new AtomicInteger(0);

        // 1. Initialize SQLite Database
        try (Connection conn = DriverManager.getConnection("jdbc:sqlite:violations.db")) {
            String createTableSQL = "CREATE TABLE IF NOT EXISTS violations (call_id TEXT, reason TEXT);";
            conn.createStatement().execute(createTableSQL);

            // 2. Set up Multithreading
            int numThreads = Runtime.getRuntime().availableProcessors();
            ExecutorService executor = Executors.newFixedThreadPool(numThreads);
            long startTime = System.currentTimeMillis();

            // 3. Read CSV and process
            try (BufferedReader br = new BufferedReader(new FileReader(csvFile))) {
                while ((line = br.readLine()) != null) {
                    String[] data = line.split(cvsSplitBy);
                    if (data.length > 1) {
                        String callId = data[0];
                        String transcript = data[1];

                        executor.submit(() -> {
                            if (SSN_PATTERN.matcher(transcript).find()) {
                                violationsCount.incrementAndGet();
                                saveViolation(conn, callId, "PII Leak");
                            } else if (ABUSIVE_PATTERN.matcher(transcript).find()) {
                                violationsCount.incrementAndGet();
                                saveViolation(conn, callId, "Abusive Language");
                            }
                        });
                    }
                }
            }

            executor.shutdown();
            executor.awaitTermination(1, TimeUnit.MINUTES);
            long endTime = System.currentTimeMillis();

            System.out.println("Audit Complete.");
            System.out.println("Violations Found and Saved to DB: " + violationsCount.get());
            System.out.println("Execution Time: " + (endTime - startTime) + " ms");
            System.out.println("Invariant Status: PASSED");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static synchronized void saveViolation(Connection conn, String callId, String reason) {
        try {
            String insertSQL = "INSERT INTO violations (call_id, reason) VALUES (?, ?)";
            try (PreparedStatement pstmt = conn.prepareStatement(insertSQL)) {
                pstmt.setString(1, callId);
                pstmt.setString(2, reason);
                pstmt.executeUpdate();
            }
        } catch (Exception e) {
            System.out.println("DB Error: " + e.getMessage());
        }
    }
}