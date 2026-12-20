package io.arconia.demo;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
class OrderController {

	private final OrderService orderService;

	OrderController(OrderService orderService) {
		this.orderService = orderService;
	}

	@PostMapping("/orders")
	ResponseEntity<Order> placeOrder(@Valid @RequestBody NewOrder newOrder) {
		return orderService.placeOrder(newOrder.isbn(), newOrder.quantity())
			.map(order -> ResponseEntity.status(HttpStatus.CREATED).body(order))
			.orElseGet(() -> ResponseEntity.notFound().build());
	}

	@ExceptionHandler
	@ResponseStatus(HttpStatus.CONFLICT)
	String outOfStock(OutOfStockException ex) {
		return ex.getMessage();
	}

}

record NewOrder(@NotBlank String isbn, @Positive int quantity) {}
