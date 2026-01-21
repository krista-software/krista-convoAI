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
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.assertEquals;

@Disabled
class StringListFunctionMakeADecisionTest {
    final MakeADecisionPromptTest makeADecisionPromptTest = new MakeADecisionPromptTest();

    public StringListFunctionMakeADecisionTest() {
    }


    @Test
    void containsValueFunctionMakeADecisionTest() {
        String query = "Is Mathematics included in the subjects list?";
        List<AIContextVariable> contextVariables = List.of(
                new AIContextVariable("Name", "Text", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Month", "Number", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Age", "Number", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Marks", "Number", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Subjects", "List", "current", Map.of("innerType", "Text"), List.of())
        );

        String condition = makeADecisionPromptTest.getCondition(query, contextVariables);
        String expectedCondition = "{\"type\":\"Expression\",\"valueType\":\"?\",\"argLabel\":\"arg1\",\"children\":[{\"type\":\"Function\",\"valueType\":\"Boolean\",\"argLabel\":\"arg1\",\"children\":[{\"type\":\"Variable\",\"valueType\":\"?[]\",\"argLabel\":\"List\",\"children\":null,\"scope\":\"current\",\"part\":{\"type\":\"Range\",\"valueType\":\"?[]\",\"name\":\"Subjects\",\"part\":null}},{\"type\":\"Constant\",\"valueType\":\"Text\",\"argLabel\":\"value\",\"children\":null,\"value\":\"Mathematics\"}],\"functionName\":\"ContainsValue\"}]}\n";

        Assertions.assertTrue(condition.contains("\"name\":\"Subjects\""));
        Assertions.assertTrue(condition.contains("\"value\":\"Mathematics\""));
        Assertions.assertTrue(condition.contains("\"functionName\":\"ContainsValue\""));
    }

    @Test
    void containsFunctionMakeADecisionTest() {
        String query = "Check if Address contains “pune”";
        List<AIContextVariable> contextVariables = List.of(
                new AIContextVariable("Name", "Text", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Month", "Number", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Age", "Number", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Marks", "Number", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Address", "Text", "current", Map.of(), new ArrayList<>())
        );

        String condition = makeADecisionPromptTest.getCondition(query, contextVariables);
        String expectedCondition = "{\"type\":\"Expression\",\"valueType\":\"?\",\"argLabel\":\"arg1\",\"children\":[{\"type\":\"Function\",\"valueType\":\"Boolean\",\"argLabel\":\"arg1\",\"children\":[{\"type\":\"Variable\",\"valueType\":\"Text\",\"argLabel\":\"arg1\",\"children\":null,\"scope\":\"current\",\"part\":{\"type\":\"Simple\",\"valueType\":\"Text\",\"name\":\"Address\",\"part\":null}},{\"type\":\"Constant\",\"valueType\":\"Text\",\"argLabel\":\"arg2\",\"children\":null,\"value”:”pune”}],”functionName\":\"Contains\"}]}";

        Assertions.assertTrue(condition.contains("\"name\":\"Address\""));
        Assertions.assertTrue(condition.contains("\"value\":\"pune\""));
        Assertions.assertTrue(condition.contains("\"functionName\":\"Contains\""));
    }

    @Test
    void endWithFunctionMakeADecisionTest() {
        String query = "Check if Phone Number ends with 540";
        List<AIContextVariable> contextVariables = List.of(
                new AIContextVariable("Name", "Text", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Month", "Number", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Age", "Number", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Marks", "Number", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Phone Number", "Text", "current", Map.of(), new ArrayList<>())
        );

        String condition = makeADecisionPromptTest.getCondition(query, contextVariables);
        String expectedCondition = "{\"type\":\"Expression\",\"valueType\":\"?\",\"argLabel\":\"arg1\",\"children\":[{\"type\":\"Function\",\"valueType\":\"Boolean\",\"argLabel\":\"arg1\",\"children\":[{\"type\":\"Variable\",\"valueType\":\"Text\",\"argLabel\":\"arg1\",\"children\":null,\"scope\":\"current\",\"part\":{\"type\":\"Simple\",\"valueType\":\"Text\",\"name\":\"Phone Number\",\"part\":null}},{\"type\":\"Constant\",\"valueType\":\"Text\",\"argLabel\":\"arg2\",\"children\":null,\"value\":\"540\"}],\"functionName\":\"EndsWith\"}]}\n";

        Assertions.assertTrue(condition.contains("\"name\":\"Phone Number\""));
        Assertions.assertTrue(condition.contains("\"value\":\"540\""));
        Assertions.assertTrue(condition.contains("\"functionName\":\"EndsWith\""));
    }

