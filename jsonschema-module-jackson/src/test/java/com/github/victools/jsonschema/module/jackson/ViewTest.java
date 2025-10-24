package com.github.victools.jsonschema.module.jackson;

import com.fasterxml.jackson.annotation.JsonView;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.github.victools.jsonschema.generator.*;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Stream;

public class ViewTest {

    static Stream<Arguments> parametersForTestJsonView() {
        return Stream.of(
                Arguments.of(null, "[includedField, subViewField, superViewField]"),
                Arguments.of(SubView.class, "[includedField, subViewField, superViewField]"),
                Arguments.of(SuperView.class, "[includedField, superViewField]")
        );
    }

    @ParameterizedTest
    @MethodSource("parametersForTestJsonView")
    public void testJsonView(Class<?> viewClass, String expectedIncludedPropertyNames) throws JsonProcessingException {
        JacksonModule module = new JacksonModule();
        if (viewClass != null) {
            module = module.forView(viewClass);
        }
        SchemaGeneratorConfig config = new SchemaGeneratorConfigBuilder(SchemaVersion.DRAFT_2020_12, OptionPreset.PLAIN_JSON)
                .with(Option.FORBIDDEN_ADDITIONAL_PROPERTIES_BY_DEFAULT)
                .with(module)
                .build();
        SchemaGenerator generator = new SchemaGenerator(config);
        JsonNode result = generator.generateSchema(Type.class);

        JsonNode propertiesNode = result.get(config.getKeyword(SchemaKeyword.TAG_PROPERTIES));
        Set<String> propertyNames = new TreeSet<>();
        propertiesNode.fieldNames().forEachRemaining(propertyNames::add);
        Assertions.assertEquals(expectedIncludedPropertyNames, propertyNames.toString());
    }

    static Stream<Arguments> parametersForTestJsonViewDefaultViewExclusion() {
        return Stream.of(
                Arguments.of(null, "[includedField, subViewField, superViewField]"),
                Arguments.of(SubView.class, "[subViewField, superViewField]"),
                Arguments.of(SuperView.class, "[superViewField]")
        );
    }

    @ParameterizedTest
    @MethodSource("parametersForTestJsonViewDefaultViewExclusion")
    public void testJsonViewDefaultViewExclusion(Class<?> viewClass, String expectedIncludedPropertyNames) throws JsonProcessingException {
        JacksonModule module = new JacksonModule(JacksonOption.DEFAULT_VIEW_EXCLUSION);
        if (viewClass != null) {
            module = module.forView(viewClass);
        }
        SchemaGeneratorConfig config = new SchemaGeneratorConfigBuilder(SchemaVersion.DRAFT_2020_12, OptionPreset.PLAIN_JSON)
                .with(Option.FORBIDDEN_ADDITIONAL_PROPERTIES_BY_DEFAULT)
                .with(module)
                .build();
        SchemaGenerator generator = new SchemaGenerator(config);
        JsonNode result = generator.generateSchema(Type.class);

        JsonNode propertiesNode = result.get(config.getKeyword(SchemaKeyword.TAG_PROPERTIES));
        Set<String> propertyNames = new TreeSet<>();
        propertiesNode.fieldNames().forEachRemaining(propertyNames::add);
        Assertions.assertEquals(expectedIncludedPropertyNames, propertyNames.toString());
    }

    private static class Type {
        public String includedField;
        @JsonView(SubView.class)
        public String subViewField;
        @JsonView(SuperView.class)
        public String superViewField;
    }

    private static class SubView extends SuperView {
    }

    private static class SuperView {
    }

}
