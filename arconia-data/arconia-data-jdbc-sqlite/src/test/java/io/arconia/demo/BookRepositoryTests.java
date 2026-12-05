package io.arconia.demo;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jdbc.test.autoconfigure.DataJdbcTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import static org.assertj.core.api.Assertions.assertThat;

@DataJdbcTest
class BookRepositoryTests {

	// Each test class gets a new database. With the JDBC URL from here, the slice keeps
	// the SQLite data source instead of replacing it with an embedded database.
	@DynamicPropertySource
	static void sqliteProperties(DynamicPropertyRegistry registry) throws IOException {
		Path databaseFile = Files.createTempDirectory("books").resolve("test.db");
		registry.add("spring.datasource.url", () -> "jdbc:sqlite:" + databaseFile);
	}

	@Autowired
	private BookRepository bookRepository;

	@Test
	void createThenReadBook() {
		var createdBook = bookRepository.save(new Book(null, "The Iliad"));

		assertThat(createdBook.id()).isNotNull();

		var foundBook = bookRepository.findById(createdBook.id());

		assertThat(foundBook).isPresent();
		assertThat(foundBook.get().title()).isEqualTo("The Iliad");
	}

}
