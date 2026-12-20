package io.arconia.demo;

import java.util.List;
import java.util.UUID;

import io.awspring.cloud.dynamodb.DynamoDbTemplate;
import software.amazon.awssdk.enhanced.dynamodb.Key;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/books")
class BookController {

	private final DynamoDbTemplate dynamoDbTemplate;

	BookController(DynamoDbTemplate dynamoDbTemplate) {
		this.dynamoDbTemplate = dynamoDbTemplate;
	}

	@GetMapping
	List<Book> getBooks() {
		return dynamoDbTemplate.scanAll(Book.class).items().stream().toList();
	}

	@GetMapping("/{id}")
	ResponseEntity<Book> getBookById(@PathVariable String id) {
		return ResponseEntity.ofNullable(dynamoDbTemplate.load(Key.builder().partitionValue(id).build(), Book.class));
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	Book createBook(@RequestBody NewBook book) {
		return dynamoDbTemplate.save(new Book(UUID.randomUUID().toString(), book.title()));
	}

}

record NewBook(String title) {}
