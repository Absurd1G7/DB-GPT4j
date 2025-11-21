package com.example.text2sql.web;

import com.example.text2sql.ai.AiSqlService;
import com.example.text2sql.schema.SchemaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping(path = "/api/text2sql")
public class Text2SqlController {

  private final AiSqlService aiSqlService;
  private final SchemaService schemaService;
  private final com.example.text2sql.db.connection.ConnectionRegistry connectionRegistry;


  @Autowired
  public Text2SqlController(AiSqlService aiSqlService, SchemaService schemaService, com.example.text2sql.db.connection.ConnectionRegistry connectionRegistry) {
    this.aiSqlService = aiSqlService;
    this.schemaService = schemaService;
    this.connectionRegistry = connectionRegistry;
  }

  @GetMapping("/generate")
  public String generate(@RequestParam("question") String question, @RequestParam(value = "connectionId", required = false) String connectionId, ConnectionDetail connectionDetail) {
      ConnectionDetail detail = resolve(connectionId, connectionDetail);
      String s = aiSqlService.generateSql(question, detail);
      return s;
  }

  @GetMapping("/execute")
  public List<Map<String, Object>> execute(@RequestParam(value = "question") String question, @RequestParam(value = "connectionId", required = false) String connectionId, ConnectionDetail connectionDetail) {
          ConnectionDetail detail = resolve(connectionId, connectionDetail);
          return aiSqlService.executeQuestion(question, detail);
  }

  @GetMapping("/schema")
  public String schema(@RequestParam(value = "connectionId", required = false) String connectionId, ConnectionDetail connectionDetail) {
      ConnectionDetail detail = resolve(connectionId, connectionDetail);
      return schemaService.buildSchema(detail);
  }

  private ConnectionDetail resolve(String connectionId, ConnectionDetail fallback) {
      if (connectionId != null && !connectionId.isBlank()) {
          ConnectionDetail d = connectionRegistry.get(connectionId);
          if (d == null) throw new IllegalArgumentException("connectionId not found");
          return d;
      }
      return fallback;
  }
}
