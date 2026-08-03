package healing;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import driver.DriverManager;
import io.appium.java_client.AppiumBy;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;

import java.io.File;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;


public class AIHealingEngine {

    private static final Logger log = LogManager.getLogger(AIHealingEngine.class);
    private static final String PROVIDER = getConfig("ai.provider", "ollama");
    private static final String HEALED_SUFFIX = "_healed";
    private static final List<HealingEvent> healingHistory = new ArrayList<>();

    public static WebElement heal(String locatorKey,
                                  By failedBy,
                                  String elementHint,
                                  String locatorFile) {

        log.warn("[AI-HEALING] Locator failed for '{}'. Asking {} AI...",
                locatorKey, PROVIDER.toUpperCase());
        try {
            String pageSource = DriverManager.getDriver().getPageSource();
            LocatorAnalyzer.KeyMetadata meta = LocatorAnalyzer.analyze(locatorKey, pageSource, failedBy.toString());
            String effectiveHint = meta.humanReadable;
            String smartExtract = extractRelevantSection(pageSource, effectiveHint, failedBy);
            log.debug("[AI-HEALING] Page source: {} chars total, sending {} chars to AI",
                    pageSource.length(), smartExtract.length());
            String prompt = buildPrompt(locatorKey, effectiveHint,
                    failedBy.toString(), smartExtract);
            HealingLocator aiLocator = callLLM(prompt);
            if (aiLocator == null) {
                log.error("[AI-HEALING] {} did not return a valid locator.", PROVIDER);
                return null;
            }
            log.info("[AI-HEALING] {} suggests: type={}, value={}", PROVIDER, aiLocator.type, aiLocator.value);
            log.info("Reasoning: {}", aiLocator.reasoning);
            By aiBy = buildBy(aiLocator.type, aiLocator.value);
            if (aiBy == null) return null;
            WebElement element = DriverManager.getDriver().findElement(aiBy);
            if (element != null) {
                log.info("[AI-HEALING] Healed '{}' successfully!", locatorKey);
                healingHistory.add(new HealingEvent(locatorKey,
                        failedBy.toString(), aiBy.toString(), aiLocator.reasoning));
                updateHealedLocatorFile(locatorKey, aiLocator, locatorFile);
                return element;
            }

        } catch (Exception e) {
            log.error("[AI-HEALING] Error during healing for '{}': {}",
                    locatorKey, e.getMessage());
        }
        return null;
    }

    private static String extractRelevantSection(String pageSource,
                                                 String elementHint,
                                                 By failedBy) {
        if (pageSource.length() <= 8000) {
            return pageSource;
        }
        List<String> keywords = extractKeywords(elementHint, failedBy.toString());
        addKeyWordsFromHint(keywords, elementHint);
        StringBuilder relevantXml = new StringBuilder();
        for (String keyword : keywords) {
            int fromIndex = 0;
            while (true) {
                int idx = pageSource.toLowerCase()
                        .indexOf(keyword.toLowerCase(), fromIndex);
                if (idx < 0) break;

                int start = Math.max(0, idx - 1500);
                int end = Math.min(pageSource.length(), idx + 1500);
                relevantXml.append("\n\n").append(pageSource, start, end);
                fromIndex = idx + keyword.length();

                if (relevantXml.length() > 12000) return relevantXml.toString();
            }
        }
        if (relevantXml.length() == 0) {
            log.warn("[AI-HEALING] No keyword match found in page source. " +
                    "Sending full page source to AI.");
            return pageSource.length() <= 15000
                    ? pageSource
                    : pageSource.substring(0, 15000);
        }
        return relevantXml.toString();
    }

    private static void addKeyWordsFromHint(List<String> keywords, String hint) {
        if (hint == null) return;
        for (String word : hint.split("\\s+")) {
            String clean = word.replaceAll("[^a-zA-Z0-9]", "");
            if (clean.length() > 3
                    && !clean.equalsIgnoreCase("button")
                    && !clean.equalsIgnoreCase("field")
                    && !clean.equalsIgnoreCase("label")
                    && !clean.equalsIgnoreCase("image")) {
                keywords.add(clean);
            }
        }
    }


    private static List<String> extractKeywords(String hint, String failedLocator) {
        List<String> keywords = new ArrayList<>();
        Pattern attrPattern = Pattern.compile("@(?:text|content-desc|resource-id)=['\"]([^'\"]+)['\"]");
        Matcher m = attrPattern.matcher(failedLocator);
        while (m.find()) keywords.add(m.group(1));

        Pattern quotedPattern = Pattern.compile("'([^']+)'|\"([^\"]+)\"");
        Matcher qm = quotedPattern.matcher(hint);
        while (qm.find()) {
            String q = qm.group(1) != null ? qm.group(1) : qm.group(2);
            keywords.add(q);
        }
        for (String word : hint.split("\\s+")) {
            String clean = word.replaceAll("[^a-zA-Z0-9_-]", "");
            if (clean.length() > 3 &&
                    !clean.equalsIgnoreCase("the") &&
                    !clean.equalsIgnoreCase("that") &&
                    !clean.equalsIgnoreCase("this") &&
                    !clean.equalsIgnoreCase("with") &&
                    !clean.equalsIgnoreCase("from") &&
                    !clean.equalsIgnoreCase("button") &&
                    !clean.equalsIgnoreCase("element")) {
                keywords.add(clean);
            }
        }
        return keywords;
    }

