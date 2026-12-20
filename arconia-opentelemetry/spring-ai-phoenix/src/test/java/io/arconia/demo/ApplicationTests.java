package io.arconia.demo;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.test.web.servlet.client.RestTestClient;

import static org.assertj.core.api.Assertions.assertThat;

@AutoConfigureRestTestClient
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
class ApplicationTests {

	@Autowired
	private RestTestClient restTestClient;

	@Autowired
	private BookTools bookTools;

	@Test
	void searchBooksByMeaning() {
		restTestClient.get().uri("/books/search?query={query}", "adventures at sea")
			.exchange()
			.expectStatus().isOk()
			.expectBody(new ParameterizedTypeReference<List<String>>() {})
			.value(titles -> assertThat(titles).hasSize(2).first().isEqualTo("Moby-Dick"));
	}

	@Test
	void toolsReadTheCatalog() {
		assertThat(bookTools.findBooksByAuthor("pullman")).extracting(Book::title)
			.containsExactly("Northern Lights", "The Subtle Knife");
		assertThat(bookTools.getCopiesLeft("The Hobbit")).isEqualTo(7);
		assertThat(bookTools.getCopiesLeft("Unknown")).isZero();
	}

}
