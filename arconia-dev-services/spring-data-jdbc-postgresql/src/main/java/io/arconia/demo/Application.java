package io.arconia.demo;

import java.sql.SQLException;
import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.postgresql.util.PGobject;
import tools.jackson.databind.json.JsonMapper;

import org.springframework.aot.hint.annotation.RegisterReflectionForBinding;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.core.convert.converter.Converter;
import org.springframework.data.annotation.Id;
import org.springframework.data.convert.ReadingConverter;
import org.springframework.data.convert.WritingConverter;
import org.springframework.data.jdbc.core.convert.JdbcCustomConversions;
import org.springframework.data.jdbc.core.dialect.JdbcPostgresDialect;
import org.springframework.data.jdbc.repository.query.Query;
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

// The details are read and written as JSON by the converters, which a native executable can't detect.
@RegisterReflectionForBinding(BookDetails.class)
@SpringBootApplication
public class Application {

	static void main(String[] args) {
		SpringApplication.run(Application.class, args);
	}

	// See: https://github.com/spring-projects/spring-boot/issues/48240
	@Bean
	JdbcPostgresDialect jdbcDialect() {
		return JdbcPostgresDialect.INSTANCE;
	}

	// Maps the details of a book to a JSONB column.
	@Bean
	JdbcCustomConversions jdbcCustomConversions(JdbcPostgresDialect jdbcDialect) {
		return JdbcCustomConversions.of(jdbcDialect, List.of(new BookDetailsToJsonb(), new JsonbToBookDetails()));
	}

}

record Book(@Id Long id, String title, String author, BookDetails details) {}

record BookDetails(List<String> genres, int pages) {}

record NewBook(@NotBlank String title, @NotBlank String author, @NotNull BookDetails details) {}

interface BookRepository extends ListCrudRepository<Book, Long> {

	// The containment operator uses the GIN index on the details column.
	@Query("""
		SELECT * FROM book
		WHERE details @> jsonb_build_object('genres', jsonb_build_array(CAST(:genre AS text)))
		ORDER BY title
		""")
	List<Book> findByGenre(String genre);

}

@WritingConverter
class BookDetailsToJsonb implements Converter<BookDetails, PGobject> {

	@Override
	public PGobject convert(BookDetails details) {
		var jsonb = new PGobject();
		jsonb.setType("jsonb");
		try {
			jsonb.setValue(JsonMapper.shared().writeValueAsString(details));
		}
		catch (SQLException ex) {
			throw new IllegalArgumentException("Cannot convert the book details to JSONB", ex);
		}
		return jsonb;
	}

}

@ReadingConverter
class JsonbToBookDetails implements Converter<PGobject, BookDetails> {

	@Override
	public BookDetails convert(PGobject jsonb) {
		return JsonMapper.shared().readValue(jsonb.getValue(), BookDetails.class);
	}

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
		return bookRepository.save(new Book(null, book.title(), book.author(), book.details()));
	}

	@GetMapping("/genres/{genre}")
	List<Book> getBooksByGenre(@PathVariable String genre) {
		return bookRepository.findByGenre(genre);
	}

}
