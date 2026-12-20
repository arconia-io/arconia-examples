package io.arconia.demo;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import io.awspring.cloud.sqs.annotation.SqsListener;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.stereotype.Component;

@Component
class DustReadingListener {

	private static final Logger logger = LoggerFactory.getLogger(DustReadingListener.class);

	private final List<DustReading> observedReadings = new CopyOnWriteArrayList<>();

	@SqsListener("dust-readings")
	void onDustReading(DustReading reading) {
		logger.info("Dust reading observed in {} by {}: {}", reading.location(), reading.observer(), reading.event());
		observedReadings.add(reading);
	}

	List<DustReading> getObservedReadings() {
		return List.copyOf(observedReadings);
	}

}
