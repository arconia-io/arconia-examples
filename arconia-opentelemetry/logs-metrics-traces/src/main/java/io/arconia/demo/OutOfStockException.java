package io.arconia.demo;

class OutOfStockException extends RuntimeException {

	OutOfStockException(Book book) {
		super("Not enough copies of '%s'".formatted(book.title()));
	}

}
