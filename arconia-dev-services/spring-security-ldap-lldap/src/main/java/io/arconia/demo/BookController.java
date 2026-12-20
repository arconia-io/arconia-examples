package io.arconia.demo;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.Map;
import java.util.concurrent.ConcurrentSkipListMap;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

// Who can call each endpoint is defined in SecurityConfiguration.
@RestController
@RequestMapping("/books")
class BookController {

	private static final Logger logger = LoggerFactory.getLogger(BookController.class);

	private static final Map<String, Integer> STOCK = Map.of("9780547928227", 10, "9780140275360", 2);

	// In memory, to keep the example about security.
	private final Map<String, Book> books = new ConcurrentSkipListMap<>(Map.of(
		"9780547928227", new Book("9780547928227", "The Hobbit", new BigDecimal("15.00")),
		"9780140275360", new Book("9780140275360", "The Iliad", new BigDecimal("12.50"))));

	@GetMapping
	Collection<Book> getBooks() {
		return books.values();
	}

	@GetMapping("/{isbn}/stock")
	ResponseEntity<Stock> getStock(@PathVariable String isbn) {
		return ResponseEntity.ofNullable(STOCK.containsKey(isbn) ? new Stock(isbn, STOCK.get(isbn)) : null);
	}

	@PutMapping("/{isbn}/price")
	ResponseEntity<Book> changePrice(@PathVariable String isbn, @Valid @RequestBody NewPrice newPrice, Authentication user) {
		Book book = books.computeIfPresent(isbn, (_, existing) -> new Book(isbn, existing.title(), newPrice.price()));
		if (book != null) {
			logger.info("{} changed the price of '{}' to {}", user.getName(), book.title(), book.price());
		}
		return ResponseEntity.ofNullable(book);
	}

}

record Stock(String isbn, int copies) {}

record NewPrice(@NotNull @Positive BigDecimal price) {}
