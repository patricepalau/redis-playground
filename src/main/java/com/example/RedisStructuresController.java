package com.example;

import io.lettuce.core.BitFieldArgs;
import io.lettuce.core.GeoArgs;
import io.lettuce.core.GeoCoordinates;
import io.lettuce.core.Range;
import io.lettuce.core.ScoredValue;
import io.lettuce.core.StreamMessage;
import io.lettuce.core.cluster.api.StatefulRedisClusterConnection;
import io.micronaut.http.annotation.Controller;
import io.micronaut.http.annotation.Post;

import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Controller("/structures")
public class RedisStructuresController {

    private final StatefulRedisClusterConnection<String, String> connection;

    RedisStructuresController(StatefulRedisClusterConnection<String, String> connection) {
        this.connection = connection;
    }

    @Post("/demo")
    public Map<String, Object> runDemo() {
        var redis = connection.sync();
        String prefix = "structures:demo:" + Instant.now().toEpochMilli();

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("prefix", prefix);

        String stringKey = prefix + ":string";
        redis.set(stringKey, "hello");
        redis.append(stringKey, " redis");
        String numericStringKey = prefix + ":counter";
        redis.set(numericStringKey, "10");
        Long incrementedValue = redis.incrby(numericStringKey, 5);
        response.put("string", Map.of(
            "key", stringKey,
            "value", redis.get(stringKey),
            "counterKey", numericStringKey,
            "counterValue", incrementedValue
        ));

        String hashKey = prefix + ":hash:user";
        Map<String, String> hashValue = new LinkedHashMap<>();
        hashValue.put("name", "Alice");
        hashValue.put("role", "admin");
        hashValue.put("active", "true");
        redis.hset(hashKey, hashValue);
        response.put("hash", Map.of(
            "key", hashKey,
            "value", redis.hgetall(hashKey)
        ));

        String listKey = prefix + ":list:tasks";
        redis.rpush(listKey, "task-1", "task-2");
        redis.lpush(listKey, "task-0");
        response.put("list", Map.of(
            "key", listKey,
            "value", redis.lrange(listKey, 0, -1)
        ));

        String setKey = prefix + ":set:tags";
        redis.sadd(setKey, "red", "green", "blue", "red");
        response.put("set", Map.of(
            "key", setKey,
            "members", redis.smembers(setKey),
            "containsBlue", redis.sismember(setKey, "blue")
        ));

        String sortedSetKey = prefix + ":zset:leaderboard";
        redis.zadd(sortedSetKey, 120.5, "alice");
        redis.zadd(sortedSetKey, 140.2, "bob");
        redis.zadd(sortedSetKey, 99.9, "carol");
        response.put("sortedSet", Map.of(
            "key", sortedSetKey,
            "members", toScoredMembers(redis.zrangeWithScores(sortedSetKey, 0, -1))
        ));

        String streamKey = prefix + ":stream:events";
        redis.xadd(streamKey, Map.of("type", "signup", "user", "alice"));
        redis.xadd(streamKey, Map.of("type", "purchase", "user", "alice", "amount", "42"));
        response.put("stream", Map.of(
            "key", streamKey,
            "length", redis.xlen(streamKey),
            "entries", toStreamEntries(redis.xrange(streamKey, Range.unbounded()))
        ));

        String bitmapKey = prefix + ":bitmap:flags";
        redis.setbit(bitmapKey, 1, 1);
        redis.setbit(bitmapKey, 7, 1);
        redis.setbit(bitmapKey, 8, 1);
        response.put("bitmap", Map.of(
            "key", bitmapKey,
            "bitCount", redis.bitcount(bitmapKey),
            "bit1", redis.getbit(bitmapKey, 1),
            "bit7", redis.getbit(bitmapKey, 7),
            "bit8", redis.getbit(bitmapKey, 8)
        ));

        String bitfieldKey = prefix + ":bitfield";
        List<Long> bitfieldResult = redis.bitfield(
            bitfieldKey,
            new BitFieldArgs()
                .set(BitFieldArgs.unsigned(8), 0, 120)
                .incrBy(BitFieldArgs.unsigned(8), 0, 5)
                .get(BitFieldArgs.unsigned(8), 0)
        );
        response.put("bitfield", Map.of(
            "key", bitfieldKey,
            "result", bitfieldResult
        ));

        String hllKey = prefix + ":hll:visitors";
        redis.pfadd(hllKey, "user-1", "user-2", "user-2", "user-3");
        redis.pfadd(hllKey, "user-4");
        response.put("hyperLogLog", Map.of(
            "key", hllKey,
            "approxDistinctCount", redis.pfcount(hllKey)
        ));

        String geoKey = prefix + ":geo:cities";
        redis.geoadd(geoKey, -122.4194, 37.7749, "san-francisco");
        redis.geoadd(geoKey, -122.2711, 37.8044, "oakland");
        redis.geoadd(geoKey, -121.8863, 37.3382, "san-jose");

        List<String> cityNames = List.of("san-francisco", "oakland", "san-jose");
        List<GeoCoordinates> positions = redis.geopos(geoKey, cityNames.toArray(String[]::new));
        response.put("geospatial", Map.of(
            "key", geoKey,
            "distanceKmSfToOakland", redis.geodist(geoKey, "san-francisco", "oakland", GeoArgs.Unit.km),
            "within50KmOfOakland", redis.georadius(geoKey, -122.2711, 37.8044, 50, GeoArgs.Unit.km),
            "positions", toGeoPositions(cityNames, positions)
        ));

        return response;
    }

    private List<Map<String, Object>> toScoredMembers(List<ScoredValue<String>> scoredValues) {
        List<Map<String, Object>> members = new ArrayList<>();
        for (ScoredValue<String> scoredValue : scoredValues) {
            Map<String, Object> member = new LinkedHashMap<>();
            member.put("member", scoredValue.getValue());
            member.put("score", scoredValue.getScore());
            members.add(member);
        }
        return members;
    }

    private List<Map<String, Object>> toStreamEntries(List<StreamMessage<String, String>> streamMessages) {
        List<Map<String, Object>> entries = new ArrayList<>();
        for (StreamMessage<String, String> streamMessage : streamMessages) {
            Map<String, Object> entry = new LinkedHashMap<>();
            entry.put("id", streamMessage.getId());
            entry.put("body", streamMessage.getBody());
            entries.add(entry);
        }
        return entries;
    }

    private List<Map<String, Object>> toGeoPositions(List<String> names, List<GeoCoordinates> geoCoordinates) {
        List<Map<String, Object>> positions = new ArrayList<>();
        for (int i = 0; i < geoCoordinates.size(); i++) {
            GeoCoordinates geoCoordinate = geoCoordinates.get(i);
            if (geoCoordinate == null) {
                continue;
            }
            Map<String, Object> position = new LinkedHashMap<>();
            position.put("name", names.get(i));
            position.put("longitude", geoCoordinate.getX());
            position.put("latitude", geoCoordinate.getY());
            positions.add(position);
        }
        return positions;
    }
}
