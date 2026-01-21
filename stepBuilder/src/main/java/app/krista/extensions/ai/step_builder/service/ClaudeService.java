/*
 * Convoai Extension for Krista
 * Copyright (C) 2025 Krista Software
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/>. 
 */

package app.krista.extensions.ai.step_builder.service;

import app.krista.extension.executor.ExtensionResponse;
import app.krista.extensions.ai.step_builder.config.TestConfiguration;
import app.krista.extensions.ai.step_builder.constants.Constants;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import okhttp3.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import static app.krista.extensions.ai.step_builder.service.LlmConstants.*;

public class ClaudeService {

    public static final Logger LOGGER = LoggerFactory.getLogger(ClaudeService.class);

    private static final String ANTHROPIC_VERSION = "2023-06-01";
    private static final String ANTHROPIC_BETA = "pdfs-2024-09-25";
    private final String apiKey;
    private static final TestConfiguration config = TestConfiguration.getInstance();

    public ClaudeService() {
        this.apiKey = config.getClaudeApiKey();
        validateConfiguration();
        LOGGER.info("Claude service initialized with model: {}", DEFAULT_MODEL);
    }
    /**
     * Validate that required configuration is present
     */
    private void validateConfiguration() {
        if (apiKey == null || apiKey.trim().isEmpty()) {
            throw new IllegalStateException("Claude API key is not configured. Please set it in test.properties. Use test.properties.template as a reference.");
        }
    }



    public ExtensionResponse getAnswerFromClaude(String userPrompt, String systemPrompt) {
        try {
            String requestBody = createCustomSettingsRequestBody(userPrompt, systemPrompt);
            Request request = buildRequest(requestBody);

            OkHttpClient httpClient = new OkHttpClient.Builder()
                    .connectTimeout(DEFAULT_TIMEOUT_SECONDS, TimeUnit.SECONDS)
                    .readTimeout(DEFAULT_TIMEOUT_SECONDS, TimeUnit.SECONDS)
                    .writeTimeout(DEFAULT_TIMEOUT_SECONDS, TimeUnit.SECONDS)
                    .build();
            String llmResponse = "";
            try (Response response = httpClient.newCall(request).execute()) {
                llmResponse = handleResponse(response);
            }
            return new ExtensionResponse(
                    ExtensionResponse.Result.SUCCESS,
                    Map.of("LLM Response", llmResponse),
                    null, null, null
            );
        } catch (IOException cause) {
            LOGGER.error("API request failed", cause);
            return null;
        }
    }

    private String handleResponse(Response response) throws IOException {
        if (response.isSuccessful() && response.body() != null) {
            String responseBody = response.body().string();
            return extractResponseText(responseBody);
        } else {
            LOGGER.error("Request failed: Status Code {}", response.code());
            ResponseBody responseBody = response.body();
            String errorBody = responseBody != null ? responseBody.string() : "No response body";
            switch (response.code()) {
                case 400:
                    String specificError = parseClaudeError(errorBody);
                    LOGGER.error("errorBody:{} ", errorBody);
                    LOGGER.error("Bad Request (400): {}", specificError);

                    if (errorBody.contains("invalid_request_error")) {
                        if (errorBody.contains("too_many_tokens") || errorBody.contains("token") || errorBody.contains("maximum")) {
                            throw new IOException("Input token limit exceeded: " + specificError);
                        } else if (errorBody.contains("invalid_image") || errorBody.contains("base64") || errorBody.contains("image")) {
                            throw new IOException("Invalid base64 data");
                        } else {
                            throw new IOException("Invalid request: " + specificError);
                        }
                    } else {
                        throw new IOException("Bad Request: " + errorBody);
                    }
                case 401:
                    LOGGER.error("Unauthorized (401): Check API key");
                    throw new IOException("Unauthorized: Invalid API key");
                case 429:
                    LOGGER.error("Rate Limited (429): {}", errorBody);
                    throw new IOException("Rate limited: " + errorBody);
                default:
                    LOGGER.error("Request failed: Status Code {} - {}", response.code(), errorBody);
            }
            LOGGER.error("Response Body: {}", errorBody);
            return "";
        }
    }

    private String parseClaudeError(String errorBody) {
        try {
            JsonNode errorJson = Constants.OBJECT_MAPPER.readTree(errorBody);
            if (errorJson.has("error") && errorJson.get("error").has("message")) {
                return errorJson.get("error").get("message").asText();
            }
            if (errorJson.has("message")) {
                return errorJson.get("message").asText();
            }
            return errorBody;

        } catch (JsonProcessingException e) {
            LOGGER.debug("Could not parse error JSON from: {}", errorBody);
            return errorBody;
        }
    }

    private String extractResponseText(String responseBody) {
        try {
            ObjectNode responseJson = (ObjectNode) Constants.OBJECT_MAPPER.readTree(responseBody);
            if (responseJson.has("content")) {
                return responseJson.get("content")
                        .get(0)
                        .get("text")
                        .asText();
            }
            return "";
        } catch (JsonProcessingException cause) {
            LOGGER.error("Failed to parse response", cause);
            throw new RuntimeException("Failed to parse JSON response", cause);
        }
    }

    private Request buildRequest(String requestBody) {
        return new Request.Builder()
                .url(DEFAULT_API_URL)
                .addHeader("x-api-key", apiKey)
                .addHeader("Content-Type", "application/json")
                .addHeader("anthropic-version", ANTHROPIC_VERSION)
                .addHeader("anthropic-beta", ANTHROPIC_BETA)
                .post(RequestBody.create(
                        MediaType.parse("application/json"),
                        requestBody
                ))
                .build();
    }

    private String createCustomSettingsRequestBody(String userPrompt, String systemPrompt) {
        LOGGER.info("Creating custom settings request body");
        ObjectNode rootNode = Constants.OBJECT_MAPPER.createObjectNode();
        rootNode.put("model", DEFAULT_MODEL);
        rootNode.put("max_tokens", DEFAULT_MAX_TOKENS);
        rootNode.put("temperature", temperature);
        rootNode.put("top_p", top_p);
        rootNode.put("system", systemPrompt);

        // Create messages array with user prompt
        ArrayNode messagesArray = rootNode.putArray("messages");
        ObjectNode messageObject = Constants.OBJECT_MAPPER.createObjectNode();
        messageObject.put("role", "user");
        messageObject.put("content", userPrompt != null ? userPrompt : "");
        messagesArray.add(messageObject);

        try {
            return Constants.OBJECT_MAPPER.writerWithDefaultPrettyPrinter().writeValueAsString(rootNode);
        } catch (JsonProcessingException cause) {
            LOGGER.error("Failed to create custom settings request body:{}", cause.getMessage());
            throw new RuntimeException("Failed to create custom settings request body", cause);
        }
    }
}
