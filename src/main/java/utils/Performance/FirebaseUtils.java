package utils.Performance;

import driver.DriverManager;
import io.appium.java_client.android.AndroidDriver;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.logging.LogEntry;

import java.util.List;
import java.util.stream.Collectors;

public class FirebaseUtils {

    private static final Logger log = LogManager.getLogger(FirebaseUtils.class);

    public static CrashResult checkForCrash() {
        if (!(DriverManager.getDriver() instanceof AndroidDriver)) {
            log.warn("checkForCrash() is Android-only");
            return new CrashResult(false, "", "", "");
        }
        try {
            List<LogEntry> entries = DriverManager.getDriver()
                    .manage().logs().get("logcat").getAll();
            String fullLogs = entries.stream()
                    .map(LogEntry::getMessage)
                    .collect(Collectors.joining("\n"));

            String lowerLogs = fullLogs.toLowerCase();
            boolean crashed = lowerLogs.contains("fatal exception")
                    || lowerLogs.contains("androidruntime");

            String exception = "";
            String location = "";
            for (String line : fullLogs.split("\n")) {
                if (line.toLowerCase().contains("exception") && exception.isEmpty()) {
                    exception = line.trim();
                }
                if (line.contains(".kt:") || line.contains(".java:")) {
                    location = line.trim();
                    break;
                }
            }
            if (crashed) {
                log.error("CRASH DETECTED\n{}", fullLogs);
            } else {
                log.info("No crash detected in logcat");
            }
            return new CrashResult(crashed, fullLogs, exception, location);
        } catch (Exception e) {
            log.warn("Could not read logcat: {}", e.getMessage());
            return new CrashResult(false, "", "", "");
        }
    }

    public static String getFirebaseCrashlyticsLink() {
        return "https://console.firebase.google.com/project/androidtraining-5b90c/crashlytics/app/android:com.rohanbhagat.androidtraining/issues";
    }

    public static class CrashResult {
        public final boolean crashed;
        public final String stackTrace;
        public final String exception;
        public final String location;

        public CrashResult(boolean crashed, String stackTrace, String exception, String location) {
            this.crashed = crashed;
            this.stackTrace = stackTrace;
            this.exception = exception;
            this.location = location;
        }

        @Override
        public String toString() {
            return crashed
                    ? "CRASHED\n" + stackTrace
                    : "No crash";
        }
    }

    public static boolean checkForANR() {
        if (!(DriverManager.getDriver() instanceof AndroidDriver)) {
            log.warn("checkForANR() is Android-only");
            return false;
        }
        try {
            List<LogEntry> entries = DriverManager.getDriver()
                    .manage().logs().get("logcat").getAll();

            String fullLogs = entries.stream()
                    .map(LogEntry::getMessage)
                    .collect(Collectors.joining("\n"));

            String lowerLogs = fullLogs.toLowerCase();

            boolean anrDetected = lowerLogs.contains("anr in")
                    || lowerLogs.contains("input dispatching timed out");

            if (anrDetected) {
                log.error("ANR DETECTED\n{}", fullLogs);
            } else {
                log.info("No ANR detected");
            }

            return anrDetected;

        } catch (Exception e) {
            log.warn("Could not read logcat for ANR: {}", e.getMessage());
            return false;
        }
    }
}