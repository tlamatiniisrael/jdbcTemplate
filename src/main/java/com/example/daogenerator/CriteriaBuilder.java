package com.example.daogenerator;

import com.example.daogenerator.model.EntityField;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class CriteriaBuilder {
    private final String tableName;
    private final List<EntityField> fields;
    private final String allColumns;

    public CriteriaBuilder(String tableName, List<EntityField> fields, String allColumns) {
        this.tableName = tableName;
        this.fields = fields;
        this.allColumns = allColumns;
    }

    public String generateCriteriaClass() {
        StringBuilder sb = new StringBuilder();

        sb.append("    public static class Criteria {\n");
        sb.append("        private final Map<String, Object> params = new HashMap<>();\n");
        sb.append("        private final List<String> conditions = new ArrayList<>();\n");
        sb.append("        private String orderBy;\n");
        sb.append("        private boolean ascending = true;\n");
        sb.append("        private Integer limit;\n");
        sb.append("        private Integer offset;\n\n");

        // Métodos for each field
        for (EntityField field : fields) {
            if (!field.isId()) { // Typically don't search by ID in criteria
                sb.append("        public Criteria ").append(field.getCriteriaMethodName())
                        .append("(").append(field.getJavaType()).append(" ").append(field.getName()).append(") {\n")
                        .append("            Optional.ofNullable(").append(field.getName()).append(").ifPresent(value -> {\n")
                        .append("                params.put(\"").append(field.getName()).append("\", value);\n")
                        .append("                conditions.add(\"").append(field.getCriteriaCondition()).append("\");\n")
                        .append("            });\n")
                        .append("            return this;\n")
                        .append("        }\n\n");

                // Para campos String, agregar método LIKE
                if ("String".equals(field.getJavaType())) {
                    sb.append("        public Criteria ").append(field.getCriteriaMethodName())
                            .append("Like(String ").append(field.getName()).append(") {\n")
                            .append("            Optional.ofNullable(").append(field.getName()).append(").ifPresent(value -> {\n")
                            .append("                params.put(\"").append(field.getName()).append("\", \"%\" + value + \"%\");\n")
                            .append("                conditions.add(\"").append(field.getCriteriaLikeCondition()).append("\");\n")
                            .append("            });\n")
                            .append("            return this;\n")
                            .append("        }\n\n");
                }

                // Para campos numéricos, agregar métodos greater/less
                if (isNumericType(field.getJavaType())) {
                    sb.append("        public Criteria ").append(field.getCriteriaMethodName())
                            .append("Greater(").append(field.getJavaType()).append(" ").append(field.getName()).append(") {\n")
                            .append("            Optional.ofNullable(").append(field.getName()).append(").ifPresent(value -> {\n")
                            .append("                params.put(\"").append(field.getName()).append("\", value);\n")
                            .append("                conditions.add(\"").append(field.getCriteriaGreaterCondition()).append("\");\n")
                            .append("            });\n")
                            .append("            return this;\n")
                            .append("        }\n\n");

                    sb.append("        public Criteria ").append(field.getCriteriaMethodName())
                            .append("Less(").append(field.getJavaType()).append(" ").append(field.getName()).append(") {\n")
                            .append("            Optional.ofNullable(").append(field.getName()).append(").ifPresent(value -> {\n")
                            .append("                params.put(\"").append(field.getName()).append("\", value);\n")
                            .append("                conditions.add(\"").append(field.getCriteriaLessCondition()).append("\");\n")
                            .append("            });\n")
                            .append("            return this;\n")
                            .append("        }\n\n");
                }
            }
        }

        // Métodos de ordenación y paginación
        sb.append("        public Criteria orderBy(String field, boolean ascending) {\n")
                .append("            this.orderBy = field;\n")
                .append("            this.ascending = ascending;\n")
                .append("            return this;\n")
                .append("        }\n\n");

        sb.append("        public Criteria limit(int limit) {\n")
                .append("            this.limit = limit;\n")
                .append("            return this;\n")
                .append("        }\n\n");

        sb.append("        public Criteria offset(int offset) {\n")
                .append("            this.offset = offset;\n")
                .append("            return this;\n")
                .append("        }\n\n");

        sb.append("        public Map<String, Object> getParams() {\n")
                .append("            return Collections.unmodifiableMap(params);\n")
                .append("        }\n\n");

        sb.append("        public String buildQuery() {\n")
                .append("            StringBuilder sql = new StringBuilder(\"SELECT ").append(allColumns).append(" FROM ").append(tableName).append("\");\n")
                .append("            \n")
                .append("            if (!conditions.isEmpty()) {\n")
                .append("                sql.append(\" WHERE \");\n")
                .append("                sql.append(String.join(\" AND \", conditions));\n")
                .append("            }\n")
                .append("            \n")
                .append("            if (orderBy != null) {\n")
                .append("                sql.append(\" ORDER BY \").append(orderBy);\n")
                .append("                sql.append(ascending ? \" ASC\" : \" DESC\");\n")
                .append("            }\n")
                .append("            \n")
                .append("            if (limit != null) {\n")
                .append("                sql.append(\" LIMIT :limit\");\n")
                .append("                params.put(\"limit\", limit);\n")
                .append("            }\n")
                .append("            \n")
                .append("            if (offset != null) {\n")
                .append("                sql.append(\" OFFSET :offset\");\n")
                .append("                params.put(\"offset\", offset);\n")
                .append("            }\n")
                .append("            \n")
                .append("            return sql.toString();\n")
                .append("        }\n");

        sb.append("    }\n");

        return sb.toString();
    }

    private boolean isNumericType(String javaType) {
        return javaType.equals("Integer") || javaType.equals("Long") ||
                javaType.equals("Double") || javaType.equals("Float") ||
                javaType.equals("BigDecimal");
    }
}