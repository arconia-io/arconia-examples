package io.arconia.demo;

import io.micrometer.observation.annotation.Observed;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.stereotype.Component;

// Instrumented with the Micrometer APIs, declaratively.
@Component
class Courier {

	private static final Logger logger = LoggerFactory.getLogger(Courier.class);

	@Observed(name = "bookshop.collection", contextualName = "collect order", lowCardinalityKeyValues = { "courier", "owl" })
	void collect(Order order) {
		logger.info("Order {} collected", order.id());
	}

}
