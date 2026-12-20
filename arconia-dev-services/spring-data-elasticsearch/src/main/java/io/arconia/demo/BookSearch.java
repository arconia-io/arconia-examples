package io.arconia.demo;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import co.elastic.clients.elasticsearch._types.aggregations.Aggregation;
import co.elastic.clients.elasticsearch._types.aggregations.StringTermsBucket;

import org.springframework.data.elasticsearch.client.elc.ElasticsearchAggregations;
import org.springframework.data.elasticsearch.client.elc.NativeQuery;
import org.springframework.data.elasticsearch.client.elc.NativeQueryBuilder;
import org.springframework.data.elasticsearch.core.ElasticsearchOperations;
import org.springframework.data.elasticsearch.core.SearchHit;
import org.springframework.data.elasticsearch.core.SearchHits;
import org.springframework.stereotype.Component;

@Component
class BookSearch {

	private static final String GENRES = "genres";

	private final ElasticsearchOperations elasticsearchOperations;

	BookSearch(ElasticsearchOperations elasticsearchOperations) {
		this.elasticsearchOperations = elasticsearchOperations;
	}

	SearchResult search(String text, String genre) {
		NativeQueryBuilder query = NativeQuery.builder()
			// Fuzziness accepts a typo or two in each word, and a match in the title counts twice as much.
			.withQuery(q -> q.multiMatch(match -> match.query(text).fields("title^2", "author").fuzziness("AUTO")))
			.withAggregation(GENRES, Aggregation.of(aggregation -> aggregation.terms(terms -> terms.field("genre"))));
		if (genre != null) {
			// Applied after counting the books by genre, so that the other genres are still listed.
			query.withFilter(filter -> filter.term(term -> term.field("genre").value(genre)));
		}

		SearchHits<Book> hits = elasticsearchOperations.search(query.build(), Book.class);
		return new SearchResult(hits.stream().map(SearchHit::getContent).toList(), countByGenre(hits));
	}

	private static Map<String, Long> countByGenre(SearchHits<Book> hits) {
		var aggregations = (ElasticsearchAggregations) hits.getAggregations();
		return aggregations.get(GENRES).aggregation().getAggregate().sterms().buckets().array().stream()
			.collect(Collectors.toMap(bucket -> bucket.key().stringValue(), StringTermsBucket::docCount));
	}

}

record SearchResult(List<Book> books, Map<String, Long> genres) {}
