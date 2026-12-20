package io.arconia.demo;

import java.io.IOException;
import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/books")
class BookController {

	private final Bookshop bookshop;

	BookController(Bookshop bookshop) {
		this.bookshop = bookshop;
	}

	@GetMapping
	List<Book> getBooks() {
		return bookshop.getBooks();
	}

	@GetMapping("/{isbn}")
	ResponseEntity<BookDetails> getBook(@PathVariable String isbn) {
		return ResponseEntity.of(bookshop.getBookDetails(isbn));
	}

	@PostMapping("/{isbn}/purchases")
	ResponseEntity<Purchase> buyBook(@PathVariable String isbn, @Valid @RequestBody NewPurchase purchase) {
		return ResponseEntity.of(bookshop.buy(isbn, purchase.quantity()));
	}

	// Fails on purpose, to show the error page of the Dev UI.
	@GetMapping("/{isbn}/preview")
	String previewBook(@PathVariable String isbn) {
		throw new IllegalStateException("Failed to load the preview of book " + isbn, new IOException("The preview file is missing"));
	}

	@ExceptionHandler
	@ResponseStatus(HttpStatus.CONFLICT)
	String outOfStock(OutOfStockException ex) {
		return ex.getMessage();
	}

}

record NewPurchase(@Positive int quantity) {}
