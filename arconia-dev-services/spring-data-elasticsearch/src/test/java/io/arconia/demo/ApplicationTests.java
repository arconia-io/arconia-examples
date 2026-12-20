package io.arconia.demo;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.test.web.servlet.client.RestTestClient;

import static org.assertj.core.api.Assertions.assertThat;

@AutoConfigureRestTestClient
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
class ApplicationTests {

	@Autowired
	private RestTestClient restTestClient;

	@Autowired
	private BookRepository bookRepository;

	@BeforeEach
	void createBooks() {
		bookRepository.deleteAll();
		createBook("The Hobbit", "J.R.R. Tolkien", "fantasy");
		createBook("The Lord of the Rings", "J.R.R. Tolkien", "fantasy");
		createBook("Letters from Father Christmas", "J.R.R. Tolkien", "letters");
		createBook("Emma", "Jane Austen", "romance");
	}

	@Test
	void booksAreFoundDespiteTypos() {
		assertThat(search("/books/search?query=hobit").books()).extracting(Book::title).containsExactly("The Hobbit");
		assertThat(search("/books/search?query=tolkein").books()).hasSize(3);
	}

	@Test
	void booksAreCountedAndFilteredByGenre() {
		SearchResult result = search("/books/search?query=tolkien&genre=letters");

		assertThat(result.books()).extracting(Book::title).containsExactly("Letters from Father Christmas");
		assertThat(result.genres()).containsOnlyKeys("fantasy", "letters").containsEntry("fantasy", 2L).containsEntry("letters", 1L);
	}

	@Test
	void missingBookIsNotFound() {
		restTestClient.get().uri("/books/unknown")
			.exchange()
			.expectStatus().isNotFound();
	}

	private SearchResult search(String uri) {
		SearchResult result = restTestClient.get().uri(uri)
			.exchange()
			.expectStatus().isOk()
			.expectBody(SearchResult.class)
			.returnResult().getResponseBody();
		assertThat(result).isNotNull();
		return result;
	}

	private void createBook(String title, String author, String genre) {
		restTestClient.post().uri("/books")
			.body(new NewBook(title, author, genre))
			.exchange()
			.expectStatus().isCreated();
	}

}
