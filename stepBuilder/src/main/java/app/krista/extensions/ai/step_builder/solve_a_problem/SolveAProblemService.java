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

package app.krista.extensions.ai.step_builder.solve_a_problem;

import app.krista.extension.executor.ExtensionResponse;
import app.krista.extensions.ai.step_builder.constants.Constants;
import app.krista.extensions.ai.step_builder.dto.ExpectedOutput;
import app.krista.extensions.ai.step_builder.dto.InputVariable;
import app.krista.extensions.ai.step_builder.prompts.SolveAProblemPrompt;
import app.krista.extensions.ai.step_builder.service.LLMService;
import app.krista.extensions.ai.step_builder.constants.Constants;
import app.krista.extensions.ai.step_builder.utils.InputProcessor;
import app.krista.ksdk.files.FileRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectWriter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

import static app.krista.extensions.ai.step_builder.constants.Constants.DEFAULT_ZONE;
import static app.krista.extensions.ai.step_builder.utils.ExtensionUtils.createErrorResponse;

public class SolveAProblemService {

    private static final Logger LOGGER = LoggerFactory.getLogger(SolveAProblemService.class);
    private final ObjectWriter prettyPrinter = Constants.LENIENT_OBJECT_MAPPER.writerWithDefaultPrettyPrinter();
    private static final int UNIVERSAL_SAFE_LIMIT = 60_000;
    public static final Double temperature = 0.7;
    public static final Double top_k = 10.0;
    public static final Double top_p = 0.95;
    public static final int max_token = 2048;
    private final InputProcessor preprocessor;
    private final LLMService llmService;

    public SolveAProblemService(FileRepository fileRepository, LLMService llmService) {
        this.preprocessor = new InputProcessor(fileRepository);
        this.llmService = llmService;
    }

    /**
     * Solves a problem using LLM, processing text and image inputs, and formatting outputs.
     *
     * @param query               The problem statement.
     * @param inputVariables      JSON string of input variables.
     * @param expectedOutputsJson JSON string of expected outputs.
     * @return ExtensionResponse with the LLM result or error details.
     */
    public ExtensionResponse solve(String query, String inputVariables, String expectedOutputsJson) {
        try {
            Result result = getResult(query, inputVariables, expectedOutputsJson);
            if (result.largestPart() != null) {
                String message = "Input size exceeds the maximum limit (60,000 tokens). The largest component is: " + result.largestPart() + ". Please reduce the size by simplifying the query, removing unnecessary input variables, or splitting into multiple requests";
                LOGGER.error("Failing request: {}", message);
                return createErrorResponse(
                        message,
                        ExtensionResponse.Error.ExceptionType.INPUT_ERROR,
                        null,
                        Map.of(Constants.ERROR_MESSAGE, message)
                );
            }
            List<Map<String, String>> base64FileMap = preprocessor.getBase64FileMap();
            String rawLlmResponse = (!base64FileMap.isEmpty() || !result.ignoredFileMap().isEmpty())
                    ? llmService.getAnswerFromImages(base64FileMap, List.of(result.systemPrompt() + result.userPrompt()), "Provide JSON only", temperature, top_p, top_k, max_token)
                    : llmService.getAnswerFromLLMForSolveAProblem(List.of(result.systemPrompt()), result.userPrompt(), temperature, top_p, top_k, max_token);
            String processedLlmResponse = preprocessor.convertLlmOutputDatesToEpochs(rawLlmResponse, result.expectedOutputs(), DEFAULT_ZONE);
            String prettyPrintedResponse = prettyPrintJson(processedLlmResponse);
            LOGGER.info("Processed LLM Response:\n{}", prettyPrintedResponse);
            return new ExtensionResponse(
                    ExtensionResponse.Result.SUCCESS,
                    Map.of("Generated response", processedLlmResponse),
                    null, null, null);

        } catch (Exception cause) {
            LOGGER.error("LLM service failed: {}", cause.getMessage(), cause);
            return createErrorResponse(
                    cause.getMessage(),
                    ExtensionResponse.Error.ExceptionType.SYSTEM_ERROR,
                    Arrays.toString(cause.getStackTrace()),
                    Map.of(Constants.ERROR_MESSAGE, cause.getMessage()));
        }
    }

