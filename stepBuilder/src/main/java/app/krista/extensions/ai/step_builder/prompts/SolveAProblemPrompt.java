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

import app.krista.extensions.ai.step_builder.constants.ResourceLoader;
import app.krista.extensions.ai.step_builder.dto.ExpectedOutput;

import java.util.List;
import java.util.regex.Matcher;

import static app.krista.extensions.ai.step_builder.constants.Constants.DEFAULT_ZONE;
import static app.krista.extensions.ai.step_builder.constants.PromptConstants.*;
import static app.krista.extensions.ai.step_builder.utils.ExtensionUtils.buildDateContext;

public class SolveAProblemPrompt {

    private final String systemPromptTemplate;
    private final String userPromptTemplate;
    private final String examples;

    private static SolveAProblemPrompt INSTANCE;

    private SolveAProblemPrompt(String systemPromptTemplate, String userPromptTemplate, String examples) {
        this.systemPromptTemplate = systemPromptTemplate;
        this.userPromptTemplate = userPromptTemplate;
        this.examples = examples;
    }

    public static SolveAProblemPrompt getInstance() {
        if (INSTANCE == null) {
            String system = ResourceLoader.getResourceFileAsString("prompts/solve_a_problem_system.txt");
            String user = ResourceLoader.getResourceFileAsString("prompts/solve_a_problem_user.txt");
            String examples = ResourceLoader.getResourceFileAsString("examples/solve_a_problem.txt");
            INSTANCE = new SolveAProblemPrompt(system, user, examples);
        }
        return INSTANCE;
    }

    public static String getSystemPrompt() {
        return getInstance().systemPromptTemplate;
    }

    public static String getUserPrompt(String query, String contextVariables, String ignoredFiles, List<ExpectedOutput> expectedOutputs) {
        SolveAProblemPrompt instance = getInstance();
        String dateContext = buildDateContext(DEFAULT_ZONE);
        String fullContext = contextVariables + ignoredFiles;

        return instance.examples + instance.userPromptTemplate
                .replaceAll(DATE, Matcher.quoteReplacement(dateContext))
                .replaceAll(QUERY, Matcher.quoteReplacement(query))
                .replaceAll(CONTEXT_VARIABLES, Matcher.quoteReplacement(fullContext))
                .replaceAll(EXPECTED_OUTPUTS, Matcher.quoteReplacement(expectedOutputs.toString()));
    }
}
