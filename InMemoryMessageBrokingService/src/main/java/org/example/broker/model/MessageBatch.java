package org.example.broker.model;

import java.util.List;

public record MessageBatch(int partitionId, List<Message> messages) {
}
