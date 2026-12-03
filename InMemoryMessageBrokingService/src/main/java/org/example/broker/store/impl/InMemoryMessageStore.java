package org.example.broker.store.impl;

import org.example.broker.model.Message;
import org.example.broker.model.Partition;
import org.example.broker.model.Topic;
import org.example.broker.store.MessageStore;
import org.example.broker.store.TopicStore;

import java.util.List;

public class InMemoryMessageStore implements MessageStore {
    private final TopicStore topicStore;

    public InMemoryMessageStore(TopicStore topicStore) {
        this.topicStore = topicStore;
    }

    @Override
    public Message append(String topic, int partitionId, String key, String payload) {
        Topic topicModel = topicStore.getTopic(topic)
                .orElseThrow(() -> new IllegalArgumentException("Topic does not exist: " + topic));
        Partition partition = topicModel.partition(partitionId);
        return partition.append(key, payload);
    }

    @Override
    public List<Message> readFrom(String topic, int partitionId, long offsetInclusive, int maxMessages) {
        Topic topicModel = topicStore.getTopic(topic)
                .orElseThrow(() -> new IllegalArgumentException("Topic does not exist: " + topic));
        Partition partition = topicModel.partition(partitionId);
        return partition.readFrom(offsetInclusive, maxMessages);
    }
}
