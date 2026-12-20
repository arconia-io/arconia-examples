package io.arconia.demo;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Repository;

// In memory, to keep the example about messaging.
@Repository
class OrderRepository {

	private final Map<UUID, Order> orders = new ConcurrentHashMap<>();

	Order save(Order order) {
		orders.put(order.id(), order);
		return order;
	}

	Optional<Order> findById(UUID id) {
		return Optional.ofNullable(orders.get(id));
	}

	void updateStatus(UUID id, Order.Status status) {
		orders.computeIfPresent(id, (_, order) -> order.withStatus(status));
	}

}
