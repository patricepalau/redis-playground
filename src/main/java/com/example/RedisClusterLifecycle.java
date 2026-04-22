package com.example;

import io.lettuce.core.cluster.RedisClusterClient;
import io.lettuce.core.cluster.api.StatefulRedisClusterConnection;
import io.lettuce.core.resource.ClientResources;
import jakarta.annotation.PreDestroy;
import jakarta.inject.Singleton;

@Singleton
public class RedisClusterLifecycle {

    private final StatefulRedisClusterConnection<String, String> connection;
    private final RedisClusterClient client;
    private final ClientResources clientResources;

    RedisClusterLifecycle(StatefulRedisClusterConnection<String, String> connection,
                         RedisClusterClient client,
                         ClientResources clientResources) {
        this.connection = connection;
        this.client = client;
        this.clientResources = clientResources;
    }

    @PreDestroy
    void shutdown() {
        connection.close();
        client.shutdown();
        clientResources.shutdown();
    }
}
