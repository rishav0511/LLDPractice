package org.example.broker.strategy;

import org.example.broker.model.Topic;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

public class RoundRobinPartitionStrategy implements PartitionStrategy {
    // Per-topic counter keeps distribution independent across topics.
    private final ConcurrentHashMap<String, AtomicInteger> counters = new ConcurrentHashMap<>();

    @Override
    public int choosePartition(Topic topic, String key) {
        AtomicInteger counter = counters.computeIfAbsent(topic.name(), ignored -> new AtomicInteger(0));
        // Round-robin gives even spread when message key affinity is not required.
        return Math.floorMod(counter.getAndIncrement(), topic.partitionCount());
    }
}
