package org.example.broker.service;

import org.example.broker.model.MessageBatch;
import org.example.broker.model.MessageMetadata;

import java.util.List;

public interface BrokerService {
    void createTopic(String topicName, int partitionCount);

    MessageMetadata publish(String topicName, String key, String payload);

    void subscribe(String groupId, String consumerId, String topicName);

    List<MessageBatch> poll(String groupId, String consumerId, String topicName, int maxMessagesPerPartition);

    void commit(String groupId, String topicName, int partitionId, long offset);

    long getCommittedOffset(String groupId, String topicName, int partitionId);
}
