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
		Book createdBook = createBook(new NewBook("The Iliad", "Homer"));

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
			.body(new NewBook(null, "Homer"))
			.exchange()
			.expectStatus().isBadRequest();
	}

	@Test
	void reviewsDecideTheTopRatedBooks() {
		Book hobbit = createBook(new NewBook("The Hobbit", "J.R.R. Tolkien"));
		Book emma = createBook(new NewBook("Emma", "Jane Austen"));
		addReview(hobbit, new Review("isabella", 5, "Couldn't put it down"));
		addReview(hobbit, new Review("bjorn", 4, "Too many songs"));
		addReview(emma, new Review("bjorn", 3, null));

		restTestClient.get().uri("/books/top-rated")
			.exchange()
			.expectStatus().isOk()
			.expectBody(new ParameterizedTypeReference<List<BookRating>>() {})
			.isEqualTo(List.of(new BookRating("The Hobbit", 4.5, 2), new BookRating("Emma", 3, 1)));
	}

	@Test
	void reviewIsValidated() {
		Book book = createBook(new NewBook("The Odyssey", "Homer"));
		restTestClient.post().uri("/books/{id}/reviews", book.id())
			.body(new Review("isabella", 6, null))
			.exchange()
			.expectStatus().isBadRequest();
		restTestClient.post().uri("/books/unknown/reviews")
			.body(new Review("isabella", 5, null))
			.exchange()
			.expectStatus().isNotFound();
	}

	private void addReview(Book book, Review review) {
		restTestClient.post().uri("/books/{id}/reviews", book.id())
			.body(review)
			.exchange()
			.expectStatus().isNoContent();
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
