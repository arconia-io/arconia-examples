package io.arconia.demo;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.observation.Observation;
import io.micrometer.observation.ObservationRegistry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.stereotype.Service;

// Instrumented with the Micrometer APIs, programmatically.
@Service
class OrderService {

	private static final Logger logger = LoggerFactory.getLogger(OrderService.class);

	private static final Map<String, Book> BOOKS = Map.of(
		"9780547928227", new Book("9780547928227", "The Hobbit", "fantasy", 10),
		"9780140275360", new Book("9780140275360", "The Iliad", "epic", 2));

	private final Warehouse warehouse;
	private final Courier courier;
	private final ObservationRegistry observationRegistry;
	private final MeterRegistry meterRegistry;

	OrderService(Warehouse warehouse, Courier courier, ObservationRegistry observationRegistry, MeterRegistry meterRegistry) {
		this.warehouse = warehouse;
		this.courier = courier;
		this.observationRegistry = observationRegistry;
		this.meterRegistry = meterRegistry;
	}

	Optional<Order> placeOrder(String isbn, int quantity) {
		return Optional.ofNullable(BOOKS.get(isbn)).map(book -> placeOrder(book, quantity));
	}

	// An observation results in both a span and a timer. The spans of the warehouse and the courier are its children.
	private Order placeOrder(Book book, int quantity) {
		return Observation.createNotStarted("bookshop.order", observationRegistry)
			.contextualName("place order")
			.lowCardinalityKeyValue("genre", book.genre())
			.highCardinalityKeyValue("isbn", book.isbn())
			.observe(() -> {
				var order = new Order(UUID.randomUUID(), book.title(), quantity);
				warehouse.pack(order, book);
				courier.collect(order);
				countSoldBooks(book, quantity);
				logger.info("Order {} placed for {} copies of '{}'", order.id(), quantity, book.title());
				return order;
			});
	}

	// The meter registry is for metrics with nothing to time or trace.
	private void countSoldBooks(Book book, int quantity) {
		Counter.builder("bookshop.books.sold")
			.description("Number of books sold")
			.baseUnit("books")
			.tag("genre", book.genre())
			.register(meterRegistry)
			.increment(quantity);
	}

}
