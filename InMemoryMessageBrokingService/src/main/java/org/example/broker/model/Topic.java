package org.example.broker.model;

import java.util.ArrayList;
import java.util.List;

public class Topic {
    private final String name;
    private final List<Partition> partitions;

    public Topic(String name, int partitionCount) {
        if (partitionCount <= 0) {
            throw new IllegalArgumentException("Partition count must be > 0");
        }
        this.name = name;
        this.partitions = new ArrayList<>(partitionCount);
        for (int i = 0; i < partitionCount; i++) {
            partitions.add(new Partition(i));
        }
    }

    public String name() {
        return name;
    }

    public List<Partition> partitions() {
        return List.copyOf(partitions);
    }

    public Partition partition(int partitionId) {
        if (partitionId < 0 || partitionId >= partitions.size()) {
            throw new IllegalArgumentException("Invalid partition id: " + partitionId);
        }
        return partitions.get(partitionId);
    }

    public int partitionCount() {
        return partitions.size();
    }
}
