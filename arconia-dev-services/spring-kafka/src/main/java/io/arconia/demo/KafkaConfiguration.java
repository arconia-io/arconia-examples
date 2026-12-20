package io.arconia.demo;

import tools.jackson.databind.json.JsonMapper;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.support.converter.StringJacksonJsonMessageConverter;

@Configuration(proxyBeanMethods = false)
class KafkaConfiguration {

	static final String SALES_TOPIC = "book-sales";

	// Spring Boot creates the topic at startup.
	@Bean
	NewTopic salesTopic() {
		return TopicBuilder.name(SALES_TOPIC).partitions(3).build();
	}

	// Converts the events received from JSON to the type each listener asks for.
	@Bean
	StringJacksonJsonMessageConverter messageConverter(JsonMapper jsonMapper) {
		return new StringJacksonJsonMessageConverter(jsonMapper);
	}

}
