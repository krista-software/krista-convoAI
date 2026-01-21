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

package app.krista.extensions.ai.step_builder.conversation_content.extractors;

import app.krista.extensions.ai.step_builder.conversation_content.StepInformationExtractor;
import app.krista.extensions.ai.step_builder.dto.KristaConversationStep;
import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

import java.util.List;
import java.util.Map;

/**
 * Extractor for Manage Information steps
 */
public class ManageInformationExtractor extends StepInformationExtractor {

    public ManageInformationExtractor(Gson gson, Map<String, Object> options) {
        super(gson, options);
    }

    @SuppressWarnings("unchecked")
    @Override
    public void extractInformation(KristaConversationStep step, Map<String, Object> stepsContext) {
        JsonObject jsonObject = createBaseStepObject(step);
        List<Map<String, Object>> infoItems = getAttributeValue(step, "infoItems");

        if (infoItems != null) {
            JsonArray items = new JsonArray();
            for (Map<String, Object> infoItem : infoItems) {
                JsonObject item = new JsonObject();
                item.addProperty("operationType", (String) infoItem.get("operationType"));

                Map<String, Object> field = (Map<String, Object>) infoItem.get("field");
                if (field != null) {
                    item.addProperty("fieldName", (String) field.get("name"));
                    item.addProperty("fieldType", (String) field.get("fieldType"));
                }

                items.add(item);
            }
            jsonObject.add("items", items);
        }

        stepsContext.put("Manage Information", jsonObject);
    }
}