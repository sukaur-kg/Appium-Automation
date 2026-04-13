package utils.performance;

import driver.DriverManager;
import io.appium.java_client.android.AndroidDriver;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.time.Duration;
import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

    public class PerformanceUtils {

        private static final Logger log = LogManager.getLogger(PerformanceUtils.class);

        private static final Map<String, Instant> activeTimers = new HashMap<>();
        private static final Map<String, Long>    timerResults = new HashMap<>();

        public static void startTimer(String name) {
            activeTimers.put(name, Instant.now());
            log.debug("Timer started:", name);
        }

        /**
         * Stops the named timer.
         * @return elapsed milliseconds, or -1 if timer was never started
         */
        public static long stopTimer(String name) {
            Instant start = activeTimers.remove(name);
            if (start == null) {
                log.warn("Timer '{}' was never started", name);
                return -1;
            }
            long ms = Duration.between(start, Instant.now()).toMillis();
            timerResults.put(name, ms);
            log.info("Timer '{}' = {}ms", name, ms);
            return ms;
        }

        /** Returns the last recorded duration for a timer, or -1 if not found. */
        public static long getLastResult(String name) {
            return timerResults.getOrDefault(name, -1L);
        }

        public static void clearAll() {
            activeTimers.clear();
            timerResults.clear();
        }

        /**
         * Returns CPU usage as a percentage for the app under test.
         */
        public static double getCpuPercent() {
            if (!(DriverManager.getDriver() instanceof AndroidDriver)) return -1;
            try {
                AndroidDriver android = (AndroidDriver) DriverManager.getDriver();
                List<List<Object>> data = android.getPerformanceData(
                        android.getCurrentPackage(), "cpuinfo", 5);

                if (data == null || data.size() < 2) return -1;
                List<Object> headers = data.get(0);
                List<Object> values  = data.get(1);
                int idx = headers.indexOf("user");
                if (idx == -1) idx = 0;

                double cpu = Double.parseDouble(values.get(idx).toString());
                log.info("CPU: {}%", cpu);
                return cpu;
            } catch (Exception e) {
                log.warn("CPU data unavailable: {}", e.getMessage());
                return -1;
            }
        }

        /**
         * Returns total private dirty memory in KB for the app under test.
         */
        public static long getMemoryKb() {
            if (!(DriverManager.getDriver() instanceof AndroidDriver)) return -1;
            try {
                AndroidDriver android = (AndroidDriver) DriverManager.getDriver();
                List<List<Object>> data = android.getPerformanceData(
                        android.getCurrentPackage(), "memoryinfo", 5);
                if (data == null || data.size() < 2) return -1;
                List<Object> headers = data.get(0);
                List<Object> values  = data.get(1);

                int idx = headers.indexOf("totalPrivateDirty");
                if (idx == -1) idx = 0;

                long memory = Long.parseLong(values.get(idx).toString());
                log.info("Memory: {}KB", memory);
                return memory;
            } catch (Exception e) {
                log.warn("Memory data unavailable: {}", e.getMessage());
                return -1;
            }
        }

        public static Map<String, Object> snapshot(String label, FirebaseUtils.CrashResult crash) {
            Map<String, Object> s = new HashMap<>();
            s.put("label", label);
            s.put("cpu_pct", getCpuPercent());
            s.put("memory_kb", getMemoryKb());
            s.put("crashed", crash.crashed);
            s.put("exception", crash.exception);
            s.put("location", crash.location);

            log.info("[snapshot:{}] cpu={}%, mem={}KB, crashed={}",
                    label,
                    s.get("cpu_pct"),
                    s.get("memory_kb"),
                    crash.crashed
            );
            return s;
        }
    }