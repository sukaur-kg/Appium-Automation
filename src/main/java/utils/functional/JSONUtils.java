package utils.functional;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.appium.java_client.AppiumBy;
import org.openqa.selenium.By;

import java.io.InputStream;

public class JSONUtils {
    public static JsonNode load(String fileName) {
        try {
            InputStream stream = JSONUtils.class.getClassLoader().getResourceAsStream(fileName);

            ObjectMapper mapper = new ObjectMapper();
            return mapper.readTree(stream);
        } catch (Exception e) {
            throw new RuntimeException("Error reading locator file: " + fileName, e);
        }
    }

    public static By getLocator(JsonNode node, String key) {
        String type = node.get(key).get("type").asText();
        String value = node.get(key).get("value").asText();

        switch (type) {
            case "xpath":
                return AppiumBy.xpath(value);
            case "accessibilityId":
                return AppiumBy.accessibilityId(value);
            case "id":
                return By.id(value);
            default:
                throw new RuntimeException("Invalid locator type: " + type);
        }
    }
}