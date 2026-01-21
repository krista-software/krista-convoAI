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

import app.krista.extensions.ai.step_builder.service.LLMService;
import app.krista.extensions.ai.step_builder.service.PromptProviderFactory;
import com.google.gson.Gson;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static app.krista.extensions.ai.step_builder.constants.StepType.SYSTEM_TRIGGER;
import static org.junit.jupiter.api.Assertions.*;

@Disabled
class SystemTriggerPromptTest {

    private final Gson GSON = new Gson();

    SystemTriggerPromptTest() {
    }

    @SuppressWarnings("unchecked")
    @Test
    void testScheduleAt1040am() {
        String query = "Schedule at 10:40am";
        Map<String, Object> contextRequests = Map.of(
                "name", "Get Session for active user",
                "inputParams", new ArrayList<>()
        );
        String response = getResponseFromChatGPT(query, contextRequests);
        Map<String, Object> result = GSON.fromJson(response, Map.class);

        assertNotNull(result.get("time"));
        assertNotNull(result.get("timeBasedRepetition"));
        assertNotNull(result.get("months"));
        assertNotNull(result.get("days"));
        assertEquals("00-10-40", result.get("time"));
        assertEquals(false, result.get("timeBasedRepetition"));
    }

    @SuppressWarnings("unchecked")
    @Test
    void testScheduleAt852pm() {
        String query = "Schedule at 8:52pm";
        Map<String, Object> contextRequests = Map.of(
                "name", "Get Session inbox id",
                "inputParams", List.of(Map.of("name", "AccountId", "type", "Text"))
        );
        String response = getResponseFromChatGPT(query, contextRequests);
        Map<String, Object> result = GSON.fromJson(response, Map.class);

        assertNotNull(result.get("time"));
        assertNotNull(result.get("timeBasedRepetition"));
        assertNotNull(result.get("months"));
        assertNotNull(result.get("days"));
        assertEquals("00-20-52", result.get("time"));
        assertEquals(false, result.get("timeBasedRepetition"));
    }

    @SuppressWarnings("unchecked")
    @Test
    void testScheduleAt2143() {
        String query = "Schedule at 21:43";
        Map<String, Object> contextRequests = Map.of(
                "name", "Get Session inbox id for active user",
                "inputParams", List.of(Map.of("name", "SessionId", "type", "Text"))
        );
        String response = getResponseFromChatGPT(query, contextRequests);
        Map<String, Object> result = GSON.fromJson(response, Map.class);

        assertNotNull(result.get("time"));
        assertNotNull(result.get("timeBasedRepetition"));
        assertNotNull(result.get("months"));
        assertNotNull(result.get("days"));
        assertEquals("00-21-43", result.get("time"));
        assertEquals(false, result.get("timeBasedRepetition"));
    }

    @SuppressWarnings("unchecked")
    @Test
    void testScheduleEveryWednesdayFriday() {
        String query = "Schedule at 11:53am on every Wednesdays and Fridays";
        Map<String, Object> contextRequests = Map.of(
                "name", "Get Session for active user",
                "inputParams", new ArrayList<>()
        );
        String response = getResponseFromChatGPT(query, contextRequests);
        Map<String, Object> result = GSON.fromJson(response, Map.class);

        assertNotNull(result.get("time"));
        assertNotNull(result.get("timeBasedRepetition"));
        assertNotNull(result.get("months"));
        assertNotNull(result.get("days"));
        assertEquals("00-11-53", result.get("time"));
        assertEquals(false, result.get("timeBasedRepetition"));
        assertTrue(((List<?>) result.get("days")).contains("Wed"));
        assertTrue(((List<?>) result.get("days")).contains("Fri"));
    }

    @SuppressWarnings("unchecked")
    @Test
    void testScheduleEveryTueSunMarchJuly() {
        String query = "Schedule at 5:34 on every Tue, sun of every march and July";
        Map<String, Object> contextRequests = Map.of(
                "name", "Get Session inbox id for active user",
                "inputParams", List.of(Map.of("name", "SessionId", "type", "Text"))
        );
        String response = getResponseFromChatGPT(query, contextRequests);
        Map<String, Object> result = GSON.fromJson(response, Map.class);

        assertNotNull(result.get("time"));
        assertNotNull(result.get("timeBasedRepetition"));
        assertNotNull(result.get("months"));
        assertNotNull(result.get("days"));
        assertEquals("00-05-34", result.get("time"));
        assertEquals(false, result.get("timeBasedRepetition"));
        assertTrue(((List<?>) result.get("months")).contains("Mar"));
        assertTrue(((List<?>) result.get("months")).contains("Jul"));
        assertTrue(((List<?>) result.get("days")).contains("Tue"));
        assertTrue(((List<?>) result.get("days")).contains("Sun"));
    }

