package io.arconia.demo;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.http.HttpStatus;
import org.springframework.test.web.servlet.client.RestTestClient;

@AutoConfigureRestTestClient
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
class ApplicationTests {

	@Autowired
	private RestTestClient restTestClient;

	@Test
	void bannerDependsOnTheTenant() {
		restTestClient.get().uri("/banner").header("X-TenantId", "zeppelin")
			.exchange()
			.expectStatus().isOk()
			.expectBody(String.class).isEqualTo("Autumn sale: 20% off every book");
		restTestClient.get().uri("/banner").header("X-TenantId", "pixie")
			.exchange()
			.expectStatus().isOk()
			.expectBody(String.class).isEqualTo("Welcome to the bookshop");
	}

	@Test
	void featureIsOnlyAvailableToSomeTenants() {
		restTestClient.get().uri("/books/recommendations").header("X-TenantId", "acme")
			.exchange()
			.expectStatus().isOk();
		restTestClient.get().uri("/books/recommendations").header("X-TenantId", "zeppelin")
			.exchange()
			.expectStatus().isEqualTo(HttpStatus.NOT_FOUND);
	}

}
