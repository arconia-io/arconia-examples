package io.arconia.demo;

import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
class BookController {

	private final BookRepository bookRepository;

	BookController(BookRepository bookRepository) {
		this.bookRepository = bookRepository;
	}

	@GetMapping("/books")
	List<Book> getBooks() {
		return bookRepository.findAll();
	}

	@PostMapping("/books")
	@ResponseStatus(HttpStatus.CREATED)
	Book createBook(@Valid @RequestBody NewBook book) {
		return bookRepository.save(new Book(book.title(), book.author()));
	}

	@PostMapping("/readers/{reader}/books")
	ResponseEntity<Book> addToRead(@PathVariable String reader, @Valid @RequestBody ReadBook book) {
		return ResponseEntity.of(bookRepository.addToRead(reader, book.title()));
	}

	@GetMapping("/readers/{reader}/recommendations")
	List<Book> getRecommendations(@PathVariable String reader) {
		return bookRepository.findRecommendations(reader);
	}

}

record NewBook(@NotBlank String title, @NotBlank String author) {}

record ReadBook(@NotBlank String title) {}
