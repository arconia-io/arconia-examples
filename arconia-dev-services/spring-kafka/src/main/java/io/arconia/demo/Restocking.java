package io.arconia.demo;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

// Reads the same events as the bestsellers. It's in another consumer group, so each group gets all of them.
@RestController
class Restocking {

	private static final Logger logger = LoggerFactory.getLogger(Restocking.class);

	private final List<BookSold> restockedSales = new CopyOnWriteArrayList<>();

	@GetMapping("/restocked")
	List<BookSold> getRestockedSales() {
		return restockedSales;
	}

	// Copies must not be ordered twice. After a restart, the group continues from where it left off.
	@KafkaListener(topics = KafkaConfiguration.SALES_TOPIC, groupId = "restocking")
	void onBookSold(BookSold sale) {
		logger.info("Ordering {} copies of book {} from the publisher", sale.quantity(), sale.isbn());
		restockedSales.add(sale);
	}

}
