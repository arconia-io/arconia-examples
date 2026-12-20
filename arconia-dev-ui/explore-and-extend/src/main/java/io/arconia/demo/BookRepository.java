package io.arconia.demo;

import java.util.List;

import org.springframework.data.jdbc.repository.query.Query;
import org.springframework.data.repository.ListCrudRepository;

interface BookRepository extends ListCrudRepository<Book, String> {

	@Query("SELECT * FROM book WHERE stock < :minimum ORDER BY title")
	List<Book> findWithStockBelow(int minimum);

}
