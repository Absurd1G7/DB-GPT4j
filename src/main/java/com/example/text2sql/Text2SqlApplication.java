package com.example.text2sql;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import com.example.text2sql.config.Text2SqlProperties;
import com.example.text2sql.db.connection.ConnectionService;
import com.example.text2sql.web.ConnectionDetail;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;

@SpringBootApplication
@EnableConfigurationProperties(Text2SqlProperties.class)
public class Text2SqlApplication {

  public static void main(String[] args) {
    SpringApplication.run(Text2SqlApplication.class, args);
      System.out.println("localhost:8080");
  }

  @Bean
  CommandLineRunner init(ConnectionService connectionService) {
      System.out.println("初始化数据库");
      return args -> {
          ConnectionDetail d = new ConnectionDetail();
          d.setDbType("h2");
          d.setDatabase("text2sql");
          d.setUsername("sa");
          d.setPassword("");
          var dataSource = connectionService.getDataSource(d);
          var populator = new ResourceDatabasePopulator(new ClassPathResource("db/init-h2.sql"));
          populator.execute(dataSource);
      };
  }
}