    /**
     * Processes the problem-solving request by parsing inputs, building prompts, and validating token limits.
     * Identifies the largest component if the total prompt exceeds the safe token limit.
     *
     * @param query the problem statement or query
     * @param inputVariables JSON string containing input variables with their values
     * @param expectedOutputsJson JSON string containing expected output specifications
     * @return a Result record containing parsed outputs, ignored files, prompts, and largest part if limit exceeded
     */
    public Result getResult(String query, String inputVariables, String expectedOutputsJson) {
        if (query == null) {
            query = "";
        }
        String problemStatement = query
                .replaceAll("(?i)<messageTemplate>", "")
                .replaceAll("(?i)</messageTemplate>", "")
                .trim();

        // Parse inputs
        List<ExpectedOutput> expectedOutputs = parseJson(expectedOutputsJson, new TypeReference<>() {
        });
        List<InputVariable> inputVariableList = parseJson(inputVariables, new TypeReference<>() {
        });

        // Build input variable map
        String inputText = problemStatement + inputVariableList + expectedOutputs.toString();
        Map<String, Object> inputVariableMap = preprocessor.buildInputVariableMap(inputVariableList, estimateTokens(inputText));
        LOGGER.info("Query: {}", problemStatement);
        LOGGER.info("Input Variables : {}", inputVariableMap);
        LOGGER.info("Expected Outputs: {}", expectedOutputs);

        // Check for ignored files
        Map<String, String> ignoredFileMap = preprocessor.getIgnoredFileMap();
        String ignoredFiles = buildIgnoredFilesExplanation(ignoredFileMap);
        LOGGER.info("Ignored File : {}", ignoredFiles);
        // Generate prompt
        String systemPrompt = SolveAProblemPrompt.getSystemPrompt();
        String userPrompt = SolveAProblemPrompt.getUserPrompt(query, inputVariableMap.toString(), ignoredFiles, expectedOutputs);
        String largestPart = checkPromptAndParts(systemPrompt + userPrompt, problemStatement, inputVariableList, expectedOutputs);
        return new Result(expectedOutputs, ignoredFileMap, systemPrompt, userPrompt, largestPart);
    }

    public record Result(List<ExpectedOutput> expectedOutputs, Map<String, String> ignoredFileMap, String systemPrompt,
                         String userPrompt, String largestPart) {
    }


    /**
     * Parses JSON into the specified type, returning an empty list for null/empty input.
     */
    private <T> T parseJson(String json, TypeReference<T> typeRef) {
        try {
            if (json == null || json.trim().isEmpty() || json.trim().equalsIgnoreCase("null")) {
                return Constants.LENIENT_OBJECT_MAPPER.readValue("[]", typeRef);
            }
            return Constants.LENIENT_OBJECT_MAPPER.readValue(json, typeRef);
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Builds an explanation for ignored files.
     */
    private String buildIgnoredFilesExplanation(Map<String, String> ignoredFileMap) {
        if (ignoredFileMap == null || ignoredFileMap.isEmpty()) return "";

        StringBuilder sb = new StringBuilder("\nIgnored files:\n");
        sb.append("\n Some files were ignored due to the following reasons:\n");
        for (Map.Entry<String, String> entry : ignoredFileMap.entrySet()) {
            sb.append("- ").append(entry.getKey()).append("-> ").append(entry.getValue()).append("\n");
        }
        sb.append("Record its filename and reason only in the explanation and reduce confidence score");
        return sb.toString();
    }


    /**
     * Validates that the total prompt size doesn't exceed the safe token limit (60,000 tokens).
     * If the limit is exceeded, identifies the largest component (query, input variable, or expected output).
     *
     * @param prompt the complete prompt string to validate
     * @param query the problem statement
     * @param inputVariableList list of input variables
     * @param expectedOutputs list of expected outputs
     * @return the name of the largest component if limit exceeded, null otherwise
     */
    private String checkPromptAndParts(String prompt, String query, List<InputVariable> inputVariableList, List<ExpectedOutput> expectedOutputs) {
        int estimatedTokens = estimateTokens(prompt);
        LOGGER.info("Estimated tokens: {} (safe limit: {})", estimatedTokens, UNIVERSAL_SAFE_LIMIT);

        if (estimatedTokens <= UNIVERSAL_SAFE_LIMIT) {
            return null;
        }
        LOGGER.error("Total prompt size exceeds safe limit ({} tokens)", estimatedTokens);
        String largestPartName = "Query";
        int largestSize = (query != null) ? query.length() : 0;

        for (InputVariable iv : inputVariableList) {
            int size = (iv.getValue() != null) ? iv.getValue().toString().length() : 0;
            if (size > largestSize) {
                largestSize = size;
                largestPartName = "Input Variable: " + (iv.getAiContextVariable().getName() != null ? iv.getAiContextVariable().getName() : "unknown");
            }
        }

        for (ExpectedOutput eo : expectedOutputs) {
            int size = eo.toString().length();
            if (size > largestSize) {
                largestSize = size;
                largestPartName = "Expected Output: " + eo.getAiContextVariable().getName();
            }
        }
        return largestPartName;
    }

    /**
     * Estimates the number of tokens in a text string using a simple heuristic (1 token ≈ 4 characters).
     * This is a rough approximation used for token limit validation.
     *
     * @param text the text to estimate tokens for
     * @return the estimated number of tokens
     */
    private int estimateTokens(String text) {
        return (text != null) ? text.length() / 4 : 0;
    }

    /**
     * Pretty-prints a JSON string for better readability in logs.
     * If parsing fails, returns the original string.
     *
     * @param json the JSON string to format
     * @return the pretty-printed JSON string, or the original if formatting fails
     */
    private String prettyPrintJson(String json) {
        if (json == null || json.trim().isEmpty()) {
            return json;
        }
        try {
            Object parsedJson = Constants.LENIENT_OBJECT_MAPPER.readValue(json, Object.class);
            return prettyPrinter.writeValueAsString(parsedJson);
        } catch (Exception e) {
            LOGGER.warn("Failed to pretty-print JSON: {}. Returning original string.", e.getMessage());
            return json;
        }
    }


}
