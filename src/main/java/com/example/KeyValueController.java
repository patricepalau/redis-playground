package com.example;

import io.lettuce.core.cluster.api.StatefulRedisClusterConnection;
import io.micronaut.http.MediaType;
import io.micronaut.http.annotation.Body;
import io.micronaut.http.annotation.Controller;
import io.micronaut.http.annotation.Get;
import io.micronaut.http.annotation.Put;

import java.util.Map;

@Controller("/kv")
public class KeyValueController {

    private final StatefulRedisClusterConnection<String, String> connection;

    KeyValueController(StatefulRedisClusterConnection<String, String> connection) {
        this.connection = connection;
    }

    @Put(uri = "/{key}", consumes = MediaType.TEXT_PLAIN)
    public Map<String, String> put(String key, @Body String value) {
        connection.sync().set(key, value);
        return Map.of("key", key, "value", value, "status", "stored");
    }

    @Get("/{key}")
    public Map<String, String> get(String key) {
        String value = connection.sync().get(key);
        return Map.of("key", key, "value", value == null ? "<null>" : value);
    }
}
