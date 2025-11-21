package com.example.text2sql.db.connection;

import com.example.text2sql.web.ConnectionDetail;
import com.zaxxer.hikari.HikariDataSource;
import org.springframework.stereotype.Service;

import javax.sql.DataSource;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class ConnectionService {

    private final Map<String, DataSource> dataSourceCache = new ConcurrentHashMap<>();

    public DataSource getDataSource(ConnectionDetail detail) {
        String cacheKey = generateCacheKey(detail);
        return dataSourceCache.computeIfAbsent(cacheKey, key -> createDataSource(detail));
    }

    private DataSource createDataSource(ConnectionDetail detail) {
        HikariDataSource ds = new HikariDataSource();
        ds.setJdbcUrl(buildJdbcUrl(detail));
        String dbType = detail.getDbType();
        if ("h2".equalsIgnoreCase(dbType)) {
            ds.setUsername("sa");
            ds.setPassword("");
        } else {
            ds.setUsername(detail.getUsername());
            ds.setPassword(detail.getPassword());
        }
        ds.setPoolName("HikariPool-" + detail.getDbType() + "-" + detail.getHost());
        // Basic pool settings
        ds.setMaximumPoolSize(5);
        ds.setMinimumIdle(1);
        ds.setIdleTimeout(30000);
        ds.setConnectionTimeout(20000);
        return ds;
    }

    private String buildJdbcUrl(ConnectionDetail detail) {
        String dbType = detail.getDbType();
        if ("mysql".equalsIgnoreCase(dbType)) {
            return String.format("jdbc:mysql://%s:%d/%s", detail.getHost(), detail.getPort(), detail.getDatabase());
        } else if ("doris".equalsIgnoreCase(dbType)) {
            // Doris uses MySQL driver
            return String.format("jdbc:mysql://%s:%d/%s", detail.getHost(), detail.getPort(), detail.getDatabase());
        } else if ("h2".equalsIgnoreCase(dbType)) {
            // For H2, we can use a memory database based on the database name
            return String.format("jdbc:h2:mem:%s;DB_CLOSE_DELAY=-1", detail.getDatabase());
        }
        throw new IllegalArgumentException("Unsupported database type for JDBC URL: " + dbType);
    }

    private String generateCacheKey(ConnectionDetail detail) {
        return String.join(":",
                detail.getDbType(),
                detail.getHost(),
                String.valueOf(detail.getPort()),
                detail.getDatabase(),
                detail.getUsername());
    }
}
