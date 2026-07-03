package kg.agro.events;

import java.time.Instant;
import java.util.Map;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import kg.agro.config.RabbitConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class AgroEventPublisher {
    public static final String KAFKA_TOPIC = "agrokg.events";
    private static final Logger log = LoggerFactory.getLogger(AgroEventPublisher.class);

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final RabbitTemplate rabbitTemplate;
    private final ObjectMapper objectMapper;

    public AgroEventPublisher(KafkaTemplate<String, String> kafkaTemplate, RabbitTemplate rabbitTemplate,
                              ObjectMapper objectMapper) {
        this.kafkaTemplate = kafkaTemplate;
        this.rabbitTemplate = rabbitTemplate;
        this.objectMapper = objectMapper;
    }

    public void publish(String type, Object payload) {
        String message = toJson(type, payload);
        try {
            kafkaTemplate.send(KAFKA_TOPIC, type, message);
        } catch (RuntimeException ex) {
            log.warn("Kafka publish failed for event type {}", type, ex);
        }

        try {
            rabbitTemplate.convertAndSend(RabbitConfig.AGRO_EXCHANGE, RabbitConfig.ALERT_ROUTING_KEY, message);
        } catch (RuntimeException ex) {
            log.warn("RabbitMQ publish failed for event type {}", type, ex);
        }
    }

    private String toJson(String type, Object payload) {
        try {
            return objectMapper.writeValueAsString(Map.of(
                    "type", type,
                    "occurredAt", Instant.now().toString(),
                    "payload", payload
            ));
        } catch (JsonProcessingException ex) {
            throw new IllegalStateException("Cannot serialize event", ex);
        }
    }
}
