package io.arconia.demo;

import java.time.Duration;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.test.web.servlet.client.RestTestClient;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

@AutoConfigureRestTestClient
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
class ApplicationTests {

	@Autowired
	private RestTestClient restTestClient;

	@Test
	void createAndReadBook() {
		Book createdBook = restTestClient.post().uri("/books")
			.body(new NewBook("The Subtle Knife"))
			.exchange()
			.expectStatus().isCreated()
			.expectBody(Book.class)
			.returnResult().getResponseBody();
		assertThat(createdBook).isNotNull();

		restTestClient.get().uri("/books/{id}", createdBook.getId())
			.exchange()
			.expectStatus().isOk()
			.expectBody(Book.class)
			.value(book -> assertThat(book.getTitle()).isEqualTo("The Subtle Knife"));

		restTestClient.get().uri("/books")
			.exchange()
			.expectStatus().isOk()
			.expectBody(new ParameterizedTypeReference<List<Book>>() {})
			.value(books -> assertThat(books).extracting(Book::getTitle).contains("The Subtle Knife"));
	}

	@Test
	void missingBookIsNotFound() {
		restTestClient.get().uri("/books/unknown")
			.exchange()
			.expectStatus().isNotFound();
	}

	@Test
	void dustReadingIsReceivedFromTheQueue() {
		var reading = new DustReading("dust.surge", "svalbard", "lord_asriel");

		restTestClient.post().uri("/dust-readings")
			.body(reading)
			.exchange()
			.expectStatus().isAccepted();

		await().atMost(Duration.ofSeconds(10)).untilAsserted(() ->
			restTestClient.get().uri("/dust-readings")
				.exchange()
				.expectStatus().isOk()
				.expectBody(new ParameterizedTypeReference<List<DustReading>>() {})
				.value(readings -> assertThat(readings).contains(reading)));
	}

	@Test
	void storeAndReadScroll() {
		var scroll = new Scroll("panserbjorn-dust", "Panserbjørne armor gathers Dust.");

		restTestClient.post().uri("/scrolls")
			.body(scroll)
			.exchange()
			.expectStatus().isCreated();

		restTestClient.get().uri("/scrolls/{name}", scroll.name())
			.exchange()
			.expectStatus().isOk()
			.expectBody(Scroll.class).isEqualTo(scroll);

		restTestClient.get().uri("/scrolls")
			.exchange()
			.expectStatus().isOk()
			.expectBody(new ParameterizedTypeReference<List<String>>() {})
			.value(names -> assertThat(names).contains(scroll.name()));
	}

	@Test
	void missingScrollIsNotFound() {
		restTestClient.get().uri("/scrolls/unknown")
			.exchange()
			.expectStatus().isNotFound();
	}

}
