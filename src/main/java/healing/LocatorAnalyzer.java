package healing;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class LocatorAnalyzer {

    public enum DuplicateRisk { HIGH, LOW }

    public static class KeyMetadata {
        public final String humanReadable;
        public final DuplicateRisk risk;
        public final List<String> keyWords;
        public final int occurrenceCount;

        KeyMetadata(String humanReadable, DuplicateRisk risk, List<String> keyWords, int occurrenceCount) {
            this.humanReadable   = humanReadable;
            this.risk            = risk;
            this.keyWords        = keyWords;
            this.occurrenceCount = occurrenceCount;
        }
    }

    /**
     * Analyzes a locator key + live page source.
     * Zero app-specific knowledge — works for any app, any domain.
     *
     * @param locatorKey  e.g. "sauceLabsBackpackAddToCart"
     * @param pageSource  live Appium XML — used to detect duplication dynamically
     * @param failedValue the failed locator value — used to count occurrences
     */
    public static KeyMetadata analyze(String locatorKey,
                                      String pageSource,
                                      String failedValue) {

        List<String> words = splitToWords(locatorKey);
        String humanReadable = String.join(" ", words);
        int occurrenceCount = countOccurrencesInPageSource(pageSource, failedValue);
        if (occurrenceCount <= 1) {
            occurrenceCount = countFromKeyWords(pageSource, words);
        }

        DuplicateRisk risk = occurrenceCount > 1
                ? DuplicateRisk.HIGH
                : DuplicateRisk.LOW;

        return new KeyMetadata(humanReadable, risk, words, occurrenceCount);
    }

    private static int countFromKeyWords(String pageSource, List<String> words) {
        if (pageSource == null || words.isEmpty()) return 0;
        String lowerSource = pageSource.toLowerCase();
        int max = 0;
        List<String> phrases = buildActionPhrases(words);
        for (String phrase : phrases) {
            int count = countSubstring(lowerSource, phrase.toLowerCase());
            if (count > max) max = count;
        }
        for (String word : words) {
            if (word.length() <= 3) continue;
            if (isStructuralWord(word)) continue;
            int count = countSubstring(lowerSource, word.toLowerCase());
            if (count > max) max = count;
        }

        return max;
    }


    /**
     * Structural words describe the element TYPE, not its UI text.
     * They appear everywhere in the XML (class names, etc.) so
     * counting them would give false HIGH risk signals.
     */
    private static boolean isStructuralWord(String word) {
        switch (word.toLowerCase()) {
            case "button": case "field":  case "label":
            case "input":  case "text":   case "image":
            case "icon":   case "view":   case "panel":
            case "screen": case "page":   case "widget":
            case "item":   case "list":   case "menu":
                return true;
            default:
                return false;
        }
    }
    private static List<String> buildActionPhrases(List<String> words) {
        List<String> phrases = new ArrayList<>();
        // Try progressively shorter suffixes of the word list
        for (int i = 0; i < words.size(); i++) {
            String phrase = String.join(" ", words.subList(i, words.size()));
            if (phrase.length() > 2) {
                phrases.add(phrase);
            }
        }
        return phrases;
    }

    /**
     * Splits camelCase and snake_case into individual words.
     * "sauceLabsBackpackAddToCart" → ["Sauce", "Labs", "Backpack", "Add", "To", "Cart"]
     * "standard_user"              → ["Standard", "User"]
     * "EssenceMascaraLashPrincess" → ["Essence", "Mascara", "Lash", "Princess"]
     */
    static List<String> splitToWords(String key) {
        String desnaked = key.replace("_", " ");
        String spaced = desnaked
                .replaceAll("([a-z])([A-Z])", "$1 $2")
                .replaceAll("([A-Z]+)([A-Z][a-z])", "$1 $2");

        List<String> words = new ArrayList<>();
        for (String w : spaced.trim().split("\\s+")) {
            if (!w.isEmpty()) {
                words.add(capitalize(w));
            }
        }
        return words;
    }

    /**
     * Counts how many times the locator's target value appears in the page source.
     * Works by extracting the meaningful text/attr value from the locator string.
     * Purely structural — no app knowledge needed.
     */
    static int countOccurrencesInPageSource(String pageSource, String failedValue) {
        if (pageSource == null || failedValue == null) return 0;

        // Extract quoted string values from the locator
        // e.g. "(//android.widget.TextView[@text=\"ADD TO CART09\"])[1]"
        //   → tries "ADD TO CART09", then falls back to "ADD TO CART"
        List<String> candidates = extractTextCandidates(failedValue);

        int maxCount = 0;
        for (String candidate : candidates) {
            if (candidate.length() < 2) continue;
            int count = countSubstring(pageSource, candidate);
            maxCount = Math.max(maxCount, count);
        }
        return maxCount;
    }

    /**
     * Extracts all quoted string values from a locator expression.
     * Works on xpath, accessibilityId, id — any format.
     */
    private static List<String> extractTextCandidates(String locatorValue) {
        List<String> candidates = new ArrayList<>();
        Pattern p = Pattern.compile("[\"']([^\"']{2,})[\"']");
        Matcher m = p.matcher(locatorValue);
        while (m.find()) {
            candidates.add(m.group(1));
        }
        candidates.add(locatorValue.trim());
        return candidates;
    }

    private static int countSubstring(String source, String target) {
        int count = 0;
        int idx   = 0;
        String lowerSource = source.toLowerCase();
        String lowerTarget = target.toLowerCase();
        while ((idx = lowerSource.indexOf(lowerTarget, idx)) != -1) {
            count++;
            idx += lowerTarget.length();
        }
        return count;
    }

    private static String capitalize(String word) {
        if (word == null || word.isEmpty()) return word;
        return Character.toUpperCase(word.charAt(0)) + word.substring(1).toLowerCase();
    }
}