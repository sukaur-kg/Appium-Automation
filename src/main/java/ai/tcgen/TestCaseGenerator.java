package ai.tcgen;

import ai.LLMClient;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import driver.DriverManager;
import io.appium.java_client.android.AndroidDriver;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import utils.functional.GestureUtils;
import utils.functional.WebUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * Core AI engine for test case generation.
 *
 * Flow:
 *  1. Capture live page source from Appium driver
 *  2. ScreenAnalyzer condenses and extracts context (no LLM)
 *  3. Build a structured prompt with screen context
 *  4. Call LLM → get JSON test cases back
 *  5. Parse into List<TestCase>
 *
 * Usage:
 *   List<TestCase> cases = TestCaseGenerator.generateForCurrentScreen();
 */
public class TestCaseGenerator {

    private static final Logger log = LogManager.getLogger(TestCaseGenerator.class);
    private static final ObjectMapper MAPPER = new ObjectMapper();
    private static int tcCounter = 1; // global TC ID counter per session

    // ── Public API ────────────────────────────────────────────────────────────

    /**
     * Generates test cases for whatever screen the app is currently on.
     * Requires a live Appium driver session.
     *
     * @return list of AI-generated test cases, empty list on failure
     */
    public static List<TestCase> generateForCurrentScreen() {
        try {
            String pageSource = DriverManager.getDriver().getPageSource();
            String platform   = resolvePlatform();
            return generate(pageSource, platform, null);
        } catch (Exception e) {
            log.error("[TCGen] Failed to generate test cases: {}", e.getMessage());
            return new ArrayList<>();
        }
    }

    /**
     * Generates test cases for a specific screen name context.
     * screenHint is optional — e.g. "Products Screen" — helps the LLM
     * understand context beyond what the XML shows.
     */
    public static List<TestCase> generateForCurrentScreen(String screenHint) {
        try {
            String pageSource = DriverManager.getDriver().getPageSource();
            GestureUtils.scrollToBottom();

            String platform   = resolvePlatform();
            return generate(pageSource, platform, screenHint);
        } catch (Exception e) {
            log.error("[TCGen] Failed to generate test cases: {}", e.getMessage());
            return new ArrayList<>();
        }
    }

    /**
     * Generates test cases from a raw page source string.
     * Useful for testing without a live device.
     */
    public static List<TestCase> generateFromPageSource(String pageSource,
                                                        String platform,
                                                        String screenHint) {
        return generate(pageSource, platform, screenHint);
    }

    // Core Generation

    private static List<TestCase> generate(String pageSource,
                                           String platform,
                                           String screenHint) {
        log.info("[TCGen] Analyzing screen and generating test cases...");
        ScreenAnalyzer.ScreenContext ctx = ScreenAnalyzer.analyze(pageSource, platform);
        String screenName = (screenHint != null && !screenHint.isBlank())
                ? screenHint
                : ctx.screenName;
        log.info("[TCGen] Screen identified: '{}' | Elements: {} interactive, {} text",
                screenName,
                ctx.interactiveElements.size(),
                ctx.textElements.size());
        String prompt = buildPrompt(ctx, screenName);
        log.info("[TCGen] Calling LLM for test case generation...");
        String rawResponse = LLMClient.ask(prompt);
        List<TestCase> testCases = parseResponse(rawResponse, screenName);
        log.info("[TCGen] Generated {} test cases for '{}'",
                testCases.size(), screenName);
        return testCases;
    }

