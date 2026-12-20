package io.arconia.demo;

import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.amqp.AmqpRejectAndDontRequeueException;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
class OrderListener {

	private static final Logger logger = LoggerFactory.getLogger(OrderListener.class);

	// How many copies of each book the warehouse can ship per order.
	private static final Map<String, Integer> STOCK = Map.of("9780547928227", 10, "9780140275360", 2);

	private final OrderRepository orderRepository;

	OrderListener(OrderRepository orderRepository) {
		this.orderRepository = orderRepository;
	}

	// RabbitMQ moves a rejected message to the dead-letter queue, instead of delivering it again.
	@RabbitListener(queues = RabbitConfiguration.DISPATCH_QUEUE)
	void dispatch(OrderAccepted order) {
		if (order.quantity() > STOCK.getOrDefault(order.isbn(), 0)) {
			throw new AmqpRejectAndDontRequeueException("Not enough copies of book " + order.isbn());
		}
		logger.info("Dispatching {} copies of book {}", order.quantity(), order.isbn());
		orderRepository.updateStatus(order.orderId(), Order.Status.DISPATCHED);
	}

	@RabbitListener(queues = RabbitConfiguration.REJECTED_QUEUE)
	void reject(OrderAccepted order) {
		logger.info("Rejecting the order for {} copies of book {}", order.quantity(), order.isbn());
		orderRepository.updateStatus(order.orderId(), Order.Status.REJECTED);
	}

}
