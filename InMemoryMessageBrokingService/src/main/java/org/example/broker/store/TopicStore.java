package org.example.broker.store;

import org.example.broker.model.Topic;

import java.util.Optional;

public interface TopicStore {
    Topic createTopic(String name, int partitionCount);

    Optional<Topic> getTopic(String name);
}
