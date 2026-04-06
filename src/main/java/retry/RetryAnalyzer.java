package retry;

import base.ConfigReader;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.IRetryAnalyzer;
import org.testng.ITestResult;

/**
 * Retries a failed test up to retry.max.count times (from config.properties).
 *
 * NEW: Mobile tests are inherently flakier than web tests due to device
 * variability, animation timing, and network conditions. A retry analyser
 * silently re-runs a failed test before marking it as failed in the report,
 * distinguishing genuine failures from transient infrastructure noise.
 *
 * Usage: add retryAnalyzer = RetryAnalyzer.class to each @Test annotation:
 *
 *   @Test(retryAnalyzer = RetryAnalyzer.class)
 *   public void myTest() { ... }
 */
public class RetryAnalyzer implements IRetryAnalyzer {

    private static final Logger log = LogManager.getLogger(RetryAnalyzer.class);

    private int retryCount = 0;

    private static final int MAX_RETRIES;

    static {
        String raw = ConfigReader.get("retry.max.count");
        MAX_RETRIES = (raw != null && !raw.isBlank()) ? Integer.parseInt(raw.trim()) : 2;
    }

    @Override
    public boolean retry(ITestResult result) {
        if (retryCount < MAX_RETRIES) {
            retryCount++;
            log.warn("Retrying test '{}' — attempt {}/{}",
                    result.getMethod().getMethodName(), retryCount, MAX_RETRIES);
            return true;
        }
        return false;
    }
}