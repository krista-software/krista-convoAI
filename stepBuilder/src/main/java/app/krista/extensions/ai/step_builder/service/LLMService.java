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
import app.krista.extension.executor.Invoker;
import app.krista.extensions.ai.step_builder.constants.Constants;
import app.krista.extensions.ai.step_builder.dto.Pair;
import com.google.gson.JsonObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;
import java.util.concurrent.ExecutionException;

import static app.krista.extensions.ai.step_builder.constants.Constants.*;

public class LLMService {

    public static final String ROLE_SYS = "system";
    public static final String ROLE_USER = "user";
    private static List<Pair<String, String>> messages;
    private static final Logger LOGGER = LoggerFactory.getLogger(LLMService.class);
    private static Invoker self;
    private static Invoker textInvoker;
    private static Invoker mediaInvoker;
    private static LLMService llmServiceObj;


    /**
     * Gets or creates the singleton instance of LLMService with the specified invokers.
     * This method is thread-safe and ensures only one instance exists.
     *
     * @param invoker the self invoker reference for the extension
     * @param textCentricInvoker the invoker for Text-Centric LLM operations
     * @param multiMediaInvoker the invoker for Multi-Media LLM operations (image generation)
     * @return the singleton LLMService instance
     */
    public static synchronized LLMService getInstance(Invoker invoker, Invoker textCentricInvoker, Invoker multiMediaInvoker) {
        if (llmServiceObj == null) {
            self = invoker;
            textInvoker = textCentricInvoker;
            mediaInvoker = multiMediaInvoker;
            llmServiceObj = new LLMService();
        }
        return llmServiceObj;
    }

    /**
     * Gets the existing singleton instance of LLMService.
     *
     * @return the singleton LLMService instance, or null if not yet initialized
     */
    public static LLMService getInstance() {
        return llmServiceObj;
    }

    /**
     * Add message to the list to be provided to ChatGPT with system/user role. Divide bigger message in chunks of maximum 4000 char
     *
     * @param role:    Role of message provider possibly system/user/assistant
     * @param message: Message content for setting ChatGPT context
     */
    private static void addMessage(String role, String message) {
        if (message.length() < 4000) {
            messages.add(new Pair<>(role, message));
        } else {
            List<String> lines = splitString(message, 4000);
            for (String str : lines) {
                messages.add(new Pair<>(role, str));
            }
        }
    }

    /**
     * Constructs a prompt formatted appropriately for the configured LLM provider.
     * Different LLM providers require different prompt formats:
     * - Claude: Simple concatenation of context and query
     * - Krista LLM: Wrapped in &lt;INST&gt; tags
     * - Others: JSON format with role-based messages
     *
     * @param context list of context strings to provide as system messages
     * @param query the user query to append
     * @return the formatted prompt string ready for the LLM
     */
    private String getPrompt(List<String> context, String query) {
        if (textInvoker.getExtension().getExtensionId().equals(CLAUDE_LLM_EXTENSION_ID)) {
            return String.join(" ", context) + query;
        }
        messages = new LinkedList<>();
        for (String c : context) {
            addMessage(ROLE_SYS, c);
        }
        if (query != null && !query.isEmpty()) {
            addMessage(ROLE_USER, query);
        }
        String prompt = convertPromptToJson();
        if (LOGGER.isDebugEnabled()) {
            LOGGER.debug("prompt: {}", prompt);
        }
        if (textInvoker.getExtension().getExtensionId().equals(KRISTA_LLM_EXTENSION_ID)) {
            return "<INST>" + prompt + "</INST>";
        }
        return prompt;
    }

    /**
     * Sends a query to the Text-Centric LLM with the provided context and retrieves the response.
     * Automatically strips markdown code block formatting from JSON responses.
     *
     * @param context list of context strings to provide background information to the LLM
     * @param question the question or query to ask the LLM
     * @return the LLM's response as a string, with JSON formatting cleaned if present
     * @throws RuntimeException if the LLM service returns no response
     * @throws RuntimeException if the LLM request fails
     */
    public String getAnswerFromLLM(List<String> context, String question) {
        if (context != null && !context.isEmpty()) {
            String prompt = getPrompt(context, question);
            Map<String, Object> input = new HashMap<>();
            input.put("Prompt", prompt);
            try {
                ExtensionResponse extensionResponse = textInvoker.handleCatalogRequestV2(ASK_LLM_REQUEST_ID, false, input).get();
                if (extensionResponse == null) {
                    throw new RuntimeException("LLM service returned no response. Please verify the Text-Centric LLM is configured correctly and try again");
                }
                if (extensionResponse.getResult().equals(ExtensionResponse.Result.FAILURE)) {
                    if (extensionResponse.getError() != null) {
                        throw new RuntimeException(self.getInvokerName() + " > " + textInvoker.getInvokerName() + " failed: " + extensionResponse.getError().getErrorMessage() + ". Check your LLM configuration and credentials");
                    }
                }
                String answer = (String) extensionResponse.getResponseValue().get("LLM Response");
                LOGGER.info("Answer: {}", answer);
                if (answer != null && answer.startsWith("```json")) {
                    return answer.replaceAll("```json", "").replace("```", "");
                }
                return answer;
            } catch (InterruptedException | ExecutionException cause) {
                throw new RuntimeException(cause);
            }
        }
        return null;
    }

