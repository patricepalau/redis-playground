package com.example;

import io.micronaut.context.annotation.ConfigurationProperties;
import io.micronaut.core.annotation.NonNull;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

@ConfigurationProperties("redis.cluster")
public class RedisClusterConfiguration {

    @NotEmpty
    private List<String> nodes;

    @NonNull
    public List<String> getNodes() {
        return nodes;
    }

    public void setNodes(List<String> nodes) {
        this.nodes = nodes;
    }
}
