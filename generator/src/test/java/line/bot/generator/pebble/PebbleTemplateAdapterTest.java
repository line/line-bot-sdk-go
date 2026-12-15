package line.bot.generator.pebble;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.util.Collections;

import org.junit.jupiter.api.Test;
import org.openapitools.codegen.CodegenDiscriminator;
import org.openapitools.codegen.CodegenModel;

import io.swagger.v3.oas.models.ExternalDocumentation;

class PebbleTemplateAdapterTest {
    @Test
    void rendersExternalDocumentationInModelTemplate() throws IOException {
        String documentationUrl = "https://developers.line.biz/en/reference/messaging-api/";
        CodegenModel model = new CodegenModel();
        model.classname = "ErrorResponse";
        model.externalDocumentation = new ExternalDocumentation().url(documentationUrl);

        String rendered = new PebbleTemplateAdapter().compileTemplate(
                null,
                Collections.singletonMap("model", model),
                "line-bot-sdk-go-generator/model/struct.pebble");

        assertTrue(rendered.contains("// " + documentationUrl));
        assertTrue(rendered.contains("type ErrorResponse struct"));
    }

    @Test
    void rendersDiscriminatorMappingsInInterfaceTemplate() throws IOException {
        CodegenDiscriminator discriminator = new CodegenDiscriminator();
        discriminator.setPropertyName("Type");
        discriminator.setPropertyBaseName("type");
        discriminator.setMappedModels(Collections.singleton(
                new CodegenDiscriminator.MappedModel("text", "TextMessage")));
        CodegenModel model = new CodegenModel();
        model.classname = "Message";
        model.discriminator = discriminator;

        String rendered = new PebbleTemplateAdapter().compileTemplate(
                null,
                Collections.singletonMap("model", model),
                "line-bot-sdk-go-generator/model/interface.pebble");

        assertTrue(rendered.contains("GetType() string"));
        assertTrue(rendered.contains("case *TextMessage:"));
        assertTrue(rendered.contains("case \"text\":"));
        assertTrue(rendered.contains("raw[\"type\"]"));
    }
}
