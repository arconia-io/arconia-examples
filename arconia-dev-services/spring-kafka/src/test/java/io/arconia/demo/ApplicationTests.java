package io.arconia.demo;

import java.time.Duration;
import java.util.List;

import org.awaitility.core.ThrowingRunnable;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.kafka.config.KafkaListenerEndpointRegistry;
import org.springframework.test.web.servlet.client.RestTestClient;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

@AutoConfigureRestTestClient
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
class ApplicationTests {

	@Autowired
	private RestTestClient restTestClient;

	@Autowired
	private KafkaListenerEndpointRegistry listeners;

	@Test
	void saleIsReceivedByBothConsumerGroups() {
		sell("9780547928227", 2);
		sell("9780547928227", 3);

		awaitUntilAsserted(() -> {
			assertThat(getBestsellers()).contains(new Bestseller("9780547928227", 5));
			assertThat(getRestockedSales()).containsSubsequence(
					new BookSold("9780547928227", 2), new BookSold("9780547928227", 3));
		});
	}

	@Test
	void onlyTheBestsellersReadTheEventsAgainAfterRestarting() {
		sell("9780140275360", 4);
		awaitUntilAsserted(() -> {
			assertThat(getBestsellers()).contains(new Bestseller("9780140275360", 4));
			assertThat(getRestockedSales()).contains(new BookSold("9780140275360", 4));
		});

		listeners.stop();
		listeners.start();
		sell("9780140275360", 1);

		awaitUntilAsserted(() -> {
			assertThat(getBestsellers()).contains(new Bestseller("9780140275360", 5));
			assertThat(getRestockedSales()).contains(new BookSold("9780140275360", 1));
		});
		assertThat(getRestockedSales()).containsOnlyOnce(new BookSold("9780140275360", 4));
	}

	@Test
	void invalidSaleIsNotAccepted() {
		restTestClient.post().uri("/sales")
			.body(new NewSale("9780547928227", 0))
			.exchange()
			.expectStatus().isBadRequest();
	}

	private void sell(String isbn, int quantity) {
		restTestClient.post().uri("/sales")
			.body(new NewSale(isbn, quantity))
			.exchange()
			.expectStatus().isAccepted();
	}

	private List<Bestseller> getBestsellers() {
		return restTestClient.get().uri("/bestsellers")
			.exchange()
			.expectStatus().isOk()
			.expectBody(new ParameterizedTypeReference<List<Bestseller>>() {})
			.returnResult().getResponseBody();
	}

	private List<BookSold> getRestockedSales() {
		return restTestClient.get().uri("/restocked")
			.exchange()
			.expectStatus().isOk()
			.expectBody(new ParameterizedTypeReference<List<BookSold>>() {})
			.returnResult().getResponseBody();
	}

	private void awaitUntilAsserted(ThrowingRunnable assertion) {
		await().atMost(Duration.ofSeconds(20)).untilAsserted(assertion);
	}

}
