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

package app.krista.extensions.ai.step_builder.constants;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.gson.Gson;

import java.time.ZoneId;
import java.time.ZoneOffset;

public class Constants {

    public static final String CLAUDE_LLM_EXTENSION_ID = "catEntryExtn_43064877-0173-4acf-935e-64a8a4343df3";
    public static final String KRISTA_LLM_EXTENSION_ID = "catEntryExtn_f8f02ca3-95bf-4dd9-904c-51aff9ba5326";
    public static final String ASK_LLM_REQUEST_ID = "localDomainRequest_ead52dea-aabc-4d65-abab-8f23284dece2";
    public static final String ASK_LLM_2_REQUEST_ID = "localDomainRequest_2f936e7b-c926-457e-97f1-89c3ab5872aa";
    public static final String GENERATE_IMAGE_REQUEST_ID = "localDomainRequest_142590f5-5dd8-47bc-9444-4f378c63a73b";
    public static final String ASK_QUESTION_FROM_IMAGES_REQUEST_ID = "localDomainRequest_e938c1da-32ab-42d3-90b9-bd99be9697de";
    public static final String TEXT_CENTRIC_LLM_KEY = "Text-Centric LLM";
    public static final String MULTI_MEDIA_LLM_KEY = "Multi-Media LLM";
    public static final String CONDITION = "condition";
    public static final String CHILDREN = "children";
    public static final Gson GSON = new Gson();
    public static final ZoneId DEFAULT_ZONE = ZoneOffset.UTC;
    public static final String CONDITION_TYPE = "conditionType";
    public static final String DECISION_TABLE = "decisionTable";
    public static final String SWITCH_CASE = "switchCase";
    public static final String DATA_PRESENT = "dataPresent";
    public static final String IF_ELSE = "ifElse";
    public static final String EXPRESSION = "expression";
    public static final String BRANCH = "branch";
    public static final String LOOPING_TYPE = "loopingType";
    public static final String COLLECTION = "collection";
    public static final String STEP_NAME = "stepName";
    public static final String STEP_DESCRIPTION = "stepDescription";
    public static final String ROLES = "roles";
    public static final String PEOPLE = "people";
    public static final String PROMPT =
            "Generate a more informative title for the step in less than ten words. The output should only contain the text for the title without any quotations or special characters";
    public static final String PROMPT_FOR_CONDITION =
            "\nGenerate title in less than 8 words from given expression, response should contain only title without any special characters";
    public static final String MESSAGE = "message";
    public static final String MESSAGE_TEMPLATE = "messageTemplate";
    public static final String FIELD_NAME = "fieldName";
    public static final String FIELD_TYPE1 = "fieldType";
    public static final String PAGES = "pages";
    public static final String FIELD = "field";
    public static final String OPERATION_TYPE = "operationType";
    public static final String SCHEDULE_TYPE = "scheduleType";
    public static final String TARGET_AUDIENCE = "targetAudience";
    public static final String ERROR_MESSAGE = "errorMessage";
    public static final String EXTENSION_INVOKER = "extensionInvoker";
    public static final String ENTITY_REQUEST = "entityRequest";
    public static final String REQUEST = "request";
    public static final String ENTITY_NAME = "entityName";
    public static final String CONVERSATIONS = "conversations";
    public static final String TYPE = "type";
    public static final String VALUE_TYPE = "valueType";
    public static final String VALUE = "value";
    public static final String SCOPE = "scope";
    public static final String PART = "part";
    public static final String NAME = "name";
    public static final String TO = "to";
    public static final String FROM = "from";
    public static final String ARG_LABEL = "argLabel";
    public static final String TITLE = "title";
    public static final String DESCRIPTION = "description";
    public static final String ICON = "icon";
    public static final String CONVERSATION_NAME = "conversationName";
    public static final String CHANNEL_NAME = "channelName";
    public static final String GENERIC_ENTITIES_MAPPING = "genericEntitiesMapping";
    public static final String RESPONSE_OUTPUT_MAPPING = "responseOutputMapping";
    public static final String RESPONSE_OUTPUT = "responseOutput";
    public static final String DATA_PRESENT_CONDITIONS = "dataPresentConditions";
    public static final String FUNCTION_NAME = "functionName";
    public static final String INFO_ITEMS = "infoItems";
    public static final String INFO_TYPE = "infoType";
    public static final String VARIABLE = "variable";
    public static final String FRAME = "frame";
    public static final String PARENT_MAP = "parentMap";
    public static final String ALLOW_SYSTEM_DELETE = "allowSystemDelete";
    public static final String FIELDS = "fields";
    public static final String MULTI_FIELD = "multifield";
    public static final String LIST = "list";
    public static final String TABLE = "table";
    public static final String FILE = "file";
    public static final String CAMERA = "camera";
    public static final String IMAGE_GEN_NOT_SUPPORT_ERROR = "Image generation is not available. Please configure a Multi-Media LLM that supports image generation in the extension setup page, then test the connection in the Diagnostics tab";
    public static final String INVOKER_IMAGE_GEN_NOT_SUPPORT_ERROR = "The selected Multi-Media LLM does not support image generation. Please select a different LLM that includes image generation capabilities (such as DALL-E or Stable Diffusion)";
    // Standard ObjectMapper for general use
    public static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    // ObjectMapper configured to ignore unknown properties
    public static final ObjectMapper LENIENT_OBJECT_MAPPER = createLenientObjectMapper();

    private static ObjectMapper createLenientObjectMapper() {
        ObjectMapper mapper = new ObjectMapper();
        mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
        return mapper;
    }

    public static String getDependencyEmptyError(String invokerName) {
        return String.format("Required LLM dependency is missing. Please configure the Text-Centric LLM in the '%s' extension setup page and verify the connection in the Diagnostics tab", invokerName);
    }
}
