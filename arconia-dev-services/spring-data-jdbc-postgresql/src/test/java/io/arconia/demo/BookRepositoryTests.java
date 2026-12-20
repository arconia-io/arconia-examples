package io.arconia.demo;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jdbc.test.autoconfigure.DataJdbcTest;

import static org.assertj.core.api.Assertions.assertThat;

// The test slice uses the PostgreSQL Dev Service too, with no additional configuration.
@DataJdbcTest
class BookRepositoryTests {

	@Autowired
	private BookRepository bookRepository;

	@Test
	void detailsAreStoredAsJson() {
		var details = new BookDetails(List.of("epic", "poetry"), 704);
		var createdBook = bookRepository.save(new Book(null, "The Iliad", "Homer", details));

		assertThat(createdBook.id()).isNotNull();
		assertThat(bookRepository.findById(createdBook.id())).get()
			.extracting(Book::details)
			.isEqualTo(details);
	}

	@Test
	void findByGenre() {
		bookRepository.save(new Book(null, "The Iliad", "Homer", new BookDetails(List.of("epic"), 704)));
		bookRepository.save(new Book(null, "Emma", "Jane Austen", new BookDetails(List.of("romance"), 474)));

		assertThat(bookRepository.findByGenre("romance")).extracting(Book::title).containsExactly("Emma");
	}

}
