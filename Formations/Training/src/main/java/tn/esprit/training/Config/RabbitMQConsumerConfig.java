package tn.esprit.training.Config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConsumerConfig {

    public static final String EXCHANGE = "avis.exchange";
    public static final String QUEUE_BAD_REVIEW = "bad.review.queue";
    public static final String ROUTING_KEY_BAD_REVIEW = "bad.review.routing.key";

    @Bean
    public Queue badReviewQueue() {
        return new Queue(QUEUE_BAD_REVIEW, true);
    }

    @Bean
    public DirectExchange exchange() {
        return new DirectExchange(EXCHANGE);
    }

    @Bean
    public Binding bindingBadReview(Queue badReviewQueue, DirectExchange exchange) {
        return BindingBuilder.bind(badReviewQueue).to(exchange).with(ROUTING_KEY_BAD_REVIEW);
    }

    @Bean
    @SuppressWarnings("deprecation")
    public Jackson2JsonMessageConverter messageConverter() {
        return new Jackson2JsonMessageConverter();
    }
}
