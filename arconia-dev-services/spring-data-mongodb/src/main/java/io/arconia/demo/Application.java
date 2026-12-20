package io.arconia.demo;

import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.repository.Aggregation;
import org.springframework.data.mongodb.repository.Update;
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

@Document("books")
record Book(@Id String id, String title, String author, List<Review> reviews) {}

record Review(@NotBlank String reader, @Min(1) @Max(5) int rating, String comment) {}

record BookRating(String title, double averageRating, int reviews) {}

record NewBook(@NotBlank String title, @NotBlank String author) {}

interface BookRepository extends ListCrudRepository<Book, String> {

	// The review is added to the document in place, without reading the book first.
	@Update("{ $push: { reviews: ?1 } }")
	long findAndAddReviewById(String id, Review review);

	@Aggregation({
		"{ $match: { 'reviews.0': { $exists: true } } }",
		"{ $project: { _id: 0, title: 1, averageRating: { $avg: '$reviews.rating' }, reviews: { $size: '$reviews' } } }",
		"{ $sort: { averageRating: -1, reviews: -1 } }",
		"{ $limit: 10 }"
	})
	List<BookRating> findTopRated();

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
	ResponseEntity<Book> getBookById(@PathVariable String id) {
		return ResponseEntity.of(bookRepository.findById(id));
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	Book createBook(@Valid @RequestBody NewBook book) {
		return bookRepository.save(new Book(null, book.title(), book.author(), List.of()));
	}

	@PostMapping("/{id}/reviews")
	ResponseEntity<Void> addReview(@PathVariable String id, @Valid @RequestBody Review review) {
		long updatedBooks = bookRepository.findAndAddReviewById(id, review);
		return updatedBooks == 0 ? ResponseEntity.notFound().build() : ResponseEntity.noContent().build();
	}

	@GetMapping("/top-rated")
	List<BookRating> getTopRatedBooks() {
		return bookRepository.findTopRated();
	}

}
