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

import app.krista.extensions.ai.step_builder.deserializers.ConversationStepDeserializer;
import app.krista.extensions.ai.step_builder.dto.AIContextVariable;
import app.krista.extensions.ai.step_builder.dto.ConversationStep;
import app.krista.extensions.ai.step_builder.service.LLMService;
import app.krista.extensions.ai.step_builder.service.PromptProviderFactory;
import app.krista.extensions.ai.step_builder.step_json_builder.StepJSONBuilder;
import app.krista.extensions.ai.step_builder.step_json_builder.StepJSONBuilderProvider;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static app.krista.extensions.ai.step_builder.constants.StepType.MAKE_A_DECISION;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@Disabled
class MakeADecisionPromptTest {

    final String stepJSON = """
            {
              "id": "CS_5db3f17b-bd7c-4adf-b4ef-7a83c6ab758a",
              "title": "Make a Decision",
              "type": "CST_1070",
              "branch": [
                "main"
              ],
              "nextStepId": null,
              "branchingGroups": {
                "paths": {
                  "If true": null,
                  "If false": null
                }
              },
              "attributes": {
                "condition": {
                  "expression": "",
                  "yieldValue": "Boolean",
                  "language": "Formula",
                  "consumedVariables": []
                },
                "conditionType": null,
                "decisionTable": null,
                "dataPresentConditions": null,
                "defaultBranchName": null
              },
              "requests": null,
              "manageInfoConfig": {
                "preProcessingItems": [],
                "postProcessingItems": []
              }
            }""";

    MakeADecisionPromptTest() {
    }

    @SuppressWarnings("unchecked")
    @Test
    void testMakeADecisionPrompt() throws Exception {
        List<AIContextVariable> variables = List.of(new AIContextVariable("Input File", "File", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Sheet", "Text", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Output File", "File", "current", Map.of(), new ArrayList<>()));

        String query = "Check for high confidence score above 0.8";
        String generate = getResponseFromChatGPT(query, variables);
        // Create ObjectMapper instance
        ObjectMapper objectMapper = new ObjectMapper();
        // Convert JSON string to Object
        Map<String, Object> map = objectMapper.readValue(generate, Map.class);

        assertNotNull(map.get("condition"));

        // expected output
        // {
        //     "condition": "Category Confidence Score > 0.8"
        // }
    }

