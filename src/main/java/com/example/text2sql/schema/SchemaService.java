package com.example.text2sql.schema;

import org.springframework.stereotype.Service;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class SchemaService {

  private final DataSource dataSource;

  public SchemaService(DataSource dataSource) {
    this.dataSource = dataSource;
  }

  public String buildSchema() {
    StringBuilder sb = new StringBuilder();
    try (Connection conn = dataSource.getConnection()) {
      DatabaseMetaData meta = conn.getMetaData();
      ResultSet tables = meta.getTables(null, null, "%", new String[]{"TABLE"});
      while (tables.next()) {
        String tableName = tables.getString("TABLE_NAME");
        sb.append(buildCreate(meta, tableName)).append("\n");
      }
    } catch (SQLException e) {
      throw new RuntimeException(e);
    }
    return sb.toString().trim();
  }

  public Map<String, List<String>> columnsByTable() {
    Map<String, List<String>> map = new HashMap<>();
    try (Connection conn = dataSource.getConnection()) {
      DatabaseMetaData meta = conn.getMetaData();
      ResultSet tables = meta.getTables(null, null, "%", new String[]{"TABLE"});
      while (tables.next()) {
        String tableName = tables.getString("TABLE_NAME");
        List<String> cols = new ArrayList<>();
        ResultSet rs = meta.getColumns(null, null, tableName, null);
        while (rs.next()) {
          cols.add(rs.getString("COLUMN_NAME"));
        }
        map.put(tableName.toLowerCase(), cols);
      }
    } catch (SQLException e) {
      throw new RuntimeException(e);
    }
    return map;
  }

  private String buildCreate(DatabaseMetaData meta, String tableName) throws SQLException {
    List<Map<String, Object>> cols = new ArrayList<>();
    ResultSet rs = meta.getColumns(null, null, tableName, null);
    while (rs.next()) {
      Map<String, Object> c = new HashMap<>();
      c.put("name", rs.getString("COLUMN_NAME"));
      c.put("type", rs.getString("TYPE_NAME"));
      c.put("size", rs.getInt("COLUMN_SIZE"));
      c.put("digits", rs.getInt("DECIMAL_DIGITS"));
      cols.add(c);
    }
    List<String> pks = new ArrayList<>();
    ResultSet pk = meta.getPrimaryKeys(null, null, tableName);
    while (pk.next()) {
      pks.add(pk.getString("COLUMN_NAME"));
    }
    StringBuilder ddl = new StringBuilder();
    ddl.append("CREATE TABLE ").append(tableName).append(" (");
    for (int i = 0; i < cols.size(); i++) {
      Map<String, Object> c = cols.get(i);
      String name = (String) c.get("name");
      String type = (String) c.get("type");
      int size = (int) c.get("size");
      int digits = (int) c.get("digits");
      String t;
      if (type.equalsIgnoreCase("DECIMAL") || type.equalsIgnoreCase("NUMERIC")) {
        t = type + "(" + size + "," + digits + ")";
      } else if (type.equalsIgnoreCase("VARCHAR")) {
        t = type + "(" + size + ")";
      } else {
        t = type;
      }
      ddl.append(name).append(" ").append(t);
      if (i < cols.size() - 1 || !pks.isEmpty()) ddl.append(", ");
    }
    if (!pks.isEmpty()) {
      ddl.append("PRIMARY KEY (");
      for (int i = 0; i < pks.size(); i++) {
        ddl.append(pks.get(i));
        if (i < pks.size() - 1) ddl.append(", ");
      }
      ddl.append(")");
    }
    ddl.append(")");
    return ddl.toString();
  }
}