    private static String buildPrompt(ScreenAnalyzer.ScreenContext ctx,
                                      String screenName) {

        String interactiveList = ctx.interactiveElements.isEmpty()
                ? "None detected"
                : "- " + String.join("\n- ", ctx.interactiveElements);

        String textList = ctx.textElements.isEmpty()
                ? "None detected"
                : "- " + String.join("\n- ", ctx.textElements);

        return
                "You are a Senior QA Engineer.\n" +
                        "Your task is to generate test cases for ONE specific mobile screen.\n\n" +
                        "SCREEN NAME : " + screenName + "\n" +
                        "PLATFORM    : " + ctx.platform.toUpperCase() + "\n\n" +
                        "INTERACTIVE ELEMENTS ON THIS SCREEN:\n" +
                        interactiveList + "\n\n" +
                        "VISIBLE TEXT ON THIS SCREEN:\n" +
                        textList + "\n\n" +
                        "SCREEN XML:\n" +
                        ctx.condensedSource + "\n\n" +

                        // ── Hard constraint — placed BEFORE the task ───────────────────
                        "⚠ STRICT RULE: Generate test cases ONLY for what you see in the\n" +
                        "SCREEN XML above. Do NOT invent elements, screens, or flows that\n" +
                        "are not present in this XML. Every 'element' field in your response\n" +
                        "must match something visible in the XML above.\n\n" +

                        // ── Task with screen name repeated ─────────────────────────────
                        "TASK: Generate test cases for the " + screenName + " only.\n\n" +
                        "CATEGORIES (generate at least 2 per category):\n" +
                        "  POSITIVE     - valid inputs, expected happy paths\n" +
                        "  NEGATIVE     - invalid inputs, missing data, wrong values\n" +
                        "  EDGE_CASE    - boundary values, special characters, max length\n" +
                        "  ACCESSIBILITY- missing content-desc, small touch targets,\n" +
                        "                 screen reader behaviour\n\n" +
                        "PRIORITY RULES:\n" +
                        "  HIGH   - core functionality (add to cart, checkout, login)\n" +
                        "  MEDIUM - navigation, filtering, sorting\n" +
                        "  LOW    - cosmetic, accessibility, edge cases\n\n" +

                        "EACH TEST CASE MUST:\n" +
                        "  - Reference a specific element from the XML above\n" +
                        "  - Have concrete, actionable steps (not vague)\n" +
                        "  - Be relevant to the " + screenName + " only\n\n" +

                        // ── Schema only — no content example ──────────────────────────
                        "Return ONLY a JSON array. No markdown. No preamble. Pure JSON:\n" +
                        "[\n" +
                        "  {\n" +
                        "    \"title\": \"<test case title>\",\n" +
                        "    \"category\": \"<POSITIVE|NEGATIVE|EDGE_CASE|ACCESSIBILITY>\",\n" +
                        "    \"priority\": \"<HIGH|MEDIUM|LOW>\",\n" +
                        "    \"precondition\": \"<precondition for this test>\",\n" +
                        "    \"steps\": [\"<step 1>\", \"<step 2>\", \"<step 3>\"],\n" +
                        "    \"expected\": \"<expected result>\",\n" +
                        "    \"element\": \"<element name from the XML above>\"\n" +
                        "  }\n" +
                        "]";
    }
//    private static List<TestCase> parseResponse(String rawResponse,
//                                                String screenName) {
//        List<TestCase> testCases = new ArrayList<>();
//        // ... existing parse logic ...
//
//        // ✅ NEW: Post-generation guard
//        // Drop any TC that references elements clearly from a different screen
//        List<String> offScreenKeywords = List.of(
//                "login button", "username field", "password field",
//                "sign in", "forgot password"
//        );
//
//        // Only apply the guard if the current screen is NOT the login screen
//        boolean isLoginScreen = screenName.toLowerCase().contains("login");
//
//        if (!isLoginScreen) {
//            testCases = testCases.stream()
//                    .filter(tc -> {
//                        String titleLower   = tc.getTitle().toLowerCase();
//                        String elementLower = tc.getElement().toLowerCase();
//                        boolean isOffScreen = offScreenKeywords.stream()
//                                .anyMatch(kw -> titleLower.contains(kw)
//                                        || elementLower.contains(kw));
//                        if (isOffScreen) {
//                            log.warn("[TCGen] Dropped hallucinated TC: '{}'" +
//                                            " (off-screen element for {})",
//                                    tc.getTitle(), screenName);
//                        }
//                        return !isOffScreen;
//                    })
//                    .collect(Collectors.toList());
//        }
//
//        return testCases;
//    }
//    // ── Helpers ───────────────────────────────────────────────────────────────

