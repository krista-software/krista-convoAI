# Extension Location and Details

## Overview

The Krista Studio AI Extension is located in the **AI** ecosystem under the **AI for Studio** domain. This page provides information about the extension's location, metadata, and key details displayed in the Krista interface.

## Extension Location

### Ecosystem and Domain

- **Ecosystem**: AI (Krista)
- **Ecosystem ID**: `catEntryEcosystem_2141418b-7dd8-4c04-865e-8763ba9aadcf`
- **Domain**: AI for Studio
- **Domain ID**: `catEntryDomain_c3583afc-795e-47c2-9e3e-c5588668b2bc`

### Catalog Path

To locate the Studio AI Extension in the Krista catalog:

1. Navigate to **Catalog**
2. Select **AI** ecosystem
3. Select **AI for Studio** domain
4. Find **Studio AI** extension

## Extension Details

The Details UI panel in the Extension interface displays comprehensive information about the extension:

![Extension Details](../_media/ExtensionLocationAndDetails_DetailsPage.png)

### Displayed Information

| Detail | Description | Example |
|--------|-------------|---------|
| **Extension Name** | The display name of the extension | Studio AI |
| **Version** | Current version of the extension | 2.5.2 |
| **Primary Domain** | The main functional domain | AI for Studio |
| **Invoker ID** | Unique identifier for this extension instance | Generated UUID |
| **Extension Base URL** | The base URL for accessing extension resources | Auto-generated |
| **Java Version** | Required Java runtime version | Java 21 |
| **Execution Mode** | Supported execution modes | LIVE |

### Extension Metadata

#### Version Information
- **Current Version**: 2.5.2
- **Java Version**: Java 21
- **Execution Mode**: LIVE (real-time execution)

#### Domain Information
- **Primary Domain**: AI for Studio
- **Domain Purpose**: Provides AI-powered tools for building and enhancing Krista Studio conversations
- **Ecosystem**: Part of the Krista AI ecosystem

#### Dependencies
The extension requires two dependencies from the **LLMs** domain:

1. **Text-Centric LLM**
   - **Domain**: LLMs (Krista ecosystem)
   - **Purpose**: Text generation and processing
   - **Description**: A language model focused on generating and processing text, with optional support for multi-modal tasks

2. **Multi-Media LLM**
   - **Domain**: LLMs (Krista ecosystem)
   - **Purpose**: Image generation
   - **Description**: A mandatory model specialized in generating images, with potential support for other media types

## Static Resources

The extension provides static documentation resources accessible through the extension interface:

- **Documentation Path**: `static/docs`
- **Custom Tab**: "Documentation" tab in the extension interface
- **Content**: Complete extension documentation including this guide

## License Agreement

### End User License Agreement (EULA)

Before using the Studio AI Extension, you must read and agree to the **Krista End User License Agreement**.

**Location**: The EULA link is displayed at the bottom of the Details UI panel.

**Important**: 
- Review the EULA carefully before using the extension
- Acceptance of the EULA is required to use the extension
- The EULA governs your use of the Studio AI Extension and its features

## Extension Capabilities

### Supported Catalog Requests

The Studio AI Extension provides 12 catalog requests across four functional categories:

#### Step Generation (4 requests)
- Generate Step JSON
- Generate Step JSON Job
- Get Job Result
- Generate Step Title

#### Content Generation (3 requests)
- Generate Content for Agent
- Generate Content for Conversation
- Generate Image

#### Data Generation (3 requests)
- Generate Test Data
- Generate Test Samples For Fields
- Generate Status Messages

#### Problem Solving (1 request)
- Solve A Problem

### Request Types

The extension supports two types of catalog requests:

| Request Type | Count | Description |
|--------------|-------|-------------|
| **CHANGE_SYSTEM** | 9 | Requests that modify or create data |
| **QUERY_SYSTEM** | 3 | Requests that retrieve or query data |

## Technical Architecture

### Extension Structure

```
Studio AI Extension
├── Extension Class: StudioAIExtension
├── Catalog Area: StudioGenerativeAIArea
├── Dependencies:
│   ├── Text-Centric LLM (required)
│   └── Multi-Media LLM (required)
└── Static Resources:
    └── Documentation (docs/)
```

### Key Components

1. **StudioAIExtension**: Main extension class that manages dependencies and connection testing
2. **StudioGenerativeAIArea**: Catalog area containing all 12 catalog requests
3. **LLM Service**: Abstraction layer for interacting with LLM dependencies
4. **Async Job Service**: Manages asynchronous job execution and tracking

## Extension Identification

### Unique Identifiers

Each catalog request has a unique identifier:

| Catalog Request | ID |
|----------------|-----|
| Generate Step JSON | `localDomainRequest_1697b2fe-947a-4eb7-9e87-5bc24d482094` |
| Generate Step Title | `localDomainRequest_57494b3c-79ff-471e-9e79-92c9af0032f0` |
| Generate Content for Agent | `localDomainRequest_f18df778-6d7c-4460-af40-0be7ff9af514` |
| Generate Test Data | `localDomainRequest_2865352a-2cd3-4dff-bc8d-f319d2f3bd54` |
| Generate Status Messages | `localDomainRequest_e66cff12-6f25-4922-98a6-6b8a460d5ce0` |
| Generate Step JSON Job | `localDomainRequest_830c0255-06b7-4cc0-a549-765cbb46e291` |
| Get Job Result | `localDomainRequest_8ec7d165-2971-4ae8-96f9-bcb31a381da9` |
| Generate Content for Conversation | `localDomainRequest_b970f60c-69c8-4c20-8d7d-4c7cfe3e6504` |
| Generate Image | `localDomainRequest_38986b4e-90ca-4d47-960a-c717d338c45a` |
| Solve A Problem | `localDomainRequest_b7bcf6b1-318e-47ce-9536-8f55a868a4d7` |
| Generate Test Samples For Fields | `localDomainRequest_278c4c00-e68b-40e8-92af-64e4ff685500` |

**Note**: These IDs are internal identifiers and should not be used directly in your applications. Use the catalog request names instead.

## Extension URL Structure

### Base URL
The extension base URL is automatically generated when the extension is added to your workspace. It follows the pattern:

```
https://<krista-instance>/extensions/<invoker-id>/
```

### Static Resource URLs
Documentation and other static resources are accessible at:

```
https://<krista-instance>/extensions/<invoker-id>/static/docs/
```

## Version History

### Current Version: 2.5.2

For detailed version history and release notes, see the [Release Notes](pages/ReleaseNotes.md) page.

## See Also

- [Extension Configuration](pages/ExtensionConfiguration.md) - Complete setup and configuration guide
- [Generate Step JSON](pages/GenerateStepJSON.md) - Create conversation steps using AI
- [Release Notes](pages/ReleaseNotes.md) - Version history and updates
- [Home](../README.md) - Extension overview and documentation index

