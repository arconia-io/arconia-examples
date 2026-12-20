package io.arconia.demo;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.jms.annotation.JmsListener;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
class ReminderController {

	private static final Logger logger = LoggerFactory.getLogger(ReminderController.class);

	private final List<Loan> reminders = new CopyOnWriteArrayList<>();

	@JmsListener(destination = JmsConfiguration.REMINDERS_QUEUE)
	void onLoanDue(Loan loan) {
		logger.info("Reminding {} to return '{}'", loan.reader(), loan.book());
		reminders.add(loan);
	}

	@GetMapping("/reminders")
	List<Loan> getReminders() {
		return reminders;
	}

}
