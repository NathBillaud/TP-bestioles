package org.sebsy.bestioles;

import java.util.Map;
import java.util.Set;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.boot.actuate.beans.BeansEndpoint;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.beans.factory.annotation.Autowired;

@SpringBootTest
class BestiolesApplicationTests {

	@Autowired
	private ConfigurableApplicationContext applicationContext;

	@Test
	void contextLoads() {
	}

	@Test
	void defaultProfileUsesEmailAndSmsNotifiers() {
		Map<String, BeansEndpoint.BeanDescriptor> beans = beans();

		Assertions.assertEquals(Set.of("personRepository", "animalRepository", "emailNotifier", "clock"),
				Set.of(beans.get("adoptionService").getDependencies()));
		Assertions.assertEquals(Set.of("smsNotifier"),
				Set.of(beans.get("rappelService").getDependencies()));
		Assertions.assertEquals(Set.of("emailNotifier", "smsNotifier"),
				Set.of(beans.get("alerteService").getDependencies()));
		Assertions.assertEquals(
				Set.of("bestioles.refuge-org.sebsy.bestioles.config.RefugeProperties"),
				Set.of(beans.get("emailNotifier").getDependencies()));
	}

	private Map<String, BeansEndpoint.BeanDescriptor> beans() {
		return new BeansEndpoint(applicationContext)
				.beans()
				.getContexts()
				.values()
				.iterator()
				.next()
				.getBeans();
	}

}
