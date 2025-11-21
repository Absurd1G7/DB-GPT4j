package com.example.text2sql.sql;

import com.example.text2sql.schema.SchemaService;
import com.example.text2sql.web.ConnectionDetail;
import net.sf.jsqlparser.expression.Expression;
import net.sf.jsqlparser.expression.ExpressionVisitorAdapter;
import net.sf.jsqlparser.parser.CCJSqlParserUtil;
import net.sf.jsqlparser.schema.Column;
import net.sf.jsqlparser.statement.Statement;
import net.sf.jsqlparser.statement.select.FromItem;
import net.sf.jsqlparser.statement.select.PlainSelect;
import net.sf.jsqlparser.statement.select.Select;
import net.sf.jsqlparser.statement.select.SelectExpressionItem;
import net.sf.jsqlparser.statement.select.SelectItem;
import net.sf.jsqlparser.statement.select.SubSelect;
import net.sf.jsqlparser.statement.select.Join;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Component
public class SqlValidator {

  private final SchemaService schemaService;

  @Autowired
  public SqlValidator(SchemaService schemaService) {
    this.schemaService = schemaService;
  }

  public void validateSelect(String sql, ConnectionDetail connectionDetail) {
    String s = sql.trim();
    if (!s.toUpperCase().startsWith("SELECT")) throw new IllegalArgumentException("Only SELECT allowed");
    try {
      Statement st = CCJSqlParserUtil.parse(s);
      if (!(st instanceof Select)) throw new IllegalArgumentException("Only SELECT allowed");
      Set<String> unknown = findUnknownColumns((Select) st, connectionDetail);
      if (!unknown.isEmpty()) throw new IllegalArgumentException("Unknown columns: " + unknown);
    } catch (IllegalArgumentException e) {
      throw e;
    } catch (Exception e) {
      throw new IllegalArgumentException("Invalid SQL", e);
    }
  }

  public Set<String> findUnknownColumns(String sql, ConnectionDetail connectionDetail) {
    try {
      Statement st = CCJSqlParserUtil.parse(sql);
      if (!(st instanceof Select)) return Set.of();
      return findUnknownColumns((Select) st, connectionDetail);
    } catch (Exception e) {
      return Set.of();
    }
  }

  private Set<String> findUnknownColumns(Select select, ConnectionDetail connectionDetail) {
    Map<String, List<String>> schema = schemaService != null ? schemaService.columnsByTable(connectionDetail) : Map.of();
    Set<String> allowed = new HashSet<>();
    for (List<String> cols : schema.values()) allowed.addAll(lower(cols));

    Set<String> used = new HashSet<>();
    PlainSelect ps = (PlainSelect) select.getSelectBody();

    if (ps.getSelectItems() != null) {
      for (SelectItem item : ps.getSelectItems()) {
        if (item instanceof SelectExpressionItem) {
          Expression expr = ((SelectExpressionItem) item).getExpression();
          collectColumns(expr, used);
        }
      }
    }

    if (ps.getWhere() != null) collectColumns(ps.getWhere(), used);

    if (ps.getJoins() != null) {
      for (Join j : ps.getJoins()) {
        if (j.getOnExpressions() != null) {
          for (Expression e : j.getOnExpressions()) collectColumns(e, used);
        }
      }
    }

    Set<String> unknown = new HashSet<>();
    for (String c : used) if (!allowed.contains(c.toLowerCase())) unknown.add(c);
    return unknown;
  }

  private void collectColumns(Expression expr, Set<String> out) {
    expr.accept(new ExpressionVisitorAdapter() {
      @Override
      public void visit(Column column) {
        out.add(column.getColumnName());
      }
    });
  }

  private List<String> lower(List<String> list) {
    return list.stream().map(String::toLowerCase).toList();
  }
}