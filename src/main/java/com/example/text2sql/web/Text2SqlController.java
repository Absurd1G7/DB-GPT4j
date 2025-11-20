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


  @Autowired
  public Text2SqlController(AiSqlService aiSqlService) {
    this.aiSqlService = aiSqlService;
  }

  @GetMapping("/generate")
  public String generate(@RequestParam("question") String question) {
      String s = aiSqlService.generateSql(question);
      return s;
  }

  @GetMapping("/execute")
  public List<Map<String, Object>> execute(@RequestParam(value = "question") String question) {
          return aiSqlService.executeQuestion(question);
  }
}