package ai.tcgen;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * Analyzes raw Appium XML page source to extract:
 *  - Screen name / type (Login, Product List, Cart, etc.)
 *  - All interactive elements (buttons, inputs, checkboxes, etc.)
 *  - Accessible text and content-desc values
 *
 * Zero LLM calls — pure XML analysis.
 * This runs BEFORE the LLM call to reduce page source size
 * and give the LLM only what it needs.
 */
public class ScreenAnalyzer {

    private static final Logger log = LogManager.getLogger(ScreenAnalyzer.class);

    public static class ScreenContext {
        public final String screenName;
        public final String platform;
        public final List<String> interactiveElements;
        public final List<String> textElements;
        public final String condensedSource; // trimmed for LLM prompt

        ScreenContext(String screenName, String platform,
                      List<String> interactive, List<String> text,
                      String condensed) {
            this.screenName          = screenName;
            this.platform            = platform;
            this.interactiveElements = interactive;
            this.textElements        = text;
            this.condensedSource     = condensed;
        }
    }

    /**
     * Main entry point.
     *
     * @param pageSource  raw XML from driver.getPageSource()
     * @param platform    "android" or "ios"
     * @return            ScreenContext with derived metadata + condensed XML
     */
    public static ScreenContext analyze(String pageSource, String platform) {
        List<String> interactive = extractInteractiveElements(pageSource, platform);
        List<String> textEls     = extractTextElements(pageSource, platform);
        String screenName        = inferScreenName(textEls, interactive);
        String condensed         = condensePageSource(pageSource, platform);
   //     log.info("Text Elements: {}", textEls);
        for (String element : interactive) {
            System.out.println(element);
        }
        log.info("[ScreenAnalyzer] Screen='{}' | interactive={} | text={}",
                screenName, interactive.size(), textEls.size());

        log.info("Original XML Length = {}", pageSource.length());
        log.info("Condensed XML Length = {}", condensed.length());

        return new ScreenContext(screenName, platform,
                interactive, textEls, condensed);
    }

    // Element Extraction

//    /**
//     * Extracts clickable / editable elements with their labels.
//     * Works for both Android XML and iOS XML structures.
//     */
//    private static List<String> extractInteractiveElements(String pageSource,
//                                                           String platform) {
//        List<String> elements = new ArrayList<>();
//
//        if ("android".equalsIgnoreCase(platform)) {
//            extractByPattern(pageSource,
//                    "clickable=\"true\"[^>]*(?:text|content-desc)=\"([^\"]+)\"",
//                    elements);
//            extractByPattern(pageSource,
//                    "(?:text|content-desc)=\"([^\"]+)\"[^>]*clickable=\"true\"",
//                    elements);
//            // EditText (always interactive)
//            extractByPattern(pageSource,
//                    "android\\.widget\\.EditText[^>]*(?:text|content-desc|resource-id)=\"([^\"]+)\"",
//                    elements);
//            extractByPattern(pageSource,
//                    "android\\.view\\.ViewGroup[^>]*(?:text|content-desc|resource-id)=\"([^\"]+)\"",
//                    elements);
//            // Enabled buttons with text
//            extractByPattern(pageSource,
//                    "android\\.widget\\.Button[^>]*text=\"([^\"]+)\"",
//                    elements);
//        } else {
//            // iOS XCUITest XML
//            extractByPattern(pageSource,
//                    "type=\"XCUIElementTypeButton\"[^>]*label=\"([^\"]+)\"",
//                    elements);
//            extractByPattern(pageSource,
//                    "type=\"XCUIElementTypeTextField\"[^>]*(?:label|value)=\"([^\"]+)\"",
//                    elements);
//            extractByPattern(pageSource,
//                    "type=\"XCUIElementTypeSecureTextField\"[^>]*(?:label|value)=\"([^\"]+)\"",
//                    elements);
//        }
//
//        List<String> unique = new ArrayList<>();
//        for (String el : elements) {
//            String clean = el.trim();
//            if (!clean.isEmpty() && !unique.contains(clean)) {
//                unique.add(clean);
//            }
//        }
//        return unique;
//    }

