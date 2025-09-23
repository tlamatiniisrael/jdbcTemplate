package ${analysis.daoPackageName};

import ${analysis.packageName}.${analysis.className};
import com.example.jdbc.BaseDao;
import com.example.jdbc.BeanPropertyRowMapper;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ${analysis.daoClassName} extends BaseDao<${analysis.className}, ${idField.javaType}> {

// Constantes para nombres de tabla y columnas
private static final String TABLE_NAME = "${analysis.tableName}";

// Constantes para nombres de columnas
#foreach($field in $fields)
private static final String COL_${field.columnName.toUpperCase()} = "${field.columnName}";
        #end

private static final String ALL_COLUMNS =
#foreach($field in $fields)
COL_${field.columnName.toUpperCase()}#if($foreach.hasNext) + ", " + #end
#end
;

public ${analysis.daoClassName}(Connection connection) {
        super(connection);
        }

@Override
public ${analysis.className} findById(${idField.javaType} id) throws SQLException {
    String sql = "SELECT " + ALL_COLUMNS + " FROM " + TABLE_NAME + " WHERE " + COL_${idField.columnName.toUpperCase()} + " = :id";
    Map<String, Object> params = new HashMap<>();
    params.put("id", id);
    return queryForObject(sql, params, new BeanPropertyRowMapper<>(${analysis.className}.class));
}

    @Override
    public List<${analysis.className}> findAll() throws SQLException {
    String sql = "SELECT " + ALL_COLUMNS + " FROM " + TABLE_NAME;
    return query(sql, Collections.emptyMap(), new BeanPropertyRowMapper<>(${analysis.className}.class));
}

@Override
public ${analysis.className} save(${analysis.className} entity) throws SQLException {
    String insertColumns =
#foreach($field in $fields)
#if(!$field.isId())
        COL_${field.columnName.toUpperCase()}#if($foreach.hasNext) + ", " + #end
#end
#end
    ;

    String insertValues =
#foreach($field in $fields)
#if(!$field.isId())
        ":${field.name}"#if($foreach.hasNext) + ", " + #end
#end
#end
    ;

    String sql = "INSERT INTO " + TABLE_NAME + " (" + insertColumns + ") VALUES (" + insertValues + ")";

    Map<String, Object> params = new HashMap<>();
#foreach($field in $fields)
#if(!$field.isId())
        params.put("${field.name}", entity.${field.getterName}());
#end
#end

    sql += " RETURNING " + COL_${idField.columnName.toUpperCase()};
    return queryForObject(sql, params, (rs, rowNum) -> {
        entity.${idField.setterName}(rs.get${idField.javaType}(COL_${idField.columnName.toUpperCase()}));
        return entity;
    });
}

@Override
public ${analysis.className} update(${analysis.className} entity) throws SQLException {
    String setClause =
#foreach($field in $fields)
#if(!$field.isId())
        COL_${field.columnName.toUpperCase()} + " = :${field.name}"#if($foreach.hasNext) + ", " + #end
#end
#end
    ;

    String sql = "UPDATE " + TABLE_NAME + " SET " + setClause + " WHERE " + COL_${idField.columnName.toUpperCase()} + " = :id";

    Map<String, Object> params = new HashMap<>();
#foreach($field in $fields)
#if(!$field.isId())
        params.put("${field.name}", entity.${field.getterName}());
#end
#end
    params.put("id", entity.${idField.getterName}());

    update(sql, params);
    return entity;
}

@Override
public boolean delete(${idField.javaType} id) throws SQLException {
    String sql = "DELETE FROM " + TABLE_NAME + " WHERE " + COL_${idField.columnName.toUpperCase()} + " = :id";
    Map<String, Object> params = new HashMap<>();
    params.put("id", id);
    int affectedRows = update(sql, params);
    return affectedRows > 0;
}

// Métodos personalizados adicionales
    public List<${analysis.className}> findBy${fields.get(1).name.substring(0,1).toUpperCase()}${fields.get(1).name.substring(1)}(${fields.get(1).javaType} ${fields.get(1).name}) throws SQLException {
    String sql = "SELECT " + ALL_COLUMNS + " FROM " + TABLE_NAME + " WHERE " + COL_${fields.get(1).columnName.toUpperCase()} + " = :${fields.get(1).name}";
    Map<String, Object> params = new HashMap<>();
    params.put("${fields.get(1).name}", ${fields.get(1).name});
    return query(sql, params, new BeanPropertyRowMapper<>(${analysis.className}.class));
}

// Método para contar todos los registros
public Long countAll() throws SQLException {
    String sql = "SELECT COUNT(*) FROM " + TABLE_NAME;
    return getJdbcTemplate().queryForLong(sql);
}

// Método para buscar con paginación
    public List<${analysis.className}> findAllWithPagination(int limit, int offset) throws SQLException {
    String sql = "SELECT " + ALL_COLUMNS + " FROM " + TABLE_NAME + " LIMIT :limit OFFSET :offset";
    Map<String, Object> params = new HashMap<>();
    params.put("limit", limit);
    params.put("offset", offset);
    return query(sql, params, new BeanPropertyRowMapper<>(${analysis.className}.class));
}

// Método para buscar por múltiples criterios
    public List<${analysis.className}> findByCriteria(Map<String, Object> criteria) throws SQLException {
    StringBuilder sql = new StringBuilder("SELECT " + ALL_COLUMNS + " FROM " + TABLE_NAME + " WHERE 1=1");
    Map<String, Object> params = new HashMap<>();

    for (Map.Entry<String, Object> entry : criteria.entrySet()) {
        sql.append(" AND ").append(entry.getKey()).append(" = :").append(entry.getKey());
        params.put(entry.getKey(), entry.getValue());
    }

    return query(sql.toString(), params, new BeanPropertyRowMapper<>(${analysis.className}.class));
}
}