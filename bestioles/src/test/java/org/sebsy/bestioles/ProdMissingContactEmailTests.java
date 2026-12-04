package org.sebsy.bestioles;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.core.NestedExceptionUtils;

class ProdMissingContactEmailTests {

	@Test
	void prodProfileRequiresContactEmail() {
		RuntimeException exception = Assertions.assertThrows(RuntimeException.class,
				() -> new SpringApplicationBuilder(BestiolesApplication.class)
						.profiles("prod")
						.web(WebApplicationType.NONE)
						.run());

		Throwable cause = NestedExceptionUtils.getMostSpecificCause(exception);
		Assertions.assertTrue(cause.getMessage().contains("BESTIOLES_CONTACT_EMAIL"));
	}

}
