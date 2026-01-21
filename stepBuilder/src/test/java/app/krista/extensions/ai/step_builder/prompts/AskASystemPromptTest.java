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

package app.krista.extensions.ai.step_builder.prompts;

import app.krista.extensions.ai.step_builder.dto.AIContextVariable;
import app.krista.extensions.ai.step_builder.service.LLMService;
import app.krista.extensions.ai.step_builder.service.PromptProviderFactory;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.gson.Gson;
import org.jetbrains.annotations.NotNull;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static app.krista.extensions.ai.step_builder.constants.StepType.ASK_A_SYSTEM;
import static org.junit.Assert.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@SuppressWarnings("unchecked")
@Disabled
class AskASystemPromptTest {

    private final Gson GSON = new Gson();

    AskASystemPromptTest() {
    }

    @SuppressWarnings("unchecked")
    @Test
    void testGetSessionForActiveUser() throws Exception {
        List<AIContextVariable> variables = List.of(
                new AIContextVariable("Customer Id", "Text", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Years as customer", "Number", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Annual spend", "Number", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Number of devices", "Number", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Device type", "Text", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Payment history", "Text", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Discount decision", "Text", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Discount decision Confidence score", "Number", "current", Map.of(), new ArrayList<>())
        );

        String requestJson1 = "{\"requestName\":\"Get Session for active user\",\"inputs\":{},\"extensionName\":\"Active SessionManager\"}";
        String requestJson2 = "{\"requestName\":\"Get Session inbox id\",\"inputs\":{\"first\":{\"name\":\"AccountId\",\"type\":\"Text\"}},\"extensionName\":\"Active SessionManager\"}";
        String requestJson3 = "{\"requestName\":\"Get Session inbox id for active user\",\"inputs\":{\"first\":{\"name\":\"SessionId\",\"type\":\"Text\"}},\"extensionName\":\"Active SessionManager\"}";

        Map<?, ?> map1 = GSON.fromJson(requestJson1, Map.class);
        Map<String, Object> map2 = GSON.fromJson(requestJson2, Map.class);
        Map<String, Object> map3 = GSON.fromJson(requestJson3, Map.class);

        Map<String, Object> requests = new HashMap<>();
        requests.put("Get Session for active user", map1);
        requests.put("Get Session inbox id", map2);
        requests.put("Get Session inbox id for active user", map3);

        String query = "I need session for active user";

        Map<String, Object> request2 = new HashMap<>();
        request2.put("requests", requests);
        String answer = getResponseFromChatGPT(query, variables, request2);

        ObjectMapper objectMapper = new ObjectMapper();
        Map<String, Object> map = objectMapper.readValue(answer, Map.class);

        assertNotNull(map.get("matchedRequest"));
        assertNotNull(map.get("inputParams"));
        assertEquals("Get Session for active user", map.get("matchedRequest"));
    }

    @SuppressWarnings("unchecked")
    @Test
    void testGetSessionInboxIdForCustomerId() throws Exception {
        List<AIContextVariable> variables = List.of(
                new AIContextVariable("Customer Id", "Text", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Years as customer", "Number", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Annual spend", "Number", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Number of devices", "Number", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Device type", "Text", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Payment history", "Text", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Discount decision", "Text", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Discount decision Confidence score", "Number", "current", Map.of(), new ArrayList<>())
        );

        String requestJson1 = "{\"requestName\":\"Get Session for active user\",\"inputs\":{},\"extensionName\":\"Active SessionManager\"}";
        String requestJson2 = "{\"requestName\":\"Get Session inbox id\",\"inputs\":{\"first\":{\"name\":\"AccountId\",\"type\":\"Text\"}},\"extensionName\":\"Active SessionManager\"}";
        String requestJson3 = "{\"requestName\":\"Get Session inbox id for active user\",\"inputs\":{\"first\":{\"name\":\"SessionId\",\"type\":\"Text\"}},\"extensionName\":\"Active SessionManager\"}";

        Map<?, ?> map1 = GSON.fromJson(requestJson1, Map.class);
        Map<String, Object> map2 = GSON.fromJson(requestJson2, Map.class);
        Map<String, Object> map3 = GSON.fromJson(requestJson3, Map.class);

        Map<String, Object> requests = new HashMap<>();
        requests.put("Get Session for active user", map1);
        requests.put("Get Session inbox id", map2);
        requests.put("Get Session inbox id for active user", map3);

        String query = "I need session inbox id for customer id";

        Map<String, Object> request2 = new HashMap<>();
        request2.put("requests", requests);
        String answer = getResponseFromChatGPT(query, variables, request2);

        ObjectMapper objectMapper = new ObjectMapper();
        Map<String, Object> map = objectMapper.readValue(answer, Map.class);

        assertNotNull(map.get("matchedRequest"));
        assertNotNull(map.get("inputParams"));
        assertEquals("Get Session inbox id", map.get("matchedRequest"));
    }

    @SuppressWarnings("unchecked")
    @Test
    void testGetSessionInboxIdForActiveUserWithSessionId() throws Exception {
        List<AIContextVariable> variables = List.of(
                new AIContextVariable("Customer Id", "Text", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Years as customer", "Number", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Annual spend", "Number", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Number of devices", "Number", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Device type", "Text", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Payment history", "Text", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Discount decision", "Text", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Discount decision Confidence score", "Number", "current", Map.of(), new ArrayList<>())
        );

        String requestJson1 = "{\"requestName\":\"Get Session for active user\",\"inputs\":{},\"extensionName\":\"Active SessionManager\"}";
        String requestJson2 = "{\"requestName\":\"Get Session inbox id\",\"inputs\":{\"first\":{\"name\":\"AccountId\",\"type\":\"Text\"}},\"extensionName\":\"Active SessionManager\"}";
        String requestJson3 = "{\"requestName\":\"Get Session inbox id for active user\",\"inputs\":{\"first\":{\"name\":\"SessionId\",\"type\":\"Text\"}},\"extensionName\":\"Active SessionManager\"}";

        Map<?, ?> map1 = GSON.fromJson(requestJson1, Map.class);
        Map<String, Object> map2 = GSON.fromJson(requestJson2, Map.class);
        Map<String, Object> map3 = GSON.fromJson(requestJson3, Map.class);

        Map<String, Object> requests = new HashMap<>();
        requests.put("Get Session for active user", map1);
        requests.put("Get Session inbox id", map2);
        requests.put("Get Session inbox id for active user", map3);

        String query = "I need session inbox id for active user whose session is SESSION_ID_23fwhb23f23f3";

        Map<String, Object> request2 = new HashMap<>();
        request2.put("requests", requests);
        String answer = getResponseFromChatGPT(query, variables, request2);

        ObjectMapper objectMapper = new ObjectMapper();
        Map<String, Object> map = objectMapper.readValue(answer, Map.class);

        assertNotNull(map.get("matchedRequest"));
        assertNotNull(map.get("inputParams"));
        assertEquals("Get Session inbox id for active user", map.get("matchedRequest"));
    }

    @SuppressWarnings("unchecked")
    @Test
    void testGenerateSpreadsheetWithFileType() throws Exception {
        List<AIContextVariable> variables = List.of(
                new AIContextVariable("Sheet Id", "Text", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Sheet Name", "Text", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Annual spend", "Number", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Account details", "List", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Device type", "Text", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Payment history", "Text", "current", Map.of(), new ArrayList<>())
        );

        String requestJson1 = "{\"requestName\":\"Generate Spreadsheet\",\"inputs\":{\"first\":{\"name\":\"Data\",\"type\":\"File\"},\"second\":{\"name\":\"File type\",\"type\":\"Text\"}},\"extensionName\":\"Outlook Extension\"}";
        String requestJson2 = "{\"requestName\":\"Parse Spreadsheet\",\"inputs\":{\"first\":{\"name\":\"File\",\"type\":\"File\"},\"second\":{\"name\":\"Sheet Name\",\"type\":\"Text\"},\"third\":{\"name\":\"Has Header\",\"type\":\"Boolean\"}},\"extensionName\":\"Outlook Extension\"}";

        Map<?, ?> map1 = GSON.fromJson(requestJson1, Map.class);
        Map<String, Object> map2 = GSON.fromJson(requestJson2, Map.class);

        Map<String, Object> requests = new HashMap<>();
        requests.put("Generate Spreadsheet", map1);
        requests.put("Parse Spreadsheet", map2);

        String query = "generate a spread sheet with name 'Accounts data' and type of csv";

        Map<String, Object> request2 = new HashMap<>();
        request2.put("requests", requests);
        String answer = getResponseFromChatGPT(query, variables, request2);
        ObjectMapper objectMapper = new ObjectMapper();
        Map<String, Object> map = objectMapper.readValue(answer, Map.class);

        assertNotNull(map.get("matchedRequest"));
        assertNotNull(map.get("inputParams"));
        assertEquals("Generate Spreadsheet", map.get("matchedRequest"));
    }

    @SuppressWarnings("unchecked")
    @Test
    void testGenerateSpreadsheetWithSheetNameAndFileType() throws Exception {
        List<AIContextVariable> variables = List.of(
                new AIContextVariable("Sheet Id", "Text", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Sheet Name", "Text", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Annual spend", "Number", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Account details", "List", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Device type", "Text", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Payment history", "Text", "current", Map.of(), new ArrayList<>())
        );

        String requestJson1 = "{\"requestName\":\"Generate Spreadsheet\",\"inputs\":{\"first\":{\"name\":\"Data\",\"type\":\"File\"},\"second\":{\"name\":\"File type\",\"type\":\"Text\"}},\"extensionName\":\"Outlook Extension\"}";
        String requestJson2 = "{\"requestName\":\"Parse Spreadsheet\",\"inputs\":{\"first\":{\"name\":\"File\",\"type\":\"File\"},\"second\":{\"name\":\"Sheet Name\",\"type\":\"Text\"},\"third\":{\"name\":\"Has Header\",\"type\":\"Boolean\"}},\"extensionName\":\"Outlook Extension\"}";

        Map<?, ?> map1 = GSON.fromJson(requestJson1, Map.class);
        Map<String, Object> map2 = GSON.fromJson(requestJson2, Map.class);

        Map<String, Object> requests = new HashMap<>();
        requests.put("Generate Spreadsheet", map1);
        requests.put("Parse Spreadsheet", map2);

        String query = "generate a spread sheet with name sheet name and type of xlsx";
        Map<String, Object> request2 = new HashMap<>();
        request2.put("requests", requests);
        String answer = getResponseFromChatGPT(query, variables, request2);

        ObjectMapper objectMapper = new ObjectMapper();
        Map<String, Object> map = objectMapper.readValue(answer, Map.class);

        assertNotNull(map.get("matchedRequest"));
        assertNotNull(map.get("inputParams"));
        assertEquals("Generate Spreadsheet", map.get("matchedRequest"));
    }

    @NotNull
    private static Map<String, Map<String, Object>> getStringMapMap() {
        Map<String, Map<String, Object>> requests = new HashMap<>();

        // "Generate Spreadsheet" request
        Map<String, Object> generateSpreadsheet = new HashMap<>();
        generateSpreadsheet.put("requestName", "Generate Spreadsheet");

        Map<String, String> generateSpreadsheetInputs = new HashMap<>();
        generateSpreadsheetInputs.put("Data", "File");
        generateSpreadsheetInputs.put("File type", "Text");
        generateSpreadsheet.put("inputs", generateSpreadsheetInputs);

        generateSpreadsheet.put("extensionName", "SpreadsheetExtension");
        requests.put("Generate Spreadsheet", generateSpreadsheet);

        // "Parse Spreadsheet" request
        Map<String, Object> parseSpreadsheet = getParseSpreadsheet();
        requests.put("Parse Spreadsheet", parseSpreadsheet);
        return requests;
    }

    private static Map<String, Object> getParseSpreadsheet() {
        Map<String, Object> parseSpreadsheet = new HashMap<>();
        parseSpreadsheet.put("requestName", "Parse Spreadsheet");

        Map<String, String> parseSpreadsheetInputs = new HashMap<>();
        parseSpreadsheetInputs.put("File", "File");
        parseSpreadsheetInputs.put("Sheet Name", "Text");
        parseSpreadsheetInputs.put("Has Header", "Boolean");
        parseSpreadsheet.put("inputs", parseSpreadsheetInputs);

        parseSpreadsheet.put("extensionName", "SpreadsheetParserExtension");
        return parseSpreadsheet;
    }

    @SuppressWarnings("unchecked")
    @Test
    void testParseSpreadsheetWithoutHeader() throws Exception {
        List<AIContextVariable> variables = List.of(
                new AIContextVariable("Sheet Id", "Text", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Sheet Name", "Text", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Annual spend", "Number", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Finance Sheet", "File", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Account details", "List", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Device type", "Text", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Payment history", "Text", "current", Map.of(), new ArrayList<>())
        );

        Map<String, Object> requests = new HashMap<>();
        requests.put("Generate Spreadsheet", List.of(new AIContextVariable("Data", "File", "current", Map.of(), new ArrayList<>()), new AIContextVariable("File type", "Text", "current", Map.of(), new ArrayList<>())));
        requests.put("Parse Spreadsheet", List.of(new AIContextVariable("File", "File", "current", Map.of(), new ArrayList<>()), new AIContextVariable("Sheet Name", "Text", "current", Map.of(), new ArrayList<>()), new AIContextVariable("Has Header", "Boolean", "current", Map.of(), new ArrayList<>())));

        String query = "parse a finance spread sheet with name sheet name and type of xlsx without headers";

        String answer = getResponseFromChatGPT(query, variables, requests);

        ObjectMapper objectMapper = new ObjectMapper();
        Map<String, Object> map = objectMapper.readValue(answer, Map.class);

        assertNotNull(map.get("matchedRequest"));
        assertNotNull(map.get("inputParams"));
        assertEquals("Parse Spreadsheet", map.get("matchedRequest"));
    }

    // Updated getResponseFromChatGPT method to accept Map instead of List
    String getResponseFromChatGPT(String query, List<AIContextVariable> variables, Map<String, Object> requests) {
        PromptBuilder promptBuilder = PromptProviderFactory.get(ASK_A_SYSTEM.toString(), variables, requests, query);
        assert promptBuilder != null;
        String prompt = promptBuilder.build();
        LLMService llmService = LLMService.getInstance();
        return llmService.getAnswerFromLLM(List.of(prompt), query);
    }
}
