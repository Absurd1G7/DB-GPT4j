package com.example.text2sql.db.connection;

import com.example.text2sql.web.ConnectionDetail;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class ConnectionRegistry {

    private final Map<String, ConnectionDetail> store = new ConcurrentHashMap<>();

    public List<ConnectionDetail> list() {
        return new ArrayList<>(store.values());
    }

    public ConnectionDetail get(String id) {
        return store.get(id);
    }

    public ConnectionDetail save(ConnectionDetail detail) {
        String id = detail.getId();
        if (id == null || id.isBlank()) {
            id = UUID.randomUUID().toString();
            detail.setId(id);
        }
        if (detail.getName() == null || detail.getName().isBlank()) {
            String n = String.join("-",
                    String.valueOf(detail.getDbType()),
                    String.valueOf(detail.getHost()),
                    String.valueOf(detail.getPort()),
                    String.valueOf(detail.getDatabase()));
            detail.setName(n);
        }
        store.put(id, detail);
        return detail;
    }

    public void delete(String id) {
        store.remove(id);
    }
}
