package com.example.text2sql.web;

import com.example.text2sql.db.connection.ConnectionRegistry;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping(path = "/api/connections")
public class ConnectionController {

    private final ConnectionRegistry registry;

    @Autowired
    public ConnectionController(ConnectionRegistry registry) {
        this.registry = registry;
    }

    @GetMapping
    public List<ConnectionDetail> list() {
        return registry.list();
    }

    @PostMapping
    public ConnectionDetail save(@RequestBody ConnectionDetail detail) {
        return registry.save(detail);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable("id") String id) {
        registry.delete(id);
    }
}
