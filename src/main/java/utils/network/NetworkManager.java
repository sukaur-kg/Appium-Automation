package utils.network;

import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.GsmCallActions;
import io.appium.java_client.android.connection.ConnectionStateBuilder;
import com.google.common.collect.ImmutableMap;
import org.openqa.selenium.support.ui.WebDriverWait;
import java.time.Duration;

public class NetworkManager {

    private AndroidDriver driver;
    private WebDriverWait wait;

    public NetworkManager(AndroidDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    // --- SCENARIO 1: WEAK/STRONG SIGNAL (Emulator Only) ---
    public void simulateWeakSignal() {
        System.out.println("LOG: Throttling network to EDGE...");
        // Appium 2.x command to throttle emulator network speed
        driver.executeScript("mobile: networkSpeed", ImmutableMap.of("speed", "edge"));
        // Wait briefly for the network hardware to actually drop
        try { Thread.sleep(3000); } catch (InterruptedException e) {}
    }

    public void restoreFullSignal() {
        System.out.println("LOG: Restoring network to FULL speed...");
        driver.executeScript("mobile: networkSpeed", ImmutableMap.of("speed", "full"));
        try { Thread.sleep(3000); } catch (InterruptedException e) {}
    }

    // --- SCENARIO 2: WI-FI SOURCE CHANGE (Wi-Fi to Cellular) ---
    public void disableWiFiAndUseCellular() {
        System.out.println("LOG: Disabling Wi-Fi. Forcing Cellular Fallback.");
        driver.setConnection(new ConnectionStateBuilder()
                .withDataEnabled()
                .withWiFiDisabled()
                .build());
    }

    public void enableWiFi() {
        System.out.println("LOG: Enabling Wi-Fi connection.");
        driver.setConnection(new ConnectionStateBuilder()
                .withWiFiEnabled()
                .build());
    }

    // --- SCENARIO 3: CIRCUIT-SWITCHED FALLBACK (CSFB) ---
    public void simulateIncomingCall() {
        System.out.println("LOG: Simulating incoming call to trigger CSFB...");
        driver.makeGsmCall("5551234567", GsmCallActions.CALL);
    }

    public void endIncomingCall() {
        System.out.println("LOG: Ending incoming call...");
        driver.makeGsmCall("5551234567", GsmCallActions.CANCEL);
    }
}
