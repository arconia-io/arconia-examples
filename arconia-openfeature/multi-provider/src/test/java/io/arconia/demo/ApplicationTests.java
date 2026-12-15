package io.arconia.demo;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpStatus;
import org.springframework.test.web.servlet.client.RestTestClient;

import static org.assertj.core.api.Assertions.assertThat;

@AutoConfigureRestTestClient
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
class ApplicationTests {

	@Autowired
	private RestTestClient restTestClient;

	@Test
	void bannerComesFromUnleashWhichTakesPrecedence() {
		restTestClient.get().uri("/banner")
			.exchange()
			.expectStatus().isOk()
			.expectBody(String.class).isEqualTo("Autumn sale: 20% off every book");
	}

	@Test
	void pageSizeComesFromThePropertiesSinceUnleashDoesNotKnowIt() {
		restTestClient.get().uri("/books")
			.exchange()
			.expectStatus().isOk()
			.expectBody(new ParameterizedTypeReference<List<Book>>() {})
			.value(books -> assertThat(books).hasSize(3));
	}

	@Test
	void featureThatIsOnIsAvailable() {
		restTestClient.get().uri("/books/recommendations")
			.exchange()
			.expectStatus().isOk();
	}

	@Test
	void featureThatIsOffInUnleashIsNotFoundAlthoughOnInTheProperties() {
		restTestClient.get().uri("/books/audiobooks")
			.exchange()
			.expectStatus().isEqualTo(HttpStatus.NOT_FOUND);
	}

	@Test
	void featureIsOnOnlyForSomeRegions() {
		restTestClient.get().uri("/books/9780547928227/preview?region=dk")
			.exchange()
			.expectStatus().isOk();
		restTestClient.get().uri("/books/9780547928227/preview?region=it")
			.exchange()
			.expectStatus().isEqualTo(HttpStatus.NOT_FOUND);
	}

	@Test
	void eachChainedProviderIsPartOfTheHealth() {
		restTestClient.get().uri("/actuator/health/openfeature")
			.exchange()
			.expectStatus().isOk()
			.expectBody(String.class)
			.value(body -> assertThat(body).contains("\"status\":\"UP\"", "\"unleash\":\"READY\"", "\"properties\":\"READY\""));
	}

}
