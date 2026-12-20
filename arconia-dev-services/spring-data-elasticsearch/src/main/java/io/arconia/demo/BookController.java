package io.arconia.demo;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/books")
class BookController {

	private final BookRepository bookRepository;
	private final BookSearch bookSearch;

	BookController(BookRepository bookRepository, BookSearch bookSearch) {
		this.bookRepository = bookRepository;
		this.bookSearch = bookSearch;
	}

	@GetMapping("/{id}")
	ResponseEntity<Book> getBookById(@PathVariable String id) {
		return ResponseEntity.of(bookRepository.findById(id));
	}

	@GetMapping("/search")
	SearchResult searchBooks(@RequestParam String query, @RequestParam(required = false) String genre) {
		return bookSearch.search(query, genre);
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	Book createBook(@Valid @RequestBody NewBook book) {
		return bookRepository.save(new Book(null, book.title(), book.author(), book.genre()));
	}

}

record NewBook(@NotBlank String title, @NotBlank String author, @NotBlank String genre) {}
