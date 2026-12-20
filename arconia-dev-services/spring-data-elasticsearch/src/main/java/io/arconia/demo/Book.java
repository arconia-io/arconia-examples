package io.arconia.demo;

import org.springframework.data.annotation.Id;
import org.springframework.data.elasticsearch.annotations.Document;
import org.springframework.data.elasticsearch.annotations.Field;
import org.springframework.data.elasticsearch.annotations.FieldType;

// Text fields are split into words for searching. Keyword fields are kept whole, for filtering and counting.
@Document(indexName = "books")
record Book(
	@Id String id,
	@Field(type = FieldType.Text) String title,
	@Field(type = FieldType.Text) String author,
	@Field(type = FieldType.Keyword) String genre
) {}
