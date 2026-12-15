package line.bot.generator.pebble;

import java.io.IOException;
import java.io.StringWriter;
import java.util.Arrays;
import java.util.Map;

import org.openapitools.codegen.CodegenDiscriminator;
import org.openapitools.codegen.CodegenModel;
import org.openapitools.codegen.CodegenOperation;
import org.openapitools.codegen.CodegenParameter;
import org.openapitools.codegen.CodegenProperty;
import org.openapitools.codegen.api.AbstractTemplatingEngineAdapter;
import org.openapitools.codegen.api.TemplatingExecutor;

import io.pebbletemplates.pebble.PebbleEngine;
import io.pebbletemplates.pebble.attributes.methodaccess.AllowlistMethodAccessValidator;
import io.pebbletemplates.pebble.loader.ClasspathLoader;
import io.pebbletemplates.pebble.loader.DelegatingLoader;
import io.swagger.v3.oas.models.ExternalDocumentation;

public class PebbleTemplateAdapter extends AbstractTemplatingEngineAdapter {
    private static final String[] EXTENSIONS = new String[]{"pebble"};
    private final PebbleEngine engine = new PebbleEngine.Builder()
        .cacheActive(false)
        .newLineTrimming(false)
        .loader(new DelegatingLoader(Arrays.asList(
            new ClasspathLoader()
        )))
        .autoEscaping(false)
        // Pebble 4.2 requires explicit access to the model getters used by our templates.
        // https://github.com/line/line-bot-sdk-go/pull/746
        .methodAccessValidator(AllowlistMethodAccessValidator.builder()
            .allowDefaults()
            .allowTypes(ExternalDocumentation.class, CodegenModel.class, CodegenProperty.class,
                CodegenOperation.class, CodegenParameter.class, CodegenDiscriminator.class,
                CodegenDiscriminator.MappedModel.class)
            .build())
        .extension(new MyPebbleExtension())
        .build();

    public PebbleTemplateAdapter() {
        super();
    }

    @Override
    public String getIdentifier() {
        return "pebble";
    }

    @Override
    public String[] getFileExtensions() {
        return EXTENSIONS;
    }

    @Override
    public String compileTemplate(
            TemplatingExecutor generator,
            Map<String, Object> bundle,
            String templateFile) throws IOException {
        String modifiedTemplate = this.getModifiedFileLocation(templateFile)[0];

        StringWriter writer = new StringWriter();
        engine.getTemplate(modifiedTemplate).evaluate(writer, bundle);
        return writer.toString();
    }
}
