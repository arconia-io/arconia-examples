package io.arconia.demo;

import java.util.List;

import dev.openfeature.sdk.Client;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.function.RouterFunction;
import org.springframework.web.servlet.function.RouterFunctions;
import org.springframework.web.servlet.function.ServerResponse;

import io.arconia.multitenancy.core.context.TenantContext;
import io.arconia.openfeature.gate.FeatureGate;

@SpringBootApplication
public class Application {

	static void main(String[] args) {
		SpringApplication.run(Application.class, args);
	}

	@Bean
	RouterFunction<ServerResponse> router() {
		return RouterFunctions.route()
			.GET("/tenant", _ -> ServerResponse.ok().body(TenantContext.getRequiredTenantIdentifier()))
			.build();
	}

}

record Book(String isbn, String title) {}

@RestController
class BookshopController {

	private final Client featureFlags;

	BookshopController(Client featureFlags) {
		this.featureFlags = featureFlags;
	}

	// The tenant of the request is part of the evaluation context of every flag, with no code needed.
	@GetMapping("/banner")
	String banner() {
		return featureFlags.getStringValue("banner-text", "Welcome to the bookshop");
	}

	// A feature that is only on for some tenants: the others get a 404 Not Found.
	@GetMapping("/books/recommendations")
	@FeatureGate("recommendations")
	List<Book> recommendations() {
		return List.of(new Book("9780547928227", "The Hobbit"), new Book("9780261102385", "The Lord of the Rings"));
	}

}
