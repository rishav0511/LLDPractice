package org.example.broker.model;

public record MessageMetadata(String topic, int partitionId, long offset) {
}
