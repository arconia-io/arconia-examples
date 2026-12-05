package io.arconia.demo;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.servlet.client.RestTestClient;

import static org.assertj.core.api.Assertions.assertThat;

@AutoConfigureRestTestClient
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
@Sql(scripts = "/data.sql")
class ApplicationTests {

	@DynamicPropertySource
	static void sqliteProperties(DynamicPropertyRegistry registry) throws IOException {
		Path databaseFile = Files.createTempDirectory("books").resolve("test.db");
		registry.add("spring.datasource.url", () -> "jdbc:sqlite:" + databaseFile);
	}

	@Autowired
	private RestTestClient restTestClient;

	@Test
	void readBooks() {
		restTestClient
			.get()
			.uri("/books")
			.exchange()
			.expectBody(new ParameterizedTypeReference<List<Book>>() {})
			.value(books -> {
				assertThat(books).isNotEmpty();
			});
	}

	@Test
	void readBookById() {
		var createdBook = restTestClient
			.post()
			.uri("/books")
			.body(new Book(null, "The Iliad"))
			.exchange()
			.expectStatus().isOk()
			.expectBody(Book.class)
			.returnResult().getResponseBody();

		assertThat(createdBook).isNotNull();

		restTestClient
			.get()
			.uri("/books/%s".formatted(createdBook.id()))
			.exchange()
			.expectStatus().isOk()
			.expectBody(Book.class)
			.value(book -> {
				assertThat(book.id()).isEqualTo(createdBook.id());
				assertThat(book.title()).isEqualTo("The Iliad");
			});
	}

	@Test
	void createBook() {
		restTestClient
			.post()
			.uri("/books")
			.body(new Book(null, "De Bello Gallico"))
			.exchange()
			.expectStatus().isOk()
			.expectBody(Book.class)
			.value(book -> {
				assertThat(book.id()).isNotNull();
				assertThat(book.title()).isEqualTo("De Bello Gallico");
			});
	}

}
