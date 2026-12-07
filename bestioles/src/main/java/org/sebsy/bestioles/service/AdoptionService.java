package org.sebsy.bestioles.service;

import java.time.Clock;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

import org.sebsy.bestioles.model.Animal;
import org.sebsy.bestioles.model.Person;
import org.sebsy.bestioles.notif.Notifier;
import org.sebsy.bestioles.repository.AnimalRepository;
import org.sebsy.bestioles.repository.PersonRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AdoptionService {

	private final PersonRepository personnes;
	private final AnimalRepository animaux;
	private final Notifier notifier;
	private final Clock clock;

	public AdoptionService(PersonRepository personnes, AnimalRepository animaux, Notifier notifier, Clock clock) {
		this.personnes = personnes;
		this.animaux = animaux;
		this.notifier = notifier;
		this.clock = clock;
	}

	@Transactional
	public void adopter(Integer personId, Integer animalId) {
		Person person = personnes.findById(personId).orElseThrow();
		Animal animal = animaux.findById(animalId).orElseThrow();
		person.getAnimals().add(animal);
		String dateFormatee = LocalDate.now(clock).format(DateTimeFormatter.ofPattern("dd/MM/uuuu"));
		notifier.send(person.getLogin(), "Adoption de " + animal.getName() + " confirmée le " + dateFormatee);
	}

}
