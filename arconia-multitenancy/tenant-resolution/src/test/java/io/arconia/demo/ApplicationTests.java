package io.arconia.demo;

import java.util.List;
import java.util.function.Consumer;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpHeaders;
import org.springframework.test.web.servlet.client.RestTestClient;

import static org.assertj.core.api.Assertions.assertThat;

// With MockMvc, the tests can call any host name without resolving it.
@AutoConfigureMockMvc
@AutoConfigureRestTestClient
@SpringBootTest
class ApplicationTests {

	@Autowired
	private RestTestClient restTestClient;

	@Test
	void tenantFromHeader() {
		assertTenant("dukes", "/tenant", headers -> headers.set("X-TenantId", "dukes"));
	}

	@Test
	void tenantFromCookie() {
		restTestClient.get().uri("/tenant").cookie("TENANT-ID", "dukes")
			.exchange()
			.expectStatus().isOk()
			.expectBody(String.class).isEqualTo("dukes");
	}

	@Test
	void tenantFromSubdomain() {
		assertTenant("dukes", "http://dukes.localhost/tenant", _ -> {});
	}

	@Test
	void subdomainTakesPrecedenceOverHeader() {
		assertTenant("dukes", "http://dukes.localhost/tenant", headers -> headers.set("X-TenantId", "beans"));
	}

	@Test
	void eachTenantGetsItsOwnBooks() {
		assertThat(getBooks("dukes")).extracting(Book::title).containsExactly("The Hobbit", "The Lord of the Rings");
		assertThat(getBooks("beans")).extracting(Book::title).containsExactly("The Iliad");
	}

	@Test
	void requestWithoutTenantIsRejected() {
		restTestClient.get().uri("/books")
			.exchange()
			.expectStatus().isBadRequest();
	}

	@Test
	void requestWithConflictingTenantsIsRejected() {
		restTestClient.get().uri("/books").header("X-TenantId", "dukes", "beans")
			.exchange()
			.expectStatus().isBadRequest();
	}

	private void assertTenant(String tenant, String uri, Consumer<HttpHeaders> headers) {
		restTestClient.get().uri(uri).headers(headers)
			.exchange()
			.expectStatus().isOk()
			.expectBody(String.class).isEqualTo(tenant);
	}

	private List<Book> getBooks(String tenant) {
		return restTestClient.get().uri("/books").header("X-TenantId", tenant)
			.exchange()
			.expectStatus().isOk()
			.expectBody(new ParameterizedTypeReference<List<Book>>() {})
			.returnResult().getResponseBody();
	}

}
