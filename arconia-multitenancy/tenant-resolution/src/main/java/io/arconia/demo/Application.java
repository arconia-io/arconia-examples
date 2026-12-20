package io.arconia.demo;

import java.util.List;
import java.util.Map;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import io.arconia.multitenancy.core.context.TenantContext;
import io.arconia.multitenancy.web.context.TenantIdentifier;

@SpringBootApplication
public class Application {

	static void main(String[] args) {
		SpringApplication.run(Application.class, args);
	}

}

record Book(String isbn, String title) {}

@RestController
class BookController {

	private final BookService bookService;

	BookController(BookService bookService) {
		this.bookService = bookService;
	}

	// A controller method can get the current tenant as an argument.
	@GetMapping("/tenant")
	String tenant(@TenantIdentifier String tenantIdentifier) {
		return tenantIdentifier;
	}

	@GetMapping("/books")
	List<Book> books() {
		return bookService.getBooks();
	}

}

@Service
class BookService {

	private static final Map<String, List<Book>> BOOKS = Map.of(
		"dukes", List.of(new Book("9780547928227", "The Hobbit"), new Book("9780261102385", "The Lord of the Rings")),
		"beans", List.of(new Book("9780140275360", "The Iliad")));

	// Any other component can get it from the tenant context, with no need to pass it around.
	List<Book> getBooks() {
		return BOOKS.getOrDefault(TenantContext.getRequiredTenantIdentifier(), List.of());
	}

}
