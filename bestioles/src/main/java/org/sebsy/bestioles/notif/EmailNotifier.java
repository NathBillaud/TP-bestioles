package org.sebsy.bestioles.notif;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.sebsy.bestioles.config.RefugeProperties;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@Primary
@Profile("!dev")
public class EmailNotifier implements Notifier {

	private static final Logger logger = LoggerFactory.getLogger(EmailNotifier.class);

	private final String emailContact;

	public EmailNotifier(RefugeProperties refugeProperties) {
		this.emailContact = refugeProperties.emailContact();
	}

	@Override
	public void send(String to, String message) {
		logger.info("[e-mail de {}] {} <- {}", emailContact, to, message);
	}

}
