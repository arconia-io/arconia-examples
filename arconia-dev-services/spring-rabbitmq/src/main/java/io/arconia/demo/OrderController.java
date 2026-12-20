package io.arconia.demo;

import java.util.UUID;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/orders")
class OrderController {

	private final OrderRepository orderRepository;
	private final RabbitTemplate rabbitTemplate;

	OrderController(OrderRepository orderRepository, RabbitTemplate rabbitTemplate) {
		this.orderRepository = orderRepository;
		this.rabbitTemplate = rabbitTemplate;
	}

	// The order is only accepted here. It's dispatched later, when the message is processed.
	@PostMapping
	@ResponseStatus(HttpStatus.ACCEPTED)
	Order placeOrder(@Valid @RequestBody NewOrder newOrder) {
		Order order = orderRepository.save(Order.accept(newOrder.isbn(), newOrder.quantity()));
		rabbitTemplate.convertAndSend(RabbitConfiguration.ORDERS_EXCHANGE, RabbitConfiguration.ORDER_ACCEPTED,
				new OrderAccepted(order.id(), order.isbn(), order.quantity()));
		return order;
	}

	@GetMapping("/{id}")
	ResponseEntity<Order> getOrderById(@PathVariable UUID id) {
		return ResponseEntity.of(orderRepository.findById(id));
	}

}

record NewOrder(@NotBlank String isbn, @Positive int quantity) {}
