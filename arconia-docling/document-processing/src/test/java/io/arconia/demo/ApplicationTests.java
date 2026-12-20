package io.arconia.demo;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.test.web.servlet.client.RestTestClient;

import static org.assertj.core.api.Assertions.assertThat;

@AutoConfigureRestTestClient
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
class ApplicationTests {

	@Autowired
	private RestTestClient restTestClient;

	@Test
	void fileIsConvertedToMarkdown() {
		restTestClient.get().uri("/convert/file")
			.exchange()
			.expectStatus().isOk()
			.expectBody(String.class)
			.value(markdown -> assertThat(markdown)
				.startsWith("## Lucio and Balosso explore the Alps")
				.contains("Italian Alps"));
	}

}