    private static List<TestCase> parseResponse(String rawResponse,
                                                String screenName) {
        List<TestCase> testCases = new ArrayList<>();

        try {
            // Step 1: Clean up LLM response — strip markdown fences if present
            String clean = rawResponse.trim()
                    .replaceAll("(?s)```json\\s*", "")
                    .replaceAll("(?s)```\\s*", "")
                    .trim();

            // Step 2: Find the JSON array start — LLM sometimes adds preamble
            int arrayStart = clean.indexOf('[');
            int arrayEnd   = clean.lastIndexOf(']');

            if (arrayStart == -1 || arrayEnd == -1 || arrayEnd < arrayStart) {
                log.error("[TCGen] No JSON array found in LLM response.");
                log.debug("[TCGen] Raw response was:\n{}", rawResponse);
                return testCases;
            }

            clean = clean.substring(arrayStart, arrayEnd + 1);

            // Step 3: Parse JSON array
            JsonNode array = MAPPER.readTree(clean);

            if (!array.isArray()) {
                log.error("[TCGen] LLM response is not a JSON array.");
                return testCases;
            }

            // Step 4: Map each JSON node to a TestCase object
            for (JsonNode node : array) {
                try {
                    TestCase tc = new TestCase();
                    tc.setId(String.format("TC_%03d", tcCounter++));
                    tc.setTitle(node.path("title").asText("").trim());
                    tc.setCategory(node.path("category").asText("POSITIVE")
                            .trim().toUpperCase());
                    tc.setPriority(node.path("priority").asText("MEDIUM")
                            .trim().toUpperCase());
                    tc.setPrecondition(node.path("precondition").asText("").trim());
                    tc.setExpected(node.path("expected").asText("").trim());
                    tc.setElement(node.path("element").asText("").trim());
                    tc.setScreenName(screenName);

                    // Parse steps array
                    List<String> steps = new ArrayList<>();
                    JsonNode stepsNode = node.path("steps");
                    if (stepsNode.isArray()) {
                        for (JsonNode step : stepsNode) {
                            String s = step.asText().trim();
                            if (!s.isEmpty()) steps.add(s);
                        }
                    }
                    tc.setSteps(steps);

                    // Only add if title is present — minimum valid TC
                    if (!tc.getTitle().isEmpty()) {
                        testCases.add(tc);
                        log.debug("[TCGen] Parsed: [{}][{}] {}",
                                tc.getCategory(), tc.getPriority(), tc.getTitle());
                    }

                } catch (Exception nodeEx) {
                    log.warn("[TCGen] Skipped one malformed TC node: {}",
                            nodeEx.getMessage());
                }
            }

            log.info("[TCGen] Parsed {} test cases for screen '{}'",
                    testCases.size(), screenName);

            // Step 5: Post-generation guard — drop hallucinated off-screen TCs
            testCases = filterOffScreen(testCases, screenName);

        } catch (Exception e) {
            log.error("[TCGen] Failed to parse LLM response: {}", e.getMessage());
            log.debug("[TCGen] Raw response was:\n{}", rawResponse);
        }

        return testCases;
    }

    /**
     * Drops test cases that reference elements clearly from a different screen.
     * Only fires when the current screen is NOT the login screen.
     */
    private static List<TestCase> filterOffScreen(List<TestCase> testCases,
                                                  String screenName) {
        boolean isLoginScreen = screenName.toLowerCase().contains("login");
        if (isLoginScreen) return testCases; // No filtering needed on login screen

        List<String> offScreenKeywords = List.of(
                "login button", "username field", "password field",
                "sign in", "forgot password", "sign up"
        );

        List<TestCase> filtered = testCases.stream()
                .filter(tc -> {
                    String titleLower   = tc.getTitle().toLowerCase();
                    String elementLower = tc.getElement().toLowerCase();
                    boolean isOffScreen = offScreenKeywords.stream()
                            .anyMatch(kw -> titleLower.contains(kw)
                                    || elementLower.contains(kw));
                    if (isOffScreen) {
                        log.warn("[TCGen] Dropped hallucinated TC '{}' " +
                                        "(off-screen element on {})",
                                tc.getTitle(), screenName);
                    }
                    return !isOffScreen;
                })
                .collect(Collectors.toList());

        if (filtered.size() < testCases.size()) {
            log.info("[TCGen] Filtered {} hallucinated TCs. Kept {}/{}",
                    testCases.size() - filtered.size(),
                    filtered.size(), testCases.size());
        }

        return filtered;
    }
    private static String resolvePlatform() {
        return (DriverManager.getDriver() instanceof AndroidDriver)
                ? "android"
                : "ios";
    }

    /** Resets the TC counter — call between test runs if needed. */
    public static void resetCounter() {
        tcCounter = 1;
    }
}