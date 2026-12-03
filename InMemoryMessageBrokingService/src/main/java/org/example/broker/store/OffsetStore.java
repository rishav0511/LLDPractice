package org.example.broker.store;

public interface OffsetStore {
    void commit(String groupId, String topic, int partitionId, long offset);

    long getCommittedOffset(String groupId, String topic, int partitionId);
}
