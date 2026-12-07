package org.sebsy.bestioles.service;

import org.sebsy.bestioles.repository.PersonRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RefugeService {

	private final PersonRepository personnes;

	public RefugeService(PersonRepository personnes) {
		this.personnes = personnes;
	}

	@Transactional
	public int desactiverSansAnimal() {
		return personnes.desactiverSansAnimal();
	}

}