    /**
     * Sends a query to the Text-Centric LLM with advanced parameters for the "Solve a Problem" feature.
     * Attempts to use the advanced ASK_LLM_2 catalog request with temperature, top_p, top_k, and max_tokens parameters.
     * Falls back to the basic ASK_LLM request if the advanced request is not available.
     *
     * @param context list of context strings to provide background information
     * @param question the problem statement or query
     * @param temperature controls randomness in responses (0.0 = deterministic, 1.0 = creative)
     * @param top_p nucleus sampling parameter for response diversity
     * @param top_k limits vocabulary selection to top K tokens
     * @param max_token maximum number of tokens in the response
     * @return the LLM's response as a string, with JSON formatting cleaned if present
     * @throws RuntimeException if the LLM service returns no response
     * @throws RuntimeException if the LLM request fails
     */
    public String getAnswerFromLLMForSolveAProblem(List<String> context, String question, Double temperature, Double top_p, Double top_k, int max_token) {
        if (context != null && !context.isEmpty()) {
            String prompt = getPrompt(context, question);
            Map<String, Object> input = new HashMap<>();
            input.put("User Prompt", question);
            input.put("System Prompt", context.toString());
            input.put("Temperature", temperature);
            input.put("Top P", top_p);
            input.put("Top K", top_k);
            input.put("Max Tokens", max_token);
            try {
                ExtensionResponse extensionResponse;
                try {
                    LOGGER.info("Using catalog request with Id: {} to solve the problem.", ASK_LLM_2_REQUEST_ID);
                    extensionResponse = textInvoker.handleCatalogRequestV2(ASK_LLM_2_REQUEST_ID, false, input).get();
                } catch (ExecutionException e) {
                    LOGGER.error("Error occurred while invoking LLM with new request with catalog Id:{}, {}", ASK_LLM_2_REQUEST_ID, e.getMessage(), e);
                    if (e.getCause() instanceof NoSuchElementException) {
                        LOGGER.info("Using default catalog request with Id:{}", ASK_LLM_REQUEST_ID);
                        extensionResponse = textInvoker.handleCatalogRequestV2(ASK_LLM_REQUEST_ID, false, Map.of("Prompt", prompt)).get();
                    } else {
                        throw new RuntimeException("LLM request failed: " + e.getMessage() + ". Please check your LLM service connectivity and configuration", e);
                    }
                }
                if (extensionResponse == null) {
                    throw new RuntimeException("LLM service returned no response. Please verify the Text-Centric LLM is configured correctly and try again");
                }
                if (extensionResponse.getResult().equals(ExtensionResponse.Result.FAILURE)) {
                    if (extensionResponse.getError() != null) {
                        throw new RuntimeException(self.getInvokerName() + " > " + textInvoker.getInvokerName() + " failed: " + extensionResponse.getError().getErrorMessage() + ". Check your LLM configuration and credentials");
                    }
                }
                String answer = (String) extensionResponse.getResponseValue().get("LLM Response");
                LOGGER.info("LLM Response: {}", extensionResponse.getResponseValue());
                LOGGER.info("Answer: {}", answer);
                if (answer != null && answer.startsWith("```json")) {
                    return answer.replaceAll("```json", "").replace("```", "");
                }
                return answer;
            } catch (InterruptedException | ExecutionException cause) {
                LOGGER.error("Error occurred while fetching answer from LLM: {}", cause.getMessage(), cause);
                throw new RuntimeException(cause);
            }
        }
        return null;
    }

