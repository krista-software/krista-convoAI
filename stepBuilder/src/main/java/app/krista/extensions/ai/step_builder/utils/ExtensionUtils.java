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

package app.krista.extensions.ai.step_builder.utils;

import app.krista.extension.executor.ExtensionResponse;
import app.krista.extension.executor.Invoker;

import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Map;

import static app.krista.extensions.ai.step_builder.constants.Constants.MULTI_MEDIA_LLM_KEY;
import static app.krista.extensions.ai.step_builder.constants.Constants.TEXT_CENTRIC_LLM_KEY;
import static app.krista.extensions.ai.step_builder.utils.DateUtils.FORMATTER_WITH_SECONDS;


public class ExtensionUtils {

    private ExtensionUtils() {
    }

    /**
     * Checks if the Text-Centric LLM dependency binding is missing or invalid.
     *
     * @param invoker the invoker to check
     * @return true if the Text-Centric LLM binding is missing or blank, false otherwise
     */
    public static boolean hasTextCentricBindingFailure(Invoker invoker) {
        return hasBindingFailure(invoker, TEXT_CENTRIC_LLM_KEY);
    }

    /**
     * Checks if the Multi-Media LLM dependency binding is missing or invalid.
     *
     * @param invoker the invoker to check
     * @return true if the Multi-Media LLM binding is missing or blank, false otherwise
     */
    public static boolean hasMultiMediaBindingFailure(Invoker invoker) {
        return hasBindingFailure(invoker, MULTI_MEDIA_LLM_KEY);
    }

    /**
     * Checks if a specific dependency binding is missing or invalid.
     *
     * @param invoker the invoker to check
     * @param key the dependency key to validate
     * @return true if the binding is missing, null, or blank, false otherwise
     */
    private static boolean hasBindingFailure(Invoker invoker, String key) {
        if (invoker == null || invoker.getBindings() == null || invoker.getBindings().isEmpty()) {
            return true;
        }
        String binding = invoker.getBindings().get(key);
        return binding == null || binding.isBlank();
    }

    /**
     * Creates a standardized error response for extension failures.
     *
     * @param message the error message
     * @param exceptionType the type of exception that occurred
     * @param stackTrace the stack trace as a string, or null if not available
     * @param responseValue additional response data to include
     * @return an ExtensionResponse with FAILURE result and error details
     */
    public static ExtensionResponse createErrorResponse(String message, ExtensionResponse.Error.ExceptionType exceptionType, String stackTrace, Map<String, Object> responseValue) {
        ExtensionResponse.Error error = new ExtensionResponse.Error(message, System.currentTimeMillis(), exceptionType, stackTrace);
        return new ExtensionResponse(ExtensionResponse.Result.FAILURE, responseValue, error, null, null);
    }

    /**
     * Builds a date context string with the current date, day of week, and epoch time for the specified timezone.
     * This context is used to provide temporal information to the LLM.
     *
     * @param zonedId the timezone to use for the date context
     * @return a formatted string containing the current date, day of week, and epoch milliseconds
     */
    public static String buildDateContext(ZoneId zonedId) {
        ZonedDateTime nowZoned = ZonedDateTime.now(zonedId);
        Instant now = nowZoned.toInstant();

        String formattedDateTime = FORMATTER_WITH_SECONDS.format(nowZoned);
        String dayOfWeek = nowZoned.getDayOfWeek().toString();

        return String.format(
                "Today's date is: %s (%s). Epoch time in milliseconds: %d",
                formattedDateTime,
                dayOfWeek,
                now.toEpochMilli()
        );
    }
}
