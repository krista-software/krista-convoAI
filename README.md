# Convoai Extension for Krista

**Version:** 2.5.3
## 1. Overview

### 1.1 Purpose

The **Studio AI Extension** is a comprehensive AI-powered extension for the Krista platform that provides 12 catalog requests for generating conversation steps, content, test data, and solving problems using Large Language Models (LLMs). It acts as an abstraction layer between Krista Studio and various LLM providers (OpenAI, Claude, Gemini, etc.).

### 1.2 Key Capabilities

- **Step Generation**: Generate conversation steps from natural language descriptions
- **Content Generation**: Create titles, descriptions, and icons for conversations and agents
- **Test Data Generation**: Generate realistic test data and field samples
- **Problem Solving**: Solve complex problems with multi-modal input support (text + images)
- **Asynchronous Processing**: Support for long-running step generation jobs
- **Multi-LLM Support**: Abstraction layer supporting multiple LLM providers

### 1.3 Technology Stack

| Component | Technology |
|-----------|------------|
| **Language** | Java 21 |
| **Framework** | Krista Extension SDK (KSDK) |
| **Dependency Injection** | HK2 (JSR-330) |
| **JSON Processing** | Gson, Jackson |
| **Concurrency** | Java ExecutorService (10 thread pool) |
| **Storage** | KeyValueStore (for async jobs) |
| **Logging** | SLF4J |

---



## License

This project is licensed under the **GNU General Public License v3.0**.

```
Convoai Extension for Krista
Copyright (C) 2025 Krista Software

This program is free software: you can redistribute it and/or modify
it under the terms of the GNU General Public License as published by
the Free Software Foundation, either version 3 of the License, or
(at your option) any later version.

This program is distributed in the hope that it will be useful,
but WITHOUT ANY WARRANTY; without even the implied warranty of
MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
GNU General Public License for more details.

You should have received a copy of the GNU General Public License
along with this program.  If not, see <https://www.gnu.org/licenses/>.
```

For the full license text, see the [LICENSE](LICENSE) file or visit https://www.gnu.org/licenses/gpl-3.0.html.
