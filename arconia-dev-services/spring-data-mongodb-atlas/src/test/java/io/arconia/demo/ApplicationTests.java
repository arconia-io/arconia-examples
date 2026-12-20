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
		Book createdBook = createBook(new NewBook("The Iliad", "Homer", "The wrath of Achilles during the Trojan War"));

		restTestClient.get().uri("/books/{id}", createdBook.id())
			.exchange()
			.expectStatus().isOk()
			.expectBody(Book.class)
			.value(book -> assertThat(book.title()).isEqualTo("The Iliad"));
	}

	@Test
	void missingBookIsNotFound() {
		restTestClient.get().uri("/books/unknown")
			.exchange()
			.expectStatus().isNotFound();
	}

	@Test
	void bookWithoutTitleIsRejected() {
		restTestClient.post().uri("/books")
			.body(new NewBook(null, "Homer", "The wrath of Achilles during the Trojan War"))
			.exchange()
			.expectStatus().isBadRequest();
	}

	@Test
	void searchBooksByMeaning() {
		createBook(new NewBook("The Hobbit", "J.R.R. Tolkien", "A dragon guards a treasure inside a mountain"));
		createBook(new NewBook("Moby-Dick", "Herman Melville", "A captain sails the ocean to hunt a white whale"));

		// The vector search index of MongoDB Atlas is updated shortly after the data.
		await().atMost(Duration.ofSeconds(30)).untilAsserted(() ->
			restTestClient.get().uri("/books/search?query={query}", "adventures at sea")
				.exchange()
				.expectStatus().isOk()
				.expectBody(new ParameterizedTypeReference<List<BookMatch>>() {})
				.value(matches -> {
					assertThat(matches).extracting(BookMatch::title).contains("The Hobbit");
					assertThat(matches.getFirst().title()).isEqualTo("Moby-Dick");
				}));
	}

	private Book createBook(NewBook newBook) {
		Book book = restTestClient.post().uri("/books")
			.body(newBook)
			.exchange()
			.expectStatus().isCreated()
			.expectBody(Book.class)
			.returnResult().getResponseBody();
		assertThat(book).isNotNull();
		return book;
	}

}
