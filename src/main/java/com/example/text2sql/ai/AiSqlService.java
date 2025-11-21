package com.example.text2sql.ai;

import com.example.text2sql.db.connection.ConnectionService;
import com.example.text2sql.schema.SchemaService;
import com.example.text2sql.sql.SqlValidator;
import com.example.text2sql.web.ConnectionDetail;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import javax.sql.DataSource;
import java.util.List;
import java.util.Map;

@Service
public class AiSqlService {

    private final ChatModel chatModel;
    private final SchemaService schemaService;
    private final SqlValidator sqlValidator;
    private final ConnectionService connectionService;

    @Autowired
    public AiSqlService(ChatModel chatModel, SchemaService schemaService, SqlValidator sqlValidator, ConnectionService connectionService) {
        this.chatModel = chatModel;
        this.schemaService = schemaService;
        this.sqlValidator = sqlValidator;
        this.connectionService = connectionService;
    }

    public String generateSql(String question, ConnectionDetail connectionDetail) {
        String schema = schemaService.buildSchema(connectionDetail);
        ChatClient client = ChatClient.create(chatModel);
        String system = """
                你是一个数据库专家。
                严格要求：只能使用下述 Schema 中的表名与列名，列名必须与 Schema 完全一致，不要臆造。
                表结构：
                %s
                输出要求：只返回 SQL，不要解释，也不要使用 Markdown。
                数据库：%s，请使用兼容的 ANSI SQL/函数。
                """.formatted(schema, connectionDetail.getDbType().toUpperCase());
        String content = client.prompt().system(system).user(question).call().content();
        return sanitize(content);
    }

    public List<Map<String, Object>> executeQuestion(String question, ConnectionDetail connectionDetail) {
        String sql = generateSql(question, connectionDetail);
        try {
            sqlValidator.validateSelect(sql, connectionDetail);
        } catch (IllegalArgumentException ex) {
            var unknown = sqlValidator.findUnknownColumns(sql, connectionDetail);
            if (!unknown.isEmpty()) {
                String schema = schemaService.buildSchema(connectionDetail);
                ChatClient client = ChatClient.create(chatModel);
                String fixSystem = """
                        上一次生成的 SQL 使用了不存在的列：%s。
                        允许使用的列请从下述 Schema 中选择：
                        %s
                        请仅使用这些列，重新生成满足问题的 SQL。
                        只返回 SQL，不要解释，不要 Markdown。
                        """.formatted(unknown, schema);
                sql = client.prompt().system(fixSystem).user(question).call().content();
                sql = sanitize(sql);
                sqlValidator.validateSelect(sql, connectionDetail);
            } else {
                throw ex;
            }
        }
        DataSource dataSource = connectionService.getDataSource(connectionDetail);
        JdbcTemplate jdbcTemplate = new JdbcTemplate(dataSource);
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