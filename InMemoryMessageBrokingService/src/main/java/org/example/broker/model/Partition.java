package org.example.broker.model;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.locks.ReentrantReadWriteLock;

public class Partition {
    private final int id;
    private final List<Message> messages;
    private final ReentrantReadWriteLock lock;
    private long nextOffset;

    public Partition(int id) {
        this.id = id;
        this.messages = new ArrayList<>();
        this.lock = new ReentrantReadWriteLock();
        this.nextOffset = 0L;
    }

    public int id() {
        return id;
    }

    public Message append(String key, String payload) {
        // Single writer per partition preserves strict in-partition ordering of offsets.
        lock.writeLock().lock();
        try {
            Message message = new Message(UUID.randomUUID(), key, payload, Instant.now(), nextOffset++);
            messages.add(message);
            return message;
        } finally {
            lock.writeLock().unlock();
        }
    }

    public List<Message> readFrom(long offsetInclusive, int maxMessages) {
        // Multiple consumers can read concurrently while writes are blocked for consistent snapshots.
        lock.readLock().lock();
        try {
            if (maxMessages <= 0 || offsetInclusive < 0 || messages.isEmpty()) {
                return List.of();
            }
            if (offsetInclusive >= messages.size()) {
                return List.of();
            }
            int from = (int) offsetInclusive;
            int to = Math.min(messages.size(), from + maxMessages);
            return List.copyOf(messages.subList(from, to));
        } finally {
            lock.readLock().unlock();
        }
    }
}
