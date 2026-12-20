package io.arconia.demo;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.cache.CacheManager;
import org.springframework.test.web.servlet.client.RestTestClient;

import io.arconia.dev.ui.api.DevUiModule;
import io.arconia.dev.ui.api.Status;
import io.arconia.dev.ui.api.TablePage;
import io.arconia.dev.ui.api.TableRow;

import static org.assertj.core.api.Assertions.assertThat;

@AutoConfigureRestTestClient
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
class ApplicationTests {

	@Autowired
	private RestTestClient restTestClient;

	@Autowired
	private CacheManager cacheManager;

	@Autowired
	private DevUiModule bookshopModule;

	@Autowired
	private TablePage booksPage;

	@Test
	void bookIsCached() {
		restTestClient.get().uri("/books/9780547928227")
			.exchange()
			.expectStatus().isOk()
			.expectBody()
			.jsonPath("$.title").isEqualTo("The Hobbit");

		assertThat(cacheManager.getCache("books").get("9780547928227")).isNotNull();
	}

	@Test
	void missingBookIsNotFound() {
		restTestClient.get().uri("/books/unknown")
			.exchange()
			.expectStatus().isNotFound();
	}

	@Test
	void bookOutOfStockCannotBeBought() {
		buy("9780547928227", 50).expectStatus().isEqualTo(409);
	}

	@Test
	void busyDayIsSimulatedFromTheDevUi() {
		bookshopModule.getActions().get("restock-all").run();
		assertThat(bookshopModule.getStatus().get()).isEqualTo(Status.success("In stock"));

		bookshopModule.getActions().get("simulate").run();
		assertThat(bookshopModule.getStatus().get()).isEqualTo(Status.warning("Low stock"));
		TablePage purchasesPage = (TablePage) bookshopModule.getPages().getFirst().page();
		assertThat(purchasesPage.getRows().get()).hasSizeGreaterThanOrEqualTo(3);

		List<TableRow> books = booksPage.getRows().get();
		assertThat(books).hasSize(3);
		books.forEach(book -> booksPage.getActions().get("restock").perform(book.getId(), ""));
		assertThat(bookshopModule.getStatus().get()).isEqualTo(Status.success("In stock"));
	}

	private RestTestClient.ResponseSpec buy(String isbn, int quantity) {
		return restTestClient.post().uri("/books/{isbn}/purchases", isbn)
			.body(new NewPurchase(quantity))
			.exchange();
	}

}
