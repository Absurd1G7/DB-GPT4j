package com.example.text2sql.web;

import com.example.text2sql.ai.AiSqlService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping(path = "/api/text2sql")
public class Text2SqlController {

  private final AiSqlService aiSqlService;

  private String sql;

  @Autowired
  public Text2SqlController(AiSqlService aiSqlService) {
    this.aiSqlService = aiSqlService;
  }

  @GetMapping("/generate")
  public String generate(String question) {
      String s = aiSqlService.generateSql(question);
      sql = s;
      return s;
  }

  @PostMapping("/execute")
  public List<Map<String, Object>> execute(String question) {
      if (!StringUtils.hasLength(question)) {
          return aiSqlService.executeQuestion(sql);
      }
          return aiSqlService.executeQuestion(question);
  }
}