    @Test
    void regexMatchFunctionMakeADecisionTest() {
        String query = "Check if Phone no contains only numbers.\n";
        List<AIContextVariable> contextVariables = List.of(
                new AIContextVariable("Name", "Text", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Month", "Number", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Age", "Number", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Marks", "Number", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Phone no", "Text", "current", Map.of(), new ArrayList<>())
        );

        String condition = makeADecisionPromptTest.getCondition(query, contextVariables);
        String expectedCondition = "{\"type\":\"Expression\",\"valueType\":\"?\",\"argLabel\":\"arg1\",\"children\":[{\"type\":\"Function\",\"valueType\":\"Boolean\",\"argLabel\":\"arg1\",\"children\":[{\"type\":\"Variable\",\"valueType\":\"Text\",\"argLabel\":\"string\",\"children\":null,\"scope\":\"current\",\"part\":{\"type\":\"Simple\",\"valueType\":\"Text\",\"name\":\"Phone no\",\"part\":null}},{\"type\":\"Constant\",\"valueType\":\"Text\",\"argLabel\":\"pattern to match\",\"children\":null,\"value\":\"/^\\\\d+$/\"}],\"functionName\":\"RegexMatch\"}]}\n";

//        assertEquals(true, condition.contains("\"name\":\"Phone no\""));
//        assertEquals(true, condition.contains("\"value\":\"/^\\\\d+$/\""));
//        assertEquals(true, condition.contains("\"functionName\":\"RegexMatch\""));
    }

    @Test
    void startWithFunctionMakeADecisionTest() {
        String query = "Check if Name starts with “Mr.”";
        List<AIContextVariable> contextVariables = List.of(
                new AIContextVariable("Name", "Text", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Month", "Number", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Age", "Number", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Marks", "Number", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Phone Number", "Text", "current", Map.of(), new ArrayList<>())
        );

        String condition = makeADecisionPromptTest.getCondition(query, contextVariables);
        String expectedCondition = "{\"type\":\"Expression\",\"valueType\":\"?\",\"argLabel\":\"arg1\",\"children\":[{\"type\":\"Function\",\"valueType\":\"Boolean\",\"argLabel\":\"arg1\",\"children\":[{\"type\":\"Variable\",\"valueType\":\"Text\",\"argLabel\":\"arg1\",\"children\":null,\"scope\":\"current\",\"part\":{\"type\":\"Simple\",\"valueType\":\"Text\",\"name\":\"Name\",\"part\":null}},{\"type\":\"Constant\",\"valueType\":\"Text\",\"argLabel\":\"arg2\",\"children\":null,\"value\":\"Mr.\"}],\"functionName\":\"StartsWith\"}]}\n";

        Assertions.assertTrue(condition.contains("\"name\":\"Name\""));
        Assertions.assertTrue(condition.contains("\"value\":\"Mr.\""));
        Assertions.assertTrue(condition.contains("\"functionName\":\"StartsWith\""));
    }

    @Test
    void isNumberFunctionMakeADecision() {
        String query = "Check if Salary is a number";
        List<AIContextVariable> contextVariables = List.of(
                new AIContextVariable("Name", "Text", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Month", "Number", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Age", "Number", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Marks", "Number", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Salary", "Number", "current", Map.of(), new ArrayList<>())
        );

        String condition = makeADecisionPromptTest.getCondition(query, contextVariables);
        String expectedCondition = "{\"type\":\"Expression\",\"valueType\":\"?\",\"argLabel\":\"arg1\",\"children\":[{\"type\":\"Function\",\"valueType\":\"Boolean\",\"argLabel\":\"arg1\",\"children\":[{\"type\":\"Variable\",\"valueType\":\"Text\",\"argLabel\":\"arg1\",\"children\":null,\"scope\":\"current\",\"part\":{\"type\":\"Simple\",\"valueType\":\"Text\",\"name\":\"Salary\",\"part\":null}}],\"functionName\":\"IsNumber\"}]}\n";

        Assertions.assertTrue(condition.contains("\"name\":\"Salary\""));
        Assertions.assertTrue(condition.contains("\"functionName\":\"IsNumber\""));

    }

