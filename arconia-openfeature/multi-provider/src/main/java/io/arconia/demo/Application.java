package io.arconia.demo;

import java.util.List;

import dev.openfeature.sdk.Client;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.function.RouterFunction;
import org.springframework.web.servlet.function.RouterFunctions;
import org.springframework.web.servlet.function.ServerResponse;

import io.arconia.openfeature.gate.FeatureGate;

@SpringBootApplication
public class Application {

	static void main(String[] args) {
		SpringApplication.run(Application.class, args);
	}

	@Bean
	RouterFunction<ServerResponse> router() {
		return RouterFunctions.route()
			.GET("/", _ -> ServerResponse.ok().body("Hello, Arconia!"))
			.build();
	}

}

record Book(String isbn, String title) {}

@RestController
class BannerController {

	private final Client featureFlags;

	BannerController(Client featureFlags) {
		this.featureFlags = featureFlags;
	}

	// A flag with a value: the text comes from the flag, with a default for when it can't be evaluated.
	@GetMapping("/banner")
	String banner() {
		return featureFlags.getStringValue("banner-text", "Welcome to the bookshop");
	}

}

@RestController
@RequestMapping("/books")
class BookController {

	private static final List<Book> BOOKS = List.of(
		new Book("9780547928227", "The Hobbit"),
		new Book("9780261102385", "The Lord of the Rings"),
		new Book("9780140449136", "The Odyssey"),
		new Book("9780140275360", "The Iliad"),
		new Book("9780307957832", "His Dark Materials"));

	private final Client featureFlags;

	BookController(Client featureFlags) {
		this.featureFlags = featureFlags;
	}

	// A flag with a number: how many books a page shows.
	@GetMapping
	List<Book> books() {
		int pageSize = featureFlags.getIntegerValue("books-page-size", 10);
		return BOOKS.stream().limit(pageSize).toList();
	}

	// A feature guarded by a flag: the method only runs when the flag is on.
	@GetMapping("/recommendations")
	@FeatureGate("recommendations")
	List<Book> recommendations() {
		return BOOKS.subList(0, 2);
	}

	// When the flag is off, the request gets a 404 Not Found, as if the endpoint didn't exist.
	@GetMapping("/audiobooks")
	@FeatureGate("audiobooks")
	List<Book> audiobooks() {
		return BOOKS;
	}

	// A feature that can be on for some regions only: the region of the request is added to the evaluation context.
	@GetMapping("/{isbn}/preview")
	@FeatureGate(key = "previews", attributes = "{region: #region}")
	String preview(@PathVariable String isbn, @RequestParam String region) {
		return "Preview of the book " + isbn;
	}

}
