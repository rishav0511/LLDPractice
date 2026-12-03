## Kafka-like Pub/Sub LLD Plan (Interview Style)

### 1) Clarify requirements first
1. **Functional**
   - Create topic with `N` partitions
   - Publishers publish messages to a topic (key-based or round-robin partitioning)
   - Consumers read messages from assigned partitions
   - Track consumer-group offsets (commit + fetch)
   - Replay from old offsets
2. **Non-functional**
   - Ordering guaranteed **within a partition**
   - At-least-once delivery (base version)
   - Horizontal scalability via partitions
   - Fault tolerance (basic in-memory first; extensible to persistent)
3. **Out of scope for v1**
   - Replication leader/follower, rebalancing across nodes, exactly-once semantics

### 2) Core entities to model
- `Message` (id, key, payload, timestamp, offset)
- `Topic` (name, partitions)
- `Partition` (partitionId, append-only log of messages, nextOffset)
- `Producer` (publish API)
- `Consumer` (poll API)
- `ConsumerGroup` (groupId, topic subscriptions, partition assignments)
- `OffsetManager` (groupId + topic + partition -> committed offset)
- `Broker` (or `PubSubSystem`) orchestrating all operations

### 3) Interfaces first
- `TopicManager` -> create/get topic
- `PartitionStrategy` -> choose partition (round-robin / hash by key)
- `MessageStore` -> append/read by offset
- `OffsetStore` -> commit/get offsets
- `BrokerService` -> publish, subscribe, poll, commit

### 4) Data structures
- `Map<String, Topic>` for topic registry
- `List<Partition>` inside each topic
- `List<Message>` per partition as append-only log
- `Map<GroupTopicPartition, Long>` for committed offsets
- Optional `ReadWriteLock` per partition for concurrent producer/consumer safety

### 5) API surface
- `createTopic(topicName, partitionCount)`
- `publish(topicName, key, payload) -> MessageMetadata(topic, partition, offset)`
- `subscribe(groupId, consumerId, topicName)`
- `poll(groupId, consumerId, topicName, maxMessages) -> List<Message>`
- `commit(groupId, topicName, partition, offset)`
- `getCommittedOffset(groupId, topicName, partition)`

### 6) Execution flow
1. Producer sends message
2. Broker picks partition via strategy
3. Partition appends message with incremental offset
4. Consumer polls assigned partitions from `committedOffset + 1`
5. Consumer processes and commits offset
6. On restart, consumer resumes from committed offset

### 7) Incremental implementation plan
1. Implement core models: `Message`, `Partition`, `Topic`
2. Implement `InMemoryMessageStore` + append/read
3. Implement `InMemoryOffsetStore`
4. Implement `BrokerService` publish/poll/commit
5. Add partition strategy (round-robin + key-hash)
6. Add consumer-group partition assignment (simple static)
7. Add thread safety + basic tests/simulation
8. Add extension hooks (persistence, retries, DLQ)

### 8) Interview talking points
- **Ordering**: only guaranteed per partition
- **Parallelism**: more partitions => more consumer concurrency
- **Delivery semantics**: at-least-once via commit-after-processing
- **Tradeoff**: duplicate processing possible on crash before commit
- **Scale path**: replace in-memory stores with disk/distributed log
