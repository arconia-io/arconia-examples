package io.arconia.demo;

import java.math.BigDecimal;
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
		Book createdBook = createBook(new NewBook("The Iliad", "Homer", new BigDecimal("12.50")));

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
			.body(new NewBook(null, "Homer", new BigDecimal("12.50")))
			.exchange()
			.expectStatus().isBadRequest();
	}

	@Test
	void databaseKeepsThePriceHistory() {
		Book book = createBook(new NewBook("The Hobbit", "J.R.R. Tolkien", new BigDecimal("20.00")));

		restTestClient.put().uri("/books/{id}/price", book.getId())
			.body(new NewPrice(new BigDecimal("15.00")))
			.exchange()
			.expectStatus().isOk()
			.expectBody(Book.class)
			.value(updated -> assertThat(updated.getPrice()).isEqualByComparingTo("15.00"));

		restTestClient.get().uri("/books/{id}/prices", book.getId())
			.exchange()
			.expectStatus().isOk()
			.expectBody(new ParameterizedTypeReference<List<PricePeriod>>() {})
			.value(prices -> {
				assertThat(prices).extracting(PricePeriod::price)
					.containsExactly(new BigDecimal("20.00"), new BigDecimal("15.00"));
				assertThat(prices.getFirst().validUntil()).isEqualTo(prices.getLast().validFrom());
				assertThat(prices.getLast().validUntil()).isNull();
			});
	}

	@Test
	void priceOfMissingBookIsNotFound() {
		restTestClient.put().uri("/books/999999/price")
			.body(new NewPrice(new BigDecimal("15.00")))
			.exchange()
			.expectStatus().isNotFound();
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
