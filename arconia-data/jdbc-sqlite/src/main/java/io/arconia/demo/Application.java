package io.arconia.demo;

import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.data.annotation.Id;
import org.springframework.data.jdbc.repository.query.Query;
import org.springframework.data.repository.ListCrudRepository;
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

import io.arconia.data.jdbc.sqlite.dialect.JdbcSqliteDialect;

@SpringBootApplication
public class Application {

	static void main(String[] args) {
		SpringApplication.run(Application.class, args);
	}

	// Known statically, so that ahead-of-time processing doesn't need a database connection.
	@Bean
	JdbcSqliteDialect jdbcDialect() {
		return JdbcSqliteDialect.INSTANCE;
	}

}

record Book(@Id Long id, String title, String author) {}

record NewBook(@NotBlank String title, @NotBlank String author) {}

interface BookRepository extends ListCrudRepository<Book, Long> {

	// The query is quoted, so that SQLite searches for the text as it is instead of reading it as FTS5 syntax.
	@Query("""
		SELECT book.* FROM book
		JOIN book_search ON book_search.rowid = book.id
		WHERE book_search MATCH '"' || replace(:query, '"', '""') || '"'
		ORDER BY book_search.rank
		""")
	List<Book> search(String query);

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
		return bookRepository.save(new Book(null, book.title(), book.author()));
	}

	@GetMapping("/search")
	List<Book> searchBooks(@RequestParam String query) {
		return bookRepository.search(query);
	}

}