    @Test
    void equalToIgnoreCaseFunctionMakeADecision() {
        String query = "Do a case insensitive check to see if username and confirm username are the same.";
        List<AIContextVariable> contextVariables = List.of(
                new AIContextVariable("Name", "Text", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Month", "Number", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Age", "Number", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Marks", "Number", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Username", "Text", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Confirm Username", "Text", "current", Map.of(), new ArrayList<>())
        );

        String condition = makeADecisionPromptTest.getCondition(query, contextVariables);
        String expectedCondition = "{\"type\":\"Expression\",\"valueType\":\"?\",\"argLabel\":\"arg1\",\"children\":[{\"type\":\"Function\",\"valueType\":\"Boolean\",\"argLabel\":\"arg1\",\"children\":[{\"type\":\"Variable\",\"valueType\":\"Text\",\"argLabel\":\"first string\",\"children\":null,\"scope\":\"current\",\"part\":{\"type\":\"Simple\",\"valueType\":\"Text\",\"name\":\"username\",\"part\":null}},{\"type\":\"Variable\",\"valueType\":\"Text\",\"argLabel\":\"second string\",\"children\":null,\"scope\":\"current\",\"part\":{\"type\":\"Simple\",\"valueType\":\"Text\",\"name\":\"confirm username\",\"part\":null}}],\"functionName\":\"EqualsIgnoreCase\"}]}\n";

        Assertions.assertTrue(condition.contains("\"name\":\"Username\""));
        Assertions.assertTrue(condition.contains("\"name\":\"Confirm Username\""));
        Assertions.assertTrue(condition.contains("\"functionName\":\"EqualsIgnoreCase\""));
    }

    @Test
    void textToNumberFunctionMakeADecision() {
        String query = "Check if the text of aadhar is the same as aadhar number\n";
        List<AIContextVariable> contextVariables = List.of(
                new AIContextVariable("Name", "Text", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Month", "Number", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Age", "Number", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Marks", "Number", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Aadhar", "Text", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Aadhar Number", "Number", "current", Map.of(), new ArrayList<>())
        );

        String condition = makeADecisionPromptTest.getCondition(query, contextVariables);
        String expectedCondition = "{\"type\":\"Expression\",\"valueType\":\"?\",\"argLabel\":\"arg1\",\"children\":[{\"type\":\"Function\",\"valueType\":\"Boolean\",\"argLabel\":\"arg1\",\"children\":[{\"type\":\"Variable\",\"valueType\":\"Text\",\"argLabel\":\"text in number form\",\"children\":null,\"scope\":\"current\",\"part\":{\"type\":\"Simple\",\"valueType\":\"Text\",\"name\":\"aadhar\",\"part\":null}},{\"type\":\"Variable\",\"valueType\":\"Double\",\"argLabel\":\"number\",\"children\":null,\"scope\":\"current\",\"part\":{\"type\":\"Simple\",\"valueType\":\"Double\",\"name\":\"aadhar number\",\"part\":null}}],\"functionName\":\"CompareTextToNumber\"}]}\n";


        Assertions.assertTrue(condition.contains("\"name\":\"Aadhar\""));
        Assertions.assertTrue(condition.contains("\"name\":\"Aadhar Number\""));
        Assertions.assertTrue(condition.contains("\"functionName\":\"CompareTextToNumber\""));
    }

    @Test
    void caseSensitiveSearchFunctionMakeADecision() {
        String query = "Do a case sensitive search for user id in password.\n";
        List<AIContextVariable> contextVariables = List.of(
                new AIContextVariable("Name", "Text", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Month", "Number", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Age", "Number", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Marks", "Number", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("User Id", "Text", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Password", "Text", "current", Map.of(), new ArrayList<>())
        );

        String condition = makeADecisionPromptTest.getCondition(query, contextVariables);
        String expectedCondition = "{\"type\":\"Expression\",\"valueType\":\"?\",\"argLabel\":\"arg1\",\"children\":[{\"type\":\"Function\",\"valueType\":\"Boolean\",\"argLabel\":\"arg1\",\"children\":[{\"type\":\"Variable\",\"valueType\":\"Text\",\"argLabel\":\"main string\",\"children\":null,\"scope\":\"current\",\"part\":{\"type\":\"Simple\",\"valueType\":\"Text\",\"name\":\"password\",\"part\":null}},{\"type\":\"Variable\",\"valueType\":\"Text\",\"argLabel\":\"search string\",\"children\":null,\"scope\":\"current\",\"part\":{\"type\":\"Simple\",\"valueType\":\"Text\",\"name\":\"user id\",\"part\":null}}],\"functionName\":\"CaseSensitiveSearch\"}]}\n";

        Assertions.assertTrue(condition.contains("\"name\":\"User Id\""));
        Assertions.assertTrue(condition.contains("\"name\":\"Password\""));
        Assertions.assertTrue(condition.contains("\"functionName\":\"CaseSensitiveSearch\""));
    }

    @Test
    void caseInsensitiveSearchFunctionMakeADecision() {
        String query = "Search for state in address.\n";
        List<AIContextVariable> contextVariables = List.of(
                new AIContextVariable("Name", "Text", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Month", "Number", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Age", "Number", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Marks", "Number", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("State", "Text", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Address", "Text", "current", Map.of(), new ArrayList<>())
        );

        String condition = makeADecisionPromptTest.getCondition(query, contextVariables);
        String expectedCondition = "{\"type\":\"Expression\",\"valueType\":\"?\",\"argLabel\":\"arg1\",\"children\":[{\"type\":\"Function\",\"valueType\":\"Boolean\",\"argLabel\":\"arg1\",\"children\":[{\"type\":\"Variable\",\"valueType\":\"Text\",\"argLabel\":\"main string\",\"children\":null,\"scope\":\"current\",\"part\":{\"type\":\"Simple\",\"valueType\":\"Text\",\"name\":\"address\",\"part\":null}},{\"type\":\"Variable\",\"valueType\":\"Text\",\"argLabel\":\"search string\",\"children\":null,\"scope\":\"current\",\"part\":{\"type\":\"Simple\",\"valueType\":\"Text\",\"name\":\"state\",\"part\":null}}],\"functionName\":\"CaseInSensitiveSearch\"}]}";

        Assertions.assertTrue(condition.contains("\"name\":\"State\""));
        Assertions.assertTrue(condition.contains("\"name\":\"Address\""));
        Assertions.assertTrue(condition.contains("\"functionName\":\"CaseInSensitiveSearch\""));
    }

}