    public static List<String> extractInteractiveElements(String pageSource,
                                                           String platform) {
        List<String> elements = new ArrayList<>();

        if ("android".equalsIgnoreCase(platform)) {

            // ── Signal 1: content-desc (works for ANY widget type) ────────────
            // This is what your app uses — test-Menu, test-Cart, test-Item, etc.
            extractByPattern(pageSource,
                    "content-desc=\"([^\"]{2,80})\"",
                    elements);

            // ── Signal 2: resource-id (fallback when content-desc is absent) ──
            // Strip the package prefix — "com.app:id/login_button" → "login_button"
            extractByPattern(pageSource,
                    "resource-id=\"[^\"]*[:/]([a-z_][a-z0-9_]{2,60})\"",
                    elements);

            // ── Signal 3: text on interactive widget types ─────────────────────
            extractByPattern(pageSource,
                    "android\\.widget\\.Button[^>]*text=\"([^\"]{2,80})\"",
                    elements);
            extractByPattern(pageSource,
                    "android\\.widget\\.EditText[^>]*(?:text|hint)=\"([^\"]{2,80})\"",
                    elements);
            extractByPattern(pageSource,
                    "android\\.widget\\.TextView[^>]*clickable=\"true\"[^>]*text=\"([^\"]{2,80})\"",
                    elements);

            // ── Signal 4: catch-all clickable with any label ───────────────────
            // Covers custom views, RecyclerView items, FABs, etc.
            extractByPattern(pageSource,
                    "clickable=\"true\"[^>]*text=\"([^\"]{2,80})\"",
                    elements);
            extractByPattern(pageSource,
                    "text=\"([^\"]{2,80})\"[^>]*clickable=\"true\"",
                    elements);

        } else {
            // iOS — label is the universal signal
            extractByPattern(pageSource,
                    "label=\"([^\"]{2,80})\"",
                    elements);
            extractByPattern(pageSource,
                    "type=\"XCUIElementTypeTextField\"[^>]*(?:label|value|placeholder)=\"([^\"]{2,80})\"",
                    elements);
            extractByPattern(pageSource,
                    "type=\"XCUIElementTypeSecureTextField\"[^>]*(?:label|value|placeholder)=\"([^\"]{2,80})\"",
                    elements);
        }

        // Deduplicate + clean
        List<String> unique = new ArrayList<>();
        for (String el : elements) {
            String clean = el.trim();
            // Skip generic noise values any app might have
            if (!clean.isEmpty()
                    && !unique.contains(clean)
                    && !isNoise(clean)) {
                unique.add(clean);
            }
        }
        return unique;
    }

    /**
     * Filters out values that are meaningless for test case generation.
     * Generic — works for any app.
     */
    private static boolean isNoise(String value) {
        if (value.length() < 2) return true;

        String lower = value.toLowerCase();

        // Pure numeric values (coordinates, IDs, sizes)
        if (value.matches("\\d+")) return true;

        // Hex colors, UUIDs, encoded strings
        if (value.matches("[0-9a-fA-F\\-]{8,}")) return true;

        // Common layout placeholders
        if (lower.matches("(true|false|null|none|empty|layout|container|root|frame|view)"))
            return true;

        return false;
    }

    /**
     * Extracts visible text labels — used for screen name inference.
     */
    private static List<String> extractTextElements(String pageSource,
                                                    String platform) {
        List<String> texts = new ArrayList<>();
        if ("android".equalsIgnoreCase(platform)) {
            extractByPattern(pageSource,
                    "android\\.widget\\.TextView[^>]*text=\"([^\"]{2,50})\"",
                    texts);
        } else {
            extractByPattern(pageSource,
                    "type=\"XCUIElementTypeStaticText\"[^>]*label=\"([^\"]{2,50})\"",
                    texts);
        }
        return texts;
    }