    private static HealingLocator callLLM(String prompt) throws Exception {
        switch (PROVIDER.toLowerCase()) {
            case "groq":
                return callGroq(prompt);
            case "anthropic":
                return callAnthropic(prompt);
            case "ollama":
                return callOllama(prompt);
            default:
                throw new RuntimeException("Unknown ai.provider: '" + PROVIDER +
                        "'. Use 'groq', 'anthropic', or 'ollama'.");
        }
    }

    private static HealingLocator callOllama(String prompt) throws Exception {
        String model = getConfig("ollama.model", "llama3.1");
        String baseUrl = getConfig("ollama.url", "http://localhost:11434");
        String url = baseUrl.replaceAll("/+$", "")
                .replaceAll("/v1/chat/completions$", "")
                + "/v1/chat/completions";
        String body = buildOpenAIStyleBody(
                model,
                "You are an expert Appium automation engineer. " +
                        "Your job is to find working Appium locators from real Android XML page source. " +
                        "CRITICAL: For xpath, you MUST use the exact XML class name from the page source " +
                        "(e.g. android.widget.TextView, android.view.ViewGroup). " +
                        "NEVER guess class names like android.widget.Button if not in the XML. " +
                        "Return ONLY a JSON object, no markdown, no extra text: " +
                        "{\"type\": \"accessibilityId|id|xpath\", \"value\": \"...\", \"reasoning\": \"...\"}",
                prompt
        );
        HttpClient client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(3)).build();
        var builder = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("Content-Type", "application/json")
                .timeout(Duration.ofSeconds(60))
                .POST(HttpRequest.BodyPublishers.ofString(body));
        HttpResponse<String> response;
        try {
            response = client.send(builder.build(), HttpResponse.BodyHandlers.ofString());
        } catch (Exception e) {
            log.error("[AI-HEALING] Ollama not reachable at {}. " +
                    "Start it with: ollama serve", url);
            String fallback = getConfig("ollama.fallback.provider", null);
            if ("groq".equals(fallback)) return callGroq(prompt);
            if ("anthropic".equals(fallback)) return callAnthropic(prompt);
            return null;
        }
        if (response.statusCode() == 404) {
            log.error("[AI-HEALING] Ollama model '{}' not found. " +
                    "Download it by running: ollama pull {}", model, model);
            log.error("[AI-HEALING] Then re-run your test. " +
                    "Or switch to ai.provider=groq in config.properties for immediate use.");
            String fallback = getConfig("ollama.fallback.provider", null);
            if ("groq".equals(fallback)) {
                log.warn("[AI-HEALING] Falling back to groq...");
                return callGroq(prompt);
            }
            if ("anthropic".equals(fallback)) {
                log.warn("[AI-HEALING] Falling back to anthropic...");
                return callAnthropic(prompt);
            }
            return null;
        }

