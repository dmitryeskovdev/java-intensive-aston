package com.eskov.service.kafka;

import com.eskov.service.dto.UserEventDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class UserEventProducer {

    private static final Logger log = LoggerFactory.getLogger(UserEventProducer.class);

    private final KafkaTemplate<String, UserEventDto> kafkaTemplate;
    private final String topic;

    public UserEventProducer(KafkaTemplate<String, UserEventDto> kafkaTemplate,
                             @Value("${app.kafka.topic}") String topic) {
        this.kafkaTemplate = kafkaTemplate;
        this.topic = topic;
    }

    public void sendUserEvent(UserEventDto event) {
        log.info("Sending user event to Kafka topic '{}': {}", topic, event);
        kafkaTemplate.send(topic, event.email(), event);
    }
}
