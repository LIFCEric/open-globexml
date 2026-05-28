package fr.openglobexml.model.inspection;

import fr.openglobexml.model.AccountingInfo;
import fr.openglobexml.model.AdditionalDataPoint;
import fr.openglobexml.model.ConstituentEntity;
import fr.openglobexml.model.DocSpec;
import fr.openglobexml.model.EntityIdentification;
import fr.openglobexml.model.ExcludedEntity;
import fr.openglobexml.model.FilingEntity;
import fr.openglobexml.model.FilingInfo;
import fr.openglobexml.model.GeneralSection;
import fr.openglobexml.model.GlobeReturn;
import fr.openglobexml.model.JurisdictionSection;
import fr.openglobexml.model.MessageSpec;
import fr.openglobexml.model.Ownership;
import fr.openglobexml.model.ReportingPeriod;
import fr.openglobexml.model.Summary;
import fr.openglobexml.model.Tin;
import fr.openglobexml.model.UTPRAttribution;
import fr.openglobexml.model.Upe;
import fr.openglobexml.model.UtprAttributionLine;
import fr.openglobexml.model.annotation.XsdAttributeMapping;
import fr.openglobexml.model.annotation.XsdChoiceMapping;
import fr.openglobexml.model.annotation.XsdElementMapping;
import fr.openglobexml.model.annotation.XsdTypeMapping;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Reflection helper used to inspect XSD mapping annotations on model classes.
 */
public final class ModelMappingInspector {

    private static final List<Class<?>> DEFAULT_MODEL_CLASSES = List.of(
            GlobeReturn.class,
            MessageSpec.class,
            FilingInfo.class,
            FilingEntity.class,
            AccountingInfo.class,
            ReportingPeriod.class,
            GeneralSection.class,
            Upe.class,
            EntityIdentification.class,
            Tin.class,
            ConstituentEntity.class,
            Ownership.class,
            ExcludedEntity.class,
            Summary.class,
            JurisdictionSection.class,
            UTPRAttribution.class,
            UtprAttributionLine.class,
            DocSpec.class,
            AdditionalDataPoint.class
    );

    private ModelMappingInspector() {
    }

    public static List<String> inspectDefaultMappings() {
        return inspectMappings(DEFAULT_MODEL_CLASSES);
    }

    public static List<String> inspectMappings(Class<?>... modelClasses) {
        return inspectMappings(Arrays.asList(modelClasses));
    }

    public static List<String> inspectMappings(List<Class<?>> modelClasses) {
        List<String> lines = new ArrayList<>();
        for (Class<?> modelClass : modelClasses) {
            appendClassMappings(lines, modelClass);
        }
        return lines;
    }

    private static void appendClassMappings(List<String> lines, Class<?> modelClass) {
        lines.add(modelClass.getName());

        XsdElementMapping elementMapping = modelClass.getAnnotation(XsdElementMapping.class);
        if (elementMapping != null) {
            lines.add("  type element: " + describeElement(elementMapping));
        }

        XsdTypeMapping typeMapping = modelClass.getAnnotation(XsdTypeMapping.class);
        if (typeMapping != null) {
            lines.add("  xsd type: " + typeMapping.typeName()
                    + optional(" schema=", typeMapping.schemaFile()));
        }

        XsdChoiceMapping choiceMapping = modelClass.getAnnotation(XsdChoiceMapping.class);
        if (choiceMapping != null) {
            lines.add("  choice: " + choiceMapping.description());
        }

        for (Field field : modelClass.getDeclaredFields()) {
            appendFieldMappings(lines, field);
        }
    }

    private static void appendFieldMappings(List<String> lines, Field field) {
        XsdElementMapping elementMapping = field.getAnnotation(XsdElementMapping.class);
        if (elementMapping != null) {
            lines.add("  field " + field.getName() + " element: " + describeElement(elementMapping));
        }

        XsdAttributeMapping attributeMapping = field.getAnnotation(XsdAttributeMapping.class);
        if (attributeMapping != null) {
            lines.add("  field " + field.getName() + " attribute: " + describeAttribute(attributeMapping));
        }

        XsdChoiceMapping choiceMapping = field.getAnnotation(XsdChoiceMapping.class);
        if (choiceMapping != null) {
            lines.add("  field " + field.getName() + " choice: " + choiceMapping.description());
        }
    }

    private static String describeElement(XsdElementMapping mapping) {
        return mapping.name()
                + optional(" namespace=", mapping.namespace())
                + optional(" path=", mapping.path())
                + flag(" required", mapping.required())
                + flag(" repeatable", mapping.repeatable());
    }

    private static String describeAttribute(XsdAttributeMapping mapping) {
        return mapping.name()
                + optional(" namespace=", mapping.namespace())
                + flag(" required", mapping.required());
    }

    private static String optional(String label, String value) {
        return value == null || value.isBlank() ? "" : label + value;
    }

    private static String flag(String label, boolean value) {
        return value ? label : "";
    }
}
