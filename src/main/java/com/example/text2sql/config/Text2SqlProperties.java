package com.example.text2sql.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.ArrayList;
import java.util.List;

@ConfigurationProperties(prefix = "text2sql")
public class Text2SqlProperties {

  private final Schema schema = new Schema();

  public Schema getSchema() { return schema; }

  public static class Schema {
    private String schemaName = "PUBLIC";
    private List<String> includeTables = new ArrayList<>();

    public String getSchemaName() { return schemaName; }
    public void setSchemaName(String schemaName) { this.schemaName = schemaName; }

    public List<String> getIncludeTables() { return includeTables; }
    public void setIncludeTables(List<String> includeTables) { this.includeTables = includeTables; }
  }
}