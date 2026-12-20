package io.arconia.demo;

import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.document.Document;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.SimpleVectorStore;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.aot.hint.annotation.RegisterReflectionForBinding;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@SpringBootApplication
public class Application {

	static void main(String[] args) {
		SpringApplication.run(Application.class, args);
	}

	// In memory, to keep the example about observability.
	@Bean
	VectorStore vectorStore(EmbeddingModel embeddingModel) {
		return SimpleVectorStore.builder(embeddingModel).build();
	}

	@Bean
	ApplicationRunner indexBooks(BookCatalog bookCatalog, VectorStore vectorStore) {
		return _ -> vectorStore.add(bookCatalog.findAll().stream()
			.map(book -> new Document(book.description(), Map.of("title", book.title())))
			.toList());
	}

}

@RestController
class BookshopController {

	private final ChatClient chatClient;
	private final VectorStore vectorStore;

	BookshopController(ChatClient.Builder chatClientBuilder, ChatMemory chatMemory, BookTools bookTools, VectorStore vectorStore) {
		this.chatClient = chatClientBuilder
			.defaultSystem("""
				You are the assistant of a bookshop. Use the tools to find out which books the shop sells and
				how many copies are left, and never mention a book the tools didn't return. Keep your answers short.
				""")
			.defaultAdvisors(MessageChatMemoryAdvisor.builder(chatMemory).build())
			.defaultTools(bookTools)
			.build();
		this.vectorStore = vectorStore;
	}

	// The conversation ID groups the questions of a customer, so that the assistant remembers the previous ones.
	@GetMapping("/chat")
	String chat(@RequestParam String question, @RequestParam(defaultValue = "default") String conversationId) {
		return chatClient.prompt(question)
			.advisors(advisors -> advisors.param(ChatMemory.CONVERSATION_ID, conversationId))
			.call()
			.content();
	}

	// Finds the books whose description is closest in meaning to the query, with no call to the chat model.
	@GetMapping("/books/search")
	List<String> searchBooks(@RequestParam String query) {
		return vectorStore.similaritySearch(SearchRequest.builder().query(query).topK(2).build()).stream()
			.map(document -> (String) document.getMetadata().get("title"))
			.toList();
	}

}

@Component
class BookTools {

	private static final Logger logger = LoggerFactory.getLogger(BookTools.class);

	private final BookCatalog bookCatalog;

	BookTools(BookCatalog bookCatalog) {
		this.bookCatalog = bookCatalog;
	}

	@Tool(description = "Find the books sold by the bookshop written by the given author")
	List<Book> findBooksByAuthor(String author) {
		logger.info("Finding books by {}", author);
		return bookCatalog.findByAuthor(author);
	}

	@Tool(description = "Get the number of copies left in the bookshop of the book with the given title")
	int getCopiesLeft(String title) {
		logger.info("Checking the copies left of {}", title);
		return bookCatalog.getCopiesLeft(title);
	}

}

record Book(String title, String author, String description, int copies) {}

@Service
@RegisterReflectionForBinding(Book.class)
class BookCatalog {

	private static final List<Book> BOOKS = List.of(
		new Book("Northern Lights", "Philip Pullman", "A girl travels to the Arctic with an armoured bear to rescue her friend", 4),
		new Book("The Subtle Knife", "Philip Pullman", "A boy finds a knife that cuts windows between worlds", 0),
		new Book("The Hobbit", "J.R.R. Tolkien", "A hobbit joins thirteen dwarves to win back a treasure from a dragon", 7),
		new Book("Moby-Dick", "Herman Melville", "A captain sails the ocean to hunt a white whale", 2),
		new Book("Emma", "Jane Austen", "A young woman plays matchmaker in her village", 3));

	List<Book> findAll() {
		return BOOKS;
	}

	// A chat model may only pass a part of the name.
	List<Book> findByAuthor(String author) {
		return BOOKS.stream()
			.filter(book -> book.author().toLowerCase().contains(author.toLowerCase()))
			.toList();
	}

	int getCopiesLeft(String title) {
		return BOOKS.stream()
			.filter(book -> book.title().equalsIgnoreCase(title))
			.mapToInt(Book::copies)
			.findFirst()
			.orElse(0);
	}

}
