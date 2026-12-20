package io.arconia.demo;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.apache.kafka.common.TopicPartition;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.listener.ConsumerSeekAware;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

// Keeps the list in memory only, since Kafka has all the events needed to build it again.
@RestController
class Bestsellers implements ConsumerSeekAware {

	private final Map<String, Integer> copiesSold = new ConcurrentHashMap<>();

	@GetMapping("/bestsellers")
	List<Bestseller> getBestsellers() {
		return copiesSold.entrySet().stream()
			.map(entry -> new Bestseller(entry.getKey(), entry.getValue()))
			.sorted(Comparator.comparing(Bestseller::copiesSold).reversed())
			.toList();
	}

	@KafkaListener(topics = KafkaConfiguration.SALES_TOPIC, groupId = "bestsellers")
	void onBookSold(BookSold sale) {
		copiesSold.merge(sale.isbn(), sale.quantity(), Integer::sum);
	}

	// Reads the topic from the start each time the application does. This works with a single instance of the
	// application, which gets all the partitions.
	@Override
	public void onPartitionsAssigned(Map<TopicPartition, Long> assignments, ConsumerSeekCallback callback) {
		copiesSold.clear();
		callback.seekToBeginning(assignments.keySet());
	}

}

record Bestseller(String isbn, int copiesSold) {}
