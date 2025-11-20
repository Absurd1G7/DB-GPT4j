package com.example.text2sql.config;

import com.example.text2sql.db.DbSchemaBuilder;
import com.example.text2sql.db.DorisSchemaBuilder;
import com.example.text2sql.db.H2SchemaBuilder;
import com.example.text2sql.db.MySqlSchemaBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.sql.DataSource;

@Configuration
public class DbSchemaConfig {

    @Bean("h2")
    public DbSchemaBuilder h2SchemaBuilder() {
        return new H2SchemaBuilder();
    }

    @Bean("mysql")
    public DbSchemaBuilder mySqlSchemaBuilder() {
        return new MySqlSchemaBuilder();
    }



    @Bean("doris")
    public DbSchemaBuilder dorisSchemaBuilder() {
        return new DorisSchemaBuilder();
    }
}
