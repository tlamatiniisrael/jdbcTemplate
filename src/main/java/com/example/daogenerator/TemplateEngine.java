package com.example.daogenerator;

import com.example.daogenerator.model.EntityField;
import org.apache.velocity.Template;
import org.apache.velocity.VelocityContext;
import org.apache.velocity.app.VelocityEngine;
import org.apache.velocity.runtime.RuntimeConstants;
import org.apache.velocity.runtime.resource.loader.ClasspathResourceLoader;

import java.io.StringWriter;
import java.io.Writer;
import java.util.List;
import java.util.Properties;
import java.util.stream.Collectors;

public class TemplateEngine {

    private final VelocityEngine velocityEngine;

    public TemplateEngine() {
        Properties props = new Properties();
        props.setProperty(RuntimeConstants.RESOURCE_LOADERS, "class");
        props.setProperty("resource.loader.class.class", ClasspathResourceLoader.class.getName());

        velocityEngine = new VelocityEngine(props);
        velocityEngine.init();
    }

    public String generateDaoClass(EntityAnalyzer.EntityAnalysisResult analysis) {
        VelocityContext context = new VelocityContext();
        context.put("analysis", analysis);
        context.put("fields", analysis.getFields());
        context.put("idField", analysis.getIdField());

        Template template = velocityEngine.getTemplate("templates/dao-template.java");
        StringWriter writer = new StringWriter();
        template.merge(context, writer);

        return writer.toString();
    }

    public String generateModelClass(String className, List<EntityField> fields) {
        VelocityContext context = new VelocityContext();
        context.put("className", className);
        context.put("fields", fields);

        Template template = velocityEngine.getTemplate("templates/model-template.java");
        StringWriter writer = new StringWriter();
        template.merge(context, writer);

        return writer.toString();
    }

    public String generateCriteriaClass(EntityAnalyzer.EntityAnalysisResult analysis) {
        CriteriaBuilder criteriaBuilder = new CriteriaBuilder(
                analysis.getTableName(),
                analysis.getFields(),
                generateAllColumns(analysis.getFields())
        );
        return criteriaBuilder.generateCriteriaClass();
    }

    private String generateAllColumns(List<EntityField> fields) {
        return fields.stream()
                .map(field -> "COL_" + field.getColumnName().toUpperCase())
                .collect(Collectors.joining(" + \", \" + "));
    }
}