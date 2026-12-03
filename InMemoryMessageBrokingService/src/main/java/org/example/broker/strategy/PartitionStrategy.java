package org.example.broker.strategy;

import org.example.broker.model.Topic;

public interface PartitionStrategy {
    int choosePartition(Topic topic, String key);
}
