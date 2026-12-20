package io.arconia.demo;

import java.math.BigDecimal;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

// @Table tells Spring Data that the books are in the database, since the application also uses Spring Data Redis.
@Table
record Book(@Id String isbn, String title, BigDecimal price, int stock) {

	Book withStock(int stock) {
		return new Book(isbn, title, price, stock);
	}

}
