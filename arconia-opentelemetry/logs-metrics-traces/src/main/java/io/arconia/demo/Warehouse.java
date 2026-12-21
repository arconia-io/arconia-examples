package io.arconia.demo;

import io.opentelemetry.api.OpenTelemetry;
import io.opentelemetry.api.common.AttributeKey;
import io.opentelemetry.api.common.Attributes;
import io.opentelemetry.api.metrics.LongCounter;
import io.opentelemetry.api.trace.Span;
import io.opentelemetry.api.trace.StatusCode;
import io.opentelemetry.api.trace.Tracer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.stereotype.Component;

// Instrumented with the OpenTelemetry APIs, programmatically.
@Component
class Warehouse {

	private static final Logger logger = LoggerFactory.getLogger(Warehouse.class);

	private final Tracer tracer;
	private final LongCounter missingBooks;

	// Arconia configures the OpenTelemetry bean. The name passed to it is the instrumentation scope,
	// which tells what part of the application the telemetry comes from.
	Warehouse(OpenTelemetry openTelemetry) {
		this.tracer = openTelemetry.getTracer(Warehouse.class.getName());
		this.missingBooks = openTelemetry.getMeter(Warehouse.class.getName())
			.counterBuilder("bookshop.books.missing")
			.setDescription("Number of books ordered but not in stock")
			.setUnit("{book}")
			.build();
	}

	void pack(Order order, Book book) {
		Span span = tracer.spanBuilder("pack order")
			.setAttribute("bookshop.order.id", order.id().toString())
			.setAttribute("bookshop.order.quantity", order.quantity())
			.startSpan();
		try (var _ = span.makeCurrent()) {
			checkStock(order, book);
			logger.info("Order {} packed", order.id());
		}
		catch (RuntimeException ex) {
			span.setStatus(StatusCode.ERROR, ex.getMessage());
			throw ex;
		}
		finally {
			span.end();
		}
	}

	private void checkStock(Order order, Book book) {
		int missing = order.quantity() - book.stock();
		if (missing > 0) {
			missingBooks.add(missing, Attributes.of(AttributeKey.stringKey("genre"), book.genre()));
			logger.warn("{} copies of '{}' are missing to pack order {}", missing, book.title(), order.id());
			throw new OutOfStockException(book);
		}
	}

}
