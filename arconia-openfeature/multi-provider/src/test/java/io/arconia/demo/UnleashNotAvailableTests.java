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

/**
 * Nothing answers at the URL of Unleash: the application starts, and the properties serve their flags.
 */
@AutoConfigureRestTestClient
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT, properties = {
	"arconia.dev.services.unleash.enabled=false",
	"arconia.openfeature.unleash.url=http://localhost:1/api"
})
class UnleashNotAvailableTests {

	@Autowired
	private RestTestClient restTestClient;

	@Test
	void flagsDefinedInThePropertiesKeepTheirValues() {
		restTestClient.get().uri("/banner")
			.exchange()
			.expectStatus().isOk()
			.expectBody(String.class).isEqualTo("Welcome to the bookshop");
		restTestClient.get().uri("/books")
			.exchange()
			.expectStatus().isOk()
			.expectBody(new ParameterizedTypeReference<List<Book>>() {})
			.value(books -> assertThat(books).hasSize(3));
	}

	@Test
	void featureThatIsOnlyDefinedInUnleashIsNotFound() {
		restTestClient.get().uri("/books/recommendations")
			.exchange()
			.expectStatus().isEqualTo(HttpStatus.NOT_FOUND);
	}

	@Test
	void healthReportsTheStateOfEachProvider() {
		restTestClient.get().uri("/actuator/health/openfeature")
			.exchange()
			.expectStatus().isEqualTo(HttpStatus.SERVICE_UNAVAILABLE)
			.expectBody(String.class)
			.value(body -> assertThat(body).contains("\"status\":\"DOWN\"", "\"unleash\":\"ERROR\"", "\"properties\":\"READY\""));
	}

}
