package io.arconia.demo;

import java.time.Duration;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.test.web.servlet.client.RestTestClient;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

@AutoConfigureRestTestClient
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT, properties = "bookshop.reservation-time=3s")
class ApplicationTests {

	@Autowired
	private RestTestClient restTestClient;

	@Test
	void reservationExpires() {
		Reservation reservation = reserveBook(new NewReservation("The Iliad", "isabella"));

		restTestClient.get().uri("/reservations/{id}", reservation.id())
			.exchange()
			.expectStatus().isOk()
			.expectBody(Reservation.class)
			.value(found -> {
				assertThat(found.book()).isEqualTo("The Iliad");
				assertThat(found.secondsLeft()).isBetween(0L, 3L);
			});

		await().atMost(Duration.ofSeconds(10)).untilAsserted(() -> assertReservationIsNotFound(reservation));
	}

	@Test
	void cancelReservation() {
		Reservation reservation = reserveBook(new NewReservation("The Odyssey", "bjorn"));

		restTestClient.delete().uri("/reservations/{id}", reservation.id())
			.exchange()
			.expectStatus().isNoContent();

		assertReservationIsNotFound(reservation);
	}

	@Test
	void reservationWithoutCustomerIsRejected() {
		restTestClient.post().uri("/reservations")
			.body(new NewReservation("The Iliad", null))
			.exchange()
			.expectStatus().isBadRequest();
	}

	private Reservation reserveBook(NewReservation newReservation) {
		Reservation reservation = restTestClient.post().uri("/reservations")
			.body(newReservation)
			.exchange()
			.expectStatus().isCreated()
			.expectBody(Reservation.class)
			.returnResult().getResponseBody();
		assertThat(reservation).isNotNull();
		return reservation;
	}

	private void assertReservationIsNotFound(Reservation reservation) {
		restTestClient.get().uri("/reservations/{id}", reservation.id())
			.exchange()
			.expectStatus().isNotFound();
	}

}
