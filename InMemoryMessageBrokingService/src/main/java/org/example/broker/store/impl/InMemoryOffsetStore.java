package org.example.broker.store.impl;

import org.example.broker.model.GroupTopicPartition;
import org.example.broker.store.OffsetStore;

import java.util.concurrent.ConcurrentHashMap;

public class InMemoryOffsetStore implements OffsetStore {
    private final ConcurrentHashMap<GroupTopicPartition, Long> offsets = new ConcurrentHashMap<>();

    @Override
    public void commit(String groupId, String topic, int partitionId, long offset) {
        offsets.put(new GroupTopicPartition(groupId, topic, partitionId), offset);
    }

    @Override
    public long getCommittedOffset(String groupId, String topic, int partitionId) {
        return offsets.getOrDefault(new GroupTopicPartition(groupId, topic, partitionId), -1L);
    }
}