    private static void extractByPattern(String source,
                                         String regex,
                                         List<String> results) {
        try {
            Pattern p = Pattern.compile(regex);
            Matcher m = p.matcher(source);
            while (m.find()) {
                String val = m.group(1).trim();
                if (!val.isEmpty()) results.add(val);
            }
        } catch (Exception e) {
            // Malformed regex or source — skip silently
        }
    }

    // ── Screen Name Inference ─────────────────────────────────────────────────

    /**
     * Infers a human-readable screen name from visible text elements.
     * E.g. if "PRODUCTS" appears in text → screen is "Products Screen"
     */
//    private static String inferScreenName(List<String> texts,
//                                          List<String> interactive) {
//
//        // Check visible text for known screen identifiers
//        for (String text : texts) {
//            String upper = text.toUpperCase();
//            if (upper.equals("PRODUCTS"))            return "Products Screen";
//            if (upper.contains("LOGIN"))             return "Login Screen";
//            if (upper.contains("CART"))              return "Cart Screen";
//            if (upper.contains("CHECKOUT"))          return "Checkout Screen";
//            if (upper.contains("DRAWING"))           return "Drawing Screen";
//            if (upper.contains("YOUR CART"))         return "Cart Screen";
//            if (upper.contains("CONTINUE SHOPPING")) return "Cart Screen";
//        }
//
//        // Fall back to interactive element hints
//        for (String el : interactive) {
//            String upper = el.toUpperCase();
//            if (upper.contains("LOGIN") || upper.contains("SIGN IN"))
//                return "Login Screen";
//            if (upper.contains("ADD TO CART"))
//                return "Products Screen";
//            if (upper.contains("CHECKOUT"))
//                return "Checkout Screen";
//        }
//
//        return "Unknown Screen";
//    }

