package org.example.broker.assignment;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public class InMemoryConsumerGroupAssignmentStore implements ConsumerGroupAssignmentStore {
    // Keeps membership history per (group, topic) so rebalance can be recomputed deterministically.
    private final Map<String, Map<String, List<String>>> groupTopicConsumers = new ConcurrentHashMap<>();
    // Materialized assignment map gives O(1) lookup on poll path.
    private final Map<String, Map<String, Map<String, Set<Integer>>>> assignments = new ConcurrentHashMap<>();

    @Override
    public synchronized void subscribe(String groupId, String consumerId, String topic, int partitionCount) {
        // synchronize to avoid races between join and rebalance updates.
        groupTopicConsumers
                .computeIfAbsent(groupId, ignored -> new ConcurrentHashMap<>())
                .computeIfAbsent(topic, ignored -> new ArrayList<>());

        List<String> consumers = groupTopicConsumers.get(groupId).get(topic);
        if (!consumers.contains(consumerId)) {
            consumers.add(consumerId);
            // Stable ordering makes assignment repeatable across runs and easier to debug.
            consumers.sort(Comparator.naturalOrder());
        }

        Map<String, Set<Integer>> topicAssignments = assignments
                .computeIfAbsent(groupId, ignored -> new ConcurrentHashMap<>())
                .computeIfAbsent(topic, ignored -> new ConcurrentHashMap<>());

        for (String consumer : consumers) {
            topicAssignments.put(consumer, new LinkedHashSet<>());
        }
        for (int partition = 0; partition < partitionCount; partition++) {
            // Simple modulo assignment is predictable and evenly spreads partitions in-memory.
            int consumerIndex = partition % consumers.size();
            topicAssignments.get(consumers.get(consumerIndex)).add(partition);
        }
    }

    @Override
    public Set<Integer> getAssignedPartitions(String groupId, String consumerId, String topic) {
        return assignments.getOrDefault(groupId, Map.of())
                .getOrDefault(topic, Map.of())
                .getOrDefault(consumerId, Set.of());
    }
}
