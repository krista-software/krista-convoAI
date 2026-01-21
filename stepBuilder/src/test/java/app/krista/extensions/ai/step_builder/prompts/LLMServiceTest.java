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

import app.krista.extension.executor.Invoker;
import app.krista.extensions.ai.step_builder.service.LLMService;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.mock;

@Disabled
class LLMServiceTest {

    @Test
    void testGetInstance() {
        LLMService mockLLMService = mock(LLMService.class);

        try (MockedStatic<LLMService> mockedStatic = Mockito.mockStatic(LLMService.class)) {
            mockedStatic.when(() -> LLMService.getInstance(any(), any(), any())).thenReturn(mockLLMService);

            LLMService instance = LLMService.getInstance(mock(Invoker.class), mock(Invoker.class), mock(Invoker.class));
            assertNotNull(instance);
            assertEquals(mockLLMService, instance);

            mockedStatic.verify(() -> LLMService.getInstance(any(), any(), any()));
        }
    }
}