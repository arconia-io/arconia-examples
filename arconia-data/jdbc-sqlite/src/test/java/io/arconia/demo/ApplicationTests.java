package io.arconia.demo;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.aot.hint.MemberCategory;
import org.springframework.aot.hint.annotation.RegisterReflection;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.servlet.client.RestTestClient;

import static org.assertj.core.api.Assertions.assertThat;

@AutoConfigureRestTestClient
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
// Needed by @Sql in native tests: Spring calls getDataSource() through reflection.
@RegisterReflection(classes = DataSourceTransactionManager.class,
		memberCategories = MemberCategory.INVOKE_PUBLIC_METHODS)
@Sql(scripts = "/data.sql")
class ApplicationTests {

	@Autowired
	private RestTestClient restTestClient;

	@Test
	void readBooks() {
		assertThat(getBooks("/books")).isNotEmpty();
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

	@Test
	void searchBooksByTitleAndAuthor() {
		assertThat(getBooks("/books/search?query={query}", "hobbit")).extracting(Book::title).contains("The Hobbit");
		assertThat(getBooks("/books/search?query={query}", "tolkien")).extracting(Book::title)
			.contains("The Hobbit", "The Silmarillion");
		assertThat(getBooks("/books/search?query={query}", "no \"such\" book")).isEmpty();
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
