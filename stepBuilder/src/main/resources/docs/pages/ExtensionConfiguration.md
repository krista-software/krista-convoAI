# Extension Configuration

## Overview

The Studio AI Extension requires configuration of two LLM (Large Language Model) dependencies to function properly. This guide walks you through the complete setup process, from adding the extension to your workspace to testing the connection.

## Configuration Parameters

The Studio AI Extension has the following configuration parameters:

| Parameter | Type | Required | Description | Example |
|-----------|------|----------|-------------|---------|
| **Use Test Data** | Checkbox | No | When enabled, the extension uses test data instead of actual LLM responses | Unchecked (default) |
| **Text-Centric LLM** | Dependency | Yes | A language model focused on text generation and processing | Claude, GPT-4, etc. |
| **Multi-Media LLM** | Dependency | Yes | A model specialized in image generation with support for other media types | DALL-E, Stable Diffusion, etc. |

## Step-by-Step Setup

### 1. Add Extension to Workspace

1. Navigate to the Krista catalog
2. Locate the **Studio AI Extension** in the **AI** ecosystem under the **AI for Studio** domain
3. Click **Add to Workspace**

### 2. Access Setup Page

1. Once added, navigate to the extension's **Setup** tab
2. The Setup UI panel displays three main sections:
   - **Attributes**: General configuration options
   - **Dependencies**: LLM configuration
   - **Security**: Access point selection

![Setup Page](../_media/ExtensionConfiguration_SetupPage.png)

### 3. Configure Attributes

Under the **Attributes** section:

- **Use Test Data**: 
  - Check this box if you want to use test data instead of actual LLM responses
  - Useful for testing and development without consuming LLM API credits
  - Leave unchecked for production use

### 4. Configure LLM Dependencies

The Studio AI Extension requires two LLM dependencies:

#### Text-Centric LLM (Required)

This is a language model primarily designed for text generation and processing. It is used for:
- Generating conversation step JSON
- Creating titles and descriptions
- Generating test data
- Solving problems with text-based outputs

**To configure:**

1. Navigate to **Catalog** → **Krista** → **LLMs** → **Extensions**

![LLMs Catalog](../_media/ExtensionConfiguration_LLMsCatalog.png)

2. Select a text-centric LLM extension (e.g., Claude, GPT-4, Gemini)
3. Add the LLM extension to your workspace
4. Configure the LLM extension according to its documentation
5. Test the LLM connection to ensure it's working

#### Multi-Media LLM (Required for Image Generation)

This is a model specialized in image generation. It is used for:
- Generating agent icons
- Generating conversation icons
- Creating custom images

**To configure:**

1. Navigate to **Catalog** → **Krista** → **LLMs** → **Extensions**
2. Select a multi-media LLM extension that supports image generation (e.g., DALL-E, Stable Diffusion)
3. Add the LLM extension to your workspace
4. Configure the LLM extension according to its documentation
5. Test the LLM connection to ensure it's working

**Important**: The Multi-Media LLM must support the "Generate Image" catalog request. If the selected LLM does not support image generation, image-related features will not work.

### 5. Select Dependencies in Studio AI Setup

1. Return to the Studio AI Extension setup page
2. Under the **Dependencies** section:
   - **Text-Centric LLM**: Select your configured text-centric LLM from the dropdown
   - **Multi-Media LLM**: Select your configured multi-media LLM from the dropdown (must support image generation)

![Selected LLM](../_media/ExtensionConfiguration_SelectedLLM.png)

### 6. Configure Security

Under the **Security** section:
- Select an access point from the dropdown list if any are available for serving this extension
- Access points control how the extension is accessed within your Krista environment

### 7. Save Configuration

1. Click **Save Changes** to apply the configuration
2. The extension will validate the configuration and save your settings

### 8. Test Connection

1. Navigate to the **Diagnostics** tab
2. Click **Test Connection**
3. The extension will verify:
   - Text-Centric LLM is configured and accessible
   - Multi-Media LLM is configured and accessible
   - Multi-Media LLM supports image generation requests

**Expected Results**:
- ✅ **Success**: "Connection successful" message indicates all dependencies are properly configured
- ❌ **Failure**: Error messages will indicate which dependency is misconfigured

## Dependency Validation

The Studio AI Extension performs the following validations during test connection:

### Text-Centric LLM Validation
- Checks if Text-Centric LLM dependency is bound
- Tests connection to the LLM
- Validates that the LLM is responding correctly

