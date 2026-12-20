package io.arconia.demo;

import java.util.List;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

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

	// Stored in a column of the native JSON type of Oracle Database.
	@JdbcTypeCode(SqlTypes.JSON)
	private BookDetails details;

	protected Book() {}

	Book(String title, String author, BookDetails details) {
		this.title = title;
		this.author = author;
		this.details = details;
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

	public BookDetails getDetails() {
		return details;
	}

}

record BookDetails(List<String> genres, int pages) {}

record NewBook(@NotBlank String title, @NotBlank String author, @NotNull BookDetails details) {}

interface BookRepository extends ListCrudRepository<Book, Long> {

	@Query(value = """
		SELECT * FROM book
		WHERE JSON_EXISTS(details, '$.genres[*]?(@ == $genre)' PASSING :genre AS "genre")
		ORDER BY title
		""", nativeQuery = true)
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
		return bookRepository.save(new Book(book.title(), book.author(), book.details()));
	}

	@GetMapping("/genres/{genre}")
	List<Book> getBooksByGenre(@PathVariable String genre) {
		return bookRepository.findByGenre(genre);
	}

}
