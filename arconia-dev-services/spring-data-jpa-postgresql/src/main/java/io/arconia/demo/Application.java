package io.arconia.demo;

import java.util.List;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.ListCrudRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@SpringBootApplication
public class Application {

	static void main(String[] args) {
		SpringApplication.run(Application.class, args);
	}

}

@Entity
class Book {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	private String title;

	private String author;

	// Hibernate maps a list of basic values to a PostgreSQL array.
	private List<String> genres;

	protected Book() {}

	Book(String title, String author, List<String> genres) {
		this.title = title;
		this.author = author;
		this.genres = genres;
	}

	public Long getId() {
		return id;
	}

	public String getTitle() {
		return title;
	}

	public String getAuthor() {
		return author;
	}

	public List<String> getGenres() {
		return genres;
	}

}

record NewBook(@NotBlank String title, @NotBlank String author, @NotNull List<String> genres) {}

interface BookRepository extends ListCrudRepository<Book, Long> {

	@Query("SELECT b FROM Book b WHERE array_contains(b.genres, :genre) ORDER BY b.title")
	List<Book> findByGenre(String genre);

}

@RestController
@RequestMapping("/books")
class BookController {

	private final BookRepository bookRepository;

	BookController(BookRepository bookRepository) {
		this.bookRepository = bookRepository;
	}

	@GetMapping
	List<Book> getBooks() {
		return bookRepository.findAll();
	}

	@GetMapping("/{id}")
	ResponseEntity<Book> getBookById(@PathVariable Long id) {
		return ResponseEntity.of(bookRepository.findById(id));
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	Book createBook(@Valid @RequestBody NewBook book) {
		return bookRepository.save(new Book(book.title(), book.author(), book.genres()));
	}

	@GetMapping("/genres/{genre}")
	List<Book> getBooksByGenre(@PathVariable String genre) {
		return bookRepository.findByGenre(genre);
	}

}
