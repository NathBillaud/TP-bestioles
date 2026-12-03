package org.sebsy.bestioles.notif;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class SmsNotifier implements Notifier {

	private static final Logger logger = LoggerFactory.getLogger(SmsNotifier.class);

	@Override
	public void send(String to, String message) {
		logger.info("[SMS] {} <- {}", to, message);
	}

}
