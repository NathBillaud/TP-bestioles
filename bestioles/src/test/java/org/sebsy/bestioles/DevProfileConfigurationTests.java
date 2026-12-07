package org.sebsy.bestioles;

import java.util.Map;
import java.util.Set;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.actuate.beans.BeansEndpoint;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.core.env.Environment;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("dev")
class DevProfileConfigurationTests {

	@Autowired
	private ConfigurableApplicationContext applicationContext;

	@Autowired
	private Environment environment;

	@Test
	void devProfileUsesConsoleAndSmsWithoutEmail() {
		Map<String, BeansEndpoint.BeanDescriptor> beans = new BeansEndpoint(applicationContext)
				.beans()
				.getContexts()
				.values()
				.iterator()
				.next()
				.getBeans();

		Assertions.assertEquals("Refuge (dev)", environment.getProperty("bestioles.refuge.nom"));
		Assertions.assertEquals("5", environment.getProperty("bestioles.refuge.capacite-max"));
		Assertions.assertEquals("health,beans",
				environment.getProperty("management.endpoints.web.exposure.include"));
		Assertions.assertFalse(beans.containsKey("emailNotifier"));
		Assertions.assertEquals(Set.of("personRepository", "animalRepository", "consoleNotifier", "clock"),
				Set.of(beans.get("adoptionService").getDependencies()));
		Assertions.assertEquals(Set.of("smsNotifier"),
				Set.of(beans.get("rappelService").getDependencies()));
		Assertions.assertEquals(Set.of("consoleNotifier", "smsNotifier"),
				Set.of(beans.get("alerteService").getDependencies()));
	}

}
