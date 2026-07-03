package kg.agro.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitConfig {
    public static final String AGRO_EXCHANGE = "agrokg.exchange";
    public static final String ALERT_QUEUE = "agrokg.alerts";
    public static final String ALERT_ROUTING_KEY = "agrokg.alert";

    @Bean
    TopicExchange agroExchange() {
        return new TopicExchange(AGRO_EXCHANGE, true, false);
    }

    @Bean
    Queue alertQueue() {
        return new Queue(ALERT_QUEUE, true);
    }

    @Bean
    Binding alertBinding(Queue alertQueue, TopicExchange agroExchange) {
        return BindingBuilder.bind(alertQueue).to(agroExchange).with(ALERT_ROUTING_KEY);
    }
}
