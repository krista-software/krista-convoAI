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

package app.krista.extensions.ai.step_builder;

import app.krista.extension.executor.ExtensionCatalogRequest;
import app.krista.extension.executor.Invoker;
import app.krista.extension.impl.anno.*;
import app.krista.extension.request.ExecutionMode;
import org.slf4j.LoggerFactory;

import javax.inject.Inject;
import javax.inject.Named;
import java.util.Map;
import java.util.concurrent.ExecutionException;

import static app.krista.extensions.ai.step_builder.constants.Constants.*;
import static app.krista.extensions.ai.step_builder.utils.ExtensionUtils.hasMultiMediaBindingFailure;
import static app.krista.extensions.ai.step_builder.utils.ExtensionUtils.hasTextCentricBindingFailure;

@Java(version = Java.Version.JAVA_21)
@Extension(version = "2.5.3", name = "Studio AI", supportingModes = ExecutionMode.LIVE)
@StaticResource(path = "docs", file = "docs")
@Domain(id = "catEntryDomain_6568c455-2416-4fcf-8d7a-2f3e0bef059b",
        name = "LLMs",
        ecosystemId = "catEntryEcosystem_d3b05047-07b0-4b06-95a3-9fb8f7f608d9",
        ecosystemName = "Krista",
        ecosystemVersion = "816eb398-3866-48f8-b98a-9bc14b25a624")
@Dependency(name = TEXT_CENTRIC_LLM_KEY, domainId = "catEntryDomain_6568c455-2416-4fcf-8d7a-2f3e0bef059b",
        description = "A language model focused on generating and processing text, with optional support for multi-modal tasks.")
@Domain(id = "catEntryDomain_6568c455-2416-4fcf-8d7a-2f3e0bef059b",
        name = "LLMs",
        ecosystemId = "catEntryEcosystem_d3b05047-07b0-4b06-95a3-9fb8f7f608d9",
        ecosystemName = "Krista",
        ecosystemVersion = "816eb398-3866-48f8-b98a-9bc14b25a624")
@Dependency(name = MULTI_MEDIA_LLM_KEY, domainId = "catEntryDomain_6568c455-2416-4fcf-8d7a-2f3e0bef059b",
        description = "A mandatory model specialized in generating images, with potential support for other media types.")
public class StudioAIExtension {

    private final Invoker self;
    private final Invoker textInvoker;
    private final Invoker mediaInvoker;
    private static final org.slf4j.Logger LOGGER = LoggerFactory.getLogger(StudioAIExtension.class);

    @Inject
    public StudioAIExtension(@Named("self") Invoker self,
                             @Named(TEXT_CENTRIC_LLM_KEY) Invoker textInvoker,
                             @Named(MULTI_MEDIA_LLM_KEY) Invoker mediaInvoker) {
        this.self = self;
        this.textInvoker = textInvoker;
        this.mediaInvoker = mediaInvoker;
    }

    /**
     * Provides custom tabs for the extension UI.
     * Adds a Documentation tab that points to the static documentation resources.
     *
     * @return a map containing tab names and their corresponding paths
     */
    @InvokerRequest(InvokerRequest.Type.CUSTOM_TABS)
    public Map<String, String> customTabs() {
        return Map.of("Documentation", "static/docs");
    }

    /**
     * Tests the connection to both Text-Centric and Multi-Media LLM dependencies.
     * Validates that both dependencies are configured and can be successfully connected.
     * For Multi-Media LLM, also verifies that image generation capability is supported.
     *
     * @throws IllegalArgumentException if Text-Centric LLM is not configured
     * @throws IllegalArgumentException if Text-Centric LLM connection test fails
     * @throws IllegalArgumentException if Multi-Media LLM is not configured
     * @throws IllegalArgumentException if Multi-Media LLM does not support image generation
     * @throws IllegalArgumentException if Multi-Media LLM connection test fails
     */
    @InvokerRequest(InvokerRequest.Type.TEST_CONNECTION)
    public void testConnection() {
        LOGGER.info("Testing connection...");
        if (hasTextCentricBindingFailure(self)) {
            throw new IllegalArgumentException("Text-Centric LLM is not configured. Please add a Text-Centric LLM dependency in the extension setup page");
        }
        try {
            textInvoker.testConnection().get();
        } catch (InterruptedException | ExecutionException cause) {
            LOGGER.info("{} testing connection failed.", textInvoker.getInvokerName(), cause);
            Throwable rootCause = (cause.getCause() != null) ? cause.getCause() : cause;
            String rootCauseMessage = (rootCause.getMessage() != null) ? rootCause.getMessage() : "Connection test failed. Please verify your LLM credentials and network connectivity";
            throw new IllegalArgumentException(textInvoker.getInvokerName() + " connection test failed: " + rootCauseMessage + ". Check the Diagnostics tab for details", cause);
        }
        if (hasMultiMediaBindingFailure(self)) {
            throw new IllegalArgumentException("Multi-Media LLM is not configured. Please add a Multi-Media LLM dependency in the extension setup page");
        }
        Map<String, ? extends ExtensionCatalogRequest> catalogRequests = mediaInvoker.getCatalogRequests();
        if (!catalogRequests.containsKey(GENERATE_IMAGE_REQUEST_ID)) {
            throw new IllegalArgumentException(INVOKER_IMAGE_GEN_NOT_SUPPORT_ERROR);
        }
        try {
            mediaInvoker.testConnection().get();
        } catch (InterruptedException | ExecutionException cause) {
            LOGGER.info("{} testing connection failed.", mediaInvoker.getInvokerName(), cause);
            Throwable rootCause = (cause.getCause() != null) ? cause.getCause() : cause;
            String rootCauseMessage = (rootCause.getMessage() != null) ? rootCause.getMessage() : "Connection test failed. Please verify your LLM credentials and network connectivity";
            throw new IllegalArgumentException(mediaInvoker.getInvokerName() + " connection test failed: " + rootCauseMessage + ". Check the Diagnostics tab for details", cause);
        }

    }
}