        if (response.statusCode() != 200) {
            log.error("[AI-HEALING] Ollama HTTP {}: {}", response.statusCode(), response.body());
            return null;
        }
        return parseOpenAIStyleResponse(response.body());
    }

    private static HealingLocator callGroq(String prompt) throws Exception {
        String apiKey = getConfig("groq.api.key", null);
        if (apiKey == null) throw new RuntimeException(
                "groq.api.key not set in config.properties");
        String body = buildOpenAIStyleBody(
                "llama-3.1-8b-instant",
                "You are an expert Appium automation engineer. " +
                        "Return ONLY a JSON object: {\"type\": \"xpath|accessibilityId|id\", " +
                        "\"value\": \"...\", \"reasoning\": \"...\"}. No markdown, no preamble.",
                prompt
        );
        String responseBody = postJson(
                "https://api.groq.com/openai/v1/chat/completions",
                body,
                "Authorization", "Bearer " + apiKey
        );
        return parseOpenAIStyleResponse(responseBody);
    }

    private static HealingLocator callAnthropic(String prompt) throws Exception {
        String apiKey = getConfig("anthropic.api.key", null);
        if (apiKey == null) throw new RuntimeException(
                "anthropic.api.key not set in config.properties");

        ObjectMapper mapper = new ObjectMapper();
        ObjectNode body = mapper.createObjectNode();
        body.put("model", "claude-haiku-4-5-20251001");
        body.put("max_tokens", 300);
        body.put("system",
                "You are an expert Appium automation engineer. " +
                        "Return ONLY a JSON object with keys: type, value, reasoning. " +
                        "No markdown, no preamble. Pure JSON only.");
        var messages = mapper.createArrayNode();
        var msg = mapper.createObjectNode();
        msg.put("role", "user");
        msg.put("content", prompt);
        messages.add(msg);
        body.set("messages", messages);
        String responseBody = postJson(
                "https://api.anthropic.com/v1/messages",
                mapper.writeValueAsString(body),
                "x-api-key", apiKey,
                "anthropic-version", "2023-06-01"
        );
        JsonNode root = mapper.readTree(responseBody);
        String text = root.path("content").path(0).path("text").asText("");
        return parseLocatorJson(text, mapper);
    }

    private static void updateHealedLocatorFile(String key,
                                                HealingLocator loc,
                                                String locatorFile) {
        try {
            String healedLocatorFile = locatorFile.replace(".json", HEALED_SUFFIX + ".json");
            ObjectMapper mapper = new ObjectMapper();
            String targetPath = AIHealingEngine.class.getClassLoader()
                    .getResource(locatorFile).getPath();
            String healedTargetPath = targetPath.replace(".json", HEALED_SUFFIX + ".json");
            File healedTargetFile = new File(healedTargetPath);
            ObjectNode healedRoot = healedTargetFile.exists()
                    ? (ObjectNode) mapper.readTree(healedTargetFile)
                    : mapper.createObjectNode();

            ObjectNode healedEntry = mapper.createObjectNode();
            healedEntry.put("type", loc.type);
            healedEntry.put("value", loc.value);
            healedEntry.put("ai_healed", true);
            healedEntry.put("ai_provider", PROVIDER);
            healedEntry.put("ai_reasoning", loc.reasoning);
            healedEntry.put("healed_at", System.currentTimeMillis());
            healedRoot.set(key, healedEntry);

            mapper.writerWithDefaultPrettyPrinter().writeValue(healedTargetFile, healedRoot);
            log.info("[AI-HEALING] Healed locator saved to target/{}", healedLocatorFile);
            String srcPath = targetPath
                    .replace("target/test-classes", "src/test/resources")
                    .replace(".json", HEALED_SUFFIX + ".json");
            File healedSrcFile = new File(srcPath);
            healedSrcFile.getParentFile().mkdirs();
            ObjectNode srcHealedRoot = healedSrcFile.exists()
                    ? (ObjectNode) mapper.readTree(healedSrcFile)
                    : mapper.createObjectNode();
            srcHealedRoot.set(key, healedEntry);
            mapper.writerWithDefaultPrettyPrinter().writeValue(healedSrcFile, srcHealedRoot);
            log.info("[AI-HEALING] Healed locator permanently saved to src/{}", healedLocatorFile);

        } catch (Exception e) {
            log.warn("[AI-HEALING] Could not save healed locator file: {}", e.getMessage());
        }
    }

    private static String buildPrompt(String key, String hint,
                                      String failedLocator, String pageSource) {

        LocatorAnalyzer.KeyMetadata meta =
                LocatorAnalyzer.analyze(key, pageSource, failedLocator);
        String semanticContext =
                "IMPORTANT:\n" +
                        "If the ELEMENT NAME contains multiple semantic parts\n" +
                        "(for example an entity name and an action name),\n" +
                        "you MUST identify both parts in the page source.\n" +
                        "The final locator must be associated with the entity context,\n" +
                        "not merely the action itself.\n" +
                        "If the entity context cannot be found, do not return a healed locator.\n\n";

        String duplicationBlock = "";
        if (meta.risk == LocatorAnalyzer.DuplicateRisk.HIGH) {
            duplicationBlock =
                    "⚠ DUPLICATION DETECTED:\n" +
                            "The target value appears " + meta.occurrenceCount +
                            " times in the page source.\n" +
                            "→ Do NOT use positional index like [1] or [2].\n" +
                            "→ Find a UNIQUE ancestor container that distinguishes this\n" +
                            "  specific instance using content-desc, resource-id, or\n" +
                            "  sibling text of the parent.\n" +
                            "→ The element key '" + meta.humanReadable +
                            "' hints at which ancestor to look for.\n\n";
        }
        return String.format(
                "TASK: Find the correct Appium locator for this specific element.\n\n" + semanticContext +
                        "ELEMENT KEY   : %s\n" +
                        "ELEMENT NAME  : %s\n" +
                        "FAILED LOCATOR: %s\n\n" +
                        "%s" +
                        " Before generating a locator:\n" +
                        "1. Identify the entity/context implied by the ELEMENT NAME.\n" +
                        " 2. Verify that the entity/context exists in the page source.\n" +
                        " 3. Generate a locator only within that context.\n" +
                        " 4. Reject any locator that would match multiple similar actions across the page.\n" +
                        "LOCATOR RULES:\n" +
                        "1. Prefer accessibilityId (content-desc) when available.\n" +
                        "2. Use id (resource-id) as second choice.\n" +
                        "3. Use xpath as last resort — anchor to a unique ancestor,\n" +
                        "   never by position.\n" +
                        "4. Use ONLY attribute values that exist verbatim in the\n" +
                        "   page source below.\n" +
                        "5. Never guess or invent attribute values.\n\n" +
                        "PAGE SOURCE:\n%s\n\n" +
                        "Return ONLY valid JSON, no markdown:\n" +
                        "{\"type\":\"xpath|accessibilityId|id\"," +
                        "\"value\":\"...\",\"reasoning\":\"...\"}",
                key,
                meta.humanReadable,
                failedLocator,
                duplicationBlock,
                pageSource
        );
    }

    private static String buildOpenAIStyleBody(String model, String systemPrompt,
                                               String userPrompt) throws Exception {
        ObjectMapper mapper = new ObjectMapper();
        ObjectNode body = mapper.createObjectNode();
        body.put("model", model);
        body.put("max_tokens", 300);
        body.put("temperature", 0.1);
        var messages = mapper.createArrayNode();
        var system = mapper.createObjectNode();
        system.put("role", "system");
        system.put("content", systemPrompt);
        var user = mapper.createObjectNode();
        user.put("role", "user");
        user.put("content", userPrompt);
        messages.add(system);
        messages.add(user);
        body.set("messages", messages);
        return mapper.writeValueAsString(body);
    }

    private static HealingLocator parseOpenAIStyleResponse(String responseBody)
            throws Exception {
        ObjectMapper mapper = new ObjectMapper();
        JsonNode root = mapper.readTree(responseBody);
        String text = root.path("choices").path(0)
                .path("message").path("content").asText("");
        return parseLocatorJson(text, mapper);
    }

    private static HealingLocator parseLocatorJson(String text, ObjectMapper mapper) {
        try {
            String clean = text.trim()
                    .replaceAll("(?s)```json\\s*", "")
                    .replaceAll("(?s)```\\s*", "")
                    .trim();
            JsonNode json = mapper.readTree(clean);
            HealingLocator loc = new HealingLocator();
            loc.type = json.path("type").asText("");
            loc.value = json.path("value").asText("");
            loc.reasoning = json.path("reasoning").asText("");
            if (loc.type.isEmpty() || loc.value.isEmpty()) {
                log.error("[AI-HEALING] Incomplete JSON from AI: {}", text);
                return null;
            }
            return loc;
        } catch (Exception e) {
            log.error("[AI-HEALING] Could not parse AI response: {}", text);
            return null;
        }
    }

    private static String postJson(String url, String body,
                                   String... headers) throws Exception {
        HttpClient client = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(15))
                .build();
        var builder = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("Content-Type", "application/json")
                .timeout(Duration.ofSeconds(30))
                .POST(HttpRequest.BodyPublishers.ofString(body));
        for (int i = 0; i < headers.length - 1; i += 2) {
            if (headers[i] != null) builder.header(headers[i], headers[i + 1]);
        }
        HttpResponse<String> response = client.send(builder.build(),
                HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() != 200) {
            log.error("[AI-HEALING] HTTP {} from {}: {}",
                    response.statusCode(), url, response.body());
            return null;
        }
        return response.body();
    }

    private static By buildBy(String type, String value) {
        switch (type.toLowerCase()) {
            case "xpath":
                return AppiumBy.xpath(value);
            case "accessibilityid":
                return AppiumBy.accessibilityId(value);
            case "id":
                return By.id(value);
            default:
                log.warn("[AI-HEALING] Unknown type: '{}'", type);
                return null;
        }
    }

    private static String getConfig(String key, String defaultValue) {
        try {
            return base.ConfigReader.get(key);
        } catch (Exception e) {
            return defaultValue;
        }
    }

    public static List<HealingEvent> getHealingHistory() {
        return new ArrayList<>(healingHistory);
    }

    public static void clearHistory() {
        healingHistory.clear();
    }

    public static String getHealedLocatorFile(String originalLocatorFile) {
        return originalLocatorFile.replace(".json", HEALED_SUFFIX + ".json");
    }

    static class HealingLocator {
        String type, value, reasoning;
    }

    public static class HealingEvent {
        public final String locatorKey, failedLocator, healedLocator, aiReasoning;

        public HealingEvent(String k, String f, String h, String r) {
            locatorKey = k;
            failedLocator = f;
            healedLocator = h;
            aiReasoning = r;
        }
    }
}