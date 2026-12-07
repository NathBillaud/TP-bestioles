package org.sebsy.bestioles.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.sebsy.bestioles.model.Animal;
import org.sebsy.bestioles.model.Person;
import org.sebsy.bestioles.model.Sex;
import org.sebsy.bestioles.notif.Notifier;
import org.sebsy.bestioles.repository.AnimalRepository;
import org.sebsy.bestioles.repository.PersonRepository;

class AdoptionServiceTest {

	@Test
	void adopterAjouteLAnimalSansSauvegarderEtPrevientLaPersonne() {
		PersonRepository personnes = mock(PersonRepository.class);
		AnimalRepository animaux = mock(AnimalRepository.class);
		Notifier notifier = mock(Notifier.class);
		Clock clock = Clock.fixed(Instant.parse("2026-12-07T10:00:00Z"), ZoneId.of("Europe/Paris"));
		Person henri = new Person("Henri", "Lamarque", 60, "hlamarque", "mdp");
		Animal caramel = new Animal("Caramel", Sex.M, "Roux", null, null);
		when(personnes.findById(1)).thenReturn(Optional.of(henri));
		when(animaux.findById(3)).thenReturn(Optional.of(caramel));

		new AdoptionService(personnes, animaux, notifier, clock).adopter(1, 3);

		assertThat(henri.getAnimals()).containsExactly(caramel);
		verify(personnes, never()).save(any());
		verify(notifier).send("hlamarque", "Adoption de Caramel confirmée le 07/12/2026");
	}

}