    @SuppressWarnings("unchecked")
    @Test
    void testEvery43Minutes() {
        String query = "Every 43 minutes";
        Map<String, Object> contextRequests = Map.of(
                "name", "Get Session for active user",
                "inputParams", new ArrayList<>()
        );
        String response = getResponseFromChatGPT(query, contextRequests);
        Map<String, Object> result = GSON.fromJson(response, Map.class);

        assertNotNull(result.get("time"));
        assertNotNull(result.get("timeBasedRepetition"));
        assertNotNull(result.get("months"));
        assertNotNull(result.get("days"));
        assertEquals("00-00-43", result.get("time"));
        assertEquals(true, result.get("timeBasedRepetition"));
    }

    @SuppressWarnings("unchecked")
    @Test
    void testEvery3Hours() {
        String query = "Every 3 hours";
        Map<String, Object> contextRequests = Map.of(
                "name", "Get Session inbox id",
                "inputParams", List.of(Map.of("name", "AccountId", "type", "Text"))
        );
        String response = getResponseFromChatGPT(query, contextRequests);
        Map<String, Object> result = GSON.fromJson(response, Map.class);

        assertNotNull(result.get("time"));
        assertNotNull(result.get("timeBasedRepetition"));
        assertNotNull(result.get("months"));
        assertNotNull(result.get("days"));
        assertEquals("00-03-00", result.get("time"));
        assertEquals(true, result.get("timeBasedRepetition"));
    }

    @SuppressWarnings("unchecked")
    @Test
    void testEvery5HoursAt54Minutes() {
        String query = "Every 5hours at 54 minutes";
        Map<String, Object> contextRequests = Map.of(
                "name", "Get Session inbox id for active user",
                "inputParams", List.of(Map.of("name", "SessionId", "type", "Text"))
        );
        String response = getResponseFromChatGPT(query, contextRequests);
        Map<String, Object> result = GSON.fromJson(response, Map.class);

        assertNotNull(result.get("time"));
        assertNotNull(result.get("timeBasedRepetition"));
        assertNotNull(result.get("months"));
        assertNotNull(result.get("days"));
        assertEquals("00-05-54", result.get("time"));
        assertEquals(true, result.get("timeBasedRepetition"));
    }

    @SuppressWarnings("unchecked")
    @Test
    void testEvery5HoursOnSpecificDays() {
        String query = "Every 5 hours on mon, thursday and Saturdays";
        Map<String, Object> contextRequests = Map.of(
                "name", "Generate Spreadsheet",
                "inputParams", List.of(
                        Map.of("name", "Data", "type", "File"),
                        Map.of("name", "File type", "type", "Text")
                )
        );
        String response = getResponseFromChatGPT(query, contextRequests);
        Map<String, Object> result = GSON.fromJson(response, Map.class);

        assertNotNull(result.get("time"));
        assertNotNull(result.get("timeBasedRepetition"));
        assertNotNull(result.get("months"));
        assertNotNull(result.get("days"));
        assertEquals("00-05-00", result.get("time"));
        assertEquals(true, result.get("timeBasedRepetition"));
        assertTrue(((List<?>) result.get("days")).contains("Thu"));
        assertTrue(((List<?>) result.get("days")).contains("Sat"));
    }

    @SuppressWarnings("unchecked")
    @Test
    void testEvery54MinutesOnMondayJuneAugust() {
        String query = "Every 54 minutes on Monday of June and august";
        Map<String, Object> contextRequests = Map.of(
                "name", "Parse Spreadsheet",
                "inputParams", List.of(
                        Map.of("name", "File", "type", "File"),
                        Map.of("name", "Sheet Name", "type", "Text"),
                        Map.of("name", "Has Header", "type", "Boolean")
                )
        );
        String response = getResponseFromChatGPT(query, contextRequests);
        Map<String, Object> result = GSON.fromJson(response, Map.class);

        assertNotNull(result.get("time"));
        assertNotNull(result.get("timeBasedRepetition"));
        assertNotNull(result.get("months"));
        assertNotNull(result.get("days"));
        assertEquals("00-00-54", result.get("time"));
        assertEquals(true, result.get("timeBasedRepetition"));
        assertTrue(((List<?>) result.get("months")).contains("Jun"));
        assertTrue(((List<?>) result.get("months")).contains("Aug"));
    }

    String getResponseFromChatGPT(String query, Map<String, Object> requests) {
        PromptBuilder promptBuilder = PromptProviderFactory.get(SYSTEM_TRIGGER.toString(), null, requests, query);
        assert promptBuilder != null;
        String prompt = promptBuilder.build();
        LLMService llmService = LLMService.getInstance();
        return llmService.getAnswerFromLLM(List.of(prompt), query);
    }
}