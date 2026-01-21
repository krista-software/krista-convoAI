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

package app.krista.extensions.ai.step_builder.step_title.steps;

import app.krista.extensions.ai.step_builder.dto.ConversationDefinition;
import app.krista.extensions.ai.step_builder.dto.ConversationStep;
import app.krista.extensions.ai.step_builder.service.LLMService;
import com.google.gson.JsonObject;

import java.util.Map;

public class AskKristaAiTitleGenerator extends BaseStepTitleGenerator {

    public AskKristaAiTitleGenerator(ConversationStep conversationStep, ConversationDefinition conversationDefinition, Map<String, Object> options, LLMService llmService) {
        super(conversationStep, conversationDefinition, options, llmService);
    }

    @Override
    public String generateStepTitle() {
        return getResponseFromLLM();
    }

    @Override
    public String extractAttributes() {
        StringBuilder extractedAttributes = new StringBuilder();
        String PROMPT_FOR_ASK_KRISTA_AI = """
                Do not include any descriptive prefixes like 'Step Title', 'model', 'generate,' etc., in the title.\s
                Prediction Name: the variable name of the predicted output from the model.
                Prediction Type: the type of model. If the Prediction Type is "PICK_ONE", it indicates a classification model; if it's "NUMBER", it indicates a regression model; if it's "ANOMALY", it indicates a model for detecting anomalous values in datasets.
                Here is the JSON data:
                """;
        extractedAttributes.append(PROMPT_FOR_ASK_KRISTA_AI);
        JsonObject attributesJson = new JsonObject();
        attributesJson.addProperty("Prediction Name", (String) getAttributeValue("predictionName"));
        attributesJson.addProperty("Prediction Type", (String) getAttributeValue("predictionType"));
        extractedAttributes.append(attributesJson);
        return extractedAttributes.toString();
    }

}
