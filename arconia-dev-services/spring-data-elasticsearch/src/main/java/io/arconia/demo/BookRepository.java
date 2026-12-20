package io.arconia.demo;

import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;

interface BookRepository extends ElasticsearchRepository<Book, String> {}
