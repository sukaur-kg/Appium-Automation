package ai;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;


public class LLMClient {

    private static final Logger log = LogManager.getLogger(LLMClient.class);
    private static final ObjectMapper MAPPER = new ObjectMapper();

    public static String ask(String prompt) {
        try {
            Class.forName("base.ConfigReader");
        } catch (Throwable t) {
            t.printStackTrace();
        }
        String model = base.ConfigReader.get("ollama.model");
        String baseUrl = base.ConfigReader.get("ollama.url");
        String url = baseUrl.replaceAll("/+$", "") + "/v1/chat/completions";

        try {
            ObjectNode body = MAPPER.createObjectNode();
            body.put("model", model);
            body.put("max_tokens", 1024);
            body.put("temperature", 0.1);
            ArrayNode messages = body.putArray("messages");
            ObjectNode system = messages.addObject();
            system.put("role", "system");
            system.put("content", "You are a QA Architect. " +
                    "Return ONLY valid JSON. No markdown fences. No preamble.");

            ObjectNode user = messages.addObject();
            user.put("role", "user");
            user.put("content", prompt);
            String requestJson = MAPPER.writeValueAsString(body);
            HttpClient client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build();
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .header("Content-Type", "application/json")
                    .timeout(Duration.ofSeconds(120))
                    .POST(HttpRequest.BodyPublishers.ofString(requestJson))
                    .build();

            log.info("[LLMClient] Ollama → model='{}' | url={}", model, url);
            HttpResponse<String> response = client.send(
                    request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() == 404) {
                throw new RuntimeException(
                        "Ollama model '" + model + "' not found. " +
                                "Pull it first:  ollama pull " + model);
            }
            if (response.statusCode() != 200) {
                throw new RuntimeException(
                        "Ollama returned HTTP " + response.statusCode() +
                                " — body: " + response.body());
            }

            JsonNode root = MAPPER.readTree(response.body());
            String content = root.path("choices")
                    .path(0)
                    .path("message")
                    .path("content")
                    .asText("");

            if (content.isBlank()) {
                throw new RuntimeException("Ollama returned empty content. Raw response: " + response.body());
            }

            log.info("[LLMClient] Response received ({} chars)", content.length());
            return content;
        } catch (java.net.ConnectException e) {
            throw new RuntimeException("Ollama is not running at " + baseUrl + ". Start it with:  ollama serve", e);
        } catch (RuntimeException e) {
            throw e;
        } catch (Exception e) {
            throw new RuntimeException("[LLMClient] Unexpected error: " + e.getMessage(), e);
        }
    }
}