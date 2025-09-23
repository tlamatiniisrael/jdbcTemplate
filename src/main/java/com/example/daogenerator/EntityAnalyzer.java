package com.example.daogenerator;

import com.example.daogenerator.model.EntityField;
import com.github.javaparser.JavaParser;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.body.ClassOrInterfaceDeclaration;
import com.github.javaparser.ast.body.FieldDeclaration;
import com.github.javaparser.ast.body.VariableDeclarator;
import com.github.javaparser.ast.visitor.VoidVisitorAdapter;

import java.io.File;
import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.List;

public class EntityAnalyzer {

    public static EntityAnalysisResult analyzeEntity(File entityFile) throws FileNotFoundException {
        JavaParser parser = new JavaParser();
        CompilationUnit cu = parser.parse(entityFile).getResult().orElseThrow();

        EntityAnalysisResult result = new EntityAnalysisResult();
        List<EntityField> fields = new ArrayList<>();

        cu.accept(new VoidVisitorAdapter<Void>() {
            @Override
            public void visit(ClassOrInterfaceDeclaration n, Void arg) {
                result.setClassName(n.getNameAsString());
                result.setPackageName(cu.getPackageDeclaration()
                        .map(pd -> pd.getNameAsString())
                        .orElse(""));
                super.visit(n, arg);
            }

            @Override
            public void visit(FieldDeclaration n, Void arg) {
                for (VariableDeclarator var : n.getVariables()) {
                    EntityField field = new EntityField();
                    field.setName(var.getNameAsString());
                    field.setType(var.getTypeAsString());
                    field.setColumnName(camelToSnake(var.getNameAsString()));

                    // Detectar si es ID (por nombre o anotaciones)
                    boolean isId = var.getNameAsString().toLowerCase().equals("id") ||
                            var.getNameAsString().toLowerCase().endsWith("id");
                    field.setId(isId);

                    fields.add(field);
                }
                super.visit(n, arg);
            }
        }, null);

        result.setFields(fields);
        return result;
    }

    private static String camelToSnake(String camelCase) {
        return camelCase.replaceAll("([a-z])([A-Z])", "$1_$2").toLowerCase();
    }

    public static class EntityAnalysisResult {
        private String packageName;
        private String className;
        private List<EntityField> fields;

        public EntityAnalysisResult() {
            fields = new ArrayList<>();
        }

        public String getPackageName() { return packageName; }
        public void setPackageName(String packageName) { this.packageName = packageName; }

        public String getClassName() { return className; }
        public void setClassName(String className) { this.className = className; }

        public List<EntityField> getFields() { return fields; }
        public void setFields(List<EntityField> fields) { this.fields = fields; }

        public EntityField getIdField() {
            return fields.stream()
                    .filter(EntityField::isId)
                    .findFirst()
                    .orElseThrow(() ->  new RuntimeException("No ID field found in entity"));
        }

        public String getDaoPackageName() {
            return packageName + ".dao";
        }

        public String getDaoClassName() {
            return className + "Dao";
        }

        public String getTableName() {
            return camelToSnake(className);
        }
    }
}