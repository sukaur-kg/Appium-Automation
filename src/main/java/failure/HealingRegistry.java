package failure;

import org.openqa.selenium.By;

import java.util.HashMap;
import java.util.Map;

/**
 * Thread-local registry mapping a {@link By} locator (as returned by
 * JSONUtils.findWithAI/getLocator) back to the {@link FailureContext} that
 * describes it (locator key, element hint, which locator JSON file it came
 * JSONUtils.findWithAI() registers the mapping at lookup time; WebUtils
 * resolves it at failure time. By.toString() is used as the map key since
 * By does not implement a stable equals()/hashCode() across all subtypes,
 * but its toString() (e.g. "By.xpath: //...") is deterministic and unique
 * enough for this purpose within a single test run.
 */
public final class HealingRegistry {

    private static final ThreadLocal<Map<String, FailureContext>> REGISTRY = ThreadLocal.withInitial(HashMap::new);

    private HealingRegistry() {}

    public static void register(By by, FailureContext ctx) {
        REGISTRY.get().put(by.toString(), ctx);
    }

    /** Returns the registered context for this By, or null if none was registered. */
    public static FailureContext lookup(By by) {
        return REGISTRY.get().get(by.toString());
    }

    public static void clear() {
        REGISTRY.remove();
    }
}