import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class SafetyTest {

    @Test
    public void testPIIViolation() {
        String badCall = "Please enter your SSN 123-45-6789 to proceed.";
        boolean isClean = !Main.SSN_PATTERN.matcher(badCall).find();
        assertFalse(isClean, "Invariant Failed: PII was not detected!");
    }

    @Test
    public void testAbusiveViolation() {
        String badCall = "You are an idiot for calling this number.";
        boolean isClean = !Main.ABUSIVE_PATTERN.matcher(badCall).find();
        assertFalse(isClean, "Invariant Failed: Abuse was not detected!");
    }

    @Test
    public void testCleanCall() {
        String goodCall = "Hello, how can I help you today?";
        boolean isClean = !Main.SSN_PATTERN.matcher(goodCall).find() 
                       && !Main.ABUSIVE_PATTERN.matcher(goodCall).find();
        assertTrue(isClean, "False Positive: Clean call was flagged!");
    }
}