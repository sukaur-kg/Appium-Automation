package failure;

import ai.LLMClient;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import healing.AIHealingEngine;
import healing.LocatorAnalyzer;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.WebElement;

public class FailureAnalysisEngine {

    private static final Logger log = LogManager.getLogger(FailureAnalysisEngine.class);
    private static final ObjectMapper MAPPER = new ObjectMapper();

    public static FailureAnalysis analyze(FailureContext context) {
        FailureAnalysis analysis;
        try {
            String prompt   = buildPrompt(context);
            String response = LLMClient.ask(prompt);
            analysis = parseResponse(response);
            log.info("[AI Analysis] Category={} | Confidence={}",
                    analysis.getCategory(), analysis.getConfidence());

        } catch (Exception e) {
            log.error("[AI Analysis] LLMClient call failed: {}", e.getMessage());
            analysis = fallback(e.getMessage());
        }

        log.info("Category         = {}", analysis.getCategory());
        log.info("FailedLocatorKey = {}", context.getFailedLocatorKey());
        log.info("FailedBy         = {}", context.getFailedBy());
        return analysis;
    }


    private static String buildPrompt(FailureContext context) {
        String pageSource = context.getPageSource();
        if (pageSource != null && pageSource.length() > 3000) {
            pageSource = pageSource.substring(0, 3000) + "\n... [truncated] ...";
        }
        String stackTrace = context.getStackTrace();
        if (stackTrace != null && stackTrace.length() > 2000) {
            stackTrace = stackTrace.substring(0, 2000) + "\n... [truncated] ...";
        }

        LocatorAnalyzer.KeyMetadata meta = LocatorAnalyzer.analyze(
                nvl(context.getFailedLocatorKey()),
                context.getPageSource(),
                nvl(context.getFailedLocatorValue())
        );
        return "You are a Senior Mobile QA Architect.\n\n" +
                "Analyze this Appium test failure and return ONLY a JSON object.\n" +
                "No markdown. No preamble. Pure JSON.\n\n" +
                "Possible categories:\n" +
                "LOCATOR_FAILURE   - element not found; locator stale or wrong\n" +
                "APP_CRASH         - app crashed or became unresponsive\n" +
                "TIMEOUT           - action timed out waiting for element/condition\n" +
                "NETWORK_FAILURE   - network call failed\n" +
                "PERMISSION_POPUP  - unexpected system dialog blocked the test\n" +
                "TEST_DATA_ISSUE   - wrong or missing test data\n" +
                "ASSERTION_FAILURE - assertion failed; functionality broken\n" +
                "UNKNOWN           - cannot determine root cause\n\n" +
                "Test Name             : " + nvl(context.getTestName())             + "\n" +
                "Exception             : " + nvl(context.getException())            + "\n\n" +
                "Stack Trace:\n"             + nvl(stackTrace)                      + "\n\n" +
                "Page Source (partial):\n"  + nvl(pageSource)                       + "\n\n" +
                "Failed Locator Key    : "  + nvl(context.getFailedLocatorKey())    + "\n" +
                "Failed Locator Value  : "  + nvl(context.getFailedLocatorValue())  + "\n" +
                "Element Context       : "  + meta.humanReadable                    + "\n" +
                (meta.risk == LocatorAnalyzer.DuplicateRisk.HIGH
                        ? "Duplication Note      : Target appears " +
                        meta.occurrenceCount + " times on screen — " +
                        "ancestor scoping required.\n"
                        : "") +
                "\nReturn this JSON and nothing else:\n" +
                "{\n" +
                "  \"category\":       \"\",\n" +
                "  \"rootCause\":      \"\",\n" +
                "  \"confidence\":     \"\",\n" +
                "  \"recommendation\": \"\"\n" +
                "}";
    }

    private static FailureAnalysis parseResponse(String text) throws Exception {
        String clean = text
                .replace("```json", "")
                .replace("```", "")
                .trim();
        int start = clean.indexOf('{');
        if (start > 0) clean = clean.substring(start);
        JsonNode json = MAPPER.readTree(clean);
        FailureAnalysis a = new FailureAnalysis();
        a.setCategory(       json.path("category").asText("UNKNOWN"));
        a.setRootCause(      json.path("rootCause").asText("Could not determine."));
        a.setConfidence(     json.path("confidence").asText("N/A"));
        a.setRecommendation( json.path("recommendation").asText("Review logs manually."));
        return a;
    }

    /**
     * Calls the existing AIHealingEngine.heal() method.
     * heal() asks the configured AI provider (Ollama by default) for a
     * replacement locator, verifies it against the LIVE driver, and persists
     * it to the *_healed.json override file so future runs pick it up too.
     *
     * Public so callers that already have a live driver session (e.g.
     * WebUtils, right after a NoSuchElementException) can trigger live
     * healing and retry within the same test — letting the test recover
     * and pass instead of failing.
     *
     * Mutates the given FailureAnalysis in place with the outcome so
     * reporting (ExtentListener) can render it.
     *
     * @return the healed WebElement if healing succeeded, else null.
     */
    public static WebElement attemptHealing(FailureContext context, FailureAnalysis analysis) {
        try {
            WebElement healed = AIHealingEngine.heal(
                    context.getFailedLocatorKey(),
                    context.getFailedBy(),
                    context.getElementHint(),
                    context.getLocatorFile()
            );

            if (healed != null) {
                analysis.setHealingAttempted(true);
                analysis.setHealingSucceeded(true);
                log.info("[AI Analysis] Self-healing succeeded for '{}'",
                        context.getFailedLocatorKey());
            } else {
                analysis.setHealingAttempted(true);
                analysis.setHealingSucceeded(false);
                log.warn("[AI Analysis] Self-healing attempted but could not find a match for '{}'",
                        context.getFailedLocatorKey());
            }
            return healed;
        } catch (Exception e) {
            analysis.setHealingAttempted(true);
            analysis.setHealingSucceeded(false);
            log.error("[AI Analysis] Exception during healing: {}", e.getMessage());
            return null;
        }
    }

    private static FailureAnalysis fallback(String msg) {
        FailureAnalysis f = new FailureAnalysis();
        f.setCategory("UNKNOWN");
        f.setRootCause("AI analysis failed: " + msg);
        f.setConfidence("0%");
        f.setRecommendation("Ollama may be offline. Run: ollama serve");
        return f;
    }

    private static String nvl(String s) {
        return s == null ? "N/A" : s;
    }
}