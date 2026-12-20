package io.arconia.demo;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
class Bookshop {

	private static final Logger logger = LoggerFactory.getLogger(Bookshop.class);

	static final int MINIMUM_STOCK = 5;
	private static final int FULL_STOCK = 10;

	private final BookRepository bookRepository;
	private final PurchaseRepository purchaseRepository;

	Bookshop(BookRepository bookRepository, PurchaseRepository purchaseRepository) {
		this.bookRepository = bookRepository;
		this.purchaseRepository = purchaseRepository;
	}

	List<Book> getBooks() {
		return bookRepository.findAll();
	}

	@Cacheable(cacheNames = "books", unless = "#result == null")
	public Optional<BookDetails> getBookDetails(String isbn) {
		logger.debug("Book {} is not in the cache, so it's read from the database", isbn);
		return bookRepository.findById(isbn).map(book -> new BookDetails(book.isbn(), book.title(), book.price()));
	}

	@Transactional
	public Optional<Purchase> buy(String isbn, int quantity) {
		return bookRepository.findById(isbn).map(book -> {
			if (quantity > book.stock()) {
				throw new OutOfStockException(book);
			}
			bookRepository.save(book.withStock(book.stock() - quantity));
			logger.info("Sold {} copies of '{}'", quantity, book.title());
			return purchaseRepository.save(new Purchase(null, isbn, quantity, Instant.now()));
		});
	}

	List<Purchase> getPurchases() {
		return purchaseRepository.findAll();
	}

	List<Book> getBooksToRestock() {
		return bookRepository.findWithStockBelow(MINIMUM_STOCK);
	}

	boolean needsRestocking(Book book) {
		return book.stock() < MINIMUM_STOCK;
	}

	@Transactional
	public void restock(String isbn) {
		Book book = bookRepository.findById(isbn)
			.orElseThrow(() -> new IllegalArgumentException("There's no book with ISBN " + isbn));
		bookRepository.save(book.withStock(Math.max(book.stock(), FULL_STOCK)));
		logger.info("Restocked '{}'", book.title());
	}

	@Transactional
	public void restockAll() {
		getBooksToRestock().forEach(book -> restock(book.isbn()));
	}

}

// Stored in the cache, so it must be serializable.
record BookDetails(String isbn, String title, BigDecimal price) implements Serializable {}

class OutOfStockException extends RuntimeException {

	OutOfStockException(Book book) {
		super("Only %d copies left of '%s'".formatted(book.stock(), book.title()));
	}

}
