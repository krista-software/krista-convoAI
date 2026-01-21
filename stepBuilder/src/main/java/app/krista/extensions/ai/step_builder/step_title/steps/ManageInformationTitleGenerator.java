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

import app.krista.extensions.ai.step_builder.constants.Constants;
import app.krista.extensions.ai.step_builder.dto.ConversationDefinition;
import app.krista.extensions.ai.step_builder.dto.ConversationStep;
import app.krista.extensions.ai.step_builder.service.LLMService;
import com.google.gson.JsonObject;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class ManageInformationTitleGenerator extends BaseStepTitleGenerator {

    public ManageInformationTitleGenerator(ConversationStep conversationStep,
                                           ConversationDefinition conversationDefinition,
                                           Map<String, Object> options,
                                           LLMService llmService) {
        super(conversationStep, conversationDefinition, options, llmService);
    }

    @Override
    public String generateStepTitle() {
        return getResponseFromLLM();
    }

    @SuppressWarnings("unchecked")
    @Override
    public String extractAttributes() {
        List<Map<String, String>> items = new ArrayList<>();
        List<Map<String, Object>> infoItems = getAttributeValue("infoItems");

        JsonObject attributesJson = getTitleAndDescriptionAppendedPrompt();

        for (Map<String, Object> infoItem : infoItems) {
            String operationType = (String) infoItem.get(Constants.OPERATION_TYPE);
            Map<String, Object> field = (Map<String, Object>) infoItem.get("field");
            String fieldName = (String) field.get("name");
            String fieldType = (String) field.get("fieldType");
            items.add(Map.of(Constants.OPERATION_TYPE, operationType, "fieldName", fieldName, "fieldType", fieldType));
        }
        attributesJson.add("items", Constants.GSON.toJsonTree(items));
        return attributesJson.toString();
    }

}
