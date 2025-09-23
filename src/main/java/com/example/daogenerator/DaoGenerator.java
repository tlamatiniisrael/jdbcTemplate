package com.example.daogenerator;

import com.example.daogenerator.model.EntityField;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.List;
import java.util.Scanner;

public class DaoGenerator {

    private final TemplateEngine templateEngine;

    public DaoGenerator() {
        this.templateEngine = new TemplateEngine();
    }

    public void generateFromExistingEntity(String entityFilePath) throws Exception {
        File entityFile = new File(entityFilePath);
        if (!entityFile.exists()) {
            throw new IOException("Entity file not found: " + entityFilePath);
        }

        EntityAnalyzer.EntityAnalysisResult analysis = EntityAnalyzer.analyzeEntity(entityFile);
        generateDaoFiles(analysis);
    }

    public void generateFromScratch() throws IOException {
        Scanner scanner = new Scanner(System.in);

        System.out.println("=== DAO Generator ===");
        System.out.print("Package name: ");
        String packageName = scanner.nextLine();

        System.out.print("Class name: ");
        String className = scanner.nextLine();

        System.out.print("Table name (optional, press Enter for auto): ");
        String tableName = scanner.nextLine();
        if (tableName.isEmpty()) {
            tableName = camelToSnake(className);
        }

        List<EntityField> fields = readFieldsFromUser(scanner);

        EntityAnalyzer.EntityAnalysisResult analysis = new EntityAnalyzer.EntityAnalysisResult();
        analysis.setPackageName(packageName);
        analysis.setClassName(className);
        analysis.setFields(fields);

        // Generar entity class primero
        generateModelClass(analysis);

        // Generar DAO
        generateDaoFiles(analysis);

        System.out.println("Generation completed!");
    }

    private List<EntityField> readFieldsFromUser(Scanner scanner) {
        // Implementación simplificada para ejemplo
        return Arrays.asList(
                new EntityField("id", "Long", "id", true),
                new EntityField("name", "String", "name", false),
                new EntityField("email", "String", "email", false)
        );
    }

    private void generateModelClass(EntityAnalyzer.EntityAnalysisResult analysis) throws IOException {
        String modelContent = templateEngine.generateModelClass(
                analysis.getClassName(),
                analysis.getFields()
        );

        Path modelPath = Paths.get("generated/src/main/java",
                analysis.getPackageName().replace('.', '/'),
                "model",
                analysis.getClassName() + ".java"
        );

        Files.createDirectories(modelPath.getParent());
        try (FileWriter writer = new FileWriter(modelPath.toFile())) {
            writer.write(modelContent);
        }

        System.out.println("Generated model: " + modelPath);
    }

    private void generateDaoFiles(EntityAnalyzer.EntityAnalysisResult analysis) throws IOException {
        String daoContent = templateEngine.generateDaoClass(analysis);

        Path daoPath = Paths.get("generated/src/main/java",
                analysis.getDaoPackageName().replace('.', '/'),
                analysis.getDaoClassName() + ".java"
        );

        Files.createDirectories(daoPath.getParent());
        try (FileWriter writer = new FileWriter(daoPath.toFile())) {
            writer.write(daoContent);
        }

        System.out.println("Generated DAO: " + daoPath);
    }

    private static String camelToSnake(String str) {
        return str.replaceAll("([a-z])([A-Z])", "$1_$2").toLowerCase();
    }

    public static void main(String[] args) {
        DaoGenerator generator = new DaoGenerator();

        try {
            if (args.length > 0) {
                // Generar desde archivo existente
                generator.generateFromExistingEntity(args[0]);
            } else {
                // Modo interactivo
                generator.generateFromScratch();
            }
        } catch (Exception e) {
            System.err.println("Error generating DAO: " + e.getMessage());
            e.printStackTrace();
        }
    }
}