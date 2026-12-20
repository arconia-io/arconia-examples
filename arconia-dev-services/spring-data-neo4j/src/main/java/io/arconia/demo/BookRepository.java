package io.arconia.demo;

import java.util.List;
import java.util.Optional;

import org.springframework.data.neo4j.repository.Neo4jRepository;
import org.springframework.data.neo4j.repository.query.Query;
import org.springframework.transaction.annotation.Transactional;

public interface BookRepository extends Neo4jRepository<Book, String> {

	// MERGE only creates what doesn't exist yet: the reader, and the relationship between the reader and the book.
	@Transactional
	@Query("""
		MATCH (book:Book {title: $title})
		MERGE (reader:Reader {name: $reader})
		MERGE (reader)-[:READ]->(book)
		RETURN book
		""")
	Optional<Book> addToRead(String reader, String title);

	// From the reader to the books they read, then to the other readers of those books, and to what else they read.
	@Query("""
		MATCH (reader:Reader {name: $reader})-[:READ]->(:Book)<-[:READ]-(other:Reader)-[:READ]->(book:Book)
		WHERE NOT (reader)-[:READ]->(book)
		WITH book, count(DISTINCT other) AS readers
		RETURN book
		ORDER BY readers DESC, book.title
		""")
	List<Book> findRecommendations(String reader);

}
