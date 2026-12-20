package io.arconia.demo;

import java.time.Duration;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.boot.context.properties.bind.DefaultValue;
import org.springframework.data.annotation.Id;
import org.springframework.data.redis.core.RedisHash;
import org.springframework.data.redis.core.TimeToLive;
import org.springframework.data.repository.CrudRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@ConfigurationPropertiesScan
@SpringBootApplication
public class Application {

	static void main(String[] args) {
		SpringApplication.run(Application.class, args);
	}

}

@ConfigurationProperties("bookshop")
record BookshopProperties(@DefaultValue("15m") Duration reservationTime) {}

// Redis removes the reservation on its own when its time is up.
@RedisHash("reservations")
record Reservation(@Id String id, String book, String customer, @TimeToLive Long secondsLeft) {}

record NewReservation(@NotBlank String book, @NotBlank String customer) {}

interface ReservationRepository extends CrudRepository<Reservation, String> {}

@RestController
@RequestMapping("/reservations")
class ReservationController {

	private final ReservationRepository reservationRepository;
	private final BookshopProperties properties;

	ReservationController(ReservationRepository reservationRepository, BookshopProperties properties) {
		this.reservationRepository = reservationRepository;
		this.properties = properties;
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	Reservation reserveBook(@Valid @RequestBody NewReservation reservation) {
		return reservationRepository.save(new Reservation(null, reservation.book(), reservation.customer(),
				properties.reservationTime().toSeconds()));
	}

	@GetMapping("/{id}")
	ResponseEntity<Reservation> getReservationById(@PathVariable String id) {
		return ResponseEntity.of(reservationRepository.findById(id));
	}

	@DeleteMapping("/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	void cancelReservation(@PathVariable String id) {
		reservationRepository.deleteById(id);
	}

}
