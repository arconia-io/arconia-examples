package io.arconia.demo;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.test.web.servlet.client.RestTestClient;

@AutoConfigureRestTestClient
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
class ApplicationTests {

	@Autowired
	private RestTestClient restTestClient;

	@Test
	void eachTenantGetsItsOwnShop() {
		assertShop(new Shop("dukes", "Dukes Books", "EUR"));
		assertShop(new Shop("beans", "Beans & Books", "DKK"));
	}

	@Test
	void unknownAndDisabledTenantsAreRejectedInTheSameWay() {
		for (String tenant : List.of("unknown", "pixie")) {
			restTestClient.get().uri("/shop").header("X-TenantId", tenant)
				.exchange()
				.expectStatus().isBadRequest()
				.expectBody()
				.jsonPath("$.detail").isEqualTo("The resolved tenant is invalid or disabled");
		}
	}

	@Test
	void invalidTenantIdentifierIsRejected() {
		restTestClient.get().uri("/shop").header("X-TenantId", "ban@na")
			.exchange()
			.expectStatus().isBadRequest();
	}

	@Test
	void requestWithoutTenantIsRejected() {
		restTestClient.get().uri("/shop")
			.exchange()
			.expectStatus().isBadRequest();
	}

	@Test
	void tenantsAreListedByTheActuator() {
		restTestClient.get().uri("/actuator/tenants")
			.exchange()
			.expectStatus().isOk()
			.expectBody()
			.jsonPath("$.tenants.length()").isEqualTo(3);
	}

	private void assertShop(Shop shop) {
		restTestClient.get().uri("/shop").header("X-TenantId", shop.tenant())
			.exchange()
			.expectStatus().isOk()
			.expectBody(Shop.class).isEqualTo(shop);
	}

}
