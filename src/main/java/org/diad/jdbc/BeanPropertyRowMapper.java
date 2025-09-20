package org.diad.jdbc;

import java.lang.reflect.Field;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

public class BeanPropertyRowMapper<T> implements RowMapper<T> {
    private final Class<T> mappedClass;
    private final Map<String, Field> fieldMap;

    public BeanPropertyRowMapper(Class<T> mappedClass) {
        this.mappedClass = mappedClass;
        this.fieldMap = new HashMap<>();
        initializeFieldMap();
    }

    private void initializeFieldMap() {
        Field[] fields = mappedClass.getDeclaredFields();
        for (Field field : fields) {
            field.setAccessible(true);
            fieldMap.put(field.getName().toLowerCase(), field);
        }
    }

    @Override
    public T mapRow(ResultSet rs, int rowNum) throws SQLException {
        try {
            T instance = mappedClass.getDeclaredConstructor().newInstance();
            ResultSetMetaData metaData = rs.getMetaData();
            int columnCount = metaData.getColumnCount();

            for (int i = 1; i <= columnCount; i++) {
                String columnName = metaData.getColumnName(i).toLowerCase();
                Field field = fieldMap.get(columnName);

                if (field != null) {
                    Object value = rs.getObject(i);
                    if (value != null) {
                        field.set(instance, convertValue(value, field.getType()));
                    }
                }
            }
            return instance;
        } catch (Exception e) {
            throw new SQLException("Error mapping row to bean", e);
        }
    }

    private Object convertValue(Object value, Class<?> targetType) {
        if (value == null) {
            return null;
        }

        if (targetType.isInstance(value)) {
            return value;
        }

        if (targetType == Integer.class || targetType == int.class) {
            return ((Number) value).intValue();
        } else if (targetType == Long.class || targetType == long.class) {
            return ((Number) value).longValue();
        } else if (targetType == Double.class || targetType == double.class) {
            return ((Number) value).doubleValue();
        } else if (targetType == Float.class || targetType == float.class) {
            return ((Number) value).floatValue();
        } else if (targetType == Boolean.class || targetType == boolean.class) {
            return Boolean.valueOf(value.toString());
        }

        return value;
    }
}