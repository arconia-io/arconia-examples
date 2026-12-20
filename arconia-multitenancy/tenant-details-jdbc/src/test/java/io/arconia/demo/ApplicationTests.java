package io.arconia.demo;

import java.util.List;
import java.util.Map;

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
	void tenantCanBeAddedAndDisabledWhileTheApplicationRuns() {
		var attributes = Map.of("name", "Moomin Books", "currency", "SEK");

		saveTenant("moomin", new TenantRegistration(true, attributes));
		assertShop(new Shop("moomin", "Moomin Books", "SEK"));

		saveTenant("moomin", new TenantRegistration(false, attributes));
		restTestClient.get().uri("/shop").header("X-TenantId", "moomin")
			.exchange()
			.expectStatus().isBadRequest();
	}

	@Test
	void tenantsAreListedByTheActuator() {
		restTestClient.get().uri("/actuator/tenants/pixie")
			.exchange()
			.expectStatus().isOk()
			.expectBody()
			.jsonPath("$.enabled").isEqualTo(false);
	}

	private void saveTenant(String identifier, TenantRegistration registration) {
		restTestClient.put().uri("/admin/tenants/{identifier}", identifier)
			.body(registration)
			.exchange()
			.expectStatus().isNoContent();
	}

	private void assertShop(Shop shop) {
		restTestClient.get().uri("/shop").header("X-TenantId", shop.tenant())
			.exchange()
			.expectStatus().isOk()
			.expectBody(Shop.class).isEqualTo(shop);
	}

}
