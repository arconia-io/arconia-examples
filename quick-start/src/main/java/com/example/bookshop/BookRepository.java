package com.example.bookshop;

import java.util.List;

import org.springframework.data.repository.ListCrudRepository;

public interface BookRepository extends ListCrudRepository<Book, Long> {

	List<Book> findByAuthor(String author);

}
