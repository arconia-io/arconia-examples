package io.arconia.demo;

import java.time.Duration;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.test.web.servlet.client.RestTestClient;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

@AutoConfigureRestTestClient
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
class ApplicationTests {

	@Autowired
	private RestTestClient restTestClient;

	@Test
	void orderIsDispatched() {
		Order order = placeOrder("9780547928227", 3);

		assertThat(order.status()).isEqualTo(Order.Status.ACCEPTED);
		awaitStatus(order, Order.Status.DISPATCHED);
	}

	@Test
	void orderWithoutEnoughStockIsRejected() {
		Order order = placeOrder("9780140275360", 50);

		awaitStatus(order, Order.Status.REJECTED);
	}

	@Test
	void invalidOrderIsNotAccepted() {
		restTestClient.post().uri("/orders")
			.body(new NewOrder("9780547928227", 0))
			.exchange()
			.expectStatus().isBadRequest();
	}

	@Test
	void missingOrderIsNotFound() {
		restTestClient.get().uri("/orders/{id}", UUID.randomUUID())
			.exchange()
			.expectStatus().isNotFound();
	}

	private Order placeOrder(String isbn, int quantity) {
		Order order = restTestClient.post().uri("/orders")
			.body(new NewOrder(isbn, quantity))
			.exchange()
			.expectStatus().isAccepted()
			.expectBody(Order.class)
			.returnResult().getResponseBody();
		assertThat(order).isNotNull();
		return order;
	}

	private void awaitStatus(Order order, Order.Status status) {
		await().atMost(Duration.ofSeconds(10)).untilAsserted(() ->
			restTestClient.get().uri("/orders/{id}", order.id())
				.exchange()
				.expectStatus().isOk()
				.expectBody(Order.class)
				.value(found -> assertThat(found.status()).isEqualTo(status)));
	}

}
