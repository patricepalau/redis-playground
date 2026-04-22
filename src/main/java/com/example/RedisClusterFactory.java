package com.example;

import io.micronaut.context.annotation.Factory;
import io.lettuce.core.RedisURI;
import io.lettuce.core.cluster.RedisClusterClient;
import io.lettuce.core.cluster.api.StatefulRedisClusterConnection;
import io.lettuce.core.internal.HostAndPort;
import io.lettuce.core.resource.ClientResources;
import io.lettuce.core.resource.DefaultClientResources;
import io.lettuce.core.resource.DnsResolvers;
import io.lettuce.core.resource.MappingSocketAddressResolver;
import jakarta.inject.Singleton;

import java.util.List;
import java.util.Objects;

@Factory
public class RedisClusterFactory {

    @Singleton
    ClientResources redisClientResources() {
        return DefaultClientResources.builder()
            .socketAddressResolver(
                MappingSocketAddressResolver.create(DnsResolvers.UNRESOLVED, hostAndPort -> {
                    String host = hostAndPort.getHostText();
                    if ("host.docker.internal".equalsIgnoreCase(host) || host.startsWith("redis-node-")) {
                        return HostAndPort.of("localhost", hostAndPort.getPort());
                    }
                    return hostAndPort;
                })
            )
            .build();
    }

    @Singleton
    RedisClusterClient redisClusterClient(RedisClusterConfiguration configuration, ClientResources clientResources) {
        List<String> nodes = Objects.requireNonNull(
            configuration.getNodes(),
            "redis.cluster.nodes must be set (for example in application.yml)"
        );

        List<RedisURI> uris = nodes.stream()
            .map(this::toRedisUri)
            .toList();

        return RedisClusterClient.create(clientResources, uris);
    }

    @Singleton
    StatefulRedisClusterConnection<String, String> redisClusterConnection(RedisClusterClient client) {
        return client.connect();
    }

    private RedisURI toRedisUri(String hostPort) {
        String[] parts = hostPort.split(":", 2);
        if (parts.length != 2) {
            throw new IllegalArgumentException("Invalid redis.cluster.nodes value: " + hostPort);
        }

        return RedisURI.Builder.redis(parts[0], Integer.parseInt(parts[1])).build();
    }
}
