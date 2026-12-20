package io.arconia.demo;

import org.junit.jupiter.api.Test;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class ApplicationTests {

	@Autowired
	private VectorStore vectorStore;

	// The ingestion pipeline runs at startup, so the content of the document can be retrieved.
	@Test
	void documentIsIngested() {
		var documents = vectorStore.similaritySearch(
				SearchRequest.builder().query("What's Iorek's dream?").topK(3).build());

		assertThat(documents).extracting(Document::getText)
			.anySatisfy(text -> assertThat(text).contains("Northern Lights"));
	}

}
