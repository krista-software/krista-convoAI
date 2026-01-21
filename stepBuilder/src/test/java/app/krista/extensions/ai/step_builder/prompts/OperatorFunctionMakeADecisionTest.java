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
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

@Disabled
public class OperatorFunctionMakeADecisionTest {

    final MakeADecisionPromptTest makeADecisionPromptTest = new MakeADecisionPromptTest();

    public OperatorFunctionMakeADecisionTest() {
    }

    @Test
    void equalToOperatorFunctionMakeADecisionTest() {
        String query = "Check if name is equal to John";
        List<AIContextVariable> contextVariables = List.of(new AIContextVariable("Name", "Text", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Month", "Number", "current", Map.of(), new ArrayList<>()));

        String condition = makeADecisionPromptTest.getCondition(query, contextVariables);
        String expectedCondition = "{\"type\":\"Expression\",\"valueType\":\"?\",\"argLabel\":\"arg1\",\"children\":[{\"type\":\"Function\",\"valueType\":\"Boolean\",\"argLabel\":\"arg1\",\"children\":[{\"type\":\"Variable\",\"valueType\":\"Text\",\"argLabel\":\"arg1\",\"children\":null,\"scope\":\"current\",\"part\":{\"type\":\"Simple\",\"valueType\":\"Text\",\"name\":\"Name\",\"part\":null}},{\"type\":\"Constant\",\"valueType\":\"Text\",\"argLabel\":\"arg2\",\"children\":null,\"value\":\"John\"}],\"functionName\":\"EqualTo\"}]}";

        assertTrue(condition.contains("\"name\":\"Name\""));
        assertTrue(condition.contains("\"value\":\"John\""));
//        assertEquals(true, condition.contains("\"functionName\": \"EqualTo\""));
    }

    @Test
    void greaterThanOperatorFunctionMakeADecisionTest() {
        String query = "See if the age is higher than the minimum age.";
        List<AIContextVariable> contextVariables = List.of(new AIContextVariable("Name", "Text", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Month", "Number", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Age", "Number", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Min Age", "Number", "current", Map.of(), new ArrayList<>()));

        String condition = makeADecisionPromptTest.getCondition(query, contextVariables);
        String expectedCondition = "{\"type\":\"Expression\",\"valueType\":\"?\",\"argLabel\":\"arg1\",\"children\":[{\"type\":\"Function\",\"valueType\":\"Boolean\",\"argLabel\":\"arg1\",\"children\":[{\"type\":\"Variable\",\"valueType\":\"Double\",\"argLabel\":\"arg1\",\"children\":null,\"scope\":\"current\",\"part\":{\"type\":\"Simple\",\"valueType\":\"Double\",\"name\":\"marks\",\"part\":null}},{\"type\":\"Constant\",\"valueType\":\"Text\",\"argLabel\":\"arg2\",\"children\":null,\"value\":\"80\"}],\"functionName\":\"NotEqualTo\"}]}";

        assertTrue(condition.contains("\"name\":\"Age\""));
        assertTrue(condition.contains("\"name\":\"Min Age\""));
        assertTrue(condition.contains("\"functionName\":\"GreaterThan\""));
    }

    @Test
    void notEqualToOperatorFunctionMakeADecisionTest() {
        String query = "Check if marks is equal to 80 or not";
        List<AIContextVariable> contextVariables = List.of(
                new AIContextVariable("Name", "Text", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Month", "Number", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Age", "Number", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Marks", "Number", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Subjects", "List", "current", Map.of("innerType", "Text"), List.of())
        );

        String condition = makeADecisionPromptTest.getCondition(query, contextVariables);
        String expectedCondition = "{\"type\":\"Expression\",\"valueType\":\"?\",\"argLabel\":\"arg1\",\"children\":[{\"type\":\"Function\",\"valueType\":\"Boolean\",\"argLabel\":\"arg1\",\"children\":[{\"type\":\"Variable\",\"valueType\":\"Double\",\"argLabel\":\"arg1\",\"children\":null,\"scope\":\"current\",\"part\":{\"type\":\"Simple\",\"valueType\":\"Double\",\"name\":\"marks\",\"part\":null}},{\"type\":\"Constant\",\"valueType\":\"Text\",\"argLabel\":\"arg2\",\"children\":null,\"value\":\"80\"}],\"functionName\":\"NotEqualTo\"}]}";

        assertTrue(condition.contains("\"name\":\"Marks\""));
        assertTrue(condition.contains("\"value\":\"80\""));
//        assertEquals(true, condition.contains("\"functionName\":\"NotEqualTo\""));
    }

    @Test
    void greaterThanOrEqualToOperatorFunctionMakeADecisionTest() {
        String query = "Check if Name is greater than or equal to John cena";
        List<AIContextVariable> contextVariables = List.of(
                new AIContextVariable("Name", "Text", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Month", "Number", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Age", "Number", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Subjects", "List", "current", Map.of("innerType", "Text"), List.of())
        );

        String condition = makeADecisionPromptTest.getCondition(query, contextVariables);
        String expectedCondition = "{\"type\":\"Expression\",\"valueType\":\"?\",\"argLabel\":\"arg1\",\"children\":[{\"type\":\"Function\",\"valueType\":\"Boolean\",\"argLabel\":\"arg1\",\"children\":[{\"type\":\"Variable\",\"valueType\":\"Text\",\"argLabel\":\"arg1\",\"children\":null,\"scope\":\"current\",\"part\":{\"type\":\"Simple\",\"valueType\":\"Text\",\"name\":\"Name\",\"part\":null}},{\"type\":\"Constant\",\"valueType\":\"Text\",\"argLabel\":\"arg2\",\"children\":null,\"value\":\"John cenaaaa\"}],\"functionName\":\"GreaterThanOrEqualTo\"}]}";

        assertTrue(condition.contains("\"name\":\"Name\""));
        assertTrue(condition.contains("\"value\":\"John cena\""));
        assertTrue(condition.contains("\"functionName\":\"GreaterThanOrEqualTo\""));
    }

    @Test
    void isEmptyFunctionMakeADecisionTest() {
        String query = "Do subjects have any value or not?";
        List<AIContextVariable> contextVariables = List.of(
                new AIContextVariable("Name", "Text", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Month", "Number", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Age", "Number", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Subjects", "List", "current", Map.of("innerType", "Text"), List.of())
        );

        String answer = makeADecisionPromptTest.getResponseFromChatGPT(query, contextVariables);
        String conversationStep = makeADecisionPromptTest.getConversationStepJson(query, contextVariables, answer);
        Gson gson = new GsonBuilder()
                .registerTypeAdapter(ConversationStep.class, new ConversationStepDeserializer())
                .create();
        ConversationStep step = gson.fromJson(conversationStep, ConversationStep.class);
        Map<String, Object> attributes = step.getAttributes();
        String expectedCondition = "{\"type\":\"Expression\",\"valueType\":\"?\",\"argLabel\":\"arg1\",\"children\":[{\"type\":\"Function\",\"valueType\":\"Boolean\",\"argLabel\":\"arg1\",\"children\":[{\"type\":\"Variable\",\"valueType\":\"?[]\",\"argLabel\":\"arg1\",\"children\":null,\"scope\":\"current\",\"part\":{\"type\":\"Range\",\"valueType\":\"?[]\",\"name\":\"Subjects\",\"part\":null}}],\"functionName\":\"IsEmpty\"}]}";

        assertNotNull(attributes.get("conditionType"));
        assertNotNull(attributes.get("dataPresentConditions"));

    }

    @Test
    void lengthOperatorFunctionMakeADecisionTest() {
        String query = "What is the length of the name?";
        List<AIContextVariable> contextVariables = List.of(
                new AIContextVariable("Name", "Text", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Month", "Number", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Age", "Number", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Subjects", "List", "current", Map.of("innerType", "Text"), List.of())
        );

        String condition = makeADecisionPromptTest.getCondition(query, contextVariables);
        String expectedCondition = "{\"type\":\"Expression\",\"valueType\":\"?\",\"argLabel\":\"arg1\",\"children\":[{\"type\":\"Function\",\"valueType\":\"Double\",\"argLabel\":\"arg1\",\"children\":[{\"type\":\"Variable\",\"valueType\":\"Text\",\"argLabel\":\"arg1\",\"children\":null,\"scope\":\"current\",\"part\":{\"type\":\"Simple\",\"valueType\":\"Text\",\"name\":\"Name\",\"part\":null}}],\"functionName\":\"Length\"}]}\n";

        assertTrue(condition.contains("\"name\":\"Name\""));
        assertTrue(condition.contains("\"functionName\":\"Length\""));
    }

    @Test
    void lessThanOperatorFunctionMakeADecisionTest() {
        String query = "Is the age under 20?";
        List<AIContextVariable> contextVariables = List.of(
                new AIContextVariable("Name", "Text", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Month", "Number", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Age", "Number", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Subjects", "List", "current", Map.of("innerType", "Text"), List.of())
        );

        String condition = makeADecisionPromptTest.getCondition(query, contextVariables);
        String expectedCondition = "{\"type\":\"Expression\",\"valueType\":\"?\",\"argLabel\":\"arg1\",\"children\":[{\"type\":\"Function\",\"valueType\":\"Boolean\",\"argLabel\":\"arg1\",\"children\":[{\"type\":\"Variable\",\"valueType\":\"Double\",\"argLabel\":\"arg1\",\"children\":null,\"scope\":\"current\",\"part\":{\"type\":\"Simple\",\"valueType\":\"Double\",\"name\":\"Age\",\"part\":null}},{\"type\":\"Constant\",\"valueType\":\"Text\",\"argLabel\":\"arg2\",\"children\":null,\"value\":\"20\"}],\"functionName\":\"LessThan\"}]}\n";

        assertTrue(condition.contains("\"name\":\"Age\""));
        assertTrue(condition.contains("\"value\":\"20\""));
        assertTrue(condition.contains("\"functionName\":\"LessThan\""));
    }

    @Test
    void lessThanOrEqualToOperatorFunctionMakeADecisionTest() {
        String query = "Does the age meet or fall below the minimum age requirement?\n";
        List<AIContextVariable> contextVariables = List.of(
                new AIContextVariable("Name", "Text", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Month", "Number", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Age", "Number", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Min Age", "Number", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Subjects", "List", "current", Map.of("innerType", "Text"), List.of())
        );

        String condition = makeADecisionPromptTest.getCondition(query, contextVariables);
        String expectedCondition = "{\"type\":\"Expression\",\"valueType\":\"?\",\"argLabel\":\"arg1\",\"children\":[{\"type\":\"Function\",\"valueType\":\"Boolean\",\"argLabel\":\"arg1\",\"children\":[{\"type\":\"Variable\",\"valueType\":\"Double\",\"argLabel\":\"arg1\",\"children\":null,\"scope\":\"current\",\"part\":{\"type\":\"Simple\",\"valueType\":\"Double\",\"name\":\"Age\",\"part\":null}},{\"type\":\"Variable\",\"valueType\":\"Double\",\"argLabel\":\"arg2\",\"children\":null,\"scope\":\"current\",\"part\":{\"type\":\"Simple\",\"valueType\":\"Double\",\"name\":\"Min age\",\"part\":null}}],\"functionName\":\"LessThanOrEqualTo\"}]}\n";

        assertTrue(condition.contains("\"name\":\"Age\""));
        assertTrue(condition.contains("\"name\":\"Min Age\""));
        assertTrue(condition.contains("\"functionName\":\"LessThanOrEqualTo\""));

    }


}
