package org.example.broker.assignment;

import java.util.Set;

public interface ConsumerGroupAssignmentStore {
    void subscribe(String groupId, String consumerId, String topic, int partitionCount);

    Set<Integer> getAssignedPartitions(String groupId, String consumerId, String topic);
}
