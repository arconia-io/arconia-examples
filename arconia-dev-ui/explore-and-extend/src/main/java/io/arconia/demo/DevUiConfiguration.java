package io.arconia.demo;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;

import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.arconia.dev.ui.api.ActionItem;
import io.arconia.dev.ui.api.CardItem;
import io.arconia.dev.ui.api.DevUiModule;
import io.arconia.dev.ui.api.InfoItem;
import io.arconia.dev.ui.api.Status;
import io.arconia.dev.ui.api.TableCell;
import io.arconia.dev.ui.api.TablePage;
import io.arconia.dev.ui.api.TableRow;

// Adds the bookshop to the Dev UI. The condition skips this class in the packaged application, where there's no Dev UI.
@Configuration(proxyBeanMethods = false)
@ConditionalOnClass(DevUiModule.class)
class DevUiConfiguration {

	// A page in the navigation. The rows are read again each time the page is loaded.
	@Bean
	TablePage booksPage(Bookshop bookshop) {
		return TablePage.builder()
			.id("books")
			.title("Books")
			.icon("book-open")
			.columns("Book", "Price", "Copies left", "Copies sold", "Status", "Action")
			.filterColumn("Status")
			.rows(() -> {
				Map<String, Integer> copiesSold = copiesSold(bookshop);
				return bookshop.getBooks().stream()
					.map(book -> bookRow(book, copiesSold.getOrDefault(book.isbn(), 0), bookshop.needsRestocking(book)))
					.toList();
			})
			.action("restock", (isbn, _) -> bookshop.restock(isbn))
			.build();
	}

	private static TableRow bookRow(Book book, int copiesSold, boolean needsRestocking) {
		return TableRow.builder()
			.id(book.isbn())
			.cells(List.of(
				TableCell.link(book.title(), "/books/" + book.isbn()),
				TableCell.text(book.price().toString()),
				TableCell.text(String.valueOf(book.stock())),
				TableCell.text(String.valueOf(copiesSold)),
				TableCell.status(needsRestocking ? Status.warning("Low stock") : Status.success("In stock")),
				needsRestocking ? TableCell.button("restock", "Restock") : TableCell.text("")))
			.details(List.of(InfoItem.code("ISBN", book.isbn())))
			.build();
	}

	// A card on the Modules page, with a page of its own.
	@Bean
	DevUiModule bookshopModule(Bookshop bookshop) {
		return DevUiModule.builder()
			.id("bookshop")
			.title("Bookshop")
			.description("How the sales are going, and whether there are enough copies of each book.")
			.icon("store")
			// The first card: the one of Spring Boot has order -100, and the others 0.
			.order(-200)
			.status(() -> bookshop.getBooksToRestock().isEmpty() ? Status.success("In stock") : Status.warning("Low stock"))
			.items(() -> cardItems(bookshop))
			.page(purchasesPage(bookshop), () -> bookshop.getPurchases().size())
			.action("simulate", () -> simulateBusyDay(bookshop))
			.action("restock-all", bookshop::restockAll)
			.build();
	}

	private static List<CardItem> cardItems(Bookshop bookshop) {
		Map<String, Integer> copiesSold = copiesSold(bookshop);
		List<CardItem> items = new ArrayList<>();
		items.add(InfoItem.of("Copies sold", String.valueOf(copiesSold.values().stream().mapToInt(Integer::intValue).sum())));
		copiesSold.entrySet().stream()
			.max(Map.Entry.comparingByValue())
			.ifPresent(bestseller -> items.add(InfoItem.of("Bestseller", titles(bookshop).get(bestseller.getKey()))));
		items.add(ActionItem.builder().label("Simulate a busy day").icon("shopping-cart").action("simulate")
			.message("The customers are gone. Check which books are left.").build());
		// Only offered when there's something to restock.
		if (!bookshop.getBooksToRestock().isEmpty()) {
			items.add(ActionItem.builder().label("Restock all").icon("package-plus").action("restock-all")
				.message("All the books are in stock").build());
		}
		return items;
	}

	// Not a bean, since it's listed on the card of the module and not in the navigation.
	private static TablePage purchasesPage(Bookshop bookshop) {
		return TablePage.builder()
			.id("purchases")
			.title("Purchases")
			.icon("receipt")
			.columns("Book", "Copies", "Date")
			.filterColumn("Book")
			.rows(() -> {
				Map<String, String> titles = titles(bookshop);
				return bookshop.getPurchases().stream()
					.map(purchase -> TableRow.builder()
						.id(purchase.id().toString())
						.cells(titles.get(purchase.isbn()), String.valueOf(purchase.quantity()), purchase.purchasedAt().toString())
						.build())
					.toList();
			})
			.build();
	}

	// Customers buy some copies of each book until few are left, which is handy to have data to work with.
	private static void simulateBusyDay(Bookshop bookshop) {
		for (Book book : bookshop.getBooks()) {
			int copiesLeft = book.stock();
			while (copiesLeft >= Bookshop.MINIMUM_STOCK) {
				int quantity = ThreadLocalRandom.current().nextInt(1, 4);
				bookshop.buy(book.isbn(), quantity);
				copiesLeft -= quantity;
			}
		}
	}

	private static Map<String, Integer> copiesSold(Bookshop bookshop) {
		return bookshop.getPurchases().stream()
			.collect(Collectors.groupingBy(Purchase::isbn, Collectors.summingInt(Purchase::quantity)));
	}

	private static Map<String, String> titles(Bookshop bookshop) {
		return bookshop.getBooks().stream().collect(Collectors.toMap(Book::isbn, Book::title));
	}

}
