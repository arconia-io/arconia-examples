package com.example.bookshop;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jdbc.test.autoconfigure.DataJdbcTest;

import static org.assertj.core.api.Assertions.assertThat;

@DataJdbcTest
class BookRepositoryTests {

	@Autowired
	private BookRepository bookRepository;

	@Test
	void findBooksByAuthor() {
		bookRepository.save(new Book(null, "Invisible Cities", "Italo Calvino"));
		bookRepository.save(new Book(null, "The Name of the Rose", "Umberto Eco"));

		assertThat(bookRepository.findByAuthor("Italo Calvino"))
			.extracting(Book::title)
			.containsExactly("Invisible Cities");
	}

}
