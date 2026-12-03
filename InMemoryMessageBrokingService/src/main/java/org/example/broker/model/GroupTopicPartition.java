package org.example.broker.model;

public record GroupTopicPartition(String groupId, String topic, int partitionId) {
}
