package io.arconia.demo;

import io.micrometer.core.instrument.MeterRegistry;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.test.web.servlet.client.RestTestClient;

import static org.assertj.core.api.Assertions.assertThat;

@AutoConfigureRestTestClient
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
class ApplicationTests {

	@Autowired
	private RestTestClient restTestClient;

	@Autowired
	private MeterRegistry meterRegistry;

	@Test
	void placedOrderIsMeasured() {
		placeOrder("9780547928227", 2).expectStatus().isCreated();

		assertThat(meterRegistry.get("bookshop.order").tag("genre", "fantasy").timer().count()).isEqualTo(1);
		assertThat(meterRegistry.get("bookshop.books.sold").tag("genre", "fantasy").counter().count()).isEqualTo(2);
		assertThat(meterRegistry.get("bookshop.collection").tag("courier", "owl").timer().count()).isEqualTo(1);
	}

	@Test
	void failedOrderIsMeasuredWithItsError() {
		placeOrder("9780140275360", 50).expectStatus().isEqualTo(409);

		assertThat(meterRegistry.get("bookshop.order")
			.tag("genre", "epic")
			.tag("error", "OutOfStockException")
			.timer().count()).isEqualTo(1);
	}

	@Test
	void orderForMissingBookIsNotFound() {
		placeOrder("0000000000000", 1).expectStatus().isNotFound();
	}

	private RestTestClient.ResponseSpec placeOrder(String isbn, int quantity) {
		return restTestClient.post().uri("/orders").body(new NewOrder(isbn, quantity)).exchange();
	}

}
