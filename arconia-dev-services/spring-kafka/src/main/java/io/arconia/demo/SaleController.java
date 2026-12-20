package io.arconia.demo;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

import org.springframework.http.HttpStatus;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
class SaleController {

	private final KafkaTemplate<String, BookSold> kafkaTemplate;

	SaleController(KafkaTemplate<String, BookSold> kafkaTemplate) {
		this.kafkaTemplate = kafkaTemplate;
	}

	// With the ISBN as the key, the sales of the same book stay in order.
	@PostMapping("/sales")
	@ResponseStatus(HttpStatus.ACCEPTED)
	void sellBook(@Valid @RequestBody NewSale sale) {
		kafkaTemplate.send(KafkaConfiguration.SALES_TOPIC, sale.isbn(), new BookSold(sale.isbn(), sale.quantity()));
	}

}

record NewSale(@NotBlank String isbn, @Positive int quantity) {}
