package com.example.bookshop;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.test.web.servlet.client.RestTestClient;

import static org.assertj.core.api.Assertions.assertThat;

@AutoConfigureRestTestClient
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
class BookshopApplicationTests {

	@Autowired
	private RestTestClient restTestClient;

	@Test
	void addAndGetBook() {
		Book book = restTestClient.post().uri("/books")
			.body(new Book(null, "The Decameron", "Giovanni Boccaccio"))
			.exchange()
			.expectStatus().isCreated()
			.expectBody(Book.class)
			.returnResult().getResponseBody();

		assertThat(book).isNotNull();
		assertThat(book.id()).isNotNull();

		restTestClient.get().uri("/books/{id}", book.id())
			.exchange()
			.expectStatus().isOk()
			.expectBody(Book.class)
			.isEqualTo(book);
	}

	@Test
	void missingBookIsNotFound() {
		restTestClient.get().uri("/books/999")
			.exchange()
			.expectStatus().isNotFound();
	}

}
