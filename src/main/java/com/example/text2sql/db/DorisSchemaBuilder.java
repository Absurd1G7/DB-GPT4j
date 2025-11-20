package com.example.text2sql.db;

import com.example.text2sql.config.Text2SqlProperties;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DorisSchemaBuilder implements DbSchemaBuilder {

    public DorisSchemaBuilder() {
    }

    @Override
    public String buildSchema(DataSource dataSource, Text2SqlProperties properties) {
        StringBuilder sb = new StringBuilder();
        try (Connection conn = dataSource.getConnection()) {
            DatabaseMetaData meta = conn.getMetaData();
            String schemaName = defaultSchema(conn, properties);
            List<String> include = properties.getSchema().getIncludeTables();
            if (include != null && !include.isEmpty()) {
                for (String t : include) {
                    String actual = actualTableName(meta, schemaName, t);
                    if (actual == null) actual = t;
                    sb.append(buildCreate(meta, schemaName, actual)).append("\n");
                }
            } else {
                ResultSet tables = meta.getTables(schemaName, schemaName, "%", new String[]{"TABLE"});
                while (tables.next()) {
                    String tableName = tables.getString("TABLE_NAME");
                    sb.append(buildCreate(meta, schemaName, tableName)).append("\n");
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return sb.toString().trim();
    }

    @Override
    public Map<String, List<String>> columnsByTable(DataSource dataSource, Text2SqlProperties properties) {
        Map<String, List<String>> map = new HashMap<>();
        try (Connection conn = dataSource.getConnection()) {
            DatabaseMetaData meta = conn.getMetaData();
            String schemaName = defaultSchema(conn, properties);
            List<String> include = properties.getSchema().getIncludeTables();
            if (include != null && !include.isEmpty()) {
                for (String tableName : include) {
                    String actual = actualTableName(meta, schemaName, tableName);
                    if (actual == null) actual = tableName;
                    List<String> cols = new ArrayList<>();
                    ResultSet rs = meta.getColumns(schemaName, schemaName, actual, null);
                    while (rs.next()) cols.add(rs.getString("COLUMN_NAME"));
                    map.put(actual.toLowerCase(), cols);
                }
            } else {
                ResultSet tables = meta.getTables(schemaName, schemaName, "%", new String[]{"TABLE"});
                while (tables.next()) {
                    String tableName = tables.getString("TABLE_NAME");
                    List<String> cols = new ArrayList<>();
                    ResultSet rs = meta.getColumns(schemaName, schemaName, tableName, null);
                    while (rs.next()) cols.add(rs.getString("COLUMN_NAME"));
                    map.put(tableName.toLowerCase(), cols);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return map;
    }

    private String buildCreate(DatabaseMetaData meta, String schemaName, String tableName) throws SQLException {
        List<Map<String, Object>> cols = new ArrayList<>();
        ResultSet rs = meta.getColumns(schemaName, schemaName, tableName, null);
        while (rs.next()) {
            Map<String, Object> c = new HashMap<>();
            c.put("name", rs.getString("COLUMN_NAME"));
            c.put("type", rs.getString("TYPE_NAME"));
            c.put("size", rs.getInt("COLUMN_SIZE"));
            c.put("digits", rs.getInt("DECIMAL_DIGITS"));
            cols.add(c);
        }
        List<String> pks = new ArrayList<>();
        ResultSet pk = meta.getPrimaryKeys(schemaName, schemaName, tableName);
        while (pk.next()) {
            pks.add(pk.getString("COLUMN_NAME"));
        }
        StringBuilder ddl = new StringBuilder();
        ddl.append("CREATE TABLE `").append(tableName).append("` (");
        for (int i = 0; i < cols.size(); i++) {
            Map<String, Object> c = cols.get(i);
            String name = (String) c.get("name");
            String type = (String) c.get("type");
            int size = (int) c.get("size");
            int digits = (int) c.get("digits");
            String t;
            if (type.equalsIgnoreCase("DECIMAL") || type.equalsIgnoreCase("NUMERIC")) {
                t = type + "(" + size + "," + digits + ")";
            } else if (type.equalsIgnoreCase("VARCHAR") || type.equalsIgnoreCase("CHAR")) {
                t = type + "(" + size + ")";
            } else {
                t = type;
            }
            ddl.append("`").append(name).append("` ").append(t);
            if (i < cols.size() - 1 || !pks.isEmpty()) ddl.append(", ");
        }
        if (!pks.isEmpty()) {
            ddl.append("PRIMARY KEY (");
            for (int i = 0; i < pks.size(); i++) {
                ddl.append("`").append(pks.get(i)).append("`");
                if (i < pks.size() - 1) ddl.append(", ");
            }
            ddl.append(")");
        }
        ddl.append(")");
        return ddl.toString();
    }

    private String actualTableName(DatabaseMetaData meta, String schemaName, String name) throws SQLException {
        ResultSet tables = meta.getTables(schemaName, schemaName, "%", new String[]{"TABLE"});
        while (tables.next()) {
            String t = tables.getString("TABLE_NAME");
            if (t.equalsIgnoreCase(name)) return t;
        }
        return null;
    }

    private String defaultSchema(Connection conn, Text2SqlProperties properties) throws SQLException {
        String schemaName = properties.getSchema().getSchemaName();
        if (schemaName == null || schemaName.isBlank()) schemaName = conn.getCatalog();
        return schemaName;
    }
}
