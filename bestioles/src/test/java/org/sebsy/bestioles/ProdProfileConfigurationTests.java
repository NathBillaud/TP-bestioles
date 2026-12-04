package org.sebsy.bestioles;

import java.util.Map;
import java.util.Set;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.actuate.beans.BeansEndpoint;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.core.env.Environment;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = "BESTIOLES_CONTACT_EMAIL=accueil@refuge-bestioles.fr")
@ActiveProfiles("prod")
@AutoConfigureMockMvc
class ProdProfileConfigurationTests {

	@Autowired
	private ConfigurableApplicationContext applicationContext;

	@Autowired
	private Environment environment;

	@Autowired
	private MockMvc mockMvc;

	@Test
	void prodLoadsContactEmailFromEnvironmentProperty() {
		Map<String, BeansEndpoint.BeanDescriptor> beans = new BeansEndpoint(applicationContext)
				.beans()
				.getContexts()
				.values()
				.iterator()
				.next()
				.getBeans();

		Assertions.assertEquals("accueil@refuge-bestioles.fr",
				environment.getProperty("bestioles.refuge.email-contact"));
		Assertions.assertNull(environment.getProperty("management.endpoints.web.exposure.include"));
		Assertions.assertEquals(
				Set.of("bestioles.refuge-org.sebsy.bestioles.config.RefugeProperties"),
				Set.of(beans.get("emailNotifier").getDependencies()));
	}

	@Test
	void beansEndpointIsNotExposedInProd() throws Exception {
		mockMvc.perform(get("/actuator/beans")).andExpect(status().isNotFound());
	}

}
