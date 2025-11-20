package com.example.text2sql;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import com.example.text2sql.config.Text2SqlProperties;

@SpringBootApplication
@EnableConfigurationProperties(Text2SqlProperties.class)
public class Text2SqlApplication {

  public static void main(String[] args) {
    SpringApplication.run(Text2SqlApplication.class, args);
  }

  @Bean
  CommandLineRunner init(JdbcTemplate jdbcTemplate) {
      System.out.println("初始化数据库");
    return args -> {
      jdbcTemplate.execute("CREATE TABLE orders (id INT PRIMARY KEY, customer_name VARCHAR(50), amount DECIMAL(10,2), create_time TIMESTAMP)");
      jdbcTemplate.update("INSERT INTO orders (id, customer_name, amount, create_time) VALUES (?,?,?, DATEADD('DAY', -40, CURRENT_TIMESTAMP))", 1, "Alice", 1200.00);
      jdbcTemplate.update("INSERT INTO orders (id, customer_name, amount, create_time) VALUES (?,?,?, DATEADD('DAY', -20, CURRENT_TIMESTAMP))", 2, "Bob", 800.00);
      jdbcTemplate.update("INSERT INTO orders (id, customer_name, amount, create_time) VALUES (?,?,?, DATEADD('DAY', -10, CURRENT_TIMESTAMP))", 3, "Carol", 2500.00);
    };
  }
}