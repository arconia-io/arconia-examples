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
	void recommendationsComeFromReadersOfTheSameBooks() {
		createBook("The Hobbit", "J.R.R. Tolkien");
		createBook("Northern Lights", "Philip Pullman");
		createBook("The Subtle Knife", "Philip Pullman");
		createBook("Emma", "Jane Austen");

		addToRead("isabella", "The Hobbit");
		addToRead("bjorn", "The Hobbit");
		addToRead("bjorn", "Northern Lights");
		addToRead("bjorn", "The Subtle Knife");
		addToRead("daniel", "The Hobbit");
		addToRead("daniel", "The Subtle Knife");
		addToRead("emma", "Emma");

		// Two readers of The Hobbit read The Subtle Knife, and one read Northern Lights. None of them read Emma.
		assertThat(getRecommendations("isabella")).extracting(Book::title)
			.containsExactly("The Subtle Knife", "Northern Lights");
		assertThat(getRecommendations("emma")).isEmpty();
	}

	@Test
	void missingBookCannotBeRead() {
		restTestClient.post().uri("/readers/isabella/books")
			.body(new ReadBook("Unknown"))
			.exchange()
			.expectStatus().isNotFound();
	}

	@Test
	void bookWithoutTitleIsNotCreated() {
		restTestClient.post().uri("/books")
			.body(new NewBook("", "J.R.R. Tolkien"))
			.exchange()
			.expectStatus().isBadRequest();
	}

	private void createBook(String title, String author) {
		restTestClient.post().uri("/books")
			.body(new NewBook(title, author))
			.exchange()
			.expectStatus().isCreated();
	}

	private void addToRead(String reader, String title) {
		restTestClient.post().uri("/readers/{reader}/books", reader)
			.body(new ReadBook(title))
			.exchange()
			.expectStatus().isOk();
	}

	private List<Book> getRecommendations(String reader) {
		return restTestClient.get().uri("/readers/{reader}/recommendations", reader)
			.exchange()
			.expectStatus().isOk()
			.expectBody(new ParameterizedTypeReference<List<Book>>() {})
			.returnResult().getResponseBody();
	}

}
