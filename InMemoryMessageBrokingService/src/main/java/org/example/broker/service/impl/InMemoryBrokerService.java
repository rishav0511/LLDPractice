package org.example.broker.service.impl;

import org.example.broker.assignment.ConsumerGroupAssignmentStore;
import org.example.broker.model.Message;
import org.example.broker.model.MessageBatch;
import org.example.broker.model.MessageMetadata;
import org.example.broker.model.Topic;
import org.example.broker.service.BrokerService;
import org.example.broker.store.MessageStore;
import org.example.broker.store.OffsetStore;
import org.example.broker.store.TopicStore;
import org.example.broker.strategy.PartitionStrategy;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class InMemoryBrokerService implements BrokerService {
    private final TopicStore topicStore;
    private final MessageStore messageStore;
    private final OffsetStore offsetStore;
    private final ConsumerGroupAssignmentStore assignmentStore;
    private final PartitionStrategy partitionStrategy;

    public InMemoryBrokerService(
            TopicStore topicStore,
            MessageStore messageStore,
            OffsetStore offsetStore,
            ConsumerGroupAssignmentStore assignmentStore,
            PartitionStrategy partitionStrategy
    ) {
        this.topicStore = topicStore;
        this.messageStore = messageStore;
        this.offsetStore = offsetStore;
        this.assignmentStore = assignmentStore;
        this.partitionStrategy = partitionStrategy;
    }

    @Override
    public void createTopic(String topicName, int partitionCount) {
        topicStore.createTopic(topicName, partitionCount);
    }

    @Override
    public MessageMetadata publish(String topicName, String key, String payload) {
        Topic topic = topicStore.getTopic(topicName)
                .orElseThrow(() -> new IllegalArgumentException("Topic does not exist: " + topicName));
        // Partition strategy is pluggable so we can switch between throughput-focused and key-affinity routing.
        int partitionId = partitionStrategy.choosePartition(topic, key);
        Message message = messageStore.append(topicName, partitionId, key, payload);
        return new MessageMetadata(topicName, partitionId, message.offset());
    }

    @Override
    public void subscribe(String groupId, String consumerId, String topicName) {
        Topic topic = topicStore.getTopic(topicName)
                .orElseThrow(() -> new IllegalArgumentException("Topic does not exist: " + topicName));
        assignmentStore.subscribe(groupId, consumerId, topicName, topic.partitionCount());
    }

    @Override
    public List<MessageBatch> poll(String groupId, String consumerId, String topicName, int maxMessagesPerPartition) {
        Set<Integer> partitions = assignmentStore.getAssignedPartitions(groupId, consumerId, topicName);
        List<MessageBatch> output = new ArrayList<>();
        for (int partitionId : partitions) {
            long committedOffset = offsetStore.getCommittedOffset(groupId, topicName, partitionId);
            // Read starts after the committed offset to support replay and at-least-once delivery.
            long nextOffset = committedOffset + 1;
            List<Message> messages = messageStore.readFrom(topicName, partitionId, nextOffset, maxMessagesPerPartition);
            if (!messages.isEmpty()) {
                output.add(new MessageBatch(partitionId, messages));
            }
        }
        return output;
    }

    @Override
    public void commit(String groupId, String topicName, int partitionId, long offset) {
        // Offsets advance only on explicit commit; crashes before commit can re-deliver messages by design.
        offsetStore.commit(groupId, topicName, partitionId, offset);
    }

    @Override
    public long getCommittedOffset(String groupId, String topicName, int partitionId) {
        return offsetStore.getCommittedOffset(groupId, topicName, partitionId);
    }
}
