package com.example.text2sql.ai;

import com.example.text2sql.schema.SchemaService;
import com.example.text2sql.sql.SqlValidator;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class AiSqlService {

    private final ChatModel chatModel;
    private final SchemaService schemaService;
    private final SqlValidator sqlValidator;
    private final JdbcTemplate jdbcTemplate;

    @Autowired
    public AiSqlService(ChatModel chatModel, SchemaService schemaService, SqlValidator sqlValidator, JdbcTemplate jdbcTemplate) {
        this.chatModel = chatModel;
        this.schemaService = schemaService;
        this.sqlValidator = sqlValidator;
        this.jdbcTemplate = jdbcTemplate;
    }

    public String generateSql(String question) {
        String schema = schemaService.buildSchema();
        ChatClient client = ChatClient.create(chatModel);
        String template = """
                你是一个数据库专家。
                严格要求：只能使用下述 Schema 中的表名与列名，列名必须与 Schema 完全一致，不要臆造。
                表结构：
                {{schema}}
                输出要求：只返回 SQL，不要解释，也不要使用 Markdown。
                数据库：H2，请使用兼容的 ANSI SQL/函数（例如 DATEADD('MONTH', -1, CURRENT_DATE)）。
                """;
        PromptTemplate prompt = new PromptTemplate(template);
        Map<String, Object> vars = new HashMap<>();
        vars.put("schema", schema);
        String content = client.prompt().system(prompt.render(vars)).user(question).call().content();
        return sanitize(content);
    }

    public List<Map<String, Object>> executeQuestion(String question) {
        String sql = generateSql(question);
        try {
            sqlValidator.validateSelect(sql);
        } catch (IllegalArgumentException ex) {
            var unknown = sqlValidator.findUnknownColumns(sql);
            if (!unknown.isEmpty()) {
                String schema = schemaService.buildSchema();
                ChatClient client = ChatClient.create(chatModel);
                String fixTpl = """
                        上一次生成的 SQL 使用了不存在的列：%s。
                        允许使用的列请从下述 Schema 中选择：
                        {{schema}}
                        请仅使用这些列，重新生成满足问题的 SQL。
                        只返回 SQL，不要解释，不要 Markdown。
                        """.formatted(unknown);
                PromptTemplate pt = new PromptTemplate(fixTpl);
                Map<String, Object> v = new HashMap<>();
                v.put("schema", schema);
                sql = client.prompt().system(pt.render(v)).user(question).call().content();
                sql = sanitize(sql);
                sqlValidator.validateSelect(sql);
            } else {
                throw ex;
            }
        }
        return jdbcTemplate.queryForList(sql);
    }

    private String sanitize(String s) {
        String x = s.trim();
        if (x.startsWith("``````")) x = x.replace("``````", "");
        if (x.startsWith("```")) x = x.substring(3);
        if (x.endsWith("```")) x = x.substring(0, x.length() - 3);
        x = x.replace("SQL:", "").replace("sql:", "").trim();
        return x;
    }
}