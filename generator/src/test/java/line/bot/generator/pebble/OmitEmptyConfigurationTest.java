package line.bot.generator.pebble;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.openapitools.codegen.CodegenModel;
import org.openapitools.codegen.model.ModelMap;
import org.openapitools.codegen.model.ModelsMap;

import io.swagger.v3.oas.models.media.IntegerSchema;
import io.swagger.v3.oas.models.media.ObjectSchema;
import io.swagger.v3.oas.models.media.Schema;
import line.bot.generator.LineBotSdkGoGeneratorGenerator;

class OmitEmptyConfigurationTest {
    @Test
    void omitsConfiguredOptionalCouponDeadlines() {
        assertTrue(omits("CouponCreateRequest", "endTimestamp", integer("int64"), false));
        assertTrue(omits("CouponCreateRequest", "acquireEndTimestamp", integer("int64"), false));
    }

    @Test
    void preservesRequiredFieldsEvenWhenConfigured() {
        assertFalse(omits("CouponCreateRequest", "endTimestamp", integer("int64"), true));
        assertFalse(omits("CouponCreateRequest", "acquireEndTimestamp", integer("int64"), true));
    }

    @Test
    void doesNotApplyThePolicyToOtherFieldsOrModels() {
        assertFalse(omits("CouponCreateRequest", "startTimestamp", integer("int64"), false));
        assertFalse(omits("CouponResponse", "endTimestamp", integer("int64"), false));
        assertFalse(omits("CouponResponse", "acquireEndTimestamp", integer("int64").nullable(true), false));
        assertFalse(omits("OtherRequest", "endTimestamp", integer("int64"), false));
        assertFalse(omits("FlexFiller", "flex", integer("int32"), false));
    }

    @Test
    void retainsTheExistingUnconfiguredNumericRules() {
        assertTrue(omits("Limit", "max", integer("int32").minimum(BigDecimal.ONE), false));
        assertFalse(omits("RichMenuBounds", "x", integer("int64").minimum(BigDecimal.ZERO), false));
        assertFalse(omits("RichMenuSize", "width", integer("int64").minimum(BigDecimal.ONE), false));
    }

    private Schema<?> integer(String format) {
        return new IntegerSchema().format(format);
    }

    private boolean omits(String modelName, String fieldName, Schema<?> field, boolean required) {
        LineBotSdkGoGeneratorGenerator generator = new LineBotSdkGoGeneratorGenerator();
        ObjectSchema schema = new ObjectSchema();
        schema.addProperty(fieldName, field);
        if (required) {
            schema.setRequired(Collections.singletonList(fieldName));
        }
        CodegenModel model = generator.fromModel(modelName, schema);
        ModelMap modelMap = new ModelMap();
        modelMap.setModel(model);
        ModelsMap models = new ModelsMap();
        models.setModels(Collections.singletonList(modelMap));
        Map<String, ModelsMap> allModels = new HashMap<>();
        allModels.put(modelName, models);
        CodegenModel processed = generator.postProcessAllModels(allModels)
                .get(modelName).getModels().get(0).getModel();
        Map<String, Object> args = Collections.singletonMap("var", processed.allVars.get(0));
        return (Boolean) new IsOmitEmptyFunction().execute(args, null, null, 0);
    }
}
