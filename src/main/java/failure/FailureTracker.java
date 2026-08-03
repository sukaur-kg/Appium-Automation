package failure;

import java.util.HashMap;
import java.util.Map;

/**
 * Thread-local registry of locator-failure context.
 *
 * Two complementary APIs:
 *  - add(key, ctx) / getAll()   -> keeps a full history of every locator
 *                                  context requested this test (by key),
 *                                  in case multiple locators are touched.
 *  - set(ctx) / get()           -> "current/last" pointer to whichever
 *                                  locator was most recently in play when
 *                                  a failure happened. This is what
 *                                  WebUtils sets right before a findElement
 *                                  call fails, so ExtentListener (which runs
 *                                  after the driver is already gone) can
 *                                  still report which locator was involved
 *                                  and what the live healing outcome was.
 */
public class FailureTracker {

    private static final ThreadLocal<Map<String, FailureContext>>
            CONTEXTS = ThreadLocal.withInitial(HashMap::new);

    private static final ThreadLocal<FailureContext> CURRENT = new ThreadLocal<>();

    public static void add(String key, FailureContext ctx) {
        CONTEXTS.get().put(key, ctx);
    }

    public static Map<String, FailureContext> getAll() {
        return CONTEXTS.get();
    }

    public static void set(FailureContext ctx) {
        CURRENT.set(ctx);
    }

    public static FailureContext get() {
        return CURRENT.get();
    }

    public static void clear() {
        CONTEXTS.remove();
        CURRENT.remove();
    }
}