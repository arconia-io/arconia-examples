package io.arconia.demo;

import tools.jackson.databind.json.JsonMapper;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jms.support.converter.JacksonJsonMessageConverter;
import org.springframework.jms.support.converter.MessageType;

@Configuration(proxyBeanMethods = false)
class JmsConfiguration {

	static final String REMINDERS_QUEUE = "loans.reminders";

	// Spring Boot uses it both to send and to receive messages.
	@Bean
	JacksonJsonMessageConverter messageConverter(JsonMapper jsonMapper) {
		var messageConverter = new JacksonJsonMessageConverter(jsonMapper);
		messageConverter.setTargetType(MessageType.TEXT);
		messageConverter.setTypeIdPropertyName("_type");
		return messageConverter;
	}

}
