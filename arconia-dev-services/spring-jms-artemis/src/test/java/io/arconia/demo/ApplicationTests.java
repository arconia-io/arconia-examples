package io.arconia.demo;

import java.time.Duration;
import java.time.Instant;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.test.web.servlet.client.RestTestClient;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

@AutoConfigureRestTestClient
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
class ApplicationTests {

	@Autowired
	private RestTestClient restTestClient;

	@Test
	void reminderArrivesWhenTheLoanIsDue() {
		Loan loan = restTestClient.post().uri("/loans")
			.body(new NewLoan("The Hobbit", "isabella"))
			.exchange()
			.expectStatus().isCreated()
			.expectBody(Loan.class)
			.returnResult().getResponseBody();
		assertThat(loan).isNotNull();
		assertThat(getReminders()).isEmpty();

		await().atMost(Duration.ofSeconds(15)).untilAsserted(() -> assertThat(getReminders()).containsExactly(loan));
		// The clocks of the broker and of the application can differ slightly.
		assertThat(Instant.now()).isAfter(loan.dueAt().minusMillis(500));
	}

	@Test
	void loanWithoutReaderIsNotAccepted() {
		restTestClient.post().uri("/loans")
			.body(new NewLoan("The Hobbit", ""))
			.exchange()
			.expectStatus().isBadRequest();
	}

	private List<Loan> getReminders() {
		return restTestClient.get().uri("/reminders")
			.exchange()
			.expectStatus().isOk()
			.expectBody(new ParameterizedTypeReference<List<Loan>>() {})
			.returnResult().getResponseBody();
	}

}
