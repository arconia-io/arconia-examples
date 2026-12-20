package io.arconia.demo;

import java.time.Duration;
import java.time.Instant;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.jms.core.JmsClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
class LoanController {

	private final JmsClient jmsClient;
	private final Duration loanTime;

	LoanController(JmsClient jmsClient, @Value("${library.loan-time}") Duration loanTime) {
		this.jmsClient = jmsClient;
		this.loanTime = loanTime;
	}

	// The reminder is sent now, and the broker holds it until the loan is due. The application schedules nothing.
	@PostMapping("/loans")
	@ResponseStatus(HttpStatus.CREATED)
	Loan borrowBook(@Valid @RequestBody NewLoan newLoan) {
		var loan = new Loan(newLoan.book(), newLoan.reader(), Instant.now().plus(loanTime));
		jmsClient.destination(JmsConfiguration.REMINDERS_QUEUE)
			.withDeliveryDelay(loanTime.toMillis())
			.send(loan);
		return loan;
	}

}

record NewLoan(@NotBlank String book, @NotBlank String reader) {}
