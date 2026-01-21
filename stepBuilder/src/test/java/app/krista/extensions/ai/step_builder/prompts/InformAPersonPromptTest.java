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
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static app.krista.extensions.ai.step_builder.constants.StepType.INFORM_A_PERSON;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@Disabled
class InformAPersonPromptTest {

    InformAPersonPromptTest() {
    }

    @SuppressWarnings("unchecked")
    @Test
    void testInformAPersonPrompt() throws Exception {
        List<AIContextVariable> variables = List.of(new AIContextVariable("Filename", "Text", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Folder", "Text", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Target File name", "Text", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Target Folder", "Text", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Bucket Details", "Text", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Files", "Text", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("File Id", "Text", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Folder Id", "Text", "current", Map.of(), new ArrayList<>()));

        Map<String, Object> options = new HashMap<>();
        Map<String, String> rolesTemplate = new HashMap<>();
        rolesTemplate.put("Reader", "Reader");
        rolesTemplate.put("Writer", "Writer");
        rolesTemplate.put("Owner", "Owner");
        options.put("roles", rolesTemplate);

        String query = "Inform bucket details, files, file id and folder id to reader";

        String answer = getResponseFromChatGPT(query, variables, options);

        String expectedResponse = """
                {
                \t“variables”: [“Bucket Details“, “Files“, “File Id“, “Folder Id“],
                \t“message”: “Here are the details of Bucket Details, Files, File Id, Folder Id”,
                \t“roles”: [“Reader“]
                """;

        ObjectMapper objectMapper = new ObjectMapper();

        Map<String, Object> map = objectMapper.readValue(answer, Map.class);

        assertNotNull(map.get("variables"));
        assertNotNull(map.get("message"));
        assertNotNull(map.get("roles"));
    }

    @SuppressWarnings("unchecked")
    @Test
    void testInformUserResourceFileNotFound() throws Exception {
        List<AIContextVariable> variables = List.of(
                new AIContextVariable("Filename", "Text", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Folder", "Text", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Target File name", "Text", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Target Folder", "Text", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Bucket Details", "Text", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Files", "List", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("File Id", "Text", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Folder Id", "Text", "current", Map.of(), new ArrayList<>())
        );

        Map<String, String> rolesTemplate = new HashMap<>();
        rolesTemplate.put("Author", "Author");
        rolesTemplate.put("Editor", "Editor");
        rolesTemplate.put("Reader", "Reader");

        Map<String, Object> options = new HashMap<>();
        options.put("roles", rolesTemplate);

        String query = "Inform the user that resource files not found so we are aborting copy.";

        String answer = getResponseFromChatGPT(query, variables, options);

        String expectedResponse = """
                {
                \t"variables": ["Files"],
                \t"message": "Source file not found.. Aborting copy.",
                \t"roles": []
                }""";

        ObjectMapper objectMapper = new ObjectMapper();

        Map<String, Object> map = objectMapper.readValue(answer, Map.class);

        assertNotNull(map.get("variables"));
        assertNotNull(map.get("message"));
        assertNotNull(map.get("roles"));
    }

    @SuppressWarnings("unchecked")
    @Test
    void testInformPersonAboutTargetFolder() throws Exception {
        List<AIContextVariable> variables = List.of(
                new AIContextVariable("File to Upload", "File", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Target Folder", "Text", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Replace existing file", "Boolean", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Folder List", "List", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Target Folder", "Text", "current", Map.of(), new ArrayList<>())
        );

        Map<String, String> rolesTemplate = new HashMap<>();
        rolesTemplate.put("Author", "Author");
        rolesTemplate.put("Editor", "Editor");
        rolesTemplate.put("Reader", "Reader");

        Map<String, Object> options = new HashMap<>();
        options.put("roles", rolesTemplate);

        String query = "Inform person about target folder";

        String answer = getResponseFromChatGPT(query, variables, options);

        String expectedResponse = """
                {
                \t"variables": ["Target Folder"],
                \t"message": "Here is the Target Folder: ",
                \t"roles": []
                }""";

        ObjectMapper objectMapper = new ObjectMapper();

        Map<String, Object> map = objectMapper.readValue(answer, Map.class);

        assertNotNull(map.get("variables"));
        assertNotNull(map.get("message"));
        assertNotNull(map.get("roles"));
    }

