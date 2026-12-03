package org.sebsy.bestioles.service;

import java.time.Clock;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

import org.sebsy.bestioles.notif.Notifier;
import org.springframework.stereotype.Service;

@Service
public class AdoptionService {

	private final Notifier notifier;
	private final Clock clock;

	public AdoptionService(Notifier notifier, Clock clock) {
		this.notifier = notifier;
		this.clock = clock;
	}

	public LocalDate adopter(String animal, String email) {
		LocalDate date = LocalDate.now(clock);
		String dateFormatee = date.format(DateTimeFormatter.ofPattern("dd/MM/uuuu"));
		notifier.send(email, "Adoption de " + animal + " confirmée le " + dateFormatee);
		return date;
	}

}
