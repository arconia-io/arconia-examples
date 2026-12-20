package io.arconia.demo;

import tools.jackson.databind.json.JsonMapper;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration(proxyBeanMethods = false)
class RabbitConfiguration {

	static final String ORDERS_EXCHANGE = "orders";
	static final String ORDER_ACCEPTED = "order.accepted";
	static final String DISPATCH_QUEUE = "orders.dispatch";
	static final String REJECTED_QUEUE = "orders.rejected";

	@Bean
	TopicExchange ordersExchange() {
		return new TopicExchange(ORDERS_EXCHANGE);
	}

	// The default exchange, whose name is empty, routes a rejected message to the queue named by the routing key.
	@Bean
	Queue dispatchQueue() {
		return QueueBuilder.durable(DISPATCH_QUEUE).quorum()
			.deadLetterExchange("")
			.deadLetterRoutingKey(REJECTED_QUEUE)
			.build();
	}

	@Bean
	Queue rejectedQueue() {
		return QueueBuilder.durable(REJECTED_QUEUE).quorum().build();
	}

	@Bean
	Binding dispatchBinding(Queue dispatchQueue, TopicExchange ordersExchange) {
		return BindingBuilder.bind(dispatchQueue).to(ordersExchange).with(ORDER_ACCEPTED);
	}

	// Spring Boot uses it both to send and to receive messages.
	@Bean
	JacksonJsonMessageConverter messageConverter(JsonMapper jsonMapper) {
		return new JacksonJsonMessageConverter(jsonMapper);
	}

}