    /**
     * Sends a multi-modal query to the Text-Centric LLM with both images and text context.
     * Requires an LLM that supports vision capabilities (e.g., GPT-4 Vision, Claude with vision).
     *
     * @param base64Images list of maps containing base64-encoded images with metadata
     * @param context list of context strings to provide background information
     * @param question the question to ask about the images
     * @param temperature controls randomness in responses (0.0 = deterministic, 1.0 = creative)
     * @param top_p nucleus sampling parameter for response diversity
     * @param top_k limits vocabulary selection to top K tokens
     * @param max_token maximum number of tokens in the response
     * @return the LLM's response as a string, with JSON formatting cleaned if present
     * @throws RuntimeException if the LLM service returns no response or doesn't support image analysis
     * @throws RuntimeException if the LLM request fails
     */
    public String getAnswerFromImages(List<Map<String, String>> base64Images, List<String> context, String question, Double temperature, Double top_p, Double top_k, int max_token) {
        if (context != null && !context.isEmpty()) {
            Map<String, Object> input = new HashMap<>();
            input.put("Base64 Encoded Images", base64Images);
            input.put("Question", question);
            input.put("Context", context.toString());
            input.put("Temperature", temperature);
            input.put("Top P", top_p);
            input.put("Top K", top_k);
            input.put("Max Tokens", max_token);
            try {
                ExtensionResponse extensionResponse = textInvoker.handleCatalogRequestV2(ASK_QUESTION_FROM_IMAGES_REQUEST_ID, false, input).get();
                if (extensionResponse == null) {
                    throw new RuntimeException("LLM service returned no response for image analysis. Please verify the Text-Centric LLM supports image processing and is configured correctly");
                }
                if (extensionResponse.getResult().equals(ExtensionResponse.Result.FAILURE)) {
                    if (extensionResponse.getError() != null) {
                        throw new RuntimeException(self.getInvokerName() + " > " + textInvoker.getInvokerName() + " image analysis failed: " + extensionResponse.getError().getErrorMessage() + ". Ensure your LLM supports vision capabilities");
                    }
                }
                String answer = (String) extensionResponse.getResponseValue().get("Answer");
                LOGGER.info("Answer: {}", answer);
                if (answer != null && answer.startsWith("```json")) {
                    return answer.replaceAll("```json", "").replace("```", "");
                }
                return answer;
            } catch (InterruptedException | ExecutionException cause) {
                throw new RuntimeException(cause);
            }
        }
        return null;
    }

    /**
     * Generates an image using the Multi-Media LLM based on the provided text prompt.
     * Requires a Multi-Media LLM that supports image generation (e.g., DALL-E, Stable Diffusion).
     *
     * @param prompt the text description of the image to generate
     * @return the media ID (URL) of the generated image, or null if generation fails
     * @throws RuntimeException if image generation fails or the Multi-Media LLM doesn't support it
     */
    public String generateImageFromLLM(String prompt) {
        try {
            if (mediaInvoker == null) {
                return null;
            }
            ExtensionResponse extensionResponse = mediaInvoker.handleCatalogRequestV2(GENERATE_IMAGE_REQUEST_ID, false, Map.of("Prompt", prompt)).get();
            if (extensionResponse == null) {
                return null;
            }
            if (extensionResponse.getResult().equals(ExtensionResponse.Result.FAILURE)) {
                if (extensionResponse.getError() != null) {
                    throw new RuntimeException(self.getInvokerName() + " > " + mediaInvoker.getInvokerName() + " image generation failed: " + extensionResponse.getError().getErrorMessage() + ". Verify your Multi-Media LLM supports image generation");
                } else {
                    return null;
                }
            }
            Object mediaId = extensionResponse.getResponseValue().get("Media Id");
            return mediaId != null ? (String) mediaId : null;
        } catch (Exception cause) {
            LOGGER.error("Failed to generate image: {} ", cause);
            throw new RuntimeException("Image generation failed: " + cause.getMessage() + ". Please check your Multi-Media LLM configuration and ensure it supports image generation");
        }
    }

    /**
     * Split a line of text in lines no longer than maxLength characters
     *
     * @param stringToSplit the line of text to split
     * @param maxLength     the maximum length of each resulting line of text
     * @return A List of strings representing the split text
     */
    public static List<String> splitString(String stringToSplit, int maxLength) {
        String text = stringToSplit;
        List<String> lines = new ArrayList<>();
        while (text.length() > maxLength) {
            int spaceAt = maxLength - 1;
            // find the last space before the maxLength
            for (int i = maxLength - 1; i > 0; i--) {
                if (Character.isWhitespace(text.charAt(i))) {
                    spaceAt = i;
                    break;
                }
            }
            lines.add(text.substring(0, spaceAt));
            text = text.substring(spaceAt + 1);
        }
        lines.add(text);
        return lines;
    }

    /**
     * Converts the accumulated messages into a JSON format expected by most LLM APIs.
     * Creates a JSON object with a "messages" array containing role-content pairs.
     *
     * @return JSON string representation of the messages
     */
    private String convertPromptToJson() {
        JsonObject jsonObject = new JsonObject();
        List<JsonObject> messageList = new ArrayList<>();
        for (Pair<String, String> message : messages) {
            JsonObject messageJson = new JsonObject();
            messageJson.addProperty("role", message.getKey());
            messageJson.addProperty("content", message.getValue());
            messageList.add(messageJson);
        }
        jsonObject.add("messages", Constants.GSON.toJsonTree(messageList));
        return jsonObject.toString();
    }
}