    private static String inferScreenName(List<String> texts,
                                          List<String> interactive) {
        for (String text : texts) {
            String t = text.trim();
            boolean isShort        = t.length() >= 2 && t.length() <= 30;
            boolean isNotSentence  = !t.contains(".") && t.split("\\s+").length <= 4;
            boolean startsWithCaps = Character.isUpperCase(t.charAt(0));
            boolean isNotPrice     = !t.matches("\\$?\\d+[.,]?\\d*");
            boolean isNotVersion   = !t.matches("v?\\d+\\.\\d+.*");

            if (isShort && isNotSentence && startsWithCaps
                    && isNotPrice && isNotVersion) {
                return t + " Screen";  // e.g. "Products" → "Products Screen"
                //      "My Cart"  → "My Cart Screen"
                //      "Checkout" → "Checkout Screen"
            }
        }

        // ── Strategy 2: content-desc on the root/nav container ────────────────
        // Some apps set content-desc="Products screen" on the toolbar ViewGroup
        // This is already in your interactive list from content-desc extraction
        for (String el : interactive) {
            if (el.toLowerCase().contains("screen")
                    || el.toLowerCase().contains("page")) {
                return el; // Already labelled by the app itself
            }
        }

        // ── Strategy 3: Most frequent short text ──────────────────────────────
        // If strategy 1 fails (e.g. no capital), the most repeated short string
        // is likely a product/entity name that defines the screen context
        Map<String, Long> freq = texts.stream()
                .filter(t -> t.length() <= 20)
                .collect(Collectors.groupingBy(t -> t, Collectors.counting()));

        return freq.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(e -> e.getKey() + " Screen")
                .orElse("Unknown Screen");
    }

//    // ── Page Source Condensation ──────────────────────────────────────────────
//
//    /**
//     * Condenses the full page source to only what the LLM needs.
//     *
//     * Strategy:
//     *  1. Remove non-informative attributes (index, checkable, long-clickable, etc.)
//     *  2. Remove elements with no text/content-desc/resource-id (pure layout containers)
//     *  3. Cap at 6000 chars for LLM token efficiency
//     *
//     * The LLM gets a leaner, cleaner XML — better test cases result.
//     */
//    static String condensePageSource(String pageSource, String platform) {
//        if (pageSource == null) return "";
//
//        String condensed = pageSource
//                // Remove non-informative boolean attributes
//                .replaceAll("\\s+checkable=\"false\"", "")
//                .replaceAll("\\s+checked=\"false\"", "")
//                .replaceAll("\\s+long-clickable=\"false\"", "")
//                .replaceAll("\\s+password=\"false\"", "")
//                .replaceAll("\\s+scrollable=\"false\"", "")
//                .replaceAll("\\s+focused=\"false\"", "")
//                .replaceAll("\\s+focusable=\"false\"", "")
//                .replaceAll("\\s+selected=\"false\"", "")
//                .replaceAll("\\s+enabled=\"true\"", "")
//                // Remove element IDs (not useful for test case generation)
//                .replaceAll("\\s+elementId=\"[^\"]*\"", "")
//                .replaceAll("\\s+index=\"\\d+\"", "")
//                // Collapse whitespace
//                .replaceAll(">\\s+<", "><")
//                .replaceAll("\\s{2,}", " ")
//                .trim();
//
//        // Cap length — 6000 chars is ~1500 tokens, well within LLM limits
//        if (condensed.length() > 6000) {
//            condensed = condensed.substring(0, 6000) +
//                    "\n... [page source condensed]";
//        }
//
//        return condensed;
//    }

static String condensePageSource(String pageSource, String platform) {
    if (pageSource == null) return "";

    // ── Pass 1: Strip guaranteed noise attributes ──────────────────────────
    String condensed = pageSource
            .replaceAll("\\s+checkable=\"false\"", "")
            .replaceAll("\\s+checked=\"false\"", "")
            .replaceAll("\\s+long-clickable=\"false\"", "")
            .replaceAll("\\s+password=\"false\"", "")
            .replaceAll("\\s+scrollable=\"false\"", "")
            .replaceAll("\\s+focused=\"false\"", "")
            .replaceAll("\\s+focusable=\"false\"", "")
            .replaceAll("\\s+selected=\"false\"", "")
            .replaceAll("\\s+enabled=\"true\"", "")
            .replaceAll("\\s+elementId=\"[^\"]*\"", "")
            .replaceAll("\\s+index=\"\\d+\"", "")
            .replaceAll("\\s+bounds=\"[^\"]*\"", "")    // NEW: pure layout noise
            .replaceAll("\\s+package=\"[^\"]*\"", "")   // NEW: always same value
            .replaceAll("\\s+instance=\"\\d+\"", "");   // NEW: autom. selector noise

    // ── Pass 2: Drop elements with NO signal at all ────────────────────────
    // A node is pure layout noise if text="", content-desc="", resource-id=""
    // Safe to remove — the LLM gets no information from them
    condensed = condensed
            .replaceAll(
                    "<[^>]*\\btext=\"\"[^>]*\\bcontent-desc=\"\"[^>]*\\bresource-id=\"\"[^>]*/?>",
                    "")
            // Also remove ImageView with no content-desc (decorative images)
            .replaceAll(
                    "<android\\.widget\\.ImageView[^>]*content-desc=\"\"[^>]*/?>",
                    "")
            .replaceAll(
                    "<XCUIElementTypeImage[^>]*label=\"\"[^>]*/?>",
                    "");

    // ── Pass 3: Collapse whitespace ────────────────────────────────────────
    condensed = condensed
            .replaceAll(">\\s+<", "><")
            .replaceAll("\\s{2,}", " ")
            .trim();

    // ── Pass 4: Smart cap — cut at a clean tag boundary ───────────────────
    int cap = 14000; // ~3500 tokens — safe for llama3.1, GPT-4, Claude, Gemini
    if (condensed.length() > cap) {
        // Never cut mid-element — find last complete tag before the cap
        int cutPoint = condensed.lastIndexOf("/>", cap);
        int altCut   = condensed.lastIndexOf(">", cap);
        int safeCut  = Math.max(cutPoint, altCut);
        if (safeCut == -1) safeCut = cap;
        condensed = condensed.substring(0, safeCut + 1)
                + "\n<!-- [XML truncated for token efficiency] -->";
    }

    return condensed;
}}
