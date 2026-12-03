package org.example;

import org.example.broker.assignment.ConsumerGroupAssignmentStore;
import org.example.broker.assignment.InMemoryConsumerGroupAssignmentStore;
import org.example.broker.model.Message;
import org.example.broker.model.MessageBatch;
import org.example.broker.model.MessageMetadata;
import org.example.broker.service.BrokerService;
import org.example.broker.service.impl.InMemoryBrokerService;
import org.example.broker.store.MessageStore;
import org.example.broker.store.OffsetStore;
import org.example.broker.store.TopicStore;
import org.example.broker.store.impl.InMemoryMessageStore;
import org.example.broker.store.impl.InMemoryOffsetStore;
import org.example.broker.store.impl.InMemoryTopicStore;
import org.example.broker.strategy.RoundRobinPartitionStrategy;

import java.util.List;

public class Main {
    public static void main(String[] args) {
        TopicStore topicStore = new InMemoryTopicStore();
        MessageStore messageStore = new InMemoryMessageStore(topicStore);
        OffsetStore offsetStore = new InMemoryOffsetStore();
        ConsumerGroupAssignmentStore assignmentStore = new InMemoryConsumerGroupAssignmentStore();
        BrokerService broker = new InMemoryBrokerService(
                topicStore,
                messageStore,
                offsetStore,
                assignmentStore,
                new RoundRobinPartitionStrategy()
        );

        String topic = "orders";
        String group = "order-processor";
        String consumerA = "consumer-A";
        String consumerB = "consumer-B";

        broker.createTopic(topic, 3);
        broker.subscribe(group, consumerA, topic);
        broker.subscribe(group, consumerB, topic);

        for (int i = 1; i <= 10; i++) {
            MessageMetadata metadata = broker.publish(topic, null, "order-" + i);
            System.out.println("Published: " + metadata);
        }

        consumeAndCommit(broker, group, consumerA, topic);
        consumeAndCommit(broker, group, consumerB, topic);
    }

    private static void consumeAndCommit(
            BrokerService broker,
            String groupId,
            String consumerId,
            String topic
    ) {
        List<MessageBatch> batches = broker.poll(groupId, consumerId, topic, 5);
        System.out.println("Polled for " + consumerId + ":");
        for (MessageBatch batch : batches) {
            for (Message message : batch.messages()) {
                System.out.printf(
                        "  %s partition=%d offset=%d payload=%s%n",
                        consumerId, batch.partitionId(), message.offset(), message.payload()
                );
            }
            long lastOffset = batch.messages().getLast().offset();
            broker.commit(groupId, topic, batch.partitionId(), lastOffset);
        }
    }
}