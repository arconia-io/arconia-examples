package io.arconia.demo;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.test.web.servlet.client.RestTestClient;

/**
 * The same flags with the providers in the opposite order: the properties override Unleash.
 */
@AutoConfigureRestTestClient
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT,
	properties = "arconia.openfeature.provider=properties,unleash")
class PropertiesFirstTests {

	@Autowired
	private RestTestClient restTestClient;

	@Test
	void featureThatIsOnInThePropertiesIsAvailableAlthoughOffInUnleash() {
		restTestClient.get().uri("/books/audiobooks")
			.exchange()
			.expectStatus().isOk();
	}

	@Test
	void bannerComesFromThePropertiesWhichTakePrecedence() {
		restTestClient.get().uri("/banner")
			.exchange()
			.expectStatus().isOk()
			.expectBody(String.class).isEqualTo("Welcome to the bookshop");
	}

	@Test
	void featureThatIsOnlyDefinedInUnleashIsAvailable() {
		restTestClient.get().uri("/books/recommendations")
			.exchange()
			.expectStatus().isOk();
	}

}
