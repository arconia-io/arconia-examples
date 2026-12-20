package io.arconia.demo;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.core.env.Environment;
import org.springframework.test.web.servlet.client.RestTestClient;

import static org.assertj.core.api.Assertions.assertThat;

@AutoConfigureRestTestClient
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
class ApplicationTests {

	@Autowired
	private RestTestClient restTestClient;

	@Autowired
	private Environment environment;

	@Test
	void volumeIsOnlyMountedInDevMode() {
		assertThat(environment.getProperty("arconia.dev.services.postgresql.volumes[0].host-path")).isNull();
	}

	@Test
	void createAndReadBook() {
		Book createdBook = createBook(new NewBook("The Iliad", "Homer"));

		restTestClient.get().uri("/books/{id}", createdBook.id())
			.exchange()
			.expectStatus().isOk()
			.expectBody(Book.class)
			.value(book -> assertThat(book.title()).isEqualTo("The Iliad"));
	}

	@Test
	void missingBookIsNotFound() {
		restTestClient.get().uri("/books/999999")
			.exchange()
			.expectStatus().isNotFound();
	}

	@Test
	void bookWithoutTitleIsRejected() {
		restTestClient.post().uri("/books")
			.body(new NewBook(null, "Homer"))
			.exchange()
			.expectStatus().isBadRequest();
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
