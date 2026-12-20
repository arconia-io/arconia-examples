package io.arconia.demo;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.test.web.servlet.client.RestTestClient;

// The users are the default ones of the LLDAP Dev Service, each with their username as the password.
@AutoConfigureRestTestClient
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
class ApplicationTests {

	@Autowired
	private RestTestClient restTestClient;

	@Test
	void anyoneCanBrowseTheBooks() {
		restTestClient.get().uri("/books")
			.exchange()
			.expectStatus().isOk()
			.expectBody()
			.jsonPath("$.length()").isEqualTo(2);
	}

	@Test
	void stockRequiresLogin() {
		restTestClient.get().uri("/books/9780547928227/stock")
			.exchange()
			.expectStatus().isUnauthorized();
	}

	@Test
	void wrongPasswordIsRejected() {
		restTestClient.get().uri("/books/9780547928227/stock")
			.headers(headers -> headers.setBasicAuth("bjorn", "wrong"))
			.exchange()
			.expectStatus().isUnauthorized();
	}

	@Test
	void userCanSeeTheStock() {
		restTestClient.get().uri("/books/9780547928227/stock")
			.headers(headers -> headers.setBasicAuth("bjorn", "bjorn"))
			.exchange()
			.expectStatus().isOk()
			.expectBody(Stock.class).isEqualTo(new Stock("9780547928227", 10));
	}

	@Test
	void userCannotChangeThePrice() {
		changePrice("bjorn").expectStatus().isForbidden();
	}

	@Test
	void adminCanChangeThePrice() {
		changePrice("isabella")
			.expectStatus().isOk()
			.expectBody(Book.class)
			.isEqualTo(new Book("9780140275360", "The Iliad", new BigDecimal("9.99")));
	}

	private RestTestClient.ResponseSpec changePrice(String username) {
		return restTestClient.put().uri("/books/9780140275360/price")
			.headers(headers -> headers.setBasicAuth(username, username))
			.body(new NewPrice(new BigDecimal("9.99")))
			.exchange();
	}

}
