package org.example.broker.store.impl;

import org.example.broker.model.Topic;
import org.example.broker.store.TopicStore;

import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public class InMemoryTopicStore implements TopicStore {
    private final ConcurrentHashMap<String, Topic> topics = new ConcurrentHashMap<>();

    @Override
    public Topic createTopic(String name, int partitionCount) {
        return topics.compute(name, (key, existing) -> {
            if (existing != null) {
                throw new IllegalArgumentException("Topic already exists: " + name);
            }
            return new Topic(name, partitionCount);
        });
    }

    @Override
    public Optional<Topic> getTopic(String name) {
        return Optional.ofNullable(topics.get(name));
    }
}
