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

package app.krista.extensions.ai.step_builder.step_json_builder;

import static app.krista.extensions.ai.step_builder.constants.StepType.*;

public class StepJSONBuilderProvider {

    public static StepJSONBuilder get(String stepType, String stepJson) {
        if (PERSON_MAKES_A_REQUEST.equalsName(stepType)) {
            return new PersonMakesARequestStepBuilder(stepJson);
        } else if (INFORM_A_PERSON.equalsName(stepType)) {
            return new InformAPersonStepBuilder(stepJson);
        } else if (ASK_A_PERSON.equalsName(stepType)) {
            return new AskAPersonStepBuilder(stepJson);
        } else if (ASK_A_SYSTEM.equalsName(stepType)) {
            return new AskASystemStepBuilder(stepJson);
        } else if (SYSTEM_TRIGGER.equalsName(stepType)) {
            return new SystemTriggerStepBuilder(stepJson);
        } else if (MAKE_A_DECISION.equalsName(stepType)) {
            return new MakeADecisionStepBuilder(stepJson);
        } else if (LOOP.equalsName(stepType)) {
            return new LOOPStepBuilder(stepJson);
        }
        return null;
    }
}
