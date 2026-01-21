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
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.MockitoAnnotations;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static app.krista.extensions.ai.step_builder.constants.StepType.ASK_A_PERSON;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.when;

@Disabled
class AskAPersonPromptTest {

    AskAPersonPromptTest() {
    }

    @Mock
    private LLMService mockLLMService;

    @BeforeEach
    public void setUp() {
        MockitoAnnotations.openMocks(this);

        try (MockedStatic<LLMService> mockedStatic = mockStatic(LLMService.class)) {
            mockedStatic.when(LLMService::getInstance).thenReturn(mockLLMService);
        }
    }

    @SuppressWarnings("unchecked")
    @Test
    void testAskAPersonPrompt() throws Exception {
        List<AIContextVariable> variables = List.of(
                new AIContextVariable("Customer", "Text", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Years as customer", "Number", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Annual spend", "Number", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Number of devices", "Number", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Device type", "Text", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Payment history", "Text", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Discount value", "Text", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Discount decision Confidence score", "Number", "current", Map.of(), new ArrayList<>()));

        Map<String, Object> options = new HashMap<>();
        Map<String, String> rolesTemplate = new HashMap<>();
        rolesTemplate.put("Buyer", "Buyer");
        rolesTemplate.put("Seller", "Seller");
        rolesTemplate.put("Contractor", "Contractor");
        options.put("roles", rolesTemplate);

        String query = "I have discount confidence score, please ask user to confirm discount value and inform this to Buyer. Create two paths one for claiming the discount and another to cancel the order.";
        String prompt = getPrompt(query, variables, options);

        String expectedResponse = """
                {
                \t"variables": ["Discount value"],
                \t"message": "Please confirm the discount value - Discount value",
                \t"roles": ["Buyer"],
                \t"paths": ["Claim Discount", "Cancel Order"]
                }""";
        when(mockLLMService.getAnswerFromLLM(List.of(prompt), query)).thenReturn(expectedResponse);

        String answer = mockLLMService.getAnswerFromLLM(List.of(prompt), query);
        assertNotNull(answer);

        ObjectMapper objectMapper = new ObjectMapper();
        Map<String, Object> map = objectMapper.readValue(answer, Map.class);

        assertNotNull(map.get("variables"));
        assertNotNull(map.get("message"));
        assertNotNull(map.get("roles"));
        assertNotNull(map.get("paths"));
    }

    String getPrompt(String query, List<AIContextVariable> variables, Map<String, Object> options) {
        PromptBuilder promptBuilder = PromptProviderFactory.get(ASK_A_PERSON.toString(), variables, options, query);
        assert promptBuilder != null;
        return promptBuilder.build();
    }

    @SuppressWarnings("unchecked")
    @Test
    void testAskAPersonPrompt1() throws Exception {
        List<AIContextVariable> variables = List.of(
                new AIContextVariable("Age", "Number", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Sex", "Pick One", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("BP", "Pick One", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Cholesterol", "Pick One", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Sodium to Potassium ratio", "Number", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Payment history", "Text", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Prescription", "Text", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Prescription Confidence Score", "Text", "current", Map.of(), new ArrayList<>()));

        Map<String, Object> options = new HashMap<>();
        Map<String, String> rolesTemplate = new HashMap<>();
        rolesTemplate.put("Patient", "Patient");
        rolesTemplate.put("Nurse", "Nurse");
        rolesTemplate.put("Doctor", "Doctor");
        options.put("roles", rolesTemplate);

        String query = "Ask a doctor’s recommendation based on age and BP and create paths to either Change Prescription or Admit the Patient";
        String prompt = getPrompt(query, variables, options);

        String expectedResponse = """
                {
                \t"variables": ["Age", "BP"],
                \t"message": "Doc, we have a patient aged: Age with BP blood pressure. What prescription would you recommend?",
                \t"roles": ["Doctor"],
                \t"paths": ["Change Prescription", "Admit the Patient"]
                }""";

        when(mockLLMService.getAnswerFromLLM(List.of(prompt), query)).thenReturn(expectedResponse);

        String answer = mockLLMService.getAnswerFromLLM(List.of(prompt), query);
        assertNotNull(answer);

        // Create ObjectMapper instance
        ObjectMapper objectMapper = new ObjectMapper();

        // Convert JSON string to Object
        Map<String, Object> map = objectMapper.readValue(answer, Map.class);

        assertNotNull(map.get("variables"));
        assertNotNull(map.get("message"));
        assertNotNull(map.get("roles"));
        assertNotNull(map.get("paths"));
    }

    @SuppressWarnings("unchecked")
    @Test
    void testAskAPersonPrompt2() throws Exception {
        List<AIContextVariable> variables = List.of(new AIContextVariable("Filename", "Text", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Age", "Number", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Sex", "Pick One", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("BP", "Pick One", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Cholesterol", "Pick One", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Sodium to Potassium ratio", "Number", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Prescription", "Text", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Prescription Confidence Score", "Text", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Doctor Prescription", "Text", "current", Map.of(), new ArrayList<>()));

        Map<String, Object> options = new HashMap<>();
        Map<String, String> rolesTemplate = new HashMap<>();
        rolesTemplate.put("Buyer", "Buyer");
        rolesTemplate.put("Seller", "Seller");
        rolesTemplate.put("Contractor", "Contractor");
        options.put("roles", rolesTemplate);

        String query = "Ask the user if he wants to order prescription from a pharmacy. Create two paths one to place the order and another to cancel it.";

        String prompt = getPrompt(query, variables, options);

        String expectedResponse = """
                {
                \t"message": "Would you like us to order the prescribed items from the pharmacy?",
                \t"paths": ["Place Order", "Cancel Order"]
                }""";

        when(mockLLMService.getAnswerFromLLM(List.of(prompt), query)).thenReturn(expectedResponse);

        String answer = mockLLMService.getAnswerFromLLM(List.of(prompt), query);
        assertNotNull(answer);

        // Create ObjectMapper instance
        ObjectMapper objectMapper = new ObjectMapper();

        // Convert JSON string to Object
        Map<String, Object> map = objectMapper.readValue(answer, Map.class);

        assertNotNull(map.get("message"));
        assertNotNull(map.get("paths"));
    }

    @SuppressWarnings("unchecked")
    @Test
    void testAskAPersonPrompt3() throws Exception {
        List<AIContextVariable> variables = List.of(
                new AIContextVariable("Label", "Text", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Page Number", "Number", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Page Size", "Number", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Mails", "List", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("The Request type", "Text", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Description", "Text", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Email", "Text", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Text to Interpret", "Text", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Sentiment", "Text", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Label", "Text", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Emotion", "Text", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Priority", "Text", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Category", "Text", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Category Confidence Score", "Text", "current", Map.of(), new ArrayList<>()));

        Map<String, Object> options = new HashMap<>();
        Map<String, String> rolesTemplate = new HashMap<>();
        rolesTemplate.put("Sender", "Sender");
        rolesTemplate.put("Receiver", "Receiver");
        rolesTemplate.put("Author", "Author");
        rolesTemplate.put("Reader", "Reader");
        options.put("roles", rolesTemplate);

        String query = "inform a user that we got low confidence and ask to confirm a Category";

        String prompt = getPrompt(query, variables, options);

        String expectedResponse = """
                {
                \t"variables": ["name", "Category Confidence Score"],
                \t"message": "I could not deduce what category you were referring to. I found Category with Category Confidence Score score. Could you please confirm?"
                }""";

        when(mockLLMService.getAnswerFromLLM(List.of(prompt), query)).thenReturn(expectedResponse);

        String answer = mockLLMService.getAnswerFromLLM(List.of(prompt), query);
        assertNotNull(answer);
        // Create ObjectMapper instance
        ObjectMapper objectMapper = new ObjectMapper();

        // Convert JSON string to Object
        Map<String, Object> map = objectMapper.readValue(answer, Map.class);

        assertNotNull(map.get("variables"));
        assertNotNull(map.get("message"));
    }

    @SuppressWarnings("unchecked")
    @Test
    void testAskAPersonPrompt4() throws Exception {
        List<AIContextVariable> variables = List.of(new AIContextVariable("Filename", "Text", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Input File", "File", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Sheet", "Text", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Data", "List", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Email", "Text", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Category", "Text", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Category Confidence Score", "Number", "current", Map.of(), new ArrayList<>()));

        Map<String, Object> options = new HashMap<>();
        Map<String, String> rolesTemplate = new HashMap<>();
        rolesTemplate.put("Sender", "Sender");
        rolesTemplate.put("Receiver", "Receiver");
        rolesTemplate.put("Author", "Author");
        rolesTemplate.put("Reader", "Reader");
        options.put("roles", rolesTemplate);

        String query = "inform a user that we got moderate confidence and ask to confirm a Category. Create two paths, one to Add more data and another to manually enter Category";

        String prompt = getPrompt(query, variables, options);

        String expectedResponse = """
                {
                \t"variables": ["Category Confidence Score", "Category"],
                \t"message": "I have moderate confidence on which category I should pick. Please check the Category for me. I found Category with Category Confidence Score score.",
                \t"paths": ["Add more data", "Manually enter Category"]
                }""";

        when(mockLLMService.getAnswerFromLLM(List.of(prompt), query)).thenReturn(expectedResponse);

        String answer = mockLLMService.getAnswerFromLLM(List.of(prompt), query);
        assertNotNull(answer);

        // Create ObjectMapper instance
        ObjectMapper objectMapper = new ObjectMapper();

        // Convert JSON string to Object
        Map<String, Object> map = objectMapper.readValue(answer, Map.class);

        assertNotNull(map.get("variables"));
        assertNotNull(map.get("message"));
        assertNotNull(map.get("paths"));
    }

    @SuppressWarnings("unchecked")
    @Test
    void testAskAPersonPrompt5() throws Exception {
        List<AIContextVariable> variables = List.of(new AIContextVariable("Filename", "Text", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Email", "Text", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Predicted Request Form", "Text", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Predicted Request type", "Text", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Predicted Topic", "Text", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Predicted Support Request Owner", "Text", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Subject", "Number", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Body", "Text", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Lowest Prediction Confidence", "Number", "current", Map.of(), new ArrayList<>()));

        Map<String, Object> options = new HashMap<>();
        Map<String, String> rolesTemplate = new HashMap<>();
        rolesTemplate.put("Sender", "Sender");
        rolesTemplate.put("Receiver", "Receiver");
        rolesTemplate.put("Author", "Author");
        rolesTemplate.put("Reader", "Reader");
        options.put("roles", rolesTemplate);

        String query = "inform a user that This Krista conversation is running in AI Collaboration Mode. The lowest prediction confidence score is Lowest Prediction Confidence. And ask, Would you like to review the predictions before creating a ticket in Salesforce? Then, create paths for Reviewing predictions and Proceeding with creating the ticket.";

        String prompt = getPrompt(query, variables, options);

        String expectedResponse = """
                {
                \t"variables": ["Lowest Prediction Confidence"],
                \t"message": "This Krista conversation is running in AI Collaboration Mode. The lowest prediction confidence score is Lowest Prediction Confidence. Would you like to review the predictions before creating a ticket in Salesforce?",
                \t"paths": ["Review Predictions", "Proceed with creating ticket"]
                }""";

        when(mockLLMService.getAnswerFromLLM(List.of(prompt), query)).thenReturn(expectedResponse);

        String answer = mockLLMService.getAnswerFromLLM(List.of(prompt), query);
        assertNotNull(answer);

        // Create ObjectMapper instance
        ObjectMapper objectMapper = new ObjectMapper();

        // Convert JSON string to Object
        Map<String, Object> map = objectMapper.readValue(answer, Map.class);

        assertNotNull(map.get("variables"));
        assertNotNull(map.get("message"));
        assertNotNull(map.get("paths"));
    }

    @SuppressWarnings("unchecked")
    @Test
    void testAskAPersonPrompt6() throws Exception {
        List<AIContextVariable> variables = List.of(new AIContextVariable("Filename", "Text", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Email", "Text", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Predicted Request Form", "Text", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Predicted Request type", "Text", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Predicted Topic", "Text", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Predicted Support Request Owner", "Text", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Subject", "Number", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Body", "Text", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Lowest Prediction Confidence", "Number", "current", Map.of(), new ArrayList<>()));

        Map<String, Object> options = new HashMap<>();
        Map<String, String> rolesTemplate = new HashMap<>();
        rolesTemplate.put("Sender", "Sender");
        rolesTemplate.put("Receiver", "Receiver");
        rolesTemplate.put("Author", "Author");
        rolesTemplate.put("Reader", "Reader");
        options.put("roles", rolesTemplate);

        String query = "Ask to select a correct topic, and inform predicted value of topic to the receiver and reader";

        String prompt = getPrompt(query, variables, options);
        String expectedResponse = """
                {
                \t"variables": ["Predicted Topic"],
                \t"message": "Please select the correct topic. The predicted value is Predicted Topic",
                \t"roles": ["Receiver", "Reader"]
                }""";
        when(mockLLMService.getAnswerFromLLM(List.of(prompt), query)).thenReturn(expectedResponse);

        String answer = mockLLMService.getAnswerFromLLM(List.of(prompt), query);
        assertNotNull(answer);

        // Create ObjectMapper instance
        ObjectMapper objectMapper = new ObjectMapper();

        // Convert JSON string to Object
        Map<String, Object> map = objectMapper.readValue(answer, Map.class);

        assertNotNull(map.get("variables"));
        assertNotNull(map.get("message"));
        assertNotNull(map.get("roles"));
    }

    @SuppressWarnings("unchecked")
    @Test
    void testAskAPersonPrompt7() throws Exception {
        List<AIContextVariable> variables = List.of(new AIContextVariable("Filename", "Text", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Customer Name", "Text", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Appointment Date Form", "Date", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Appointment Time", "Time", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Service Type", "Text", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Confirmation Number", "Text", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Confirmation Confidence Score", "Number", "current", Map.of(), new ArrayList<>()));

        Map<String, Object> options = new HashMap<>();
        Map<String, String> rolesTemplate = new HashMap<>();
        rolesTemplate.put("Customer", "Customer");
        rolesTemplate.put("Service Provider", "Service Provider");
        rolesTemplate.put("Administrator", "Administrator");
        options.put("roles", rolesTemplate);

        String query = "Inform the Customer that their service appointment has been scheduled for Appointment Date at Appointment Time. The confirmation number is Confirmation Number. Ask, “Would you like to confirm your appointment?” Then, create paths for confirming the appointment and rescheduling it.";

        String prompt = getPrompt(query, variables, options);

        String expectedResponse = """
                {
                \t"variables": ["Appointment Date", "Appointment Time", "Confirmation Number"],
                \t"message": "Your service appointment has been scheduled for Appointment Date at Appointment Time. The confirmation number is Confirmation Number. Would you like to confirm your appointment?",
                \t"paths": ["Confirm Appointment", "Reschedule Appointment"]
                }""";

        when(mockLLMService.getAnswerFromLLM(List.of(prompt), query)).thenReturn(expectedResponse);

        String answer = mockLLMService.getAnswerFromLLM(List.of(prompt), query);
        assertNotNull(answer);

        // Create ObjectMapper instance
        ObjectMapper objectMapper = new ObjectMapper();

        // Convert JSON string to Object
        Map<String, Object> map = objectMapper.readValue(answer, Map.class);

        assertNotNull(map.get("variables"));
        assertNotNull(map.get("message"));
        assertNotNull(map.get("paths"));
    }

    @SuppressWarnings("unchecked")
    @Test
    void testAskAPersonPrompt8() throws Exception {
        List<AIContextVariable> variables = List.of(new AIContextVariable("Filename", "Text", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Member Name", "Text", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Membership Expiry Date", "Date", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Renewal Fee", "Number", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Renewal Discount", "Text", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Renewal Confidence Score", "Number", "current", Map.of(), new ArrayList<>()));

        Map<String, Object> options = new HashMap<>();
        Map<String, String> rolesTemplate = new HashMap<>();
        rolesTemplate.put("Member", "Member");
        rolesTemplate.put("Administrator", "Administrator");
        rolesTemplate.put("Support Agent", "Support Agent");
        options.put("roles", rolesTemplate);

        String query = "Inform Member that their membership is set to expire on Membership Expiry Date. The renewal fee is Renewal Fee with a discount of Renewal Discount. Ask, “Would you like to proceed with renewing your membership?” Then, create paths for renewing the membership and contacting support for more information.";

        String prompt = getPrompt(query, variables, options);

        String expectedResponse = """
                {
                \t"variables": ["Membership Expiry Date", "Renewal Fee", "Renewal Discount"],
                \t"message": "Your membership is set to expire on Membership Expiry Date. The renewal fee is Renewal Fee with a discount of Renewal Discount. Would you like to proceed with renewing your membership?",
                \t"roles": ["Member"],
                \t"paths": ["Renew membership", "Contact Support"]
                }""";

        when(mockLLMService.getAnswerFromLLM(List.of(prompt), query)).thenReturn(expectedResponse);

        String answer = mockLLMService.getAnswerFromLLM(List.of(prompt), query);
        assertNotNull(answer);

        // Create ObjectMapper instance
        ObjectMapper objectMapper = new ObjectMapper();

        // Convert JSON string to Object
        Map<String, Object> map = objectMapper.readValue(answer, Map.class);

        assertNotNull(map.get("variables"));
        assertNotNull(map.get("message"));
        assertNotNull(map.get("roles"));
        assertNotNull(map.get("paths"));
    }

    @SuppressWarnings("unchecked")
    @Test
    void testAskAPersonPrompt9() throws Exception {
        List<AIContextVariable> variables = List.of(new AIContextVariable("Filename", "Text", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Customer Name", "Text", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Order Number", "Text", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Product Name", "Text", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Return Reason", "Text", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Return Instructions", "Text", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Return Confidence Score", "Number", "current", Map.of(), new ArrayList<>()));

        Map<String, Object> options = new HashMap<>();
        Map<String, String> rolesTemplate = new HashMap<>();
        rolesTemplate.put("Customer", "Customer");
        rolesTemplate.put("Support Agent", "Support Agent");
        rolesTemplate.put("Warehouse Staff", "Warehouse Staff");
        options.put("roles", rolesTemplate);

        String query = "Inform Member that their membership is set to expire on Membership Expiry Date. The renewal fee is Renewal Fee with a discount of Renewal Discount. Ask, “Would you like to proceed with renewing your membership?” Then, create paths for renewing the membership and contacting support for more information.";

        String prompt = getPrompt(query, variables, options);

        String expectedResponse = """
                {
                \t"variables": ["Order Number", "Product Name", "Return Reason"],
                \t"message": "Your return request for Product Name with Order Number has been received. The return reason is Return Reason. Would you like to confirm the return or provide additional information?",
                \t"paths": ["Confirm Return", "Provide additional information"]
                }""";

        when(mockLLMService.getAnswerFromLLM(List.of(prompt), query)).thenReturn(expectedResponse);

        String answer = mockLLMService.getAnswerFromLLM(List.of(prompt), query);
        assertNotNull(answer);

        // Create ObjectMapper instance
        ObjectMapper objectMapper = new ObjectMapper();

        // Convert JSON string to Object
        Map<String, Object> map = objectMapper.readValue(answer, Map.class);

        assertNotNull(map.get("variables"));
        assertNotNull(map.get("message"));
        assertNotNull(map.get("paths"));
    }

    @SuppressWarnings("unchecked")
    @Test
    void testAskAPersonPrompt10() throws Exception {
        List<AIContextVariable> variables = List.of(new AIContextVariable("Filename", "Text", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Subscriber Name", "Text", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Current Plan", "Text", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Proposed Plan", "Text", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Upgrade Fee", "Number", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Plan Upgrade Confidence Score", "Number", "current", Map.of(), new ArrayList<>()));

        Map<String, Object> options = new HashMap<>();
        Map<String, String> rolesTemplate = new HashMap<>();
        rolesTemplate.put("Subscriber", "Subscriber");
        rolesTemplate.put("Account Manager", "Account Manager");
        rolesTemplate.put("Billing Specialist", "Billing Specialist");
        options.put("roles", rolesTemplate);

        String query = "Inform about the opportunity to upgrade from Current Plan to Proposed Plan. The upgrade fee is Upgrade Fee. Ask, “Would you like to proceed with the plan upgrade?” Then, create paths for proceeding with the upgrade and declining the offer.";

        String prompt = getPrompt(query, variables, options);

        String expectedResponse = """
                {
                \t"variables": ["Current Plan", "Proposed Plan", "Upgrade Fee"],
                \t"message": "You have an opportunity to upgrade from Current Plan to Proposed Plan. The upgrade fee is Upgrade Fee. Would you like to proceed with the plan upgrade?",
                \t"paths": ["Upgrade Plan", "Decline Offer"]
                }""";

        when(mockLLMService.getAnswerFromLLM(List.of(prompt), query)).thenReturn(expectedResponse);

        String answer = mockLLMService.getAnswerFromLLM(List.of(prompt), query);
        assertNotNull(answer);

        // Create ObjectMapper instance
        ObjectMapper objectMapper = new ObjectMapper();

        // Convert JSON string to Object
        Map<String, Object> map = objectMapper.readValue(answer, Map.class);

        assertNotNull(map.get("variables"));
        assertNotNull(map.get("message"));
        assertNotNull(map.get("paths"));
    }

    @SuppressWarnings("unchecked")
    @Test
    void testAskAPersonPrompt11() throws Exception {
        List<AIContextVariable> variables = List.of(new AIContextVariable("Filename", "Text", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Subscriber Name", "Text", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Current Plan", "Text", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Proposed Plan", "Text", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Upgrade Fee", "Number", "current", Map.of(), new ArrayList<>()),
                new AIContextVariable("Plan Upgrade Confidence Score", "Number", "current", Map.of(), new ArrayList<>()));

        Map<String, Object> options = new HashMap<>();
        Map<String, String> rolesTemplate = new HashMap<>();
        rolesTemplate.put("Subscriber", "Subscriber");
        rolesTemplate.put("Account Manager", "Account Manager");
        rolesTemplate.put("Billing Specialist", "Billing Specialist");
        options.put("roles", rolesTemplate);

        String query = "I want to ask all developers about their daily status. I want to greet them with a welcome message and ask them the following information:1)What you did the previous day2) What you plan to do today3)Anything you are blocked upon. Everything put in message";

        String prompt = getPrompt(query, variables, options);

        String expectedResponse = """
                {
                \t"variables": ["Previous day Plan", "Today’s Plan", "Blocked upon"],
                \t"message": "Welcome! Please provide the following details: 1) What you did the previous day 2) What you plan to do today 3) Anything you are blocked upon"
                }""";
        when(mockLLMService.getAnswerFromLLM(List.of(prompt), query)).thenReturn(expectedResponse);

        String answer = mockLLMService.getAnswerFromLLM(List.of(prompt), query);
        assertNotNull(answer);

        // Create ObjectMapper instance
        ObjectMapper objectMapper = new ObjectMapper();

        // Convert JSON string to Object
        Map<String, Object> map = objectMapper.readValue(answer, Map.class);

        assertNotNull(map.get("variables"));
        assertNotNull(map.get("message"));
    }

    @Test
    void testAskAPersonPrompt12() throws Exception {
        List<AIContextVariable> variables = List.of(new AIContextVariable("Entity", "EntityReference", "current", Map.of(),
                List.of(new AIContextVariable("User Name", "Text", "current", Map.of(), new ArrayList<>()),
                        new AIContextVariable("User Age", "Number", "current", Map.of(), new ArrayList<>()))));
        Map<String, Object> options = new HashMap<>();
        Map<String, String> rolesTemplate = new HashMap<>();
        rolesTemplate.put("Manager", "Manager");
        options.put("roles", rolesTemplate);

        String query = "I want to greet entity user name with a welcome message and ask them the following information:1)What you did the previous day2) What you plan to do today3)Anything you are blocked upon. Everything put in message";

        String expectedResponse = """
                {
                \t"variables": ["Previous day Plan", "Today’s Plan", "Blocked upon"],
                \t"message": "Welcome Entity.User Name! Please provide the following details: 1) What you did the previous day 2) What you plan to do today 3) Anything you are blocked upon"
                }""";

        String prompt = getPrompt(query, variables, options);
        when(mockLLMService.getAnswerFromLLM(List.of(prompt), query)).thenReturn(expectedResponse);

        String answer = mockLLMService.getAnswerFromLLM(List.of(prompt), query);
        assertNotNull(answer);
        // Create ObjectMapper instance
        ObjectMapper objectMapper = new ObjectMapper();

        // Convert JSON string to Object
        Map<?, ?> tempMap = objectMapper.readValue(answer, Map.class);
        Map<String, Object> map = objectMapper.convertValue(tempMap, new TypeReference<>() {
        });

        assertNotNull(map.get("variables"));
        assertNotNull(map.get("message"));
    }

}