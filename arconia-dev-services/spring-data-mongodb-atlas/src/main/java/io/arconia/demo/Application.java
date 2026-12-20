package io.arconia.demo;

import java.util.List;
import java.util.Map;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;

import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.annotation.Id;
import org.springframework.data.repository.ListCrudRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@SpringBootApplication
public class Application {

	static void main(String[] args) {
		SpringApplication.run(Application.class, args);
	}

}

record Book(@Id String id, String title, String author, String description) {}

record BookMatch(String id, String title, Double score) {}

record NewBook(@NotBlank String title, @NotBlank String author, @NotBlank String description) {}

interface BookRepository extends ListCrudRepository<Book, String> {}

@Service
class BookService {

	private final BookRepository bookRepository;
	private final VectorStore vectorStore;

	BookService(BookRepository bookRepository, VectorStore vectorStore) {
		this.bookRepository = bookRepository;
		this.vectorStore = vectorStore;
	}

	Book create(NewBook newBook) {
		var book = bookRepository.save(new Book(null, newBook.title(), newBook.author(), newBook.description()));
		vectorStore.add(List.of(new Document(book.description(),
				Map.of("bookId", book.id(), "title", book.title()))));
		return book;
	}

	// Finds the books whose description is closest in meaning to the query, even with no word in common.
	List<BookMatch> search(String query) {
		return vectorStore.similaritySearch(SearchRequest.builder().query(query).topK(3).build()).stream()
			.map(match -> new BookMatch((String) match.getMetadata().get("bookId"),
				(String) match.getMetadata().get("title"), match.getScore()))
			.toList();
	}

}

@RestController
@RequestMapping("/books")
class BookController {

	private final BookRepository bookRepository;
	private final BookService bookService;

	BookController(BookRepository bookRepository, BookService bookService) {
		this.bookRepository = bookRepository;
		this.bookService = bookService;
	}

	@GetMapping
	List<Book> getBooks() {
		return bookRepository.findAll();
	}

	@GetMapping("/{id}")
	ResponseEntity<Book> getBookById(@PathVariable String id) {
		return ResponseEntity.of(bookRepository.findById(id));
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	Book createBook(@Valid @RequestBody NewBook book) {
		return bookService.create(book);
	}

	@GetMapping("/search")
	List<BookMatch> searchBooks(@RequestParam String query) {
		return bookService.search(query);
	}

}
