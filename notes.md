Starting the redis cluster:

```shell
> docker compose cp ./docker/redis-cluster/init-cluster.sh redis-node-1:/tmp/init-cluster.sh 
[+] copy 1/1
 ✔ redis-node-1 Copied ./docker/redis-cluster/init-cluster.sh to redis-node-1:/tmp/init-cluster.sh                                                         0.0s

> docker compose exec redis-node-1 /tmp/init-cluster.sh                              
>>> Performing hash slots allocation on 6 nodes...
Master[0] -> Slots 0 - 5460
Master[1] -> Slots 5461 - 10922
Master[2] -> Slots 10923 - 16383
Adding replica redis-node-5:7005 to redis-node-1:7001
Adding replica redis-node-6:7006 to redis-node-2:7002
Adding replica redis-node-4:7004 to redis-node-3:7003
M: bf0793efc7edda100644f22de8b9b91d748fe89f redis-node-1:7001
   slots:[0-5460] (5461 slots) master
M: 7f643a7dcb15db689c1a66a9f7e3c18c20a1a68f redis-node-2:7002
   slots:[5461-10922] (5462 slots) master
M: be8a95aa6a990f3e49941f69a54a6ab15f45ae97 redis-node-3:7003
   slots:[10923-16383] (5461 slots) master
S: 2f50ff739163075d0130c00585651fe3e662c95f redis-node-4:7004
   replicates be8a95aa6a990f3e49941f69a54a6ab15f45ae97
S: fef29933d05f333faa408e1de56ba65cec6d1ad6 redis-node-5:7005
   replicates bf0793efc7edda100644f22de8b9b91d748fe89f
S: 7dbdb670c7a9d32ea5f370d9a13f8d644240aa42 redis-node-6:7006
   replicates 7f643a7dcb15db689c1a66a9f7e3c18c20a1a68f
>>> Nodes configuration updated
>>> Assign a different config epoch to each node
>>> Sending CLUSTER MEET messages to join the cluster
Waiting for the cluster to join
...
>>> Performing Cluster Check (using node redis-node-1:7001)
M: bf0793efc7edda100644f22de8b9b91d748fe89f redis-node-1:7001
   slots:[0-5460] (5461 slots) master
   1 additional replica(s)
M: be8a95aa6a990f3e49941f69a54a6ab15f45ae97 172.19.0.5:7003
   slots:[10923-16383] (5461 slots) master
   1 additional replica(s)
S: 7dbdb670c7a9d32ea5f370d9a13f8d644240aa42 172.19.0.4:7006
   slots: (0 slots) slave
   replicates 7f643a7dcb15db689c1a66a9f7e3c18c20a1a68f
S: 2f50ff739163075d0130c00585651fe3e662c95f 172.19.0.3:7004
   slots: (0 slots) slave
   replicates be8a95aa6a990f3e49941f69a54a6ab15f45ae97
M: 7f643a7dcb15db689c1a66a9f7e3c18c20a1a68f 172.19.0.2:7002
   slots:[5461-10922] (5462 slots) master
   1 additional replica(s)
S: fef29933d05f333faa408e1de56ba65cec6d1ad6 172.19.0.6:7005
   slots: (0 slots) slave
   replicates bf0793efc7edda100644f22de8b9b91d748fe89f
[OK] All nodes agree about slots configuration.
>>> Check for open slots...
>>> Check slots coverage...
[OK] All 16384 slots covered.
```