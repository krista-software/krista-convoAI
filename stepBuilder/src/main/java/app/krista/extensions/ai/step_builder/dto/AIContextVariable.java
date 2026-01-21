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

package app.krista.extensions.ai.step_builder.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@JsonIgnoreProperties(ignoreUnknown = true)
public class AIContextVariable {

    private String name;
    private String fieldType;
    private String scope;
    private List<AIContextVariable> subAIContextVariables;
    private Map<String, Object> metaData = new HashMap<>();

    public AIContextVariable() {
    }

    public AIContextVariable(String name, String fieldType, String scope, Map<String, Object> metaData, List<AIContextVariable> subAIContextVariables) {
        this.name = name;
        this.fieldType = fieldType;
        this.scope = scope;
        this.metaData = metaData;
        this.subAIContextVariables = subAIContextVariables;
    }

    public AIContextVariable(String name, String fieldType, List<AIContextVariable> subAIContextVariables) {
        this.name = name;
        this.fieldType = fieldType;
        this.subAIContextVariables = subAIContextVariables;
    }

    public AIContextVariable(String name, String fieldType) {
        this.name = name;
        this.fieldType = fieldType;
    }


    @Override
    public String toString() {
        return "{" +
                "\"name\": \"" + name + "\"," +
                "\"fieldType\": \"" + fieldType + "\"" +
                (metaData.isEmpty() ? "" : ", \"metaData\": " + metaData) +
                ((subAIContextVariables == null || subAIContextVariables.isEmpty()) ? "" : ", \"subAIContextVariables\": " + subAIContextVariables) +
                "}";
    }

    public String getName() {
        return name;
    }

    public String getFieldType() {
        return fieldType;
    }

    public String getScope() {
        return scope;
    }

    public List<AIContextVariable> getSubAIContextVariables() {
        return subAIContextVariables;
    }
}