    @SuppressWarnings("unchecked")
    @Test
    void testInformCustomersAboutDiscountReview() throws Exception {
        List<AIContextVariable> variables = List.of(
                new AIContextVariable("Customer", "Text", "current", Map.of(), new ArrayList<>())
        );

        Map<String, String> rolesTemplate = new HashMap<>();
        rolesTemplate.put("Customer", "Customer");
        rolesTemplate.put("Seller", "Seller");
        rolesTemplate.put("Producer", "Producer");
        rolesTemplate.put("Manufacturer", "Manufacturer");

        Map<String, Object> options = new HashMap<>();
        options.put("roles", rolesTemplate);

        String query = "Inform customers I will review background for customer and use AI to determine discount";

        String answer = getResponseFromChatGPT(query, variables, options);

        String expectedResponse = """
                {
                \t"variables": ["Customer"],
                \t"message": "I will review the background for Customer and use AI to determine discount to be provided.",
                \t"roles": ["Customer"]
                }""";

        ObjectMapper objectMapper = new ObjectMapper();

        Map<String, Object> map = objectMapper.readValue(answer, Map.class);

        assertNotNull(map.get("variables"));
        assertNotNull(map.get("message"));
        assertNotNull(map.get("roles"));
    }

    @SuppressWarnings("unchecked")
    @Test
    void testInformDetailsToNonBuyerRoles() throws Exception {
        List<AIContextVariable> variables = List.of(
                new AIContextVariable("Customer", "Text", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Years as customer", "Number", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Annual spend", "Number", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Number of devices", "Number", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Device type", "Text", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Payment history", "Text", "current", Map.of(), new ArrayList<>())
        );

        Map<String, String> rolesTemplate = new HashMap<>();
        rolesTemplate.put("Buyer", "Buyer");
        rolesTemplate.put("Seller", "Seller");
        rolesTemplate.put("Contractor", "Contractor");

        Map<String, Object> options = new HashMap<>();
        options.put("roles", rolesTemplate);

        String query = "Inform all the details we got of customer to everyone except Buyer";

        String answer = getResponseFromChatGPT(query, variables, options);

        String expectedResponse = """
                {
                \t"variables": ["Years as customer", "Annual spend", "Number of devices", "Device type", "Payment history"],
                \t"message": "Details of the customer are: ",
                \t"roles": ["Seller", "Contractor"]
                }""";

        ObjectMapper objectMapper = new ObjectMapper();

        Map<String, Object> map = objectMapper.readValue(answer, Map.class);

        assertNotNull(map.get("variables"));
        assertNotNull(map.get("message"));
        assertNotNull(map.get("roles"));
    }

    @SuppressWarnings("unchecked")
    @Test
    void testInformDiscountToBuyerAndAiBot() throws Exception {
        List<AIContextVariable> variables = List.of(
                new AIContextVariable("Customer", "Text", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Years as customer", "Number", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Annual spend", "Number", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Number of devices", "Number", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Device type", "Text", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Payment history", "Text", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Discount decision", "Text", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Discount decision Confidence score", "Number", "current", Map.of(), new ArrayList<>())
        );

        Map<String, String> rolesTemplate = new HashMap<>();
        rolesTemplate.put("Buyer", "Buyer");
        rolesTemplate.put("Seller", "Seller");
        rolesTemplate.put("Contractor", "Contractor");
        rolesTemplate.put("Krista AI Bot", "Krista AI Bot");

        Map<String, Object> options = new HashMap<>();
        options.put("roles", rolesTemplate);

        String query = "Inform the results of how much discount we got with how much confidence to buyers and ai bot";

        String answer = getResponseFromChatGPT(query, variables, options);

        String expectedResponse = """
                {
                \t"variables": ["Discount decision", "Discount decision Confidence score"],
                \t"message": "Details of the Discount got and with confidence: ",
                \t"roles": ["Buyer", "Krista AI Bot"]
                }""";

        ObjectMapper objectMapper = new ObjectMapper();

        Map<String, Object> map = objectMapper.readValue(answer, Map.class);

        assertNotNull(map.get("variables"));
        assertNotNull(map.get("message"));
        assertNotNull(map.get("roles"));
    }

    @SuppressWarnings("unchecked")
    @Test
    void testInformPrescriptionRecommendation() throws Exception {
        List<AIContextVariable> variables = List.of(
                new AIContextVariable("Age", "Number", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Sex", "Pick One", "current", Map.of("Options", "[“Male“, “Female“]"), List.of()),
                new AIContextVariable("BP", "Pick One", "current", Map.of("Options", "[“High“, “Low“]"), List.of()),
                new AIContextVariable("Cholesterol", "Pick One", "current", Map.of("Options", "[“High“, “Low“]"), List.of()),
                new AIContextVariable("Sodium to Potassium ratio", "Number", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Prescription", "Text", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Prescription Confidence Score", "Text", "current", Map.of(), new ArrayList<>())
        );

        Map<String, String> rolesTemplate = new HashMap<>();
        rolesTemplate.put("Buyer", "Buyer");
        rolesTemplate.put("Seller", "Seller");
        rolesTemplate.put("Medical Expert", "Medical Expert");
        rolesTemplate.put("Doctor", "Doctor");
        rolesTemplate.put("Nurse", "Nurse");

        Map<String, Object> options = new HashMap<>();
        options.put("roles", rolesTemplate);

        String query = "Inform the user that we recommend prescription";

        String answer = getResponseFromChatGPT(query, variables, options);

        String expectedResponse = """
                {
                \t"variables": ["Prescription"],
                \t"message": "Recommending this prescription: ",
                \t"roles": []
                }""";

        ObjectMapper objectMapper = new ObjectMapper();

        Map<String, Object> map = objectMapper.readValue(answer, Map.class);

        assertNotNull(map.get("variables"));
        assertNotNull(map.get("message"));
        assertNotNull(map.get("roles"));
    }

    @SuppressWarnings("unchecked")
    @Test
    void testInformDoctorRecommendation() throws Exception {
        List<AIContextVariable> variables = List.of(
                new AIContextVariable("Age", "Number", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Sex", "Pick One", "current", Map.of("Options", "[“Male“, “Female“]"), List.of()),
                new AIContextVariable("BP", "Pick One", "current", Map.of("High", "Low"), List.of()),
                new AIContextVariable("Cholesterol", "Pick One", "current", Map.of("High", "Low"), List.of()),
                new AIContextVariable("Sodium to Potassium ratio", "Number", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Prescription", "Text", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Prescription Confidence Score", "Text", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Doctor Prescription", "Text", "current", Map.of(), new ArrayList<>())
        );

        Map<String, String> rolesTemplate = new HashMap<>();
        rolesTemplate.put("Buyer", "Buyer");
        rolesTemplate.put("Seller", "Seller");
        rolesTemplate.put("Medical Expert", "Medical Expert");
        rolesTemplate.put("Doctor", "Doctor");
        rolesTemplate.put("Nurse", "Nurse");

        Map<String, Object> options = new HashMap<>();
        options.put("roles", rolesTemplate);

        String query = "Inform the user that doctor recommends prescription";

        String answer = getResponseFromChatGPT(query, variables, options);

        String expectedResponse = """
                {
                \t"variables": ["Prescription"],
                \t"message": "Doctor has recommended this prescription: ",
                \t"roles": []
                }""";

        ObjectMapper objectMapper = new ObjectMapper();

        Map<String, Object> map = objectMapper.readValue(answer, Map.class);

        assertNotNull(map.get("variables"));
        assertNotNull(map.get("message"));
        assertNotNull(map.get("roles"));
    }


    String getResponseFromChatGPT(String query, List<AIContextVariable> variables, Map<String, Object> options) {
        PromptBuilder promptBuilder = PromptProviderFactory.get(INFORM_A_PERSON.toString(), variables, options, query);
        assert promptBuilder != null;
        String prompt = promptBuilder.build();
        LLMService llmService = LLMService.getInstance();
        return llmService.getAnswerFromLLM(List.of(prompt), query);
    }

}