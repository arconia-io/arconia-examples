package io.arconia.demo;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.repository.ListCrudRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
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

	private BigDecimal price;

	protected Book() {}

	Book(String title, String author, BigDecimal price) {
		this.title = title;
		this.author = author;
		this.price = price;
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

	public BigDecimal getPrice() {
		return price;
	}

	void changePrice(BigDecimal price) {
		this.price = price;
	}

}

record NewBook(@NotBlank String title, @NotBlank String author, @NotNull @Positive BigDecimal price) {}

record NewPrice(@NotNull @Positive BigDecimal price) {}

record PricePeriod(BigDecimal price, LocalDateTime validFrom, LocalDateTime validUntil) {}

interface BookRepository extends ListCrudRepository<Book, Long> {}

@Service
class PriceService {

	private final BookRepository bookRepository;
	private final JdbcClient jdbcClient;

	PriceService(BookRepository bookRepository, JdbcClient jdbcClient) {
		this.bookRepository = bookRepository;
		this.jdbcClient = jdbcClient;
	}

	@Transactional
	Optional<Book> changePrice(Long bookId, BigDecimal price) {
		var book = bookRepository.findById(bookId);
		book.ifPresent(found -> found.changePrice(price));
		return book;
	}

	// The application only updates the book: MariaDB keeps the previous versions of each row.
	List<PricePeriod> priceHistory(Long bookId) {
		return jdbcClient.sql("""
			SELECT price, ROW_START AS valid_from, IF(ROW_END > NOW(6), NULL, ROW_END) AS valid_until
			FROM book FOR SYSTEM_TIME ALL
			WHERE id = :bookId
			ORDER BY ROW_START
			""")
			.param("bookId", bookId)
			.query(PricePeriod.class)
			.list();
	}

}

@RestController
@RequestMapping("/books")
class BookController {

	private final BookRepository bookRepository;
	private final PriceService priceService;

	BookController(BookRepository bookRepository, PriceService priceService) {
		this.bookRepository = bookRepository;
		this.priceService = priceService;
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
		return bookRepository.save(new Book(book.title(), book.author(), book.price()));
	}

	@PutMapping("/{id}/price")
	ResponseEntity<Book> changePrice(@PathVariable Long id, @Valid @RequestBody NewPrice newPrice) {
		return ResponseEntity.of(priceService.changePrice(id, newPrice.price()));
	}

	@GetMapping("/{id}/prices")
	List<PricePeriod> getPrices(@PathVariable Long id) {
		return priceService.priceHistory(id);
	}

}