    @SuppressWarnings("unchecked")
    @Test
    void testMakeADecisionPrompt2() throws Exception {
        List<AIContextVariable> variables = List.of(new AIContextVariable("Inbound Invoice", "File", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("OCR Output", "Text", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Line item price", "Number", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Line item qty", "Number", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Quarter", "Text", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Product", "Text", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Anomaly in quantity found", "Boolean", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Anomaly in quantity found Confidence Score", "Text", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Label", "Text", "current", Map.of(), new ArrayList<>()));

        String query = "Check for anomaly";
        String generate = getResponseFromChatGPT(query, variables);
        // Create ObjectMapper instance
        ObjectMapper objectMapper = new ObjectMapper();
        // Convert JSON string to Object
        Map<String, Object> map = objectMapper.readValue(generate, Map.class);
        assertNotNull(map.get("pathBasedOnValuePresent"));

        // expected output
        // {
        //     "pathBasedOnValuePresent": ["Anomaly in quantity found"]
        // }
    }

    @SuppressWarnings("unchecked")
    @Test
    void testMakeADecisionPrompt3() throws Exception {
        List<AIContextVariable> variables = List.of(new AIContextVariable("Input File", "File", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Sheet", "Text", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Data", "List", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Email", "Text", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Category", "Text", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Category Confidence Score", "Number", "current", Map.of(), new ArrayList<>()));

        String query = "Check if the Input File is equal to 'file_1234' and the Sheet is equal to 'Sheet1' and the Data is equal to 'Data1'";
        String generate = getResponseFromChatGPT(query, variables);
        // Create ObjectMapper instance
        ObjectMapper objectMapper = new ObjectMapper();
        // Convert JSON string to Object
        Map<String, Object> map = objectMapper.readValue(generate, Map.class);
        assertNotNull(map.get("condition"));

        // expected output
        // {
        //     "condition": "Input File == 'file_1234' and Sheet == 'Sheet1' and Data == 'Data1'"
        // }
    }

    @SuppressWarnings("unchecked")
    @Test
    void testMakeADecisionPrompt4() throws Exception {
        List<AIContextVariable> variables = List.of(new AIContextVariable("Sentiment", "Text", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Article Id", "Text", "current", Map.of(), new ArrayList<>()));

        String query = "Check if article id is equal to 'article_FJEbw722378scws'";
        String generate = getResponseFromChatGPT(query, variables);
        // Create ObjectMapper instance
        ObjectMapper objectMapper = new ObjectMapper();
        // Convert JSON string to Object
        Map<String, Object> map = objectMapper.readValue(generate, Map.class);
        assertNotNull(map.get("condition"));

        // expected output
        // {
        //     "condition": "Article Id == 'article_FJEbw722378scws'"
        // }
    }

    @SuppressWarnings("unchecked")
    @Test
    void testMakeADecisionPrompt5() throws Exception {
        String query = "I want to take decision based on age is 30, 40 or 50";
        List<AIContextVariable> variables = List.of(new AIContextVariable("Age", "Number", "current", Map.of(), new ArrayList<>()));
        String generate = getResponseFromChatGPT(query, variables);
        // Create ObjectMapper instance
        ObjectMapper objectMapper = new ObjectMapper();
        // Convert JSON string to Object
        Map<String, Object> map = objectMapper.readValue(generate, Map.class);
        assertNotNull(map.get("pathVariable"));
        assertNotNull(map.get("paths"));

        // expected output
        // {
        //     "pathVariable": "Age",
        //     "paths": ["30", "40", "50"]
        // }
    }

    @SuppressWarnings("unchecked")
    @Test
    void testMakeADecisionPrompt6() throws Exception {
        List<AIContextVariable> variables = List.of(new AIContextVariable("Age", "Number", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("phone number", "Number", "current", Map.of(), new ArrayList<>()));
        String query = "Check if age and phone numbers are present";
        String generate = getResponseFromChatGPT(query, variables);
        // Create ObjectMapper instance
        ObjectMapper objectMapper = new ObjectMapper();
        // Convert JSON string to Object
        Map<String, Object> map = objectMapper.readValue(generate, Map.class);
        assertNotNull(map.get("pathBasedOnValuePresent"));

        // expected output
        // {
        //     "pathBasedOnValuePresent": ["Age", "phone number"]
        // }
    }

    String getResponseFromChatGPT(String query, List<AIContextVariable> variables) {
        PromptBuilder promptBuilder = PromptProviderFactory.get(MAKE_A_DECISION.toString(), variables, new HashMap<>(), query);
        assert promptBuilder != null;
        String prompt = promptBuilder.build();
        LLMService llmService = LLMService.getInstance();
        return llmService.getAnswerFromLLM(List.of(prompt), query);
    }

    @SuppressWarnings("unchecked")
    String getConversationStepJson(String query, List<AIContextVariable> variables, String generate) {
        StepJSONBuilder stepJSONBuilder = StepJSONBuilderProvider.get(MAKE_A_DECISION.toString(), stepJSON);
        LLMService llmService = LLMService.getInstance();
        assert stepJSONBuilder != null;
        return stepJSONBuilder.get(new Gson().fromJson(generate, Map.class), variables, new HashMap<>(), query, llmService);
    }


    @SuppressWarnings("unchecked")
    public String getCondition(String query, List<AIContextVariable> contextVariables) {
        String answer = getResponseFromChatGPT(query, contextVariables);
        String conversationStep = getConversationStepJson(query, contextVariables, answer);
        Gson gson = new GsonBuilder()
                .registerTypeAdapter(ConversationStep.class, new ConversationStepDeserializer())
                .create();
        ConversationStep step = gson.fromJson(conversationStep, ConversationStep.class);
        return ((Map<String, Object>) step.getAttributes().get("condition")).get("expression").toString();
    }

}