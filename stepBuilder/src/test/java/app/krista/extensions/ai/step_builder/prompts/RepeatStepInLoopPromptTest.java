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
import com.google.gson.Gson;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static app.krista.extensions.ai.step_builder.constants.StepType.LOOP;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@Disabled
class RepeatStepInLoopPromptTest {

    private final Gson GSON = new Gson();

    public RepeatStepInLoopPromptTest() {
    }


    @SuppressWarnings("unchecked")
    @Test
    void testLoopPrompt() {
        List<AIContextVariable> variables = List.of(
                new AIContextVariable("Customer", "Text", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Years as customer", "Number", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Annual spend", "Number", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Number of devices", "Number", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Mails", "Text", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("The Request Type", "Text", "current", Map.of(), new ArrayList<>()));


        String query = "Iterate over mails";

        String answer = getResponseFromChatGPT(query, variables, new HashMap<>());

        String expectedResponse = """
                {
                    "listVariable": “Mails”
                }
                
                """;


        // Convert JSON string to Object
        Map<String, Object> map = GSON.fromJson(answer, Map.class);

        assertNotNull(map.get("listVariable"));
        assertEquals("Mails", map.get("listVariable"));

    }

    @SuppressWarnings("unchecked")
    @Test
    void testLoopPrompt2() {
        List<AIContextVariable> variables = List.of(
                new AIContextVariable("Input File", "File", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Data", "List", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Sheet", "Text", "current", Map.of(), new ArrayList<>()));

        String query = "list over data";

        String answer = getResponseFromChatGPT(query, variables, new HashMap<>());
        String expectedResponse = """
                {
                    "listVariable": “Data”
                }
                """;

        // Convert JSON string to Object
        Map<String, Object> map = GSON.fromJson(answer, Map.class);

        assertNotNull(map.get("listVariable"));
        assertEquals("Data", map.get("listVariable"));
    }

    @SuppressWarnings("unchecked")
    @Test
    void testLoopPrompt3() {
        List<AIContextVariable> variables = List.of(
                new AIContextVariable("Subject", "Text", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Body", "Text", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Email Entities", "List", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Note", "Text", "current", Map.of(), new ArrayList<>()));

        String query = "List over entities";

        String answer = getResponseFromChatGPT(query, variables, new HashMap<>());
        String expectedResponse = """
                {
                    "listVariable": “Email Entities”
                }
                """;

        // Convert JSON string to Object
        Map<String, Object> map = GSON.fromJson(answer, Map.class);

        assertNotNull(map.get("listVariable"));
        assertEquals("Email Entities", map.get("listVariable"));
    }

    @SuppressWarnings("unchecked")
    @Test
    void testLoopPrompt4() {
        List<AIContextVariable> variables = List.of(
                new AIContextVariable("N", "Number", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Articles", "List", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Incriminator", "Number", "current", Map.of(), new ArrayList<>()));

        String query = "Check if Incriminator is less than N";

        String answer = getResponseFromChatGPT(query, variables, new HashMap<>());
        String expectedResponse = """
                {
                    “condition”: “Incriminator < N”
                }
                """;

        // Convert JSON string to Object
        Map<String, Object> map = GSON.fromJson(answer, Map.class);

        assertNotNull(map.get("condition"));
        assertEquals("Incriminator < N", map.get("condition"));
    }

    String getResponseFromChatGPT(String query, List<AIContextVariable> variables, Map<String, Object> options) {
        PromptBuilder promptBuilder = PromptProviderFactory.get(LOOP.toString(), variables, options, query);
        if (promptBuilder != null) {
            String prompt = promptBuilder.build();
            LLMService llmService = LLMService.getInstance();
            return llmService.getAnswerFromLLM(List.of(prompt), query);
        }
        return null;
    }
}
