package org.example.broker.strategy;

import org.example.broker.model.Topic;

public class HashPartitionStrategy implements PartitionStrategy {
    @Override
    public int choosePartition(Topic topic, String key) {
        if (key == null || key.isBlank()) {
            throw new IllegalArgumentException("Key is required for hash partitioning");
        }
        // Same key always maps to same partition, preserving per-key ordering.
        return Math.floorMod(key.hashCode(), topic.partitionCount());
    }
}
