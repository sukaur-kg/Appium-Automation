package utils.functional;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import driver.DriverManager;
import failure.FailureContext;
import failure.FailureTracker;
import failure.HealingRegistry;
import healing.AIHealingEngine;
import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.By;

import java.io.InputStream;

public class JSONUtils {

    private static final Logger log = LogManager.getLogger(JSONUtils.class);

    public static JsonNode load(String fileName) {
        try {
            InputStream stream = JSONUtils.class.getClassLoader()
                    .getResourceAsStream(fileName);
            ObjectMapper mapper = new ObjectMapper();
            return mapper.readTree(stream);
        } catch (Exception e) {
            throw new RuntimeException("Error reading locator file: " + fileName, e);
        }
    }

    /**
     * Loads a locator file — checks the healed file first.
     *
     * Priority order:
     * 1. android_locators_healed.json  (AI-healed locators from previous runs)
     * 2. android_locators.json         (your original file, unchanged)
     *
     * This means once a locator is healed, it stays healed across runs
     * without ever touching your original file.
     */
    public static JsonNode loadWithHealedOverrides(String originalFile) {
        String healedFile = AIHealingEngine.getHealedLocatorFile(originalFile);
        try {
            InputStream healedStream = JSONUtils.class.getClassLoader()
                    .getResourceAsStream(healedFile);
            if (healedStream != null) {
                ObjectMapper mapper = new ObjectMapper();
                JsonNode healedNode = mapper.readTree(healedStream);
                InputStream originalStream = JSONUtils.class.getClassLoader()
                        .getResourceAsStream(originalFile);
                JsonNode originalNode = mapper.readTree(originalStream);

                com.fasterxml.jackson.databind.node.ObjectNode merged =
                        (com.fasterxml.jackson.databind.node.ObjectNode) originalNode.deepCopy();
                healedNode.fields().forEachRemaining(entry ->
                        merged.set(entry.getKey(), entry.getValue()));
                log.debug("[JSONUtils] Loaded {} with {} healed overrides from {}",
                        originalFile, healedNode.size(), healedFile);
                return merged;
            }
        } catch (Exception e) {
            log.debug("[JSONUtils] No healed file found for {}, using original.", originalFile);
        }
        return load(originalFile);
    }

    /**
     * Resolves a locator by key from the given locator JSON, AND registers
     * it for self-healing.
     *
     * This is the single locator-lookup method used across the framework
     * (BasePage.extractBy, CartPage, DrawingPage, ProductPage, LoginPage,
     * etc.), so registering healing metadata here — rather than only in a
     * separate "findWithAI" method — means every page object gets
     * self-healing automatically with no code changes required.
     *
     * The returned By is what page objects pass into WebUtils.click/type/
     * getEl/etc. Because WebUtils only ever sees a bare By (no key), the
     * full FailureContext (key, hint, locatorFile) is stashed in a
     * By-keyed registry (HealingRegistry) so that if findElement(by) later
     * throws NoSuchElementException, WebUtils can look the context back up
     * purely from the By object and trigger live AI healing.
     */
    public static By getLocator(JsonNode node, String key) {
        String type  = node.get(key).get("type").asText();
        String value = node.get(key).get("value").asText();
        By by = buildBy(type, value);
        registerForHealing(by, key, key);
        return by;
    }

    /**
     * Same as getLocator(), but lets you supply a richer, more descriptive
     * elementHint for the AI prompt (e.g. "login button that submits
     * credentials") instead of defaulting to the bare locator key.
     * THE MORE DESCRIPTIVE THE HINT, THE BETTER THE AI HEALS.
     */
    public static By findWithAI(JsonNode locatorsNode, String key) {
        return findWithAI(locatorsNode, key, key);
    }

    public static By findWithAI(JsonNode locatorsNode, String key, String elementHint) {
        String type  = locatorsNode.get(key).get("type").asText();
        String value = locatorsNode.get(key).get("value").asText();
        By by = buildBy(type, value);
        registerForHealing(by, key, elementHint);
        return by;
    }

    private static void registerForHealing(By by, String key, String elementHint) {
        FailureContext ctx = new FailureContext();
        ctx.setFailedLocatorKey(key);
        ctx.setFailedBy(by);
        ctx.setElementHint(elementHint);
        ctx.setLocatorFile(resolveLocatorFile());
        FailureTracker.add(key, ctx);
        HealingRegistry.register(by, ctx);
    }

    public static String resolveLocatorFile() {
        return (DriverManager.getDriver() instanceof AndroidDriver)
                ? "locators/android_locators.json"
                : "locators/ios_locators.json";
    }

    private static By buildBy(String type, String value) {
        switch (type) {
            case "xpath":           return AppiumBy.xpath(value);
            case "accessibilityId": return AppiumBy.accessibilityId(value);
            case "id":              return By.id(value);
            default:
                throw new RuntimeException("Invalid locator type: " + type);
        }
    }
}
