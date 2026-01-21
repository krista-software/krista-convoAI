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
import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonSyntaxException;
import okhttp3.*;
import org.apache.commons.lang3.builder.ReflectionToStringBuilder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import static app.krista.extensions.ai.step_builder.service.LlmConstants.*;

public class OpenAiService {

    private static final Logger LOGGER = LoggerFactory.getLogger(OpenAiService.class);
    private static final String V1_CHAT_URL = "https://api.openai.com/v1/chat/completions";
    private final String apiKey;
    private static final String modelName = GPT_4;
    private static final TestConfiguration config = TestConfiguration.getInstance();


    public OpenAiService() {
        this.apiKey = config.getOpenAiApiKey();
        validateConfiguration();
    }

    /**
     * Validate that required configuration is present
     */
    private void validateConfiguration() {
        if (apiKey == null || apiKey.trim().isEmpty()) {
            throw new IllegalStateException("OpenAI API key is not configured. Please set it in test.properties. Use test.properties.template as a reference.");
        }

        LOGGER.info("OpenAI service initialized with model: {}", modelName);
    }

    public static class ChatGPTResponse {
        public String id;
        public String object;
        public long created;
        public String model;
        public List<Choice> choices;

        public static class Choice {
            public static class Message {
                public String role;
                public String content;

                public String getRole() {
                    return role;
                }

                public String getContent() {
                    return content;
                }

                @Override
                public String toString() {
                    return ReflectionToStringBuilder.toString(this);
                }
            }

            public Message message;
            public String finish_reason;
            public int index;

            public Message getMessage() {
                return message;
            }

            public String getFinishReason() {
                return finish_reason;
            }

            public int getIndex() {
                return index;
            }

            @Override
            public String toString() {
                return ReflectionToStringBuilder.toString(this);
            }
        }

        public String getId() {
            return id;
        }

        public String getObject() {
            return object;
        }

        public long getCreated() {
            return created;
        }

        public String getModel() {
            return model;
        }

        public List<Choice> getChoices() {
            return choices;
        }

        public String getAnswer() {
            if (choices != null && !choices.isEmpty()) {
                return choices.getFirst().getMessage().getContent();
            }
            return "N/A";
        }

        @Override
        public String toString() {
            return ReflectionToStringBuilder.toString(this);
        }
    }

    public ExtensionResponse getAnswerFromOpenAi(String userPrompt, String systemPrompt) {
        JsonObject finalPrompt = new JsonObject();
        JsonArray messages = new JsonArray();

        // Add system prompt if provided
        if (systemPrompt != null && !systemPrompt.isBlank()) {
            JsonObject systemMessage = new JsonObject();
            systemMessage.addProperty("role", "system");
            systemMessage.addProperty("content", systemPrompt);
            messages.add(systemMessage);
        }

        // Add user prompt
        JsonObject userMessage = new JsonObject();
        userMessage.addProperty("role", "user");
        userMessage.addProperty("content", userPrompt != null ? userPrompt : "");
        messages.add(userMessage);

        finalPrompt.add("messages", messages);

        String llmResponse = queryModelWithSettings(finalPrompt.toString(), temperature, top_k, top_p, (double) DEFAULT_MAX_TOKENS, false);
        return new ExtensionResponse(
                ExtensionResponse.Result.SUCCESS,
                Map.of("LLM Response", llmResponse),
                null, null, null
        );
    }

    public String queryModelWithSettings(String prompt, Double temperature, Double topK, Double topP,
                                         Double maxTokens, boolean withImage) {
        try {
            ChatGPTResponse response = executeWithSettings(prompt, apiKey, modelName,
                    temperature, topK, topP, maxTokens, withImage);
            if (response == null) {
                return "Sorry. We goofed up while processing that request. Please try again. If this continues, please contact support.";
            } else {
                return response.getAnswer();
            }
        } catch (IOException ioe) {
            LOGGER.error("OpenAI API request failed", ioe);
            return "Sorry. Our AI Service is overwhelmed with requests right now. Please try again soon.";
        }
    }

    public ChatGPTResponse executeWithSettings(String rawDocumentJson, String apiKey, String modelName,
                                               Double temperature, Double topK, Double topP, Double maxTokens,
                                               boolean withImage) throws IOException {

        rawDocumentJson = addModelParametersWithSettings(rawDocumentJson, modelName, temperature,
                topK, topP, maxTokens, withImage);

        MediaType mediaType = MediaType.parse("application/json; charset=utf-8");
        RequestBody body = RequestBody.create(mediaType, rawDocumentJson);
        Request request = new Request.Builder()
                .url(V1_CHAT_URL)
                .addHeader("Authorization", "Bearer " + apiKey)
                .addHeader("Content-Type", "application/json; charset=utf-8")
                .addHeader("Accept", "application/json; charset=utf-8")
                .post(body)
                .build();

        OkHttpClient.Builder builder = new OkHttpClient.Builder()
                .connectTimeout(10, TimeUnit.SECONDS)
                .readTimeout(60, TimeUnit.SECONDS);
        OkHttpClient httpClient = builder.build();
        try (Response response = httpClient.newCall(request).execute()) {
            ResponseBody responseBody = response.body();
            String responseJson = responseBody == null ? null : responseBody.string();

            if (response.code() == 429) {
                throw new IOException("Rate limit exceeded, we'll slow down right here and try again.");
            }

            if (response.code() != 200) {
                JsonObject errorResponse = new Gson().fromJson(responseJson, JsonObject.class);
                String errorMessage = errorResponse.get("error").getAsJsonObject().get("message").getAsString();
                throw new IllegalArgumentException(errorMessage);
            }

            ChatGPTResponse chat = new Gson().fromJson(responseJson, ChatGPTResponse.class);
            if (chat.getChoices() == null || chat.getChoices().isEmpty()) {
                return null;
            }
            if (chat.getChoices().size() > 1) {
                LOGGER.info("We received > 1 choice but only replying with the first");
            }
            return chat;
        }
    }

    private String addModelParametersWithSettings(String rawDocumentJson, String modelName,
                                                  Double temperature, Double topK, Double topP,
                                                  Double maxTokens, boolean withImage) {
        try {
            JsonObject json = new Gson().fromJson(rawDocumentJson, JsonObject.class);
            json.addProperty("model", getModelName(modelName, withImage));
            json.addProperty("temperature", temperature);
            json.addProperty("top_p", topP);
            json.addProperty("max_tokens", maxTokens.intValue());
            // Note: OpenAI API doesn't support top_k parameter, so we ignore it
            // but keep the parameter for compatibility with other LLM providers
            return json.toString();
        } catch (JsonSyntaxException cause) {
            LOGGER.error("Failed to parse JSON prompt", cause);
            throw new IllegalArgumentException("Input prompt was not in the correct format!");
        }
    }

    private String getModelName(String modelDisplayName, boolean withImage) {
        if (withImage) {
            return "gpt-4o-mini"; // vision-capable small model
        }
        return switch (modelDisplayName) {
            case GPT_4 -> "gpt-4.1";
            case GPT_35 -> "gpt-3.5-turbo";
            case GPT_LATEST -> "gpt-4o";
            case GPT_4_1_MINI -> "gpt-4.1-mini";
            default -> "gpt-4.1"; // safe fallback
        };
    }

}
