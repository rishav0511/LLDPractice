package org.example.broker.store;

import org.example.broker.model.Message;

import java.util.List;

public interface MessageStore {
    Message append(String topic, int partitionId, String key, String payload);

    List<Message> readFrom(String topic, int partitionId, long offsetInclusive, int maxMessages);
}
