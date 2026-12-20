package io.arconia.demo;

import java.util.UUID;

record Order(UUID id, String isbn, int quantity, Status status) {

	enum Status { ACCEPTED, DISPATCHED, REJECTED }

	static Order accept(String isbn, int quantity) {
		return new Order(UUID.randomUUID(), isbn, quantity, Status.ACCEPTED);
	}

	Order withStatus(Status status) {
		return new Order(id, isbn, quantity, status);
	}

}
