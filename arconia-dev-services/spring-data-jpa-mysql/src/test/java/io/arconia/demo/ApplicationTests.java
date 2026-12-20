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

	@Test
	void createAndReadBook() {
		Book createdBook = createBook(new NewBook("The Iliad", "Homer", "The wrath of Achilles during the Trojan War"));

		restTestClient.get().uri("/books/{id}", createdBook.getId())
			.exchange()
			.expectStatus().isOk()
			.expectBody(Book.class)
			.value(book -> assertThat(book.getTitle()).isEqualTo("The Iliad"));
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
			.body(new NewBook(null, "Homer", "The wrath of Achilles during the Trojan War"))
			.exchange()
			.expectStatus().isBadRequest();
	}

	@Test
	void searchBooksByTitleAndDescription() {
		createBook(new NewBook("The Hobbit", "J.R.R. Tolkien", "Bilbo joins thirteen dwarves to win back a treasure from a dragon"));
		createBook(new NewBook("Emma", "Jane Austen", "A young woman plays matchmaker in her village"));

		assertThat(getBooks("/books/search?query={query}", "dragon treasure")).extracting(Book::getTitle).containsExactly("The Hobbit");
		assertThat(getBooks("/books/search?query={query}", "submarine")).isEmpty();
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

	private List<Book> getBooks(String uri, Object... variables) {
		return restTestClient.get().uri(uri, variables)
			.exchange()
			.expectStatus().isOk()
			.expectBody(new ParameterizedTypeReference<List<Book>>() {})
			.returnResult().getResponseBody();
	}

}
