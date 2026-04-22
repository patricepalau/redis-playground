# Redis Playground (Micronaut + Maven)

Small Micronaut app preconfigured to connect to a Redis Cluster through Lettuce.

## Prerequisites

- Java 21+
- Maven 3.9+
- Docker + Docker Compose

## Start a local Redis cluster with Docker

From the project root:

```bash
docker compose up -d
```

Create the cluster topology (3 masters + 3 replicas):

```bash
docker compose exec redis-node-1 redis-cli --cluster create \
  redis-node-1:7001 redis-node-2:7002 redis-node-3:7003 \
  redis-node-4:7004 redis-node-5:7005 redis-node-6:7006 \
  --cluster-replicas 1 --cluster-yes
```

Quick check:

```bash
docker compose exec redis-node-1 redis-cli -p 7001 cluster nodes
```

If you change cluster networking/announce settings, recreate from scratch:

```bash
docker compose down -v
docker compose up -d
docker compose exec redis-node-1 redis-cli --cluster create \
  redis-node-1:7001 redis-node-2:7002 redis-node-3:7003 \
  redis-node-4:7004 redis-node-5:7005 redis-node-6:7006 \
  --cluster-replicas 1 --cluster-yes
```

For host-run applications (like `mvn mn:run`), this compose file is configured so Redis nodes gossip over container DNS names (`redis-node-*`) but advertise `localhost` endpoints to clients.

## Run the Micronaut app

```bash
mvn mn:run
```

The app reads cluster seed nodes from `src/main/resources/application.yml`:

```yaml
redis:
  cluster:
    nodes:
      - localhost:7001
      - localhost:7002
      - localhost:7003
      - localhost:7004
      - localhost:7005
      - localhost:7006
```

## Playground endpoints

Store a value:

```bash
curl -X PUT http://localhost:8080/kv/mykey \
  -H 'Content-Type: text/plain' \
  --data 'hello-cluster'
```

Read a value:

```bash
curl http://localhost:8080/kv/mykey
```

Run a full data-structure demo (writes sample keys and returns results):

```bash
curl -X POST http://localhost:8080/structures/demo | jq
```

This demo covers:

- Strings
- Hashes
- Lists
- Sets
- Sorted Sets
- Streams
- Bitmaps
- Bitfields
- HyperLogLog
- Geospatial indexes

## Stop and clean up

```bash
docker compose down -v
```
