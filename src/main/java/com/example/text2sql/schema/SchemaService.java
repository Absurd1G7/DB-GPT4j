package com.example.text2sql.schema;

import com.example.text2sql.config.Text2SqlProperties;
import com.example.text2sql.db.DbSchemaBuilder;
import com.example.text2sql.db.connection.ConnectionService;
import com.example.text2sql.web.ConnectionDetail;
import org.springframework.stereotype.Service;

import javax.sql.DataSource;
import java.util.List;
import java.util.Map;

@Service
public class SchemaService {

  private final Map<String, DbSchemaBuilder> dbSchemaBuilders;
  private final ConnectionService connectionService;
  private final Text2SqlProperties properties;

  public SchemaService(Map<String, DbSchemaBuilder> dbSchemaBuilders, ConnectionService connectionService, Text2SqlProperties properties) {
    this.dbSchemaBuilders = dbSchemaBuilders;
    this.connectionService = connectionService;
    this.properties = properties;
  }

  public String buildSchema(ConnectionDetail connectionDetail) {
    String dbType = connectionDetail.getDbType();
    DbSchemaBuilder builder = dbSchemaBuilders.get(dbType);
    if (builder == null) {
      throw new IllegalArgumentException("Unsupported database type: " + dbType);
    }
    DataSource dataSource = connectionService.getDataSource(connectionDetail);
    return builder.buildSchema(dataSource, properties);
  }

  public Map<String, List<String>> columnsByTable(ConnectionDetail connectionDetail) {
    String dbType = connectionDetail.getDbType();
    DbSchemaBuilder builder = dbSchemaBuilders.get(dbType);
    if (builder == null) {
      throw new IllegalArgumentException("Unsupported database type: " + dbType);
    }
    DataSource dataSource = connectionService.getDataSource(connectionDetail);
    return builder.columnsByTable(dataSource, properties);
  }
}