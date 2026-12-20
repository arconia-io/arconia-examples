package io.arconia.demo;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/dust-readings")
class DustReadingController {

	private final DustReadingProducer producer;
	private final DustReadingListener listener;

	DustReadingController(DustReadingProducer producer, DustReadingListener listener) {
		this.producer = producer;
		this.listener = listener;
	}

	@PostMapping
	@ResponseStatus(HttpStatus.ACCEPTED)
	void sendDustReading(@RequestBody DustReading reading) {
		producer.send(reading);
	}

	// The readings received from the queue, which arrive shortly after they are sent.
	@GetMapping
	List<DustReading> getObservedReadings() {
		return listener.getObservedReadings();
	}

}