**Error Messages**:
- "Text-Centric LLM is not configured. Please add a Text-Centric LLM dependency in the extension setup page" - Dependency not configured
- "[LLM Name] connection test failed: [error details]. Check the Diagnostics tab for details" - LLM connection failed

### Multi-Media LLM Validation
- Checks if Multi-Media LLM dependency is bound
- Validates that the LLM supports "Generate Image" catalog request
- Tests connection to the LLM

**Error Messages**:
- "Multi-Media LLM is not configured. Please add a Multi-Media LLM dependency in the extension setup page" - Dependency not configured
- "The selected Multi-Media LLM does not support image generation. Please select a different LLM that includes image generation capabilities (such as DALL-E or Stable Diffusion)" - Selected LLM doesn't support required functionality
- "[LLM Name] connection test failed: [error details]. Check the Diagnostics tab for details" - LLM connection failed

## Security Considerations

### API Key Protection
- LLM API keys are stored securely by the individual LLM extensions
- Studio AI Extension does not directly handle API keys
- Ensure LLM extensions are properly configured with valid credentials

### Access Control
- Use access points to control who can use the Studio AI Extension
- Limit access to authorized users only
- Monitor usage to prevent unauthorized access

### Data Privacy
- All prompts and generated content are processed by the configured LLMs
- Ensure your LLM providers comply with your organization's data privacy policies
- Avoid sending sensitive or confidential information through the extension

## Troubleshooting

### Issue: "Text-Centric LLM is not configured" Error

**Cause**: Text-Centric LLM dependency is not configured

**Resolution**:
1. Verify that a text-centric LLM extension is added to your workspace
2. Ensure the LLM extension is properly configured
3. Select the LLM in the Studio AI Extension dependencies section
4. Save changes and test connection again

### Issue: "Multi-Media LLM does not support image generation" Error

**Cause**: Selected Multi-Media LLM does not have "Generate Image" catalog request

**Resolution**:
1. Verify that the selected LLM supports image generation
2. Check the LLM extension documentation for supported features
3. Select a different LLM that supports image generation (e.g., DALL-E, Stable Diffusion)
4. Save changes and test connection again

### Issue: LLM Connection Test Fails

**Cause**: LLM extension is not properly configured or is unreachable

**Resolution**:
1. Navigate to the LLM extension's setup page
2. Verify all configuration parameters are correct
3. Test the LLM connection directly from its diagnostics tab
4. Check API keys, endpoints, and network connectivity
5. Review LLM extension logs for detailed error messages
6. Return to Studio AI Extension and test connection again

### Issue: "Use Test Data" Not Working

**Cause**: Test data mode may not be fully implemented for all requests

**Resolution**:
1. Uncheck "Use Test Data" to use actual LLM responses
2. Ensure LLM dependencies are properly configured
3. Contact support if test data mode is required for your use case

## Best Practices

### 1. Choose Appropriate LLMs
- Select text-centric LLMs with strong reasoning and code generation capabilities
- Choose multi-media LLMs with high-quality image generation
- Consider cost, latency, and quality trade-offs

### 2. Test Before Production
- Always test the connection after configuration changes
- Verify generated outputs meet your quality standards
- Test with sample data before using in production workflows

### 3. Monitor Usage
- Track LLM API usage and costs
- Set up alerts for unusual usage patterns
- Review generated content quality regularly

### 4. Keep Extensions Updated
- Update LLM extensions when new versions are available
- Review release notes for new features and improvements
- Test updates in a non-production environment first

### 5. Document Your Configuration
- Keep records of which LLMs are configured
- Document any custom settings or configurations
- Maintain a list of access points and their purposes

## Next Steps

After configuring the Studio AI Extension:

1. Explore the [catalog requests](../README.md#documentation-structure) to understand available features
2. Start with simple requests like [Generate Step Title](pages/GenerateStepTitle.md)
3. Progress to more complex operations like [Generate Step JSON](pages/GenerateStepJSON.md)
4. Review [best practices](../README.md#best-practices) for optimal usage

## See Also

- [Extension Location and Details](pages/ExtensionLocationAndDetails.md) - Extension metadata and information
- [Generate Step JSON](pages/GenerateStepJSON.md) - Create conversation steps using AI
- [Generate Image](pages/GenerateImage.md) - Generate custom images
- [Release Notes](pages/ReleaseNotes.md) - Version history and updates

