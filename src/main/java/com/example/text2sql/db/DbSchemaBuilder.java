package com.example.text2sql.db;

import com.example.text2sql.config.Text2SqlProperties;

import javax.sql.DataSource;
import java.util.List;
import java.util.Map;

public interface DbSchemaBuilder {

    String buildSchema(DataSource dataSource, Text2SqlProperties properties);

    Map<String, List<String>> columnsByTable(DataSource dataSource, Text2SqlProperties properties);
}
