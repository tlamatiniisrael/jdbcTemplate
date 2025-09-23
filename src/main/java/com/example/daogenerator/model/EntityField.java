package com.example.daogenerator.model;

import java.util.Objects;

public class EntityField {
    private String name;
    private String type;
    private String columnName;
    private boolean isId;

    public EntityField() {}

    public EntityField(String name, String type, String columnName, boolean isId) {
        this.name = name;
        this.type = type;
        this.columnName = columnName;
        this.isId = isId;
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getColumnName() { return columnName; }
    public void setColumnName(String columnName) { this.columnName = columnName; }

    public boolean isId() { return isId; }
    public void setId(boolean id) { isId = id; }

    public String getGetterName() {
        return "get" + name.substring(0, 1).toUpperCase() + name.substring(1);
    }

    public String getSetterName() {
        return "set" + name.substring(0, 1).toUpperCase() + name.substring(1);
    }

    public String getJavaType() {
        switch (type.toLowerCase()) {
            case "int": return "Integer";
            case "long": return "Long";
            case "double": return "Double";
            case "float": return "Float";
            case "boolean": return "Boolean";
            default: return type;
        }
    }

    public String getJdbcType() {
        switch (getJavaType().toLowerCase()) {
            case "integer": return "Types.INTEGER";
            case "long": return "Types.BIGINT";
            case "double": return "Types.DOUBLE";
            case "float": return "Types.FLOAT";
            case "boolean": return "Types.BOOLEAN";
            case "string": return "Types.VARCHAR";
            case "date": return "Types.DATE";
            case "timestamp": return "Types.TIMESTAMP";
            case "bigdecimal": return "Types.DECIMAL";
            default: return "Types.OTHER";
        }
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        EntityField that = (EntityField) o;
        return Objects.equals(name, that.name);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name);
    }

    @Override
    public String toString() {
        return "EntityField{name='" + name + "', type='" + type + "', isId=" + isId + "}";
    }

    // Agregar estos métodos a la clase EntityField
    public String getCriteriaMethodName() {
        return "with" + name.substring(0, 1).toUpperCase() + name.substring(1);
    }

    public String getCriteriaCondition() {
        return columnName + " = :" + name;
    }

    public String getCriteriaLikeCondition() {
        return columnName + " LIKE :" + name;
    }

    public String getCriteriaGreaterCondition() {
        return columnName + " > :" + name;
    }

    public String getCriteriaLessCondition() {
        return columnName + " < :" + name;
    }

    // Agregar este método
    public String getColumnConstant() {
        return "COL_" + columnName.toUpperCase();
    }
}