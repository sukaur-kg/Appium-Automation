package utils;

import com.google.auth.oauth2.GoogleCredentials;
import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;
import driver.AppDriver;
import org.openqa.selenium.logging.LogEntries;
import org.openqa.selenium.logging.LogEntry;

import java.io.FileInputStream;
import java.io.IOException;

public class FirebaseUtils {

    public static void initFirebase() {
        try {
            FileInputStream serviceAccount =
                    new FileInputStream("src/test/resources/firebase/firebase-key.json");
            FirebaseOptions options = FirebaseOptions.builder()
                    .setCredentials(GoogleCredentials.fromStream(serviceAccount))
                    .build();
            if (FirebaseApp.getApps().isEmpty()) {
                FirebaseApp.initializeApp(options);
            }
            System.out.println("Firebase initialized");

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static boolean isAppCrashed() {

        LogEntries logs = AppDriver.getCurrentDriver()
                .manage()
                .logs()
                .get("logcat");

        for (LogEntry entry : logs) {
            if (entry.getMessage().contains("FATAL EXCEPTION")) {
                System.out.println("Application crashed");
                return true;
            }
        }
        return false;
    }
}