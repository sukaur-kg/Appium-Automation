package healing;

import driver.DriverManager;
import failure.FailureAnalysis;
import failure.FailureAnalysisEngine;
import failure.FailureContext;
import failure.FailureTracker;
import failure.HealingRegistry;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;

public class HealingService {

    private static final Logger log = LogManager.getLogger(HealingService.class);

    public static WebElement findElement(By locator) throws Exception {

        try {
            return DriverManager.getDriver().findElement(locator);
        } catch (Exception originalFailure) {
            FailureContext ctx = HealingRegistry.lookup(locator);
            if (ctx == null) {
                throw originalFailure;
            }
            ctx.setException(originalFailure.toString());
            try {
                ctx.setPageSource(
                        DriverManager.getDriver().getPageSource());
            } catch (Exception ignored) {
            }

            FailureAnalysis analysis = FailureAnalysisEngine.analyze(ctx);
            FailureTracker.set(ctx);
            if (!"LOCATOR_FAILURE"
                    .equalsIgnoreCase(
                            analysis.getCategory())) {
                throw originalFailure;
            }

            WebElement healedElement = FailureAnalysisEngine.attemptHealing(ctx, analysis);

            if (healedElement != null) {
                return healedElement;
            }

            throw originalFailure;
        }
    }
}